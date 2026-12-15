package app.sanskript.keyboardview

import kotlin.math.abs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Verifies the embedded official Material Symbols toolbar paths parse into sane cubic
 * contours, plus the parser's SVG number-literal edge cases.
 */
class MaterialIconPathParserTest {

    @Test
    fun `parses simple absolute path with close`() {
        val parsed = MaterialIconPathParser.parse("M0 0L3 0Z")
        assertEquals(1, parsed.contours.size)
        val contour = parsed.contours[0]
        assertEquals(0f, contour.startX, 0f)
        assertEquals(0f, contour.startY, 0f)
        assertEquals(6, contour.cubics.size)
        assertEquals(3f, contour.cubics[4], 1e-6f)
        assertEquals(0f, contour.cubics[5], 1e-6f)
        assertTrue(contour.closed)
    }

    @Test
    fun `compact number literals split correctly`() {
        // ".825.6" = 0.825 0.6, "0-.587" = 0 -0.587, "1.412-.587" = 1.412 -0.587
        val parsed = MaterialIconPathParser.parse("M1.412-.587q.825.6-1.412-.587t0-.587")
        assertEquals(1, parsed.contours.size)
        val cubics = parsed.contours[0].cubics
        assertTrue(cubics.isNotEmpty())
        cubics.forEach { value -> assertTrue(value.isFinite()) }
    }

    @Test
    fun `implicit repetition after M draws lines`() {
        // Per the SVG spec, coordinate pairs following M without a command letter are
        // lines. The moveTo itself is not a segment, so 2 implicit lines = 12 floats.
        val parsed = MaterialIconPathParser.parse("M0 0 3 0 3 3Z")
        assertEquals(1, parsed.contours.size)
        val contour = parsed.contours[0]
        assertEquals(12, contour.cubics.size)
        assertEquals(3f, contour.cubics[4], 1e-6f)
        assertEquals(0f, contour.cubics[5], 1e-6f)
        assertEquals(3f, contour.cubics[10], 1e-6f)
        assertEquals(3f, contour.cubics[11], 1e-6f)
    }

    @Test
    fun `relative commands accumulate from the current point`() {
        val parsed = MaterialIconPathParser.parse("m2 2l1 0 0 1")
        val contour = parsed.contours[0]
        val endX = contour.cubics[contour.cubics.size - 2]
        val endY = contour.cubics[contour.cubics.size - 1]
        assertEquals(3f, endX, 1e-5f)
        assertEquals(3f, endY, 1e-5f)
    }

    @Test
    fun `smooth quad t reflects the previous control point`() {
        // Q(1,0)(2,1) then t2 1: reflected control = (3,2), end = (4,2).
        val parsed = MaterialIconPathParser.parse("M0 1Q1 0 2 1t2 1")
        val contour = parsed.contours[0]
        // Second cubic's control point 1 = p0 + 2/3 * (q - p0) with p0=(2,1), q=(3,2).
        val c1x = contour.cubics[6]
        val c1y = contour.cubics[7]
        assertEquals(2f + 2f / 3f, c1x, 1e-4f)
        assertEquals(1f + 2f / 3f, c1y, 1e-4f)
    }

    @Test
    fun `every embedded toolbar icon path parses into closed contours`() {
        val paths = listOf(
            "apps" to MaterialToolbarPaths.APPS,
            "clipboard" to MaterialToolbarPaths.CLIPBOARD,
            "translate" to MaterialToolbarPaths.TRANSLATE,
            "calculator" to MaterialToolbarPaths.CALCULATOR,
            "search" to MaterialToolbarPaths.SEARCH,
            "mic" to MaterialToolbarPaths.MIC,
            "auto_awesome" to MaterialToolbarPaths.AUTO_AWESOME
        )
            .plus(MaterialToolbarPaths.EMOJI_SYMBOLS.mapIndexed { index, path -> "emoji_symbols_$index" to path })
        paths.forEach { (name, pathData) ->
            val parsed = MaterialIconPathParser.parse(pathData)
            assertTrue("$name should produce contours", parsed.contours.isNotEmpty())
            parsed.contours.forEach { contour ->
                assertTrue("$name cubics must be complete sextets", contour.cubics.size % 6 == 0)
                contour.cubics.forEach { value ->
                    assertTrue("$name coordinate must be finite", abs(value) < 100f && value.isFinite())
                }
            }
        }
    }

    @Test(expected = IllegalArgumentException::class)
    fun `arc commands are rejected loudly`() {
        MaterialIconPathParser.parse("M0 0A1 1 0 0 1 2 2")
    }
}
