package app.sanskript.enginetext

import kotlin.math.ln
import kotlin.math.max

/**
 * Unigram + bigram language model used for context-aware decoding (T03, T05).
 *
 * The model is immutable after construction. It stores counts per language so the
 * decoder can keep every enabled language in one beam and rank candidates with a
 * language prior plus recent-language momentum (T04).
 *
 * @property unigrams Count per `(word, language)`.
 * @property totals Total count per language.
 * @property vocabularies Vocabulary size per language.
 * @property bigrams Bigram counts.
 */
class LanguageModel internal constructor(
    private val unigrams: Map<Pair<String, String>, Long>,
    private val totals: Map<String, Long>,
    private val vocabularies: Map<String, Int>,
    private val bigrams: BigramData
) {
    /** Languages covered by this model. */
    val languages: Set<String> = unigrams.keys.mapTo(sortedSetOf()) { it.second }

    init {
        require(unigrams.isNotEmpty()) { "A language model needs at least one word" }
    }

    /** Raw unigram count for [word] in [language], or zero. */
    fun unigramCount(word: String, language: String): Long =
        unigrams[word.lowercase() to language] ?: 0L

    /** Smoothed log unigram probability `ln P(word | language)`. */
    fun unigramLogProbability(word: String, language: String): Double {
        val total = totals[language] ?: return UNKNOWN_LOG_PROBABILITY
        val vocabulary = max(1, vocabularies[language] ?: 1)
        val count = unigramCount(word, language)
        val probability = (count + SMOOTHING) / (total + SMOOTHING * vocabulary)
        return ln(max(probability, MIN_PROBABILITY))
    }

    /** Raw bigram count for [previous] → [word] in [language], or zero. */
    fun bigramCount(previous: String?, word: String, language: String): Long {
        if (previous.isNullOrBlank()) return 0L
        return bigrams.count(previous, word, language)
    }

    /**
     * Positive context evidence for a known bigram, `ln(1 + count)`; zero when the
     * pair was never observed. Decoder scoring multiplies this by its bigram weight.
     */
    fun bigramEvidence(previous: String?, word: String, language: String): Double {
        val count = bigramCount(previous, word, language)
        return if (count > 0L) ln(1.0 + count) else 0.0
    }

    /**
     * Log language prior for [language].
     *
     * Every enabled language starts equal. The most recent language gets a momentum
     * bonus so mixed-language typing does not flip back and forth on every word.
     *
     * @param enabled Languages currently enabled by the user.
     * @param recentLanguages Most recent first.
     */
    fun languagePrior(
        language: String,
        enabled: Set<String>,
        recentLanguages: List<String> = emptyList()
    ): Double = when {
        language !in enabled -> Double.NEGATIVE_INFINITY
        recentLanguages.firstOrNull() == language -> RECENT_LANGUAGE_BONUS
        else -> 0.0
    }

    /** Next-word counts after [previous] in [language], highest first. */
    fun nextWords(previous: String, language: String, limit: Int = 3): List<Pair<String, Long>> =
        bigrams.following(previous, language).take(limit.coerceAtLeast(0))

    /** Number of stored bigrams. */
    val bigramTableSize: Int get() = bigrams.size

    companion object {
        private const val SMOOTHING = 0.5
        private const val MIN_PROBABILITY = 1e-9
        private const val UNKNOWN_LOG_PROBABILITY = -20.0

        /** Momentum bonus applied to the most recently used language. */
        const val RECENT_LANGUAGE_BONUS = 0.35

        /**
         * Builds a unigram model from every dictionary entry, optionally adding bigrams.
         */
        fun fromDictionary(
            dictionary: WordDictionary,
            bigrams: BigramData = BigramData.empty()
        ): LanguageModel {
            val unigrams = HashMap<Pair<String, String>, Long>()
            val totals = HashMap<String, Long>()
            val vocabularies = HashMap<String, Int>()
            for (entry in dictionary.words()) {
                val key = entry.word to entry.language
                unigrams[key] = (unigrams[key] ?: 0L) + entry.frequency
                totals[entry.language] = (totals[entry.language] ?: 0L) + entry.frequency
                vocabularies[entry.language] = (vocabularies[entry.language] ?: 0) + 1
            }
            return LanguageModel(unigrams, totals, vocabularies, bigrams)
        }

        /** A one-word model, useful for isolated tests. */
        fun single(word: String, language: String = "en", frequency: Long = 1L): LanguageModel =
            fromDictionary(WordDictionary(listOf(WordEntry(word, language, frequency))))
    }
}
