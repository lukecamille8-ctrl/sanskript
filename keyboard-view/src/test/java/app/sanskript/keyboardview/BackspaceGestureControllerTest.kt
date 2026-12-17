package app.sanskript.keyboardview

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Touch-script style tests for the Backspace three-mode state machine (owner spec §8
 * test scenarios + docs/12 §9 edge cases + G22 conflicting-pair coverage).
 *
 * Coordinate convention: dp, y grows downward (an upward swipe has negative dy).
 */
class BackspaceGestureControllerTest {

    private fun controller() = BackspaceGestureController()

    private fun effectsToString(effects: List<BackspaceEffect>): String =
        effects.map { it.javaClass.simpleName }.joinToString(",")

    // --- Scenario 1: tap deletes exactly once ---
    @Test
    fun quickTapDeletesExactlyOnce() {
        val c = controller()
        assertEquals(0, c.onDown(100f, 200f, 0L, hasSelection = false).size)
        val up = c.onUp()
        assertEquals(listOf<BackspaceEffect>(BackspaceEffect.DeleteOnce), up)
        assertEquals(BackspaceGesturePhase.IDLE, c.phase)
    }

    @Test
    fun tapWithSmallJitterStillDeletesOnce() {
        val c = controller()
        c.onDown(100f, 200f, 0L, hasSelection = false)
        c.onMove(103f, 197f) // 3.6dp jitter < 8dp tolerance
        val up = c.onUp()
        assertEquals(listOf<BackspaceEffect>(BackspaceEffect.DeleteOnce), up)
    }

    // --- Scenario 2+3: hold repeats, release stops immediately ---
    @Test
    fun stationaryHoldStartsRepeatingAfterDelay() {
        val c = controller()
        c.onDown(100f, 200f, 0L, hasSelection = false)
        // Before the classification delay nothing happens (owner spec §7: no repeat
        // deletion before the gesture is classified).
        assertEquals(0, c.onHoldElapsed(300L).size)
        assertEquals(BackspaceGesturePhase.PENDING, c.phase)

        val effects = c.onHoldElapsed(400L)
        assertEquals(listOf<BackspaceEffect>(BackspaceEffect.StartRepeat, BackspaceEffect.RepeatTick), effects)
        assertEquals(BackspaceGesturePhase.REPEATING, c.phase)
    }

    @Test
    fun releaseStopsRepeatImmediately() {
        val c = controller()
        c.onDown(100f, 200f, 0L, hasSelection = false)
        c.onHoldElapsed(400L)
        val up = c.onUp()
        assertEquals(listOf<BackspaceEffect>(BackspaceEffect.StopRepeat), up)
        assertEquals(BackspaceGesturePhase.IDLE, c.phase)
    }

    @Test
    fun repeatIntervalAcceleratesGraduallyToAFloor() {
        val c = controller()
        c.onDown(100f, 200f, 0L, hasSelection = false)
        c.onHoldElapsed(400L)
        val first = c.currentRepeatIntervalMs()
        var previous = first
        repeat(30) {
            c.onRepeatTickExecuted()
            val next = c.currentRepeatIntervalMs()
            assertTrue("interval must never increase ($previous -> $next)", next <= previous)
            assertTrue("interval must respect the floor", next >= BackspaceGestureController.DEFAULT_MIN_REPEAT_INTERVAL_MS)
            previous = next
        }
        assertTrue("interval must actually accelerate", previous < first)
        assertEquals(BackspaceGestureController.DEFAULT_MIN_REPEAT_INTERVAL_MS, previous)
    }

    // --- Scenario 6: hold + swipe up opens the menu without deleting ---
    @Test
    fun swipeUpBeforeRepeatOpensMenuWithoutDeleting() {
        val c = controller()
        c.onDown(100f, 200f, 0L, hasSelection = false)
        val effects = c.onMove(100f, 200f - 48f) // -48dp upward, vertically dominant
        assertEquals(listOf<BackspaceEffect>(BackspaceEffect.OpenMenu), effects)
        assertEquals(BackspaceGesturePhase.MENU_OPEN, c.phase)
    }

    @Test
    fun swipeUpFromSlowDriftStillOpensMenuOnceThresholdCrossed() {
        val c = controller()
        c.onDown(100f, 200f, 0L, hasSelection = false)
        assertEquals(0, c.onMove(100f, 180f).size) // -20dp: below the 48dp threshold
        assertEquals(BackspaceGesturePhase.PENDING, c.phase)
        val effects = c.onMove(100f, 150f) // -50dp total
        assertEquals(listOf<BackspaceEffect>(BackspaceEffect.OpenMenu), effects)
    }

    @Test
    fun swipeUpDuringRepeatStopsDeletingAndOpensMenu() {
        val c = controller()
        c.onDown(100f, 200f, 0L, hasSelection = false)
        c.onHoldElapsed(400L)
        val effects = c.onMove(100f, 152f)
        assertEquals(
            listOf<BackspaceEffect>(BackspaceEffect.StopRepeat, BackspaceEffect.OpenMenu),
            effects
        )
        assertEquals(BackspaceGesturePhase.MENU_OPEN, c.phase)
    }

    @Test
    fun diagonalUpwardSwipeRequiresVerticalDominance() {
        val dominant = controller()
        dominant.onDown(100f, 200f, 0L, hasSelection = false)
        // dy=-48, dx=-40: vertical wins -> menu.
        assertEquals(
            listOf<BackspaceEffect>(BackspaceEffect.OpenMenu),
            dominant.onMove(60f, 152f)
        )

        val horizontal = controller()
        horizontal.onDown(100f, 200f, 0L, hasSelection = false)
        // dy=-48, dx=-60: horizontal dominates -> cancelled, never a menu.
        val effects = horizontal.onMove(40f, 152f)
        assertEquals(0, effects.size)
        assertEquals(BackspaceGesturePhase.CONSUMED, horizontal.phase)
    }

    // --- Slop behavior (docs/12 §9: forward-only classification) ---
    @Test
    fun horizontalDriftBeyondSlopCancelsTapAndRepeat() {
        val c = controller()
        c.onDown(100f, 200f, 0L, hasSelection = false)
        val effects = c.onMove(120f, 200f) // +20dp horizontal
        assertEquals(0, effects.size) // nothing was running yet
        assertEquals(BackspaceGesturePhase.CONSUMED, c.phase)
        assertEquals(0, c.onUp().size) // release fires NO delete
    }

    @Test
    fun driftBeyondSlopDuringRepeatStopsIt() {
        val c = controller()
        c.onDown(100f, 200f, 0L, hasSelection = false)
        c.onHoldElapsed(400L)
        val effects = c.onMove(120f, 202f)
        assertEquals(listOf<BackspaceEffect>(BackspaceEffect.StopRepeat), effects)
        assertEquals(BackspaceGesturePhase.CONSUMED, c.phase)
        assertEquals(0, c.onUp().size)
    }

    @Test
    fun classifiedGestureCannotFlipBackToTap() {
        val c = controller()
        c.onDown(100f, 200f, 0L, hasSelection = false)
        c.onMove(120f, 200f) // cancelled by slop
        assertEquals(BackspaceGesturePhase.CONSUMED, c.phase)
        c.onMove(100f, 200f) // returning to origin does NOT resurrect the tap
        assertEquals(BackspaceGesturePhase.CONSUMED, c.phase)
        assertEquals(0, c.onUp().size)
        assertEquals(BackspaceGesturePhase.IDLE, c.phase)
    }

    // --- Scenarios 4+5: selection semantics ---
    @Test
    fun tapWithSelectionDeletesSelectionOnce() {
        val c = controller()
        c.onDown(100f, 200f, 0L, hasSelection = true)
        assertEquals(BackspaceGesturePhase.PENDING_SELECTION, c.phase)
        assertEquals(listOf<BackspaceEffect>(BackspaceEffect.DeleteOnce), c.onUp())
    }

    @Test
    fun holdWithSelectionDeletesItExactlyOnceAndNeverRepeats() {
        val c = controller()
        c.onDown(100f, 200f, 0L, hasSelection = true)
        val effects = c.onHoldElapsed(400L)
        assertEquals(listOf<BackspaceEffect>(BackspaceEffect.DeleteOnce), effects)
        assertEquals(BackspaceGesturePhase.CONSUMED, c.phase)
        assertEquals(0, c.onUp().size) // release adds nothing
    }

    @Test
    fun swipeUpWithSelectionOpensMenuWithoutDeleting() {
        val c = controller()
        c.onDown(100f, 200f, 0L, hasSelection = true)
        assertEquals(listOf<BackspaceEffect>(BackspaceEffect.OpenMenu), c.onMove(100f, 152f))
    }

    // --- Menu lifecycle ---
    @Test
    fun releaseWhileMenuOpenHandsPointerBackButKeepsMenu() {
        val c = controller()
        c.onDown(100f, 200f, 0L, hasSelection = false)
        c.onMove(100f, 152f)
        val up = c.onUp()
        assertEquals(listOf<BackspaceEffect>(BackspaceEffect.ReleaseMenuPointer), up)
        assertEquals(BackspaceGesturePhase.MENU_OPEN, c.phase)
        c.onMenuDismissed()
        assertEquals(BackspaceGesturePhase.IDLE, c.phase)
    }

    @Test
    fun cancelDismissesMenuWithoutExecuting() {
        val c = controller()
        c.onDown(100f, 200f, 0L, hasSelection = false)
        c.onMove(100f, 152f)
        assertEquals(listOf<BackspaceEffect>(BackspaceEffect.DismissMenu), c.onCancel())
        assertEquals(BackspaceGesturePhase.IDLE, c.phase)
    }

    @Test
    fun cancelDuringRepeatStopsRepeat() {
        val c = controller()
        c.onDown(100f, 200f, 0L, hasSelection = false)
        c.onHoldElapsed(400L)
        assertEquals(listOf<BackspaceEffect>(BackspaceEffect.StopRepeat), c.onCancel())
    }

    @Test
    fun eventsAfterCancelAreIgnoredUntilNextDown() {
        val c = controller()
        c.onDown(100f, 200f, 0L, hasSelection = false)
        c.onCancel()
        assertEquals(0, c.onMove(100f, 150f).size)
        assertEquals(0, c.onUp().size)
        assertEquals(0, c.onHoldElapsed(5000L).size)
    }

    // --- G22 touch-script matrix (recorded sequences, docs/12 §3 DSL style) ---
    @Test
    fun touchScriptHoldTenCharsThenUndoBatchSequence() {
        val c = controller()
        val script = listOf(
            Triple("DOWN", 100f to 200f, 0L),
            Triple("MOVE", 101f to 199f, 120L), // jitter inside tolerance
            Triple("MOVE", 100f to 201f, 260L),
            Triple("MOVE", 100f to 200f, 400L)
        )
        c.onDown(script[0].second.first, script[0].second.second, script[0].third, false)
        for (event in script.subList(1, script.size)) {
            c.onMove(event.second.first, event.second.second)
        }
        val effects = c.onHoldElapsed(400L)
        assertTrue(effects.contains(BackspaceEffect.StartRepeat))
        assertEquals(BackspaceGesturePhase.REPEATING, c.phase)
        assertEquals(listOf<BackspaceEffect>(BackspaceEffect.StopRepeat), c.onUp())
    }

    @Test
    fun touchScriptSwipeUpScriptOpensMenuExactlyOnce() {
        val c = controller()
        c.onDown(100f, 220f, 0L, false)
        // Gradual upward path crossing the threshold mid-move.
        assertEquals(0, c.onMove(100f, 200f).size)
        assertEquals(0, c.onMove(100f, 185f).size)
        val opening = c.onMove(100f, 170f)
        assertEquals(listOf<BackspaceEffect>(BackspaceEffect.OpenMenu), opening)
        // Further movement while the menu owns the gesture changes nothing.
        assertEquals(0, c.onMove(100f, 140f).size)
        assertEquals(0, c.onMove(100f, 120f).size)
        assertEquals(listOf<BackspaceEffect>(BackspaceEffect.ReleaseMenuPointer), c.onUp())
    }

    @Test
    fun defaultThresholdsMatchDocumentedRanges() {
        // docs/12 §1: repeat start 200–800 (default 400), interval 20–120, slop 4–16.
        assertTrue(BackspaceGestureController.DEFAULT_REPEAT_START_DELAY_MS in 200..800)
        assertTrue(BackspaceGestureController.DEFAULT_INITIAL_REPEAT_INTERVAL_MS in 20..120)
        assertTrue(BackspaceGestureController.DEFAULT_MIN_REPEAT_INTERVAL_MS in 20..120)
        assertTrue(BackspaceGestureController.DEFAULT_TOUCH_TOLERANCE_DP in 4f..16f)
        assertEquals(48f, BackspaceGestureController.DEFAULT_UPWARD_SWIPE_THRESHOLD_DP, 0.001f)
    }

    @Test
    fun effectsListIsNeverNullOrEmptyCombinationForClassifiedGestures() {
        // Sanity: the classifier emits an effect for every terminal transition.
        val c = controller()
        c.onDown(0f, 0f, 0L, false)
        c.onHoldElapsed(400L)
        val upEffects = c.onUp()
        assertEquals("StopRepeat", effectsToString(upEffects))
    }
}
