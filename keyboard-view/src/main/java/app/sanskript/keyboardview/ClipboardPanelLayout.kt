package app.sanskript.keyboardview

import app.sanskript.clipboard.ClipboardTab

/**
 * Pure geometry for the in-IME Clipboard panel (CR-0012; docs/18 §12.1 clip cards,
 * docs/19 §3.12 segmented tabs).
 *
 * All values are dp (no Android types) — the view scales by density at the boundary,
 * matching the calculator/library panel pattern. The panel covers exactly the keyboard
 * surface area; the outer IME height never changes (master spec §34).
 *
 * Structure (top to bottom):
 *   ┌──────────────────────────────────────────────┐
 *   │ ✕ │ Clipboard │ Clear │ 🔍 pill │              HEADER_H
 *   │ Recent │ Pins │ Folders                        TAB_ROW_H
 *   │ folder chip rail (Folders tab only)            CHIP_RAIL_H
 *   │ clip cards (scrollable)                        remainder
 *   │ [inline search keyboard when searchMode]       SEARCH_KEYBOARD_H
 *   └──────────────────────────────────────────────┘
 */
object ClipboardPanelLayout {

    const val HEADER_HEIGHT = 44f
    const val CLOSE_WIDTH = 44f
    const val SEARCH_PILL_WIDTH = 72f
    const val CLEAR_WIDTH = 60f
    const val TAB_ROW_HEIGHT = 40f
    const val CHIP_RAIL_HEIGHT = 34f
    const val CHIP_HEIGHT = 26f
    const val CHIP_H_PADDING = 12f
    const val CHIP_GAP = 6f
    const val GRID_H_PADDING = 8f
    const val CARD_HEIGHT = 76f
    const val CARD_GAP = 8f
    const val CARD_RADIUS = 16f
    const val CARD_ACTION_SIZE = 40f
    const val TITLE_TEXT_SIZE = 14f
    const val BODY_TEXT_SIZE = 13f
    const val META_TEXT_SIZE = 10f
    const val EMPTY_TEXT_SIZE = 13f

    const val SEARCH_KEYBOARD_ROWS = 3
    const val SEARCH_KEYBOARD_COLUMNS = 10
    const val SEARCH_KEY_HEIGHT = 40f
    const val SEARCH_KEY_GAP = 4f
    const val SEARCH_KEYBOARD_VERTICAL_PADDING = 6f

    val SEARCH_ROW_1 = "qwertyuiop".toCharArray().toList()
    val SEARCH_ROW_2 = "asdfghjkl".toCharArray().toList()
    val SEARCH_ROW_3 = "zxcvbnm".toCharArray().toList()

    /** Vertical region layout inside the panel. */
    data class Regions(
        val headerTop: Float,
        val tabTop: Float,
        val chipTop: Float,
        val listTop: Float,
        val listBottom: Float,
        val searchKeyboardTop: Float
    )

    fun regions(panelHeight: Float, searchMode: Boolean, foldersVisible: Boolean): Regions {
        val headerTop = 0f
        val tabTop = headerTop + HEADER_HEIGHT
        val chipTop = tabTop + TAB_ROW_HEIGHT
        val listTop = chipTop + (if (foldersVisible) CHIP_RAIL_HEIGHT else 0f)
        val keyboardTop = if (searchMode) {
            panelHeight - SEARCH_KEYBOARD_VERTICAL_PADDING * 2 -
                SEARCH_KEYBOARD_ROWS * SEARCH_KEY_HEIGHT -
                (SEARCH_KEYBOARD_ROWS - 1) * SEARCH_KEY_GAP
        } else {
            panelHeight
        }
        return Regions(
            headerTop = headerTop,
            tabTop = tabTop,
            chipTop = chipTop,
            listTop = listTop,
            listBottom = keyboardTop - 4f,
            searchKeyboardTop = keyboardTop
        )
    }

    /** Header hit targets. */
    sealed class HeaderHit {
        object Close : HeaderHit()
        object Clear : HeaderHit()
        object SearchPill : HeaderHit()
    }

    fun headerHitAt(width: Float, x: Float, y: Float): HeaderHit? {
        if (y < 0f || y >= HEADER_HEIGHT) return null
        return when {
            x < CLOSE_WIDTH -> HeaderHit.Close
            x >= width - SEARCH_PILL_WIDTH -> HeaderHit.SearchPill
            x >= width - SEARCH_PILL_WIDTH - CLEAR_WIDTH -> HeaderHit.Clear
            else -> null
        }
    }

    /** Tab hit: three equal segments across the full width. */
    fun tabAt(width: Float, x: Float, y: Float): ClipboardTab? {
        if (y < HEADER_HEIGHT || y >= HEADER_HEIGHT + TAB_ROW_HEIGHT) return null
        if (x < 0f || x >= width) return null
        val tabWidth = width / 3f
        return when ((x / tabWidth).toInt().coerceIn(0, 2)) {
            0 -> ClipboardTab.RECENT
            1 -> ClipboardTab.PINS
            else -> ClipboardTab.FOLDERS
        }
    }

    /** Folder chip index within the scrolling rail, or -1. */
    fun chipIndexAt(
        chipWidths: List<Float>,
        scrollX: Float,
        x: Float,
        y: Float,
        chipTop: Float
    ): Int {
        if (y < chipTop || y >= chipTop + CHIP_RAIL_HEIGHT) return -1
        var chipStart = GRID_H_PADDING - scrollX
        for ((index, chipWidth) in chipWidths.withIndex()) {
            if (x >= chipStart && x < chipStart + chipWidth) return index
            chipStart += chipWidth + CHIP_GAP
        }
        return -1
    }

    /** Chip widths from a caller-provided dp text measurer. */
    fun chipWidths(labels: List<String>, textWidthDp: (String) -> Float): List<Float> =
        labels.map { label -> textWidthDp(label) + 2 * CHIP_H_PADDING }

    fun chipRailContentWidth(chipWidths: List<Float>): Float =
        if (chipWidths.isEmpty()) 0f
        else chipWidths.sum() + CHIP_GAP * (chipWidths.size - 1)

    /** Card actions: tap body pastes, right-edge buttons pin or delete (docs/18 §12.1). */
    enum class CardAction { BODY, PIN, DELETE }

    /** Index of the card under (x, y), or -1 (gaps between cards are dead). */
    fun cardIndexAt(
        panelHeight: Float,
        searchMode: Boolean,
        foldersVisible: Boolean,
        scrollPx: Float,
        cardCount: Int,
        x: Float,
        y: Float
    ): Int {
        val regions = regions(panelHeight, searchMode, foldersVisible)
        if (y < regions.listTop || y >= regions.listBottom) return -1
        if (x < GRID_H_PADDING || x > 10_000f) return -1 // width bound checked by caller
        val relativeY = y - regions.listTop + scrollPx
        if (relativeY < 0f) return -1
        val index = (relativeY / (CARD_HEIGHT + CARD_GAP)).toInt()
        if (index < 0 || index >= cardCount) return -1
        val withinCard = relativeY - index * (CARD_HEIGHT + CARD_GAP)
        if (withinCard > CARD_HEIGHT) return -1
        return index
    }

    /** Top draw position (panel coordinates) of a card. */
    fun cardTop(
        panelHeight: Float,
        searchMode: Boolean,
        foldersVisible: Boolean,
        scrollPx: Float,
        index: Int
    ): Float =
        regions(panelHeight, searchMode, foldersVisible).listTop +
            index * (CARD_HEIGHT + CARD_GAP) - scrollPx

    /** Action zone inside a card at [cardTop]. */
    fun cardActionAt(width: Float, cardTop: Float, x: Float, y: Float): CardAction? {
        if (y < cardTop || y >= cardTop + CARD_HEIGHT) return null
        val cardRight = width - GRID_H_PADDING
        val actionTop = cardTop + (CARD_HEIGHT - CARD_ACTION_SIZE) / 2f
        val inActionRow = y >= actionTop && y < actionTop + CARD_ACTION_SIZE
        if (inActionRow) {
            if (x >= cardRight - CARD_ACTION_SIZE) return CardAction.DELETE
            if (x >= cardRight - 2 * CARD_ACTION_SIZE - 4f) return CardAction.PIN
        }
        return if (x >= GRID_H_PADDING && x <= cardRight) CardAction.BODY else null
    }

    /** Maximum scroll for [cardCount] cards inside the list region. */
    fun maxScroll(
        panelHeight: Float,
        searchMode: Boolean,
        foldersVisible: Boolean,
        cardCount: Int
    ): Float {
        val regions = regions(panelHeight, searchMode, foldersVisible)
        val contentHeight = cardCount * (CARD_HEIGHT + CARD_GAP) - CARD_GAP
        return maxOf(0f, contentHeight - (regions.listBottom - regions.listTop))
    }

    // --- Search keyboard (same compact layout as the library panel) -----------------

    sealed class SearchKeyHit {
        data class Letter(val letter: Char) : SearchKeyHit()
        object Backspace : SearchKeyHit()
        object Space : SearchKeyHit()
        object Done : SearchKeyHit()
    }

    fun searchKeyAt(width: Float, panelHeight: Float, x: Float, y: Float): SearchKeyHit? {
        val regions = regions(panelHeight, searchMode = true, foldersVisible = false)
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
            0 -> if (column < SEARCH_ROW_1.size) SearchKeyHit.Letter(SEARCH_ROW_1[column]) else null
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
}
