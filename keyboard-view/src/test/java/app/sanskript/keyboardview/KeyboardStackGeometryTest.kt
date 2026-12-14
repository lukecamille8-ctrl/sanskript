package app.sanskript.keyboardview

import app.sanskript.theme.ThemeTokens
import org.junit.Assert.assertEquals
import org.junit.Test

class KeyboardStackGeometryTest {
    private val tokens = ThemeTokens()

    @Test
    fun allPresetsMatchDocumentedStackHeights() {
        val expected = mapOf(
            KeyboardPreset.COMFORT to 404.0,
            KeyboardPreset.BALANCED to 368.0,
            KeyboardPreset.MINIMAL to 328.0,
            KeyboardPreset.FOCUS to 288.0
        )

        for ((preset, expectedHeight) in expected) {
            val result = KeyboardStackGeometry.measure(widthDp = 411.0, preset = preset, tokens = tokens)
            assertEquals("$preset stack height", expectedHeight, result.stackHeightDp, 0.001)
        }
    }

    @Test
    fun tenLetterKeysMeasureThirtySixPointNineDpAtFourElevenWidth() {
        val result = KeyboardStackGeometry.measure(411.0, KeyboardPreset.COMFORT, tokens)

        assertEquals(36.9, result.letterKeyWidthDp, 0.5)
    }

    @Test
    fun tenLetterKeysMeasureThirtyOnePointEightDpAtThreeSixtyWidth() {
        val result = KeyboardStackGeometry.measure(360.0, KeyboardPreset.COMFORT, tokens)

        assertEquals(31.8, result.letterKeyWidthDp, 0.5)
    }
}
