package app.sanskript.clipboard

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ClipboardPanelStateTest {

    @Test
    fun backHierarchyClosesSearchBeforePanel() {
        var now = 1_000_000L
        val manager = ClipboardManager(clock = { now })
        manager.addClip("Alpha")
        now += 1000L
        manager.addClip("Beta")

        var state = ClipboardPanelReducer.open(ClipboardPanelState(), manager)
        assertTrue(state.open)
        assertEquals(2, state.clips.size)

        state = ClipboardPanelReducer.toggleSearch(state, manager)
        state = ClipboardPanelReducer.updateQuery(state, "alp", manager)
        assertTrue(state.searchMode)
        assertEquals(1, state.clips.size)

        // First back exits search mode without closing panel.
        state = state.handleBack()!!
        assertTrue(state.open)
        assertFalse(state.searchMode)
        assertEquals("", state.query)

        // Second back closes the panel.
        state = state.handleBack()!!
        assertFalse(state.open)

        // Third back returns null so IME hides keyboard.
        assertNull(state.handleBack())
    }

    @Test
    fun privacyLockedHidesAllClips() {
        val manager = ClipboardManager()
        manager.addClip("Private note")

        val state = ClipboardPanelReducer.open(
            state = ClipboardPanelState(),
            manager = manager,
            privacyLocked = true,
            privacyMessage = "Clipboard disabled in private field"
        )
        assertTrue(state.privacyLocked)
        assertTrue(state.clips.isEmpty())
    }
}
