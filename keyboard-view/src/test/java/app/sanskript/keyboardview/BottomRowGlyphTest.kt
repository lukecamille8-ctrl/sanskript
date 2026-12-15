package app.sanskript.keyboardview

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BottomRowGlyphTest {
    @Test
    fun symbolEmojiAndSparkleSlotsMatchTheRequiredBottomOrder() {
        assertEquals(KeyGlyph.SYMBOL_LIBRARY, bottomRowGlyphAt(0))
        assertNull(bottomRowGlyphAt(1))
        assertEquals(KeyGlyph.EMOJI, bottomRowGlyphAt(2))
        assertNull(bottomRowGlyphAt(3))
        assertEquals(KeyGlyph.AI_SPARKLE, bottomRowGlyphAt(4))
        assertNull(bottomRowGlyphAt(5))
        assertEquals(KeyGlyph.RETURN, bottomRowGlyphAt(6))
    }

    @Test
    fun punctuationAndSpaceKeepTextAndSlotKeys() {
        assertNull(bottomRowGlyphAt(3))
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
    fun enterGlyphMatchesReferenceArrowScaleAndStaysInsideTheKey() {
        // CR-0002 follow-up: the reference Enter mark is a wide, short arrow whose glyph
        // box is slightly smaller than the standard function icons (0.92x), unlike the
        // previous oversized 1.20x box.
        val iconSizeDp = 24.0
        val keyHeightDp = 44.0
        val standard = keyGlyphSizeDp(iconSizeDp, keyIndex = 1)
        val enter = keyGlyphSizeDp(iconSizeDp, keyIndex = 6)

        assertEquals(iconSizeDp, standard, 0.001)
        assertEquals(iconSizeDp * 0.92, enter, 0.001)
        assertTrue("Enter glyph must keep key padding", enter <= keyHeightDp * 0.72)
    }
}
