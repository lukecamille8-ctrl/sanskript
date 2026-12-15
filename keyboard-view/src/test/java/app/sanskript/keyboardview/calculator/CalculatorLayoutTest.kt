package app.sanskript.keyboardview.calculator

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Bimanual layout invariants for the calculator panel (CR-0005, docs/18 §12.0).
 *
 * The owner's UX contract, encoded as geometry assertions at densities from a
 * small phone (320dp) to a tablet (1280dp), density 1 so dp == px:
 *  - a shared center 3-wide numpad block centered on the content axis;
 *  - mirrored left/right pairs on the same row (( ), − ×, + ÷);
 *  - a right-hand action zone (⌫ C ↵ =) always right of the numpad;
 *  - tall `=` spanning rows 3–4;
 *  - no overlapping keys anywhere.
 */
class CalculatorLayoutTest {

    /** Panel geometry for a given content width, matching the view's metrics at density 1. */
    private fun geometry(contentWidthDp: Int): CalculatorGeometry {
        val contentWidth = contentWidthDp.toFloat()
        val gap = 5f // KeyboardView.CALC_KEYPAD_GAP_DP
        val padding = 8f // KeyboardView.CALC_PADDING_DP
        val displayHeight = 54f // KeyboardView.CALC_DISPLAY_HEIGHT_DP
        val minKeypad = 210f // KeyboardView.CALC_MIN_KEYPAD_HEIGHT_DP
        val contentStart = padding
        val keypadTop = padding + displayHeight + gap * 2f
        val keypadBottom = keypadTop + maxOf(minKeypad, contentWidth * 0.42f)
        return CalculatorGeometry(
            contentStart = contentStart,
            contentWidth = contentWidth,
            displayTop = padding,
            displayHeight = displayHeight,
            keypadTop = keypadTop,
            keypadBottom = keypadBottom,
            gap = gap
        )
    }

    private val widths = listOf(320, 360, 411, 600, 768, 1024, 1280)

    private val centerNumpad = listOf(
        CalcKeyId.D7, CalcKeyId.D8, CalcKeyId.D9,
        CalcKeyId.D4, CalcKeyId.D5, CalcKeyId.D6,
        CalcKeyId.D1, CalcKeyId.D2, CalcKeyId.D3,
        CalcKeyId.D0, CalcKeyId.DOUBLE_ZERO, CalcKeyId.DOT
    )

    private val leftFlank = listOf(
        CalcKeyId.PAREN_OPEN, CalcKeyId.PLUS_MINUS,
        CalcKeyId.MINUS, CalcKeyId.CARET,
        CalcKeyId.PLUS, CalcKeyId.SQRT,
        CalcKeyId.SHIFT, CalcKeyId.FN
    )

    private val rightZone = listOf(
        CalcKeyId.PAREN_CLOSE, CalcKeyId.BACKSPACE, CalcKeyId.CLEAR,
        CalcKeyId.TIMES, CalcKeyId.ANS, CalcKeyId.ENTER,
        CalcKeyId.DIVIDE, CalcKeyId.PERCENT, CalcKeyId.EQUALS,
        CalcKeyId.SD, CalcKeyId.RAND
    )

    @Test
    fun `all 31 keys are placed and unique`() {
        for (width in widths) {
            val rects = geometry(width).keyRects(shiftLatched = false)
            assertEquals("width $width", 31, rects.size)
            assertEquals("width $width", 31, rects.keys.toSet().size)
        }
    }

    @Test
    fun `every key sits inside the content area`() {
        for (width in widths) {
            val g = geometry(width)
            for ((id, rect) in g.keyRects(false)) {
                assertTrue(
                    "$id at width $width overflows left/right",
                    rect.left >= g.contentStart - 0.01f && rect.right <= g.contentStart + g.contentWidth + 0.01f
                )
                assertTrue("$id at width $width overflows vertically", rect.top >= g.keypadTop - 0.01f && rect.bottom <= g.keypadBottom + 0.01f)
            }
        }
    }

    @Test
    fun `no two keys overlap at any width`() {
        for (width in widths) {
            val rects = geometry(width).keyRects(false).values.toList()
            for (i in rects.indices) {
                for (j in i + 1 until rects.size) {
                    val a = rects[i]
                    val b = rects[j]
                    val overlaps = a.left < b.right - 0.01f && b.left < a.right - 0.01f &&
                        a.top < b.bottom - 0.01f && b.top < a.bottom - 0.01f
                    assertTrue("keys $i and $j overlap at width $width", !overlaps)
                }
            }
        }
    }

    @Test
    fun `numpad block is exactly centered on the content axis`() {
        for (width in widths) {
            val g = geometry(width)
            val rects = g.keyRects(false)
            val left = centerNumpad.minOf { rects.getValue(it).left }
            val right = centerNumpad.maxOf { rects.getValue(it).right }
            val blockCenter = (left + right) / 2f
            val contentCenter = g.contentStart + g.contentWidth / 2f
            assertEquals(
                "numpad center off-axis at width $width",
                contentCenter, blockCenter, 0.01f
            )
            // Equidistant from both thumbs: identical margins on each side.
            assertEquals(
                "numpad margins differ at width $width",
                left - g.contentStart,
                g.contentStart + g.contentWidth - right,
                0.01f
            )
            // Mechanism: the left flank's two columns are 1.5× + half-gap wide so its
            // zone width (3w + 3g) matches the right zone's three columns exactly.
            assertEquals(g.flankKeyWidth, 1.5f * g.numpadKeyWidth + 0.5f * g.gap, 0.001f)
        }
    }

    @Test
    fun `mirrored operator pairs share rows across the numpad`() {
        val g = geometry(411)
        val rects = g.keyRects(false)
        fun row(id: CalcKeyId): Int = rects.getValue(id).top.toInt()
        fun isLeft(id: CalcKeyId) = rects.getValue(id).right < rects.getValue(CalcKeyId.D5).left
        fun isRight(id: CalcKeyId) = rects.getValue(id).left > rects.getValue(CalcKeyId.D5).right

        val pairs = listOf(
            CalcKeyId.PAREN_OPEN to CalcKeyId.PAREN_CLOSE,
            CalcKeyId.MINUS to CalcKeyId.TIMES,
            CalcKeyId.PLUS to CalcKeyId.DIVIDE
        )
        for ((left, right) in pairs) {
            assertEquals("$left/$right rows differ", row(left), row(right))
            assertTrue("$left must sit left of the numpad", isLeft(left))
            assertTrue("$right must sit right of the numpad", isRight(right))
        }
    }

    @Test
    fun `left flank stays left and right zone stays right of the numpad`() {
        for (width in widths) {
            val g = geometry(width)
            val rects = g.keyRects(false)
            val numpadLeft = centerNumpad.minOf { rects.getValue(it).left }
            val numpadRight = centerNumpad.maxOf { rects.getValue(it).right }
            for (id in leftFlank) {
                assertTrue("$id must be left of the numpad at width $width", rects.getValue(id).right <= numpadLeft + 0.01f)
            }
            for (id in rightZone) {
                assertTrue("$id must be right of the numpad at width $width", rects.getValue(id).left >= numpadRight - 0.01f)
            }
        }
    }

    @Test
    fun `action cluster sits in the right zone with tall equals spanning rows 3 and 4`() {
        val g = geometry(411)
        val rects = g.keyRects(false)
        val equalsRect = rects.getValue(CalcKeyId.EQUALS)
        val d1 = rects.getValue(CalcKeyId.D1)
        val dot = rects.getValue(CalcKeyId.DOT)
        assertEquals(
            "= must span rows 3–4 (2 rows + 1 gap)",
            (dot.bottom - d1.top), equalsRect.height, 0.01f
        )
        assertEquals("= must reach the keypad bottom", g.keypadBottom, equalsRect.bottom, 0.01f)
        // Right zone order per column: backspace/clear above, enter/equals flanking rows.
        assertTrue(equalsRect.right <= g.contentStart + g.contentWidth + 0.01f)
        for (id in listOf(CalcKeyId.BACKSPACE, CalcKeyId.CLEAR, CalcKeyId.ENTER)) {
            assertTrue("$id must be right of the numpad", rects.getValue(id).left > rects.getValue(CalcKeyId.D6).right)
        }
    }

    @Test
    fun `shift-layer swaps draw inside their flank slots`() {
        val g = geometry(411)
        val base = g.keyRects(false)
        val shifted = g.keyRects(true)
        assertEquals("⇧ layer adds one rect per swappable slot", 37, shifted.size)
        for ((slot, swap) in mapOf(
            CalcKeyId.PAREN_OPEN to CalcKeyId.SQUARE,
            CalcKeyId.PLUS_MINUS to CalcKeyId.RECIPROCAL,
            CalcKeyId.MINUS to CalcKeyId.CUBE,
            CalcKeyId.CARET to CalcKeyId.YROOT,
            CalcKeyId.PLUS to CalcKeyId.CBRT,
            CalcKeyId.SQRT to CalcKeyId.ABS
        )) {
            assertEquals(swap, slot.resolve(true))
            assertEquals("swap must reuse its slot's rect", base.getValue(slot), shifted.getValue(swap))
        }
        // Numpad unchanged in the ⇧ layer.
        assertEquals(base.getValue(CalcKeyId.D5), shifted.getValue(CalcKeyId.D5))
    }

    @Test
    fun `keyAt resolves exact centers and half-gap taps`() {
        val g = geometry(411)
        val rects = g.keyRects(false)
        for ((id, rect) in rects) {
            assertEquals("$id center", id, g.keyAt(rect.centerX, rect.centerY, false))
        }
        // A tap in the gap between 5 and 6 lands on one of them (nearest-center rule).
        val d5 = rects.getValue(CalcKeyId.D5)
        val d6 = rects.getValue(CalcKeyId.D6)
        val betweenX = (d5.right + d6.left) / 2f
        val hit = g.keyAt(betweenX, d5.centerY, false)
        assertTrue("gap tap must resolve, got $hit", hit == CalcKeyId.D5 || hit == CalcKeyId.D6)
        // Far outside the keypad there is nothing to hit.
        assertNull(g.keyAt(-1000f, -1000f, false))
    }

    @Test
    fun `key sizes meet the 48dp-class target for letter-free controls`() {
        for (width in widths) {
            val g = geometry(width)
            val minDimension = minOf(g.numpadKeyWidth, g.keyHeight)
            // The 8-column grid shares space with the numpad; small phones may dip
            // under 48dp per key but the row height (thumb target) must hold.
            assertTrue(
                "key height ${g.keyHeight} under 48dp at width $width",
                g.keyHeight >= 48f
            )
            assertTrue(minDimension > 0f)
        }
    }

    @Test
    fun `display chips stay inside the display block`() {
        for (width in widths) {
            val g = geometry(width)
            val display = g.displayRect()
            for ((chip, rect) in g.displayChips(memoryVisible = true, radixVisible = true)) {
                assertTrue("$chip overflows the display at width $width", rect.right <= display.right + 0.01f)
                assertTrue(rect.top >= display.top && rect.bottom <= display.bottom)
            }
        }
    }

    @Test
    fun `drawer tabs cover every page without overlap`() {
        val g = geometry(411)
        val tabs = g.drawerTabRects()
        assertEquals(CalcDrawerPage.entries.size, tabs.size)
        val ordered = tabs.entries.sortedBy { it.value.left }
        for (i in 0 until ordered.size - 1) {
            assertTrue(
                "tabs ${ordered[i].key} and ${ordered[i + 1].key} overlap",
                ordered[i].value.right <= ordered[i + 1].value.left + 0.01f
            )
        }
    }

    @Test
    fun `drawer keeps six accessible tabs visible and reveals later pages`() {
        for (width in widths) {
            val g = geometry(width)
            val tabs = g.drawerTabRects()
            val initiallyVisible = tabs.values.count {
                it.left >= g.contentStart - 0.01f && it.right <= g.contentStart + g.contentWidth + 0.01f
            }
            assertTrue("tab targets must remain at least 48dp at width $width", tabs.getValue(CalcDrawerPage.TRIG).width >= 48f)
            if (width == 320) assertTrue("six tabs should show at 320dp", initiallyVisible >= 6)
            val endScroll = g.revealDrawerTab(CalcDrawerPage.HISTORY, 0f)
            assertTrue("history tab should require scrolling", endScroll > 0f)
            assertEquals(g.maxDrawerTabScroll(), g.revealDrawerTab(CalcDrawerPage.HISTORY, endScroll), 0.01f)
            val last = g.drawerTabRects(endScroll).getValue(CalcDrawerPage.HISTORY)
            assertTrue("history tab must be revealed", last.right <= g.contentStart + g.contentWidth + 0.01f)
            assertTrue("history tab must not be clipped on its left", last.left >= g.contentStart - 0.01f)
        }
    }

    @Test
    fun `history rows span the full content width when full width rows are on`() {
        val g = geometry(411)
        val items = listOf(
            CalcDrawerItem.HistoryEntry(0, "2+2 = 4"),
            CalcDrawerItem.HistoryEntry(1, "3×3 = 9"),
            CalcDrawerItem.Info("tst")
        )
        val cells = g.drawerGridRects(items, scrollPx = 0f, fullWidthRows = true)
        for ((item, rect) in cells) {
            if (item is CalcDrawerItem.HistoryEntry) {
                assertEquals(g.contentStart, rect.left, 0.01f)
                assertEquals(g.contentStart + g.contentWidth, rect.right, 0.01f)
            }
        }
        // Scroll math: clamped max never goes negative and grows with content.
        assertTrue(g.maxScroll(items) >= 0f)
    }

    @Test
    fun `drawer grid wraps six columns and info rows break the line`() {
        val g = geometry(411)
        val items = (1..7).map { CalcDrawerItem.Token("t$it", "t$it(") } + CalcDrawerItem.Info("note")
        val cells = g.drawerGridRects(items, scrollPx = 0f)
        assertEquals(8, cells.size)
        val firstRow = cells.take(6)
        val sameTop = firstRow.all { it.second.top == firstRow[0].second.top }
        assertTrue("first 6 cells must share a row", sameTop)
        val info = cells.last()
        assertEquals(g.contentStart, info.second.left, 0.01f)
        assertTrue(info.second.top > firstRow[0].second.bottom)
    }

    @Test
    fun `hit targets cover the whole keypad - no dead zones in the grid`() {
        for (width in widths) {
            val g = geometry(width)
            val rects = g.keyRects(false)
            // Sample the keypad on a coarse grid; every sampled point must resolve.
            val step = 6f
            var y = g.keypadTop
            while (y <= g.keypadBottom) {
                var x = g.contentStart
                while (x <= g.contentStart + g.contentWidth) {
                    val hit = g.keyAt(x, y, false)
                    assertNotNull("dead zone at ($x, $y) width $width", hit)
                    x += step
                }
                y += step
            }
        }
    }
}
