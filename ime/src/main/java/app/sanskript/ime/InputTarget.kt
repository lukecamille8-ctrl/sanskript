package app.sanskript.ime

/** Receives keyboard input without exposing Android editor APIs to keyboard UI code. */
interface InputTarget {
    /** Commits [text] to the active editor. */
    fun sendText(text: String): Boolean

    /** Deletes one user-perceived grapheme cluster immediately before the cursor; an active text selection is cleared whole. */
    fun deleteBackward(): Boolean

    /**
     * Deletes one user-perceived grapheme cluster before the cursor (or the whole active
     * selection once) and returns the exact deleted text, or `null` if nothing was deleted.
     */
    fun deleteGraphemeBackwardWithText(): String? {
        val selected = getSelectedText()
        if (!selected.isNullOrEmpty()) {
            return if (deleteBackward()) selected else null
        }
        val before = getTextBeforeCursor(GRAPHEME_SCAN_LENGTH)
        if (before.isNullOrEmpty()) {
            return if (deleteBackward()) "" else null
        }
        val start = GraphemeUtils.previousGraphemeBoundary(before, before.length)
        val count = before.length - start
        if (count <= 0) return null
        val deleted = before.substring(start)
        return if (deleteSurroundingText(count, 0)) deleted else null
    }

    /** Deletes the word (and trailing separator) immediately before the cursor, or active selection whole. */
    fun deleteWordBefore(): Boolean {
        val selected = getSelectedText()
        if (!selected.isNullOrEmpty()) {
            return deleteBackward()
        }
        val before = getTextBeforeCursor(WORD_SCAN_LENGTH) ?: return false
        val count = GraphemeUtils.precedingWordDeleteLength(before)
        if (count == 0) return false
        beginBatchEdit()
        return try {
            deleteSurroundingText(count, 0)
        } finally {
            endBatchEdit()
        }
    }

    /**
     * Deletes the word immediately before the cursor (or active selection whole) and
     * returns the exact deleted text for undo history, or `null` if nothing was deleted.
     */
    fun deleteWordBeforeWithText(): String? {
        val selected = getSelectedText()
        if (!selected.isNullOrEmpty()) {
            beginBatchEdit()
            return try {
                if (deleteBackward()) selected else null
            } finally {
                endBatchEdit()
            }
        }
        val before = getTextBeforeCursor(WORD_SCAN_LENGTH) ?: return null
        val count = GraphemeUtils.precedingWordDeleteLength(before)
        if (count <= 0) return null
        val deleted = before.substring(before.length - count)
        beginBatchEdit()
        return try {
            if (deleteSurroundingText(count, 0)) deleted else null
        } finally {
            endBatchEdit()
        }
    }

    /** Deletes [leftLength] characters before and [rightLength] characters after the cursor. */
    fun deleteSurroundingText(leftLength: Int, rightLength: Int): Boolean = false

    /** Starts an atomic batch edit on the host editor when supported. */
    fun beginBatchEdit(): Boolean = false

    /** Ends an atomic batch edit on the host editor when supported. */
    fun endBatchEdit(): Boolean = false

    /** Performs the active editor's Enter action. */
    fun commitEnter(): Boolean

    /**
     * Executes the resolved Enter action ([EnterAction]) for the active editor.
     * Default delegates to [commitEnter] so existing fakes keep their behavior.
     */
    fun performEnter(action: EnterAction): Boolean = commitEnter()

    /** Commits one space to the active editor. */
    fun commitSpace(): Boolean

    /** Moves the cursor left by one character. */
    fun moveLeft(): Boolean

    /** Moves the cursor right by one character. */
    fun moveRight(): Boolean

    /** Moves the cursor up one line. */
    fun moveUp(): Boolean

    /** Moves the cursor down one line. */
    fun moveDown(): Boolean

    /** Returns currently selected text in active editor, or null if no text is selected. */
    fun getSelectedText(): String? = null

    /** Replaces currently selected text with [transformedText]. */
    fun replaceSelectedText(transformedText: String): Boolean = false

    /** Returns text immediately before the cursor, or null. */
    fun getTextBeforeCursor(n: Int): String? = null

    /** Returns text immediately after the cursor, or null. */
    fun getTextAfterCursor(n: Int): String? = null

    /** Determines if the current cursor position warrants sentence auto-capitalization. */
    fun shouldAutoCapitalize(): Boolean {
        val text = getTextBeforeCursor(3) ?: return true
        if (text.isEmpty()) return true
        val trimmed = text.trimEnd()
        if (trimmed.isEmpty()) return true
        val lastChar = trimmed.last()
        return (lastChar == '.') || (lastChar == '!') || (lastChar == '?') || (lastChar == '\n')
    }

    private companion object {
        /** Characters scanned back when resolving the word before the cursor. */
        const val WORD_SCAN_LENGTH = 64

        /** UTF-16 code units scanned back to capture even multi-person ZWJ / flag-tag emoji. */
        const val GRAPHEME_SCAN_LENGTH = 64
    }
}

/**
 * Adapts the active Android input connection to [InputTarget].
 *
 * @param inputConnection Provides the current editor connection.
 * @param enterAction Legacy fallback used only by [InputTarget.commitEnter]; the
 *   spec'd path is [InputTarget.performEnter], which needs no service access.
 */
class InputConnectionTarget(
    private val inputConnection: () -> android.view.inputmethod.InputConnection?,
    private val enterAction: () -> Boolean = { false },
) : InputTarget {
    override fun sendText(text: String): Boolean =
        inputConnection()?.commitText(text, 1) ?: false

    override fun deleteBackward(): Boolean {
        val conn = inputConnection() ?: return false
        val selected = conn.getSelectedText(0)
        if (!selected.isNullOrEmpty()) {
            // A text selection is removed whole (owner request): backspace clears it in
            // one step instead of deleting a single character before the cursor.
            return conn.commitText("", 1)
        }
        val before = conn.getTextBeforeCursor(GRAPHEME_SCAN_LENGTH, 0)
        if (!before.isNullOrEmpty()) {
            val start = GraphemeUtils.previousGraphemeBoundary(before.toString(), before.length)
            val unitsToDelete = before.length - start
            if (unitsToDelete > 0) {
                conn.beginBatchEdit()
                return try {
                    conn.deleteSurroundingText(unitsToDelete, 0)
                } finally {
                    conn.endBatchEdit()
                }
            }
        }
        return conn.deleteSurroundingText(1, 0)
    }

    override fun deleteGraphemeBackwardWithText(): String? {
        val conn = inputConnection() ?: return null
        val selected = conn.getSelectedText(0)
        if (!selected.isNullOrEmpty()) {
            val text = selected.toString()
            return if (conn.commitText("", 1)) text else null
        }
        val before = conn.getTextBeforeCursor(GRAPHEME_SCAN_LENGTH, 0)
        if (!before.isNullOrEmpty()) {
            val text = before.toString()
            val start = GraphemeUtils.previousGraphemeBoundary(text, text.length)
            val unitsToDelete = text.length - start
            if (unitsToDelete > 0) {
                val deleted = text.substring(start)
                conn.beginBatchEdit()
                return try {
                    if (conn.deleteSurroundingText(unitsToDelete, 0)) deleted else null
                } finally {
                    conn.endBatchEdit()
                }
            }
        }
        return if (conn.deleteSurroundingText(1, 0)) "" else null
    }

    override fun deleteSurroundingText(leftLength: Int, rightLength: Int): Boolean =
        inputConnection()?.deleteSurroundingText(leftLength, rightLength) ?: false

    override fun beginBatchEdit(): Boolean =
        inputConnection()?.beginBatchEdit() ?: false

    override fun endBatchEdit(): Boolean =
        inputConnection()?.endBatchEdit() ?: false

    override fun commitEnter(): Boolean =
        enterAction() || sendText("\n")

    /**
     * Executes exactly one Enter action against the editor (spec: no duplicate
     * submissions, no text loss):
     * - NEWLINE commits `"\n"` (supports consecutive newlines; cursor moves after it);
     * - editor actions finish composing first, then `performEditorAction` fires the
     *   action the host configured — never a second, inferred one;
     * - KEY_EVENT sends a real `KEYCODE_ENTER` down/up pair and lets the editor decide.
     */
    override fun performEnter(action: EnterAction): Boolean {
        val conn = inputConnection() ?: return false
        return when (action) {
            EnterAction.NEWLINE -> conn.commitText("\n", 1)
            EnterAction.SEND,
            EnterAction.SEARCH,
            EnterAction.DONE,
            EnterAction.NEXT,
            EnterAction.GO,
            EnterAction.PREVIOUS -> {
                conn.finishComposingText()
                conn.performEditorAction(action.editorActionId())
            }
            EnterAction.KEY_EVENT -> {
                conn.finishComposingText()
                val down = conn.sendKeyEvent(
                    android.view.KeyEvent(
                        android.view.KeyEvent.ACTION_DOWN,
                        android.view.KeyEvent.KEYCODE_ENTER
                    )
                )
                val up = conn.sendKeyEvent(
                    android.view.KeyEvent(
                        android.view.KeyEvent.ACTION_UP,
                        android.view.KeyEvent.KEYCODE_ENTER
                    )
                )
                down || up
            }
        }
    }

    override fun commitSpace(): Boolean = sendText(" ")

    override fun moveLeft(): Boolean =
        inputConnection()?.sendKeyEvent(android.view.KeyEvent(android.view.KeyEvent.ACTION_DOWN, android.view.KeyEvent.KEYCODE_DPAD_LEFT)) ?: false

    override fun moveRight(): Boolean =
        inputConnection()?.sendKeyEvent(android.view.KeyEvent(android.view.KeyEvent.ACTION_DOWN, android.view.KeyEvent.KEYCODE_DPAD_RIGHT)) ?: false

    override fun moveUp(): Boolean =
        inputConnection()?.sendKeyEvent(android.view.KeyEvent(android.view.KeyEvent.ACTION_DOWN, android.view.KeyEvent.KEYCODE_DPAD_UP)) ?: false

    override fun moveDown(): Boolean =
        inputConnection()?.sendKeyEvent(android.view.KeyEvent(android.view.KeyEvent.ACTION_DOWN, android.view.KeyEvent.KEYCODE_DPAD_DOWN)) ?: false

    override fun getSelectedText(): String? =
        inputConnection()?.getSelectedText(0)?.toString()

    override fun replaceSelectedText(transformedText: String): Boolean {
        val conn = inputConnection() ?: return false
        val selected = conn.getSelectedText(0)
        if (selected.isNullOrEmpty()) return false
        return conn.commitText(transformedText, 1)
    }

    override fun getTextBeforeCursor(n: Int): String? =
        inputConnection()?.getTextBeforeCursor(n, 0)?.toString()

    override fun getTextAfterCursor(n: Int): String? =
        inputConnection()?.getTextAfterCursor(n, 0)?.toString()

    private companion object {
        const val GRAPHEME_SCAN_LENGTH = 64
    }
}

/** Maps an [EnterAction] to its `EditorInfo` action id (KEY_EVENT has none). */
fun EnterAction.editorActionId(): Int = when (this) {
    EnterAction.SEND -> android.view.inputmethod.EditorInfo.IME_ACTION_SEND
    EnterAction.SEARCH -> android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH
    EnterAction.DONE -> android.view.inputmethod.EditorInfo.IME_ACTION_DONE
    EnterAction.NEXT -> android.view.inputmethod.EditorInfo.IME_ACTION_NEXT
    EnterAction.GO -> android.view.inputmethod.EditorInfo.IME_ACTION_GO
    EnterAction.PREVIOUS -> android.view.inputmethod.EditorInfo.IME_ACTION_PREVIOUS
    EnterAction.NEWLINE, EnterAction.KEY_EVENT ->
        android.view.inputmethod.EditorInfo.IME_ACTION_NONE
}
