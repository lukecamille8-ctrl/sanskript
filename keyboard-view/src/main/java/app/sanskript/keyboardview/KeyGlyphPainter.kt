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

internal const val ENTER_GLYPH_SCALE: Float = 1.20f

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

    private fun returnArrowMark(): Path = Path().apply {
        moveTo(19.0f, 7.5f)
        lineTo(19.0f, 14.0f)
        quadTo(19.0f, 16.5f, 16.5f, 16.5f)
        lineTo(7.0f, 16.5f)
        moveTo(11.0f, 12.0f)
        lineTo(6.5f, 16.5f)
        lineTo(11.0f, 21.0f)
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
