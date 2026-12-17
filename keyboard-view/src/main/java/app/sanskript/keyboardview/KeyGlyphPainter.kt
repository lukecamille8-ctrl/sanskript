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
    SYMBOL_LIBRARY,
    EMOJI,
    AI_SPARKLE,
    RETURN,
    SEND,
    SEARCH,
    CHECK,
    ARROW_FORWARD,
    KEYBOARD_HIDE,
    SHIFT,
    SHIFT_FILLED,
    CAPS_LOCK,
    BACKSPACE,
    UNDO,
    REDO,
    DELETE_WORD,
    PIN,
    TRASH
}

internal fun bottomRowGlyphAt(keyIndex: Int): KeyGlyph? = when (keyIndex) {
    0 -> KeyGlyph.SYMBOL_LIBRARY
    2 -> KeyGlyph.EMOJI
    4 -> KeyGlyph.AI_SPARKLE
    6 -> KeyGlyph.RETURN
    else -> null
}

/**
 * Enter key mark for the resolved action (docs/11 §4: `keyboard_return` newline,
 * `send`, `search`, `arrow_forward` Go/Next, `check` Done; KEY_EVENT keeps the
 * conventional return mark). The key itself never resizes when the action changes.
 */
internal fun enterGlyphFor(action: app.sanskript.ime.EnterAction): KeyGlyph = when (action) {
    app.sanskript.ime.EnterAction.SEND -> KeyGlyph.SEND
    app.sanskript.ime.EnterAction.SEARCH -> KeyGlyph.SEARCH
    app.sanskript.ime.EnterAction.DONE -> KeyGlyph.CHECK
    app.sanskript.ime.EnterAction.NEXT,
    app.sanskript.ime.EnterAction.GO,
    app.sanskript.ime.EnterAction.PREVIOUS -> KeyGlyph.ARROW_FORWARD
    app.sanskript.ime.EnterAction.NEWLINE,
    app.sanskript.ime.EnterAction.KEY_EVENT -> KeyGlyph.RETURN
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
    private val symbolLibrary = materialPath(MaterialToolbarPaths.EMOJI_SYMBOLS)
        .apply {
            addCircle(14.5f, 14.5f, 1.5f, Path.Direction.CW)
            addCircle(19.5f, 19.5f, 1.5f, Path.Direction.CW)
        }
    private val emojiFace = Path().apply { addCircle(12f, 12f, 8.7f, Path.Direction.CW) }
    private val hubSmile = Path().apply {
        moveTo(8.2f, 13.9f)
        quadTo(12.0f, 17.5f, 15.8f, 13.9f)
    }
    private val returnArrow = returnArrowMark()
    private val arrowLeft = arrowLeftMark()
    private val arrowRight = arrowRightMark()
    private val sparkle = sparkleMark()
    private val send = sendMark()
    private val search = searchMark()
    private val check = checkMark()
    private val arrowForward = arrowForwardMark()
    private val keyboardHide = keyboardHideMark()
    private val shift = shiftMark()
    private val backspace = backspaceMark()
    private val undo = undoMark()
    private val redo = redoMark()
    private val deleteWord = deleteWordMark()
    private val pin = pinMark()
    private val trash = trashMark()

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
        // CR-0012 (owner request): lighter ink for key marks; the AI sparkle keeps its
        // exact prior stroke weight ("make the AI icon stay the same").
        stroke.strokeWidth = if (glyph == KeyGlyph.AI_SPARKLE) STROKE_AI else STROKE
        fill.color = color
        when (glyph) {
            KeyGlyph.SYMBOL_LIBRARY -> canvas.drawPath(symbolLibrary, fill)
            KeyGlyph.EMOJI -> {
                canvas.drawPath(emojiFace, stroke)
                canvas.drawCircle(9.1f, 10.0f, 1.1f, fill)
                canvas.drawCircle(14.9f, 10.0f, 1.1f, fill)
                canvas.drawPath(hubSmile, stroke)
            }
            KeyGlyph.AI_SPARKLE -> canvas.drawPath(sparkle, stroke)
            KeyGlyph.RETURN -> canvas.drawPath(returnArrow, stroke)
            KeyGlyph.ARROW_LEFT -> canvas.drawPath(arrowLeft, stroke)
            KeyGlyph.ARROW_RIGHT -> canvas.drawPath(arrowRight, stroke)
            KeyGlyph.SEND -> canvas.drawPath(send, stroke)
            KeyGlyph.SEARCH -> canvas.drawPath(search, stroke)
            KeyGlyph.CHECK -> canvas.drawPath(check, stroke)
            KeyGlyph.ARROW_FORWARD -> canvas.drawPath(arrowForward, stroke)
            KeyGlyph.KEYBOARD_HIDE -> canvas.drawPath(keyboardHide, stroke)
            KeyGlyph.SHIFT -> canvas.drawPath(shift, stroke)
            KeyGlyph.SHIFT_FILLED -> canvas.drawPath(shift, fill)
            KeyGlyph.CAPS_LOCK -> {
                canvas.drawPath(shift, fill)
                canvas.drawCircle(12f, 21.4f, 1.15f, fill)
            }
            KeyGlyph.BACKSPACE -> canvas.drawPath(backspace, stroke)
            KeyGlyph.UNDO -> canvas.drawPath(undo, stroke)
            KeyGlyph.REDO -> canvas.drawPath(redo, stroke)
            KeyGlyph.DELETE_WORD -> canvas.drawPath(deleteWord, stroke)
            KeyGlyph.PIN -> canvas.drawPath(pin, stroke)
            KeyGlyph.TRASH -> canvas.drawPath(trash, stroke)
        }
        canvas.restore()
    }

    private fun materialPath(pathData: List<String>): Path = Path().apply {
        pathData.forEach { data ->
            MaterialIconPathParser.parse(data).contours.forEach { contour ->
                moveTo(contour.startX, contour.startY)
                var index = 0
                while (index < contour.cubics.size) {
                    cubicTo(
                        contour.cubics[index],
                        contour.cubics[index + 1],
                        contour.cubics[index + 2],
                        contour.cubics[index + 3],
                        contour.cubics[index + 4],
                        contour.cubics[index + 5]
                    )
                    index += 6
                }
                if (contour.closed) close()
            }
        }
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

    /** Material `send` outline: paper plane with the fold crease. */
    private fun sendMark(): Path = Path().apply {
        moveTo(3.4f, 11.2f)
        lineTo(20.6f, 4.2f)
        quadTo(21.4f, 3.9f, 21.1f, 4.7f)
        lineTo(14.1f, 20.9f)
        quadTo(13.7f, 21.8f, 13.2f, 20.9f)
        lineTo(10.6f, 13.9f)
        lineTo(3.5f, 12.1f)
        quadTo(2.6f, 11.8f, 3.4f, 11.2f)
        close()
        moveTo(10.6f, 13.9f)
        lineTo(20.6f, 4.2f)
    }

    /** Material `search` outline: magnifier circle plus handle. */
    private fun searchMark(): Path = Path().apply {
        addCircle(10.5f, 10.5f, 6.1f, Path.Direction.CW)
        moveTo(15.2f, 15.2f)
        lineTo(20.2f, 20.2f)
    }

    /** Material `check`: the Done mark. */
    private fun checkMark(): Path = Path().apply {
        moveTo(4.5f, 12.6f)
        lineTo(9.7f, 17.8f)
        lineTo(19.5f, 6.6f)
    }

    /** Material `arrow_forward` (Go/Next): shaft with a right chevron head. */
    private fun arrowForwardMark(): Path = Path().apply {
        moveTo(4.4f, 12f)
        lineTo(18.6f, 12f)
        moveTo(13.2f, 6.8f)
        lineTo(18.6f, 12f)
        lineTo(13.2f, 17.2f)
    }

    /** Material `keyboard_hide`: keyboard slab with a dismiss chevron below. */
    private fun keyboardHideMark(): Path = Path().apply {
        val radius = 1.8f
        moveTo(2.6f, 7.4f)
        quadTo(2.6f, 4.8f, 5.2f, 4.8f)
        lineTo(18.8f, 4.8f)
        quadTo(21.4f, 4.8f, 21.4f, 7.4f)
        lineTo(21.4f, 12.6f)
        quadTo(21.4f, 15.2f, 18.8f, 15.2f)
        lineTo(5.2f, 15.2f)
        quadTo(2.6f, 15.2f, 2.6f, 12.6f)
        close()
        moveTo(5.6f, 8.2f)
        lineTo(5.6f, 8.3f)
        moveTo(9.2f, 8.2f)
        lineTo(9.2f, 8.3f)
        moveTo(12.8f, 8.2f)
        lineTo(12.8f, 8.3f)
        moveTo(16.4f, 8.2f)
        lineTo(16.4f, 8.3f)
        moveTo(6.8f, 11.8f)
        lineTo(17.2f, 11.8f)
        moveTo(8.8f, 18.2f)
        lineTo(15.2f, 18.2f)
        moveTo(12f, 16.4f)
        lineTo(12f, 20f)
        moveTo(9.9f, 18f)
        lineTo(12f, 20.1f)
        lineTo(14.1f, 18f)
    }

    /**
     * Material `arrow_upward` shift mark (docs/11 §4). Drawn stroked for the idle
     * state and filled when shift is armed ([KeyGlyph.SHIFT_FILLED]); the caps-lock
     * variant adds the underline dot.
     */
    private fun shiftMark(): Path = Path().apply {
        moveTo(12f, 4.4f)
        lineTo(19.4f, 11.8f)
        lineTo(14.9f, 11.8f)
        lineTo(14.9f, 19.2f)
        lineTo(9.1f, 19.2f)
        lineTo(9.1f, 11.8f)
        lineTo(4.6f, 11.8f)
        close()
    }

    /** Material `backspace` outline: tag contour with an × (docs/11 §4). */
    private fun backspaceMark(): Path = Path().apply {
        moveTo(21.2f, 4.9f)
        lineTo(8.7f, 4.9f)
        quadTo(8.1f, 4.9f, 7.7f, 5.4f)
        lineTo(2.7f, 12f)
        lineTo(7.7f, 18.6f)
        quadTo(8.1f, 19.1f, 8.7f, 19.1f)
        lineTo(21.2f, 19.1f)
        quadTo(21.9f, 19.1f, 21.9f, 18.4f)
        lineTo(21.9f, 5.6f)
        quadTo(21.9f, 4.9f, 21.2f, 4.9f)
        close()
        moveTo(11.5f, 9.3f)
        lineTo(16.5f, 14.7f)
        moveTo(16.5f, 9.3f)
        lineTo(11.5f, 14.7f)
    }

    /** Counter-clockwise arc arrow: Undo (Backspace Editing Center, docs/11 §4 stroke family). */
    private fun undoMark(): Path = Path().apply {
        moveTo(19.6f, 13.4f)
        cubicTo(19.6f, 8.8f, 16.2f, 5.6f, 12f, 5.6f)
        cubicTo(8.4f, 5.6f, 5.3f, 8.0f, 4.6f, 11.4f)
        moveTo(2.2f, 9.4f)
        lineTo(4.6f, 12.0f)
        lineTo(7.1f, 9.5f)
    }

    /** Clockwise mirror of [undoMark]: Redo. */
    private fun redoMark(): Path = Path().apply {
        moveTo(4.4f, 13.4f)
        cubicTo(4.4f, 8.8f, 7.8f, 5.6f, 12f, 5.6f)
        cubicTo(15.6f, 5.6f, 18.7f, 8.0f, 19.4f, 11.4f)
        moveTo(21.8f, 9.4f)
        lineTo(19.4f, 12.0f)
        lineTo(16.9f, 9.5f)
    }

    /** Backspace tag with double left chevrons: Delete Word (editing menu). */
    private fun deleteWordMark(): Path = Path().apply {
        moveTo(21.2f, 4.9f)
        lineTo(8.7f, 4.9f)
        quadTo(8.1f, 4.9f, 7.7f, 5.4f)
        lineTo(2.7f, 12f)
        lineTo(7.7f, 18.6f)
        quadTo(8.1f, 19.1f, 8.7f, 19.1f)
        lineTo(21.2f, 19.1f)
        quadTo(21.9f, 19.1f, 21.9f, 18.4f)
        lineTo(21.9f, 5.6f)
        quadTo(21.9f, 4.9f, 21.2f, 4.9f)
        close()
        moveTo(14.4f, 9.2f)
        lineTo(11.0f, 12f)
        lineTo(14.4f, 14.8f)
        moveTo(18.6f, 9.2f)
        lineTo(15.2f, 12f)
        lineTo(18.6f, 14.8f)
    }

    /** Push pin (Material `push_pin` stroke family): clipboard pin action. */
    private fun pinMark(): Path = Path().apply {
        moveTo(8.5f, 3.8f)
        lineTo(15.5f, 3.8f)
        lineTo(15.5f, 6.2f)
        lineTo(13.4f, 8.8f)
        lineTo(13.4f, 14.6f)
        lineTo(10.6f, 14.6f)
        lineTo(10.6f, 8.8f)
        lineTo(8.5f, 6.2f)
        close()
        moveTo(12f, 14.6f)
        lineTo(12f, 20.4f)
    }

    /** Trash can (Material `delete` stroke family): clipboard delete action. */
    private fun trashMark(): Path = Path().apply {
        moveTo(4.5f, 6.5f)
        lineTo(19.5f, 6.5f)
        moveTo(9.2f, 6.5f)
        lineTo(9.2f, 4.2f)
        lineTo(14.8f, 4.2f)
        lineTo(14.8f, 6.5f)
        moveTo(6.6f, 6.5f)
        lineTo(7.7f, 20.0f)
        lineTo(16.3f, 20.0f)
        lineTo(17.4f, 6.5f)
        moveTo(10.3f, 9.8f)
        lineTo(10.7f, 16.8f)
        moveTo(13.7f, 9.8f)
        lineTo(13.3f, 16.8f)
    }

    private companion object {
        /** Lighter stroke for key marks (CR-0012 owner request: less-bold ink). */
        const val STROKE = 1.6f

        /** The AI sparkle keeps its original stroke weight (owner: AI stays the same). */
        const val STROKE_AI = 1.9f
    }
}
