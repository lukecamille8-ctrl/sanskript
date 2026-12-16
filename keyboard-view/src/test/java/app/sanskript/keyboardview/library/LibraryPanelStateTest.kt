package app.sanskript.keyboardview.library

import app.sanskript.symbols.LibraryItem
import app.sanskript.symbols.LibraryTab
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Reducer tests for the UniversalLibraryPanel (CR-0011/ADR-0010). Covers the
 * two-library session isolation, search generation tagging, stale-result
 * rejection and the back order detail → search → close (master spec §2.1,
 * §6.6, §35.2).
 */
class LibraryPanelStateTest {

    private fun charItem(codePoint: Int = 0x221E): LibraryItem.Character =
        LibraryItem.Character(
            app.sanskript.symbols.CharacterEntry(
                codePoint = codePoint,
                payload = "∞",
                name = "INFINITY",
                generalCategory = "Sm",
                script = "Zyyy",
                block = "Mathematical Operators",
                aliases = emptyList(),
                age = "1.1",
                cls = app.sanskript.symbols.CharacterClass.SAFE,
            )
        )

    // -- open/close ----------------------------------------------------------------

    @Test
    fun `symbols key opens the characters tab`() {
        val state = LibraryPanelState().reduce(LibraryPanelState.Action.Open(LibraryTab.CHARACTERS))
        assertTrue(state.open)
        assertEquals(LibraryTab.CHARACTERS, state.activeTab)
        assertFalse(state.searchMode)
        assertNull(state.detail)
    }

    @Test
    fun `smiley key opens the visuals tab`() {
        val state = LibraryPanelState().reduce(LibraryPanelState.Action.Open(LibraryTab.VISUALS))
        assertTrue(state.open)
        assertEquals(LibraryTab.VISUALS, state.activeTab)
    }

    @Test
    fun `close clears transient results but keeps sessions`() {
        var state = LibraryPanelState().reduce(LibraryPanelState.Action.Open(LibraryTab.CHARACTERS))
        state = state.reduce(LibraryPanelState.Action.QueryChange("inf"))
        state = state.reduce(LibraryPanelState.Action.ResultsLoaded(listOf(charItem()), state.searchGeneration))
        state = state.reduce(LibraryPanelState.Action.Close)
        assertFalse(state.open)
        assertTrue(state.results.isEmpty())
        assertEquals("inf", state.sessions[LibraryTab.CHARACTERS]?.query)
    }

    // -- tab switching ----------------------------------------------------------------

    @Test
    fun `switching tabs keeps per-tab sessions and clears transient results`() {
        var state = LibraryPanelState().reduce(LibraryPanelState.Action.Open(LibraryTab.CHARACTERS))
        state = state.reduce(LibraryPanelState.Action.QueryChange("infinity"))
        state = state.reduce(LibraryPanelState.Action.ScrollTo(120f))
        state = state.reduce(LibraryPanelState.Action.SwitchTab(LibraryTab.VISUALS))
        assertEquals(LibraryTab.VISUALS, state.activeTab)
        assertEquals("", state.query)
        state = state.reduce(LibraryPanelState.Action.QueryChange("thumbs"))
        state = state.reduce(LibraryPanelState.Action.SwitchTab(LibraryTab.CHARACTERS))
        assertEquals("infinity", state.query)
        assertEquals(120f, state.scrollPx, 0.001f)
        assertEquals("thumbs", state.sessions[LibraryTab.VISUALS]?.query)
    }

    @Test
    fun `switching to the active tab is a no-op`() {
        val state = LibraryPanelState().reduce(LibraryPanelState.Action.Open(LibraryTab.CHARACTERS))
        assertSame(state, state.reduce(LibraryPanelState.Action.SwitchTab(LibraryTab.CHARACTERS)))
    }

    // -- search generations -------------------------------------------------------------

    @Test
    fun `query change bumps the generation and leaves search mode on dismiss`() {
        var state = LibraryPanelState().reduce(LibraryPanelState.Action.Open(LibraryTab.CHARACTERS))
        val before = state.searchGeneration
        state = state.reduce(LibraryPanelState.Action.SearchActivate)
        assertTrue(state.searchMode)
        state = state.reduce(LibraryPanelState.Action.QueryChange("in"))
        assertEquals(before + 1, state.searchGeneration)
        state = state.reduce(LibraryPanelState.Action.SearchDismiss)
        assertFalse(state.searchMode)
        assertEquals("in", state.query) // results for the typed query stay visible
    }

    @Test
    fun `identical query change does not bump the generation`() {
        var state = LibraryPanelState().reduce(LibraryPanelState.Action.Open(LibraryTab.CHARACTERS))
        state = state.reduce(LibraryPanelState.Action.QueryChange("inf"))
        val generation = state.searchGeneration
        state = state.reduce(LibraryPanelState.Action.QueryChange("inf"))
        assertEquals(generation, state.searchGeneration)
    }

    @Test
    fun `stale results are rejected by generation tag`() {
        var state = LibraryPanelState().reduce(LibraryPanelState.Action.Open(LibraryTab.CHARACTERS))
        state = state.reduce(LibraryPanelState.Action.QueryChange("in"))
        val staleGeneration = state.searchGeneration - 1
        state = state.reduce(
            LibraryPanelState.Action.ResultsLoaded(listOf(charItem(0x41)), staleGeneration)
        )
        assertTrue(state.results.isEmpty()) // stale response for a superseded query
        state = state.reduce(
            LibraryPanelState.Action.ResultsLoaded(listOf(charItem()), state.searchGeneration)
        )
        assertEquals(1, state.results.size)
        assertFalse(state.loading)
    }

    @Test
    fun `appends extend the result list for infinite scroll`() {
        var state = LibraryPanelState().reduce(LibraryPanelState.Action.Open(LibraryTab.CHARACTERS))
        state = state.reduce(LibraryPanelState.Action.ResultsLoaded(listOf(charItem()), 0))
        state = state.reduce(LibraryPanelState.Action.ResultsAppended(listOf(charItem(0x00B5))))
        assertEquals(2, state.results.size)
    }

    // -- detail and categories ------------------------------------------------------------

    @Test
    fun `category select bumps generation and repeated same select is a no-op`() {
        var state = LibraryPanelState().reduce(LibraryPanelState.Action.Open(LibraryTab.CHARACTERS))
        state = state.reduce(LibraryPanelState.Action.CategorySelect("math"))
        val generation = state.searchGeneration
        state = state.reduce(LibraryPanelState.Action.CategorySelect("math"))
        assertEquals(generation, state.searchGeneration)
        state = state.reduce(LibraryPanelState.Action.CategorySelect(null))
        assertEquals(generation + 1, state.searchGeneration)
    }

    @Test
    fun `detail open and close track the selected item`() {
        var state = LibraryPanelState().reduce(LibraryPanelState.Action.Open(LibraryTab.CHARACTERS))
        val item = charItem()
        state = state.reduce(LibraryPanelState.Action.DetailOpen(item))
        assertEquals(item, state.detail)
        state = state.reduce(LibraryPanelState.Action.DetailClose)
        assertNull(state.detail)
    }

    @Test
    fun `query change closes an open detail sheet`() {
        var state = LibraryPanelState().reduce(LibraryPanelState.Action.Open(LibraryTab.CHARACTERS))
        state = state.reduce(LibraryPanelState.Action.DetailOpen(charItem()))
        state = state.reduce(LibraryPanelState.Action.QueryChange("in"))
        assertNull(state.detail)
    }

    // -- back order -------------------------------------------------------------------

    @Test
    fun `back closes detail first`() {
        var state = LibraryPanelState().reduce(LibraryPanelState.Action.Open(LibraryTab.CHARACTERS))
        state = state.reduce(LibraryPanelState.Action.SearchActivate)
        state = state.reduce(LibraryPanelState.Action.DetailOpen(charItem()))
        val (next, consumed) = LibraryPanelState.handleBack(state)
        assertTrue(consumed)
        assertNull(next.detail)
        assertTrue(next.searchMode) // still in search mode
        assertTrue(next.open)
    }

    @Test
    fun `back then leaves search mode`() {
        var state = LibraryPanelState().reduce(LibraryPanelState.Action.Open(LibraryTab.CHARACTERS))
        state = state.reduce(LibraryPanelState.Action.SearchActivate)
        val (next, consumed) = LibraryPanelState.handleBack(state)
        assertTrue(consumed)
        assertFalse(next.searchMode)
        assertTrue(next.open)
    }

    @Test
    fun `back then closes the panel`() {
        val state = LibraryPanelState().reduce(LibraryPanelState.Action.Open(LibraryTab.CHARACTERS))
        val (next, consumed) = LibraryPanelState.handleBack(state)
        assertTrue(consumed)
        assertFalse(next.open)
    }

    @Test
    fun `back with the panel closed is not consumed`() {
        val state = LibraryPanelState()
        val (next, consumed) = LibraryPanelState.handleBack(state)
        assertFalse(consumed)
        assertEquals(state, next)
    }

    @Test
    fun `user state change bumps generation so badges re-resolve`() {
        var state = LibraryPanelState().reduce(LibraryPanelState.Action.Open(LibraryTab.CHARACTERS))
        val before = state.searchGeneration
        state = state.reduce(LibraryPanelState.Action.UserStateChanged(7))
        assertEquals(before + 1, state.searchGeneration)
    }

    private fun assertSame(expected: LibraryPanelState, actual: LibraryPanelState) {
        // Reference equality: the reducer must return the identical instance.
        assertTrue(expected === actual)
    }
}
