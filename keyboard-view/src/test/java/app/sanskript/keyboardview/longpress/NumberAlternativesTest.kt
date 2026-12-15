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
        val alternatives = NumberAlternatives.getAlternatives("1", NumberContext.MATH)
        assertTrue(alternatives.contains("+"))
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
}
