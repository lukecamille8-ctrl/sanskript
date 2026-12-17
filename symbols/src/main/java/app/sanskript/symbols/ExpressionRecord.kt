package app.sanskript.symbols

/**
 * Represents a text expression, kaomoji, or text emoticon in Visuals & Expressions.
 *
 * @property id Stable unique identifier.
 * @property payload Exact multi-character text sequence inserted when selected.
 * @property title Descriptive name or emotion label (e.g. Shrug, Happy, Table Flip).
 * @property category Expressive category (e.g. Kaomoji, Text Emoticon, ASCII Art).
 * @property subcategory Emotion or action subcategory (e.g. Joy, Love, Apology, Animals).
 * @property searchTags Emotion, action, and keyword tags for searching.
 */
data class ExpressionRecord(
    val id: String,
    val payload: String,
    val title: String,
    val category: String,
    val subcategory: String = "",
    val searchTags: List<String> = emptyList()
)
