package app.sanskript.keyboardview

/**
 * Home tools row. Seven slots keep the AI mark in the center.
 * Menu, clipboard, and the microphone are fixed. The other three are the
 * actions people open most often on a phone keyboard: translate, calculator, and search.
 * [EMOJI] and [GIF] are catalog alternates for the flexible slots, not on the default row.
 */
enum class ToolbarTool {
    MENU,
    CLIPBOARD,
    TRANSLATE,
    AI,
    CALCULATOR,
    SEARCH,
    MIC,
    EMOJI,
    GIF
}

/**
 * Sizing rules for the tools row. Icons track the measured row height instead of
 * a fixed dp cap, so they fill the toolbar the same way on every screen size.
 */
object ToolbarMetrics {
    /** Standard glyph box as a fraction of the R1 row height. */
    const val GLYPH_HEIGHT_RATIO: Float = 0.80f

    /** Standard glyph box as a fraction of the slot width; keeps neighbors apart. */
    const val GLYPH_SLOT_RATIO: Float = 0.56f

    /** AI hero pill height as a fraction of the R1 row height. */
    const val HERO_HEIGHT_RATIO: Float = 0.88f

    /** AI hero pill height as a fraction of the slot width on narrow screens. */
    const val HERO_SLOT_RATIO: Float = 0.70f

    /** Lens-star glyph box as a fraction of the AI hero pill height. */
    const val HERO_GLYPH_RATIO: Float = 0.82f

    /** Extra ink scale inside the glyph box, so marks fill 10% more of their box. */
    const val INK_GAIN: Float = 1.10f

    /**
     * Glyph box in pixels for the six standard slots.
     *
     * @param rowHeightPx Measured R1 row height in pixels.
     * @param slotWidthPx Width of one of the seven slots in pixels.
     */
    fun glyphPx(rowHeightPx: Float, slotWidthPx: Float): Float =
        minOf(rowHeightPx * GLYPH_HEIGHT_RATIO, slotWidthPx * GLYPH_SLOT_RATIO)

    /**
     * AI hero pill height in pixels for the center slot. The lens-star glyph is
     * inset inside this pill by [HERO_GLYPH_RATIO].
     *
     * @param rowHeightPx Measured R1 row height in pixels.
     * @param slotWidthPx Width of one of the seven slots in pixels.
     */
    fun heroPx(rowHeightPx: Float, slotWidthPx: Float): Float =
        minOf(rowHeightPx * HERO_HEIGHT_RATIO, slotWidthPx * HERO_SLOT_RATIO)
}

/** Default tools-row order. AI is the middle slot of an odd count. */
object DefaultToolbar {
    const val SLOT_COUNT: Int = 7

    val slots: List<ToolbarTool> = listOf(
        ToolbarTool.MENU,
        ToolbarTool.CLIPBOARD,
        ToolbarTool.TRANSLATE,
        ToolbarTool.AI,
        ToolbarTool.CALCULATOR,
        ToolbarTool.SEARCH,
        ToolbarTool.MIC
    )

    init {
        require(slots.size == SLOT_COUNT) { "The tools row has seven slots" }
        require(slots.toSet().size == SLOT_COUNT) { "Each tool appears once on the tools row" }
        require(slots.first() == ToolbarTool.MENU) { "Menu stays at the far left" }
        require(slots[1] == ToolbarTool.CLIPBOARD) { "Clipboard stays in the second slot" }
        require(slots[SLOT_COUNT / 2] == ToolbarTool.AI) { "AI stays in the center slot" }
        require(slots.last() == ToolbarTool.MIC) { "The microphone stays at the far right" }
    }
}
