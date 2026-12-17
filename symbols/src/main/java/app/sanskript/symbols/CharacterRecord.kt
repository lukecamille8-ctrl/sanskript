package app.sanskript.symbols

/**
 * Represents an assigned Unicode character or text sequence in Characters & Symbols.
 *
 * @property codePoint Primary Unicode code point scalar (or first scalar for sequences).
 * @property glyph Exact text payload inserted when selected.
 * @property name Official Unicode character name or descriptive name.
 * @property category General category / subcategory (e.g. Punctuation, Mathematics, Currency, Greek, Arrows, Accents, Scripts).
 * @property script Script assignment (e.g. Common, Latin, Greek, Cyrillic, Devanagari).
 * @property block Unicode block name (e.g. General Punctuation, Mathematical Operators).
 * @property annotations Localized CLDR annotations and keyword synonyms.
 * @property searchTags Curated search aliases and domain keywords.
 * @property variants Contextual variant glyphs belonging to this character's family.
 */
data class CharacterRecord(
    val codePoint: Int,
    val glyph: String,
    val name: String,
    val category: String,
    val script: String = "Common",
    val block: String = "",
    val annotations: List<String> = emptyList(),
    val searchTags: List<String> = emptyList(),
    val variants: List<String> = emptyList()
)
