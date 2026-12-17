package app.sanskript.keyboardview

/** Actions offered by the Backspace Mini Editing Center (owner spec §2). */
enum class BackspaceMenuAction {
    UNDO,
    REDO,
    DELETE_WORD
}

/** One menu row: the action plus whether it can execute right now. */
data class BackspaceMenuItem(
    val action: BackspaceMenuAction,
    val enabled: Boolean
)

/**
 * Pure state holder for the floating Backspace editing menu (owner spec §7: compact
 * floating action chips with recognizable icons, text labels, and disabled states for
 * unavailable Undo/Redo). Labels and icons live in the view layer (strings.xml +
 * [KeyGlyphPainter]); this class only owns ordering, visibility, and selection.
 *
 * Fixed display order per owner spec §2: Undo, Redo, Delete Word. Delete Word is always
 * available (it is a no-op when there is nothing to delete); Undo/Redo reflect the
 * validated history state captured when the menu opens.
 */
class BackspaceEditingMenu {

    var isShowing: Boolean = false
        private set

    var items: List<BackspaceMenuItem> = emptyList()
        private set

    var selectedIndex: Int = -1
        private set

    /**
     * Opens the menu with the current history availability.
     * No item is pre-selected: releasing without sliding onto a chip keeps the menu
     * open for tapping (owner spec: chips are tappable), while sliding commits.
     */
    fun show(canUndo: Boolean, canRedo: Boolean) {
        items = listOf(
            BackspaceMenuItem(BackspaceMenuAction.UNDO, canUndo),
            BackspaceMenuItem(BackspaceMenuAction.REDO, canRedo),
            BackspaceMenuItem(BackspaceMenuAction.DELETE_WORD, true)
        )
        selectedIndex = -1
        isShowing = true
    }

    fun updateSelection(index: Int) {
        if (!isShowing) return
        selectedIndex = if (index in items.indices) index else -1
    }

    /** The selected item if it exists and is enabled; disabled chips never execute. */
    fun selectedEnabledItem(): BackspaceMenuItem? {
        if (!isShowing) return null
        val item = items.getOrNull(selectedIndex) ?: return null
        return if (item.enabled) item else null
    }

    fun dismiss() {
        isShowing = false
        items = emptyList()
        selectedIndex = -1
    }
}
