package app.sanskript.keyboardview.longpress

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class NumberAlternativesTest {

    @Before
    @After
    fun resetCustom() {
        NumberAlternatives.resetCustomAlternatives()
    }

    @Test
    fun allNumberKeysHaveAlternatives() {
        for (i in 0..9) {
            val key = i.toString()
            val alternatives = NumberAlternatives.getAlternatives(key)
            assertTrue("Key $key should have alternatives", alternatives.isNotEmpty())
        }
    }

    @Test
    fun numberKeysContainSuperscriptAndSubscript() {
        val zeros = NumberAlternatives.getAlternatives("0")
        assertTrue(zeros.contains("⁰"))
        assertTrue(zeros.contains("₀"))
        assertTrue(zeros.contains("⓪"))
        assertTrue(zeros.contains("０"))

        val ones = NumberAlternatives.getAlternatives("1")
        assertTrue(ones.contains("¹"))
        assertTrue(ones.contains("₁"))
        assertTrue(ones.contains("①"))
        assertTrue(ones.contains("½"))
    }

    @Test
    fun secondarySymbolsHaveAlternatives() {
        val currencies = NumberAlternatives.getAlternatives("$")
        assertTrue(currencies.contains("€"))
        assertTrue(currencies.contains("£"))
        assertTrue(currencies.contains("¥"))

        val dots = NumberAlternatives.getAlternatives(".")
        assertTrue(dots.contains(","))
        assertTrue(dots.contains(";"))

        val minuses = NumberAlternatives.getAlternatives("-")
        assertTrue(minuses.contains("–"))
        assertTrue(minuses.contains("—"))
        assertTrue(minuses.contains("−"))
    }

    @Test
    fun contextPrioritizationScientific() {
        val alternatives = NumberAlternatives.getAlternatives("1", NumberContext.SCIENTIFIC)
        assertTrue(alternatives.first() == "¹" || alternatives.first() == "₁")
    }

    @Test
    fun contextPrioritizationMath() {
        // The shipped digit tables follow the owner's per-key family table (no math
        // operators forced onto every digit), so math prioritization is exercised with
        // custom alternatives, which the registry supports for user customization.
        NumberAlternatives.setCustomAlternatives("5", listOf("⅕", "×", "⁵"))
        val alternatives = NumberAlternatives.getAlternatives("5", NumberContext.MATH)
        assertEquals("×", alternatives.first())
        NumberAlternatives.removeCustomAlternatives("5")
    }

    @Test
    fun digitTablesFollowTheOwnersPerKeySpec() {
        // Superscript, subscript, circled, and the key's own fractions — nothing else.
        assertEquals(listOf("¹", "₁", "①", "½"), NumberAlternatives.getAlternatives("1"))
        assertEquals(listOf("³", "₃", "③", "⅓", "¾"), NumberAlternatives.getAlternatives("3"))
        assertEquals(listOf("⁹", "₉", "⑨", "⅑"), NumberAlternatives.getAlternatives("9"))
    }

    @Test
    fun userCustomization() {
        assertNull(NumberAlternatives.getCustomAlternatives("1"))

        val custom = listOf("①", "❶", "1️⃣")
        NumberAlternatives.setCustomAlternatives("1", custom)

        assertEquals(custom, NumberAlternatives.getCustomAlternatives("1"))
        assertEquals(custom, NumberAlternatives.getAlternatives("1"))

        NumberAlternatives.removeCustomAlternatives("1")
        assertNull(NumberAlternatives.getCustomAlternatives("1"))
        assertTrue(NumberAlternatives.getAlternatives("1").contains("¹"))
    }

    // --- CR-0012: superscript/subscript alphabet variants (owner request) -------------

    @Test
    fun everyLetterHasItsUnicodeSuperscriptExceptQ() {
        for (letter in 'a'..'z') {
            val key = letter.toString()
            val expected = NumberAlternatives.superscriptLetters[key]
            val alternatives = NumberAlternatives.getAlternatives(key)
            if (expected == null) {
                // Unicode has no superscript q — nothing fabricated in its place.
                assertEquals('q', letter)
                assertTrue("q must not gain a fake superscript", alternatives.isEmpty())
            } else {
                assertTrue("$key must offer $expected", alternatives.contains(expected))
            }
        }
    }

    @Test
    fun subscriptsAppearOnlyWhereUnicodeDefinesThem() {
        val withSubscript = listOf("a", "e", "h", "i", "j", "k", "l", "m", "n", "o", "p", "r", "s", "t", "u", "v", "x")
        for (key in withSubscript) {
            val expected = NumberAlternatives.subscriptLetters[key]!!
            assertTrue("$key must offer $expected", NumberAlternatives.getAlternatives(key).contains(expected))
        }
        val withoutSubscript = listOf("b", "c", "d", "f", "g", "q", "w", "y", "z")
        for (key in withoutSubscript) {
            val alternatives = NumberAlternatives.getAlternatives(key)
            assertTrue(
                "$key must not contain a subscript",
                alternatives.none { it in NumberAlternatives.subscriptLetters.values }
            )
        }
    }

    @Test
    fun accentsStayFirstAndScriptVariantsAppendAfter() {
        val a = NumberAlternatives.getAlternatives("a")
        // G04 order: accents first, then the script variants.
        assertEquals("á", a.first())
        assertEquals(listOf("ᵃ", "ₐ"), a.takeLast(2))
    }

    @Test
    fun uppercaseLetterKeysResolveToLowercaseVariants() {
        val alternatives = NumberAlternatives.getAlternatives("A")
        assertTrue(alternatives.contains("ᵃ"))
        assertTrue(alternatives.contains("ₐ"))
    }
}
