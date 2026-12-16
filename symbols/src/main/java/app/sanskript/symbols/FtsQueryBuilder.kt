package app.sanskript.symbols

/**
 * Builds FTS4 MATCH expressions for library search (master spec §5).
 *
 * Pure Kotlin so the query grammar is unit-testable on the JVM. The runtime
 * database is generated at build time (tools/unicode_import) and opened
 * read-only; FTS4 is used instead of FTS5 because Android's platform SQLite
 * ships FTS3/FTS4 but not FTS5 on all supported API levels (minSdk 24).
 *
 * Rules:
 *  - Tokens are quoted so user input cannot inject FTS syntax.
 *  - Every token becomes a prefix query (`"tok"*`) for type-ahead search.
 *  - Tokens are ANDed, matching every word of the query.
 *  - Empty or blank queries return null (no MATCH clause).
 */
object FtsQueryBuilder {

    private val tokenRegex = Regex("""[\p{L}\p{N}_]+""")

    /** Builds a MATCH expression, or null when [query] has no searchable token. */
    fun build(query: String): String? {
        val tokens = tokenRegex.findAll(query).map { it.value }.take(8).toList()
        if (tokens.isEmpty()) return null
        return tokens.joinToString(" ") { token -> "\"${token}\"*" }
    }

    /**
     * Extracts a code point from a code-point style query (`U+221E`, `u+221E`,
     * `0x41`, `221E`), or -1 when [query] is not a code point. An explicit
     * prefix always means hex; a bare all-digit run of at most 3 digits is a
     * name search, not a code point. Hex validity is checked against the
     * Unicode scalar range.
     */
    fun codePointQuery(query: String): Int {
        val trimmed = query.trim()
        var hadPrefix = false
        var cleaned = trimmed
        for (prefix in listOf("U+", "u+", "0x", "0X")) {
            if (cleaned.startsWith(prefix)) {
                cleaned = cleaned.removePrefix(prefix)
                hadPrefix = true
                break
            }
        }
        cleaned = cleaned.trim()
        if (cleaned.isEmpty() || cleaned.length > 6) return -1
        if (!cleaned.all { it.isDigit() || it in 'a'..'f' || it in 'A'..'F' }) return -1
        if (!hadPrefix && cleaned.all { it.isDigit() } && cleaned.length <= 3) {
            return -1 // plain short numbers are name searches
        }
        val value = cleaned.toIntOrNull(16) ?: return -1
        // Reject surrogates and the negative range; unassigned is allowed
        // (the database simply has no row and reports no result).
        if (value < 0 || value in 0xD800..0xDFFF || value > 0x10FFFF) return -1
        return value
    }

    /**
     * True when [query] looks like a pasted glyph (1–2 chars after trimming,
     * not digits-only) so the caller can offer an exact code-point lookup
     * first. Digits-only stays a name search, consistent with
     * [codePointQuery]: "42" must not become a lookup of U+0042 'B'.
     */
    fun isPastedGlyph(query: String): Boolean {
        val trimmed = query.trim()
        if (trimmed.isEmpty() || trimmed.length > 2) return false
        if (trimmed.all { it.isDigit() }) return false
        val codePoints = trimmed.codePoints().toArray()
        return codePoints.isNotEmpty() && codePoints.all { it > 0x20 }
    }
}
