package app.sanskript.enginetext

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AutocorrectModesTest {
    private val english = BuiltInLexicon.englishDecoder()

    private fun en(mode: AutocorrectMode, previous: String? = null): DecodingContext =
        DecodingContext(previousWord = previous, languages = setOf("en"), mode = mode)

    @Test
    fun offModeNeverSuggestsOrApplies() {
        val result = english.decode("teh", en(AutocorrectMode.OFF))
        assertEquals("teh", result.best)
        assertFalse(result.applied)
        assertTrue(result.suggestions.isEmpty())
    }

    @Test
    fun suggestModeShowsTheWordButNeverApplies() {
        val result = english.decode("teh", en(AutocorrectMode.SUGGEST))
        assertEquals("teh", result.best)
        assertFalse(result.applied)
        assertEquals("the", result.topCandidate?.word)
    }

    @Test
    fun conservativeRejectsTwoKeyEditsButFixesTransposition() {
        val conservative = english.decode("sckool", en(AutocorrectMode.CONSERVATIVE))
        assertEquals("sckool", conservative.best)
        assertFalse(conservative.applied)

        val transposition = english.decode("teh", en(AutocorrectMode.CONSERVATIVE))
        assertEquals("the", transposition.best)
        assertTrue(transposition.applied)
    }

    @Test
    fun balancedAcceptsTwoKeyDictionaryEdit() {
        val result = english.decode("sckool", en(AutocorrectMode.BALANCED))
        assertEquals("school", result.best)
        assertTrue(result.applied)
    }

    @Test
    fun aggressiveCanOverrideRealWordWithoutContextWhileBalancedKeepsIt() {
        val balanced = english.decode("tru", en(AutocorrectMode.BALANCED, previous = "is"))
        assertEquals("tru", balanced.best)
        assertFalse(balanced.applied)

        val aggressive = english.decode("tru", en(AutocorrectMode.AGGRESSIVE, previous = "is"))
        assertNotEquals("tru", aggressive.best)
        assertTrue(aggressive.applied)
    }

    @Test
    fun perLanguageOverrideWeakensOrDisablesCorrection() {
        val dictionary = BuiltInLexicon.dictionary().filterLanguages(setOf("en", "fr"))
        val model = LanguageModel.fromDictionary(dictionary, BigramData.fromTsv(BuiltInLexicon.bigramsTsv))
        val decoder = WordDecoder(TouchLayout.azerty(), dictionary, model)
        val base = DecodingContext(
            languages = setOf("en", "fr"),
            mode = AutocorrectMode.BALANCED
        )

        val frenchOff = base.copy(languageModes = mapOf("fr" to AutocorrectMode.OFF))
        val offResult = decoder.decode("qvec", frenchOff)
        assertEquals("qvec", offResult.best)
        assertFalse(offResult.applied)

        val frenchSuggest = base.copy(languageModes = mapOf("fr" to AutocorrectMode.SUGGEST))
        val suggestResult = decoder.decode("qvec", frenchSuggest)
        assertEquals("qvec", suggestResult.best)
        assertFalse(suggestResult.applied)
        assertEquals("avec", suggestResult.topCandidate?.word)

        val frenchBalanced = decoder.decode("qvec", base)
        assertEquals("avec", frenchBalanced.best)
        assertTrue(frenchBalanced.applied)
    }

    @Test
    fun multilingualTypingDoesNotFlagValidWords() {
        val dictionary = BuiltInLexicon.dictionary().filterLanguages(setOf("en", "fr", "pcm"))
        val model = LanguageModel.fromDictionary(dictionary, BigramData.fromTsv(BuiltInLexicon.bigramsTsv))
        val decoder = WordDecoder(TouchLayout.qwerty(), dictionary, model)
        val context = DecodingContext(languages = setOf("en", "fr", "pcm"))

        for (word in listOf("bonjour", "merci", "pizza", "abeg", "wetin", "dey")) {
            val result = decoder.decode(word, context)
            assertEquals("valid multilingual word '$word' must stay", word, result.best)
            assertFalse("'$word' must not be flagged", result.applied)
        }
    }

    @Test
    fun recentLanguageMomentumFavoursTheLastLanguage() {
        val dictionary = BuiltInLexicon.dictionary().filterLanguages(setOf("en", "fr"))
        val model = LanguageModel.fromDictionary(dictionary)
        val enabled = setOf("en", "fr")
        val frMomentum = model.languagePrior("fr", enabled, listOf("fr"))
        val enPrior = model.languagePrior("en", enabled, listOf("fr"))
        assertTrue(frMomentum > enPrior)
        assertEquals(0.0, model.languagePrior("en", enabled, emptyList()), 1e-9)
        assertEquals(
            Double.NEGATIVE_INFINITY,
            model.languagePrior("de", enabled, listOf("fr")),
            0.0
        )
    }

    @Test
    fun modeDetectionIsLayoutAwareForTheSameLetterPair() {
        val qwerty = TouchLayout.qwerty()
        val azerty = TouchLayout.azerty()
        assertNotEquals(qwerty.centerDistance('q', 'a'), azerty.centerDistance('q', 'a'))
        assertNotEquals(qwerty.substitutionPenalty('q', 'a'), azerty.substitutionPenalty('q', 'a'))
    }
}
