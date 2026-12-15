package app.sanskript.keyboardview

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ToolbarMetricsTest {
    @Test
    fun standardGlyphTracksRowHeight() {
        // CR-0002 follow-up reference proportion: glyph ink reads at the reference's
        // absolute size (~36px at 720px width, ~0.42 of the row), so the 24-unit box is
        // 72% of the row or 56% of the slot, whichever is smaller. Slots here use the
        // realistic phone width (~102px of 715px content).
        assertEquals(28.8f, ToolbarMetrics.glyphPx(rowHeightPx = 40f, slotWidthPx = 102f), 0.01f)
        assertEquals(24.408f, ToolbarMetrics.glyphPx(rowHeightPx = 33.9f, slotWidthPx = 102f), 0.01f)
    }

    @Test
    fun glyphStaysProportionalOnPhones() {
        // Regression guard for CR-0002: the glyph must scale with the row (0.72x),
        // not with a fixed dp cap.
        val phoneGlyph = ToolbarMetrics.glyphPx(rowHeightPx = 30f, slotWidthPx = 102f)
        assertEquals(21.6f, phoneGlyph, 0.01f)
        val tabletGlyph = ToolbarMetrics.glyphPx(rowHeightPx = 60f, slotWidthPx = 120f)
        assertEquals(43.2f, tabletGlyph, 0.01f)
    }

    @Test
    fun glyphLeavesRoomForNeighbors() {
        // Narrow slots must still cap the glyph so icons never collide.
        val glyph = ToolbarMetrics.glyphPx(rowHeightPx = 30f, slotWidthPx = 34f)
        assertTrue(glyph <= 34f * ToolbarMetrics.GLYPH_SLOT_RATIO + 0.001f)
        assertEquals(19.04f, glyph, 0.01f)
    }

    @Test
    fun inkFillsFivePercentMoreOfTheGlyphBox() {
        assertEquals(1.05f, ToolbarMetrics.INK_GAIN, 0.0001f)
        val box = ToolbarMetrics.glyphPx(rowHeightPx = 40f, slotWidthPx = 102f)
        assertEquals(30.24f, box * ToolbarMetrics.INK_GAIN, 0.01f)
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
    fun micChipAndGlyphAreLargerThanThePreviousProportion() {
        val phones = listOf(30f to 50.6f, 33.9f to 57.9f, 40f to 63.1f)
        phones.forEach { (row, slot) ->
            val chip = ToolbarMetrics.micPx(rowHeightPx = row, slotWidthPx = slot)
            assertTrue("mic chip $chip must fit row $row", chip <= row)
            assertTrue("mic chip $chip must fit slot $slot", chip <= slot)
            assertEquals(row * 0.82f, chip, 0.01f)
        }
        assertEquals(0.90f, ToolbarMetrics.MIC_GLYPH_RATIO, 0.0001f)
        assertTrue(ToolbarMetrics.MIC_HEIGHT_RATIO > 0.74f)
    }
}
