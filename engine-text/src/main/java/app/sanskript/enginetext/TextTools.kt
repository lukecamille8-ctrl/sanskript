package app.sanskript.enginetext

/**
 * Standalone "i" and common contraction fixes (T16).
 *
 * The keyboard never rewrites silently: callers preview the suggestion and apply it
 * through the normal undoable path. This model only produces the fixed form.
 */
object ContractionModel {
    private val fixes: Map<String, String> = mapOf(
        "i" to "I",
        "im" to "I'm",
        "ive" to "I've",
        "id" to "I'd",
        "ill" to "I'll",
        "dont" to "don't",
        "cant" to "can't",
        "wont" to "won't",
        "isnt" to "isn't",
        "arent" to "aren't",
        "wasnt" to "wasn't",
        "werent" to "weren't",
        "doesnt" to "doesn't",
        "didnt" to "didn't",
        "dint" to "didn't",
        "couldnt" to "couldn't",
        "wouldnt" to "wouldn't",
        "shouldnt" to "shouldn't",
        "havent" to "haven't",
        "hasnt" to "hasn't",
        "hadnt" to "hadn't",
        "thats" to "that's",
        "whats" to "what's",
        "wheres" to "where's",
        "whos" to "who's",
        "lets" to "let's",
        "youre" to "you're",
        "youve" to "you've",
        "theyre" to "they're",
        "weve" to "we've"
    )

    /**
     * Returns the fixed form of [word], or null when no fix applies.
     *
     * @param word Lowercase word token.
     */
    fun fix(word: String): String? = fixes[word.trim().lowercase()]

    /**
     * Fixes standalone lowercase `i` in [text] while leaving other words intact.
     */
    fun fixStandaloneI(text: String): String =
        Regex("(^|[^\\p{L}])i(?=$|[^\\p{L}])").replace(text) { match ->
            match.groupValues[1] + "I"
        }

    /** True when [word] has a contraction/standalone-I fix. */
    fun hasFix(word: String): Boolean = fixes.containsKey(word.trim().lowercase())
}

/**
 * Auto-capitalization control (T17).
 *
 * @property enabled User setting; when false text passes through unchanged.
 */
class AutoCapitalizer(private val enabled: Boolean = true) {
    /**
     * Capitalizes the first letter and letters after sentence-ending punctuation.
     */
    fun apply(text: String): String {
        if (!enabled) return text
        val builder = StringBuilder(text.length)
        var capitalizeNext = true
        for (char in text) {
            if (capitalizeNext && char.isLetter()) {
                builder.append(char.uppercaseChar())
                capitalizeNext = false
            } else {
                builder.append(char)
                if (char == '.' || char == '!' || char == '?' || char == '\n') {
                    capitalizeNext = true
                }
            }
        }
        return builder.toString()
    }

    /** True when the next typed letter should be capitalized. */
    fun shouldCapitalize(previousText: String): Boolean {
        if (!enabled) return false
        val trimmed = previousText.trimEnd()
        if (trimmed.isEmpty()) return true
        val last = trimmed.last()
        return last == '.' || last == '!' || last == '?' || last == '\n' ||
            last == ':' || last == ';'
    }
}

/**
 * Emoticon → emoji conversion (T18), off by default at the setting layer.
 *
 * @property enabled Whether conversion is active.
 */
class EmoticonConverter(private val enabled: Boolean = true) {
    private val replacements: List<Pair<String, String>> = listOf(
        ":-)" to "🙂",
        ":)" to "🙂",
        ":-(" to "🙁",
        ":(" to "🙁",
        ";)" to "😉",
        ";-)" to "😉",
        ":D" to "😄",
        ":-D" to "😄",
        ":P" to "😛",
        ":-P" to "😛",
        ":/" to "😕",
        ":-/" to "😕",
        "<3" to "❤️",
        ":O" to "😮",
        ":-O" to "😮"
    )

    /**
     * Converts standalone emoticons in [text]; unknown text is untouched.
     */
    fun convert(text: String): String {
        if (!enabled) return text
        var result = text
        for ((emoticon, emoji) in replacements.sortedByDescending { it.first.length }) {
            result = replaceStandalone(result, emoticon, emoji)
        }
        return result
    }

    private fun replaceStandalone(text: String, emoticon: String, emoji: String): String {
        val builder = StringBuilder(text.length)
        var index = 0
        while (index < text.length) {
            val match = text.regionMatches(index, emoticon, 0, emoticon.length)
            val leftBoundary = index == 0 || text[index - 1].isWhitespace()
            val end = index + emoticon.length
            val rightBoundary = end >= text.length || text[end].isWhitespace() ||
                text[end] in ".,!?;:"
            if (match && leftBoundary && rightBoundary) {
                builder.append(emoji)
                index = end
            } else {
                builder.append(text[index])
                index++
            }
        }
        return builder.toString()
    }
}

/**
 * Time-aware greeting suggestions (T25).
 *
 * Greetings are only offered on an empty composer; they never replace typed text.
 */
class GreetingModel {
    /**
     * Returns the greeting for [hourOfDay] in [language], or null outside 0–23.
     *
     * @param hourOfDay Local wall-clock hour.
     */
    fun greeting(hourOfDay: Int, language: String = "en"): String? {
        if (hourOfDay !in 0..23) return null
        val part = when (hourOfDay) {
            in 5..11 -> GreetingPart.MORNING
            in 12..16 -> GreetingPart.AFTERNOON
            in 17..21 -> GreetingPart.EVENING
            else -> GreetingPart.NIGHT
        }
        return when (language.lowercase()) {
            "fr" -> when (part) {
                GreetingPart.MORNING -> "Bonjour"
                GreetingPart.AFTERNOON -> "Bon après-midi"
                GreetingPart.EVENING -> "Bonsoir"
                GreetingPart.NIGHT -> "Bonne nuit"
            }
            "de" -> when (part) {
                GreetingPart.MORNING -> "Guten Morgen"
                GreetingPart.AFTERNOON -> "Guten Tag"
                GreetingPart.EVENING -> "Guten Abend"
                GreetingPart.NIGHT -> "Gute Nacht"
            }
            "es" -> when (part) {
                GreetingPart.MORNING -> "Buenos días"
                GreetingPart.AFTERNOON -> "Buenas tardes"
                GreetingPart.EVENING -> "Buenas noches"
                GreetingPart.NIGHT -> "Buenas noches"
            }
            else -> when (part) {
                GreetingPart.MORNING -> "Good morning"
                GreetingPart.AFTERNOON -> "Good afternoon"
                GreetingPart.EVENING -> "Good evening"
                GreetingPart.NIGHT -> "Good night"
            }
        }
    }

    /** Up to three greetings for the hour, primary first. */
    fun suggestions(hourOfDay: Int, language: String = "en"): List<String> {
        val primary = greeting(hourOfDay, language) ?: return emptyList()
        val extra = when (language.lowercase()) {
            "fr" -> listOf("Salut", "Bonjour")
            "de" -> listOf("Hallo", "Hi")
            "es" -> listOf("Hola", "Buenas")
            else -> listOf("Hi", "Hello")
        }
        return (listOf(primary) + extra).distinct().take(3)
    }

    private enum class GreetingPart { MORNING, AFTERNOON, EVENING, NIGHT }
}

/**
 * Emoji and sticker prediction (T11) from local cues plus personal usage counts.
 */
class EmojiPredictor {
    private val personalUsage = HashMap<String, Int>()

    private val cueMap: List<Pair<Set<String>, List<String>>> = listOf(
        setOf("birthday", "cake") to listOf("🎂", "🎉", "🥳"),
        setOf("love", "heart", "miss") to listOf("❤️", "😍", "🥰"),
        setOf("happy", "great", "awesome", "yay") to listOf("😊", "🎉", "✨"),
        setOf("sad", "cry", "sorry") to listOf("😢", "💔", "🫂"),
        setOf("laugh", "funny", "lol") to listOf("😂", "🤣", "😆"),
        setOf("thanks", "thank", "grateful") to listOf("🙏", "❤️", "😊"),
        setOf("congratulations", "congrats", "won") to listOf("🎉", "🥳", "👏"),
        setOf("hello", "hi", "hey") to listOf("👋", "😊", "✨"),
        setOf("night", "sleep", "tired") to listOf("🌙", "😴", "💤"),
        setOf("food", "pizza", "hungry") to listOf("🍕", "😋", "🍽️"),
        setOf("coffee", "morning") to listOf("☕", "🌅", "😊"),
        setOf("party", "celebrate") to listOf("🎉", "🥳", "🎊")
    )

    /**
     * Predicts up to [limit] emoji for [contextText].
     */
    fun predict(contextText: String, limit: Int = 3): List<String> {
        val words = contextText.lowercase().split(Regex("[^\\p{L}]+")).filter(String::isNotBlank)
        val scored = LinkedHashMap<String, Int>()
        for ((cues, emoji) in cueMap) {
            val matches = words.count { it in cues }
            if (matches == 0) continue
            emoji.forEachIndexed { index, value ->
                scored[value] = (scored[value] ?: 0) + matches * (emoji.size - index)
            }
        }
        for ((emoji, count) in personalUsage) {
            scored[emoji] = (scored[emoji] ?: 0) + count
        }
        return scored.entries
            .sortedWith(compareByDescending<Map.Entry<String, Int>> { it.value }.thenBy { it.key })
            .map(Map.Entry<String, Int>::key)
            .take(limit)
    }

    /** Records an emoji the user actually chose (local only). */
    fun recordUsage(emoji: String) {
        val normalized = emoji.trim()
        if (normalized.isEmpty()) return
        personalUsage[normalized] = (personalUsage[normalized] ?: 0) + 1
    }

    /** Personal emoji counts for diagnostics. */
    fun usage(): Map<String, Int> = personalUsage.toMap()

    /** Clears personal emoji usage (incognito/reset). */
    fun clear() {
        personalUsage.clear()
    }
}
