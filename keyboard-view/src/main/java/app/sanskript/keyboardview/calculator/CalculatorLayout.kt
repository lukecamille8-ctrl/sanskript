package app.sanskript.keyboardview.calculator

/**
 * Bimanual calculator keypad model (CR-0005, docs/18 §12.0): an 8-column × 4-row grid of
 * `[left flank 2 | center numpad 3 | right zone 3]`. The numpad block is centered on the
 * content axis so either thumb reaches it equally; `( )`, `− ×` and `+ ÷` sit in mirrored
 * same-row pairs on opposite sides of the numpad; ⌫/C/↵/= stay grouped in the right-hand
 * action zone with `=` as the tall accent key; the left thumb owns ⇧ (one-shot secondary
 * flank) and fn (drawer). Pure Kotlin — geometry is unit-tested in :keyboard-view.
 */
enum class CalcKeyId(
    val label: String,
    val style: CalcKeyStyle = CalcKeyStyle.FUNCTION
) {
    // Left flank (left thumb)
    PAREN_OPEN("(", CalcKeyStyle.FUNCTION),
    PLUS_MINUS("±", CalcKeyStyle.FUNCTION),
    MINUS("−", CalcKeyStyle.FUNCTION),
    CARET("^", CalcKeyStyle.FUNCTION),
    PLUS("+", CalcKeyStyle.FUNCTION),
    SQRT("√", CalcKeyStyle.FUNCTION),
    SHIFT("⇧", CalcKeyStyle.TOGGLE),
    FN("fn", CalcKeyStyle.TOGGLE),

    // Center numpad (shared)
    D7("7", CalcKeyStyle.NUMPAD),
    D8("8", CalcKeyStyle.NUMPAD),
    D9("9", CalcKeyStyle.NUMPAD),
    D4("4", CalcKeyStyle.NUMPAD),
    D5("5", CalcKeyStyle.NUMPAD),
    D6("6", CalcKeyStyle.NUMPAD),
    D1("1", CalcKeyStyle.NUMPAD),
    D2("2", CalcKeyStyle.NUMPAD),
    D3("3", CalcKeyStyle.NUMPAD),
    D0("0", CalcKeyStyle.NUMPAD),
    DOUBLE_ZERO("00", CalcKeyStyle.NUMPAD),
    DOT(".", CalcKeyStyle.NUMPAD),

    // Right zone (right thumb): actions + mirrored operators
    PAREN_CLOSE(")"),
    BACKSPACE("⌫", CalcKeyStyle.ACTION),
    CLEAR("C", CalcKeyStyle.ACTION),
    TIMES("×"),
    ANS("ans"),
    ENTER("", CalcKeyStyle.ACTION),
    DIVIDE("÷"),
    PERCENT("%"),
    EQUALS("=", CalcKeyStyle.ACCENT),
    SD("S⇔D"),
    RAND("rand"),

    // ⇧-layer keys (never placed directly; they replace their flank slot)
    SQUARE("x²"),
    RECIPROCAL("1/x"),
    CUBE("x³"),
    YROOT("ˣ√x"),
    CBRT("∛"),
    ABS("|x|");

    /** The key this slot presents in the current ⇧ state. */
    fun resolve(shiftLatched: Boolean): CalcKeyId = if (shiftLatched) shiftSwap ?: this else this

    /** Key shown in this slot while ⇧ is latched (left-flank secondary layer). */
    val shiftSwap: CalcKeyId?
        get() = when (this) {
            PAREN_OPEN -> SQUARE
            PLUS_MINUS -> RECIPROCAL
            MINUS -> CUBE
            CARET -> YROOT
            PLUS -> CBRT
            SQRT -> ABS
            else -> null
        }
}

enum class CalcKeyStyle { NUMPAD, FUNCTION, ACTION, ACCENT, TOGGLE }

/** Key glyphs drawn as icons instead of text legends. */
enum class CalcKeyGlyph { RETURN, BACKSPACE, SHIFT, SHIFT_FILLED }

/** A key's geometry in pixels. */
data class CalcRect(val left: Float, val top: Float, val right: Float, val bottom: Float) {
    val width: Float get() = right - left
    val height: Float get() = bottom - top
    val centerX: Float get() = (left + right) / 2f
    val centerY: Float get() = (top + bottom) / 2f

    fun contains(x: Float, y: Float): Boolean =
        x >= left && x <= right && y >= top && y <= bottom
}

/**
 * Panel geometry in pixels, derived once per layout pass by the view from its
 * [app.sanskript.keyboardview measurement][KeyboardStackGeometry]. All rects derive from
 * it deterministically so hit testing and drawing can never drift (CR-0004 lesson).
 */
data class CalculatorGeometry(
    val contentStart: Float,
    val contentWidth: Float,
    val displayTop: Float,
    val displayHeight: Float,
    val keypadTop: Float,
    val keypadBottom: Float,
    val gap: Float,
    val minimumTouchTarget: Float = 48f
) {
    companion object {
        const val COLS = 8
        const val ROWS = 4

        /** Grid slot (row, col) → key; EQUALS spans rows 2–3 in the last column. */
        private val PLACEMENTS: List<Triple<CalcKeyId, Int, Int>> = listOf(
            // Row 1
            Triple(CalcKeyId.PAREN_OPEN, 0, 0),
            Triple(CalcKeyId.PLUS_MINUS, 0, 1),
            Triple(CalcKeyId.D7, 0, 2),
            Triple(CalcKeyId.D8, 0, 3),
            Triple(CalcKeyId.D9, 0, 4),
            Triple(CalcKeyId.PAREN_CLOSE, 0, 5),
            Triple(CalcKeyId.BACKSPACE, 0, 6),
            Triple(CalcKeyId.CLEAR, 0, 7),
            // Row 2
            Triple(CalcKeyId.MINUS, 1, 0),
            Triple(CalcKeyId.CARET, 1, 1),
            Triple(CalcKeyId.D4, 1, 2),
            Triple(CalcKeyId.D5, 1, 3),
            Triple(CalcKeyId.D6, 1, 4),
            Triple(CalcKeyId.TIMES, 1, 5),
            Triple(CalcKeyId.ANS, 1, 6),
            Triple(CalcKeyId.ENTER, 1, 7),
            // Row 3
            Triple(CalcKeyId.PLUS, 2, 0),
            Triple(CalcKeyId.SQRT, 2, 1),
            Triple(CalcKeyId.D1, 2, 2),
            Triple(CalcKeyId.D2, 2, 3),
            Triple(CalcKeyId.D3, 2, 4),
            Triple(CalcKeyId.DIVIDE, 2, 5),
            Triple(CalcKeyId.PERCENT, 2, 6),
            Triple(CalcKeyId.EQUALS, 2, 7),
            // Row 4 (EQUALS continues — handled in rect math below)
            Triple(CalcKeyId.SHIFT, 3, 0),
            Triple(CalcKeyId.FN, 3, 1),
            Triple(CalcKeyId.D0, 3, 2),
            Triple(CalcKeyId.DOUBLE_ZERO, 3, 3),
            Triple(CalcKeyId.DOT, 3, 4),
            Triple(CalcKeyId.SD, 3, 5),
            Triple(CalcKeyId.RAND, 3, 6)
        )

        private const val EQUALS_ROW_SPAN = 2
        private const val EQUALS_COL = 7
    }

    /**
     * Numpad key width: the grid spends 9 key units — 2 flank columns × 1.5 units on the
     * left plus 6 standard columns — and 8 gaps (7 between the 8 columns, plus the two
     * half-gaps folded into the flank widths below). The wider left flank makes the left
     * zone exactly as wide as the right zone (3w + 3g each), so the 3-wide numpad block
     * sits EXACTLY on the content axis — the owner's bimanual "equidistant from both
     * thumbs" contract (CR-0005, docs/18 §12.0).
     */
    val numpadKeyWidth: Float = (contentWidth - (COLS * gap)) / 9f

    /**
     * Left-flank key width: 1.5× the numpad key plus half a gap, which is exactly what
     * makes the 2-column left zone as wide as the 3-column right zone (3w + 3g each),
     * centering the numpad on the content axis (CR-0005, docs/18 §12.0).
     */
    val flankKeyWidth: Float = 1.5f * numpadKeyWidth + 0.5f * gap

    val keyHeight: Float = (keypadBottom - keypadTop - (ROWS - 1) * gap) / ROWS

    /** Column widths: cols 0–1 are the left flank (1.5×), the rest are standard. */
    private fun colWidth(col: Int): Float = if (col <= 1) flankKeyWidth else numpadKeyWidth

    /** Cumulative column left edges, derived once so hit testing and drawing agree. */
    private val columnLefts: List<Float> = buildList {
        var x = contentStart
        for (col in 0 until COLS) {
            add(x)
            x += colWidth(col) + gap
        }
    }

    /** Rects for every placed key, resolved for the current ⇧ state. */
    fun keyRects(shiftLatched: Boolean): Map<CalcKeyId, CalcRect> = buildMap {
        for ((id, row, col) in PLACEMENTS) {
            put(id, rectAt(row, col, rowSpan = if (id == CalcKeyId.EQUALS) EQUALS_ROW_SPAN else 1))
        }
        if (shiftLatched) {
            // Secondary flank keys draw in their slot's rect.
            for ((id, _, _) in PLACEMENTS) {
                val swap = id.shiftSwap ?: continue
                val placement = PLACEMENTS.first { it.first == id }
                put(swap, rectAt(placement.second, placement.third))
            }
        }
    }

    private fun rectAt(row: Int, col: Int, rowSpan: Int = 1): CalcRect {
        val left = columnLefts[col]
        val top = keypadTop + row * (keyHeight + gap)
        val bottom = top + rowSpan * keyHeight + (rowSpan - 1) * gap
        return CalcRect(left, top, left + colWidth(col), bottom)
    }

    /** Hit test over the keypad; taps expand half a gap into the spacing (48dp-class target). */
    fun keyAt(x: Float, y: Float, shiftLatched: Boolean): CalcKeyId? {
        val rects = keyRects(shiftLatched)
        // Exact test first so the tall = and pressed visuals stay precise.
        for ((id, rect) in rects) {
            if (rect.contains(x, y)) return id
        }
        // Expanded test (half-gap border), nearest center wins.
        var best: CalcKeyId? = null
        var bestDistance = Float.MAX_VALUE
        for ((id, rect) in rects) {
            val dx = maxOf(rect.left - x, 0f, x - rect.right)
            val dy = maxOf(rect.top - y, 0f, y - rect.bottom)
            val distance = dx * dx + dy * dy
                        // Radius gap/√2 covers every point of the gap lattice (worst case: a gap
            // corner is half a gap from two rects on each axis).
            if (distance <= (gap * gap) / 2f && distance < bestDistance) {
                best = id
                bestDistance = distance
            }
        }
        return best
    }

    // -- display block ----------------------------------------------------

    fun displayRect(): CalcRect = CalcRect(contentStart, displayTop, contentStart + contentWidth, displayTop + displayHeight)

    /** Display-block chips, left-aligned in order; only visible ones are laid out. */
    enum class CalcChip { CLOSE, ANGLE, MEMORY, RADIX }

    /**
     * Chip row inside the display: ✕ · DEG/RAD · M (memory set) · base (radix ≠ DEC).
     * Chip height is half the display height; widths follow each chip's label class.
     */
    fun displayChips(memoryVisible: Boolean, radixVisible: Boolean): Map<CalcChip, CalcRect> {
        val display = displayRect()
        val chipHeight = display.height * 0.5f
        val top = display.centerY - chipHeight / 2f
        val pad = display.height * 0.22f
        val chips = mutableListOf(CalcChip.CLOSE, CalcChip.ANGLE)
        if (memoryVisible) chips.add(CalcChip.MEMORY)
        if (radixVisible) chips.add(CalcChip.RADIX)
        return buildMap {
            var left = display.left + pad
            for (chip in chips) {
                val width = chipHeight * when (chip) {
                    CalcChip.CLOSE -> 1f
                    CalcChip.ANGLE -> 2.3f
                    CalcChip.MEMORY -> 1.5f
                    CalcChip.RADIX -> 2.3f
                }
                put(chip, CalcRect(left, top, left + width, top + chipHeight))
                left += width + gap
            }
        }
    }

    // -- fn drawer ---------------------------------------------------------

    val tabRowHeight: Float get() = maxOf(keyHeight * 0.62f, minimumTouchTarget)

    private val drawerTabWidth: Float
        get() = maxOf(minimumTouchTarget, (contentWidth - 5 * drawerTabGap) / 6f)

    /** Compact spacing keeps six 48dp-class tabs visible on a narrow phone. */
    private val drawerTabGap: Float get() = minOf(gap, 3f)

    /** Tab chips for the horizontally scrollable drawer strip. */
    fun drawerTabRects(scrollPx: Float = 0f): Map<CalcDrawerPage, CalcRect> {
        val pages = CalcDrawerPage.entries
        val top = keypadTop
        return buildMap {
            pages.forEachIndexed { index, page ->
                val left = contentStart + index * (drawerTabWidth + drawerTabGap) - scrollPx
                put(page, CalcRect(left, top, left + drawerTabWidth, top + tabRowHeight))
            }
        }
    }

    fun maxDrawerTabScroll(): Float = maxOf(
        0f,
        CalcDrawerPage.entries.size * (drawerTabWidth + drawerTabGap) - drawerTabGap - contentWidth
    )

    /** Scrolls just enough to bring [page] into view, then clamps at either end. */
    fun revealDrawerTab(page: CalcDrawerPage, scrollPx: Float): Float {
        val index = CalcDrawerPage.entries.indexOf(page)
        if (index < 0) return scrollPx.coerceIn(0f, maxDrawerTabScroll())
        val left = index * (drawerTabWidth + drawerTabGap)
        val right = left + drawerTabWidth
        val next = when {
            left < scrollPx -> left
            right > scrollPx + contentWidth -> right - contentWidth
            else -> scrollPx
        }
        return next.coerceIn(0f, maxDrawerTabScroll())
    }

    /** Content area under the tab row available to page grids. */
    fun drawerContentTop(): Float = keypadTop + tabRowHeight + gap

    /**
     * Grid cells for a drawer page: 6 columns of token keys; [CalcDrawerItem.Info] items
     * span a full row. Returns cells in row order with their rects (already offset by
     * [scrollPx]); the caller clips to the drawer content area.
     */
    fun drawerGridRects(
        items: List<CalcDrawerItem>,
        scrollPx: Float,
        fullWidthRows: Boolean = false
    ): List<Pair<CalcDrawerItem, CalcRect>> {
        val cols = 6
        val cellWidth = (contentWidth - (cols - 1) * gap) / cols
        val cellHeight = keyHeight * 0.72f
        val cells = mutableListOf<Pair<CalcDrawerItem, CalcRect>>()
        var x = 0
        var y = drawerContentTop() - scrollPx
        for (item in items) {
            if (fullWidthRows && item !is CalcDrawerItem.Info) {
                // History tape rows: full width so expressions stay readable.
                cells.add(item to CalcRect(contentStart, y, contentStart + contentWidth, y + cellHeight * 0.8f))
                y += cellHeight * 0.8f + gap
                x = 0
                continue
            }
            if (item is CalcDrawerItem.Info) {
                cells.add(item to CalcRect(contentStart, y, contentStart + contentWidth, y + cellHeight * 0.8f))
                y += cellHeight * 0.8f + gap
                x = 0
                continue
            }
            val left = contentStart + x * (cellWidth + gap)
            cells.add(item to CalcRect(left, y, left + cellWidth, y + cellHeight))
            x++
            if (x == cols) {
                x = 0
                y += cellHeight + gap
            }
        }
        return cells
    }

    /** Total drawer content height for scroll clamping (px). */
    fun drawerContentHeight(items: List<CalcDrawerItem>): Float {
        val last = drawerGridRects(items, scrollPx = 0f).lastOrNull() ?: return 0f
        return (last.second.bottom + gap) - drawerContentTop()
    }

    /** Max scroll offset (px); 0 when everything fits. */
    fun maxScroll(items: List<CalcDrawerItem>): Float =
        maxOf(0f, drawerContentHeight(items) - (keypadBottom - drawerContentTop()))
}

/** What a touch is currently pressing on the calculator panel. */
sealed interface CalculatorPressTarget {
    /** Keypad key slot (resolved through ⇧ at dispatch time). */
    data class Key(val slot: CalcKeyId) : CalculatorPressTarget

    /** fn drawer tab chip (switch page; tap again closes). */
    data class Tab(val page: CalcDrawerPage) : CalculatorPressTarget

    /** fn drawer cell. */
    data class DrawerItem(val page: CalcDrawerPage, val item: CalcDrawerItem) : CalculatorPressTarget

    /** Display-block chip. */
    data class Chip(val chip: CalculatorGeometry.CalcChip) : CalculatorPressTarget
}
