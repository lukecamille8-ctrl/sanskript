package app.sanskript.keyboardview

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.view.View

/**
 * Draws the 7 toolbar glyphs. Five of them use the official Material Symbols icon
 * geometry (Apache-2.0, fonts.google.com/icons), parsed once at construction by
 * [MaterialIconPathParser] and filled — the sleek solid icon language of the owner's
 * reference keyboard:
 * - MENU: 4 filled rounded tiles (Material `grid_view` with corners rounded to match
 *   the reference keyboard)
 * - CLIPBOARD: Material `content_paste`
 * - TRANSLATE: Material `translate`
 * - AI: Material `auto_awesome` (the standard AI sparkles) inside a coral hero chip
 * - CALCULATOR: Material `calculate`
 * - SEARCH: Material `search`
 * - MIC: filled Material `mic` inside a round warm-white chip (reference microphone chip)
 */
internal class ToolbarIconPainter {
    private val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }
    private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        strokeWidth = STROKE
    }

    private val appsGrid = appsGridFilledPath()
    private val aiSparkle = materialPath(MaterialToolbarPaths.AUTO_AWESOME)
    private val clipboard = materialPath(MaterialToolbarPaths.CLIPBOARD)
    private val translate = materialPath(MaterialToolbarPaths.TRANSLATE)
    private val magnifier = materialPath(MaterialToolbarPaths.SEARCH)
    private val mic = materialPath(MaterialToolbarPaths.MIC)

    fun draw(
        canvas: Canvas,
        tool: ToolbarTool,
        centerX: Float,
        centerY: Float,
        sizePx: Float,
        iconColor: Int,
        accentColor: Int,
        layoutDirection: Int,
        chipColor: Int,
        surfaceColor: Int
    ) {
        canvas.save()
        canvas.translate(centerX, centerY)
        if (layoutDirection == View.LAYOUT_DIRECTION_RTL && tool == ToolbarTool.TRANSLATE) {
            canvas.scale(-1f, 1f)
        }
        fill.color = iconColor

        when (tool) {
            ToolbarTool.MENU -> drawMaterial(canvas, sizePx) { canvas.drawPath(appsGrid, fill) }
            ToolbarTool.CLIPBOARD -> drawMaterial(canvas, sizePx) {
                canvas.drawPath(clipboard, fill)
                drawClipboardBars(canvas)
            }
            ToolbarTool.TRANSLATE -> drawMaterial(canvas, sizePx) { canvas.drawPath(translate, fill) }
            ToolbarTool.AI -> {
                val pillPx = sizePx / ToolbarMetrics.HERO_GLYPH_RATIO
                drawHeroChip(canvas, pillPx, accentColor)
                drawMaterial(canvas, sizePx) { canvas.drawPath(aiSparkle, fill) }
            }
            ToolbarTool.CALCULATOR -> drawMaterial(canvas, sizePx) { drawOutlinedCalculator(canvas) }
            ToolbarTool.SEARCH -> drawMaterial(canvas, sizePx) { canvas.drawPath(magnifier, fill) }
            ToolbarTool.MIC -> {
                val chipPx = sizePx / ToolbarMetrics.MIC_GLYPH_RATIO
                drawMicChip(canvas, chipPx, chipColor)
                fill.color = iconColor
                drawMaterial(canvas, sizePx) { canvas.drawPath(mic, fill) }
            }
            ToolbarTool.EMOJI -> drawMaterial(canvas, sizePx) { canvas.drawPath(appsGrid, fill) }
            ToolbarTool.GIF -> drawMaterial(canvas, sizePx) { canvas.drawPath(appsGrid, fill) }
        }
        canvas.restore()
    }

    /**
     * Draws one glyph inside the [sizePx] box. Filled Material glyphs carry more ink
     * than the previous stroke marks, so they scale by [ToolbarMetrics.MATERIAL_INK_GAIN]
     * to keep the visual ink at the reference keyboard's absolute size.
     */
    private inline fun drawMaterial(canvas: Canvas, glyphPx: Float, draw: () -> Unit) {
        canvas.save()
        val scale = glyphPx * ToolbarMetrics.MATERIAL_INK_GAIN * ToolbarMetrics.INK_GAIN / GRID
        canvas.scale(scale, scale)
        canvas.translate(-GRID / 2f, -GRID / 2f)
        draw()
        canvas.restore()
    }

    /** Converts parsed icon contours to an [android.graphics.Path] once per painter. */
    private fun materialPath(pathData: String): Path {
        val parsed = MaterialIconPathParser.parse(pathData)
        return Path().apply {
            parsed.contours.forEach { contour ->
                moveTo(contour.startX, contour.startY)
                var i = 0
                while (i < contour.cubics.size) {
                    cubicTo(
                        contour.cubics[i],
                        contour.cubics[i + 1],
                        contour.cubics[i + 2],
                        contour.cubics[i + 3],
                        contour.cubics[i + 4],
                        contour.cubics[i + 5]
                    )
                    i += 6
                }
                if (contour.closed) close()
            }
        }
    }

    private fun drawHeroChip(canvas: Canvas, pillPx: Float, accentColor: Int) {
        val half = pillPx / 2f
        fill.color = accentColor
        fill.alpha = HERO_WASH
        canvas.drawCircle(0f, 0f, half, fill)
        stroke.color = accentColor
        stroke.alpha = HERO_RING
        stroke.strokeWidth = pillPx * HERO_RING_RATIO
        canvas.drawCircle(0f, 0f, half - stroke.strokeWidth / 2f, stroke)
        stroke.strokeWidth = STROKE
        fill.alpha = OPAQUE
        stroke.alpha = OPAQUE
    }

    private fun drawMicChip(canvas: Canvas, chipPx: Float, chipColor: Int) {
        fill.color = chipColor
        canvas.drawCircle(0f, 0f, chipPx / 2f, fill)
    }

    private fun appsGridFilledPath(): Path = Path().apply {
        // Reference keyboard's launcher grid: four large rounded squares whose artwork
        // spans nearly the full glyph box, gap ≈ 43% of a tile, corner ≈ 23% of a tile.
        val tile = 9.45f
        val gap = 4.1f
        val margin = (GRID - 2 * tile - gap) / 2f
        val r = tile * 0.23f
        val x2 = margin + tile + gap
        val y2 = margin + tile + gap
        addRoundRect(margin, margin, margin + tile, margin + tile, r, r, Path.Direction.CW)
        addRoundRect(x2, margin, x2 + tile, margin + tile, r, r, Path.Direction.CW)
        addRoundRect(margin, y2, margin + tile, y2 + tile, r, r, Path.Direction.CW)
        addRoundRect(x2, y2, x2 + tile, y2 + tile, r, r, Path.Direction.CW)
    }

    /** Reference clipboard shows three rounded content bars inside the outline. */
    private fun drawClipboardBars(canvas: Canvas) {
        val barH = 1.8f
        val r = barH / 2f
        val left = 7.2f
        val longRight = 16.8f
        val shortRight = 12.6f
        canvas.drawRoundRect(left, 8.4f, longRight, 8.4f + barH, r, r, fill)
        canvas.drawRoundRect(left, 11.9f, longRight, 11.9f + barH, r, r, fill)
        canvas.drawRoundRect(left, 15.4f, shortRight, 15.4f + barH, r, r, fill)
    }

    /**
     * Calculator drawn in the reference's lighter outline language (stroke frame,
     * display band, − + − = marks) instead of the heavy filled Material glyph.
     * Runs inside the scaled 24-unit space, so stroke widths are in icon units and
     * render at the same optical weight as the other outlined icons.
     */
    private fun drawOutlinedCalculator(canvas: Canvas) {
        stroke.color = fill.color
        stroke.strokeWidth = 1.7f
        // Frame
        canvas.drawRoundRect(4f, 3f, 20f, 21f, 2.4f, 2.4f, stroke)
        // Display separator
        canvas.drawLine(4f, 9f, 20f, 9f, stroke)
        // Marks: −  +  /  −  =
        canvas.drawLine(7f, 12.4f, 10.6f, 12.4f, stroke)
        canvas.drawLine(13.4f, 12.9f, 17f, 12.9f, stroke)
        canvas.drawLine(15.2f, 11.1f, 15.2f, 14.7f, stroke)
        canvas.drawLine(7f, 17.6f, 10.6f, 17.6f, stroke)
        canvas.drawLine(13.4f, 16.8f, 17f, 16.8f, stroke)
        canvas.drawLine(13.4f, 18.6f, 17f, 18.6f, stroke)
        stroke.strokeWidth = STROKE
    }

    private companion object {
        const val GRID = 24f
        const val STROKE = 2.0f
        const val OPAQUE = 255
        const val HERO_WASH = 42
        const val HERO_RING = 150
        const val HERO_RING_RATIO = 0.045f
    }
}
