package app.sanskript.keyboardlayouts

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class KeyboardLayoutTest {
    private fun qwertyJson(): String = File("src/main/assets/layouts/qwerty.json").readText()

    @Test
    fun parsesQwertyAndComputesNeighborsFromGeometry() {
        val layout = KeyboardLayoutParser.parse(qwertyJson())

        assertEquals("qwerty", layout.id)
        assertEquals(3, layout.rows.size)
        assertEquals(26, layout.keys.size)
        assertEquals(setOf("w", "a"), layout.neighborsByKeyId["q"])
        assertEquals(listOf("1"), layout.keys.first { it.id == "q" }.longPress)
    }

    @Test
    fun synchronousQwertyFallbackMatchesTheBundledJson() {
        assertEquals(KeyboardLayoutParser.parse(qwertyJson()), KeyboardLayout.defaultQwerty())
    }

    @Test
    fun scalesKeyUnitGeometryUsingLiveKeyDimensions() {
        val layout = KeyboardLayoutParser.parse(qwertyJson())
        val qwertyKey = layout.keys.first { it.id == "q" }

        val bounds = KeyboardLayoutGeometry.bounds(qwertyKey, keyWidthPx = 36.9f, keyHeightPx = 44f)

        assertEquals(0f, bounds.left)
        assertEquals(0f, bounds.top)
        assertEquals(36.9f, bounds.right, 0.001f)
        assertEquals(44f, bounds.bottom)
    }

    private fun layout(id: String): KeyboardLayout =
        KeyboardLayoutParser.parse(File("src/main/assets/layouts/$id.json").readText())

    @Test
    fun allK22LayoutsParseWithTwentySixUniqueLetters() {
        for (id in listOf("qwerty", "azerty", "qwertz", "dvorak", "colemak", "workman")) {
            val layout = layout(id)
            assertEquals(id, layout.id)
            assertEquals("Latin", layout.script)
            assertEquals("ltr", layout.direction)
            assertEquals(8, layout.punctuationPopup.size)

            val letters = layout.keys.map { it.id }.filter { key -> key.length == 1 && key[0].isLetter() }
            assertEquals("$id must carry 26 letters", 26, letters.size)
            assertEquals("$id must not repeat letters", 26, letters.toSet().size)
            assertTrue("$id must contain every ASCII letter", letters.toSet() == ('a'..'z').map(Char::toString).toSet())
        }
    }

    @Test
    fun azertyAlignmentPutsQDirectlyUnderEveryHomeRowKey() {
        val azerty = layout("azerty")
        assertEquals(setOf("a", "z", "s", "w", "x"), azerty.neighborsByKeyId["q"])
        assertEquals(setOf("q", "z", "s"), azerty.neighborsByKeyId["a"])
        assertEquals(10, azerty.rows[1].size)
        assertEquals(6, azerty.rows[2].size)
    }

    @Test
    fun qwertzSwapsYAndZGeometry() {
        val qwertz = layout("qwertz")
        assertEquals(setOf("t", "u", "g", "h"), qwertz.neighborsByKeyId["z"])
        assertTrue("y must sit on the bottom row", qwertz.keys.first { it.id == "y" }.y == 2.0)
        assertTrue("z must sit on the top row", qwertz.keys.first { it.id == "z" }.y == 0.0)
    }

    @Test
    fun dvorakHomeRowAdjacencyAndDiagonalRToT() {
        val dvorak = layout("dvorak")
        assertTrue("d–h are home-row neighbours", "h" in dvorak.neighborsByKeyId.getValue("d"))
        assertTrue("h–d are home-row neighbours", "d" in dvorak.neighborsByKeyId.getValue("h"))
        assertTrue("r is diagonal-adjacent to t", "t" in dvorak.neighborsByKeyId.getValue("r"))
        assertTrue("t is diagonal-adjacent to r", "r" in dvorak.neighborsByKeyId.getValue("t"))
        assertEquals(30, dvorak.keys.size)
    }

    @Test
    fun colemakAndWorkmanShipTheirDistinctHomeRows() {
        val colemak = layout("colemak")
        val workman = layout("workman")
        assertEquals("arstdhneio", colemak.rows[1].joinToString("") { it.id })
        assertEquals("ashtgyneoi", workman.rows[1].joinToString("") { it.id })
        assertEquals("qwfpgjluy;", colemak.rows[0].joinToString("") { it.id })
        assertEquals("qdrwbjfup;", workman.rows[0].joinToString("") { it.id })
        assertTrue("colemak d–h touch", "h" in colemak.neighborsByKeyId.getValue("d"))
        assertTrue("workman h–t touch", "t" in workman.neighborsByKeyId.getValue("h"))
    }

    @Test
    fun rejectsDuplicateKeyIdsAndNonPositiveGeometry() {
        val duplicateId = qwertyJson().replace("\"id\":\"w\"", "\"id\":\"q\"")
        val zeroWidth = qwertyJson().replaceFirst("\"w\":1", "\"w\":0")

        assertThrows(LayoutFormatException::class.java) {
            KeyboardLayoutParser.parse(duplicateId)
        }
        assertThrows(LayoutFormatException::class.java) {
            KeyboardLayoutParser.parse(zeroWidth)
        }
    }
}
