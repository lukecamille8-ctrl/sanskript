package app.sanskript.symbols

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Query-grammar tests for the library FTS4 MATCH builder (CR-0011, master spec §5).
 * The builder must be injection-proof: user input never reaches SQLite unquoted.
 */
class FtsQueryBuilderTest {

    // -- build() ----------------------------------------------------------------

    @Test
    fun `empty and blank queries build nothing`() {
        assertNull(FtsQueryBuilder.build(""))
        assertNull(FtsQueryBuilder.build("   "))
        assertNull(FtsQueryBuilder.build("*\"--"))
    }

    @Test
    fun `single token becomes quoted prefix query`() {
        assertEquals("\"infinity\"*", FtsQueryBuilder.build("infinity"))
    }

    @Test
    fun `multi word query ANDs quoted prefix tokens`() {
        assertEquals("\"em\"* \"dash\"*", FtsQueryBuilder.build("em dash"))
    }

    @Test
    fun `fts syntax characters are stripped, not executed`() {
        // An attacker-typed MATCH expression must degrade to plain tokens.
        val built = FtsQueryBuilder.build("a\" NOT b OR c")
        assertEquals("\"a\"* \"NOT\"* \"b\"* \"OR\"* \"c\"*", built)
        assertFalse(built!!.contains('"'.toString() + "a" + '"'.toString() + " NOT"))
    }

    @Test
    fun `punctuation only separators produce tokens`() {
        assertEquals("\"e\"* \"mail\"*", FtsQueryBuilder.build("e-mail"))
    }

    @Test
    fun `more than eight tokens are truncated`() {
        val built = FtsQueryBuilder.build("a b c d e f g h i j k")
        assertEquals(8, built!!.split(" ").size)
    }

    @Test
    fun `unicode letters are kept as tokens`() {
        assertEquals("\"über\"*", FtsQueryBuilder.build("über"))
    }

    // -- codePointQuery() ---------------------------------------------------------

    @Test
    fun `U-prefixed hex parses`() {
        assertEquals(0x221E, FtsQueryBuilder.codePointQuery("U+221E"))
        assertEquals(0x221E, FtsQueryBuilder.codePointQuery("u+221e"))
        assertEquals(0x1F600, FtsQueryBuilder.codePointQuery("U+1F600"))
        assertEquals(0x41, FtsQueryBuilder.codePointQuery("0x41"))
    }

    @Test
    fun `bare hex of four or more digits parses as code point`() {
        assertEquals(0x221E, FtsQueryBuilder.codePointQuery("221E"))
        assertEquals(0x1F600, FtsQueryBuilder.codePointQuery("1F600"))
    }

    @Test
    fun `short plain numbers stay name searches`() {
        assertEquals(-1, FtsQueryBuilder.codePointQuery("221"))
        assertEquals(-1, FtsQueryBuilder.codePointQuery("42"))
    }

    @Test
    fun `invalid queries return -1`() {
        assertEquals(-1, FtsQueryBuilder.codePointQuery(""))
        assertEquals(-1, FtsQueryBuilder.codePointQuery("U+"))
        assertEquals(-1, FtsQueryBuilder.codePointQuery("hello"))
        assertEquals(-1, FtsQueryBuilder.codePointQuery("U+ZZZZ"))
        assertEquals(-1, FtsQueryBuilder.codePointQuery("1234567"))
    }

    @Test
    fun `surrogates and beyond plane sixteen are rejected`() {
        assertEquals(-1, FtsQueryBuilder.codePointQuery("D800"))
        assertEquals(-1, FtsQueryBuilder.codePointQuery("U+DFFF"))
        assertEquals(-1, FtsQueryBuilder.codePointQuery("110000"))
    }

    // -- isPastedGlyph() ------------------------------------------------------------

    @Test
    fun `single glyph pastes as glyph query`() {
        assertTrue(FtsQueryBuilder.isPastedGlyph("∞"))
        assertTrue(FtsQueryBuilder.isPastedGlyph("𝕏"))
    }

    @Test
    fun `two code units of one astral glyph still count as a glyph`() {
        // "𝕏" is 2 chars in UTF-16; length check allows up to 2.
        assertTrue(FtsQueryBuilder.isPastedGlyph("𝕏"))
    }

    @Test
    fun `longer text is not a glyph`() {
        assertFalse(FtsQueryBuilder.isPastedGlyph("abc"))
        assertFalse(FtsQueryBuilder.isPastedGlyph(""))
    }

    @Test
    fun `query is trimmed before the glyph check`() {
        assertTrue(FtsQueryBuilder.isPastedGlyph(" ∞ "))
    }

    @Test
    fun `digits and spaces are not glyphs`() {
        assertFalse(FtsQueryBuilder.isPastedGlyph("5"))
        assertFalse(FtsQueryBuilder.isPastedGlyph("  "))
    }
}
