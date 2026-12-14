package app.sanskript.keyboardview

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.view.View

/**
 * Bottom-row function marks, drawn as vectors in the same 24-unit stroke family as the
 * tools row. Font characters are avoided here: the platform renders `☺` as a colour
 * emoji and the return arrow's ink is too small inside a 44dp key.
 */
internal enum class KeyGlyph {
    /** Symbols layer mark (Material `numbers` hash form). */
    SYMBOLS,

    /** Symbol Hub face mark. */
    SYMBOL_HUB,

    /** Return/enter mark, drawn larger than standard key icons. */
    RETURN
}

/** The symbols and hub keys occupy the first two slots; Enter is the last slot. */
internal fun bottomRowGlyphAt(keyIndex: Int): KeyGlyph? = when (keyIndex) {
    0 -> KeyGlyph.SYMBOLS
    1 -> KeyGlyph.SYMBOL_HUB
    5 -> KeyGlyph.RETURN
    else -> null
}

/** Enter's glyph draws 20% larger than the standard key-icon box. */
internal const val ENTER_GLYPH_SCALE: Float = 1.20f

/**
 * Glyph box in dp for a bottom-row key.
 *
 * @param iconSizeDp Standard key-icon size from the active theme tokens.
 * @param keyIndex Bottom-row slot, left to right.
 */
internal fun keyGlyphSizeDp(iconSizeDp: Double, keyIndex: Int): Double =
    iconSizeDp * if (keyIndex == 5) ENTER_GLYPH_SCALE.toDouble() else 1.0

/**
 * Draws [KeyGlyph] marks centered inside a key.
 */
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
        quadTo(12f, 17.6f, 15.8f, 13.9f)
    }
    private val returnMark = returnMark()

    /**
     * Draws [glyph] centered at ([centerX], [centerY]) in [color].
     *
     * @param sizePx Glyph box in pixels.
     * @param layoutDirection Layout direction; the return mark mirrors in RTL.
     */
    fun draw(
        canvas: Canvas,
        glyph: KeyGlyph,
        centerX: Float,
        centerY: Float,
        sizePx: Float,
        color: Int,
        layoutDirection: Int
    ) {
        canvas.save()
        canvas.translate(centerX, centerY)
        if (layoutDirection == View.LAYOUT_DIRECTION_RTL && glyph == KeyGlyph.RETURN) {
            canvas.scale(-1f, 1f)
        }
        val scale = sizePx / GRID
        canvas.scale(scale, scale)
        canvas.translate(-GRID / 2f, -GRID / 2f)
        stroke.color = color
        fill.color = color
        when (glyph) {
            KeyGlyph.SYMBOLS -> canvas.drawPath(symbols, stroke)
            KeyGlyph.SYMBOL_HUB -> drawHub(canvas)
            KeyGlyph.RETURN -> canvas.drawPath(returnMark, stroke)
        }
        canvas.restore()
    }

    private fun drawHub(canvas: Canvas) {
        canvas.drawPath(hubFace, stroke)
        canvas.drawCircle(9.1f, 9.9f, 1.05f, fill)
        canvas.drawCircle(14.9f, 9.9f, 1.05f, fill)
        canvas.drawPath(hubSmile, stroke)
    }

    private fun hashMark(): Path = Path().apply {
        moveTo(9.7f, 3.8f)
        lineTo(8.0f, 20.2f)
        moveTo(16.0f, 3.8f)
        lineTo(14.3f, 20.2f)
        moveTo(4.2f, 9.3f)
        lineTo(19.8f, 9.3f)
        moveTo(4.2f, 14.7f)
        lineTo(19.8f, 14.7f)
    }

    private fun returnMark(): Path = Path().apply {
        moveTo(20.2f, 4.4f)
        lineTo(20.2f, 14.2f)
        lineTo(5.2f, 14.2f)
        moveTo(10.0f, 9.2f)
        lineTo(5.2f, 14.2f)
        lineTo(10.0f, 19.2f)
    }

    private companion object {
        const val GRID = 24f
        const val STROKE = 1.9f
    }
}
