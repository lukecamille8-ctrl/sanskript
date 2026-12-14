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
    POPUP_SELECT
}

data class TouchScriptEvent(
    val type: String, // "DOWN", "MOVE", "UP", "CANCEL"
    val x: Float,
    val y: Float,
    val timestampMs: Long,
    val keyId: String = ""
)

class GestureArbiter(
    private val touchSlopDp: Float = 8f,
    private val holdDelayMs: Long = 300L
) {
    var currentState: GestureState = GestureState.IDLE
        private set

    private var downX: Float = 0f
    private var downY: Float = 0f
    private var downTimeMs: Long = 0L
    private var hasMovedBeyondSlop: Boolean = false

    fun onDown(x: Float, y: Float, timestampMs: Long): GestureState {
        downX = x
        downY = y
        downTimeMs = timestampMs
        hasMovedBeyondSlop = false
        currentState = GestureState.DOWN
        return currentState
    }

    fun onMove(x: Float, y: Float, timestampMs: Long): GestureState {
        if (currentState == GestureState.IDLE) return currentState

        val dx = x - downX
        val dy = y - downY
        val distSq = dx * dx + dy * dy
        val slopSq = touchSlopDp * touchSlopDp * 4f // density factor approximation or dp

        if (distSq > slopSq) {
            hasMovedBeyondSlop = true
            if (kotlin.math.abs(dx) > kotlin.math.abs(dy)) {
                currentState = if (dx > 0) GestureState.SWIPE_RIGHT else GestureState.SWIPE_LEFT
            } else {
                currentState = if (dy > 0) GestureState.SWIPE_DOWN else GestureState.SWIPE_UP
            }
        } else if (!hasMovedBeyondSlop && (timestampMs - downTimeMs) >= holdDelayMs) {
            currentState = GestureState.HOLD
        }

        return currentState
    }

    fun onUp(x: Float, y: Float, timestampMs: Long): GestureState {
        if (currentState == GestureState.DOWN && !hasMovedBeyondSlop) {
            currentState = if ((timestampMs - downTimeMs) >= holdDelayMs) {
                GestureState.HOLD
            } else {
                GestureState.TAP
            }
        }
        val finalState = currentState
        currentState = GestureState.IDLE
        return finalState
    }

    fun reset() {
        currentState = GestureState.IDLE
        hasMovedBeyondSlop = false
    }

    /** Executes a touch-script DSL sequence and returns the final sequence of states or actions. */
    fun executeScript(events: List<TouchScriptEvent>): List<GestureState> {
        val states = mutableListOf<GestureState>()
        for (event in events) {
            val state = when (event.type.uppercase()) {
                "DOWN" -> onDown(event.x, event.y, event.timestampMs)
                "MOVE" -> onMove(event.x, event.y, event.timestampMs)
                "UP" -> onUp(event.x, event.y, event.timestampMs)
                else -> currentState
            }
            states.add(state)
        }
        return states
    }
}
