package app.sanskript.enginetext

import kotlin.math.abs
import kotlin.math.hypot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GlideDecoderTest {
    private val layout = TouchLayout.qwerty()
    private val dictionary = BuiltInLexicon.dictionary().filterLanguages(setOf("en"))
    private val decoder = GlideDecoder(layout, dictionary, BuiltInLexicon.languageModel(dictionary))

    private fun pathFor(word: String, jitter: Double = 0.0): List<GlidePoint> {
        val points = ArrayList<GlidePoint>()
        for ((index, char) in word.withIndex()) {
            val key = layout.keyByChar.getValue(char)
            val dx = if (jitter == 0.0) 0.0 else jitter * if (index % 2 == 0) 1 else -1
            val dy = if (jitter == 0.0) 0.0 else jitter * if (index % 3 == 0) -1 else 1
            points.add(GlidePoint(key.centerX + dx, key.centerY + dy))
        }
        // Interpolate between corners so the path is continuous like a finger glide.
        val detailed = ArrayList<GlidePoint>()
        for (index in 0 until points.size - 1) {
            val first = points[index]
            val second = points[index + 1]
            for (step in 0 until 8) {
                val t = step / 8.0
                detailed.add(GlidePoint(first.x + (second.x - first.x) * t, first.y + (second.y - first.y) * t))
            }
        }
        detailed.add(points.last())
        return detailed
    }

    @Test
    fun resamplingProducesEqualArcLengthPoints() {
        val straight = (0..20).map { GlidePoint(it * 0.5, it * 0.25) }
        val resampled = decoder.resample(straight, count = 120)
        assertEquals(120, resampled.size)
        assertEquals(straight.first(), resampled.first())
        assertEquals(straight.last().x, resampled.last().x, 1e-9)
        assertEquals(straight.last().y, resampled.last().y, 1e-9)
        val distances = resampled.zipWithNext { first, second ->
            hypot(second.x - first.x, second.y - first.y)
        }
        val mean = distances.average()
        assertTrue(mean > 0.0)
        for (distance in distances) {
            assertTrue("uneven spacing: $distance vs $mean", abs(distance - mean) <= mean * 0.001)
        }
    }

    @Test
    fun resamplingSurvivesDuplicatePointsAndDegeneratePaths() {
        val withDuplicates = listOf(
            GlidePoint(0.0, 0.0),
            GlidePoint(0.0, 0.0),
            GlidePoint(2.0, 0.0),
            GlidePoint(2.0, 0.0),
            GlidePoint(2.0, 2.0)
        )
        val resampled = decoder.resample(withDuplicates, count = 60)
        assertEquals(60, resampled.size)
        assertEquals(GlidePoint(0.0, 0.0), resampled.first())
        assertEquals(2.0, resampled.last().x, 1e-9)
        assertEquals(2.0, resampled.last().y, 1e-9)
        val still = decoder.resample(listOf(GlidePoint(1.0, 1.0), GlidePoint(1.0, 1.0)), count = 10)
        assertEquals(10, still.size)
        assertTrue(still.all { it == GlidePoint(1.0, 1.0) })
        assertTrue(decoder.resample(emptyList(), count = 10).isEmpty())
    }

    @Test
    fun sloppyHelloPathResolvesInTopThree() {
        val candidates = decoder.decode(pathFor("hello", jitter = 0.45), DecodingContext(languages = setOf("en")))
        assertEquals(3, candidates.size)
        assertTrue(
            "expected hello in top 3, got ${candidates.map { it.word }}",
            candidates.take(3).any { it.word == "hello" }
        )
        assertTrue(candidates.all { it.score.isFinite() && it.shapeScore >= 0.0 && it.locationScore >= 0.0 })
    }

    @Test
    fun pruningKeepsOnlyWordsStartingAndEndingNearThePath() {
        val pruned = decoder.pruneCandidates(pathFor("hello", jitter = 0.2), setOf("en"))
        assertTrue(pruned.isNotEmpty())
        assertTrue(pruned.any { it.word == "hello" })
        for (entry in pruned) {
            val first = layout.keyByChar.getValue(entry.word.first())
            val last = layout.keyByChar.getValue(entry.word.last())
            assertTrue(hypot(first.centerX - pathFor("hello", 0.2).first().x, first.centerY - pathFor("hello", 0.2).first().y) <= 1.5)
            assertTrue(hypot(last.centerX - pathFor("hello", 0.2).last().x, last.centerY - pathFor("hello", 0.2).last().y) <= 1.5)
        }
    }

    @Test
    fun emptyOrSinglePointPathsReturnNothing() {
        assertTrue(decoder.decode(emptyList()).isEmpty())
        assertTrue(decoder.decode(listOf(GlidePoint(0.0, 0.0))).isEmpty())
    }
}
