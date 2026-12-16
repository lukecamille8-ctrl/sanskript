package app.sanskript.keyboardview

enum class GestureState {
    IDLE,
    DOWN,
    TAP,
    HOLD,
    SWIPE_UP,
    SWIPE_DOWN,
    SWIPE_LEFT,
    SWIPE_RIGHT,
    GLIDE,
    TRACKPAD,
    GLIDE_DELETE,
    POPUP_SELECT,
    CANCELLED
}

data class TouchScriptEvent(
    val type: String, // "DOWN", "MOVE", "UP", "CANCEL"
    val x: Float,
    val y: Float,
    val timestampMs: Long,
    val keyId: String = ""
)

/** Resolves one pointer's touch sequence. Coordinates passed to this class are in dp. */
class GestureArbiter(
    private val touchSlopDp: Float = 8f,
    private var holdDelayMs: Long = 300L
) {
    var currentState: GestureState = GestureState.IDLE
        private set

    var movedBeyondSlop: Boolean = false
        private set

    private var downX: Float = 0f
    private var downY: Float = 0f
    private var downTimeMs: Long = 0L

    fun setHoldDelayMs(delayMs: Long) {
        holdDelayMs = delayMs.coerceAtLeast(0L)
    }

    fun onDown(x: Float, y: Float, timestampMs: Long): GestureState {
        downX = x
        downY = y
        downTimeMs = timestampMs
        movedBeyondSlop = false
        currentState = GestureState.DOWN
        return currentState
    }

    fun onMove(x: Float, y: Float, timestampMs: Long): GestureState {
        if (currentState == GestureState.IDLE || currentState == GestureState.CANCELLED) {
            return currentState
        }
        if (currentState == GestureState.HOLD || currentState == GestureState.POPUP_SELECT) {
            return currentState
        }
        if (isSwipeState(currentState)) return currentState

        val dx = x - downX
        val dy = y - downY
        val slop = touchSlopDp.coerceAtLeast(0f)
        val slopSq = slop * slop
        if (dx * dx + dy * dy > slopSq) {
            movedBeyondSlop = true
            currentState = when {
                kotlin.math.abs(dx) > kotlin.math.abs(dy) && dx > 0f -> GestureState.SWIPE_RIGHT
                kotlin.math.abs(dx) > kotlin.math.abs(dy) -> GestureState.SWIPE_LEFT
                dy > 0f -> GestureState.SWIPE_DOWN
                else -> GestureState.SWIPE_UP
            }
        } else if (currentState == GestureState.DOWN && timestampMs - downTimeMs >= holdDelayMs) {
            currentState = GestureState.HOLD
        }
        return currentState
    }

    /** Marks a hold once the key-specific delayed action is actually available. */
    fun onHold(): Boolean {
        if (movedBeyondSlop ||
            (currentState != GestureState.DOWN && currentState != GestureState.HOLD)
        ) {
            return false
        }
        currentState = GestureState.HOLD
        return true
    }

    /** Transfers a held pointer to a popup or menu that owns subsequent movement. */
    fun onPopupOpened(): Boolean {
        if (currentState != GestureState.HOLD || movedBeyondSlop) return false
        currentState = GestureState.POPUP_SELECT
        return true
    }

    fun onUp(x: Float, y: Float, timestampMs: Long): GestureState {
        if (currentState != GestureState.IDLE && currentState != GestureState.CANCELLED) {
            onMove(x, y, timestampMs)
        }
        if (currentState == GestureState.DOWN && !movedBeyondSlop) {
            currentState = if (timestampMs - downTimeMs >= holdDelayMs) {
                GestureState.HOLD
            } else {
                GestureState.TAP
            }
        }
        val finalState = currentState
        currentState = GestureState.IDLE
        return finalState
    }

    fun onCancel(): GestureState {
        currentState = GestureState.CANCELLED
        reset()
        return GestureState.CANCELLED
    }

    fun reset() {
        currentState = GestureState.IDLE
        movedBeyondSlop = false
    }

    /** Executes a touch-script DSL sequence and returns each event's resolved state. */
    fun executeScript(events: List<TouchScriptEvent>): List<GestureState> {
        val states = mutableListOf<GestureState>()
        for (event in events) {
            val state = when (event.type.uppercase()) {
                "DOWN" -> onDown(event.x, event.y, event.timestampMs)
                "MOVE" -> onMove(event.x, event.y, event.timestampMs)
                "UP" -> onUp(event.x, event.y, event.timestampMs)
                "CANCEL" -> onCancel()
                else -> currentState
            }
            states.add(state)
        }
        return states
    }

    private fun isSwipeState(state: GestureState): Boolean = when (state) {
        GestureState.SWIPE_UP,
        GestureState.SWIPE_DOWN,
        GestureState.SWIPE_LEFT,
        GestureState.SWIPE_RIGHT -> true
        else -> false
    }
}
