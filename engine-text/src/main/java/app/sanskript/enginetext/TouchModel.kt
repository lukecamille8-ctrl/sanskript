package app.sanskript.enginetext

import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min

/**
 * Probability that one key produced a touch.
 *
 * @property char Lowercase key character.
 * @property probability Normalized probability in `(0, 1]`.
 */
data class KeyTouch(val char: Char, val probability: Double)

/**
 * One touch distribution over at most four keys, sorted by probability descending.
 *
 * @property probabilities Candidate keys; never empty.
 */
data class TouchFrame(val probabilities: List<KeyTouch>) {
    init {
        require(probabilities.isNotEmpty()) { "A touch frame needs at least one candidate" }
    }

    /** Most likely character under this touch. */
    val top: Char get() = probabilities.first().char

    /**
     * Probability assigned to [char], or zero when the key is not among the top candidates.
     */
    fun probabilityOf(char: Char): Double =
        probabilities.firstOrNull { it.char == char }?.probability ?: 0.0
}

/**
 * Gaussian touch-to-key model from `docs/23_ALGORITHMS.md §1`.
 *
 * Rendered key positions never move. Learning only shifts an invisible per-key offset
 * used by the probability model, clamped to 25% of the key size.
 *
 * @property layout Active layout whose geometry drives the model.
 * @property sigmaXRatio Horizontal sigma as a fraction of key width.
 * @property sigmaYRatio Vertical sigma as a fraction of key height.
 * @property offsetAlpha Exponential moving average weight for confirmed corrections.
 */
class TouchModel(
    val layout: TouchLayout,
    private val sigmaXRatio: Double = 0.45,
    private val sigmaYRatio: Double = 0.50,
    private val offsetAlpha: Double = 0.02
) {
    private val offsets = mutableMapOf<Char, Offset>()

    /**
     * Returns the top four normalized key probabilities for a touch at ([x], [y]).
     *
     * @param x Horizontal touch position in key units.
     * @param y Vertical touch position in key units.
     */
    fun frameAt(x: Double, y: Double): TouchFrame {
        require(x.isFinite() && y.isFinite()) { "Touch coordinates must be finite" }
        val scored = layout.keys.map { key ->
            val offset = offsets[key.char] ?: Offset.ZERO
            val centerX = key.centerX + offset.x
            val centerY = key.centerY + offset.y
            val sigmaX = max(MIN_SIGMA, key.width * sigmaXRatio)
            val sigmaY = max(MIN_SIGMA, key.height * sigmaYRatio)
            val dx = (x - centerX) / sigmaX
            val dy = (y - centerY) / sigmaY
            key.char to exp(-0.5 * (dx * dx + dy * dy))
        }
        val total = scored.sumOf { it.second }
        val normalized = scored
            .map { (char, weight) -> KeyTouch(char, weight / total) }
            .filter { it.probability >= MIN_PROBABILITY }
            .sortedByDescending(KeyTouch::probability)
            .take(MAX_CANDIDATES)
        return TouchFrame(normalized)
    }

    /**
     * Frame for a tap centered on [char]'s current learned offset.
     *
     * @throws IllegalArgumentException when the character is not on the layout.
     */
    fun frameFor(char: Char): TouchFrame {
        val key = layout.keyByChar[char] ?: throw IllegalArgumentException("'$char' is not on ${layout.id}")
        val offset = offsets[char] ?: Offset.ZERO
        return frameAt(key.centerX + offset.x, key.centerY + offset.y)
    }

    /** Frames for every lowercase character in [text]. */
    fun framesFor(text: String): List<TouchFrame> =
        text.lowercase().map { frameFor(it) }

    /**
     * Learns an invisible offset for [intended] after a confirmed correction.
     * The rendered key never moves; the offset is clamped to 25% of the key size.
     *
     * @param intended Key the user meant to press.
     * @param touchX Actual touch x in key units.
     * @param touchY Actual touch y in key units.
     */
    fun learnConfirmedTouch(intended: Char, touchX: Double, touchY: Double) {
        val key = layout.keyByChar[intended] ?: return
        val previous = offsets[intended] ?: Offset.ZERO
        val targetX = touchX - key.centerX
        val targetY = touchY - key.centerY
        val nextX = previous.x + offsetAlpha * (targetX - previous.x)
        val nextY = previous.y + offsetAlpha * (targetY - previous.y)
        val maxX = key.width * MAX_OFFSET_RATIO
        val maxY = key.height * MAX_OFFSET_RATIO
        offsets[intended] = Offset(
            x = nextX.coerceIn(-maxX, maxX),
            y = nextY.coerceIn(-maxY, maxY)
        )
    }

    /** Current invisible offset for [char] in key units, for tests and diagnostics. */
    fun offsetFor(char: Char): Offset = offsets[char] ?: Offset.ZERO

    /** Clears learned offsets, for example on reset or incognito entry. */
    fun clear() {
        offsets.clear()
    }

    /** Invisible learned touch offset in key units. */
    data class Offset(val x: Double, val y: Double) {
        companion object {
            /** No learned offset. */
            val ZERO = Offset(0.0, 0.0)
        }
    }

    private companion object {
        const val MIN_SIGMA = 0.05
        const val MIN_PROBABILITY = 0.02
        const val MAX_CANDIDATES = 4
        const val MAX_OFFSET_RATIO = 0.25
    }
}

/**
 * Returns the probability mass inside the candidate frame, useful for confidence checks.
 */
fun TouchFrame.mass(): Double = min(1.0, probabilities.sumOf { it.probability })

/**
 * Returns the log probability of [char] under this frame, floored to avoid `-inf`.
 *
 * @param floor Smallest probability used in the log.
 */
fun TouchFrame.logProbabilityOf(char: Char, floor: Double = 1e-6): Double =
    kotlin.math.ln(max(floor, probabilityOf(char)))
