package app.sanskript.enginetext

import kotlin.math.exp
import kotlin.math.max

/**
 * Predictive punctuation result (T13, AL04).
 *
 * @property probabilities Probability per mark; keys are `,`, `.`, `?`, `!`.
 * @property topMark Highest-probability mark.
 * @property chipVisible True when [topMark] clears the configured chip threshold.
 * @property shouldAutoInsert True only when auto-insert is enabled and the top
 *   probability clears the 0.85 safety floor.
 */
data class PunctuationPrediction(
    val probabilities: Map<Char, Double>,
    val topMark: Char,
    val chipVisible: Boolean,
    val shouldAutoInsert: Boolean
) {
    /** Probability of [mark]. */
    fun probabilityOf(mark: Char): Double = probabilities[mark] ?: 0.0
}

/**
 * Lightweight predictive punctuation model (`docs/23_ALGORITHMS.md §5`).
 *
 * The model scores four marks with transparent features: sentence-opening question
 * words, question auxiliaries, sentence length, and comma cues. It is deterministic,
 * runs locally, and never inserts punctuation unless the user enabled auto-insert
 * and confidence clears the 0.85 safety floor.
 *
 * @property threshold Chip visibility threshold, constrained to 0.3–0.85.
 * @property autoInsertEnabled User setting; off by default.
 */
class PunctuationModel(
    threshold: Double = DEFAULT_THRESHOLD,
    val autoInsertEnabled: Boolean = false
) {
    /** Chip threshold in the documented 0.3–0.85 range. */
    val threshold: Double = threshold.also {
        require(it in MIN_THRESHOLD..MAX_THRESHOLD) {
            "Punctuation threshold must be within $MIN_THRESHOLD..$MAX_THRESHOLD"
        }
    }

    /**
     * Predicts the most likely punctuation mark after [text].
     *
     * @param text Current sentence text (no trailing punctuation required).
     * @param language ISO 639-1 language code; supported cues fall back to English.
     */
    fun predict(text: String, language: String = "en"): PunctuationPrediction {
        val trimmed = text.trim()
        val tokens = trimmed.split(Regex("\\s+")).filter(String::isNotBlank)
        val firstWord = tokens.firstOrNull()?.lowercase()?.trim(',', '.', '?', '!')
        val lastWord = tokens.lastOrNull()?.lowercase()?.trim(',', '.', '?', '!')
        val length = trimmed.length

        var period = 0.9 + 0.02 * minOf(length, 30)
        var comma = 0.2
        var question = 0.0
        var exclamation = 0.1

        if (tokens.size >= 5) comma += 0.5
        if (lastWord in COMMA_CUES) comma += 0.8
        if (firstWord in QUESTION_STARTERS) question += 2.2
        if (firstWord in WH_WORDS) question += 0.8
        if (tokens.drop(1).any { it.lowercase() in QUESTION_AUXILIARIES }) question += 0.5
        if (lastWord in QUESTION_AUXILIARIES) question += 0.8
        if (trimmed.endsWith("?")) question += 1.0
        if (firstWord in EXCLAMATION_STARTERS) exclamation += 2.2
        if (lastWord in EXCLAMATION_STARTERS) exclamation += 1.2

        val expPeriod = exp(period)
        val expComma = exp(comma)
        val expQuestion = exp(question)
        val expExclamation = exp(exclamation)
        val total = expPeriod + expComma + expQuestion + expExclamation
        val probabilities = linkedMapOf(
            ',' to expComma / total,
            '.' to expPeriod / total,
            '?' to expQuestion / total,
            '!' to expExclamation / total
        )
        val topMark = probabilities.entries.maxByOrNull { it.value }?.key ?: '.'
        val topProbability = probabilities.values.maxOrNull() ?: 0.0
        val chipVisible = topProbability >= threshold
        val shouldAutoInsert = autoInsertEnabled &&
            topProbability >= AUTO_INSERT_FLOOR &&
            topMark in setOf(',', '.', '?', '!')
        return PunctuationPrediction(
            probabilities = probabilities,
            topMark = topMark,
            chipVisible = chipVisible,
            shouldAutoInsert = shouldAutoInsert
        )
    }

    /** Marks whose probability clears the chip threshold, best first. */
    fun chipCandidates(text: String, language: String = "en"): List<Char> {
        val prediction = predict(text, language)
        return prediction.probabilities.entries
            .filter { it.value >= threshold }
            .sortedWith(compareByDescending<Map.Entry<Char, Double>> { it.value }.thenBy { it.key })
            .map(Map.Entry<Char, Double>::key)
    }

    companion object {
        /** Default chip threshold from docs/23 §5. */
        const val DEFAULT_THRESHOLD: Double = 0.6

        /** Lowest configurable threshold. */
        const val MIN_THRESHOLD: Double = 0.3

        /** Highest configurable threshold. */
        const val MAX_THRESHOLD: Double = 0.85

        /** Auto-insert only above this probability. */
        const val AUTO_INSERT_FLOOR: Double = 0.85

        private val WH_WORDS = setOf("what", "where", "when", "who", "whom", "whose", "why", "how", "which")
        private val QUESTION_STARTERS = WH_WORDS + setOf(
            "do", "does", "did", "can", "could", "will", "would", "should",
            "is", "are", "am", "was", "were", "have", "has", "had", "may", "might"
        )
        private val QUESTION_AUXILIARIES = setOf(
            "do", "does", "did", "can", "could", "will", "would", "should",
            "is", "are", "am", "was", "were", "have", "has", "had"
        )
        private val COMMA_CUES = setOf(
            "and", "but", "or", "so", "because", "however", "although", "while", "if", "then"
        )
        private val EXCLAMATION_STARTERS = setOf(
            "wow", "hey", "yay", "oh", "ah", "awesome", "amazing", "congratulations",
            "congrats", "great", "perfect"
        )
    }
}
