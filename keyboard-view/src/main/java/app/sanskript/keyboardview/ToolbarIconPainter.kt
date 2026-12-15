package app.sanskript.keyboardview

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.view.View

/**
 * Draws the 7 toolbar glyphs in the reference keyboard's icon language (CR-0002): a
 * Material Symbols Rounded family (Apache-2.0, shapes redrawn as original paths) mixing
 * filled tiles with 2-unit rounded strokes in warm gray ink:
 * - MENU: 4 filled rounded tiles (Material `grid_view`)
 * - CLIPBOARD: outlined clipboard card with clip and text lines (Material `content_paste`)
 * - TRANSLATE: two outlined bubbles, "A" and character lines (Material `translate`)
 * - AI: sparkling quad-star constellation inside a coral hero chip (Sanskript identity)
 * - CALCULATOR: outlined keypad card with screen bar and keys (Material `calculator`)
 * - SEARCH: rounded magnifying glass (Material `search`)
 * - MIC: filled microphone inside a round warm-white chip (reference microphone chip)
 */
internal class ToolbarIconPainter {
    private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        strokeWidth = STROKE
    }
    private val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }

    private val appsGrid = appsGridFilledPath()
    private val clipboard = clipboardPaths()
    private val translate = translatePaths()
    private val sparkle = sparkleConstellationPath()
    private val calculator = calculatorPaths()
    private val magnifier = magnifierPath()
    private val mic = micPaths()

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
        stroke.color = iconColor
        fill.color = iconColor

        when (tool) {
            ToolbarTool.MENU -> drawScaled(canvas, sizePx) { canvas.drawPath(appsGrid, fill) }
            ToolbarTool.CLIPBOARD -> drawScaled(canvas, sizePx) {
                canvas.drawPath(clipboard.board, stroke)
                canvas.drawPath(clipboard.lines, stroke)
                canvas.drawPath(clipboard.clip, fill)
            }
            ToolbarTool.TRANSLATE -> drawScaled(canvas, sizePx) {
                // The front bubble is filled with the row surface so the two bubbles
                // read as stacked cards, not chain links.
                fill.color = surfaceColor
                canvas.drawPath(translate.frontCard, fill)
                fill.color = iconColor
                canvas.drawPath(translate.frontCard, stroke)
                canvas.drawPath(translate.backCard, stroke)
                canvas.drawPath(translate.glyphs, stroke)
            }
            ToolbarTool.AI -> {
                val pillPx = sizePx / ToolbarMetrics.HERO_GLYPH_RATIO
                drawHeroChip(canvas, pillPx, accentColor)
                drawScaled(canvas, sizePx) { canvas.drawPath(sparkle, fill) }
            }
            ToolbarTool.CALCULATOR -> drawScaled(canvas, sizePx) {
                canvas.drawPath(calculator.card, stroke)
                canvas.drawPath(calculator.screen, fill)
                canvas.drawPath(calculator.keys, fill)
            }
            ToolbarTool.SEARCH -> drawScaled(canvas, sizePx) { canvas.drawPath(magnifier, stroke) }
            ToolbarTool.MIC -> {
                val chipPx = sizePx / ToolbarMetrics.MIC_GLYPH_RATIO
                drawMicChip(canvas, chipPx, chipColor)
                fill.color = iconColor
                drawScaled(canvas, sizePx) {
                    canvas.drawPath(mic.body, fill)
                    canvas.drawPath(mic.cradle, stroke)
                }
            }
            ToolbarTool.EMOJI -> drawScaled(canvas, sizePx) { canvas.drawPath(appsGrid, fill) }
            ToolbarTool.GIF -> drawScaled(canvas, sizePx) { canvas.drawPath(appsGrid, fill) }
        }
        canvas.restore()
    }

    private inline fun drawScaled(canvas: Canvas, glyphPx: Float, draw: () -> Unit) {
        canvas.save()
        val scale = glyphPx * ToolbarMetrics.INK_GAIN / GRID
        canvas.scale(scale, scale)
        canvas.translate(-GRID / 2f, -GRID / 2f)
        draw()
        canvas.restore()
    }

    private fun drawHeroChip(canvas: Canvas, pillPx: Float, accentColor: Int) {
        val radius = pillPx / 2f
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
        addRoundRect(3.5f, 3.5f, 10.5f, 10.5f, 2.5f, 2.5f, Path.Direction.CW)
        addRoundRect(13.5f, 3.5f, 20.5f, 10.5f, 2.5f, 2.5f, Path.Direction.CW)
        addRoundRect(3.5f, 13.5f, 10.5f, 20.5f, 2.5f, 2.5f, Path.Direction.CW)
        addRoundRect(13.5f, 13.5f, 20.5f, 20.5f, 2.5f, 2.5f, Path.Direction.CW)
    }

    private fun clipboardPaths(): ClipBoardPaths {
        val board = Path().apply {
            addRoundRect(4.75f, 4.5f, 19.25f, 20.75f, 3.0f, 3.0f, Path.Direction.CW)
        }
        val lines = Path().apply {
            moveTo(8.25f, 10.25f)
            lineTo(15.75f, 10.25f)
            moveTo(8.25f, 13.75f)
            lineTo(15.75f, 13.75f)
            moveTo(8.25f, 17.25f)
            lineTo(12.75f, 17.25f)
        }
        val clip = Path().apply {
            addRoundRect(9.0f, 2.25f, 15.0f, 6.75f, 1.75f, 1.75f, Path.Direction.CW)
        }
        return ClipBoardPaths(board, lines, clip)
    }

    private fun translatePaths(): TranslatePaths {
        val backCard = Path().apply {
            addRoundRect(2.5f, 3.5f, 13.25f, 14.25f, 3.0f, 3.0f, Path.Direction.CW)
        }
        val frontCard = Path().apply {
            addRoundRect(10.75f, 9.75f, 21.5f, 20.5f, 3.0f, 3.0f, Path.Direction.CW)
        }
        val glyphs = Path().apply {
            // "A" inside the back card.
            moveTo(5.15f, 11.6f)
            lineTo(7.15f, 6.15f)
            lineTo(9.15f, 11.6f)
            moveTo(5.95f, 9.7f)
            lineTo(8.35f, 9.7f)
            // Character lines inside the front card.
            moveTo(13.4f, 13.4f)
            lineTo(18.85f, 13.4f)
            moveTo(13.4f, 16.9f)
            lineTo(18.85f, 16.9f)
        }
        return TranslatePaths(backCard, frontCard, glyphs)
    }

    private fun calculatorPaths(): CalculatorPaths {
        val card = Path().apply {
            addRoundRect(5.0f, 2.75f, 19.0f, 21.25f, 3.5f, 3.5f, Path.Direction.CW)
        }
        val screen = Path().apply {
            addRoundRect(7.75f, 5.75f, 16.25f, 8.75f, 1.25f, 1.25f, Path.Direction.CW)
        }
        val keys = Path().apply {
            addCircle(9.0f, 12.25f, 1.15f, Path.Direction.CW)
            addCircle(12.0f, 12.25f, 1.15f, Path.Direction.CW)
            addCircle(15.0f, 12.25f, 1.15f, Path.Direction.CW)
            addCircle(9.0f, 16.25f, 1.15f, Path.Direction.CW)
            addCircle(12.0f, 16.25f, 1.15f, Path.Direction.CW)
            addCircle(15.0f, 16.25f, 1.15f, Path.Direction.CW)
        }
        return CalculatorPaths(card, screen, keys)
    }

    private fun sparkleConstellationPath(): Path = Path().apply {
        fillType = Path.FillType.EVEN_ODD
        moveTo(12f, 2f)
        quadTo(12f, 12f, 22f, 12f)
        quadTo(12f, 12f, 12f, 22f)
        quadTo(12f, 12f, 2f, 12f)
        quadTo(12f, 12f, 12f, 2f)
        close()
        addCircle(12f, 12f, 2.5f, Path.Direction.CW)
    }

    private fun magnifierPath(): Path = Path().apply {
        addCircle(10.25f, 10.25f, 5.75f, Path.Direction.CW)
        moveTo(14.6f, 14.6f)
        lineTo(19.75f, 19.75f)
    }

    private fun micPaths(): MicPaths {
        val body = Path().apply {
            addRoundRect(9.6f, 3.25f, 14.4f, 12.75f, 2.4f, 2.4f, Path.Direction.CW)
        }
        val cradle = Path().apply {
            addArc(7.0f, 7.25f, 17.0f, 17.25f, 0f, 180f)
            moveTo(12.0f, 17.25f)
            lineTo(12.0f, 20.75f)
        }
        return MicPaths(body, cradle)
    }

    private data class ClipBoardPaths(val board: Path, val lines: Path, val clip: Path)

    private data class TranslatePaths(val backCard: Path, val frontCard: Path, val glyphs: Path)

    private data class CalculatorPaths(val card: Path, val screen: Path, val keys: Path)

    private data class MicPaths(val body: Path, val cradle: Path)

    private companion object {
        const val GRID = 24f
        const val STROKE = 2.0f
        const val OPAQUE = 255
        const val HERO_WASH = 42
        const val HERO_RING = 150
        const val HERO_RING_RATIO = 0.045f
    }
}
