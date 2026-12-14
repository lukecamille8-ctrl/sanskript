package app.sanskript.enginetext

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DecoderRegressionTest {
    private fun decoderFor(layout: TouchLayout, language: String): WordDecoder {
        val dictionary = BuiltInLexicon.dictionary().filterLanguages(setOf(language))
        val model = LanguageModel.fromDictionary(dictionary, BigramData.fromTsv(BuiltInLexicon.bigramsTsv))
        return WordDecoder(layout = layout, dictionary = dictionary, languageModel = model)
    }

    private fun context(language: String, previous: String? = null): DecodingContext =
        DecodingContext(previousWord = previous, languages = setOf(language))

    private fun assertDecodes(
        decoder: WordDecoder,
        typed: String,
        expected: String,
        language: String,
        previous: String? = null
    ) {
        val result = decoder.decode(typed, context(language, previous))
        assertEquals("typed '$typed' should decode to '$expected': $result", expected, result.best)
        assertTrue("typed '$typed' expected applied=true, got $result", result.applied)
    }

    @Test
    fun qwertyFixtureTableDecodesToExpectedWords() {
        val decoder = decoderFor(TouchLayout.qwerty(), "en")
        assertDecodes(decoder, "skt", "sky", "en")
        assertDecodes(decoder, "gello", "hello", "en")
        assertDecodes(decoder, "vome", "come", "en")
        assertDecodes(decoder, "doy", "dog", "en")
        assertDecodes(decoder, "aqesome", "awesome", "en")
        assertDecodes(decoder, "jappy", "happy", "en")
        assertDecodes(decoder, "gome", "home", "en")
        assertDecodes(decoder, "sckool", "school", "en")
        assertDecodes(decoder, "teh", "the", "en")
    }

    @Test
    fun contextualFixtureResolvesTruToTryOnlyWithContext() {
        val decoder = decoderFor(TouchLayout.qwerty(), "en")
        assertDecodes(decoder, "tru", "try", "en", previous = "you")

        val noContext = decoder.decode("tru", context("en", previous = "is"))
        assertEquals("tru", noContext.best)
        assertFalse(noContext.applied)
    }

    @Test
    fun phraseFixtureDecodesWordByWordWithContext() {
        val decoder = decoderFor(TouchLayout.qwerty(), "en")
        val first = decoder.decode("gome", context("en"))
        val second = decoder.decode("to", context("en", previous = first.best))
        val third = decoder.decode("sckool", context("en", previous = second.best))
        assertEquals(listOf("home", "to", "school"), listOf(first.best, second.best, third.best))
    }

    @Test
    fun azertyFixtureTableDecodesToExpectedWords() {
        val decoder = decoderFor(TouchLayout.azerty(), "fr")
        assertDecodes(decoder, "qvec", "avec", "fr")
        assertDecodes(decoder, "auoi", "quoi", "fr")
        assertDecodes(decoder, "aebra", "zebra", "fr")
        assertDecodes(decoder, "sqlut", "salut", "fr")
    }

    @Test
    fun qwertzFixtureGausToHaus() {
        val decoder = decoderFor(TouchLayout.qwertz(), "de")
        assertDecodes(decoder, "gaus", "haus", "de")
    }

    @Test
    fun dvorakFixturesDelloAndRhe() {
        val decoder = decoderFor(TouchLayout.dvorak(), "en")
        assertDecodes(decoder, "dello", "hello", "en")
        assertDecodes(decoder, "rhe", "the", "en")
    }

    @Test
    fun negativeAzertyWordOnQwertyLayoutDoesNotResolveToAvec() {
        val qwertyEnglish = decoderFor(TouchLayout.qwerty(), "en")
        val result = qwertyEnglish.decode("qvec", context("en"))
        assertNotEquals("avec", result.best)
        assertFalse(result.applied)
    }

    @Test
    fun azertyGeometryMakesQToACheaperThanQwertyGeometry() {
        val azertyCost = TouchLayout.azerty().substitutionPenalty('q', 'a')
        val qwertyCost = TouchLayout.qwerty().substitutionPenalty('q', 'a')
        assertEquals(0.4, azertyCost, 1e-9)
        assertEquals(0.8, qwertyCost, 1e-9)
        assertTrue(qwertyCost > azertyCost)
        // A QWERTY-derived neighbor set differs from AZERTY's geometry-derived set.
        assertNotEquals(
            TouchLayout.qwerty().nearKeys('q').toSet(),
            TouchLayout.azerty().nearKeys('q').toSet()
        )
    }

    @Test
    fun editModelHandlesInsertionAndDeletion() {
        val decoder = decoderFor(TouchLayout.qwerty(), "en")
        assertDecodes(decoder, "helo", "hello", "en")
        assertDecodes(decoder, "helllo", "hello", "en")
    }

    @Test
    fun decoderIsDeterministicAcrossFiftyRuns() {
        val decoder = decoderFor(TouchLayout.qwerty(), "en")
        val ctx = context("en")
        val baseline = decoder.decode("teh", ctx)
        repeat(50) {
            val next = decoder.decode("teh", ctx)
            assertEquals(baseline, next)
        }
    }

    @Test
    fun decodeTouchesUsesTouchFrameTopKeys() {
        val decoder = decoderFor(TouchLayout.qwerty(), "en")
        val model = TouchModel(TouchLayout.qwerty())
        val frames = model.framesFor("teh")
        val result = decoder.decodeTouches(frames, context("en"))
        assertEquals("the", result.best)
        assertTrue(result.applied)
    }

    @Test
    fun decodeTouchesKeepsSecondChoiceTapAliveWithoutAnEdit() {
        val decoder = decoderFor(TouchLayout.qwerty(), "en")
        val ambiguousFirst = TouchFrame(
            listOf(KeyTouch('y', 0.52), KeyTouch('t', 0.44))
        )
        val frameFor = TouchModel(TouchLayout.qwerty())
        val frames = listOf(ambiguousFirst, frameFor.frameFor('h'), frameFor.frameFor('e'))
        val result = decoder.decodeTouches(frames, context("en"))
        assertEquals("the", result.best)
        assertEquals("yhe", result.typed)
        assertTrue(result.applied)
        assertEquals(0.0, result.topCandidate?.editCost ?: -1.0, 1e-9)
    }

    @Test
    fun touchProbabilityChangesBeamScoreDeterministically() {
        val decoder = decoderFor(TouchLayout.qwerty(), "en")
        val model = TouchModel(TouchLayout.qwerty())
        val frames = model.framesFor("teh")
        val baseline = decoder.decodeTouches(frames, context("en"))
        repeat(50) {
            assertEquals(baseline, decoder.decodeTouches(frames, context("en")))
        }
        assertEquals("the", baseline.best)
    }

    @Test
    fun suggestionsAreAtMostThreeAndDistinct() {
        val decoder = decoderFor(TouchLayout.qwerty(), "en")
        val result = decoder.decode("gome", context("en"))
        assertTrue(result.suggestions.size in 1..3)
        assertEquals(result.suggestions.size, result.suggestions.map { it.word }.toSet().size)
        assertEquals(result.suggestions.first().word, result.best)
    }
}
