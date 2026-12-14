package app.sanskript.enginetext

import java.util.Random
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

/**
 * Keyboard Lab metrics (T35, `docs/05_MODULE_SPECS.md §TI-11`).
 *
 * @property typedWords Number of intended words evaluated.
 * @property correctWords Words that ended exactly as intended at first commit.
 * @property accuracyAt1 correctWords / typedWords.
 * @property falseCorrections Correctly typed words that were changed incorrectly.
 * @property falseCorrectionRate falseCorrections / correctly typed words.
 * @property totalKeystrokes Simulated taps including manual repair backspaces/retypes.
 * @property totalCharacters Intended characters in the corpus.
 * @property kspc Keystrokes per character.
 * @property completionTimeSeconds Simulated wall-clock time for the corpus.
 * @property wpm Words per minute computed from correct characters and time.
 */
data class TypingMetrics(
    val typedWords: Int,
    val correctWords: Int,
    val accuracyAt1: Double,
    val falseCorrections: Int,
    val falseCorrectionRate: Double,
    val totalKeystrokes: Int,
    val totalCharacters: Int,
    val kspc: Double,
    val completionTimeSeconds: Double,
    val wpm: Double
)

/**
 * Deterministic synthetic typist settings.
 *
 * @property seed Random seed; identical seeds reproduce identical runs.
 * @property noiseSigma Gaussian touch noise as a fraction of key size.
 * @property slipProbability Chance a key is replaced by a random near neighbor.
 * @property keyIntervalSeconds Simulated time per tap.
 * @property wordPauseSeconds Simulated pause between words.
 */
data class LabConfig(
    val seed: Long = 42L,
    val noiseSigma: Double = 0.32,
    val slipProbability: Double = 0.07,
    val keyIntervalSeconds: Double = 0.20,
    val wordPauseSeconds: Double = 0.12
)

/**
 * Latency summary for the zero-lag gate (K31).
 *
 * @property samples Number of decode calls measured.
 * @property meanMs Mean decode time.
 * @property p95Ms 95th percentile decode time.
 * @property maxMs Slowest decode time.
 */
data class LatencyReport(
    val samples: Int,
    val meanMs: Double,
    val p95Ms: Double,
    val maxMs: Double
)

/**
 * Synthetic typist + metrics harness (`docs/23_ALGORITHMS.md`, T35).
 *
 * This harness measures the engine, not the Android frame pipeline. Device-level
 * pop-up latency remains part of the H-13 device checklist.
 *
 * @property layout Layout the synthetic finger uses.
 * @property touchModel Touch model used to turn a noisy point into a key.
 * @property config Lab configuration.
 */
class KeyboardLab(
    private val layout: TouchLayout = TouchLayout.qwerty(),
    private val touchModel: TouchModel = TouchModel(layout),
    private val config: LabConfig = LabConfig()
) {
    private val random = Random(config.seed)

    /**
     * Runs [phrase] through the synthetic typist and [decoder].
     *
     * @param phrase Intended words separated by spaces.
     * @param context Base decode context; mode/languages/personal stores are reused.
     */
    fun evaluate(phrase: String, decoder: WordDecoder, context: DecodingContext = DecodingContext()): TypingMetrics {
        val intendedWords = phrase.lowercase().split(Regex("\\s+")).filter(String::isNotBlank)
        var correctWords = 0
        var falseCorrections = 0
        var correctlyTypedWords = 0
        var keystrokes = 0
        var correctCharacters = 0
        var totalCharacters = 0
        var previousCommitted: String? = context.previousWord
        val latencies = ArrayList<Long>(intendedWords.size)

        for (intended in intendedWords) {
            totalCharacters += intended.length
            val (typed, taps) = typeWord(intended)
            keystrokes += taps
            val start = System.nanoTime()
            val result = decoder.decode(
                typed,
                context.copy(previousWord = previousCommitted)
            )
            latencies.add((System.nanoTime() - start) / 1_000_000L)
            val committed = result.best
            if (typed == intended) correctlyTypedWords++
            if (committed == intended) {
                correctWords++
                correctCharacters += intended.length
            } else {
                if (typed == intended && result.applied) falseCorrections++
                keystrokes += intended.length + committed.length
            }
            previousCommitted = committed
        }
        val taps = max(1, keystrokes)
        val seconds = taps * config.keyIntervalSeconds +
            intendedWords.size * config.wordPauseSeconds
        val wpm = (correctCharacters / 5.0) / max(seconds / 60.0, 1e-9)
        return TypingMetrics(
            typedWords = intendedWords.size,
            correctWords = correctWords,
            accuracyAt1 = correctWords.toDouble() / max(1, intendedWords.size),
            falseCorrections = falseCorrections,
            falseCorrectionRate = if (correctlyTypedWords == 0) 0.0 else {
                falseCorrections.toDouble() / correctlyTypedWords
            },
            totalKeystrokes = keystrokes,
            totalCharacters = totalCharacters,
            kspc = keystrokes.toDouble() / max(1, totalCharacters),
            completionTimeSeconds = seconds,
            wpm = wpm
        )
    }

    /**
     * Measures [decoder] decode latency for [word], returning mean/p95/max in ms.
     *
     * @param iterations Number of decodes; at least 1.
     */
    fun measureLatency(
        decoder: WordDecoder,
        word: String = "teh",
        context: DecodingContext = DecodingContext(),
        iterations: Int = 200
    ): LatencyReport {
        require(iterations > 0) { "iterations must be positive" }
        val samples = LongArray(iterations)
        for (i in 0 until iterations) {
            val start = System.nanoTime()
            decoder.decode(word, context)
            samples[i] = System.nanoTime() - start
        }
        samples.sort()
        val meanNanos = samples.sumOf { it.toDouble() } / iterations
        val p95Index = min(iterations - 1, ceil(iterations * 0.95).toInt() - 1)
        return LatencyReport(
            samples = iterations,
            meanMs = meanNanos / 1_000_000.0,
            p95Ms = samples[p95Index] / 1_000_000.0,
            maxMs = samples.last() / 1_000_000.0
        )
    }

    private fun typeWord(word: String): Pair<String, Int> {
        val builder = StringBuilder(word.length)
        var taps = 0
        for (char in word) {
            val key = layout.keyByChar[char]
            if (key == null) {
                builder.append(char)
                taps++
                continue
            }
            var targetX = key.centerX + gaussian() * config.noiseSigma * key.width
            var targetY = key.centerY + gaussian() * config.noiseSigma * key.height
            if (random.nextDouble() < config.slipProbability) {
                val neighbor = layout.nearKeys(char)
                if (neighbor.isNotEmpty()) {
                    val slipped = layout.keyByChar[neighbor[random.nextInt(neighbor.size)]]
                    if (slipped != null) {
                        targetX = slipped.centerX
                        targetY = slipped.centerY
                    }
                }
            }
            builder.append(touchModel.frameAt(targetX, targetY).top)
            taps++
        }
        return builder.toString() to taps
    }

    private fun gaussian(): Double {
        val first = max(1e-9, random.nextDouble())
        val second = random.nextDouble()
        return sqrt(-2.0 * kotlin.math.ln(first)) * kotlin.math.cos(2.0 * Math.PI * second)
    }
}
