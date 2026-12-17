package app.sanskript.keyboardview

import app.sanskript.ime.InputTarget
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Simulated editor: a text buffer with a cursor and an optional [selectionStart, cursor)
 * selection, honoring the same contract as [app.sanskript.ime.InputConnectionTarget].
 */
internal class BufferInputTarget(initial: String = "") : InputTarget {
    val buffer = StringBuilder(initial)
    var cursor: Int = initial.length
    var selectionStart: Int = -1
    var batchDepth = 0
        private set

    override fun sendText(text: String): Boolean {
        clearSelectionReplacingWith("")
        buffer.insert(cursor, text)
        cursor += text.length
        return true
    }

    override fun deleteBackward(): Boolean {
        if (selectionStart in 0 until cursor) {
            clearSelectionReplacingWith("")
            return true
        }
        return deleteSurroundingText(1, 0)
    }

    override fun deleteSurroundingText(leftLength: Int, rightLength: Int): Boolean {
        if (leftLength > cursor) return false
        val right = rightLength.coerceAtMost(buffer.length - cursor)
        buffer.delete(cursor - leftLength, cursor + right)
        cursor -= leftLength
        return true
    }

    override fun getSelectedText(): String? =
        if (selectionStart in 0 until cursor) buffer.substring(selectionStart, cursor) else null

    override fun replaceSelectedText(transformedText: String): Boolean {
        if (selectionStart !in 0 until cursor) return false
        clearSelectionReplacingWith(transformedText)
        return true
    }

    override fun getTextBeforeCursor(n: Int): String? =
        buffer.substring(maxOf(0, cursor - n), cursor)

    override fun getTextAfterCursor(n: Int): String? =
        buffer.substring(cursor, minOf(buffer.length, cursor + n))

    override fun commitEnter(): Boolean = sendText("\n")

    override fun commitSpace(): Boolean = sendText(" ")

    override fun moveLeft(): Boolean {
        if (cursor <= 0) return false
        cursor--
        return true
    }

    override fun moveRight(): Boolean {
        if (cursor >= buffer.length) return false
        cursor++
        return true
    }

    override fun moveUp(): Boolean = true

    override fun moveDown(): Boolean = true

    override fun beginBatchEdit(): Boolean {
        batchDepth++
        return true
    }

    override fun endBatchEdit(): Boolean {
        batchDepth--
        return true
    }

    fun selectRange(start: Int, end: Int) {
        selectionStart = start
        cursor = end
    }

    override fun toString(): String = buffer.toString()

    private fun clearSelectionReplacingWith(replacement: String) {
        if (selectionStart in 0 until cursor) {
            buffer.delete(selectionStart, cursor)
            cursor = selectionStart
            selectionStart = -1
        }
        if (replacement.isNotEmpty()) {
            buffer.insert(cursor, replacement)
            cursor += replacement.length
        }
    }
}

class EditingHistoryTrackerTest {

    private var now = 1_000_000L
    private fun tracker() = EditingHistoryTracker(clock = { now })

    /** Types [text] into [target] and records it exactly like KeyboardView does. */
    private fun typeAndRecord(target: BufferInputTarget, tracker: EditingHistoryTracker, text: String) {
        target.sendText(text)
        val before = target.getTextBeforeCursor(EditingHistoryTracker.CONTEXT_WINDOW + text.length).orEmpty()
        val context = if (before.endsWith(text)) before.substring(0, before.length - text.length) else before
        tracker.recordInsertion(text, context)
    }

    /** Deletes one grapheme via the InputTarget default and records it like KeyboardView. */
    private fun deleteAndRecord(target: BufferInputTarget, tracker: EditingHistoryTracker) {
        val deleted = target.deleteGraphemeBackwardWithText()
        if (deleted != null && deleted.isNotEmpty()) {
            val context = target.getTextBeforeCursor(EditingHistoryTracker.CONTEXT_WINDOW).orEmpty()
            tracker.recordDeletion(deleted, context)
        }
    }

    @Test
    fun undoInsertRemovesItAndRedoRestoresIt() {
        val target = BufferInputTarget()
        val tracker = tracker()

        typeAndRecord(target, tracker, "Hello")
        assertEquals("Hello", target.toString())
        assertTrue(tracker.canUndo(target))

        assertTrue(tracker.undo(target))
        assertEquals("", target.toString())
        assertTrue(tracker.canRedo(target))

        assertTrue(tracker.redo(target))
        assertEquals("Hello", target.toString())
        assertEquals(0, target.batchDepth) // batch edits balanced
    }

    @Test
    fun undoDeleteRestoresDeletedText() {
        val target = BufferInputTarget("Sanskript")
        val tracker = tracker()

        deleteAndRecord(target, tracker)
        assertEquals("Sanskrip", target.toString())

        assertTrue(tracker.undo(target))
        assertEquals("Sanskript", target.toString())
    }

    @Test
    fun oneHoldDeletingTenCharsIsOneUndoTransaction() {
        val target = BufferInputTarget("0123456789")
        val tracker = tracker()

        tracker.openDeleteGroup()
        repeat(10) { deleteAndRecord(target, tracker) }
        tracker.closeDeleteGroup()

        assertEquals("", target.toString())
        assertEquals(1, tracker.undoDepth())

        assertTrue(tracker.undo(target))
        assertEquals("0123456789", target.toString())
    }

    @Test
    fun separateTapsAreSeparateUndoSteps() {
        val target = BufferInputTarget("abc")
        val tracker = tracker()

        deleteAndRecord(target, tracker)
        deleteAndRecord(target, tracker)
        assertEquals("a", target.toString())
        assertEquals(2, tracker.undoDepth())

        assertTrue(tracker.undo(target))
        assertEquals("ab", target.toString())
        assertTrue(tracker.undo(target))
        assertEquals("abc", target.toString())
    }

    @Test
    fun newEditAfterUndoClearsRedo() {
        val target = BufferInputTarget()
        val tracker = tracker()

        typeAndRecord(target, tracker, "one")
        typeAndRecord(target, tracker, "two")
        assertTrue(tracker.undo(target))
        assertEquals("one", target.toString())
        assertTrue(tracker.canRedo(target))

        typeAndRecord(target, tracker, "three")
        assertFalse(tracker.canRedo(target))
        assertEquals("onethree", target.toString())
    }

    @Test
    fun externalCursorMoveInvalidatesUnsafeUndo() {
        val target = BufferInputTarget()
        val tracker = tracker()

        typeAndRecord(target, tracker, "Hello")
        // User taps elsewhere in the host editor: cursor moves without our knowledge.
        target.cursor = 2

        assertFalse(tracker.canUndo(target))
        assertFalse(tracker.undo(target))
        assertEquals("Hello", target.toString()) // document untouched, nothing corrupted
    }

    @Test
    fun externalTextChangeInvalidatesUnsafeUndo() {
        val target = BufferInputTarget()
        val tracker = tracker()

        typeAndRecord(target, tracker, "Hello")
        // Host app modifies text behind our back.
        target.buffer.insert(target.cursor, " world")
        target.cursor += 6

        assertFalse(tracker.canUndo(target))
        assertFalse(tracker.undo(target))
        assertEquals("Hello world", target.toString())
    }

    @Test
    fun fieldSwitchClearsHistory() {
        val target = BufferInputTarget()
        val tracker = tracker()

        typeAndRecord(target, tracker, "Hello")
        tracker.clear()
        assertFalse(tracker.canUndo(target))
        assertFalse(tracker.undo(target))
    }

    @Test
    fun secureFieldDisablesTrackingAndUndo() {
        val target = BufferInputTarget()
        val tracker = tracker()

        tracker.setEnabled(false)
        typeAndRecord(target, tracker, "password")
        assertFalse(tracker.canUndo(target))
        assertFalse(tracker.undo(target))

        tracker.setEnabled(true)
        typeAndRecord(target, tracker, "safe")
        assertTrue(tracker.canUndo(target))
    }

    @Test
    fun replaceTransformIsOneUndoStep() {
        val target = BufferInputTarget("hello world")
        target.selectRange(0, 5)
        val tracker = tracker()

        val selected = target.getSelectedText()!!
        val transformed = selected.uppercase()
        val contextBefore = target.getTextBeforeCursor(EditingHistoryTracker.CONTEXT_WINDOW).orEmpty()
        target.replaceSelectedText(transformed)
        // Context for the replace is captured after the edit, minus the new text.
        val after = target.getTextBeforeCursor(
            EditingHistoryTracker.CONTEXT_WINDOW + transformed.length
        ).orEmpty()
        val context = if (after.endsWith(transformed)) after.substring(0, after.length - transformed.length) else contextBefore
        tracker.recordReplacement(selected, transformed, context)

        assertEquals("HELLO world", target.toString())
        assertEquals(1, tracker.undoDepth())

        assertTrue(tracker.undo(target))
        assertEquals("hello world", target.toString())
        assertTrue(tracker.redo(target))
        assertEquals("HELLO world", target.toString())
    }

    @Test
    fun selectionDeletedOnceIsRestoredByOneUndo() {
        val target = BufferInputTarget("Hello world")
        target.selectRange(6, 11)
        val tracker = tracker()

        val deleted = target.deleteGraphemeBackwardWithText()
        assertEquals("world", deleted)
        val context = target.getTextBeforeCursor(EditingHistoryTracker.CONTEXT_WINDOW).orEmpty()
        tracker.recordDeletion(deleted!!, context)

        assertEquals("Hello ", target.toString())
        assertTrue(tracker.undo(target))
        assertEquals("Hello world", target.toString())
    }

    @Test
    fun complexEmojiDeletesWholeAndUndoRestoresWhole() {
        val family = "\uD83D\uDC68\u200D\uD83D\uDC69\u200D\uD83D\uDC67\u200D\uD83D\uDC66"
        val target = BufferInputTarget("Hi $family")
        val tracker = tracker()

        deleteAndRecord(target, tracker)
        assertEquals("Hi ", target.toString())

        assertTrue(tracker.undo(target))
        assertEquals("Hi $family", target.toString())
    }

    @Test
    fun ringBufferCapsAtFiftyTransactions() {
        val target = BufferInputTarget()
        val tracker = tracker()

        repeat(60) { typeAndRecord(target, tracker, "x") }
        assertEquals(EditingHistoryTracker.MAX_ENTRIES, tracker.undoDepth())
    }

    @Test
    fun transactionsOlderThanTenMinutesExpire() {
        val target = BufferInputTarget()
        val tracker = tracker()

        typeAndRecord(target, tracker, "old")
        now += EditingHistoryTracker.MAX_AGE_MS + 1
        assertFalse(tracker.canUndo(target))
        assertFalse(tracker.undo(target))
    }

    @Test
    fun onExternalCursorMoveDropsOnlyUnsafeTransactions() {
        val target = BufferInputTarget()
        val tracker = tracker()

        typeAndRecord(target, tracker, "first")
        typeAndRecord(target, tracker, "second")
        // Host moved the cursor: both transactions are unsafe now.
        target.cursor = 3
        tracker.onExternalCursorMove(target)
        assertEquals(0, tracker.undoDepth())
    }

    @Test
    fun undoOnEmptyHistoryIsFalse() {
        val target = BufferInputTarget("text")
        val tracker = tracker()
        assertFalse(tracker.canUndo(target))
        assertFalse(tracker.undo(target))
        assertFalse(tracker.redo(target))
        assertEquals("text", target.toString())
    }
}
