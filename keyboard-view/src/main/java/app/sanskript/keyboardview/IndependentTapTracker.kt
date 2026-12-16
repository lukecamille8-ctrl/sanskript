package app.sanskript.keyboardview

/** A completed, independent pointer tap on a keyboard key. Coordinates are in dp. */
internal data class IndependentPointerTap(
    val pointerId: Int,
    val downX: Float,
    val downY: Float,
    val row: Int
)

/** Tracks a secondary thumb as an independent tap while the primary gesture remains active. */
internal class IndependentTapTracker(
    private val touchSlopDp: Float = 8f,
    private val holdDelayMs: Long = 300L
) {
    private class ActivePointer(
        val downX: Float,
        val downY: Float,
        val downTimeMs: Long,
        val row: Int,
        var movedBeyondSlop: Boolean = false
    )

    private val activePointers = mutableMapOf<Int, ActivePointer>()
    private var pointerSequenceOwned = false

    fun onDown(pointerId: Int, x: Float, y: Float, row: Int, timestampMs: Long) {
        if (pointerSequenceOwned) return
        activePointers[pointerId] = ActivePointer(x, y, timestampMs, row)
    }

    fun onMove(pointerId: Int, x: Float, y: Float) {
        if (pointerSequenceOwned) return
        val pointer = activePointers[pointerId] ?: return
        val dx = x - pointer.downX
        val dy = y - pointer.downY
        val slop = touchSlopDp.coerceAtLeast(0f)
        if (dx * dx + dy * dy > slop * slop) pointer.movedBeyondSlop = true
    }

    fun onUp(
        pointerId: Int,
        x: Float,
        y: Float,
        timestampMs: Long,
        holdDelayMs: Long = this.holdDelayMs
    ): IndependentPointerTap? {
        if (pointerSequenceOwned) return null
        val pointer = activePointers[pointerId] ?: return null
        onMove(pointerId, x, y)
        activePointers.remove(pointerId)
        return pointer.takeIf {
            !it.movedBeyondSlop && timestampMs - it.downTimeMs < holdDelayMs
        }?.let { IndependentPointerTap(pointerId, it.downX, it.downY, it.row) }
    }

    fun cancelAll() {
        activePointers.clear()
        pointerSequenceOwned = false
    }

    /** Clears secondary taps and gives the primary pointer sequence to an overlay. */
    fun claimPointerOwnership() {
        activePointers.clear()
        pointerSequenceOwned = true
    }

    fun contains(pointerId: Int): Boolean = pointerId in activePointers

    fun ownsPointerSequence(): Boolean = pointerSequenceOwned
}
