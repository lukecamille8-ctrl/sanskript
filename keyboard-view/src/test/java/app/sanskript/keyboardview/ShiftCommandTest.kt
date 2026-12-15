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
    fun singleTapActivatesOneShot() {
        assertEquals(ShiftMode.OFF, state.mode)
        state.handleShiftTap(1000L)
        assertEquals(ShiftMode.ONE_SHOT, state.mode)
    }

    @Test
    fun doubleTapActivatesCapsLock() {
        assertEquals(ShiftMode.OFF, state.mode)
        state.handleShiftTap(1000L)
        assertEquals(ShiftMode.ONE_SHOT, state.mode)

        // Second tap within 300ms
        state.handleShiftTap(1150L)
        assertEquals(ShiftMode.CAPS_LOCK, state.mode)
    }

    @Test
    fun tapAfterDoubleTapTimeoutRevertsToOff() {
        state.handleShiftTap(1000L)
        assertEquals(ShiftMode.ONE_SHOT, state.mode)

        // Second tap after 500ms (exceeding double-tap threshold)
        state.handleShiftTap(1550L)
        assertEquals(ShiftMode.OFF, state.mode)
    }

    @Test
    fun singleTapOnCapsLockDeactivates() {
        state.handleShiftTap(1000L)
        state.handleShiftTap(1100L)
        assertEquals(ShiftMode.CAPS_LOCK, state.mode)

        state.handleShiftTap(2000L)
        assertEquals(ShiftMode.OFF, state.mode)
    }

    @Test
    fun letterComposedRevertsOneShotButNotCapsLock() {
        state.handleShiftTap(1000L)
        assertEquals(ShiftMode.ONE_SHOT, state.mode)
        state.handleLetterComposed()
        assertEquals(ShiftMode.OFF, state.mode)

        state.handleShiftTap(1000L)
        state.handleShiftTap(1100L)
        assertEquals(ShiftMode.CAPS_LOCK, state.mode)
        state.handleLetterComposed()
        assertEquals(ShiftMode.CAPS_LOCK, state.mode)
    }

    @Test
    fun autoCapitalizeTrigger() {
        assertEquals(ShiftMode.OFF, state.mode)
        state.triggerAutoCapitalize()
        assertEquals(ShiftMode.ONE_SHOT, state.mode)
    }

    @Test
    fun commandModeArming() {
        state.armCommandMode(true)
        assertEquals(ShiftMode.COMMAND_MODE, state.mode)
        state.armCommandMode(false)
        assertEquals(ShiftMode.OFF, state.mode)
    }
}
