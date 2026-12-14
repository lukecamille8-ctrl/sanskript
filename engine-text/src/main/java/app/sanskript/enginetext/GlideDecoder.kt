package app.sanskript.enginetext

import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.min

/**
 * One sampled point of a glide path in key units.
 *
 * @property x Horizontal position.
 * @property y Vertical position.
 */
data class GlidePoint(val x: Double, val y: Double)

/**
 * One glide candidate from the SHARK2-style decoder.
 *
 * @property word Candidate word.
 * @property language Dictionary language.
 * @property score Combined score; lower is better.
 * @property shapeScore Normalized shape distance.
 * @property locationScore Monotonic location distance.
 * @property frequency Dictionary frequency.
 */
data class GlideCandidate(
    val word: String,
    val language: String,
    val score: Double,
    val shapeScore: Double,
    val locationScore: Double,
    val frequency: Long
)

/**
 * Weights for the glide combined score (`docs/23_ALGORITHMS.md §3`).
 *
 * @property shape Shape channel weight.
 * @property location Location channel weight.
 * @property languageModel Language-model rerank weight.
 * @property frequency Frequency prior weight.
 */
data class GlideWeights(
    val shape: Double = 1.0,
    val location: Double = 0.35,
    val languageModel: Double = 0.08,
    val frequency: Double = 0.12
)

/**
 * Glide/shape decoder (T10, AL02) implemented independently from the public SHARK2
 * description: resample to equal arc length, prune by start/end key, score shape and
 * monotonic location channels, then rerank with the language model and frequency.
 *
 * The cheap resample + prune phase is exposed separately so the UI thread can run it
 * and hand the candidate list to the `TextEngine` worker.
 *
 * @property layout Active layout geometry.
 * @property dictionary Candidate dictionary.
 * @property languageModel Optional LM for reranking.
 * @property sampleCount Resampled point count (default 120).
 * @property weights Score weights.
 */
class GlideDecoder(
    private val layout: TouchLayout,
    private val dictionary: WordDictionary,
    private val languageModel: LanguageModel? = null,
    private val sampleCount: Int = 120,
    private val weights: GlideWeights = GlideWeights()
) {
    init {
        require(sampleCount >= 8) { "sampleCount must be at least 8" }
    }

    /**
     * Resamples [path] to exactly [count] equal-arc-length points.
     *
     * @throws IllegalArgumentException when count is below 2.
     */
    fun resample(path: List<GlidePoint>, count: Int = sampleCount): List<GlidePoint> {
        require(count >= 2) { "count must be at least 2" }
        if (path.isEmpty()) return emptyList()
        if (path.size == 1) return List(count) { path.first() }
        val filtered = path.filterIndexed { index, point ->
            index == 0 || distance(point, path[index - 1]) > MIN_PATH_LENGTH
        }
        if (filtered.size == 1) return List(count) { filtered.first() }
        val cumulative = DoubleArray(filtered.size)
        for (i in 1 until filtered.size) {
            cumulative[i] = cumulative[i - 1] + distance(filtered[i - 1], filtered[i])
        }
        val total = cumulative.last()
        if (total <= MIN_PATH_LENGTH) return List(count) { filtered.first() }
        val result = ArrayList<GlidePoint>(count)
        var segment = 0
        for (i in 0 until count) {
            val target = total * i / (count - 1).toDouble()
            while (segment < filtered.size - 2 && cumulative[segment + 1] < target) segment++
            val startLength = cumulative[segment]
            val segmentLength = cumulative[segment + 1] - startLength
            val fraction = if (segmentLength <= MIN_PATH_LENGTH) 0.0 else (target - startLength) / segmentLength
            result.add(
                GlidePoint(
                    x = filtered[segment].x + (filtered[segment + 1].x - filtered[segment].x) * fraction,
                    y = filtered[segment].y + (filtered[segment + 1].y - filtered[segment].y) * fraction
                )
            )
        }
        return result
    }

    /**
     * Cheap candidate pruning: the word's straight ideal shape must start and end
     * within [PATIENCE_KEYS] key widths of the user's path start and end.
     */
    fun pruneCandidates(
        path: List<GlidePoint>,
        languages: Set<String> = emptySet()
    ): List<WordEntry> {
        if (path.size < 2) return emptyList()
        val start = path.first()
        val end = path.last()
        val effectiveLanguages = if (languages.isEmpty()) {
            dictionary.words().mapTo(sortedSetOf(), WordEntry::language)
        } else {
            languages
        }
        return dictionary.words()
            .asSequence()
            .filter { it.language in effectiveLanguages }
            .filter { entry -> idealCorners(entry.word) != null }
            .filter { entry ->
                val corners = idealCorners(entry.word) ?: return@filter false
                distance(start, corners.first()) <= PATIENCE_KEYS &&
                    distance(end, corners.last()) <= PATIENCE_KEYS
            }
            .sortedWith(compareByDescending<WordEntry> { it.frequency }.thenBy { it.word })
            .toList()
    }

    /**
     * Decodes a glide path into the top [limit] candidates.
     *
     * @param context Optional decode context; languages and recent-language momentum
     *   apply. Personal usage counts are used as the tie-break.
     */
    fun decode(
        path: List<GlidePoint>,
        context: DecodingContext = DecodingContext(),
        limit: Int = 3,
        personalUsage: Map<String, Int> = emptyMap()
    ): List<GlideCandidate> {
        if (path.size < 2) return emptyList()
        val resampled = resample(path)
        if (resampled.isEmpty()) return emptyList()
        val pruned = pruneCandidates(path, context.languages)
        if (pruned.isEmpty()) return emptyList()
        val languages = if (context.languages.isEmpty()) {
            pruned.mapTo(sortedSetOf(), WordEntry::language)
        } else {
            context.languages
        }
        val scored = pruned.mapNotNull { entry ->
            val corners = idealCorners(entry.word) ?: return@mapNotNull null
            val ideal = resample(corners)
            val shape = shapeScore(resampled, ideal)
            val location = locationScore(resampled, corners)
            val languagePrior = languageModel?.languagePrior(entry.language, languages, context.recentLanguages) ?: 0.0
            if (languagePrior == Double.NEGATIVE_INFINITY) return@mapNotNull null
            val lm = languageModel?.unigramLogProbability(entry.word, entry.language) ?: -ln(entry.frequency.toDouble() + 1.0)
            val freq = ln(entry.frequency.toDouble() + 1.0)
            val score = weights.shape * shape +
                weights.location * location -
                weights.languageModel * lm -
                weights.frequency * freq -
                LANGUAGE_WEIGHT * languagePrior
            GlideCandidate(
                word = entry.word,
                language = entry.language,
                score = score,
                shapeScore = shape,
                locationScore = location,
                frequency = entry.frequency
            )
        }
        return scored.sortedWith(
            compareBy<GlideCandidate> { it.score }
                .thenByDescending { personalUsage[it.word] ?: 0 }
                .thenByDescending { it.frequency }
                .thenBy { it.word }
        ).take(limit)
    }

    private fun idealCorners(word: String): List<GlidePoint>? {
        val points = ArrayList<GlidePoint>(word.length)
        for (char in word) {
            val key = layout.keyByChar[char] ?: return null
            points.add(GlidePoint(key.centerX, key.centerY))
        }
        return points
    }

    private fun shapeScore(user: List<GlidePoint>, ideal: List<GlidePoint>): Double {
        require(user.size == ideal.size) { "Resampled paths must have equal length" }
        val userCenter = centroid(user)
        val idealCenter = centroid(ideal)
        val scale = max(USER_SCALE_FLOOR, rmsRadius(user, userCenter))
        var total = 0.0
        for (i in user.indices) {
            val dx = (user[i].x - userCenter.x) / scale - (ideal[i].x - idealCenter.x) / scale
            val dy = (user[i].y - userCenter.y) / scale - (ideal[i].y - idealCenter.y) / scale
            total += hypot(dx, dy)
        }
        return total / user.size
    }

    private fun locationScore(user: List<GlidePoint>, corners: List<GlidePoint>): Double {
        if (corners.isEmpty()) return 0.0
        var total = 0.0
        var cursor = 0
        for (corner in corners) {
            var best = Double.MAX_VALUE
            var bestIndex = cursor
            for (index in cursor until user.size) {
                val d = distance(corner, user[index])
                if (d < best) {
                    best = d
                    bestIndex = index
                }
            }
            total += best
            cursor = min(bestIndex, user.size - 1)
        }
        return total / corners.size
    }

    private fun centroid(points: List<GlidePoint>): GlidePoint {
        var x = 0.0
        var y = 0.0
        for (point in points) {
            x += point.x
            y += point.y
        }
        return GlidePoint(x / points.size, y / points.size)
    }

    private fun rmsRadius(points: List<GlidePoint>, center: GlidePoint): Double {
        var sum = 0.0
        for (point in points) {
            val dx = point.x - center.x
            val dy = point.y - center.y
            sum += dx * dx + dy * dy
        }
        return kotlin.math.sqrt(sum / points.size)
    }

    private fun distance(first: GlidePoint, second: GlidePoint): Double =
        hypot(first.x - second.x, first.y - second.y)

    private companion object {
        const val PATIENCE_KEYS = 1.5
        const val MIN_PATH_LENGTH = 1e-6
        const val USER_SCALE_FLOOR = 1e-3
        const val LANGUAGE_WEIGHT = 0.25
    }
}
