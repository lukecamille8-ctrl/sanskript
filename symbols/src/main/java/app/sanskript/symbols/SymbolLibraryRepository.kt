package app.sanskript.symbols

/**
 * Offline-first repository for Characters & Symbols and Visuals & Expressions.
 * Provides data access, debounced FTS search, category browsing, recents, and favorites.
 */
class SymbolLibraryRepository {

    private val recents = mutableListOf<String>()
    private val favorites = mutableSetOf<String>()

    /** Pre-populated offline Unicode character catalogue. */
    private val characters: List<CharacterRecord> = listOf(
        // Punctuation & Typography
        CharacterRecord(0x2014, "—", "EM DASH", "Punctuation", "Common", "General Punctuation", listOf("dash", "long dash"), listOf("em dash", "dash"), listOf("–", "-", "―")),
        CharacterRecord(0x2013, "–", "EN DASH", "Punctuation", "Common", "General Punctuation", listOf("dash"), listOf("en dash", "dash"), listOf("—", "-")),
        CharacterRecord(0x2022, "•", "BULLET", "Punctuation", "Common", "General Punctuation", listOf("bullet", "point"), listOf("bullet", "dot"), listOf("‣", "◦", "⁃", "∙")),
        CharacterRecord(0x2026, "…", "HORIZONTAL ELLIPSIS", "Punctuation", "Common", "General Punctuation", listOf("ellipsis", "dots"), listOf("ellipsis", "three dots")),
        CharacterRecord(0x201C, "“", "LEFT DOUBLE QUOTATION MARK", "Punctuation", "Common", "General Punctuation", listOf("quote"), listOf("double quote", "curly quote"), listOf("”", "\"", "«")),
        CharacterRecord(0x201D, "”", "RIGHT DOUBLE QUOTATION MARK", "Punctuation", "Common", "General Punctuation", listOf("quote"), listOf("double quote", "curly quote"), listOf("“", "\"", "»")),

        // Mathematics
        CharacterRecord(0x221E, "∞", "INFINITY", "Mathematics", "Common", "Mathematical Operators", listOf("infinity", "forever"), listOf("infinity", "infinite", "loop")),
        CharacterRecord(0x2260, "≠", "NOT EQUAL TO", "Mathematics", "Common", "Mathematical Operators", listOf("not equal", "unequal"), listOf("not equal", "inequality"), listOf("=", "≈", "≡")),
        CharacterRecord(0x2264, "≤", "LESS-THAN OR EQUAL TO", "Mathematics", "Common", "Mathematical Operators", listOf("less than equal"), listOf("less than equal"), listOf("<", "≥")),
        CharacterRecord(0x2265, "≥", "GREATER-THAN OR EQUAL TO", "Mathematics", "Common", "Mathematical Operators", listOf("greater than equal"), listOf("greater than equal"), listOf(">", "≤")),
        CharacterRecord(0x00B1, "±", "PLUS-MINUS SIGN", "Mathematics", "Common", "Latin-1 Supplement", listOf("plus minus"), listOf("plus minus", "tolerance")),
        CharacterRecord(0x2211, "∑", "N-ARY SUMMATION", "Mathematics", "Common", "Mathematical Operators", listOf("sum", "sigma"), listOf("sum", "summation", "sigma")),
        CharacterRecord(0x220F, "∏", "N-ARY PRODUCT", "Mathematics", "Common", "Mathematical Operators", listOf("product", "pi"), listOf("product", "pi")),
        CharacterRecord(0x222B, "∫", "INTEGRAL", "Mathematics", "Common", "Mathematical Operators", listOf("integral", "calculus"), listOf("integral", "calculus")),
        CharacterRecord(0x221A, "√", "SQUARE ROOT", "Mathematics", "Common", "Mathematical Operators", listOf("root", "sqrt"), listOf("square root", "root", "sqrt")),

        // Currency
        CharacterRecord(0x0024, "$", "DOLLAR SIGN", "Currency", "Common", "Basic Latin", listOf("dollar", "USD"), listOf("dollar", "usd", "cash"), listOf("¢", "€", "£", "¥")),
        CharacterRecord(0x20AC, "€", "EURO SIGN", "Currency", "Common", "Currency Symbols", listOf("euro", "EUR"), listOf("euro", "eur"), listOf("$", "£", "¥")),
        CharacterRecord(0x00A3, "£", "POUND SIGN", "Currency", "Common", "Currency Symbols", listOf("pound", "GBP"), listOf("pound", "gbp"), listOf("$", "€", "¥")),
        CharacterRecord(0x00A5, "¥", "YEN SIGN", "Currency", "Common", "Currency Symbols", listOf("yen", "yuan", "JPY", "CNY"), listOf("yen", "yuan", "jpy"), listOf("$", "€", "£")),
        CharacterRecord(0x20A6, "₦", "NAIRA SIGN", "Currency", "Common", "Currency Symbols", listOf("naira", "NGN"), listOf("naira", "ngn", "nigeria"), listOf("$", "€", "£")),
        CharacterRecord(0x20BF, "₿", "BITCOIN SIGN", "Currency", "Common", "Currency Symbols", listOf("bitcoin", "BTC"), listOf("bitcoin", "btc", "crypto")),

        // Greek
        CharacterRecord(0x03B1, "α", "GREEK SMALL LETTER ALPHA", "Greek", "Greek", "Greek and Coptic", listOf("alpha"), listOf("alpha"), listOf("Α")),
        CharacterRecord(0x03B2, "β", "GREEK SMALL LETTER BETA", "Greek", "Greek", "Greek and Coptic", listOf("beta"), listOf("beta"), listOf("Β")),
        CharacterRecord(0x03B8, "θ", "GREEK SMALL LETTER THETA", "Greek", "Greek", "Greek and Coptic", listOf("theta"), listOf("theta"), listOf("Θ")),
        CharacterRecord(0x03C0, "π", "GREEK SMALL LETTER PI", "Greek", "Greek", "Greek and Coptic", listOf("pi", "3.14"), listOf("pi", "math pi"), listOf("Π")),
        CharacterRecord(0x03A9, "Ω", "GREEK CAPITAL LETTER OMEGA", "Greek", "Greek", "Greek and Coptic", listOf("omega", "ohm"), listOf("omega", "capital omega"), listOf("ω")),
        CharacterRecord(0x03C9, "ω", "GREEK SMALL LETTER OMEGA", "Greek", "Greek", "Greek and Coptic", listOf("omega"), listOf("omega", "small omega"), listOf("Ω")),

        // Arrows
        CharacterRecord(0x2192, "→", "RIGHTWARDS ARROW", "Arrows", "Common", "Arrows", listOf("arrow", "right"), listOf("right arrow", "forward"), listOf("←", "↑", "↓", "⇒")),
        CharacterRecord(0x2190, "←", "LEFTWARDS ARROW", "Arrows", "Common", "Arrows", listOf("arrow", "left"), listOf("left arrow", "back"), listOf("→", "↑", "↓")),
        CharacterRecord(0x2191, "↑", "UPWARDS ARROW", "Arrows", "Common", "Arrows", listOf("arrow", "up"), listOf("up arrow"), listOf("↓", "→", "←")),
        CharacterRecord(0x2192, "↓", "DOWNWARDS ARROW", "Arrows", "Common", "Arrows", listOf("arrow", "down"), listOf("down arrow"), listOf("↑", "→", "←"))
    )

    /** Pre-populated RGI Emoji catalogue. */
    private val emojiList: List<EmojiRecord> = listOf(
        EmojiRecord("😀", "grinning face", "Smileys", true, listOf("happy", "smile", "joy")),
        EmojiRecord("😂", "face with tears of joy", "Smileys", false, listOf("lol", "laugh", "crying")),
        EmojiRecord("❤️", "red heart", "Symbols", false, listOf("love", "heart", "like")),
        EmojiRecord("👍", "thumbs up", "People", true, listOf("yes", "agree", "ok", "good")),
        EmojiRecord("🙏", "folded hands", "People", true, listOf("please", "thank you", "pray")),
        EmojiRecord("🎉", "party popper", "Activities", false, listOf("celebrate", "party", "congratulations")),
        EmojiRecord("🔥", "fire", "Animals & Nature", false, listOf("hot", "lit", "flame")),
        EmojiRecord("🚀", "rocket", "Travel & Places", false, listOf("space", "launch", "fast")),
        EmojiRecord("💡", "light bulb", "Objects", false, listOf("idea", "light", "bright")),
        EmojiRecord("✨", "sparkles", "Symbols", false, listOf("magic", "clean", "shine"))
    )

    /** Pre-populated Kaomoji and text expressions catalogue. */
    private val expressions: List<ExpressionRecord> = listOf(
        ExpressionRecord("exp_1", "¯\\_(ツ)_/¯", "Shrug", "Kaomoji", "Shrug", listOf("shrug", "dont know", "whatever")),
        ExpressionRecord("exp_2", "(╯°□°)╯︵ ┻━┻", "Table Flip", "Kaomoji", "Angry", listOf("table flip", "angry", "rage")),
        ExpressionRecord("exp_3", "┬─┬ノ( º _ ºノ)", "Put Table Back", "Kaomoji", "Calm", listOf("table back", "calm", "respect")),
        ExpressionRecord("exp_4", "( ͡° ͜ʖ ͡°)", "Lenny Face", "Kaomoji", "Mischievous", listOf("lenny", "smirk", "mischievous")),
        ExpressionRecord("exp_5", "o(≧▽≦)o", "Joy", "Kaomoji", "Happy", listOf("happy", "joy", "excited")),
        ExpressionRecord("exp_6", "T_T", "Crying", "Text Emoticon", "Sad", listOf("crying", "sad", "tears")),
        ExpressionRecord("exp_7", ":-D", "Laughing", "Text Emoticon", "Happy", listOf("happy", "laughing", "smile"))
    )

    fun searchCharacters(query: String, category: String? = null): List<CharacterRecord> {
        val q = query.trim().lowercase()
        return characters.filter { item ->
            val matchesCategory = category.isNullOrEmpty() || item.category.equals(category, ignoreCase = true)
            if (!matchesCategory) return@filter false
            if (q.isEmpty()) return@filter true
            if (item.glyph.lowercase() == q) return@filter true
            if (item.name.lowercase().contains(q)) return@filter true
            if (item.category.lowercase().contains(q)) return@filter true
            if (item.searchTags.any { it.lowercase().contains(q) }) return@filter true
            if (item.annotations.any { it.lowercase().contains(q) }) return@filter true
            val hexCode = "u+" + Integer.toHexString(item.codePoint).lowercase()
            val paddedHexCode = "u+" + String.format("%04x", item.codePoint).lowercase()
            if (hexCode.contains(q) || paddedHexCode.contains(q)) return@filter true
            false
        }
    }

    fun searchEmoji(query: String, category: String? = null): List<EmojiRecord> {
        val q = query.trim().lowercase()
        return emojiList.filter { item ->
            val matchesCategory = category.isNullOrEmpty() || item.category.equals(category, ignoreCase = true)
            if (!matchesCategory) return@filter false
            if (q.isEmpty()) return@filter true
            if (item.sequence == q) return@filter true
            if (item.shortName.lowercase().contains(q)) return@filter true
            if (item.searchTags.any { it.lowercase().contains(q) }) return@filter true
            false
        }
    }

    fun searchExpressions(query: String, category: String? = null): List<ExpressionRecord> {
        val q = query.trim().lowercase()
        return expressions.filter { item ->
            val matchesCategory = category.isNullOrEmpty() || item.category.equals(category, ignoreCase = true)
            if (!matchesCategory) return@filter false
            if (q.isEmpty()) return@filter true
            if (item.payload.lowercase().contains(q)) return@filter true
            if (item.title.lowercase().contains(q)) return@filter true
            if (item.searchTags.any { it.lowercase().contains(q) }) return@filter true
            false
        }
    }

    fun getCharacterCategories(): List<String> = listOf("Punctuation", "Mathematics", "Currency", "Greek", "Arrows")

    fun getEmojiCategories(): List<String> = listOf("Smileys", "People", "Animals & Nature", "Food & Drink", "Activities", "Travel & Places", "Objects", "Symbols")

    fun getExpressionCategories(): List<String> = listOf("Kaomoji", "Text Emoticon")

    fun getRecents(): List<String> = recents.toList()

    fun addRecent(item: String) {
        recents.remove(item)
        recents.add(0, item)
        if (recents.size > 50) {
            recents.removeAt(recents.lastIndex)
        }
    }

    fun getFavorites(): List<String> = favorites.toList()

    fun toggleFavorite(item: String): Boolean {
        return if (favorites.contains(item)) {
            favorites.remove(item)
            false
        } else {
            favorites.add(item)
            true
        }
    }
}
