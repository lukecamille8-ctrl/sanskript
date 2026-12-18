package app.sanskript.keyboardview

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.view.View

/**
 * Draws the 7 toolbar glyphs. All seven use the official Material Symbols icon
 * geometry (Apache-2.0, fonts.google.com/icons), parsed once at construction by
 * [MaterialIconPathParser] and drawn in one cohesive family (owner brief §2A–B):
 * - MENU: 4 filled rounded tiles (Material `grid_view` with corners rounded to match
 *   the reference keyboard)
 * - CLIPBOARD: Material `content_paste`
 * - TRANSLATE: Material `translate`
 * - AI: Material `auto_awesome` — neutral charcoal, no permanent badge (CR-0004/D-56;
 *   accent appears only on active/pressed/processing states)
 * - CALCULATOR: Material Symbols Rounded `calculate`, matching the filled glyph family
 * - SEARCH: Material `search`
 * - MIC: filled Material `mic` inside a round warm-white chip (reference microphone chip)
 */
internal class ToolbarIconPainter {
    private val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }
    private val appsGrid = appsGridFilledPath()
    private val aiSparkle = materialPath(MaterialToolbarPaths.AUTO_AWESOME)
    private val clipboard = materialPath(MaterialToolbarPaths.CLIPBOARD)
    private val translate = materialPath(MaterialToolbarPaths.TRANSLATE)
    private val calculator = materialPath(MaterialToolbarPaths.CALCULATOR)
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
            // Menu: the reference keyboard's launcher grid — four large rounded tiles
            // (CR-0002 parity), drawn at its own bigger box (CR-0012) with light ink.
            ToolbarTool.MENU -> drawMaterial(canvas, sizePx, ToolbarMetrics.MATERIAL_INK_GAIN_LIGHT) {
                canvas.drawPath(appsGrid, fill)
            }
            ToolbarTool.CLIPBOARD -> drawMaterial(canvas, sizePx, ToolbarMetrics.MATERIAL_INK_GAIN_LIGHT) {
                canvas.drawPath(clipboard, fill)
                drawClipboardBars(canvas)
            }
            ToolbarTool.TRANSLATE ->
                drawMaterial(canvas, sizePx, ToolbarMetrics.MATERIAL_INK_GAIN_LIGHT) {
                    canvas.drawPath(translate, fill)
                }
            ToolbarTool.AI -> {
                // Highlighted with a restrained translucent accent halo (alpha 48) and
                // standard Material ink gain while passive toolbar glyphs use lighter ink.
                val chipPx = sizePx * 0.90f
                fill.color = accentColor
                fill.alpha = 48
                canvas.drawCircle(0f, 0f, chipPx / 2f, fill)
                fill.alpha = 255
                fill.color = iconColor
                drawMaterial(canvas, sizePx) { canvas.drawPath(aiSparkle, fill) }
            }
            ToolbarTool.CALCULATOR ->
                drawMaterial(canvas, sizePx, ToolbarMetrics.MATERIAL_INK_GAIN_LIGHT) {
                    canvas.drawPath(calculator, fill)
                }
            ToolbarTool.SEARCH -> drawMaterial(canvas, sizePx, ToolbarMetrics.MATERIAL_INK_GAIN_LIGHT) {
                canvas.drawPath(magnifier, fill)
            }
            ToolbarTool.MIC -> {
                val chipPx = sizePx / ToolbarMetrics.MIC_GLYPH_RATIO
                drawMicChip(canvas, chipPx, chipColor)
                fill.color = iconColor
                drawMaterial(canvas, sizePx, ToolbarMetrics.MATERIAL_INK_GAIN_LIGHT) {
                    canvas.drawPath(mic, fill)
                }
            }
            ToolbarTool.EMOJI -> drawMaterial(canvas, sizePx, ToolbarMetrics.MATERIAL_INK_GAIN_LIGHT) {
                canvas.drawPath(appsGrid, fill)
            }
            ToolbarTool.GIF -> drawMaterial(canvas, sizePx, ToolbarMetrics.MATERIAL_INK_GAIN_LIGHT) {
                canvas.drawPath(appsGrid, fill)
            }
        }
        canvas.restore()
    }

    /**
     * Draws one glyph inside the [sizePx] box. Filled Material glyphs carry more ink
     * than the previous stroke marks, so they scale by [inkGain] (default: the reference
     * gain; CR-0012 uses [ToolbarMetrics.MATERIAL_INK_GAIN_LIGHT] for lighter non-AI ink)
     * to keep the visible ink at the intended absolute size.
     */
    private inline fun drawMaterial(
        canvas: Canvas,
        glyphPx: Float,
        inkGain: Float = ToolbarMetrics.MATERIAL_INK_GAIN,
        draw: () -> Unit
    ) {
        canvas.save()
        val scale = glyphPx * inkGain * ToolbarMetrics.INK_GAIN / GRID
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

    private companion object {
        const val GRID = 24f
    }
}
