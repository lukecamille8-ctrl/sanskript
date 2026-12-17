package app.sanskript.keyboardview

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BackspaceEditingMenuTest {

    @Test
    fun menuShowsFixedOrderWithDisabledStates() {
        val menu = BackspaceEditingMenu()
        menu.show(canUndo = true, canRedo = false)

        assertTrue(menu.isShowing)
        assertEquals(
            listOf(BackspaceMenuAction.UNDO, BackspaceMenuAction.REDO, BackspaceMenuAction.DELETE_WORD),
            menu.items.map { it.action }
        )
        assertTrue(menu.items[0].enabled)
        assertFalse(menu.items[1].enabled)
        assertTrue(menu.items[2].enabled)
        // No pre-selection: releasing without sliding never fires a random action.
        assertEquals(-1, menu.selectedIndex)
        assertNull(menu.selectedEnabledItem())
    }

    @Test
    fun disabledChipsNeverExecute() {
        val menu = BackspaceEditingMenu()
        menu.show(canUndo = false, canRedo = false)

        menu.updateSelection(0)
        assertNull(menu.selectedEnabledItem())
        menu.updateSelection(1)
        assertNull(menu.selectedEnabledItem())
        menu.updateSelection(2)
        assertEquals(BackspaceMenuAction.DELETE_WORD, menu.selectedEnabledItem()?.action)
    }

    @Test
    fun enabledUndoIsSelectable() {
        val menu = BackspaceEditingMenu()
        menu.show(canUndo = true, canRedo = true)
        menu.updateSelection(0)
        assertEquals(BackspaceMenuAction.UNDO, menu.selectedEnabledItem()?.action)
        menu.updateSelection(1)
        assertEquals(BackspaceMenuAction.REDO, menu.selectedEnabledItem()?.action)
    }

    @Test
    fun outOfRangeSelectionIsIgnoredAndDismissClears() {
        val menu = BackspaceEditingMenu()
        menu.show(canUndo = true, canRedo = true)
        menu.updateSelection(9)
        assertEquals(-1, menu.selectedIndex)

        menu.updateSelection(0)
        menu.dismiss()
        assertFalse(menu.isShowing)
        assertTrue(menu.items.isEmpty())
        assertEquals(-1, menu.selectedIndex)
        assertNull(menu.selectedEnabledItem())
    }

    @Test
    fun selectionUpdatesOnlyWhileShowing() {
        val menu = BackspaceEditingMenu()
        menu.updateSelection(0)
        assertEquals(-1, menu.selectedIndex)
    }
}
