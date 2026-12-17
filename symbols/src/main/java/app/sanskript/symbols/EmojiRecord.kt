package app.sanskript.symbols

/**
 * Represents an official RGI emoji character or sequence in Visuals & Expressions.
 *
 * @property sequence Exact Unicode emoji sequence inserted when selected.
 * @property shortName Official CLDR emoji short name.
 * @property category Primary emoji category (e.g. Smileys, People, Animals & Nature, Food & Drink, Activities, Travel, Objects, Symbols, Flags).
 * @property skinToneSupport Whether skin-tone modifier sequences are supported for this emoji.
 * @property searchTags Localized CLDR keywords, emotions, and search synonyms.
 * @property skinToneVariants Fully qualified skin-tone modifier sequences if supported.
 */
data class EmojiRecord(
    val sequence: String,
    val shortName: String,
    val category: String,
    val skinToneSupport: Boolean = false,
    val searchTags: List<String> = emptyList(),
    val skinToneVariants: List<String> = emptyList()
)
