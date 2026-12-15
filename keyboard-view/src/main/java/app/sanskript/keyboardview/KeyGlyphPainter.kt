package app.sanskript.keyboardview

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.view.View

/**
 * Bottom-row function marks, drawn as vectors in the same 24-unit stroke family as the
 * tools row.
 */
internal enum class KeyGlyph {
    ARROW_LEFT,
    ARROW_RIGHT,
    SYMBOLS,
    SYMBOL_HUB,
    SETTINGS,
    RETURN
}

internal fun bottomRowGlyphAt(keyIndex: Int): KeyGlyph? = when (keyIndex) {
    0 -> KeyGlyph.SYMBOLS
    1 -> KeyGlyph.SYMBOL_HUB
    5 -> KeyGlyph.SETTINGS
    6 -> KeyGlyph.RETURN
    else -> null
}

internal const val ENTER_GLYPH_SCALE: Float = 0.92f

internal fun keyGlyphSizeDp(iconSizeDp: Double, keyIndex: Int): Double =
    iconSizeDp * if (keyIndex == 6) ENTER_GLYPH_SCALE.toDouble() else 1.0

internal class KeyGlyphPainter {
    private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        strokeWidth = STROKE
    }
    private val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }
    private val symbols = hashMark()
    private val hubFace = Path().apply { addCircle(12f, 12f, 8.7f, Path.Direction.CW) }
    private val hubSmile = Path().apply {
        moveTo(8.2f, 13.9f)
        quadTo(12.0f, 17.5f, 15.8f, 13.9f)
    }
    private val returnArrow = returnArrowMark()
    private val arrowLeft = arrowLeftMark()
    private val arrowRight = arrowRightMark()
    private val sparkle = sparkleMark()

    fun draw(
        canvas: Canvas,
        glyph: KeyGlyph,
        centerX: Float,
        centerY: Float,
        sizePx: Float,
        color: Int,
        layoutDirection: Int = View.LAYOUT_DIRECTION_LTR
    ) {
        canvas.save()
        canvas.translate(centerX, centerY)
        val scale = sizePx * 1.1f / 24f
        canvas.scale(scale, scale)
        canvas.translate(-12f, -12f)
        stroke.color = color
        fill.color = color
        when (glyph) {
            KeyGlyph.SYMBOLS -> canvas.drawPath(symbols, stroke)
            KeyGlyph.SYMBOL_HUB -> {
                canvas.drawPath(hubFace, stroke)
                canvas.drawCircle(9.1f, 10.0f, 1.1f, fill)
                canvas.drawCircle(14.9f, 10.0f, 1.1f, fill)
                canvas.drawPath(hubSmile, stroke)
            }
            KeyGlyph.SETTINGS -> canvas.drawPath(sparkle, stroke)
            KeyGlyph.RETURN -> canvas.drawPath(returnArrow, stroke)
            KeyGlyph.ARROW_LEFT -> canvas.drawPath(arrowLeft, stroke)
            KeyGlyph.ARROW_RIGHT -> canvas.drawPath(arrowRight, stroke)
        }
        canvas.restore()
    }

    private fun hashMark(): Path = Path().apply {
        moveTo(6.5f, 9.2f)
        lineTo(17.5f, 9.2f)
        moveTo(6.5f, 14.8f)
        lineTo(17.5f, 14.8f)
        moveTo(9.2f, 5.5f)
        lineTo(9.2f, 18.5f)
        moveTo(14.8f, 5.5f)
        lineTo(14.8f, 18.5f)
    }

    /**
     * Return arrow matched to the owner's reference (CR-0002 follow-up): shaft on the
     * vertical centerline, chevron head at the left tip, and a short up-hook rising
     * from the shaft's right end. Overall aspect ~1.6:1 (wide), unlike the previous
     * square mark whose elbow cut in before the shaft's end.
     */
    private fun returnArrowMark(): Path = Path().apply {
        moveTo(2.4f, 12f)
        lineTo(20.9f, 12f)
        quadTo(22.3f, 12f, 22.3f, 10.6f)
        lineTo(22.3f, 5.9f)
        moveTo(9.4f, 6.4f)
        lineTo(2.4f, 12f)
        lineTo(9.4f, 17.6f)
    }

    /** Cursor-left arrow: shaft with a chevron head, same stroke family as Enter. */
    private fun arrowLeftMark(): Path = Path().apply {
        moveTo(19.2f, 12f)
        lineTo(5.4f, 12f)
        moveTo(10.8f, 6.8f)
        lineTo(5.4f, 12f)
        lineTo(10.8f, 17.2f)
    }

    /** Cursor-right arrow, mirrored from [arrowLeftMark]. */
    private fun arrowRightMark(): Path = Path().apply {
        moveTo(4.8f, 12f)
        lineTo(18.6f, 12f)
        moveTo(13.2f, 6.8f)
        lineTo(18.6f, 12f)
        lineTo(13.2f, 17.2f)
    }

    private fun sparkleMark(): Path = Path().apply {
        moveTo(12f, 4f)
        quadTo(12f, 12f, 20f, 12f)
        quadTo(12f, 12f, 12f, 20f)
        quadTo(12f, 12f, 4f, 12f)
        quadTo(12f, 12f, 12f, 4f)
        close()
    }

    private companion object {
        const val STROKE = 1.9f
    }
}
