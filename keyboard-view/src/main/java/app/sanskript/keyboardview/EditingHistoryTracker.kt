package app.sanskript.keyboardview

import app.sanskript.ime.InputTarget

/** Type of keyboard-originated edit recorded by the [EditingHistoryTracker]. */
enum class TextEditType {
    INSERT,
    DELETE,
    REPLACE
}

/**
 * One validated, reversible keyboard-originated edit (docs/23 §12 transaction model).
 *
 * A transaction never stores the full document: it stores the edited text plus a bounded
 * window of the surrounding context captured **after** the edit was applied. Undo/redo are
 * only attempted when the live editor context still matches, so an external cursor move,
 * host edit, or field switch disables the action instead of risking document corruption
 * (owner spec §5: "If the original text cannot be safely restored, disable the action").
 *
 * @property type Insert, delete, or replace.
 * @property text The inserted text (INSERT), the deleted text (DELETE), or the NEW text (REPLACE).
 * @property replacedText The OLD text for REPLACE transactions; empty otherwise.
 * @property contextBefore Up to [CONTEXT_WINDOW] chars immediately before the edit site, after the edit.
 * @property timestampMs Recording time; transactions older than [MAX_AGE_MS] are dropped.
 */
data class TextEditTransaction(
    val type: TextEditType,
    val text: String,
    val contextBefore: String,
    val timestampMs: Long,
    val replacedText: String = ""
)

/**
 * Keyboard-originated undo/redo history for the Backspace Mini Editing Center
 * (G05 swipe-up undo, G24 compact edit panel, T20 undo/redo, AL11 transaction model).
 *
 * Rules implemented (owner spec §5):
 * - only edits performed by this keyboard are tracked (the platform has no universal undo);
 * - one continuous Backspace hold is grouped into ONE undo transaction
 *   ([openDeleteGroup]/[closeDeleteGroup]);
 * - a new edit after an undo clears the redo stack;
 * - every undo/redo validates the live editor context first and refuses unsafe restores;
 * - history is cleared on field switch, secure fields, and incognito ([setEnabled]);
 * - ring buffer: at most [MAX_ENTRIES] transactions or [MAX_AGE_MS] old, whichever first.
 *
 * Pure JVM logic; all editor access goes through [InputTarget] so it is fully unit-testable.
 */
class EditingHistoryTracker(
    private val clock: () -> Long = { System.currentTimeMillis() }
) {

    private val undoStack = ArrayDeque<TextEditTransaction>()
    private val redoStack = ArrayDeque<TextEditTransaction>()
    private var deleteGroupOpen = false
    private var enabled = true

    /** Disables all tracking and drops history (secure field / incognito / field switch). */
    fun setEnabled(value: Boolean) {
        enabled = value
        if (!value) clear()
    }

    fun isEnabled(): Boolean = enabled

    /**
     * Records inserted [text]. Each committed string (letter tap, suggestion, popup
     * alternative, paste) is one transaction, matching "Undo Last Typing restores the
     * previous typing transaction".
     */
    fun recordInsertion(text: String, contextBefore: String) {
        if (!enabled || text.isEmpty()) return
        closeDeleteGroup()
        push(
            undoStack,
            TextEditTransaction(
                type = TextEditType.INSERT,
                text = text,
                contextBefore = contextBefore.takeLast(CONTEXT_WINDOW),
                timestampMs = clock()
            )
        )
        redoStack.clear()
    }

    /**
     * Records a deletion of [deletedText] (grapheme cluster, whole selection, or word).
     * While a delete group is open (continuous Backspace hold), deletions merge into one
     * transaction so a single Undo restores everything deleted during that hold.
     */
    fun recordDeletion(deletedText: String, contextBefore: String) {
        if (!enabled || deletedText.isEmpty()) return
        val boundedContext = contextBefore.takeLast(CONTEXT_WINDOW)
        if (deleteGroupOpen && undoStack.isNotEmpty()) {
            val last = undoStack.last()
            if (last.type == TextEditType.DELETE) {
                // Prepend: earlier deletions happened further right in the original text.
                undoStack.removeLast()
                push(
                    undoStack,
                    last.copy(
                        text = deletedText + last.text,
                        contextBefore = boundedContext,
                        timestampMs = clock()
                    )
                )
                redoStack.clear()
                return
            }
        }
        push(
            undoStack,
            TextEditTransaction(
                type = TextEditType.DELETE,
                text = deletedText,
                contextBefore = boundedContext,
                timestampMs = clock()
            )
        )
        redoStack.clear()
    }

    /**
     * Records a replacement of [oldText] with [newText] at the cursor (e.g. the
     * Shift selection case-cycle transform) as ONE undo step.
     */
    fun recordReplacement(oldText: String, newText: String, contextBefore: String) {
        if (!enabled || (oldText.isEmpty() && newText.isEmpty())) return
        if (oldText == newText) return
        closeDeleteGroup()
        push(
            undoStack,
            TextEditTransaction(
                type = TextEditType.REPLACE,
                text = newText,
                contextBefore = contextBefore.takeLast(CONTEXT_WINDOW),
                timestampMs = clock(),
                replacedText = oldText
            )
        )
        redoStack.clear()
    }

    /** Starts grouping subsequent deletions into one undo transaction (hold repeat). */
    fun openDeleteGroup() {
        deleteGroupOpen = true
    }

    /** Ends delete grouping; the merged transaction stays as one undo step. */
    fun closeDeleteGroup() {
        deleteGroupOpen = false
    }

    fun canUndo(target: InputTarget): Boolean {
        pruneExpired()
        val tx = undoStack.lastOrNull() ?: return false
        return validateForUndo(tx, target)
    }

    fun canRedo(target: InputTarget): Boolean {
        pruneExpired()
        val tx = redoStack.lastOrNull() ?: return false
        return validateForRedo(tx, target)
    }

    /**
     * Reverses the most recent transaction when the editor context still matches.
     * @return true when an undo was applied; false when history is empty or unsafe.
     */
    fun undo(target: InputTarget): Boolean {
        if (!enabled) return false
        pruneExpired()
        closeDeleteGroup()
        val tx = undoStack.lastOrNull() ?: return false
        if (!validateForUndo(tx, target)) {
            // Unsafe restore: drop the mismatching transaction instead of corrupting text.
            undoStack.removeLast()
            return false
        }
        undoStack.removeLast()
        target.beginBatchEdit()
        val applied = try {
            when (tx.type) {
                TextEditType.INSERT -> target.deleteSurroundingText(tx.text.length, 0)
                TextEditType.DELETE -> target.sendText(tx.text)
                TextEditType.REPLACE ->
                    target.deleteSurroundingText(tx.text.length, 0) && target.sendText(tx.replacedText)
            }
        } finally {
            target.endBatchEdit()
        }
        if (applied) {
            redoStack.addLast(tx)
        }
        return applied
    }

    /**
     * Re-applies the most recently undone transaction when the editor context still matches.
     * @return true when a redo was applied; false when history is empty or unsafe.
     */
    fun redo(target: InputTarget): Boolean {
        if (!enabled) return false
        pruneExpired()
        val tx = redoStack.lastOrNull() ?: return false
        if (!validateForRedo(tx, target)) {
            redoStack.removeLast()
            return false
        }
        redoStack.removeLast()
        target.beginBatchEdit()
        val applied = try {
            when (tx.type) {
                TextEditType.INSERT -> target.sendText(tx.text)
                TextEditType.DELETE -> target.deleteSurroundingText(tx.text.length, 0)
                TextEditType.REPLACE ->
                    target.deleteSurroundingText(tx.replacedText.length, 0) && target.sendText(tx.text)
            }
        } finally {
            target.endBatchEdit()
        }
        if (applied) {
            undoStack.addLast(tx)
        }
        return applied
    }

    /** Drops all history (field switch, app switch, incognito, user "clear"). */
    fun clear() {
        undoStack.clear()
        redoStack.clear()
        deleteGroupOpen = false
    }

    fun undoDepth(): Int = undoStack.size

    fun redoDepth(): Int = redoStack.size

    /**
     * Called when the cursor moved without this keyboard performing the move: any
     * transaction whose edit-site context can no longer be confirmed is dropped.
     */
    fun onExternalCursorMove(target: InputTarget) {
        pruneExpired()
        while (undoStack.isNotEmpty() && !validateForUndo(undoStack.last(), target)) {
            undoStack.removeLast()
        }
        while (redoStack.isNotEmpty() && !validateForRedo(redoStack.last(), target)) {
            redoStack.removeLast()
        }
    }

    // --- validation -------------------------------------------------------------

    /** Undo is safe when the live text before the cursor still equals the recorded post-edit state. */
    private fun validateForUndo(tx: TextEditTransaction, target: InputTarget): Boolean {
        val expected = when (tx.type) {
            // After an insert or replace, the cursor sits after the new text.
            TextEditType.INSERT, TextEditType.REPLACE -> tx.contextBefore + tx.text
            // After a delete, the cursor sits right after the remaining context.
            TextEditType.DELETE -> tx.contextBefore
        }
        return contextMatches(target, expected)
    }

    /** Redo is safe when the live text before the cursor equals the post-undo state. */
    private fun validateForRedo(tx: TextEditTransaction, target: InputTarget): Boolean {
        val expected = when (tx.type) {
            // After undoing an insert, the inserted text is gone again.
            TextEditType.INSERT -> tx.contextBefore
            // After undoing a delete, the deleted text is back before the cursor.
            TextEditType.DELETE -> tx.contextBefore + tx.text
            // After undoing a replace, the original text is back before the cursor.
            TextEditType.REPLACE -> tx.contextBefore + tx.replacedText
        }
        return contextMatches(target, expected)
    }

    private fun contextMatches(target: InputTarget, expected: String): Boolean {
        val live = target.getTextBeforeCursor(expected.length + CONTEXT_WINDOW) ?: return expected.isEmpty()
        return live.endsWith(expected)
    }

    private fun push(stack: ArrayDeque<TextEditTransaction>, tx: TextEditTransaction) {
        stack.addLast(tx)
        while (stack.size > MAX_ENTRIES) {
            stack.removeFirst()
        }
    }

    private fun pruneExpired() {
        val now = clock()
        while (undoStack.isNotEmpty() && now - undoStack.first().timestampMs > MAX_AGE_MS) {
            undoStack.removeFirst()
        }
        while (redoStack.isNotEmpty() && now - redoStack.first().timestampMs > MAX_AGE_MS) {
            redoStack.removeFirst()
        }
    }

    companion object {
        /** Bounded context window around the edit site (docs/23 §12: windowed, never full doc). */
        const val CONTEXT_WINDOW = 64

        /** Ring-buffer cap (docs/23 §12: max 50 ops). */
        const val MAX_ENTRIES = 50

        /** Age cap (docs/23 §12: or 10 min, whichever first). */
        const val MAX_AGE_MS = 10L * 60L * 1000L
    }
}
