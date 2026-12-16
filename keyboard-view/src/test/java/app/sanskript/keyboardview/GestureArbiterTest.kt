package app.sanskript.keyboardview

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class GestureArbiterTest {

    private lateinit var arbiter: GestureArbiter

    @Before
    fun setUp() {
        arbiter = GestureArbiter(touchSlopDp = 8f, holdDelayMs = 300L)
    }

    @Test
    fun tapGestureRecognizedCorrectly() {
        assertEquals(GestureState.DOWN, arbiter.onDown(10f, 10f, 0L))
        assertEquals(GestureState.TAP, arbiter.onUp(10f, 10f, 100L))
    }

    @Test
    fun holdGestureRecognizedAfterDelay() {
        assertEquals(GestureState.DOWN, arbiter.onDown(10f, 10f, 0L))
        assertEquals(GestureState.HOLD, arbiter.onMove(10f, 10f, 350L))
        assertEquals(GestureState.HOLD, arbiter.onUp(10f, 10f, 350L))
    }

    @Test
    fun releaseAfterHoldDelayWithoutIntermediateMoveCannotFallThroughAsTap() {
        arbiter.onDown(10f, 10f, 0L)

        assertEquals(GestureState.HOLD, arbiter.onUp(10f, 10f, 350L))
    }

    @Test
    fun updatedHoldDelayIsUsedForTheReleaseDecision() {
        arbiter.setHoldDelayMs(500L)
        arbiter.onDown(10f, 10f, 0L)

        assertEquals(GestureState.TAP, arbiter.onUp(10f, 10f, 350L))
    }

    @Test
    fun swipeRightRecognizedBeyondSlop() {
        assertEquals(GestureState.DOWN, arbiter.onDown(10f, 10f, 0L))
        assertEquals(GestureState.SWIPE_RIGHT, arbiter.onMove(50f, 10f, 50L))
        assertEquals(GestureState.SWIPE_RIGHT, arbiter.onUp(50f, 10f, 100L))
    }

    @Test
    fun movementPastEightDpSlopCannotBecomeHoldAfterTheHoldDelay() {
        assertEquals(GestureState.DOWN, arbiter.onDown(10f, 10f, 0L))
        assertEquals(GestureState.SWIPE_RIGHT, arbiter.onMove(19f, 10f, 250L))
        assertFalse(arbiter.onHold())
        assertEquals(GestureState.SWIPE_RIGHT, arbiter.onMove(19f, 10f, 600L))
        assertEquals(GestureState.SWIPE_RIGHT, arbiter.onUp(19f, 10f, 700L))
    }

    @Test
    fun movementAtTheConfiguredSlopBoundaryCanStillResolveAsAStationaryHold() {
        arbiter.onDown(10f, 10f, 0L)

        assertEquals(GestureState.HOLD, arbiter.onMove(18f, 10f, 350L))
    }

    @Test
    fun finalUpCoordinatesAlsoApplyTheSlopThreshold() {
        arbiter.onDown(10f, 10f, 0L)

        assertEquals(GestureState.SWIPE_RIGHT, arbiter.onUp(19f, 10f, 100L))
        assertTrue(arbiter.movedBeyondSlop)
    }

    @Test
    fun holdIsForwardOnlyAndPopupCanOwnThePointerAfterHold() {
        arbiter.onDown(10f, 10f, 0L)
        assertEquals(GestureState.HOLD, arbiter.onMove(10f, 10f, 350L))
        assertTrue(arbiter.onPopupOpened())
        assertEquals(GestureState.POPUP_SELECT, arbiter.onMove(40f, 10f, 400L))
        assertEquals(GestureState.POPUP_SELECT, arbiter.onUp(40f, 10f, 450L))
    }

    @Test
    fun cancelResetsTheArbiterBeforeTheNextPointerSequence() {
        val script = listOf(
            TouchScriptEvent("DOWN", 10f, 10f, 0L),
            TouchScriptEvent("CANCEL", 10f, 10f, 100L),
            TouchScriptEvent("DOWN", 20f, 20f, 200L),
            TouchScriptEvent("UP", 20f, 20f, 250L)
        )

        assertEquals(
            listOf(GestureState.DOWN, GestureState.CANCELLED, GestureState.DOWN, GestureState.TAP),
            arbiter.executeScript(script)
        )
        assertEquals(GestureState.IDLE, arbiter.currentState)
    }

    @Test
    fun touchScriptDslExecutionVerifiesSequence() {
        val script = listOf(
            TouchScriptEvent("DOWN", 10f, 10f, 0L),
            TouchScriptEvent("MOVE", 60f, 10f, 50L),
            TouchScriptEvent("UP", 60f, 10f, 100L)
        )
        val states = arbiter.executeScript(script)
        assertEquals(listOf(GestureState.DOWN, GestureState.SWIPE_RIGHT, GestureState.SWIPE_RIGHT), states)
    }
}
