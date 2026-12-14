package app.sanskript.keyboardview

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ToolbarMetricsTest {
    @Test
    fun standardGlyphTracksRowHeight() {
        // 360dp phone: 40dp baseline row scales to about 30dp, slot is about 50dp.
        assertEquals(24.0f, ToolbarMetrics.glyphPx(rowHeightPx = 30f, slotWidthPx = 50f), 0.01f)
        // 411dp reference: taller row keeps the same proportion.
        assertEquals(27.12f, ToolbarMetrics.glyphPx(rowHeightPx = 33.9f, slotWidthPx = 57.9f), 0.01f)
    }

    @Test
    fun glyphGrowsBeyondTheOldCompactCapOnPhones() {
        // Regression: the old formula capped the glyph at compactIconSize (22dp) and
        // bound it to 0.56 × row height, which drew ~17dp marks at 360dp.
        val oldPhoneGlyph = minOf(22f, 30f * 0.56f)
        val newPhoneGlyph = ToolbarMetrics.glyphPx(rowHeightPx = 30f, slotWidthPx = 50.6f)
        assertTrue(newPhoneGlyph >= oldPhoneGlyph * 1.4f)
    }

    @Test
    fun glyphLeavesRoomForNeighbors() {
        val glyph = ToolbarMetrics.glyphPx(rowHeightPx = 30f, slotWidthPx = 50.6f)
        assertTrue(glyph <= 50.6f * ToolbarMetrics.GLYPH_SLOT_RATIO + 0.001f)
    }

    @Test
    fun inkFillsTenPercentMoreOfTheGlyphBox() {
        assertEquals(1.10f, ToolbarMetrics.INK_GAIN, 0.0001f)
        // At 360dp the ink of a 24dp box grows from 24 to 26.4dp-equivalent.
        val box = ToolbarMetrics.glyphPx(rowHeightPx = 30f, slotWidthPx = 50f)
        assertEquals(26.4f, box * ToolbarMetrics.INK_GAIN, 0.01f)
    }

    @Test
    fun heroPillFitsInsideTheRowAndSlot() {
        val phones = listOf(30f to 50.6f, 33.9f to 57.9f, 36.9f to 63.1f)
        phones.forEach { (row, slot) ->
            val pill = ToolbarMetrics.heroPx(rowHeightPx = row, slotWidthPx = slot)
            // Pill height plus half the ring stroke stays within the row.
            assertTrue("pill $pill + ring must fit row $row", pill * 1.023f <= row)
            // Pill width (1.30 × height) stays inside one slot.
            assertTrue("pill $pill wide must fit slot $slot", pill * 1.30f <= slot)
            assertTrue("hero must exceed the standard glyph", pill > ToolbarMetrics.glyphPx(row, slot))
        }
    }
}
