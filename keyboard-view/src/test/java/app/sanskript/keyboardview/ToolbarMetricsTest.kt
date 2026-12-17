package app.sanskript.keyboardview

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ToolbarMetricsTest {
    @Test
    fun standardGlyphTracksRowHeight() {
        assertEquals(32.0f, ToolbarMetrics.glyphPx(rowHeightPx = 40f, slotWidthPx = 102f), 0.01f)
        assertEquals(27.12f, ToolbarMetrics.glyphPx(rowHeightPx = 33.9f, slotWidthPx = 102f), 0.01f)
    }

    @Test
    fun glyphStaysProportionalOnPhones() {
        val phoneGlyph = ToolbarMetrics.glyphPx(rowHeightPx = 30f, slotWidthPx = 102f)
        assertEquals(24.0f, phoneGlyph, 0.01f)
        val tabletGlyph = ToolbarMetrics.glyphPx(rowHeightPx = 60f, slotWidthPx = 120f)
        assertEquals(48.0f, tabletGlyph, 0.01f)
    }

    @Test
    fun glyphLeavesRoomForNeighbors() {
        val glyph = ToolbarMetrics.glyphPx(rowHeightPx = 30f, slotWidthPx = 34f)
        assertTrue(glyph <= 34f * ToolbarMetrics.GLYPH_SLOT_RATIO + 0.001f)
        assertEquals(21.76f, glyph, 0.01f)
    }

    @Test
    fun inkFillsFivePercentMoreOfTheGlyphBox() {
        assertEquals(1.05f, ToolbarMetrics.INK_GAIN, 0.0001f)
        val box = ToolbarMetrics.glyphPx(rowHeightPx = 40f, slotWidthPx = 102f)
        assertEquals(33.6f, box * ToolbarMetrics.INK_GAIN, 0.01f)
    }

    @Test
    fun heroChipFitsInsideTheRowAndSlot() {
        val phones = listOf(30f to 50.6f, 33.9f to 57.9f, 40f to 63.1f)
        phones.forEach { (row, slot) ->
            val chip = ToolbarMetrics.heroPx(rowHeightPx = row, slotWidthPx = slot)
            assertTrue("chip $chip + ring must fit row $row", chip * 1.023f <= row)
            assertTrue("chip $chip wide must fit slot $slot", chip <= slot)
            assertTrue("hero must exceed the standard glyph", chip > ToolbarMetrics.glyphPx(row, slot))
        }
    }

    @Test
    fun micChipAndGlyphAreLargerThanThePreviousProportion() {
        val phones = listOf(30f to 50.6f, 33.9f to 57.9f, 40f to 63.1f)
        phones.forEach { (row, slot) ->
            val chip = ToolbarMetrics.micPx(rowHeightPx = row, slotWidthPx = slot)
            assertTrue("mic chip $chip must fit row $row", chip <= row)
            assertTrue("mic chip $chip must fit slot $slot", chip <= slot)
            assertEquals(row * 0.90f, chip, 0.01f)
        }
        assertEquals(0.92f, ToolbarMetrics.MIC_GLYPH_RATIO, 0.0001f)
        assertTrue(ToolbarMetrics.MIC_HEIGHT_RATIO > 0.86f)
    }

    @Test
    fun menuGlyphIsLargerThanStandardGlyphs() {
        val phones = listOf(30f to 50.6f, 33.9f to 57.9f, 40f to 63.1f)
        phones.forEach { (row, slot) ->
            val menu = ToolbarMetrics.menuPx(rowHeightPx = row, slotWidthPx = slot)
            assertTrue("menu $menu must exceed the standard glyph", menu > ToolbarMetrics.glyphPx(row, slot))
            assertTrue("menu $menu must fit row $row", menu <= row)
            assertTrue("menu $menu must fit slot $slot", menu <= slot)
        }
        assertEquals(0.86f, ToolbarMetrics.MENU_HEIGHT_RATIO, 0.0001f)
    }

    @Test
    fun aiInkGainStaysUntouchedWhileOtherIconsGetLighter() {
        // Owner (CR-0012): icons render less bold, but the AI mark stays exactly the same.
        assertEquals(0.90f, ToolbarMetrics.MATERIAL_INK_GAIN, 0.0001f)
        assertEquals(0.82f, ToolbarMetrics.MATERIAL_INK_GAIN_LIGHT, 0.0001f)
        assertTrue(ToolbarMetrics.MATERIAL_INK_GAIN_LIGHT < ToolbarMetrics.MATERIAL_INK_GAIN)
    }
}
