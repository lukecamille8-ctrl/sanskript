package app.sanskript.enginetext

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TypingPolicyAndTextToolsTest {
    @Test
    fun passwordFieldsAreFullyRestricted() {
        val policy = TypingPolicyResolver.resolve(TypingContext(fieldKind = FieldKind.PASSWORD))
        assertEquals(AutocorrectMode.OFF, policy.autocorrectMode)
        assertFalse(policy.suggestionsEnabled)
        assertFalse(policy.learningEnabled)
        assertFalse(policy.personalizationEnabled)
        assertFalse(policy.clipboardEnabled)
        assertFalse(policy.emojiPredictionsEnabled)
        assertTrue(policy.showPrivacyLock)
        assertTrue(policy.restricted)
    }

    @Test
    fun incognitoKeepsTypingButDisablesLearningAndClipboard() {
        val policy = TypingPolicyResolver.resolve(TypingContext(incognito = true))
        assertEquals(AutocorrectMode.BALANCED, policy.autocorrectMode)
        assertFalse(policy.learningEnabled)
        assertFalse(policy.personalizationEnabled)
        assertFalse(policy.clipboardEnabled)
        assertTrue(policy.showPrivacyLock)
        assertFalse(policy.restricted.not())
    }

    @Test
    fun fieldProfilesAdaptStrengthAndSuggestions() {
        assertEquals(
            AutocorrectMode.OFF,
            TypingPolicyResolver.resolve(TypingContext(fieldKind = FieldKind.EMAIL)).autocorrectMode
        )
        assertEquals(
            AutocorrectMode.OFF,
            TypingPolicyResolver.resolve(TypingContext(fieldKind = FieldKind.URL)).autocorrectMode
        )
        assertEquals(
            AutocorrectMode.OFF,
            TypingPolicyResolver.resolve(TypingContext(fieldKind = FieldKind.CODE)).autocorrectMode
        )
        assertEquals(
            AutocorrectMode.OFF,
            TypingPolicyResolver.resolve(TypingContext(fieldKind = FieldKind.NUMBER)).autocorrectMode
        )
        assertEquals(
            AutocorrectMode.SUGGEST,
            TypingPolicyResolver.resolve(TypingContext(fieldKind = FieldKind.SEARCH)).autocorrectMode
        )
        assertEquals(
            AutocorrectMode.CONSERVATIVE,
            TypingPolicyResolver.resolve(TypingContext(fieldKind = FieldKind.LONG_FORM)).autocorrectMode
        )
        assertEquals(
            AutocorrectMode.BALANCED,
            TypingPolicyResolver.resolve(TypingContext(fieldKind = FieldKind.CHAT)).autocorrectMode
        )
        assertFalse(
            TypingPolicyResolver.resolve(TypingContext(fieldKind = FieldKind.EMAIL)).suggestionsEnabled
        )
    }

    @Test
    fun globalAutocorrectSwitchAndPlatformNoPersonalizationFlagAreHonored() {
        val off = TypingPolicyResolver.resolve(
            TypingContext(autoCorrectEnabled = false),
            baseMode = AutocorrectMode.BALANCED
        )
        assertEquals(AutocorrectMode.OFF, off.autocorrectMode)

        val noPersonalization = TypingPolicyResolver.resolve(
            TypingContext(noPersonalizedLearningFlag = true)
        )
        assertEquals(AutocorrectMode.BALANCED, noPersonalization.autocorrectMode)
        assertFalse(noPersonalization.learningEnabled)
        assertFalse(noPersonalization.personalizationEnabled)
        assertFalse(noPersonalization.restricted.not())
    }

    @Test
    fun learningControllerRequiresCalibrationConsentAndAllowedPolicy() {
        val layout = TouchLayout.qwerty()
        val touchModel = TouchModel(layout)
        val personal = PersonalStore()
        val memory = MistakeMemory()
        val controller = LearningController(touchModel, personal, memory, calibrationConsent = false)
        val allowed = TypingPolicyResolver.resolve(TypingContext(fieldKind = FieldKind.TEXT))
        val key = layout.keyByChar.getValue('g')

        assertFalse(controller.recordConfirmedTouch(allowed, 'g', key.centerX + 3.0, key.centerY))
        assertEquals(0.0, touchModel.offsetFor('g').x, 0.0)

        controller.calibrationConsent = true
        assertTrue(controller.recordConfirmedTouch(allowed, 'g', key.centerX + 3.0, key.centerY))
        assertTrue(touchModel.offsetFor('g').x > 0.0)
        val before = touchModel.offsetFor('g').x

        val password = TypingPolicyResolver.resolve(TypingContext(fieldKind = FieldKind.PASSWORD))
        assertFalse(controller.recordConfirmedTouch(password, 'g', key.centerX + 5.0, key.centerY))
        assertEquals(before, touchModel.offsetFor('g').x, 0.0)

        assertFalse(controller.recordCommittedWord(allowed, "zayd"))
        assertTrue(controller.recordCommittedWord(allowed, "zayd"))
        assertTrue(personal.isLearned("zayd"))
        assertFalse(controller.recordCommittedWord(password, "secret"))
        assertFalse(personal.isLearned("secret"))

        assertTrue(controller.recordConfirmedCorrection(allowed, "qwerty", "teh", "the"))
        assertEquals(1, memory.size)
        assertFalse(controller.recordConfirmedCorrection(password, "qwerty", "teh", "the"))
        assertEquals(1, memory.size)

        controller.resetAll()
        assertEquals(0.0, touchModel.offsetFor('g').x, 0.0)
        assertEquals(0, memory.size)
        assertFalse(personal.isLearned("zayd"))
    }

    @Test
    fun contractionModelFixesStandaloneIAndCommonContractions() {
        assertEquals("I", ContractionModel.fix("i"))
        assertEquals("didn't", ContractionModel.fix("dint"))
        assertEquals("don't", ContractionModel.fix("dont"))
        assertEquals("can't", ContractionModel.fix("cant"))
        assertEquals("I'm", ContractionModel.fix("im"))
        assertNull(ContractionModel.fix("hello"))
        assertTrue(ContractionModel.hasFix("DINT"))
        assertEquals("I think I am", ContractionModel.fixStandaloneI("i think i am"))
    }

    @Test
    fun autoCapitalizerHandlesSentenceStartsAndSettingOff() {
        val caps = AutoCapitalizer()
        assertEquals("Hello. World! I am", caps.apply("hello. world! i am"))
        assertTrue(caps.shouldCapitalize(""))
        assertTrue(caps.shouldCapitalize("Done."))
        assertFalse(caps.shouldCapitalize("Done"))
        assertEquals("hello", AutoCapitalizer(enabled = false).apply("hello"))
        assertFalse(AutoCapitalizer(enabled = false).shouldCapitalize(""))
    }

    @Test
    fun emoticonConversionRespectsToggleAndWordBoundaries() {
        val converter = EmoticonConverter()
        assertEquals("hi 🙂", converter.convert("hi :)"))
        assertEquals("love ❤️", converter.convert("love <3"))
        assertEquals("hey 😉!", converter.convert("hey ;)!"))
        assertEquals("abc:)", converter.convert("abc:)"))
        assertEquals("hi :)", EmoticonConverter(enabled = false).convert("hi :)"))
    }

    @Test
    fun greetingModelCoversDayPartsAndLanguages() {
        val greetings = GreetingModel()
        assertEquals("Good morning", greetings.greeting(8))
        assertEquals("Good afternoon", greetings.greeting(13))
        assertEquals("Good evening", greetings.greeting(19))
        assertEquals("Good night", greetings.greeting(23))
        assertEquals("Bonjour", greetings.greeting(8, "fr"))
        assertEquals("Guten Morgen", greetings.greeting(8, "de"))
        assertNull(greetings.greeting(24))
        assertEquals(3, greetings.suggestions(8).size)
    }

    @Test
    fun emojiPredictorUsesCuesAndPersonalUsage() {
        val predictor = EmojiPredictor()
        assertTrue(predictor.predict("happy birthday").contains("🎂"))
        assertTrue(predictor.predict("i love you").contains("❤️"))
        assertEquals(2, predictor.predict("thanks so much", limit = 2).size)
        repeat(10) { predictor.recordUsage("🚀") }
        assertEquals("🚀", predictor.predict("hello").first())
        assertTrue(predictor.usage().isNotEmpty())
        predictor.clear()
        assertTrue(predictor.usage().isEmpty())
    }

    @Test
    fun nextWordPredictorUsesBigramsAndFallsBackToFrequency() {
        val dictionary = BuiltInLexicon.dictionary().filterLanguages(setOf("en"))
        val model = BuiltInLexicon.languageModel(dictionary)
        val predictor = NextWordPredictor(model, dictionary)
        val afterYou = predictor.predict("you", "en")
        assertEquals(3, afterYou.size)
        assertEquals("try", afterYou.first())
        assertFalse(afterYou.contains("you"))
        val fallback = predictor.predict(null, "en")
        assertEquals(3, fallback.size)
        assertTrue(fallback.all { dictionary.contains(it) })
    }
}
