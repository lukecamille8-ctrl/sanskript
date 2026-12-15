package app.sanskript.keyboardview

import app.sanskript.keyboardview.longpress.NumberContext
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class PopupManagerTest {

    private lateinit var manager: PopupManager

    @Before
    fun setUp() {
        manager = PopupManager()
    }

    @Test
    fun showPopupAndSelectOption() {
        assertFalse(manager.isShowing)
        manager.showPopup("e", listOf("é", "è", "ê"))
        assertTrue(manager.isShowing)
        assertEquals("e", manager.activeKeyId)
        assertEquals(3, manager.currentOptions.size)
        assertEquals(0, manager.selectedIndex)

        val selected = manager.selectOption(0)
        assertEquals("é", selected)
        assertFalse(manager.isShowing)
    }

    @Test
    fun updateSelectionAndSelectCurrentOption() {
        manager.showPopup("1", listOf("¹", "₁", "①"), initialIndex = 0, context = NumberContext.SCIENTIFIC)
        assertTrue(manager.isShowing)
        assertEquals(NumberContext.SCIENTIFIC, manager.activeContext)

        manager.updateSelection(1)
        assertEquals(1, manager.selectedIndex)

        val selected = manager.selectCurrentOption()
        assertEquals("₁", selected)
        assertFalse(manager.isShowing)
    }

    @Test
    fun invalidSelectionReturnsNull() {
        manager.showPopup("a", listOf("á"))
        val selected = manager.selectOption(5)
        assertNull(selected)
    }

    @Test
    fun negativeInitialIndexStartsWithNothingHighlightedSoPlainReleaseCancels() {
        // Long-press spec: releasing without sliding over an alternative must be a
        // predictable cancel, not an accidental commit of the first alternative.
        manager.showPopup("1", listOf("¹", "₁", "①"), initialIndex = -1)
        assertTrue(manager.isShowing)
        assertEquals(-1, manager.selectedIndex)
        assertNull(manager.selectCurrentOption())
        assertFalse(manager.isShowing)
    }
}
