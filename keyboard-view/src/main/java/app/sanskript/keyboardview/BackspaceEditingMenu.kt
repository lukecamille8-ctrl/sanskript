package app.sanskript.keyboardview

/** Actions available inside the Backspace Mini Editing Center menu. */
enum class BackspaceMenuAction {
    UNDO,
    REDO,
    DELETE_WORD
}

/**
 * Manages the floating contextual editing menu that opens when holding and swiping upward on Backspace.
 */
class BackspaceEditingMenu {

    var isShowing: Boolean = false
        private set

    var selectedAction: BackspaceMenuAction? = null
        private set

    fun show() {
        isShowing = true
        selectedAction = null
    }

    fun updateSelection(action: BackspaceMenuAction?) {
        if (isShowing) {
            selectedAction = action
        }
    }

    fun dismiss() {
        isShowing = false
        selectedAction = null
    }

    fun options(): List<BackspaceMenuAction> = listOf(
        BackspaceMenuAction.UNDO,
        BackspaceMenuAction.REDO,
        BackspaceMenuAction.DELETE_WORD
    )

    fun labelFor(action: BackspaceMenuAction): String = when (action) {
        BackspaceMenuAction.UNDO -> "↶ Undo"
        BackspaceMenuAction.REDO -> "↷ Redo"
        BackspaceMenuAction.DELETE_WORD -> "✂ Delete Word"
    }
}
