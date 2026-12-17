package app.sanskript.keyboardview

import app.sanskript.ime.EnterAction
import org.junit.Assert.assertEquals
import org.junit.Test

class ShiftAwareEnterDispatcherTest {

    @Test
    fun shiftOffDispatchesTheConfiguredActionExactlyOnce() {
        assertDispatch(
            state = ShiftCommandState(),
            configured = EnterAction.SEARCH,
            expectedAction = EnterAction.SEARCH,
            expectedMode = ShiftMode.OFF
        )
    }

    @Test
    fun commandModeExitsAndDispatchesTheConfiguredActionExactlyOnce() {
        val state = ShiftCommandState().apply { armCommandMode(true) }

        assertDispatch(
            state = state,
            configured = EnterAction.SEND,
            expectedAction = EnterAction.SEND,
            expectedMode = ShiftMode.OFF
        )
    }

    @Test
    fun oneShotShiftUsesNewlineAndIsConsumed() {
        val state = ShiftCommandState().apply { handleShiftTap(100L) }

        assertDispatch(
            state = state,
            configured = EnterAction.SEND,
            expectedAction = EnterAction.NEWLINE,
            expectedMode = ShiftMode.OFF
        )
    }

    @Test
    fun capsLockUsesNewlineAndPersists() {
        val state = ShiftCommandState().apply {
            handleShiftTap(100L)
            handleShiftTap(200L)
        }

        assertDispatch(
            state = state,
            configured = EnterAction.DONE,
            expectedAction = EnterAction.NEWLINE,
            expectedMode = ShiftMode.CAPS_LOCK
        )
    }

    private fun assertDispatch(
        state: ShiftCommandState,
        configured: EnterAction,
        expectedAction: EnterAction,
        expectedMode: ShiftMode
    ) {
        val actions = mutableListOf<EnterAction>()

        ShiftAwareEnterDispatcher.dispatch(state, configured) { action -> actions.add(action) }

        assertEquals(listOf(expectedAction), actions)
        assertEquals(expectedMode, state.mode)
    }
}
