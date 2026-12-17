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
 * Sizing rules for the tools row, proportioned to the owner's reference keyboard
 * (CR-0002, refined CR-0004): one uniform Material Symbols Rounded family — seven evenly
 * distributed glyphs whose 24-unit box reads at ~72% of the row height (~26dp at
 * the 40dp R1 token) with matched optical weight via per-glyph gains; the
 * microphone is the only chip (round warm-white, 82% of the row, slightly larger than
 * reference). The AI sparkle dropped its permanent accent badge (owner brief §2D,
 * D-56); accent is reserved for active/pressed/processing states. Icons track the
 * measured row height instead of a fixed dp cap, so they fill the toolbar the same
 * way on every screen size.
 */
object ToolbarMetrics {
    /** Standard glyph box as a fraction of the R1 row height. */
    const val GLYPH_HEIGHT_RATIO: Float = 0.80f

    /** Standard glyph box as a fraction of the slot width; keeps neighbors apart. */
    const val GLYPH_SLOT_RATIO: Float = 0.64f

    /** Menu glyph box (owner request CR-0012: bigger) as a fraction of row height. */
    const val MENU_HEIGHT_RATIO: Float = 0.86f

    /** Menu glyph box as a fraction of the slot width on narrow screens. */
    const val MENU_SLOT_RATIO: Float = 0.68f

    /** AI hero pill height as a fraction of the R1 row height. */
    const val HERO_HEIGHT_RATIO: Float = 0.84f

    /** AI hero pill height as a fraction of the slot width on narrow screens. */
    const val HERO_SLOT_RATIO: Float = 0.72f

    /** Lens-star glyph box as a fraction of the AI hero pill height. */
    const val HERO_GLYPH_RATIO: Float = 0.55f

    /** Microphone chip height as a fraction of the R1 row height (owner-requested increase). */
    const val MIC_HEIGHT_RATIO: Float = 0.90f

    /** Microphone chip height as a fraction of the slot width on narrow screens. */
    const val MIC_SLOT_RATIO: Float = 0.70f

    /** Microphone glyph box as a fraction of the mic chip height. */
    const val MIC_GLYPH_RATIO: Float = 0.92f

    /** Extra ink scale inside the glyph box, so marks fill 5% more of their box. */
    const val INK_GAIN: Float = 1.05f

    /**
     * Compensating scale for the filled Material Symbols glyphs: they span more of
     * their 24-unit box than the previous stroke marks, so they draw slightly smaller
     * to keep the visible ink at the reference keyboard's absolute size.
     * IMPORTANT (CR-0012): the AI mark keeps this exact gain — owner: "make the AI
     * icon stay the same" while every other toolbar icon renders with lighter ink.
     */
    const val MATERIAL_INK_GAIN: Float = 0.90f

    /** Lighter ink for every toolbar glyph except AI (owner request CR-0012). */
    const val MATERIAL_INK_GAIN_LIGHT: Float = 0.82f

    /**
     * Glyph box in pixels for the six standard slots.
     *
     * @param rowHeightPx Measured R1 row height in pixels.
     * @param slotWidthPx Width of one of the seven slots in pixels.
     */
    fun glyphPx(rowHeightPx: Float, slotWidthPx: Float): Float =
        minOf(rowHeightPx * GLYPH_HEIGHT_RATIO, slotWidthPx * GLYPH_SLOT_RATIO)

    /**
     * Menu glyph box in pixels (far-left anchor; owner request: bigger than the
     * standard glyphs, matching the microphone's visual weight).
     *
     * @param rowHeightPx Measured R1 row height in pixels.
     * @param slotWidthPx Width of one of the seven slots in pixels.
     */
    fun menuPx(rowHeightPx: Float, slotWidthPx: Float): Float =
        minOf(rowHeightPx * MENU_HEIGHT_RATIO, slotWidthPx * MENU_SLOT_RATIO)

    /**
     * AI hero pill height in pixels for the center slot. The lens-star glyph is
     * inset inside this pill by [HERO_GLYPH_RATIO].
     *
     * @param rowHeightPx Measured R1 row height in pixels.
     * @param slotWidthPx Width of one of the seven slots in pixels.
     */
    fun heroPx(rowHeightPx: Float, slotWidthPx: Float): Float =
        minOf(rowHeightPx * HERO_HEIGHT_RATIO, slotWidthPx * HERO_SLOT_RATIO)

    /**
     * Microphone chip height in pixels for the last slot, matching the reference's
     * round white microphone chip.
     *
     * @param rowHeightPx Measured R1 row height in pixels.
     * @param slotWidthPx Width of one of the seven slots in pixels.
     */
    fun micPx(rowHeightPx: Float, slotWidthPx: Float): Float =
        minOf(rowHeightPx * MIC_HEIGHT_RATIO, slotWidthPx * MIC_SLOT_RATIO)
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
