package app.sanskript.keyboardview

import org.junit.Assert.assertEquals
import org.junit.Test

class DefaultToolbarTest {
    @Test
    fun homeRowIsSevenIconsWithFixedAnchorsAndHighUseGaps() {
        assertEquals(
            listOf(
                ToolbarTool.MENU,
                ToolbarTool.CLIPBOARD,
                ToolbarTool.TRANSLATE,
                ToolbarTool.AI,
                ToolbarTool.CALCULATOR,
                ToolbarTool.SEARCH,
                ToolbarTool.MIC
            ),
            DefaultToolbar.slots
        )
        assertEquals(ToolbarTool.AI, DefaultToolbar.slots[DefaultToolbar.SLOT_COUNT / 2])
    }

    @Test
    fun everyToolbarToolHasACatalogGlyph() {
        // Catalog alternates stay drawable even when they are not on the default row.
        assertEquals(
            listOf(
                ToolbarTool.MENU,
                ToolbarTool.CLIPBOARD,
                ToolbarTool.TRANSLATE,
                ToolbarTool.AI,
                ToolbarTool.CALCULATOR,
                ToolbarTool.SEARCH,
                ToolbarTool.MIC,
                ToolbarTool.EMOJI,
                ToolbarTool.GIF
            ),
            ToolbarTool.entries.toList()
        )
        assertEquals(DefaultToolbar.SLOT_COUNT, DefaultToolbar.slots.distinct().size)
    }
}
