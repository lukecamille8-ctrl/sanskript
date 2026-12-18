package app.sanskript.keyboardview.library

import app.sanskript.symbols.LibraryTab

/**
 * Pure geometry for the UniversalLibraryPanel (CR-0011).
 *
 * All values are in dp units (floats, no Android types) — the view scales them
 * by [android.view.View.density] at the boundary, matching the calculator
 * panel's pattern. The panel always covers exactly the keyboard surface area;
 * it never changes the outer IME height (master spec §34).
 *
 * Structure (top to bottom):
 *   ┌──────────────────────────────────────────────┐
 *   │ ✕ │ Characters & Symbols │ Visuals │ 🔍 pill │  HEADER_H
 *   │ chip rail (horizontal scroll)                │  CHIP_RAIL_H
 *   │ result grid (virtualized)                    │  remainder
 *   │ [search keyboard when searchMode]            │  SEARCH_KEYBOARD_H
 *   └──────────────────────────────────────────────┘
 *   detail sheet overlays the bottom of the grid when open.
 */
object LibraryPanelLayout {

    const val HEADER_HEIGHT = 44f
    const val CHIP_RAIL_HEIGHT = 34f
    const val GRID_CELL = 44f
    const val GRID_GAP = 4f
    const val GRID_H_PADDING = 6f
    const val CLOSE_WIDTH = 36f
    const val SEARCH_PILL_WIDTH = 72f
    const val CHIP_HEIGHT = 26f
    const val CHIP_H_PADDING = 12f
    const val CHIP_GAP = 6f
    const val SEARCH_KEYBOARD_ROWS = 3
    const val SEARCH_KEY_HEIGHT = 40f
    const val SEARCH_KEY_GAP = 4f
    const val SEARCH_KEYBOARD_VERTICAL_PADDING = 6f

    /** Bottom sheet with glyph, name, code point and actions. */
    const val DETAIL_HEIGHT = 148f

    /** Search keyboard: 10 letter columns + gap, matching a compact QWERTY. */
    const val SEARCH_KEYBOARD_COLUMNS = 10

    /** Rows of the compact search keyboard (letters, home, bottom+space). */
    val SEARCH_ROW_1 = "qwertyuiop".toCharArray().toList()
    val SEARCH_ROW_2 = "asdfghjkl".toCharArray().toList()
    val SEARCH_ROW_3 = "zxcvbnm".toCharArray().toList()

    /** Grid geometry for the given panel width. */
    data class GridSpec(val columns: Int, val cellWidth: Float, val leftPadding: Float)

    fun gridSpec(width: Float): GridSpec {
        val usable = width - 2 * GRID_H_PADDING
        val columns = maxOf(1, ((usable + GRID_GAP) / (GRID_CELL + GRID_GAP)).toInt())
        val cellWidth = (usable - (columns - 1) * GRID_GAP) / columns
        return GridSpec(columns = columns, cellWidth = cellWidth, leftPadding = GRID_H_PADDING)
    }

    /** Total panel content height below which the chip rail is hidden. */
    fun chipRailVisible(panelHeight: Float): Boolean =
        panelHeight >= HEADER_HEIGHT + CHIP_RAIL_HEIGHT + GRID_CELL * 2

    // --- Hit testing -----------------------------------------------------------

    /** Vertical region layout inside the panel. */
    data class Regions(
        val headerTop: Float,
        val chipTop: Float,
        val gridTop: Float,
        val gridBottom: Float,
        val searchKeyboardTop: Float,
    )

    fun regions(panelHeight: Float, searchMode: Boolean): Regions {
        val headerTop = 0f
        val chipTop = headerTop + HEADER_HEIGHT
        val keyboardTop = if (searchMode) {
            panelHeight - SEARCH_KEYBOARD_VERTICAL_PADDING * 2 - SEARCH_KEYBOARD_ROWS * SEARCH_KEY_HEIGHT - (SEARCH_KEYBOARD_ROWS - 1) * SEARCH_KEY_GAP
        } else {
            panelHeight
        }
        val gridTop = if (chipRailVisible(panelHeight)) chipTop + CHIP_RAIL_HEIGHT else chipTop
        return Regions(
            headerTop = headerTop,
            chipTop = chipTop,
            gridTop = gridTop,
            gridBottom = keyboardTop,
            searchKeyboardTop = keyboardTop,
        )
    }

    /** Header hit targets. */
    sealed class HeaderHit {
        object Close : HeaderHit()
        data class Tab(val tab: LibraryTab) : HeaderHit()
        object SearchPill : HeaderHit()
    }

    fun headerHitAt(width: Float, x: Float, y: Float): HeaderHit? {
        if (y < 0f || y >= HEADER_HEIGHT) return null
        return when {
            x < CLOSE_WIDTH -> HeaderHit.Close
            x >= width - SEARCH_PILL_WIDTH -> HeaderHit.SearchPill
            else -> {
                val tabsWidth = width - CLOSE_WIDTH - SEARCH_PILL_WIDTH
                val tabWidth = tabsWidth / 2f
                val relative = x - CLOSE_WIDTH
                if (relative < tabWidth) {
                    HeaderHit.Tab(LibraryTab.CHARACTERS)
                } else {
                    HeaderHit.Tab(LibraryTab.VISUALS)
                }
            }
        }
    }

    /** Chip index at [x] within the horizontally scrolling rail, or -1. */
    fun chipIndexAt(
        chipWidths: List<Float>,
        scrollX: Float,
        x: Float,
        y: Float,
        panelHeight: Float,
    ): Int {
        if (!chipRailVisible(panelHeight)) return -1
        val regions = regions(panelHeight, searchMode = false)
        if (y < regions.chipTop || y >= regions.chipTop + CHIP_RAIL_HEIGHT) return -1
        var chipStart = GRID_H_PADDING - scrollX
        for ((index, chipWidth) in chipWidths.withIndex()) {
            if (x >= chipStart && x < chipStart + chipWidth) return index
            chipStart += chipWidth + CHIP_GAP
        }
        return -1
    }

    /** Measured chip widths for a label's text width (caller measures). */
    fun chipWidths(labels: List<String>, textWidth: (String) -> Float): List<Float> =
        labels.map { label -> textWidth(label) + 2 * CHIP_H_PADDING }

    /** Total content width of the chip rail (for scroll clamping). */
    fun chipRailContentWidth(chipWidths: List<Float>): Float =
        if (chipWidths.isEmpty()) 0f
        else chipWidths.sum() + CHIP_GAP * (chipWidths.size - 1)

    /** Grid cell hit: returns (row, column) or null. [scrollPx] is the grid scroll. */
    fun gridCellAt(
        width: Float,
        panelHeight: Float,
        searchMode: Boolean,
        scrollPx: Float,
        x: Float,
        y: Float,
    ): Pair<Int, Int>? {
        val regions = regions(panelHeight, searchMode)
        if (y < regions.gridTop || y >= regions.gridBottom) return null
        val spec = gridSpec(width)
        val relativeY = y - regions.gridTop + scrollPx
        val row = (relativeY / (GRID_CELL + GRID_GAP)).toInt()
        if (row < 0) return null
        val relativeX = x - spec.leftPadding
        if (relativeX < 0 || relativeX >= spec.columns * (spec.cellWidth + GRID_GAP)) return null
        val column = (relativeX / (spec.cellWidth + GRID_GAP)).toInt()
        if (column < 0 || column >= spec.columns) return null
        return row to column
    }

    /** Top draw position (panel coordinates) of a grid row. */
    fun gridRowTop(panelHeight: Float, searchMode: Boolean, scrollPx: Float, row: Int): Float =
        regions(panelHeight, searchMode).gridTop + row * (GRID_CELL + GRID_GAP) - scrollPx

    // --- Search keyboard ---------------------------------------------------------

    sealed class SearchKeyHit {
        data class Letter(val letter: Char) : SearchKeyHit()
        object Backspace : SearchKeyHit()
        object Space : SearchKeyHit()
        object Done : SearchKeyHit()
    }

    fun searchKeyAt(width: Float, panelHeight: Float, x: Float, y: Float): SearchKeyHit? {
        val regions = regions(panelHeight, searchMode = true)
        if (y < regions.searchKeyboardTop || y >= panelHeight) return null
        val relativeY = y - regions.searchKeyboardTop - SEARCH_KEYBOARD_VERTICAL_PADDING
        if (relativeY < 0f) return null
        val pitch = SEARCH_KEY_HEIGHT + SEARCH_KEY_GAP
        val row = (relativeY / pitch).toInt()
        if (row < 0 || row >= SEARCH_KEYBOARD_ROWS) return null
        val relativeX = x - SEARCH_KEYBOARD_VERTICAL_PADDING
        if (relativeX < 0f) return null
        val usable = width - 2 * SEARCH_KEYBOARD_VERTICAL_PADDING
        val keyPitch = usable / SEARCH_KEYBOARD_COLUMNS
        val column = (relativeX / keyPitch).toInt()
        if (column < 0 || column >= SEARCH_KEYBOARD_COLUMNS) return null
        return when (row) {
            0 -> if (column < SEARCH_ROW_1.size) {
                SearchKeyHit.Letter(SEARCH_ROW_1[column])
            } else {
                null
            }

            1 -> when {
                column < SEARCH_ROW_2.size -> SearchKeyHit.Letter(SEARCH_ROW_2[column])
                column == SEARCH_KEYBOARD_COLUMNS - 1 -> SearchKeyHit.Backspace
                else -> null
            }

            else -> when {
                column < SEARCH_ROW_3.size -> SearchKeyHit.Letter(SEARCH_ROW_3[column])
                column == SEARCH_ROW_3.size -> SearchKeyHit.Space
                column == SEARCH_KEYBOARD_COLUMNS - 1 -> SearchKeyHit.Done
                else -> null
            }
        }
    }

    // --- Detail sheet ---------------------------------------------------------------

    data class DetailButtons(val left: Float, val right: Float, val top: Float, val height: Float)

    /** Action button rects inside the detail sheet (three equal 48dp-tall buttons, Rev 6 §74.1). */
    fun detailButtonRects(width: Float, panelHeight: Float): List<DetailButtons> {
        val buttonTop = panelHeight - DETAIL_HEIGHT + 94f
        val buttonHeight = 48f
        val margin = 8f
        val buttonWidth = (width - 4 * margin) / 3f
        return (0 until 3).map { index ->
            DetailButtons(
                left = margin + index * (buttonWidth + margin),
                right = margin + index * (buttonWidth + margin) + buttonWidth,
                top = buttonTop,
                height = buttonHeight,
            )
        }
    }

    fun detailButtonAt(width: Float, panelHeight: Float, x: Float, y: Float): Int {
        if (y < panelHeight - DETAIL_HEIGHT) return -1
        for ((index, rect) in detailButtonRects(width, panelHeight).withIndex()) {
            if (x >= rect.left && x <= rect.right && y >= rect.top && y <= rect.top + rect.height) {
                return index
            }
        }
        return -1
    }
}
