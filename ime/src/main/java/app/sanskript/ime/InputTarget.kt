package app.sanskript.ime

/** Receives keyboard input without exposing Android editor APIs to keyboard UI code. */
interface InputTarget {
    /** Commits [text] to the active editor. */
    fun sendText(text: String): Boolean

    /** Deletes one character immediately before the cursor. */
    fun deleteBackward(): Boolean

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
}

/**
 * Adapts the active Android input connection to [InputTarget].
 *
 * The enter action is supplied by the IME service so it can honor the editor's
 * configured action before falling back to inserting a newline.
 *
 * @param inputConnection Provides the current editor connection.
 * @param enterAction Performs the active editor action, returning false when a newline should be inserted.
 */
class InputConnectionTarget(
    private val inputConnection: () -> android.view.inputmethod.InputConnection?,
    private val enterAction: () -> Boolean
) : InputTarget {
    override fun sendText(text: String): Boolean =
        inputConnection()?.commitText(text, 1) ?: false

    override fun deleteBackward(): Boolean =
        inputConnection()?.deleteSurroundingText(1, 0) ?: false

    override fun commitEnter(): Boolean =
        if (enterAction()) true else sendText("\n")

    override fun commitSpace(): Boolean = sendText(" ")

    override fun moveLeft(): Boolean =
        inputConnection()?.sendKeyEvent(android.view.KeyEvent(android.view.KeyEvent.ACTION_DOWN, android.view.KeyEvent.KEYCODE_DPAD_LEFT)) ?: false

    override fun moveRight(): Boolean =
        inputConnection()?.sendKeyEvent(android.view.KeyEvent(android.view.KeyEvent.ACTION_DOWN, android.view.KeyEvent.KEYCODE_DPAD_RIGHT)) ?: false

    override fun moveUp(): Boolean =
        inputConnection()?.sendKeyEvent(android.view.KeyEvent(android.view.KeyEvent.ACTION_DOWN, android.view.KeyEvent.KEYCODE_DPAD_UP)) ?: false

    override fun moveDown(): Boolean =
        inputConnection()?.sendKeyEvent(android.view.KeyEvent(android.view.KeyEvent.ACTION_DOWN, android.view.KeyEvent.KEYCODE_DPAD_DOWN)) ?: false
}
