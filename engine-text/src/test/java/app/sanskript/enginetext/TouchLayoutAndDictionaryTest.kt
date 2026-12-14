package app.sanskript.enginetext

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TouchLayoutAndDictionaryTest {
    @Test
    fun builtInLayoutsCoverSixRequiredLayouts() {
        val layouts = TouchLayout.builtIns()
        assertEquals(
            listOf("qwerty", "azerty", "qwertz", "dvorak", "colemak", "workman"),
            layouts.map { it.id }
        )
        assertTrue(layouts.all { it.keys.size == 26 })
        assertTrue(layouts.all { layout -> layout.keys.map { it.char }.toSet().size == 26 })
    }

    @Test
    fun geometryDrivesNeighborDistancesPerLayout() {
        val qwerty = TouchLayout.qwerty()
        val azerty = TouchLayout.azerty()
        val qwertz = TouchLayout.qwertz()
        val dvorak = TouchLayout.dvorak()

        assertEquals(1.0, azerty.centerDistance('q', 'a'), 1e-9)
        assertEquals(1.0, qwerty.centerDistance('d', 'f'), 1e-9)
        assertEquals(1.0, qwerty.centerDistance('g', 'h'), 1e-9)
        assertEquals(1.118, qwerty.centerDistance('y', 'g'), 0.001)
        assertEquals(1.0, qwertz.centerDistance('z', 't'), 0.001)
        assertEquals(1.0, dvorak.centerDistance('d', 'h'), 1e-9)
        assertEquals(1.118, dvorak.centerDistance('r', 't'), 0.001)
    }

    @Test
    fun substitutionPenaltyFollowsCostTable() {
        val qwerty = TouchLayout.qwerty()
        assertEquals(0.0, qwerty.substitutionPenalty('t', 't'), 0.0)
        assertEquals(0.4, qwerty.substitutionPenalty('t', 'y'), 1e-9)
        assertEquals(0.8, qwerty.substitutionPenalty('t', 'g'), 1e-9)
        assertEquals(1.1, qwerty.substitutionPenalty('k', 'h'), 1e-9)
        assertEquals(2.5, qwerty.substitutionPenalty('q', 'm'), 1e-9)
        assertEquals(2.5, qwerty.substitutionPenalty('q', '!'), 1e-9)
    }

    @Test
    fun nearKeysDeriveFromGeometry() {
        val qwerty = TouchLayout.qwerty()
        assertEquals(listOf('a', 'e', 's', 'w'), qwerty.nearKeys('q'))
        assertEquals(listOf('a', 'd', 's', 'w', 'x', 'z'), TouchLayout.azerty().nearKeys('q'))
        assertTrue(qwerty.nearKeys('!').isEmpty())
    }

    @Test
    fun dictionaryBuildsTrieAndFiltersLanguages() {
        val dictionary = BuiltInLexicon.dictionary()
        assertTrue(dictionary.size > 200)
        assertTrue(dictionary.contains("hello"))
        assertTrue(dictionary.contains("HELLO"))
        assertNotNull(dictionary.entry("hello"))
        assertNull(dictionary.entry("notaword"))
        assertEquals("en", dictionary.entry("hello")?.language)
        assertEquals("fr", dictionary.entry("bonjour")?.language)
        assertEquals("pcm", dictionary.entry("abeg")?.language)

        val node = dictionary.nodeFor("hel")
        assertNotNull(node)
        assertEquals(2, node?.childCount)
        assertNotNull(node?.child('l'))
        assertNull(dictionary.nodeFor("xyz"))
        assertTrue(node?.isWord == false)
        assertTrue(dictionary.nodeFor("hello")?.isWord == true)

        val englishOnly = dictionary.filterLanguages(setOf("en"))
        assertTrue(englishOnly.contains("hello"))
        assertFalse(englishOnly.contains("bonjour"))
    }

    @Test
    fun dictionaryTsvHandlesCommentsAndDedupesByFrequency() {
        val parsed = WordDictionary.fromTsv(
            """
            # comment
            test	en	5
            test	en	9
            autre	fr	3
            """.trimIndent()
        )
        assertEquals(2, parsed.size)
        assertEquals(9L, parsed.entry("test")?.frequency)
        assertEquals(1, parsed.words("en").size)
    }
}
