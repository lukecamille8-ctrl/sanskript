package app.sanskript.keyboardview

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

        val selected = manager.selectOption(0)
        assertEquals("é", selected)
        assertFalse(manager.isShowing)
    }

    @Test
    fun invalidSelectionReturnsNull() {
        manager.showPopup("a", listOf("á"))
        val selected = manager.selectOption(5)
        assertNull(selected)
    }
}
