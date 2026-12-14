package app.sanskript.keyboard.ime

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Region
import android.util.TypedValue
import android.view.MotionEvent
import android.view.View
import app.sanskript.theme.ColorUtils
import app.sanskript.theme.ThemeTokens
import kotlin.math.ceil
import kotlin.math.min
import kotlin.math.roundToInt

internal sealed interface KeyboardKeyAction {
    data class Character(val value: String) : KeyboardKeyAction

    data object BACKSPACE : KeyboardKeyAction
    data object SPACE : KeyboardKeyAction
    data object ENTER : KeyboardKeyAction
}

internal class KeyboardView(
    context: Context,
    private val tokens: ThemeTokens,
    private val onKeyAction: (KeyboardKeyAction) -> Unit
) : View(context) {
    private data class Key(val label: String, val action: KeyboardKeyAction, val weight: Float = 1f)

    private val rows = listOf(
        listOf("q", "w", "e", "r", "t", "y", "u", "i", "o", "p")
            .map { Key(it, KeyboardKeyAction.Character(it)) },
        listOf("a", "s", "d", "f", "g", "h", "j", "k", "l")
            .map { Key(it, KeyboardKeyAction.Character(it)) },
        listOf(
            Key("⌫", KeyboardKeyAction.BACKSPACE, 1.5f),
            Key("", KeyboardKeyAction.SPACE, 4f),
            Key("↵", KeyboardKeyAction.ENTER, 1.5f)
        )
    )
    private val rowWeightTotals = rows.map { row -> row.sumOf { it.weight.toDouble() }.toFloat() }
    private val density = resources.displayMetrics.density
    private val keyTextSize = spToPx(tokens.typography.keyTextSize.toFloat())
    private val rowHeight = keyTextSize * 2f
    private val gap = tokens.shape.keySpacing.toFloat() * density
    private val preferredOverlayHeight = rowHeight * 2.5f
    private val preferredKeyboardHeight = rowHeight * rows.size + gap * (rows.size + 1)
    private val keyColor = ColorUtils.toArgbInt(tokens.colors.keyBackground)
    private val keyboardColor = ColorUtils.toArgbInt(tokens.colors.keyboardBackground)
    private val panelColor = ColorUtils.toArgbInt(tokens.colors.spanelSurface)
    private val textColor = ColorUtils.toArgbInt(tokens.colors.keyText)
    private val shapePaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = textColor
        textAlign = Paint.Align.CENTER
        typeface = android.graphics.Typeface.DEFAULT
    }
    private val panelBounds = RectF()
    private val regionBounds = Rect()
    private var overlayHeight = preferredOverlayHeight
    private var rowHeightPx = rowHeight
    private var gapPx = gap
    private var capturedTouch = false
    private var pressedRow = -1
    private var pressedKey = -1

    val keyboardTopInset: Int
        get() = overlayHeight.roundToInt()

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val desiredHeight = ceil(preferredOverlayHeight + preferredKeyboardHeight).toInt()
        val measuredWidth = resolveSize(resources.displayMetrics.widthPixels, widthMeasureSpec)
        val measuredHeight = resolveSize(desiredHeight, heightMeasureSpec)
        val scale = min(1f, measuredHeight.toFloat() / desiredHeight)
        overlayHeight = preferredOverlayHeight * scale
        rowHeightPx = rowHeight * scale
        gapPx = gap * scale
        setMeasuredDimension(measuredWidth, measuredHeight)
        updatePanelBounds(measuredWidth.toFloat())
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        shapePaint.color = keyboardColor
        canvas.drawRect(0f, overlayHeight, width.toFloat(), height.toFloat(), shapePaint)

        shapePaint.color = panelColor
        shapePaint.alpha = (tokens.spanel.alpha * 255).roundToInt()
        canvas.drawRoundRect(
            panelBounds,
            tokens.shape.keyRadius.toFloat() * density,
            tokens.shape.keyRadius.toFloat() * density,
            shapePaint
        )
        shapePaint.alpha = 255

        textPaint.textSize = keyTextSize
        for (rowIndex in rows.indices) {
            drawRow(canvas, rowIndex)
        }
    }

    fun fillTouchableRegion(region: Region, windowX: Int, windowY: Int) {
        region.setEmpty()
        regionBounds.set(windowX, windowY + keyboardTopInset, windowX + width, windowY + height)
        region.union(regionBounds)
        panelBounds.roundOut(regionBounds)
        regionBounds.offset(windowX, windowY)
        region.union(regionBounds)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                val hit = findKey(event.x, event.y)
                capturedTouch = panelBounds.contains(event.x, event.y) ||
                    keyboardBoundsContain(event.x, event.y)
                pressedRow = hit?.first ?: -1
                pressedKey = hit?.second ?: -1
                return capturedTouch
            }
            MotionEvent.ACTION_UP -> {
                val wasCaptured = capturedTouch
                val hit = findKey(event.x, event.y)
                if (hit != null && hit.first == pressedRow && hit.second == pressedKey) {
                    onKeyAction(rows[hit.first][hit.second].action)
                    performClick()
                }
                clearPressedKey()
                return wasCaptured
            }
            MotionEvent.ACTION_CANCEL -> {
                val wasCaptured = capturedTouch
                clearPressedKey()
                return wasCaptured
            }
        }
        return capturedTouch
    }

    override fun performClick(): Boolean {
        super.performClick()
        return true
    }

    private fun drawRow(canvas: Canvas, rowIndex: Int) {
        val row = rows[rowIndex]
        val totalWeight = rowWeightTotals[rowIndex]
        val horizontalPadding = gapPx
        val keySpace = width - horizontalPadding * 2f - gapPx * (row.size - 1)
        val rowTop = overlayHeight + gapPx + rowIndex * (rowHeightPx + gapPx)
        var left = horizontalPadding
        for (key in row) {
            val keyWidth = keySpace * key.weight / totalWeight
            val right = left + keyWidth
            shapePaint.color = keyColor
            canvas.drawRoundRect(
                left,
                rowTop,
                right,
                rowTop + rowHeightPx,
                tokens.shape.keyRadius.toFloat() * density,
                tokens.shape.keyRadius.toFloat() * density,
                shapePaint
            )
            if (key.label.isNotEmpty()) {
                textPaint.textSize = if (key.action == KeyboardKeyAction.ENTER) {
                    keyTextSize * 0.9f
                } else {
                    keyTextSize
                }
                canvas.drawText(
                    key.label,
                    (left + right) / 2f,
                    rowTop + (rowHeightPx - textPaint.ascent() - textPaint.descent()) / 2f,
                    textPaint
                )
            }
            left = right + gapPx
        }
    }

    private fun findKey(x: Float, y: Float): Pair<Int, Int>? {
        if (!keyboardBoundsContain(x, y)) return null
        val rowPitch = rowHeightPx + gapPx
        val rowIndex = ((y - overlayHeight - gapPx) / rowPitch).toInt()
        if (rowIndex !in rows.indices) return null
        val rowTop = overlayHeight + gapPx + rowIndex * rowPitch
        if (y < rowTop || y >= rowTop + rowHeightPx) return null

        val row = rows[rowIndex]
        val totalWeight = rowWeightTotals[rowIndex]
        val keySpace = width - gapPx * 2f - gapPx * (row.size - 1)
        var left = gapPx
        for (keyIndex in row.indices) {
            val right = left + keySpace * row[keyIndex].weight / totalWeight
            if (x >= left && x <= right) return rowIndex to keyIndex
            left = right + gapPx
        }
        return null
    }

    private fun keyboardBoundsContain(x: Float, y: Float): Boolean =
        x >= 0f && x < width && y >= overlayHeight && y < height

    private fun updatePanelBounds(viewWidth: Float) {
        val horizontalMargin = gapPx * 3f
        val top = gapPx * 2f
        val bottom = min(top + rowHeightPx * 1.5f, overlayHeight - gapPx)
        panelBounds.set(horizontalMargin, top, viewWidth - horizontalMargin, bottom)
    }

    private fun clearPressedKey() {
        capturedTouch = false
        pressedRow = -1
        pressedKey = -1
    }

    private fun spToPx(value: Float): Float =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, value, resources.displayMetrics)
}
