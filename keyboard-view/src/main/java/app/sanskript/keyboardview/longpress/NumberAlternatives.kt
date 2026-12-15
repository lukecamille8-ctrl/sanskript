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
        "0" to listOf("⁰", "₀", "⓪", "０", "%", "‰", "#", "°"),
        "1" to listOf("¹", "₁", "①", "½", "⅓", "¼", "⅛", "º", "ª", "+"),
        "2" to listOf("²", "₂", "②", "⅔", "⅖", "≈", "≠", "≤", "≥", "−"),
        "3" to listOf("³", "₃", "③", "⅓", "¾", "⅜", "∑", "∫", "×"),
        "4" to listOf("⁴", "₄", "④", "¼", "⅘", "÷", "√"),
        "5" to listOf("⁵", "₅", "⑤", "⅕", "⅝", "∞"),
        "6" to listOf("⁶", "₆", "⑥", "⅙", "⅚", "π"),
        "7" to listOf("⁷", "₇", "⑦", "⅐", "⅞", "₦", "₹"),
        "8" to listOf("⁸", "₈", "⑧", "⅛", "$", "€", "£", "¥"),
        "9" to listOf("⁹", "₉", "⑨", "⅑", "[", "]", "{", "}", "<", ">"),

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
     * Retrieves alternatives for a key, prioritizing user customizations and applying context ordering.
     */
    fun getAlternatives(key: String, context: NumberContext = NumberContext.ORDINARY): List<String> {
        val baseList = customMap[key] ?: defaultMap[key] ?: emptyList()
        if (baseList.isEmpty() || context == NumberContext.ORDINARY) {
            return baseList
        }

        return when (context) {
            NumberContext.SCIENTIFIC -> baseList.sortedByDescending { isScientificChar(it) }
            NumberContext.MATH -> baseList.sortedByDescending { isMathChar(it) }
            NumberContext.MEASUREMENT -> baseList.sortedByDescending { isMeasurementChar(it) }
            NumberContext.CURRENCY -> baseList.sortedByDescending { isCurrencyChar(it) }
            else -> baseList
        }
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
