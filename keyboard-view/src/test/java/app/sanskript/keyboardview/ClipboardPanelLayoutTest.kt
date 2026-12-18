package app.sanskript.keyboardview

import app.sanskript.clipboard.ClipboardTab
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Geometry and hit-test tests for the two-column Clipboard panel layout
 * (owner spec: 2 columns, title max 2 lines, body max 4 lines).
 */
class ClipboardPanelLayoutTest {

    private val width = 360f
    private val height = 340f

    @Test
    fun ownerContractEnforcesTwoColumnsAndLineLimits() {
        assertEquals(2, ClipboardPanelLayout.COLUMN_COUNT)
        assertEquals(2, ClipboardPanelLayout.TITLE_MAX_LINES)
        assertEquals(4, ClipboardPanelLayout.BODY_MAX_LINES)
        assertTrue(ClipboardPanelLayout.CARD_HEIGHT >= 140f)
    }

    @Test
    fun cardWidthTilesTwoColumnsWithoutOverflow() {
        val cw = ClipboardPanelLayout.cardWidth(width)
        val total = ClipboardPanelLayout.GRID_H_PADDING * 2 +
            cw * 2 + ClipboardPanelLayout.COLUMN_GAP
        assertEquals(width, total, 0.01f)
        assertEquals(ClipboardPanelLayout.GRID_H_PADDING, ClipboardPanelLayout.cardLeft(width, 0), 0.01f)
        assertEquals(
            ClipboardPanelLayout.GRID_H_PADDING + cw + ClipboardPanelLayout.COLUMN_GAP,
            ClipboardPanelLayout.cardLeft(width, 1),
            0.01f
        )
        // Row 1 wraps back to column 0.
        assertEquals(ClipboardPanelLayout.cardLeft(width, 0), ClipboardPanelLayout.cardLeft(width, 2), 0.01f)
    }

    @Test
    fun cardIndexAtRoundTripsAcrossRowsAndColumns() {
        val cw = ClipboardPanelLayout.cardWidth(width)
        val regions = ClipboardPanelLayout.regions(height, searchMode = false, foldersVisible = false)
        assertEquals(0, ClipboardPanelLayout.rowCount(0))
        assertEquals(1, ClipboardPanelLayout.rowCount(1))
        assertEquals(1, ClipboardPanelLayout.rowCount(2))
        assertEquals(2, ClipboardPanelLayout.rowCount(3))

        for (index in 0 until 4) {
            val left = ClipboardPanelLayout.cardLeft(width, index)
            val top = ClipboardPanelLayout.cardTop(height, searchMode = false, foldersVisible = false, scrollDp = 0f, index = index)
            if (top + 10f < regions.listBottom) {
                assertEquals(
                    index,
                    ClipboardPanelLayout.cardIndexAt(
                        width, height, searchMode = false, foldersVisible = false,
                        scrollDp = 0f, cardCount = 4, x = left + cw / 2f, y = top + 10f
                    )
                )
            }
        }
    }

    @Test
    fun cardIndexAtRejectsCenterGapRowGapMarginsAndEmptyTrailingSlot() {
        val cw = ClipboardPanelLayout.cardWidth(width)
        val regions = ClipboardPanelLayout.regions(height, searchMode = false, foldersVisible = false)
        val top0 = regions.listTop + 10f
        // Left margin.
        assertEquals(-1, ClipboardPanelLayout.cardIndexAt(width, height, false, false, 0f, 3, 2f, top0))
        // Center gap between column 0 and column 1.
        val gapX = ClipboardPanelLayout.GRID_H_PADDING + cw + ClipboardPanelLayout.COLUMN_GAP / 2f
        assertEquals(-1, ClipboardPanelLayout.cardIndexAt(width, height, false, false, 0f, 3, gapX, top0))
        // Inter-row gap.
        val rowGapY = regions.listTop + ClipboardPanelLayout.CARD_HEIGHT + ClipboardPanelLayout.CARD_GAP / 2f
        assertEquals(-1, ClipboardPanelLayout.cardIndexAt(width, height, false, false, 0f, 4, 20f, rowGapY))
        // Empty slot on odd last row (index 3 when cardCount == 3).
        val scroll = ClipboardPanelLayout.maxScroll(height, false, false, 3)
        val row1LeftCol1 = ClipboardPanelLayout.cardLeft(width, 3) + cw / 2f
        val row1Top = ClipboardPanelLayout.cardTop(height, false, false, scroll, 3) + 10f
        assertEquals(-1, ClipboardPanelLayout.cardIndexAt(width, height, false, false, scroll, 3, row1LeftCol1, row1Top))
    }

    @Test
    fun cardActionAtSeparatesBodyPinAndDelete() {
        val cw = ClipboardPanelLayout.cardWidth(width)
        val left = ClipboardPanelLayout.cardLeft(width, 1)
        val top = 100f
        assertEquals(
            ClipboardPanelLayout.CardAction.BODY,
            ClipboardPanelLayout.cardActionAt(left, top, cw, left + cw / 2f, top + 30f)
        )
        assertEquals(
            ClipboardPanelLayout.CardAction.BODY,
            ClipboardPanelLayout.cardActionAt(left, top, cw, left + 10f, top + ClipboardPanelLayout.CARD_HEIGHT - 10f)
        )
        assertEquals(
            ClipboardPanelLayout.CardAction.PIN,
            ClipboardPanelLayout.cardActionAt(
                left, top, cw,
                left + cw - ClipboardPanelLayout.CARD_ACTION_SIZE * 1.5f,
                top + ClipboardPanelLayout.CARD_HEIGHT - 10f
            )
        )
        assertEquals(
            ClipboardPanelLayout.CardAction.DELETE,
            ClipboardPanelLayout.cardActionAt(
                left, top, cw,
                left + cw - ClipboardPanelLayout.CARD_ACTION_SIZE * 0.5f,
                top + ClipboardPanelLayout.CARD_HEIGHT - 10f
            )
        )
        assertNull(ClipboardPanelLayout.cardActionAt(left, top, cw, left - 2f, top + 10f))
        assertNull(ClipboardPanelLayout.cardActionAt(left, top, cw, left + 10f, top + ClipboardPanelLayout.CARD_HEIGHT + 1f))
    }

    @Test
    fun maxScrollUsesRowCountNotCardCount() {
        assertEquals(0f, ClipboardPanelLayout.maxScroll(height, false, false, 0), 0.001f)
        assertEquals(0f, ClipboardPanelLayout.maxScroll(height, false, false, 1), 0.001f)
        assertEquals(0f, ClipboardPanelLayout.maxScroll(height, false, false, 2), 0.001f)
        assertEquals(
            ClipboardPanelLayout.maxScroll(height, false, false, 3),
            ClipboardPanelLayout.maxScroll(height, false, false, 4),
            0.001f
        )
        assertTrue(ClipboardPanelLayout.maxScroll(height, false, false, 6) > 0f)
    }

    @Test
    fun headerTabsAndSearchKeyboardHitTestsWork() {
        assertEquals(ClipboardPanelLayout.HeaderHit.Close, ClipboardPanelLayout.headerHitAt(width, 10f, 10f))
        assertEquals(ClipboardPanelLayout.HeaderHit.SearchPill, ClipboardPanelLayout.headerHitAt(width, width - 10f, 10f))
        assertEquals(
            ClipboardPanelLayout.HeaderHit.Clear,
            ClipboardPanelLayout.headerHitAt(width, width - ClipboardPanelLayout.SEARCH_PILL_WIDTH - 10f, 10f)
        )
        assertEquals(ClipboardTab.RECENT, ClipboardPanelLayout.tabAt(width, 10f, 50f))
        assertEquals(ClipboardTab.PINS, ClipboardPanelLayout.tabAt(width, width / 2f, 50f))
        assertEquals(ClipboardTab.FOLDERS, ClipboardPanelLayout.tabAt(width, width - 10f, 50f))
    }

    @Test
    fun wrapTextRespectsTitleMaxTwoLinesAndBodyMaxFourLines() {
        val measure: (String) -> Float = { it.length.toFloat() }
        val titleLines = ClipboardPanelLayout.wrapText(
            text = "Quarterly budget planning summary for Engineering team",
            maxWidth = 14f,
            maxLines = ClipboardPanelLayout.TITLE_MAX_LINES,
            firstLineMaxWidth = 10f,
            measureWidth = measure
        )
        assertEquals(2, titleLines.size)
        assertTrue(titleLines[0].length <= 10)
        assertTrue(titleLines[1].length <= 14)
        assertTrue(titleLines[1].endsWith("…"))

        val bodyLines = ClipboardPanelLayout.wrapText(
            text = "one two three four five six seven eight nine ten eleven twelve thirteen",
            maxWidth = 16f,
            maxLines = ClipboardPanelLayout.BODY_MAX_LINES,
            measureWidth = measure
        )
        assertEquals(4, bodyLines.size)
        assertTrue(bodyLines.all { it.length <= 16 })
        assertTrue(bodyLines.last().endsWith("…"))

        // Single unbroken URL wraps across up to 4 lines instead of truncating on line 1.
        val urlLines = ClipboardPanelLayout.wrapText(
            text = "https://example.com/very/long/clipboard/url/that/wraps/across/multiple/lines/cleanly",
            maxWidth = 18f,
            maxLines = ClipboardPanelLayout.BODY_MAX_LINES,
            measureWidth = measure
        )
        assertEquals(4, urlLines.size)
        assertTrue(urlLines.all { it.length <= 18 })
        assertTrue(urlLines.last().endsWith("…"))
    }

    @Test
    fun wrapMemoCachesHitsAndEvictsLeastRecentlyUsed() {
        val memo = ClipboardPanelLayout.WrapMemo(maxEntries = 2)
        val measure: (String) -> Float = { it.length.toFloat() }

        // Same argument tuple returns the identical cached list instance.
        val wrapped = memo.getOrWrap("alpha beta gamma", 10f, 2, 10f, measure)
        assertSame(wrapped, memo.getOrWrap("alpha beta gamma", 10f, 2, 10f, measure))

        // Eviction pressure: refreshing the first entry keeps it, evicting the second.
        memo.getOrWrap("one two three", 10f, 2, 10f, measure)
        memo.getOrWrap("alpha beta gamma", 10f, 2, 10f, measure)
        memo.getOrWrap("four five six", 10f, 2, 10f, measure)
        assertEquals(
            ClipboardPanelLayout.wrapText("alpha beta gamma", 10f, 2, 10f, measure),
            memo.getOrWrap("alpha beta gamma", 10f, 2, 10f, measure)
        )
        assertEquals(
            ClipboardPanelLayout.wrapText("four five six", 10f, 2, 10f, measure),
            memo.getOrWrap("four five six", 10f, 2, 10f, measure)
        )
        // "one two three" was evicted; a fresh call recomputes the same result.
        assertEquals(
            ClipboardPanelLayout.wrapText("one two three", 10f, 2, 10f, measure),
            memo.getOrWrap("one two three", 10f, 2, 10f, measure)
        )

        // Distinct widths/limits are distinct keys, never cross-contaminated.
        val title = memo.getOrWrap("pinned card text", 100f, 2, 80f, measure)
        val body = memo.getOrWrap("pinned card text", 100f, 4, 100f, measure)
        assertEquals(ClipboardPanelLayout.wrapText("pinned card text", 100f, 2, 80f, measure), title)
        assertEquals(ClipboardPanelLayout.wrapText("pinned card text", 100f, 4, 100f, measure), body)
    }
}
