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
}
