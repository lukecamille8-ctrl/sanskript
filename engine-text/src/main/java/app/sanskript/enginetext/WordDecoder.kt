package app.sanskript.enginetext

import kotlin.math.ln
import kotlin.math.max

/**
 * Context for one word decode (T03, T04, T14, T15, T19, T31).
 *
 * @property previousWord Last committed word, used for bigram context.
 * @property languages Enabled languages; empty means every dictionary language.
 * @property recentLanguages Most recent language first, for language momentum.
 * @property mode Global autocorrect mode.
 * @property languageModes Optional per-language overrides (T15); the weaker mode wins.
 * @property personalWords Learned names/slang that must never be overwritten (T06).
 * @property blacklist Words that must never be suggested (T06).
 * @property mistakeMemory Optional personal typo fast path (T08).
 * @property correctionLock Optional session lock (T31).
 */
data class DecodingContext(
    val previousWord: String? = null,
    val languages: Set<String> = emptySet(),
    val recentLanguages: List<String> = emptyList(),
    val mode: AutocorrectMode = AutocorrectMode.BALANCED,
    val languageModes: Map<String, AutocorrectMode> = emptyMap(),
    val personalWords: Set<String> = emptySet(),
    val blacklist: Set<String> = emptySet(),
    val mistakeMemory: MistakeMemory? = null,
    val correctionLock: CorrectionLock? = null
)

/**
 * One ranked candidate from the noisy-channel decoder.
 *
 * @property word Candidate word.
 * @property language Language of the dictionary entry.
 * @property score Final score (higher is better).
 * @property editCost Total edit cost from the typed sequence.
 * @property editCount Number of edit operations.
 */
data class DecoderCandidate(
    val word: String,
    val language: String,
    val score: Double,
    val editCost: Double,
    val editCount: Int
)

/**
 * Result of decoding one word.
 *
 * @property typed Lowercased typed sequence.
 * @property best Word to commit: [typed] unless [applied] is true.
 * @property applied True when the best candidate may replace the typed word.
 * @property suggestions Ranked suggestions, best first (at most three).
 * @property mode Effective global mode used.
 */
data class DecodeResult(
    val typed: String,
    val best: String,
    val applied: Boolean,
    val suggestions: List<DecoderCandidate>,
    val mode: AutocorrectMode
) {
    /** Highest-ranked candidate, or null. */
    val topCandidate: DecoderCandidate? get() = suggestions.firstOrNull()
}

/**
 * Noisy-channel word decoder implemented over the dictionary trie with a bounded
 * beam (`docs/23_ALGORITHMS.md §1–2`, AL01).
 *
 * The decoder is deterministic: identical input, state, and context produce an
 * identical [DecodeResult]. It never touches the network and never stores text.
 *
 * @property layout Active physical layout; edit costs derive from its geometry.
 * @property dictionary Dictionary/trie to search.
 * @property languageModel Unigram + bigram model for context.
 * @property beamWidth Maximum live states per input position.
 * @property maxInsertions Maximum missing-letter insertions per word.
 */
class WordDecoder(
    val layout: TouchLayout,
    val dictionary: WordDictionary,
    val languageModel: LanguageModel = LanguageModel.fromDictionary(dictionary),
    private val beamWidth: Int = 40,
    private val maxInsertions: Int = 2
) {
    init {
        require(beamWidth > 0) { "beamWidth must be positive" }
        require(maxInsertions >= 0) { "maxInsertions must not be negative" }
    }

    private val dictionaryLanguages: Set<String> =
        dictionary.words().mapTo(sortedSetOf(), WordEntry::language)

    /**
     * Decodes [typed] with [context].
     *
     * @param typed Lowercase or mixed-case typed letters; normalized to lowercase.
     */
    fun decode(typed: String, context: DecodingContext = DecodingContext()): DecodeResult {
        val normalized = typed.lowercase()
        val mode = context.mode
        if (normalized.isEmpty() || normalized.any { !it.isLetter() && it != '\'' }) {
            return DecodeResult(normalized, normalized, applied = false, suggestions = emptyList(), mode = mode)
        }
        if (!mode.allowsSuggestions) {
            return DecodeResult(normalized, normalized, applied = false, suggestions = emptyList(), mode = mode)
        }
        val languages = if (context.languages.isEmpty()) dictionaryLanguages else context.languages
        remembered(normalized, context, languages)?.let { return it }
        val completed = search(normalized.map(Observation::of))
        val candidates = rank(normalized, completed, context, languages)
        if (candidates.isEmpty()) {
            return DecodeResult(normalized, normalized, applied = false, suggestions = emptyList(), mode = mode)
        }
        val typedEntry = dictionary.entry(normalized)
        val typedProtected = (typedEntry != null && typedEntry.language in languages) ||
            normalized in context.personalWords
        val typedScore = if (typedProtected) {
            score(normalized, normalized, typedEntry?.language ?: languages.first(), 0.0, context, languages)
        } else {
            Double.NEGATIVE_INFINITY
        }
        val top = candidates.first()
        val wordLocked = context.correctionLock?.isWordLocked(normalized) == true
        val topLocked = context.correctionLock?.isLocked(normalized, top.word) == true
        val visible = if (context.correctionLock == null) {
            candidates
        } else {
            candidates.filterNot { context.correctionLock.isLocked(normalized, it.word) }
        }
        val effectiveMode = effectiveModeFor(top.language, context)
        val runnerUp = candidates.getOrNull(1)
        val marginOk = if (runnerUp == null) {
            true
        } else {
            top.score - runnerUp.score >= effectiveMode.candidateMargin
        }
        val applies = when {
            wordLocked || topLocked -> false
            !effectiveMode.allowsApply -> false
            top.editCost > effectiveMode.maxEditCost -> false
            typedProtected -> {
                val hasBigram = context.previousWord != null &&
                    languageModel.bigramCount(context.previousWord, top.word, top.language) > 0
                val contextOk = hasBigram || effectiveMode == AutocorrectMode.AGGRESSIVE
                contextOk && top.score >= typedScore + effectiveMode.realWordMargin
            }
            else -> marginOk
        }
        val best = if (applies) top.word else normalized
        return DecodeResult(
            typed = normalized,
            best = best,
            applied = applies,
            suggestions = visible.take(MAX_SUGGESTIONS),
            mode = mode
        )
    }

    /**
     * Decodes a sequence of Gaussian touch distributions (`docs/23_ALGORITHMS.md §2`).
     *
     * Unlike the deterministic [decode] overload, every top-four key probability feeds
     * the beam path score (`log p`), so a near-miss tap that lands slightly off the
     * intended key still decodes correctly without being treated as an explicit edit.
     * Edit operations remain available on top of the distributions with the same cost
     * table. The Gaussian model itself lives in [TouchModel].
     *
     * @param frames Touch distributions for one word, in typing order.
     */
    fun decodeTouches(frames: List<TouchFrame>, context: DecodingContext = DecodingContext()): DecodeResult {
        val typed = frames.joinToString(separator = "") { frame -> frame.top.toString() }
        if (typed.isEmpty()) {
            return DecodeResult("", "", applied = false, suggestions = emptyList(), mode = context.mode)
        }
        if (!context.mode.allowsSuggestions) {
            return DecodeResult(typed, typed, applied = false, suggestions = emptyList(), mode = context.mode)
        }
        val languages = if (context.languages.isEmpty()) dictionaryLanguages else context.languages
        remembered(typed, context, languages)?.let { return it }
        val completed = search(frames.map { it.asObservation() })
        val candidates = rank(typed, completed, context, languages)
        if (candidates.isEmpty()) {
            return DecodeResult(typed, typed, applied = false, suggestions = emptyList(), mode = context.mode)
        }
        val typedEntry = dictionary.entry(typed)
        val typedProtected = (typedEntry != null && typedEntry.language in languages) ||
            typed in context.personalWords
        val typedScore = if (typedProtected) {
            score(typed, typed, typedEntry?.language ?: languages.first(), 0.0, context, languages)
        } else {
            Double.NEGATIVE_INFINITY
        }
        val top = candidates.first()
        val wordLocked = context.correctionLock?.isWordLocked(typed) == true
        val topLocked = context.correctionLock?.isLocked(typed, top.word) == true
        val visible = if (context.correctionLock == null) {
            candidates
        } else {
            candidates.filterNot { context.correctionLock.isLocked(typed, it.word) }
        }
        val effectiveMode = effectiveModeFor(top.language, context)
        val runnerUp = candidates.getOrNull(1)
        val marginOk = if (runnerUp == null) {
            true
        } else {
            top.score - runnerUp.score >= effectiveMode.candidateMargin
        }
        val applies = when {
            wordLocked || topLocked -> false
            !effectiveMode.allowsApply -> false
            top.editCost > effectiveMode.maxEditCost -> false
            typedProtected -> {
                val hasBigram = context.previousWord != null &&
                    languageModel.bigramCount(context.previousWord, top.word, top.language) > 0
                val contextOk = hasBigram || effectiveMode == AutocorrectMode.AGGRESSIVE
                contextOk && top.score >= typedScore + effectiveMode.realWordMargin
            }
            else -> marginOk
        }
        val best = if (applies) top.word else typed
        return DecodeResult(
            typed = typed,
            best = best,
            applied = applies,
            suggestions = visible.take(MAX_SUGGESTIONS),
            mode = context.mode
        )
    }

    /**
     * Constant-time Mistake Memory fast path (`docs/23_ALGORITHMS.md §6`).
     *
     * Only fires when the same touch pattern has been confirmed at least twice, the
     * typed form is not itself a dictionary word, the remembered word exists in an
     * enabled language, and the active mode allows applying it. The result carries the
     * same ranked candidate shape as a normal decode.
     */
    private fun remembered(
        typed: String,
        context: DecodingContext,
        languages: Set<String>
    ): DecodeResult? {
        val memory = context.mistakeMemory ?: return null
        val correction = memory.preferredCorrection(layout.id, typed) ?: return null
        val entry = dictionary.entry(correction) ?: return null
        if (entry.language !in languages) return null
        if (dictionary.entry(typed) != null) return null
        if (context.correctionLock?.isWordLocked(typed) == true) return null
        if (context.correctionLock?.isLocked(typed, correction) == true) return null
        val mode = effectiveModeFor(entry.language, context)
        if (!mode.allowsApply) return null
        val editCost = weightedEditDistance(typed, correction)
        if (editCost > mode.maxEditCost) return null
        val finalScore = score(typed, correction, entry.language, -editCost, context, languages)
        if (finalScore == Double.NEGATIVE_INFINITY) return null
        val candidate = DecoderCandidate(
            word = correction,
            language = entry.language,
            score = finalScore,
            editCost = editCost,
            editCount = editCount(typed, correction)
        )
        return DecodeResult(
            typed = typed,
            best = correction,
            applied = true,
            suggestions = listOf(candidate),
            mode = context.mode
        )
    }

    /**
     * Weighted Damerau-Levenshtein (optimal string alignment) cost using the layout
     * substitution table plus the document's transposition cost.
     */
    private fun weightedEditDistance(from: String, to: String): Double {
        var twoBack = DoubleArray(to.length + 1)
        var previous = DoubleArray(to.length + 1) { it.toDouble() * INSERTION_COST }
        for (i in 1..from.length) {
            val current = DoubleArray(to.length + 1)
            current[0] = i * DELETION_COST
            for (j in 1..to.length) {
                val substitution = previous[j - 1] +
                    if (from[i - 1] == to[j - 1]) 0.0 else layout.substitutionPenalty(from[i - 1], to[j - 1])
                val deletion = previous[j] + DELETION_COST
                val insertion = current[j - 1] + INSERTION_COST
                var best = minOf(substitution, deletion, insertion)
                if (i > 1 && j > 1 && from[i - 1] == to[j - 2] && from[i - 2] == to[j - 1]) {
                    best = minOf(best, twoBack[j - 2] + TRANSPOSITION_COST)
                }
                current[j] = best
            }
            twoBack = previous
            previous = current
        }
        return previous[to.length]
    }

    /** Number of edit operations in the optimal weighted alignment. */
    private fun editCount(from: String, to: String): Int {
        var twoBack = IntArray(to.length + 1)
        var previous = IntArray(to.length + 1) { it }
        for (i in 1..from.length) {
            val current = IntArray(to.length + 1)
            current[0] = i
            for (j in 1..to.length) {
                val cost = if (from[i - 1] == to[j - 1]) 0 else 1
                var best = minOf(previous[j - 1] + cost, previous[j] + 1, current[j - 1] + 1)
                if (i > 1 && j > 1 && from[i - 1] == to[j - 2] && from[i - 2] == to[j - 1]) {
                    best = minOf(best, twoBack[j - 2] + 1)
                }
                current[j] = best
            }
            twoBack = previous
            previous = current
        }
        return previous[to.length]
    }

    private fun effectiveModeFor(language: String, context: DecodingContext): AutocorrectMode {
        val override = context.languageModes[language] ?: context.mode
        return context.mode.weaker(override)
    }

    private fun score(
        typed: String,
        word: String,
        language: String,
        pathScore: Double,
        context: DecodingContext,
        languages: Set<String>
    ): Double {
        val languagePrior = languageModel.languagePrior(language, languages, context.recentLanguages)
        if (languagePrior == Double.NEGATIVE_INFINITY) return Double.NEGATIVE_INFINITY
        val unigram = languageModel.unigramLogProbability(word, language)
        val bigram = languageModel.bigramEvidence(context.previousWord, word, language)
        val personal = if (word in context.personalWords) PERSONAL_BONUS else 0.0
        val mistake = context.mistakeMemory?.boost(layout.id, typed, word) ?: 0.0
        return pathScore +
            UNIGRAM_WEIGHT * unigram +
            BIGRAM_WEIGHT * bigram +
            LANGUAGE_WEIGHT * languagePrior +
            personal + mistake
    }

    private fun rank(
        typed: String,
        states: List<State>,
        context: DecodingContext,
        languages: Set<String>
    ): List<DecoderCandidate> {
        val blacklist = context.blacklist.mapTo(HashSet()) { it.lowercase() }
        val candidates = ArrayList<DecoderCandidate>(states.size)
        for (state in states) {
            val entry = state.node.entry ?: continue
            val word = state.prefix
            if (entry.language !in languages) continue
            if (word in blacklist) continue
            if (context.correctionLock?.isLocked(typed, word) == true) continue
            val mode = effectiveModeFor(entry.language, context)
            if (!mode.allowsSuggestions) continue
            if (state.editCost > mode.maxEditCost) continue
            val finalScore = score(typed, word, entry.language, state.pathScore, context, languages)
            if (finalScore == Double.NEGATIVE_INFINITY) continue
            candidates.add(
                DecoderCandidate(
                    word = word,
                    language = entry.language,
                    score = finalScore,
                    editCost = state.editCost,
                    editCount = state.editCount
                )
            )
        }
        return candidates.sortedWith(
            compareByDescending<DecoderCandidate> { it.score }
                .thenBy { it.word }
                .thenBy { it.language }
        )
    }

    /** One decoder input column: either a deterministic letter or a touch distribution. */
    private class Observation(
        val top: Char,
        val distribution: Map<Char, Double>
    ) {
        companion object {
            /** Deterministic observation for the `decode(String)` overload. */
            fun of(char: Char): Observation = Observation(char, mapOf(char to 1.0))
        }
    }

    private fun TouchFrame.asObservation(): Observation {
        val distribution = LinkedHashMap<Char, Double>(probabilities.size)
        for (touch in probabilities) distribution[touch.char] = touch.probability
        return Observation(top, distribution)
    }

    private fun search(observations: List<Observation>): List<State> {
        val length = observations.size
        val layers = Array(length + 1) { LinkedHashMap<String, State>() }
        layers[0][""] = State(
            prefix = "",
            node = dictionary.root,
            editCost = 0.0,
            editCount = 0,
            insertions = 0,
            pathScore = 0.0
        )
        val completed = ArrayList<State>()
        for (index in 0..length) {
            layers[index] = closeInsertions(layers[index], observations, index)
            if (index == length) {
                completed.addAll(layers[index].values.filter { it.node.isWord })
                break
            }
            for (state in layers[index].values) {
                consume(state, observations, index, layers)
            }
            layers[index + 1] = prune(layers[index + 1])
        }
        return completed
    }

    private fun closeInsertions(
        start: LinkedHashMap<String, State>,
        observations: List<Observation>,
        index: Int
    ): LinkedHashMap<String, State> {
        var layer = start
        repeat(maxInsertions) {
            val additions = LinkedHashMap<String, State>()
            for (state in layer.values) {
                if (state.insertions >= maxInsertions) continue
                val allowed = allowedInsertions(observations, index)
                if (allowed.isEmpty()) continue
                for (child in state.node.children.keys) {
                    if (child !in allowed) continue
                    val childNode = state.node.child(child) ?: continue
                    val editCost = state.editCost + INSERTION_COST
                    if (editCost > ABSOLUTE_MAX_EDIT_COST) continue
                    addBetter(
                        additions,
                        State(
                            prefix = state.prefix + child,
                            node = childNode,
                            editCost = editCost,
                            editCount = state.editCount + 1,
                            insertions = state.insertions + 1,
                            pathScore = state.pathScore - INSERTION_COST
                        )
                    )
                }
            }
            if (additions.isEmpty()) return layer
            for ((prefix, state) in additions) addBetter(layer, state)
            layer = prune(layer)
        }
        return layer
    }

    private fun allowedInsertions(observations: List<Observation>, index: Int): Set<Char> {
        val allowed = LinkedHashSet<Char>()
        if (index < observations.size) allowed.addAll(layout.nearKeys(observations[index].top))
        if (index > 0) allowed.addAll(layout.nearKeys(observations[index - 1].top))
        return allowed
    }

    private fun consume(
        state: State,
        observations: List<Observation>,
        index: Int,
        layers: Array<LinkedHashMap<String, State>>
    ) {
        val observation = observations[index]
        // Match a key carried by the observation: deterministic taps score log(1)=0,
        // Gaussian frames score log(p) for every top-four candidate.
        for ((childChar, probability) in observation.distribution) {
            val childNode = state.node.child(childChar) ?: continue
            addBetter(
                layers[index + 1],
                State(
                    prefix = state.prefix + childChar,
                    node = childNode,
                    editCost = state.editCost,
                    editCount = state.editCount,
                    insertions = state.insertions,
                    pathScore = state.pathScore + ln(max(probability, MIN_TOUCH_PROBABILITY))
                )
            )
        }
        // Substitute any other trie child, cost-weighted by physical key distance.
        for (childChar in state.node.children.keys) {
            if (childChar in observation.distribution) continue
            val cost = layout.substitutionPenalty(observation.top, childChar)
            if (cost > ABSOLUTE_MAX_EDIT_COST) continue
            val editCost = state.editCost + cost
            if (editCost > ABSOLUTE_MAX_EDIT_COST) continue
            val childNode = state.node.child(childChar) ?: continue
            addBetter(
                layers[index + 1],
                State(
                    prefix = state.prefix + childChar,
                    node = childNode,
                    editCost = editCost,
                    editCount = state.editCount + 1,
                    insertions = state.insertions,
                    pathScore = state.pathScore - cost
                )
            )
        }
        val deleteCost = state.editCost + DELETION_COST
        if (deleteCost <= ABSOLUTE_MAX_EDIT_COST) {
            addBetter(
                layers[index + 1],
                state.copy(
                    editCost = deleteCost,
                    editCount = state.editCount + 1,
                    pathScore = state.pathScore - DELETION_COST
                )
            )
        }
        val firstChar = observation.top
        if (index + 1 < observations.size && firstChar != observations[index + 1].top) {
            val secondChar = observations[index + 1].top
            val transposeCost = state.editCost + TRANSPOSITION_COST
            if (transposeCost <= ABSOLUTE_MAX_EDIT_COST) {
                val first = state.node.child(secondChar) ?: return
                val second = first.child(firstChar) ?: return
                addBetter(
                    layers[index + 2],
                    State(
                        prefix = state.prefix + secondChar + firstChar,
                        node = second,
                        editCost = transposeCost,
                        editCount = state.editCount + 1,
                        insertions = state.insertions,
                        pathScore = state.pathScore - TRANSPOSITION_COST
                    )
                )
            }
        }
    }

    private fun prune(layer: LinkedHashMap<String, State>): LinkedHashMap<String, State> {
        if (layer.size <= beamWidth) return layer
        val kept = layer.values
            .sortedWith(
                compareBy<State> { it.totalCost }
                    .thenBy { it.editCost }
                    .thenBy { it.prefix }
            )
            .take(beamWidth)
        val result = LinkedHashMap<String, State>(kept.size)
        for (state in kept) result[state.prefix] = state
        return result
    }

    private fun addBetter(layer: LinkedHashMap<String, State>, state: State) {
        val existing = layer[state.prefix]
        if (existing == null || state.totalCost < existing.totalCost ||
            (state.totalCost == existing.totalCost && state.editCost < existing.editCost) ||
            (state.totalCost == existing.totalCost && state.editCost == existing.editCost &&
                state.editCount < existing.editCount)
        ) {
            layer[state.prefix] = state
        }
    }

    private data class State(
        val prefix: String,
        val node: TrieNode,
        val editCost: Double,
        val editCount: Int,
        val insertions: Int,
        val pathScore: Double
    ) {
        /** Lower is better: log-probability cost plus explicit edit penalty. */
        val totalCost: Double get() = editCost - pathScore
    }

    private companion object {
        const val MAX_SUGGESTIONS = 3
        const val INSERTION_COST = 0.6
        const val DELETION_COST = 0.6
        const val TRANSPOSITION_COST = 0.5
        const val ABSOLUTE_MAX_EDIT_COST = 2.6
        const val MIN_TOUCH_PROBABILITY = 1e-6
        const val PERSONAL_BONUS = 1.2
        const val UNIGRAM_WEIGHT = 0.35
        const val BIGRAM_WEIGHT = 0.55
        const val LANGUAGE_WEIGHT = 0.25
    }
}

/**
 * Next-word predictor (T07) over the same bigram model and personal usage counts.
 */
class NextWordPredictor(
    private val languageModel: LanguageModel,
    private val dictionary: WordDictionary,
    private val limit: Int = 3
) {
    /**
     * Predicts up to [limit] words after [previousWord].
     *
     * @param personalUsage Personal counts; ties break toward the user's own usage.
     */
    fun predict(
        previousWord: String?,
        language: String = "en",
        personalUsage: Map<String, Int> = emptyMap()
    ): List<String> {
        val result = LinkedHashSet<String>()
        if (!previousWord.isNullOrBlank()) {
            for ((word, _) in languageModel.nextWords(previousWord, language, limit * 2)) {
                if (word == previousWord.lowercase()) continue
                if (!dictionary.contains(word)) continue
                result.add(word)
                if (result.size >= limit) return result.toList()
            }
        }
        val fallback = dictionary.words(language)
            .sortedWith(
                compareByDescending<WordEntry> { personalUsage[it.word] ?: 0 }
                    .thenByDescending { it.frequency }
                    .thenBy { it.word }
            )
        for (entry in fallback) {
            if (entry.word == previousWord?.lowercase()) continue
            result.add(entry.word)
            if (result.size >= limit) break
        }
        return result.toList().take(limit)
    }
}


