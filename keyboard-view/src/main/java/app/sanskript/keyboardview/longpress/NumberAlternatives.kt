package app.sanskript.keyboardview.longpress

/**
 * Context types for smart long-press alternative prioritization.
 */
enum class NumberContext {
    ORDINARY,
    MATH,
    SCIENTIFIC,
    MEASUREMENT,
    CURRENCY
}

/**
 * Registry of long-press character alternatives for numbers, symbols, and letter keys.
 * Supports runtime customization and context-sensitive ordering.
 */
object NumberAlternatives {

    private val customMap = mutableMapOf<String, List<String>>()

    val defaultMap: Map<String, List<String>> = mapOf(
        // Number keys follow the owner's per-key table (CR long-press spec): superscript,
        // subscript, circled, full-width where applicable, plus the key's own fractions.
        "0" to listOf("⁰", "₀", "⓪", "０"),
        "1" to listOf("¹", "₁", "①", "½"),
        "2" to listOf("²", "₂", "②", "⅔"),
        "3" to listOf("³", "₃", "③", "⅓", "¾"),
        "4" to listOf("⁴", "₄", "④", "¼"),
        "5" to listOf("⁵", "₅", "⑤", "⅕"),
        "6" to listOf("⁶", "₆", "⑥", "⅙"),
        "7" to listOf("⁷", "₇", "⑦", "⅐"),
        "8" to listOf("⁸", "₈", "⑧", "⅛"),
        "9" to listOf("⁹", "₉", "⑨", "⅑"),

        // Secondary symbol keys
        "$" to listOf("$", "€", "£", "¥", "₩", "₹", "₦", "₱", "฿", "₫"),
        "." to listOf(".", ",", ";", ":", "…", "·"),
        "," to listOf(",", ".", ";", ":", "…", "·"),
        "-" to listOf("-", "–", "—", "−", "•"),
        "%" to listOf("%", "‰", "ⱒ"),
        "+" to listOf("+", "±", "∓"),
        "/" to listOf("/", "\\", "|"),
        "=" to listOf("=", "≠", "≈", "≡", "≤", "≥"),
        "(" to listOf("(", "[", "{", "<"),
        ")" to listOf(")", "]", "}", ">"),

        // Vowel and letter variants
        "a" to listOf("á", "à", "â", "ä", "ã", "å", "æ", "ā"),
        "e" to listOf("é", "è", "ê", "ë", "ē", "ė", "ę"),
        "i" to listOf("í", "ì", "î", "ï", "ī", "į"),
        "o" to listOf("ó", "ò", "ô", "ö", "õ", "ø", "œ", "ō"),
        "u" to listOf("ú", "ù", "û", "ü", "ū"),
        "c" to listOf("ç"),
        "n" to listOf("ñ"),
        "s" to listOf("ß", "ś", "š"),
        "z" to listOf("ź", "ż", "ž"),
    )

    /**
     * Map alias for backwards compatibility.
     */
    val map: Map<String, List<String>>
        get() = defaultMap

    /**
     * Unicode superscript modifier letters for the alphabet (owner request, CR-0012).
     * Only real code points ship: Unicode has NO superscript for `q` (checked against
     * UnicodeData 16/18 — Phonetic Extensions + Superscripts blocks); nothing is
     * fabricated in its place (master spec §9.4, docs/09 D-66).
     */
    val superscriptLetters: Map<String, String> = mapOf(
        "a" to "\u1D43", // ᵃ
        "b" to "\u1D45", // ᵇ
        "c" to "\u1D9C", // ᶜ
        "d" to "\u1D48", // ᵈ
        "e" to "\u1D49", // ᵉ
        "f" to "\u1DA0", // ᶠ
        "g" to "\u1D4D", // ᵍ
        "h" to "\u02B0", // ʰ
        "i" to "\u2071", // ⁱ
        "j" to "\u02B2", // ʲ
        "k" to "\u1D4F", // ᵏ
        "l" to "\u02E1", // ˡ
        "m" to "\u1D50", // ᵐ
        "n" to "\u207F", // ⁿ
        "o" to "\u1D52", // ᵒ
        "p" to "\u1D56", // ᵖ
        "r" to "\u02B3", // ʳ
        "s" to "\u02E2", // ˢ
        "t" to "\u1D57", // ᵗ
        "u" to "\u1D58", // ᵘ
        "v" to "\u1D5B", // ᵛ
        "w" to "\u02B7", // ʷ
        "x" to "\u02E3", // ˣ
        "y" to "\u02B8", // ʸ
        "z" to "\u1DBB" // ᶻ
    )

    /**
     * Unicode subscript letters — the complete set that exists (17 of 26). There are no
     * subscripts for b, c, d, f, g, q, w, y, z in Unicode; those keys offer their
     * superscript (and accents where defined) only, honestly (docs/09 D-66).
     */
    val subscriptLetters: Map<String, String> = mapOf(
        "a" to "\u2090", // ₐ
        "e" to "\u2091", // ₑ
        "h" to "\u2095", // ₕ
        "i" to "\u1D62", // ᵢ
        "j" to "\u2C7C", // ⱼ
        "k" to "\u2096", // ₖ
        "l" to "\u2097", // ₗ
        "m" to "\u2098", // ₘ
        "n" to "\u2099", // ₙ
        "o" to "\u2092", // ₒ
        "p" to "\u209A", // ₚ
        "r" to "\u1D63", // ᵣ
        "s" to "\u209B", // ₛ
        "t" to "\u209C", // ₜ
        "u" to "\u1D64", // ᵤ
        "v" to "\u1D65", // ᵥ
        "x" to "\u2093" // ₓ
    )

    /**
     * Retrieves alternatives for a key, prioritizing user customizations and applying context ordering.
     */
    fun getAlternatives(key: String, context: NumberContext = NumberContext.ORDINARY): List<String> {
        val baseList = customMap[key] ?: defaultMap[key] ?: emptyList()
        val withSuperSub = appendLetterSuperSubscripts(key, baseList)
        if (withSuperSub.isEmpty() || context == NumberContext.ORDINARY) {
            return withSuperSub
        }

        return when (context) {
            NumberContext.SCIENTIFIC -> withSuperSub.sortedByDescending { isScientificChar(it) }
            NumberContext.MATH -> withSuperSub.sortedByDescending { isMathChar(it) }
            NumberContext.MEASUREMENT -> withSuperSub.sortedByDescending { isMeasurementChar(it) }
            NumberContext.CURRENCY -> withSuperSub.sortedByDescending { isCurrencyChar(it) }
            else -> withSuperSub
        }
    }

    /**
     * Appends the Unicode superscript (and where it exists, subscript) variant to any
     * single-letter alphabet key, after its accents (G04 order: function → symbols →
     * accents → script variants). The same registry pattern extends to symbol keys in
     * future slices without touching call sites.
     */
    private fun appendLetterSuperSubscripts(key: String, base: List<String>): List<String> {
        val lower = key.lowercase()
        if (lower.length != 1 || lower[0] !in 'a'..'z') return base
        val superscript = superscriptLetters[lower]
        val subscript = subscriptLetters[lower]
        if (superscript == null && subscript == null) return base
        val result = base.toMutableList()
        if (superscript != null && superscript !in result) result.add(superscript)
        if (subscript != null && subscript !in result) result.add(subscript)
        return result
    }

    /**
     * Sets custom alternatives for a key.
     */
    fun setCustomAlternatives(key: String, alternatives: List<String>) {
        if (alternatives.isEmpty()) {
            customMap.remove(key)
        } else {
            customMap[key] = alternatives
        }
    }

    /**
     * Returns custom alternatives for [key] if configured, or null.
     */
    fun getCustomAlternatives(key: String): List<String>? = customMap[key]

    /**
     * Removes custom alternatives for a key.
     */
    fun removeCustomAlternatives(key: String) {
        customMap.remove(key)
    }

    /**
     * Resets all custom alternatives.
     */
    fun resetCustomAlternatives() {
        customMap.clear()
    }

    private fun isScientificChar(str: String): Boolean {
        if (str.isEmpty()) return false
        val ch = str[0]
        return ch in '⁰'..'⁹' || ch in '₀'..'₉'
    }

    private fun isMathChar(str: String): Boolean {
        return str in listOf("+", "−", "×", "÷", "=", "≠", "≈", "≤", "≥", "√", "∞", "π", "∑", "∫", "±", "∓", "≡")
    }

    private fun isMeasurementChar(str: String): Boolean {
        return str in listOf("°", "′", "″", "º", "ª")
    }

    private fun isCurrencyChar(str: String): Boolean {
        return str in listOf("$", "€", "£", "¥", "₩", "₹", "₦", "₱", "฿", "₫")
    }
}
