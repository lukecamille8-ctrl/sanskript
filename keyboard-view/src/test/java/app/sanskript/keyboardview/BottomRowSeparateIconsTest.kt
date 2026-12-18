package app.sanskript.keyboardview

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

/**
 * Guards the owner requirement and dual-library spec rule (Rev 6 §66.1, D-58, ADR-0010)
 * that Symbols (Characters & Symbols) and Emoji (Visuals & Expressions) use two distinct
 * bottom-row icons and never share an icon.
 */
class BottomRowSeparateIconsTest {

    @Test
    fun symbolsAndEmojiHaveDistinctBottomRowIcons() {
        val symbolsGlyph = bottomRowGlyphAt(0)
        val emojiGlyph = bottomRowGlyphAt(2)
        assertNotNull("Bottom row index 0 must show the Symbol Library glyph", symbolsGlyph)
        assertNotNull("Bottom row index 2 must show the Emoji glyph", emojiGlyph)
        assertEquals(KeyGlyph.SYMBOL_LIBRARY, symbolsGlyph)
        assertEquals(KeyGlyph.EMOJI, emojiGlyph)
        assertNotEquals("Symbols and Emoji must never share an icon", symbolsGlyph, emojiGlyph)
    }

    @Test
    fun bottomRowAiAndEnterKeepDistinctGlyphs() {
        assertEquals(KeyGlyph.AI_SPARKLE, bottomRowGlyphAt(4))
        assertEquals(KeyGlyph.RETURN, bottomRowGlyphAt(6))
        assertEquals(4, listOf(0, 2, 4, 6).mapNotNull(::bottomRowGlyphAt).toSet().size)
    }
}
