package app.sanskript.keyboardview

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class RowCollapseTest {

    private lateinit var state: RowCollapseState

    @Before
    fun setUp() {
        state = RowCollapseState()
    }

    @Test
    fun toggleIndividualRows() {
        assertFalse(state.isR1Collapsed)
        state.toggleRow(1)
        assertTrue(state.isR1Collapsed)
        state.toggleRow(1)
        assertFalse(state.isR1Collapsed)
    }

    @Test
    fun collapseAndRestoreAll() {
        state.collapseAll()
        assertTrue(state.isAllCollapsed)
        state.restoreAll()
        assertFalse(state.isAllCollapsed)
    }
}
