package app.sanskript.keyboardview

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.view.View

/**
 * Draws the tools-row glyphs as one family: a 24-unit grid with a round stroke, drawn
 * 10% larger than its nominal box ([ToolbarMetrics.INK_GAIN]) so the ink fills the slot.
 *
 * Forms follow the Material Symbols outlines Android users already know, redrawn as
 * line marks so the row has a single weight:
 * - Menu: `segment` — a full top rule with two indented rules below.
 * - Clipboard: clipped sheet with a hanger and two text rules.
 * - Translate: the 文 / A pair, mirroring in RTL.
 * - AI: a single lens-star on an accent pill (the only filled mark).
 * - Calculator: a keypad with plus, times, minus, and equals.
 * - Search: a magnifier circle with a diagonal handle.
 * - Mic: a condenser capsule in a cradle.
 * - Alternates not on the default row: Emoji (squircle face) and GIF (`gif_box` frame).
 */
internal class ToolbarIconPainter {
    private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val detail = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }
    private val menu = segmentMark()
    private val clipboard = clippedSheet()
    private val emojiFace = squircle(4.4f, 4.4f, 19.6f, 19.6f, 6.4f)
    private val emojiSmile = Path().apply {
        moveTo(8.3f, 14.0f)
        quadTo(11.6f, 17.6f, 16.1f, 13.5f)
    }
    private val gifFrame = squircle(3.4f, 3.4f, 20.6f, 20.6f, 3.4f)
    private val gifWord = gifWord()
    private val translate = translatePair()
    private val calculatorFrame = squircle(3.4f, 3.4f, 20.6f, 20.6f, 3.6f)
    private val calculatorKeys = calculatorKeys()
    private val search = magnifier()
    private val mic = condenserMic()
    private val aiMark = lensStar()

    /**
     * Draws [tool] centered at ([centerX], [centerY]). [sizePx] is the glyph box for
     * standard tools and the pill height for the AI mark, which insets its glyph inside.
     * The AI mark sits on a soft accent pill and uses [accentColor].
     * Translate mirrors in RTL; the other marks do not.
     */
    fun draw(
        canvas: Canvas,
        tool: ToolbarTool,
        centerX: Float,
        centerY: Float,
        sizePx: Float,
        iconColor: Int,
        accentColor: Int,
        layoutDirection: Int
    ) {
        val color = if (tool == ToolbarTool.AI) accentColor else iconColor
        val glyphPx = if (tool == ToolbarTool.AI) sizePx * ToolbarMetrics.HERO_GLYPH_RATIO else sizePx
        canvas.save()
        if (tool == ToolbarTool.AI) {
            drawHeroPill(canvas, centerX, centerY, sizePx, accentColor)
        }
        canvas.translate(centerX, centerY)
        if (layoutDirection == View.LAYOUT_DIRECTION_RTL && tool == ToolbarTool.TRANSLATE) {
            canvas.scale(-1f, 1f)
        }
        val scale = glyphPx * ToolbarMetrics.INK_GAIN / GRID
        canvas.scale(scale, scale)
        canvas.translate(-GRID / 2f, -GRID / 2f)
        stroke.strokeWidth = STROKE
        stroke.color = color
        stroke.alpha = OPAQUE
        fill.color = color
        fill.alpha = OPAQUE
        detail.color = color
        detail.alpha = OPAQUE
        when (tool) {
            ToolbarTool.MENU -> canvas.drawPath(menu, stroke)
            ToolbarTool.CLIPBOARD -> canvas.drawPath(clipboard, stroke)
            ToolbarTool.EMOJI -> drawEmoji(canvas)
            ToolbarTool.AI -> canvas.drawPath(aiMark, fill)
            ToolbarTool.GIF -> drawGif(canvas)
            ToolbarTool.TRANSLATE -> canvas.drawPath(translate, stroke)
            ToolbarTool.CALCULATOR -> drawCalculator(canvas)
            ToolbarTool.SEARCH -> canvas.drawPath(search, stroke)
            ToolbarTool.MIC -> canvas.drawPath(mic, stroke)
        }
        canvas.restore()
    }

    private fun drawHeroPill(canvas: Canvas, centerX: Float, centerY: Float, sizePx: Float, accentColor: Int) {
        val pillHeight = sizePx
        val pillWidth = pillHeight * HERO_WIDTH_RATIO
        val left = centerX - pillWidth / 2f
        val top = centerY - pillHeight / 2f
        val right = centerX + pillWidth / 2f
        val bottom = centerY + pillHeight / 2f
        val radius = pillHeight / 2f
        fill.color = accentColor
        fill.alpha = HERO_WASH
        canvas.drawRoundRect(left, top, right, bottom, radius, radius, fill)
        stroke.color = accentColor
        stroke.alpha = HERO_RING
        stroke.strokeWidth = pillHeight * HERO_RING_RATIO
        canvas.drawRoundRect(left, top, right, bottom, radius, radius, stroke)
        fill.alpha = OPAQUE
        stroke.alpha = OPAQUE
    }

    private fun drawEmoji(canvas: Canvas) {
        canvas.drawPath(emojiFace, stroke)
        canvas.drawCircle(9.15f, 10.35f, 1.05f, fill)
        canvas.drawCircle(14.85f, 10.15f, 1.05f, fill)
        canvas.drawPath(emojiSmile, stroke)
    }

    private fun drawGif(canvas: Canvas) {
        canvas.drawPath(gifFrame, stroke)
        detail.strokeWidth = GIF_LETTER_STROKE
        canvas.drawPath(gifWord, detail)
    }

    private fun drawCalculator(canvas: Canvas) {
        canvas.drawPath(calculatorFrame, stroke)
        detail.strokeWidth = CALCULATOR_KEY_STROKE
        canvas.drawPath(calculatorKeys, detail)
    }

    private fun segmentMark(): Path = Path().apply {
        moveTo(3.8f, 6.4f)
        lineTo(20.2f, 6.4f)
        moveTo(9.4f, 12.0f)
        lineTo(20.2f, 12.0f)
        moveTo(9.4f, 17.6f)
        lineTo(20.2f, 17.6f)
    }

    private fun clippedSheet(): Path = Path().apply {
        addRoundRect(5.4f, 6.4f, 18.6f, 20.4f, 2.8f, 2.8f, Path.Direction.CW)
        addRoundRect(8.8f, 3.3f, 15.2f, 8.3f, 2.0f, 2.0f, Path.Direction.CW)
        moveTo(8.3f, 12.0f)
        lineTo(15.7f, 12.0f)
        moveTo(8.3f, 15.3f)
        lineTo(13.1f, 15.3f)
    }

    private fun translatePair(): Path = Path().apply {
        // Left: 文, the source-script mark.
        moveTo(5.9f, 4.2f)
        lineTo(6.5f, 5.5f)
        moveTo(3.4f, 6.8f)
        lineTo(10.0f, 6.8f)
        moveTo(8.6f, 7.3f)
        quadTo(7.6f, 9.9f, 3.8f, 11.6f)
        moveTo(4.8f, 7.3f)
        quadTo(6.8f, 10.2f, 10.2f, 12.4f)
        // Right: A, the target-script mark.
        moveTo(13.6f, 19.4f)
        lineTo(17.0f, 5.9f)
        lineTo(20.4f, 19.4f)
        moveTo(14.9f, 14.5f)
        lineTo(19.1f, 14.5f)
    }

    private fun calculatorKeys(): Path = Path().apply {
        // Plus, top-left.
        moveTo(5.9f, 8.0f)
        lineTo(9.7f, 8.0f)
        moveTo(7.8f, 6.1f)
        lineTo(7.8f, 9.9f)
        // Times, top-right.
        moveTo(14.5f, 6.2f)
        lineTo(18.1f, 9.8f)
        moveTo(18.1f, 6.2f)
        lineTo(14.5f, 9.8f)
        // Minus, bottom-left.
        moveTo(5.9f, 16.0f)
        lineTo(9.7f, 16.0f)
        // Equals, bottom-right.
        moveTo(14.5f, 14.5f)
        lineTo(18.1f, 14.5f)
        moveTo(14.5f, 17.5f)
        lineTo(18.1f, 17.5f)
    }

    private fun gifWord(): Path = Path().apply {
        // G: open ring with a bar and short stem.
        addArc(RectF(5.5f, 9.2f, 11.1f, 14.8f), 30f, 300f)
        moveTo(8.3f, 12.0f)
        lineTo(10.7f, 12.0f)
        lineTo(10.7f, 13.4f)
        // I.
        moveTo(13.2f, 9.2f)
        lineTo(13.2f, 14.8f)
        // F.
        moveTo(15.1f, 14.8f)
        lineTo(15.1f, 9.2f)
        lineTo(18.3f, 9.2f)
        moveTo(15.1f, 12.0f)
        lineTo(17.7f, 12.0f)
    }

    private fun magnifier(): Path = Path().apply {
        addCircle(10.1f, 10.1f, 5.2f, Path.Direction.CW)
        moveTo(13.9f, 13.9f)
        lineTo(19.2f, 19.2f)
    }

    private fun condenserMic(): Path = Path().apply {
        addRoundRect(9.35f, 2.7f, 14.65f, 12.6f, 2.65f, 2.65f, Path.Direction.CW)
        moveTo(10.3f, 7.4f)
        lineTo(13.7f, 7.4f)
        addArc(RectF(6.3f, 7.2f, 17.7f, 16.6f), 18f, 144f)
        moveTo(12f, 16.6f)
        lineTo(12f, 20.2f)
        moveTo(9.1f, 20.2f)
        lineTo(14.9f, 20.2f)
    }

    private fun lensStar(): Path = Path().apply {
        fillType = Path.FillType.EVEN_ODD
        moveTo(12f, 2.2f)
        quadTo(13.55f, 9.15f, 21.8f, 12f)
        quadTo(13.55f, 14.85f, 12f, 21.8f)
        quadTo(10.45f, 14.85f, 2.2f, 12f)
        quadTo(10.45f, 9.15f, 12f, 2.2f)
        close()
        addCircle(12f, 12f, 2.05f, Path.Direction.CW)
    }

    private fun squircle(left: Float, top: Float, right: Float, bottom: Float, radius: Float): Path =
        Path().apply { addRoundRect(left, top, right, bottom, radius, radius, Path.Direction.CW) }

    private companion object {
        const val GRID = 24f
        const val STROKE = 1.9f
        const val GIF_LETTER_STROKE = 1.6f
        const val CALCULATOR_KEY_STROKE = 1.7f
        const val OPAQUE = 255
        const val HERO_WASH = 42
        const val HERO_RING = 150
        const val HERO_WIDTH_RATIO = 1.30f
        const val HERO_RING_RATIO = 0.045f
    }
}
