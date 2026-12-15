package app.sanskript.ime

/** Receives keyboard input without exposing Android editor APIs to keyboard UI code. */
interface InputTarget {
    /** Commits [text] to the active editor. */
    fun sendText(text: String): Boolean

    /** Deletes one character immediately before the cursor; an active text selection is cleared whole. */
    fun deleteBackward(): Boolean

    /** Deletes the word immediately before the cursor (long-hold backspace acceleration). */
    fun deleteWordBefore(): Boolean {
        val before = getTextBeforeCursor(WORD_SCAN_LENGTH) ?: return false
        if (before.isEmpty()) return false
        var index = before.length
        var count = 0
        while (index > 0 && before[index - 1].isWhitespace()) {
            index--
            count++
        }
        while (index > 0 && !before[index - 1].isWhitespace()) {
            index--
            count++
        }
        if (count == 0) return false
        return deleteSurroundingText(count, 0)
    }

    /** Deletes [leftLength] characters before and [rightLength] characters after the cursor. */
    fun deleteSurroundingText(leftLength: Int, rightLength: Int): Boolean = false

    /** Performs the active editor's Enter action. */
    fun commitEnter(): Boolean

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
    }
}

/**
 * Adapts the active Android input connection to [InputTarget].
 *
 * @param inputConnection Provides the current editor connection.
 * @param enterAction Performs the active editor action, returning false when a newline should be inserted.
 */
class InputConnectionTarget(
    private val inputConnection: () -> android.view.inputmethod.InputConnection?,
    private val enterAction: () -> Boolean,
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
        return conn.deleteSurroundingText(1, 0)
    }

    override fun deleteSurroundingText(leftLength: Int, rightLength: Int): Boolean =
        inputConnection()?.deleteSurroundingText(leftLength, rightLength) ?: false

    override fun commitEnter(): Boolean =
        enterAction() || sendText("\n")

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
}
