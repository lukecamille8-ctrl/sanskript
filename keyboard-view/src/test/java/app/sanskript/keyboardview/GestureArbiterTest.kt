package app.sanskript.keyboardview

import org.junit.Assert.assertEquals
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
    fun swipeRightRecognizedBeyondSlop() {
        assertEquals(GestureState.DOWN, arbiter.onDown(10f, 10f, 0L))
        assertEquals(GestureState.SWIPE_RIGHT, arbiter.onMove(50f, 10f, 50L))
        assertEquals(GestureState.SWIPE_RIGHT, arbiter.onUp(50f, 10f, 100L))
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
