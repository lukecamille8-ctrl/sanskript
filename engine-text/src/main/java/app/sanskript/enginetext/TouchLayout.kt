package app.sanskript.enginetext

import kotlin.math.hypot

/**
 * One physical key in layout key units. Centers are derived from `(x, y, w, h)`, so
 * proximity is always computed from geometry rather than a hand-written letter table.
 *
 * @property char Character produced by the key.
 * @property x Left edge in key units.
 * @property y Top edge in key units.
 * @property width Key width in key units.
 * @property height Key height in key units.
 */
data class TouchKey(
    val char: Char,
    val x: Double,
    val y: Double,
    val width: Double = 1.0,
    val height: Double = 1.0
) {
    /** Horizontal center in key units. */
    val centerX: Double get() = x + width / 2.0

    /** Vertical center in key units. */
    val centerY: Double get() = y + height / 2.0
}

/**
 * A pure-Kotlin keyboard layout used by the decoder and touch model.
 *
 * The same geometry backs QWERTY, AZERTY, QWERTZ, Dvorak, Colemak, and Workman, so
 * every nearest-key calculation is layout-specific by construction.
 *
 * @property id Stable layout identifier such as `qwerty` or `azerty`.
 * @property keys Letter keys in row order.
 */
class TouchLayout(
    val id: String,
    val keys: List<TouchKey>
) {
    /** Keys indexed by their lowercase character. */
    val keyByChar: Map<Char, TouchKey> = keys.associateBy(TouchKey::char)

    init {
        require(id.isNotBlank()) { "Layout id must not be blank" }
        require(keys.isNotEmpty()) { "Layout must contain at least one key" }
        require(keyByChar.size == keys.size) { "Layout keys must be unique" }
    }

    /**
     * Euclidean distance between two key centers in key units.
     *
     * @return Distance, or [FAR_KEY_DISTANCE] when either key is absent from this layout.
     */
    fun centerDistance(first: Char, second: Char): Double {
        if (first == second) return 0.0
        val a = keyByChar[first] ?: return FAR_KEY_DISTANCE
        val b = keyByChar[second] ?: return FAR_KEY_DISTANCE
        return hypot(a.centerX - b.centerX, a.centerY - b.centerY)
    }

    /**
     * Weighted edit penalty for substituting [typed] with [candidate] on this layout.
     *
     * Starting noisy-channel constants from `docs/23_ALGORITHMS.md §2`: direct edge
     * neighbors cost 0.4, staggered diagonal neighbors 0.8, two-key neighbors 1.1, and
     * distant keys 2.5. The diagonal band keeps vertically-staggered layouts honest:
     * on QWERTY `y` sits diagonally above `g`/`h`, while on AZERTY `q` sits directly
     * below `a`; the same physical offset therefore costs more on one layout than the
     * other.
     */
    fun substitutionPenalty(typed: Char, candidate: Char): Double {
        if (typed == candidate) return 0.0
        val distance = centerDistance(typed, candidate)
        return when {
            distance <= DIRECT_KEY_DISTANCE -> 0.4
            distance <= DIAGONAL_KEY_DISTANCE -> 0.8
            distance <= TWO_KEY_DISTANCE -> 1.1
            else -> 2.5
        }
    }

    /**
     * Characters reachable within a near-key edit (up to [TWO_KEY_DISTANCE] from [typed]),
     * sorted ascending for deterministic search.
     */
    fun nearKeys(typed: Char): List<Char> {
        val origin = keyByChar[typed] ?: return emptyList()
        return keys.asSequence()
            .filter { it.char != typed }
            .filter { hypot(it.centerX - origin.centerX, it.centerY - origin.centerY) <= TWO_KEY_DISTANCE }
            .map(TouchKey::char)
            .sorted()
            .toList()
    }

    companion object {
        /** Direct edge-sharing neighbors sit at about one key unit. */
        const val DIRECT_KEY_DISTANCE: Double = 1.05

        /** Staggered diagonal neighbors (`y` above `g`/`h`, `q` beside `a` on QWERTY). */
        const val DIAGONAL_KEY_DISTANCE: Double = 1.3

        /** Upper bound for a two-key neighbor. */
        const val TWO_KEY_DISTANCE: Double = 2.1

        /** Distance returned when a character is not on the layout. */
        const val FAR_KEY_DISTANCE: Double = 100.0

        /** QWERTY, the default English layout. */
        fun qwerty(): TouchLayout = fromRows(
            id = "qwerty",
            rows = listOf(
                Row("qwertyuiop", 0.0),
                Row("asdfghjkl", 0.5),
                Row("zxcvbnm", 1.5)
            )
        )

        /** French AZERTY. Columns are aligned, so Q sits directly under A. */
        fun azerty(): TouchLayout = fromRows(
            id = "azerty",
            rows = listOf(
                Row("azertyuiop", 0.0),
                Row("qsdfghjklm", 0.0),
                Row("wxcvbn", 0.0)
            )
        )

        /** German QWERTZ. Y and Z swap places; letter geometry is otherwise QWERTY. */
        fun qwertz(): TouchLayout = fromRows(
            id = "qwertz",
            rows = listOf(
                Row("qwertzuiop", 0.0),
                Row("asdfghjkl", 0.5),
                Row("yxcvbnm", 1.5)
            )
        )

        /** US Dvorak. D and H are adjacent on the home row; R and T are diagonal. */
        fun dvorak(): TouchLayout = fromRows(
            id = "dvorak",
            rows = listOf(
                Row("',.pyfgcrl", 0.0),
                Row("aoeuidhtns", 0.5),
                Row(";qjkxbmwvz", 1.5)
            )
        )

        /** Colemak. */
        fun colemak(): TouchLayout = fromRows(
            id = "colemak",
            rows = listOf(
                Row("qwfpgjluy;", 0.0),
                Row("arstdhneio", 0.5),
                Row("zxcvbkm", 1.5)
            )
        )

        /** Workman. */
        fun workman(): TouchLayout = fromRows(
            id = "workman",
            rows = listOf(
                Row("qdrwbjfup;", 0.0),
                Row("ashtgyneoi", 0.5),
                Row("zxmcvkl", 1.5)
            )
        )

        /** All Latin layouts required by K22. */
        fun builtIns(): List<TouchLayout> = listOf(qwerty(), azerty(), qwertz(), dvorak(), colemak(), workman())

        /**
         * Builds a layout from row label strings and row start offsets.
         *
         * @param id Stable layout id.
         * @param rows Row labels with their horizontal offset in key units.
         */
        fun fromRows(id: String, rows: List<Row>): TouchLayout {
            val keys = rows.flatMapIndexed { rowIndex, row ->
                row.labels.mapIndexedNotNull { column, char ->
                    if (!char.isLetter()) return@mapIndexedNotNull null
                    TouchKey(
                        char = char,
                        x = row.startX + column,
                        y = rowIndex.toDouble()
                    )
                }
            }
            return TouchLayout(id = id, keys = keys)
        }
    }

    /**
     * One visual row for [fromRows].
     *
     * @property labels Characters in left-to-right order.
     * @property startX Horizontal offset in key units.
     */
    data class Row(val labels: String, val startX: Double)
}
