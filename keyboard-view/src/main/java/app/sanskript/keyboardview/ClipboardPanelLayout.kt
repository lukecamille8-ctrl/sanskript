package app.sanskript.keyboardview

import app.sanskript.clipboard.ClipboardTab

/**
 * Pure geometry for the in-IME two-column Clipboard panel (CR-0012/CR-0013;
 * docs/18 §12.1 clip cards, docs/19 §3.12 segmented tabs).
 *
 * All values are dp (no Android types) — the view scales by density at the boundary,
 * matching the calculator/library panel pattern. The panel covers exactly the keyboard
 * surface area; the outer IME height never changes (master spec §34).
 *
 * Owner layout contract:
 * - Two equal columns of clip cards (`COLUMN_COUNT = 2`).
 * - Title wraps to at most `TITLE_MAX_LINES = 2` lines (ellipsized on line 2).
 * - Body wraps to at most `BODY_MAX_LINES = 4` lines (ellipsized on line 4).
 * - Bottom bar holds compact metadata (left) plus Pin and Delete actions (right).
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

    const val COLUMN_COUNT = 2
    const val COLUMN_GAP = 8f
    const val TITLE_MAX_LINES = 2
    const val BODY_MAX_LINES = 4

    const val CARD_HEIGHT = 152f
    const val CARD_GAP = 8f
    const val CARD_RADIUS = 16f
    const val CARD_ACTION_SIZE = 40f
    const val TITLE_TEXT_SIZE = 13f
    const val TITLE_LINE_HEIGHT = 16f
    const val BODY_TEXT_SIZE = 12f
    const val BODY_LINE_HEIGHT = 16f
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

    /** Card actions: tap body pastes, bottom-right buttons pin or delete (docs/18 §12.1). */
    enum class CardAction { BODY, PIN, DELETE }

    /** Number of rows needed to display [cardCount] cards across [COLUMN_COUNT] columns. */
    fun rowCount(cardCount: Int): Int =
        if (cardCount <= 0) 0 else (cardCount + COLUMN_COUNT - 1) / COLUMN_COUNT

    /** Width in dp of one card in the two-column grid. */
    fun cardWidth(panelWidth: Float): Float =
        maxOf(0f, (panelWidth - 2 * GRID_H_PADDING - (COLUMN_COUNT - 1) * COLUMN_GAP) / COLUMN_COUNT)

    /** Left edge in dp of card [index] in the two-column grid. */
    fun cardLeft(panelWidth: Float, index: Int): Float {
        val col = ((index % COLUMN_COUNT) + COLUMN_COUNT) % COLUMN_COUNT
        return GRID_H_PADDING + col * (cardWidth(panelWidth) + COLUMN_GAP)
    }

    /** Top draw position (panel coordinates in dp) of card [index]. */
    fun cardTop(
        panelHeight: Float,
        searchMode: Boolean,
        foldersVisible: Boolean,
        scrollDp: Float,
        index: Int
    ): Float {
        val row = index / COLUMN_COUNT
        return regions(panelHeight, searchMode, foldersVisible).listTop +
            row * (CARD_HEIGHT + CARD_GAP) - scrollDp
    }

    /** Index of the card under (x, y) in dp, or -1 (gaps and empty trailing slots are dead). */
    fun cardIndexAt(
        panelWidth: Float,
        panelHeight: Float,
        searchMode: Boolean,
        foldersVisible: Boolean,
        scrollDp: Float,
        cardCount: Int,
        x: Float,
        y: Float
    ): Int {
        if (cardCount <= 0) return -1
        val regions = regions(panelHeight, searchMode, foldersVisible)
        if (y < regions.listTop || y >= regions.listBottom) return -1
        val width = cardWidth(panelWidth)
        if (width <= 0f) return -1
        val relativeX = x - GRID_H_PADDING
        if (relativeX < 0f) return -1
        val colPitch = width + COLUMN_GAP
        val col = (relativeX / colPitch).toInt()
        if (col !in 0 until COLUMN_COUNT) return -1
        val withinCol = relativeX - col * colPitch
        if (withinCol > width) return -1

        val relativeY = y - regions.listTop + scrollDp
        if (relativeY < 0f) return -1
        val rowPitch = CARD_HEIGHT + CARD_GAP
        val row = (relativeY / rowPitch).toInt()
        val withinRow = relativeY - row * rowPitch
        if (withinRow > CARD_HEIGHT) return -1

        val index = row * COLUMN_COUNT + col
        return if (index in 0 until cardCount) index else -1
    }

    /**
     * Least-recently-used memo for [wrapText] results keyed by text + width + line limits.
     * Card drawing re-runs every frame while only the scroll changes, so recomputing the
     * wrap (with its per-character shrink loops) per frame is wasted work (AGENTS hot-path
     * rule). Pure Kotlin, UI-thread only — no Android types, matching this object's contract.
     */
    class WrapMemo(private val maxEntries: Int = 128) {
        private val cache = object : LinkedHashMap<String, List<String>>(32, 0.75f, true) {
            override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, List<String>>): Boolean =
                size > maxEntries
        }

        /** Cached [wrapText] result for the exact argument tuple, computed on miss. */
        fun getOrWrap(
            text: String,
            maxWidth: Float,
            maxLines: Int,
            firstLineMaxWidth: Float = maxWidth,
            measureWidth: (String) -> Float
        ): List<String> {
            val key = "$text\u0000$maxWidth\u0000$maxLines\u0000$firstLineMaxWidth"
            cache[key]?.let { return it }
            val lines = wrapText(text, maxWidth, maxLines, firstLineMaxWidth, measureWidth)
            cache[key] = lines
            return lines
        }
    }

    /** Fits [text] to [maxWidth] with a trailing ellipsis when it overflows. */
    fun fitText(text: String, maxWidth: Float, measureWidth: (String) -> Float): String {
        if (maxWidth <= 0f || text.isEmpty()) return ""
        if (measureWidth(text) <= maxWidth) return text
        var candidate = text
        while (candidate.length > 1 && measureWidth("$candidate…") > maxWidth) {
            candidate = candidate.dropLast(1)
        }
        return "$candidate…"
    }

    /**
     * Wraps [text] into at most [maxLines] lines bounded by [maxWidth] (with an optional
     * narrower [firstLineMaxWidth] for the pinned-icon title row), wrapping single oversized
     * tokens across lines and appending an ellipsis on overflow.
     */
    fun wrapText(
        text: String,
        maxWidth: Float,
        maxLines: Int,
        firstLineMaxWidth: Float = maxWidth,
        measureWidth: (String) -> Float
    ): List<String> {
        if (maxLines <= 0 || maxWidth <= 0f) return emptyList()
        val tokens = text.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
        if (tokens.isEmpty()) return emptyList()

        val lines = mutableListOf<String>()
        var current = ""
        var overflow = false

        fun flushLine(line: String, limit: Float) {
            lines.add(fitText(line, limit, measureWidth))
        }

        tokenLoop@ for (token in tokens) {
            val lineLimit = if (lines.isEmpty()) firstLineMaxWidth else maxWidth
            val candidate = if (current.isEmpty()) token else "$current $token"
            if (measureWidth(candidate) <= lineLimit) {
                current = candidate
                continue
            }

            if (current.isNotEmpty()) {
                if (lines.size == maxLines - 1) {
                    current = candidate
                    overflow = true
                    break@tokenLoop
                }
                flushLine(current, lineLimit)
                current = ""
            }

            // Now current is empty: check if the single token fits on the active line.
            var remaining = token
            while (remaining.isNotEmpty()) {
                val activeLimit = if (lines.isEmpty()) firstLineMaxWidth else maxWidth
                if (measureWidth(remaining) <= activeLimit) {
                    current = remaining
                    break
                }
                if (lines.size == maxLines - 1) {
                    current = remaining
                    overflow = true
                    break@tokenLoop
                }
                var split = remaining.length
                while (split > 1 && measureWidth(remaining.substring(0, split)) > activeLimit) {
                    split--
                }
                lines.add(remaining.substring(0, split))
                remaining = remaining.substring(split)
            }
        }

        if (lines.size < maxLines && current.isNotEmpty()) {
            val lastLimit = if (lines.isEmpty()) firstLineMaxWidth else maxWidth
            val textToFit = if (overflow && !current.endsWith("…")) "$current…" else current
            lines.add(fitText(textToFit, lastLimit, measureWidth))
        }
        return lines
    }

    /** Action zone inside a card whose left/top/width are in dp. */
    fun cardActionAt(cardLeft: Float, cardTop: Float, cardWidth: Float, x: Float, y: Float): CardAction? {
        val cardRight = cardLeft + cardWidth
        if (x < cardLeft || x > cardRight) return null
        if (y < cardTop || y >= cardTop + CARD_HEIGHT) return null
        val actionTop = cardTop + CARD_HEIGHT - CARD_ACTION_SIZE
        if (y >= actionTop) {
            if (x >= cardRight - CARD_ACTION_SIZE) return CardAction.DELETE
            if (x >= cardRight - 2 * CARD_ACTION_SIZE) return CardAction.PIN
        }
        return CardAction.BODY
    }

    /** Maximum vertical scroll in dp for [cardCount] cards inside the two-column list region. */
    fun maxScroll(
        panelHeight: Float,
        searchMode: Boolean,
        foldersVisible: Boolean,
        cardCount: Int
    ): Float {
        val rows = rowCount(cardCount)
        if (rows == 0) return 0f
        val regions = regions(panelHeight, searchMode, foldersVisible)
        val contentHeight = rows * (CARD_HEIGHT + CARD_GAP) - CARD_GAP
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
