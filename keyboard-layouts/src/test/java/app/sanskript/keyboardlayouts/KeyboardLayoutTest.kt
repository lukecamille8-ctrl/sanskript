package app.sanskript.keyboardlayouts

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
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
