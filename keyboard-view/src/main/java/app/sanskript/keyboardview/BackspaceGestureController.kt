package app.sanskript.keyboardview

import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.pow

/** Lifecycle phase of the Backspace key gesture. */
enum class BackspaceGesturePhase {
    /** No active Backspace pointer. */
    IDLE,

    /** Finger down, not yet classified (tap vs hold vs swipe-up). Nothing deleted yet. */
    PENDING,

    /** Finger down on an active text selection; first delete clears it once, no repeat. */
    PENDING_SELECTION,

    /** Stationary hold past the repeat delay; deleting with gradual acceleration. */
    REPEATING,

    /** Intentional upward swipe recognized; the editing menu owns the gesture. */
    MENU_OPEN,

    /** Gesture fully consumed (repeat stopped, selection deleted, or slop-cancelled). */
    CONSUMED
}

/** Side effect the view must execute; the controller itself never touches the editor. */
sealed class BackspaceEffect {
    /** Delete exactly once (tap, or first delete of a held selection). */
    object DeleteOnce : BackspaceEffect()

    /** Begin the repeat loop; view schedules the first tick immediately. */
    object StartRepeat : BackspaceEffect()

    /** One accelerated repeat deletion step. */
    object RepeatTick : BackspaceEffect()

    /** Stop repeating immediately (release, cancel, or transition to menu). */
    object StopRepeat : BackspaceEffect()

    /** Open the Editing Center menu. */
    object OpenMenu : BackspaceEffect()

    /** Pointer released while the menu is open; view commits a hovered chip or keeps it tappable. */
    object ReleaseMenuPointer : BackspaceEffect()

    /** Dismiss the menu without executing anything (ACTION_CANCEL). */
    object DismissMenu : BackspaceEffect()
}

/**
 * Backspace three-mode gesture state machine (owner spec §1/§7):
 *
 * ```
 * IDLE
 *  ├─ quick tap ───────────────► DELETE_ONCE
 *  ├─ stationary hold ≥ delay ─► REPEAT_DELETE (accelerating, release stops)
 *  └─ hold + upward swipe ─────► EDITING_MENU (no unintended deletion)
 * ```
 *
 * Key guarantees (owner spec §4/§8):
 * - repeat deletion never starts before the gesture is classified: an intentional upward
 *   swipe (≥ [upwardSwipeThresholdDp], vertically dominant) recognized at ANY time —
 *   before or during repeating — opens the menu and stops deletion;
 * - ordinary finger jitter inside [touchToleranceDp] never cancels a hold;
 * - movement beyond slop that is not an intentional upward swipe cancels the pending
 *   tap/repeat without opening the menu (forward-only, like [GestureArbiter]);
 * - with an active text selection, the first delete removes the whole selection exactly
 *   once and repeating never continues past it;
 * - release stops the current operation immediately.
 *
 * Pure Kotlin (dp coordinates, injected clock); fully unit-testable and used by
 * [KeyboardView] for the row-7 Backspace key.
 */
class BackspaceGestureController(
    private val repeatStartDelayMs: Long = DEFAULT_REPEAT_START_DELAY_MS,
    private val touchToleranceDp: Float = DEFAULT_TOUCH_TOLERANCE_DP,
    private val upwardSwipeThresholdDp: Float = DEFAULT_UPWARD_SWIPE_THRESHOLD_DP,
    private val initialRepeatIntervalMs: Long = DEFAULT_INITIAL_REPEAT_INTERVAL_MS,
    private val minRepeatIntervalMs: Long = DEFAULT_MIN_REPEAT_INTERVAL_MS,
    private val accelerationFactor: Float = DEFAULT_ACCELERATION_FACTOR
) {

    var phase: BackspaceGesturePhase = BackspaceGesturePhase.IDLE
        private set

    private var downX = 0f
    private var downY = 0f
    private var downTimeMs = 0L
    private var repeatTickCount = 0

    /** Delay before the hold classification fires (owner spec: ~350ms; docs/12: 400 default). */
    fun repeatStartDelayMs(): Long = repeatStartDelayMs

    /** Current repeat interval for the acceleration curve; shrinks with each tick. */
    fun currentRepeatIntervalMs(): Long {
        val interval = initialRepeatIntervalMs *
            accelerationFactor.toDouble().pow(repeatTickCount.toDouble())
        return max(minRepeatIntervalMs.toDouble(), interval).toLong()
    }

    fun onDown(xDp: Float, yDp: Float, timestampMs: Long, hasSelection: Boolean): List<BackspaceEffect> {
        downX = xDp
        downY = yDp
        downTimeMs = timestampMs
        repeatTickCount = 0
        phase = if (hasSelection) {
            BackspaceGesturePhase.PENDING_SELECTION
        } else {
            BackspaceGesturePhase.PENDING
        }
        return emptyList()
    }

    /**
     * Called by the view's hold timer when [repeatStartDelayMs] elapses.
     * Classifies the stationary hold: with a selection, delete it once and stop;
     * otherwise begin accelerating repeat.
     */
    fun onHoldElapsed(timestampMs: Long): List<BackspaceEffect> {
        if (timestampMs - downTimeMs < repeatStartDelayMs) return emptyList()
        return when (phase) {
            BackspaceGesturePhase.PENDING_SELECTION -> {
                phase = BackspaceGesturePhase.CONSUMED
                listOf(BackspaceEffect.DeleteOnce)
            }
            BackspaceGesturePhase.PENDING -> {
                phase = BackspaceGesturePhase.REPEATING
                repeatTickCount = 1
                listOf(BackspaceEffect.StartRepeat, BackspaceEffect.RepeatTick)
            }
            else -> emptyList()
        }
    }

    fun onMove(xDp: Float, yDp: Float): List<BackspaceEffect> {
        if (phase == BackspaceGesturePhase.IDLE ||
            phase == BackspaceGesturePhase.CONSUMED ||
            phase == BackspaceGesturePhase.MENU_OPEN
        ) {
            return emptyList()
        }
        val dx = xDp - downX
        val dy = yDp - downY

        // Intentional upward swipe: distinct threshold, vertically dominant (owner spec §7).
        if (dy <= -upwardSwipeThresholdDp && abs(dy) >= abs(dx)) {
            val effects = mutableListOf<BackspaceEffect>()
            if (phase == BackspaceGesturePhase.REPEATING) {
                effects.add(BackspaceEffect.StopRepeat)
            }
            phase = BackspaceGesturePhase.MENU_OPEN
            effects.add(BackspaceEffect.OpenMenu)
            return effects
        }

        // Upward drift below the menu threshold is ordinary finger movement toward the
        // swipe: it must NOT cancel the gesture, or a gradual swipe could never reach
        // the threshold (owner spec §7: distinguish intentional swipes from jitter).
        val upwardIntent = dy <= -touchToleranceDp && abs(dy) >= abs(dx)
        if (upwardIntent) {
            return emptyList()
        }

        // Non-upward movement beyond tolerance cancels the pending tap / stops the
        // repeat (forward-only; the gesture cannot become a tap or hold afterwards).
        if (hypot(dx, dy) > touchToleranceDp) {
            val effects = mutableListOf<BackspaceEffect>()
            if (phase == BackspaceGesturePhase.REPEATING) {
                effects.add(BackspaceEffect.StopRepeat)
            }
            phase = BackspaceGesturePhase.CONSUMED
            return effects
        }
        return emptyList()
    }

    fun onUp(): List<BackspaceEffect> {
        return when (phase) {
            BackspaceGesturePhase.PENDING,
            BackspaceGesturePhase.PENDING_SELECTION -> {
                phase = BackspaceGesturePhase.IDLE
                listOf(BackspaceEffect.DeleteOnce)
            }
            BackspaceGesturePhase.REPEATING -> {
                phase = BackspaceGesturePhase.IDLE
                listOf(BackspaceEffect.StopRepeat)
            }
            BackspaceGesturePhase.MENU_OPEN -> {
                // Stay in MENU_OPEN: the menu keeps ownership for tap-select until
                // dismissed; the view commits a hovered chip on this release.
                listOf(BackspaceEffect.ReleaseMenuPointer)
            }
            else -> {
                phase = BackspaceGesturePhase.IDLE
                emptyList()
            }
        }
    }

    fun onCancel(): List<BackspaceEffect> {
        val effects = mutableListOf<BackspaceEffect>()
        when (phase) {
            BackspaceGesturePhase.REPEATING -> effects.add(BackspaceEffect.StopRepeat)
            BackspaceGesturePhase.MENU_OPEN -> effects.add(BackspaceEffect.DismissMenu)
            else -> Unit
        }
        phase = BackspaceGesturePhase.IDLE
        return effects
    }

    /** View calls this after the menu is dismissed so the next press starts clean. */
    fun onMenuDismissed() {
        if (phase == BackspaceGesturePhase.MENU_OPEN) {
            phase = BackspaceGesturePhase.IDLE
        }
    }

    /** Called after each executed repeat deletion so the interval accelerates. */
    fun onRepeatTickExecuted() {
        repeatTickCount++
    }

    fun reset() {
        phase = BackspaceGesturePhase.IDLE
        repeatTickCount = 0
    }

    companion object {
        /** docs/12 §1 default key-repeat start (range 200–800). */
        const val DEFAULT_REPEAT_START_DELAY_MS = 400L

        /** docs/12 §1 touch slop default (range 4–16). */
        const val DEFAULT_TOUCH_TOLERANCE_DP = 8f

        /**
         * Distinct upward-swipe threshold for opening the Editing Center. Matches the
         * Enter swipe distance (docs/01 §4.5, docs/12 §2) so vertical intents feel
         * consistent across the bottom-corner keys.
         */
        const val DEFAULT_UPWARD_SWIPE_THRESHOLD_DP = 48f

        /** docs/12 §1 repeat interval default 50ms, softened to 90ms for controlled start. */
        const val DEFAULT_INITIAL_REPEAT_INTERVAL_MS = 90L

        /** Acceleration floor (docs/12 range 20–120). */
        const val DEFAULT_MIN_REPEAT_INTERVAL_MS = 40L

        /** Gradual acceleration factor per tick (owner spec: increase speed, controlled). */
        const val DEFAULT_ACCELERATION_FACTOR = 0.9f
    }
}
