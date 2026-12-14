package app.sanskript.keyboardview

import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class ShiftCommandTest {

    private lateinit var state: ShiftCommandState

    @Before
    fun setUp() {
        state = ShiftCommandState()
    }

    @Test
    fun shiftTapCyclesThroughModes() {
        assertEquals(ShiftMode.OFF, state.mode)
        state.handleShiftTap()
        assertEquals(ShiftMode.ONE_SHOT, state.mode)
        state.handleLetterComposed()
        assertEquals(ShiftMode.OFF, state.mode)

        state.handleShiftTap()
        assertEquals(ShiftMode.ONE_SHOT, state.mode)
        state.handleShiftTap()
        assertEquals(ShiftMode.CAPS_LOCK, state.mode)
        state.handleShiftTap()
        assertEquals(ShiftMode.OFF, state.mode)
    }

    @Test
    fun commandModeArming() {
        state.armCommandMode(true)
        assertEquals(ShiftMode.COMMAND_MODE, state.mode)
        state.armCommandMode(false)
        assertEquals(ShiftMode.OFF, state.mode)
    }
}
