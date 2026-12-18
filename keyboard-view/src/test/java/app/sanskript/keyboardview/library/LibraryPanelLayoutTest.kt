package app.sanskript.keyboardview.library

import app.sanskript.symbols.LibraryTab
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Geometry + hit-test contract for the UniversalLibraryPanel (CR-0011).
 * All values are dp floats; the panel must never change the outer IME height
 * (master spec §34), the grid must tile without dead columns, and every hit
 * test must agree with the draw-side constants.
 */
class LibraryPanelLayoutTest {

    private val width = 360f
    private val panelHeight = 220f

    // -- grid ----------------------------------------------------------------------

    @Test
    fun `grid tiles the usable width without a dead column`() {
        val spec = LibraryPanelLayout.gridSpec(width)
        assertTrue(spec.columns >= 1)
        val tiled = spec.columns * spec.cellWidth + (spec.columns - 1) * LibraryPanelLayout.GRID_GAP
        assertEquals(width - 2 * LibraryPanelLayout.GRID_H_PADDING, tiled, 0.01f)
    }

    @Test
    fun `grid cells never fall below the 44dp minimum`() {
        // Across a wide sample of panel widths, cells stay >= GRID_CELL.
        var w = 200f
        while (w <= 420f) {
            val spec = LibraryPanelLayout.gridSpec(w)
            assertTrue("width $w -> cell ${spec.cellWidth}", spec.cellWidth >= LibraryPanelLayout.GRID_CELL - 0.01f)
            w += 7f
        }
    }

    @Test
    fun `gridCellAt round-trips through gridRowTop`() {
        val spec = LibraryPanelLayout.gridSpec(width)
        val scroll = 57f
        val row = 3
        val column = 2
        val cellTop = LibraryPanelLayout.gridRowTop(panelHeight, searchMode = false, scrollPx = scroll, row = row)
        val x = spec.leftPadding + column * (spec.cellWidth + LibraryPanelLayout.GRID_GAP) + 1f
        val hit = LibraryPanelLayout.gridCellAt(width, panelHeight, searchMode = false, scrollPx = scroll, x = x, y = cellTop + 1f)
        assertEquals(row to column, hit)
    }

    @Test
    fun `grid hit is null outside the grid band`() {
        val regions = LibraryPanelLayout.regions(panelHeight, searchMode = false)
        assertNull(LibraryPanelLayout.gridCellAt(width, panelHeight, false, 0f, 20f, regions.gridTop - 1f))
        assertNull(LibraryPanelLayout.gridCellAt(width, panelHeight, false, 0f, 20f, regions.gridBottom + 1f))
        assertNull(LibraryPanelLayout.gridCellAt(width, panelHeight, false, 0f, 2f, regions.gridTop + 5f)) // left padding
    }

    @Test
    fun `scroll offsets the hit row`() {
        val regions = LibraryPanelLayout.regions(panelHeight, searchMode = false)
        val y = regions.gridTop + 10f
        assertEquals(0 to 0, LibraryPanelLayout.gridCellAt(width, panelHeight, false, 0f, 10f, y))
        // Scrolling by exactly one row pitch moves the same y to row 1.
        val pitch = LibraryPanelLayout.GRID_CELL + LibraryPanelLayout.GRID_GAP
        assertEquals(1 to 0, LibraryPanelLayout.gridCellAt(width, panelHeight, false, pitch, 10f, y))
    }

    // -- regions -------------------------------------------------------------------

    @Test
    fun `search keyboard shrinks the grid from the bottom, never the header`() {
        val browse = LibraryPanelLayout.regions(panelHeight, searchMode = false)
        val search = LibraryPanelLayout.regions(panelHeight, searchMode = true)
        assertEquals(0f, search.headerTop, 0.001f)
        assertEquals(browse.headerTop, search.headerTop, 0.001f)
        assertEquals(browse.gridTop, search.gridTop, 0.001f)
        assertTrue(search.gridBottom < browse.gridBottom)
        assertEquals(search.searchKeyboardTop, search.gridBottom, 0.001f)
    }

    @Test
    fun `search keyboard fits its declared height`() {
        val search = LibraryPanelLayout.regions(panelHeight, searchMode = true)
        val keyboardHeight = panelHeight - search.searchKeyboardTop
        val expected = LibraryPanelLayout.SEARCH_KEYBOARD_VERTICAL_PADDING * 2 +
            LibraryPanelLayout.SEARCH_KEYBOARD_ROWS * LibraryPanelLayout.SEARCH_KEY_HEIGHT +
            (LibraryPanelLayout.SEARCH_KEYBOARD_ROWS - 1) * LibraryPanelLayout.SEARCH_KEY_GAP
        assertEquals(expected, keyboardHeight, 0.001f)
    }

    @Test
    fun `chip rail hides on short panels and grid then starts at the header bottom`() {
        val short = LibraryPanelLayout.HEADER_HEIGHT + LibraryPanelLayout.GRID_CELL * 2 - 1f
        assertFalse(LibraryPanelLayout.chipRailVisible(short))
        val regions = LibraryPanelLayout.regions(short, searchMode = false)
        assertEquals(LibraryPanelLayout.HEADER_HEIGHT, regions.gridTop, 0.001f)
        assertTrue(LibraryPanelLayout.chipRailVisible(panelHeight))
    }

    // -- header hit tests ------------------------------------------------------------

    @Test
    fun `header hit zones are close, two tabs, search pill`() {
        assertNull(LibraryPanelLayout.headerHitAt(width, 20f, -1f))
        assertNull(LibraryPanelLayout.headerHitAt(width, 20f, LibraryPanelLayout.HEADER_HEIGHT))

        assertTrue(LibraryPanelLayout.headerHitAt(width, 5f, 10f) is LibraryPanelLayout.HeaderHit.Close)

        val pill = LibraryPanelLayout.headerHitAt(width, width - 5f, 10f)
        assertTrue(pill is LibraryPanelLayout.HeaderHit.SearchPill)

        val tabsWidth = width - LibraryPanelLayout.CLOSE_WIDTH - LibraryPanelLayout.SEARCH_PILL_WIDTH
        assertEquals(
            LibraryPanelLayout.HeaderHit.Tab(LibraryTab.CHARACTERS),
            LibraryPanelLayout.headerHitAt(width, LibraryPanelLayout.CLOSE_WIDTH + 5f, 10f),
        )
        assertEquals(
            LibraryPanelLayout.HeaderHit.Tab(LibraryTab.VISUALS),
            LibraryPanelLayout.headerHitAt(width, width - LibraryPanelLayout.SEARCH_PILL_WIDTH - 5f, 10f),
        )
    }

    @Test
    fun `header tabs are equal width`() {
        val tabsWidth = width - LibraryPanelLayout.CLOSE_WIDTH - LibraryPanelLayout.SEARCH_PILL_WIDTH
        // Boundary: exactly at the midline belongs to VISUALS.
        assertEquals(
            LibraryPanelLayout.HeaderHit.Tab(LibraryTab.VISUALS),
            LibraryPanelLayout.headerHitAt(width, LibraryPanelLayout.CLOSE_WIDTH + tabsWidth / 2f, 10f),
        )
    }

    // -- chips -------------------------------------------------------------------------

    @Test
    fun `chip widths include padding and rail content width includes gaps`() {
        val widths = LibraryPanelLayout.chipWidths(listOf("Punctuation", "Math")) { it.length * 10f }
        assertEquals(listOf(110f + 2 * LibraryPanelLayout.CHIP_H_PADDING, 40f + 2 * LibraryPanelLayout.CHIP_H_PADDING), widths)
        val content = LibraryPanelLayout.chipRailContentWidth(widths)
        assertEquals(widths.sum() + LibraryPanelLayout.CHIP_GAP, content, 0.001f)
        assertEquals(0f, LibraryPanelLayout.chipRailContentWidth(emptyList()), 0.001f)
    }

    @Test
    fun `chipIndexAt maps rail scroll to the visible chip`() {
        val widths = listOf(80f, 80f, 80f)
        val regions = LibraryPanelLayout.regions(panelHeight, searchMode = false)
        val chipY = regions.chipTop + 10f
        // No scroll: first chip starts at GRID_H_PADDING.
        assertEquals(0, LibraryPanelLayout.chipIndexAt(widths, 0f, LibraryPanelLayout.GRID_H_PADDING + 5f, chipY, panelHeight))
        // Scrolled by one chip + gap: the same x now lands on chip 1.
        val scrolled = widths[0] + LibraryPanelLayout.CHIP_GAP
        assertEquals(1, LibraryPanelLayout.chipIndexAt(widths, scrolled, LibraryPanelLayout.GRID_H_PADDING + 5f, chipY, panelHeight))
        // Outside the rail band or on a hidden rail: no hit.
        assertEquals(-1, LibraryPanelLayout.chipIndexAt(widths, 0f, 10f, regions.chipTop - 1f, panelHeight))
        val short = LibraryPanelLayout.HEADER_HEIGHT + LibraryPanelLayout.GRID_CELL * 2 - 1f
        assertEquals(-1, LibraryPanelLayout.chipIndexAt(widths, 0f, 10f, chipY, short))
    }

    // -- search keyboard ------------------------------------------------------------------

    @Test
    fun `search keys map rows to qwerty letters and function keys`() {
        val regions = LibraryPanelLayout.regions(panelHeight, searchMode = true)
        val y0 = regions.searchKeyboardTop + LibraryPanelLayout.SEARCH_KEYBOARD_VERTICAL_PADDING + 5f
        val keyPitch = (width - 2 * LibraryPanelLayout.SEARCH_KEYBOARD_VERTICAL_PADDING) / LibraryPanelLayout.SEARCH_KEYBOARD_COLUMNS
        fun keyX(column: Float) = LibraryPanelLayout.SEARCH_KEYBOARD_VERTICAL_PADDING + keyPitch * column + 1f

        assertEquals(
            LibraryPanelLayout.SearchKeyHit.Letter('q'),
            LibraryPanelLayout.searchKeyAt(width, panelHeight, keyX(0f), y0),
        )
        assertEquals(
            LibraryPanelLayout.SearchKeyHit.Letter('p'),
            LibraryPanelLayout.searchKeyAt(width, panelHeight, keyX(9f), y0),
        )

        val pitch = LibraryPanelLayout.SEARCH_KEY_HEIGHT + LibraryPanelLayout.SEARCH_KEY_GAP
        val y1 = y0 + pitch
        assertEquals(
            LibraryPanelLayout.SearchKeyHit.Letter('a'),
            LibraryPanelLayout.searchKeyAt(width, panelHeight, keyX(0f), y1),
        )
        // Row 1 maps all ten columns: 9 letters + backspace.
        assertEquals(
            LibraryPanelLayout.SearchKeyHit.Letter('h'),
            LibraryPanelLayout.searchKeyAt(width, panelHeight, keyX(5f), y1),
        )
        assertEquals(
            LibraryPanelLayout.SearchKeyHit.Backspace,
            LibraryPanelLayout.searchKeyAt(width, panelHeight, keyX(9f), y1),
        )

        val y2 = y1 + pitch
        assertEquals(
            LibraryPanelLayout.SearchKeyHit.Letter('z'),
            LibraryPanelLayout.searchKeyAt(width, panelHeight, keyX(0f), y2),
        )
        assertEquals(
            LibraryPanelLayout.SearchKeyHit.Space,
            LibraryPanelLayout.searchKeyAt(width, panelHeight, keyX(7f), y2),
        )
        assertEquals(
            LibraryPanelLayout.SearchKeyHit.Done,
            LibraryPanelLayout.searchKeyAt(width, panelHeight, keyX(9f), y2),
        )
        assertNull(LibraryPanelLayout.searchKeyAt(width, panelHeight, keyX(8f), y2)) // dead slot
    }

    @Test
    fun `search keyboard rejects touches above it`() {
        assertNull(LibraryPanelLayout.searchKeyAt(width, panelHeight, 20f, 20f))
    }

    // -- detail sheet -----------------------------------------------------------------------

    @Test
    fun `detail sheet has three non-overlapping buttons inside the sheet`() {
        val buttons = LibraryPanelLayout.detailButtonRects(width, panelHeight)
        assertEquals(3, buttons.size)
        val sheetTop = panelHeight - LibraryPanelLayout.DETAIL_HEIGHT
        for (button in buttons) {
            assertTrue("detail button height must be >= 48dp", button.height >= 48f)
            assertTrue(button.top >= sheetTop)
            assertTrue(button.top + button.height <= panelHeight)
            assertTrue(button.left >= 0f)
            assertTrue(button.right <= width)
        }
        for (i in 0 until buttons.size - 1) {
            assertTrue(buttons[i].right < buttons[i + 1].left)
        }
    }

    @Test
    fun `detailButtonAt hits the middle button and nothing outside`() {
        val buttons = LibraryPanelLayout.detailButtonRects(width, panelHeight)
        val middle = buttons[1]
        assertEquals(1, LibraryPanelLayout.detailButtonAt(width, panelHeight, (middle.left + middle.right) / 2f, middle.top + 5f))
        assertEquals(-1, LibraryPanelLayout.detailButtonAt(width, panelHeight, 5f, panelHeight - LibraryPanelLayout.DETAIL_HEIGHT - 1f))
        assertEquals(-1, LibraryPanelLayout.detailButtonAt(width, panelHeight, (middle.left + middle.right) / 2f, middle.top - 20f))
    }
}
