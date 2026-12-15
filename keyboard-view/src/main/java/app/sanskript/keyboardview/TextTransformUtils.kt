package app.sanskript.keyboardview

/**
 * Text transformation utilities for Shift key selection transformations.
 */
object TextTransformUtils {

    /**
     * Converts [text] to UPPERCASE.
     */
    fun toUppercase(text: String): String = text.uppercase()

    /**
     * Converts [text] to lowercase.
     */
    fun toLowercase(text: String): String = text.lowercase()

    /**
     * Converts [text] to Title Case (capitalizes the first letter of each word).
     */
    fun toTitleCase(text: String): String {
        if (text.isEmpty()) return text
        return text.split(" ").joinToString(" ") { word ->
            if (word.isEmpty()) word
            else word.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
        }
    }

    /**
     * Converts [text] to Sentence case (capitalizes the first letter of sentences).
     */
    fun toSentenceCase(text: String): String {
        if (text.isEmpty()) return text
        val sb = StringBuilder(text.length)
        var capitalizeNext = true
        for (i in text.indices) {
            val ch = text[i]
            if (capitalizeNext && ch.isLetter()) {
                sb.append(ch.titlecaseChar())
                capitalizeNext = false
            } else {
                sb.append(ch)
                if (ch == '.' || ch == '!' || ch == '?') {
                    capitalizeNext = true
                }
            }
        }
        return sb.toString()
    }

    /**
     * Converts [text] to Toggle Case (switches case of every letter).
     */
    fun toToggleCase(text: String): String {
        if (text.isEmpty()) return text
        val sb = StringBuilder(text.length)
        for (ch in text) {
            when {
                ch.isUpperCase() -> sb.append(ch.lowercaseChar())
                ch.isLowerCase() -> sb.append(ch.titlecaseChar())
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    /**
     * Cycles [text] through case transformations:
     * UPPERCASE -> lowercase -> Title Case -> Sentence case -> Toggle Case -> UPPERCASE.
     */
    fun nextTransformedText(text: String): String {
        if (text.isEmpty()) return text
        val hasLetters = text.any { it.isLetter() }
        if (!hasLetters) return text

        val isAllUpper = text.all { !it.isLetter() || it.isUpperCase() }
        val isAllLower = text.all { !it.isLetter() || it.isLowerCase() }
        val title = toTitleCase(text)
        val sentence = toSentenceCase(text)

        return when {
            isAllLower -> toUppercase(text)
            isAllUpper -> toLowercase(text)
            text == title -> sentence
            text == sentence -> toToggleCase(text)
            else -> toUppercase(text)
        }
    }
}
