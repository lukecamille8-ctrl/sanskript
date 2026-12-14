package app.sanskript.keyboardlayouts

import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.doubleOrNull

/**
 * A key position and size expressed in layout key units.
 *
 * @property id Stable key identifier within the layout.
 * @property label Displayed key label.
 * @property x Horizontal position in key units.
 * @property y Vertical position in key units.
 * @property width Key width in key units.
 * @property height Key height in key units.
 * @property longPress Alternate outputs activated by long-press.
 * @property accents Accent outputs available for the key.
 */
data class LayoutKey(
    val id: String,
    val label: String,
    val x: Double,
    val y: Double,
    val width: Double,
    val height: Double,
    val longPress: List<String>,
    val accents: List<String>
)

/**
 * A parsed keyboard layout with geometry-derived adjacent-key sets.
 *
 * @property id Stable layout identifier.
 * @property name Human-readable layout name.
 * @property script Script family used by the layout.
 * @property direction Text direction, either `ltr` or `rtl`.
 * @property rows Keys grouped by visual letter row.
 * @property punctuationPopup Punctuation options associated with this layout.
 * @property numberSystem Identifier for the layout's number system.
 * @property spacing Default key spacing in layout units.
 */
data class KeyboardLayout(
    val id: String,
    val name: String,
    val script: String,
    val direction: String,
    val rows: List<List<LayoutKey>>,
    val punctuationPopup: List<String>,
    val numberSystem: String,
    val spacing: Double
) {
    /** All keys in row order. */
    val keys: List<LayoutKey> = rows.flatten()

    /** Neighbor IDs computed from touching key rectangles; no neighbor table is read from JSON. */
    val neighborsByKeyId: Map<String, Set<String>> = keys.associate { key ->
        key.id to keys.asSequence()
            .filter { other -> key.id != other.id && areAdjacent(key, other) }
            .map(LayoutKey::id)
            .toSet()
    }

    private fun areAdjacent(first: LayoutKey, second: LayoutKey): Boolean {
        val horizontalGap = maxOf(0.0, first.x - second.x - second.width, second.x - first.x - first.width)
        val verticalGap = maxOf(0.0, first.y - second.y - second.height, second.y - first.y - first.height)
        return horizontalGap <= GEOMETRY_EPSILON && verticalGap <= GEOMETRY_EPSILON
    }

    companion object {
        /**
         * Returns the synchronous first-frame QWERTY fallback while the canonical JSON is parsed off-main-thread.
         * The fallback is covered by a parity test against the bundled asset.
         */
        fun defaultQwerty(): KeyboardLayout {
            val accents = mapOf(
                "a" to listOf("á", "à", "â", "ä", "æ", "å"),
                "c" to listOf("ç"),
                "e" to listOf("é", "è", "ê", "ë"),
                "i" to listOf("í", "ì", "î", "ï"),
                "n" to listOf("ñ"),
                "o" to listOf("ó", "ò", "ô", "ö"),
                "u" to listOf("ú", "ù", "û", "ü")
            )
            fun row(labels: String, y: Double, xOffset: Double, numberAlternates: Boolean = false): List<LayoutKey> =
                labels.mapIndexed { index, label ->
                    val id = label.toString()
                    LayoutKey(
                        id = id,
                        label = id,
                        x = xOffset + index,
                        y = y,
                        width = 1.0,
                        height = 1.0,
                        longPress = if (numberAlternates) {
                            listOf(if (index == 9) "0" else (index + 1).toString())
                        } else {
                            emptyList()
                        },
                        accents = accents[id].orEmpty()
                    )
                }

            return KeyboardLayout(
                id = "qwerty",
                name = "QWERTY",
                script = "Latin",
                direction = "ltr",
                rows = listOf(
                    row("qwertyuiop", y = 0.0, xOffset = 0.0, numberAlternates = true),
                    row("asdfghjkl", y = 1.0, xOffset = 0.5),
                    row("zxcvbnm", y = 2.0, xOffset = 1.5)
                ),
                punctuationPopup = listOf(",", ".", "?", "!", ";", ":", "'", "\""),
                numberSystem = "latin",
                spacing = 4.0
            )
        }

        const val GEOMETRY_EPSILON = 0.000001
    }
}

/**
 * A pixel-space rectangle produced from a key's unit geometry.
 *
 * @property left Left edge in pixels.
 * @property top Top edge in pixels.
 * @property right Right edge in pixels.
 * @property bottom Bottom edge in pixels.
 */
data class KeyBounds(val left: Float, val top: Float, val right: Float, val bottom: Float)

/** Scales layout key units using the current key dimensions. */
object KeyboardLayoutGeometry {
    /** Returns the key's pixel bounds for the supplied live key width and height. */
    fun bounds(key: LayoutKey, keyWidthPx: Float, keyHeightPx: Float): KeyBounds {
        require(keyWidthPx.isFinite() && keyWidthPx > 0f) { "keyWidthPx must be finite and positive" }
        require(keyHeightPx.isFinite() && keyHeightPx > 0f) { "keyHeightPx must be finite and positive" }
        return KeyBounds(
            left = key.x.toFloat() * keyWidthPx,
            top = key.y.toFloat() * keyHeightPx,
            right = (key.x + key.width).toFloat() * keyWidthPx,
            bottom = (key.y + key.height).toFloat() * keyHeightPx
        )
    }
}

/** Raised when a layout JSON document is malformed or violates the layout contract. */
class LayoutFormatException(message: String, cause: Throwable? = null) : IllegalArgumentException(message, cause)

/** Parses the documented layout JSON wire format and validates key geometry. */
object KeyboardLayoutParser {
    private val json = Json { isLenient = false }

    /** Parses a layout JSON string, rejecting missing fields, invalid values, or duplicate key IDs. */
    fun parse(source: String): KeyboardLayout {
        val root = try {
            json.parseToJsonElement(source).asObject("layout")
        } catch (error: SerializationException) {
            throw LayoutFormatException("Invalid layout JSON", error)
        }

        val id = root.string("id")
        val name = root.string("name")
        val script = root.string("script")
        val direction = root.string("direction")
        if (id.isBlank() || name.isBlank() || script.isBlank()) {
            throw LayoutFormatException("Layout id, name, and script must not be blank")
        }
        val numberSystem = root.string("numberSystem")
        if (numberSystem.isBlank()) throw LayoutFormatException("numberSystem must not be blank")
        if (direction !in setOf("ltr", "rtl")) {
            throw LayoutFormatException("direction must be 'ltr' or 'rtl'")
        }

        val rows = root.array("rows").mapIndexed { rowIndex, row ->
            row.asObject("rows[$rowIndex]").array("keys").mapIndexed { keyIndex, key ->
                key.asObject("rows[$rowIndex].keys[$keyIndex]").toLayoutKey()
            }.also { keys ->
                if (keys.isEmpty()) throw LayoutFormatException("rows[$rowIndex].keys must not be empty")
            }
        }
        if (rows.isEmpty()) throw LayoutFormatException("rows must not be empty")
        val allKeys = rows.flatten()
        if (allKeys.map(LayoutKey::id).toSet().size != allKeys.size) {
            throw LayoutFormatException("Key IDs must be unique across the layout")
        }

        val spacing = root.number("spacing")
        if (spacing < 0.0) throw LayoutFormatException("spacing must not be negative")
        return KeyboardLayout(
            id = id,
            name = name,
            script = script,
            direction = direction,
            rows = rows,
            punctuationPopup = root.stringArray("punctuationPopup"),
            numberSystem = numberSystem,
            spacing = spacing
        )
    }

    private fun JsonObject.toLayoutKey(): LayoutKey {
        val id = string("id")
        val label = string("label")
        val x = number("x")
        val y = number("y")
        val width = number("w")
        val height = number("h")
        if (id.isBlank() || label.isEmpty()) throw LayoutFormatException("Key id and label must not be blank")
        if (x < 0.0 || y < 0.0 || width <= 0.0 || height <= 0.0 ||
            !(x + width).isFinite() || !(y + height).isFinite()
        ) {
            throw LayoutFormatException("Key '$id' has invalid geometry")
        }
        return LayoutKey(
            id = id,
            label = label,
            x = x,
            y = y,
            width = width,
            height = height,
            longPress = optionalStringArray("longPress"),
            accents = optionalStringArray("accents")
        )
    }

    private fun JsonObject.string(name: String): String {
        val primitive = required(name) as? JsonPrimitive
            ?: throw LayoutFormatException("'$name' must be a string")
        if (!primitive.isString) throw LayoutFormatException("'$name' must be a string")
        return primitive.content
    }

    private fun JsonObject.number(name: String): Double {
        val primitive = required(name) as? JsonPrimitive
            ?: throw LayoutFormatException("'$name' must be a number")
        return primitive.doubleOrNull?.takeIf(Double::isFinite)
            ?: throw LayoutFormatException("'$name' must be a finite number")
    }

    private fun JsonObject.stringArray(name: String): List<String> =
        required(name).asArray(name).mapIndexed { index, value ->
            val primitive = value as? JsonPrimitive
                ?: throw LayoutFormatException("$name[$index] must be a string")
            if (!primitive.isString) throw LayoutFormatException("$name[$index] must be a string")
            primitive.content
        }

    private fun JsonObject.optionalStringArray(name: String): List<String> =
        if (containsKey(name)) stringArray(name) else emptyList()

    private fun JsonObject.required(name: String): JsonElement =
        get(name) ?: throw LayoutFormatException("Missing '$name'")

    private fun JsonObject.array(name: String): JsonArray = required(name).asArray(name)

    private fun JsonElement.asArray(context: String): JsonArray =
        this as? JsonArray ?: throw LayoutFormatException("'$context' must be an array")

    private fun JsonElement.asObject(context: String): JsonObject =
        this as? JsonObject ?: throw LayoutFormatException("'$context' must be an object")
}
