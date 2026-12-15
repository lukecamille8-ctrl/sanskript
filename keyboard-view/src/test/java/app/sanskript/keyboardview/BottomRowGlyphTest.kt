package app.sanskript.keyboardview

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BottomRowGlyphTest {
    @Test
    fun symbolsAndHubKeysDrawGlyphsInsteadOfFontCharacters() {
        assertEquals(KeyGlyph.SYMBOLS, bottomRowGlyphAt(0))
        assertEquals(KeyGlyph.SYMBOL_HUB, bottomRowGlyphAt(1))
        assertEquals(KeyGlyph.SETTINGS, bottomRowGlyphAt(5))
        assertEquals(KeyGlyph.RETURN, bottomRowGlyphAt(6))
    }

    @Test
    fun punctuationAndSpaceKeepTextAndSlotKeys() {
        assertNull(bottomRowGlyphAt(2))
        assertNull(bottomRowGlyphAt(3))
        assertNull(bottomRowGlyphAt(4))
    }

    @Test
    fun bottomRowDrawsAKeyForEachWeightIncludingEnter() {
        // Regression: a stale shorter label list once shadowed the weights, so the Enter
        // key (the coral primary action) was never drawn even though hit-testing and
        // input dispatch treated the row as seven keys.
        assertEquals(bottomRowWeights.size, bottomLabels.size)
        assertEquals(7, bottomLabels.size)
    }

    @Test
    fun enterGlyphDrawsLargerThanStandardKeyIconsButStaysInsideTheKey() {
        val iconSizeDp = 24.0
        val keyHeightDp = 44.0
        val standard = keyGlyphSizeDp(iconSizeDp, keyIndex = 1)
        val enter = keyGlyphSizeDp(iconSizeDp, keyIndex = 6)

        assertEquals(iconSizeDp, standard, 0.001)
        assertEquals(iconSizeDp * 1.20, enter, 0.001)
        assertTrue("Enter ink must be visibly larger", enter >= standard * 1.15)
        assertTrue("Enter glyph must keep key padding", enter <= keyHeightDp * 0.72)
    }
}
