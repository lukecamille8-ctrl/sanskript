package app.sanskript.keyboardview

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ToolbarMetricsTest {
    @Test
    fun standardGlyphTracksRowHeight() {
        // CR-0002 reference proportion: glyph ink reads at about 38-40% of the row height,
        // so the 24-unit box is 55% of the row. 40dp baseline row, 50dp slot.
        assertEquals(22.0f, ToolbarMetrics.glyphPx(rowHeightPx = 40f, slotWidthPx = 50f), 0.01f)
        assertEquals(18.65f, ToolbarMetrics.glyphPx(rowHeightPx = 33.9f, slotWidthPx = 57.9f), 0.01f)
    }

    @Test
    fun glyphStaysProportionalOnPhones() {
        // Regression guard for CR-0002: the glyph must scale with the row (0.55x),
        // not with a fixed dp cap.
        val phoneGlyph = ToolbarMetrics.glyphPx(rowHeightPx = 30f, slotWidthPx = 50.6f)
        assertEquals(16.5f, phoneGlyph, 0.01f)
        val tabletGlyph = ToolbarMetrics.glyphPx(rowHeightPx = 60f, slotWidthPx = 80f)
        assertEquals(33.0f, tabletGlyph, 0.01f)
    }

    @Test
    fun glyphLeavesRoomForNeighbors() {
        val glyph = ToolbarMetrics.glyphPx(rowHeightPx = 30f, slotWidthPx = 50.6f)
        assertTrue(glyph <= 50.6f * ToolbarMetrics.GLYPH_SLOT_RATIO + 0.001f)
    }

    @Test
    fun inkFillsFivePercentMoreOfTheGlyphBox() {
        assertEquals(1.05f, ToolbarMetrics.INK_GAIN, 0.0001f)
        val box = ToolbarMetrics.glyphPx(rowHeightPx = 40f, slotWidthPx = 50f)
        assertEquals(23.1f, box * ToolbarMetrics.INK_GAIN, 0.01f)
    }

    @Test
    fun heroChipFitsInsideTheRowAndSlot() {
        val phones = listOf(30f to 50.6f, 33.9f to 57.9f, 40f to 63.1f)
        phones.forEach { (row, slot) ->
            val chip = ToolbarMetrics.heroPx(rowHeightPx = row, slotWidthPx = slot)
            // Chip height plus half the ring stroke stays within the row.
            assertTrue("chip $chip + ring must fit row $row", chip * 1.023f <= row)
            // Chip width (a circle) stays inside one slot.
            assertTrue("chip $chip wide must fit slot $slot", chip <= slot)
            assertTrue("hero must exceed the standard glyph", chip > ToolbarMetrics.glyphPx(row, slot))
        }
    }

    @Test
    fun micChipMatchesTheReferenceProportion() {
        // The reference microphone chip reads at about 74% of the row height.
        val phones = listOf(30f to 50.6f, 33.9f to 57.9f, 40f to 63.1f)
        phones.forEach { (row, slot) ->
            val chip = ToolbarMetrics.micPx(rowHeightPx = row, slotWidthPx = slot)
            assertTrue("mic chip $chip must fit row $row", chip <= row)
            assertTrue("mic chip $chip must fit slot $slot", chip <= slot)
            assertEquals(row * 0.74f, chip, 0.01f)
        }
    }
}
