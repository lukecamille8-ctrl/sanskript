package app.sanskript.enginetext

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class PunctuationModelTest {
    @Test
    fun questionLikeSentenceSurfacesQuestionChip() {
        val prediction = PunctuationModel().predict("what time is it")
        assertEquals('?', prediction.topMark)
        assertTrue(prediction.chipVisible)
        assertTrue(prediction.probabilityOf('?') >= PunctuationModel.DEFAULT_THRESHOLD)
        assertEquals(1.0, prediction.probabilities.values.sum(), 1e-9)
    }

    @Test
    fun plainSentenceDoesNotForceAChip() {
        val prediction = PunctuationModel().predict("hello there")
        assertFalse(prediction.chipVisible)
    }

    @Test
    fun autoInsertIsOffByDefaultAndRequiresSafetyFloorWhenEnabled() {
        val defaultModel = PunctuationModel()
        assertFalse(defaultModel.autoInsertEnabled)
        assertFalse(defaultModel.predict("what time is it").shouldAutoInsert)

        val enabled = PunctuationModel(autoInsertEnabled = true)
        val prediction = enabled.predict("what time is it")
        assertTrue(prediction.probabilityOf('?') >= PunctuationModel.AUTO_INSERT_FLOOR)
        assertTrue(prediction.shouldAutoInsert)
    }

    @Test
    fun thresholdTuningChangesChipVisibility() {
        val low = PunctuationModel(threshold = 0.6).predict("is it good")
        val high = PunctuationModel(threshold = 0.85).predict("is it good")
        assertTrue(low.probabilityOf('?') >= 0.6)
        assertTrue(low.probabilityOf('?') < 0.85)
        assertTrue(low.chipVisible)
        assertFalse(high.chipVisible)
    }

    @Test
    fun thresholdMustStayWithinDocumentedRange() {
        assertThrows(IllegalArgumentException::class.java) { PunctuationModel(threshold = 0.1) }
        assertThrows(IllegalArgumentException::class.java) { PunctuationModel(threshold = 0.9) }
    }

    @Test
    fun exclamationCueCanWinForCelebrationSentence() {
        val prediction = PunctuationModel().predict("wow that is great")
        assertEquals('!', prediction.topMark)
        assertTrue(prediction.chipVisible)
    }

    @Test
    fun chipCandidatesAreOrderedByProbability() {
        val model = PunctuationModel()
        val chips = model.chipCandidates("what time is it")
        assertTrue(chips.isNotEmpty())
        assertEquals('?', chips.first())
        val probabilities = model.predict("what time is it").probabilities
        for (index in 1 until chips.size) {
            assertTrue(probabilities.getValue(chips[index - 1]) >= probabilities.getValue(chips[index]))
        }
    }
}
