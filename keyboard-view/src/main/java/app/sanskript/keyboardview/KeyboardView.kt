package app.sanskript.keyboardview

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.util.TypedValue
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.view.WindowInsets
import app.sanskript.ime.InputTarget
import app.sanskript.keyboardlayouts.KeyboardLayout
import app.sanskript.keyboardlayouts.LayoutKey
import app.sanskript.theme.ColorUtils
import app.sanskript.theme.ThemeTokens
import kotlin.math.roundToInt

/** Vertical keyboard presets specified by the keyboard UI contract. */
enum class KeyboardPreset {
    COMFORT,
    BALANCED,
    MINIMAL,
    FOCUS
}

/**
 * Measured keyboard stack dimensions in density-independent pixels using relative proportions and dynamic height ratios.
 *
 * @property stackHeightDp Total height for the selected preset based on screen height ratio.
 * @property letterKeyWidthDp Letter-key width after padding and gaps.
 * @property rowTopsDp Top positions for each of the nine rows.
 * @property visibleRows Row indexes visible in the selected preset.
 */
data class KeyboardStackMeasurement(
    val stackHeightDp: Double,
    val letterKeyWidthDp: Double,
    val rowTopsDp: List<Double>,
    val visibleRows: List<Int>
)

/** Pure geometry calculations shared by measurement and its JVM tests using relative proportions and dynamic height ratios. */
object KeyboardStackGeometry {
    /** Measures the 9-row stack for a width, height, and preset using dynamic height ratios and relative proportions (agent_spec.yaml). */
    fun measure(widthDp: Double, heightDp: Double = 0.0, preset: KeyboardPreset, tokens: ThemeTokens): KeyboardStackMeasurement {
        require(widthDp.isFinite() && widthDp > 0.0) { "widthDp must be finite and positive" }

        val baseStackHeight = if (heightDp > 0.0) {
            when (preset) {
                KeyboardPreset.COMFORT -> heightDp * 0.38
                KeyboardPreset.BALANCED -> heightDp * 0.35
                KeyboardPreset.MINIMAL -> heightDp * 0.31
                KeyboardPreset.FOCUS -> heightDp * 0.27
            }
        } else {
            val geometry = tokens.keyboardGeometry
            val hiddenRows = when (preset) {
                KeyboardPreset.COMFORT -> emptySet()
                KeyboardPreset.BALANCED -> setOf(1)
                KeyboardPreset.MINIMAL -> setOf(0, 1)
                KeyboardPreset.FOCUS -> setOf(0, 1, 2)
            }
            var h = geometry.handleStripHeight + geometry.bottomPadding
            geometry.rowHeights.forEachIndexed { index, height ->
                if (index !in hiddenRows) h += height
                if (index < geometry.rowGaps.size) h += geometry.rowGaps[index]
            }
            h
        }

        val geometry = tokens.keyboardGeometry
        val hiddenRows = when (preset) {
            KeyboardPreset.COMFORT -> emptySet()
            KeyboardPreset.BALANCED -> setOf(1)
            KeyboardPreset.MINIMAL -> setOf(0, 1)
            KeyboardPreset.FOCUS -> setOf(0, 1, 2)
        }

        val rowTops = ArrayList<Double>(ROW_COUNT)
        var top = geometry.handleStripHeight

        val totalRowHeights = geometry.rowHeights.mapIndexed { index, h -> if (index in hiddenRows) 0.0 else h }.sum()
        val totalGaps = geometry.rowGaps.sum()
        val contentHeight = baseStackHeight - geometry.handleStripHeight - geometry.bottomPadding
        val scale = if (totalRowHeights > 0.0) (contentHeight - totalGaps).coerceAtLeast(100.0) / totalRowHeights else 1.0

        geometry.rowHeights.forEachIndexed { index, height ->
            rowTops.add(top)
            val effectiveHeight = if (index in hiddenRows) 0.0 else height * scale
            if (index !in hiddenRows) top += effectiveHeight
            if (index < geometry.rowGaps.size) top += geometry.rowGaps[index]
        }

        val keyWidth = (
            widthDp - 2.0 * geometry.sidePadding -
                (geometry.letterColumns - 1) * tokens.shape.keySpacing
            ) / geometry.letterColumns
        require(keyWidth > 0.0) { "widthDp is too small for keyboard padding and key gaps" }

        return KeyboardStackMeasurement(
            stackHeightDp = baseStackHeight,
            letterKeyWidthDp = keyWidth,
            rowTopsDp = rowTops,
            visibleRows = (0 until ROW_COUNT).filterNot(hiddenRows::contains)
        )
    }

    /** Adds the device navigation inset below the measured keyboard stack. */
    fun totalHeightPx(stackHeightDp: Double, density: Float, bottomInsetPx: Int): Int {
        require(stackHeightDp.isFinite() && stackHeightDp > 0.0) {
            "stackHeightDp must be finite and positive"
        }
        require(density.isFinite() && density > 0f) { "density must be finite and positive" }
        require(bottomInsetPx >= 0) { "bottomInsetPx must not be negative" }
        return (stackHeightDp * density).roundToInt() + bottomInsetPx
    }

    private const val ROW_COUNT = 9
}

internal enum class BottomRowLongPressAction {
    SHOW_IME_PICKER
}

internal fun resolveBottomRowLongPressAction(
    keyIndex: Int,
    isLongPress: Boolean
): BottomRowLongPressAction? =
    if (keyIndex == 1 && isLongPress) BottomRowLongPressAction.SHOW_IME_PICKER else null

/**
 * Draws the nine keyboard rows using theme tokens and parsed letter geometry with dynamic height ratios.
 *
 * @param context Android view context.
 * @param tokens Active theme tokens for colors, sizes, and typography.
 * @param layout Parsed layout from the `:keyboard-layouts` module.
 * @param onShowImePicker Opens the system input-method picker.
 * @param preset Visible-row preset.
 */
class KeyboardView(
    context: Context,
    private val tokens: ThemeTokens,
    private val layout: KeyboardLayout,
    private val inputTarget: InputTarget,
    private val onShowImePicker: () -> Unit,
    private var preset: KeyboardPreset = KeyboardPreset.COMFORT
) : View(context) {
    private val toolbarGlyphs = listOf("☰", "▣", "✦", "◎", "♩")
    private val editorialGlyphs = listOf("↶", "↷", "⛶", "✂", "⧉", "▣", "Aa", "⌕", "B", "I", "›")
    private val numberLabels = (1..10).map { if (it == 10) "0" else it.toString() }
    private val bottomLabels = listOf("123", "☺", ",", "", ".", "↵")
    private val bottomWeights = listOf(1.4f, 1.2f, 1f, 3.8f, 1f, 1.6f)
    private val bottomWeightTotal = bottomWeights.sum()
    private val density = resources.displayMetrics.density
    private val geometry = tokens.keyboardGeometry
    private val keyPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { textAlign = Paint.Align.CENTER }
    private val keyColor = ColorUtils.toArgbInt(tokens.colors.keyBackground)
    private val functionColor = ColorUtils.toArgbInt(tokens.colors.functionKeyBackground)
    private val keyboardColor = ColorUtils.toArgbInt(tokens.colors.keyboardBackground)
    private val toolbarColor = ColorUtils.toArgbInt(tokens.colors.toolbarBackground)
    private val suggestionColor = ColorUtils.toArgbInt(tokens.colors.suggestionBackground)
    private val keyTextColor = ColorUtils.toArgbInt(tokens.colors.keyText)
    private val iconColor = ColorUtils.toArgbInt(tokens.colors.toolbarIcon)
    private val secondaryTextColor = ColorUtils.toArgbInt(tokens.colors.keySecondaryText)
    private val keyRadiusPx = (tokens.shape.keyRadius * density).toFloat()
    private var measurement = KeyboardStackGeometry.measure(
        (resources.displayMetrics.widthPixels / density).toDouble(),
        (resources.displayMetrics.heightPixels / density).toDouble(),
        preset,
        tokens
    )
    private var touchDownRow = -1
    private var navigationInsetBottomPx = 0
    private val touchHandler = Handler(Looper.getMainLooper())
    private var pressedBottomKeyIndex = -1
    private var imePickerLongPressTriggered = false
    private val imePickerLongPress = Runnable {
        val action = resolveBottomRowLongPressAction(pressedBottomKeyIndex, isLongPress = true)
        if (touchDownRow == 7 && action == BottomRowLongPressAction.SHOW_IME_PICKER) {
            imePickerLongPressTriggered = true
            onShowImePicker()
        }
    }

    /** Top inset of the key rows, below the toolbar and suggestion rows, in pixels. */
    val keyboardRowsTopInsetPx: Int
        get() = (measurement.rowTopsDp[3] * density).roundToInt()

    override fun onApplyWindowInsets(insets: WindowInsets): WindowInsets {
        val navigationInsets = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val type = WindowInsets.Type.navigationBars()
            maxOf(
                insets.getInsets(type).bottom,
                insets.getInsetsIgnoringVisibility(type).bottom
            )
        } else {
            @Suppress("DEPRECATION")
            insets.systemWindowInsetBottom
        }
        if (navigationInsetBottomPx != navigationInsets) {
            navigationInsetBottomPx = navigationInsets
            requestLayout()
        }
        return super.onApplyWindowInsets(insets)
    }

    init {
        require(layout.rows.size >= 3) { "Keyboard layout must provide three letter rows" }
    }

    /** Changes the visible-row preset and remeasures the stack. */
    fun setPreset(value: KeyboardPreset) {
        if (preset == value) return
        preset = value
        requestLayout()
        invalidate()
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val widthPx = resolveSize(resources.displayMetrics.widthPixels, widthMeasureSpec)
        val heightPx = resolveSize(resources.displayMetrics.heightPixels, heightMeasureSpec)
        measurement = KeyboardStackGeometry.measure(
            (widthPx / density).toDouble(),
            (heightPx / density).toDouble(),
            preset,
            tokens
        )
        val heightPxCalculated = KeyboardStackGeometry.totalHeightPx(
            measurement.stackHeightDp,
            density,
            navigationInsetBottomPx
        )
        setMeasuredDimension(widthPx, resolveSize(heightPxCalculated, heightMeasureSpec))
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        canvas.drawColor(keyboardColor)
        drawHandle(canvas)
        var visibleIndex = 0
        while (visibleIndex < measurement.visibleRows.size) {
            val rowIndex = measurement.visibleRows[visibleIndex]
            val top = (measurement.rowTopsDp[rowIndex] * density).toFloat()
            val height = (geometry.rowHeights[rowIndex] * density).toFloat()
            drawRow(canvas, rowIndex, top, height)
            visibleIndex++
        }
    }

    override fun onDetachedFromWindow() {
        touchHandler.removeCallbacks(imePickerLongPress)
        super.onDetachedFromWindow()
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                touchDownRow = rowAtY(event.y)
                pressedBottomKeyIndex = if (touchDownRow == 7) bottomRowIndexAt(event.x) else -1
                imePickerLongPressTriggered = false
                if (resolveBottomRowLongPressAction(
                        pressedBottomKeyIndex,
                        isLongPress = true
                    ) != null
                ) {
                    touchHandler.postDelayed(
                        imePickerLongPress,
                        ViewConfiguration.getLongPressTimeout().toLong()
                    )
                }
                return true
            }
            MotionEvent.ACTION_MOVE -> {
                if (touchDownRow == 7 &&
                    (rowAtY(event.y) != 7 || bottomRowIndexAt(event.x) != pressedBottomKeyIndex)
                ) {
                    touchHandler.removeCallbacks(imePickerLongPress)
                }
                return true
            }
            MotionEvent.ACTION_UP -> {
                touchHandler.removeCallbacks(imePickerLongPress)
                if (!imePickerLongPressTriggered &&
                    touchDownRow >= 0 &&
                    touchDownRow == rowAtY(event.y)
                ) {
                    dispatchInputAt(event.x, event.y)
                    performClick()
                }
                touchDownRow = -1
                pressedBottomKeyIndex = -1
                return true
            }
            MotionEvent.ACTION_CANCEL -> {
                touchHandler.removeCallbacks(imePickerLongPress)
                touchDownRow = -1
                pressedBottomKeyIndex = -1
                imePickerLongPressTriggered = false
                return true
            }
        }
        return true
    }

    override fun performClick(): Boolean {
        super.performClick()
        return true
    }

    private fun dispatchInputAt(x: Float, y: Float) {
        val row = rowAtY(y)
        when (row) {
            3 -> dispatchNumber(x)
            4, 5, 6 -> dispatchLetter(row, x)
            7 -> dispatchBottomRow(x)
        }
    }

    private fun rowAtY(y: Float): Int {
        var index = 0
        while (index < measurement.visibleRows.size) {
            val row = measurement.visibleRows[index]
            val top = (measurement.rowTopsDp[row] * density).toFloat()
            val bottom = top + (geometry.rowHeights[row] * density).toFloat()
            if (y >= top && y < bottom) return row
            index++
        }
        return -1
    }

    private fun dispatchNumber(x: Float) {
        val side = (geometry.sidePadding * density).toFloat()
        val gap = (tokens.shape.keySpacing * density).toFloat()
        val keyWidth = (measurement.letterKeyWidthDp * density).toFloat()
        var index = 0
        while (index < numberLabels.size) {
            val left = side + index * (keyWidth + gap)
            if (x >= left && x < left + keyWidth) {
                inputTarget.sendText(numberLabels[index])
                return
            }
            index++
        }
    }

    private fun dispatchLetter(row: Int, x: Float) {
        val rowIndex = row - 4
        val keys = layout.rows[rowIndex]
        val side = (geometry.sidePadding * density).toFloat()
        val gap = (tokens.shape.keySpacing * density).toFloat()
        val unitWidth = if (row == 6) shiftLetterUnitWidth() else {
            (measurement.letterKeyWidthDp * density).toFloat()
        }
        var index = 0
        while (index < keys.size) {
            val key = keys[index]
            val left = side + key.x.toFloat() * unitWidth + (index + if (row == 6) 1 else 0) * gap
            val keyWidth = key.width.toFloat() * unitWidth
            if (x >= left && x < left + keyWidth) {
                inputTarget.sendText(key.label)
                return
            }
            index++
        }
        if (row == 6) {
            val left = side + 8.5f * unitWidth + (keys.size + 1) * gap
            if (x >= left && x < left + 1.5f * unitWidth) inputTarget.deleteBackward()
        }
    }

    private fun dispatchBottomRow(x: Float) {
        when (bottomRowIndexAt(x)) {
            2 -> inputTarget.sendText(",")
            3 -> inputTarget.commitSpace()
            4 -> inputTarget.sendText(".")
            5 -> inputTarget.commitEnter()
        }
    }

    private fun bottomRowIndexAt(x: Float): Int {
        val gap = (tokens.shape.keySpacing * density).toFloat()
        val side = (geometry.sidePadding * density).toFloat()
        val unitWidth = (width - 2f * side - (bottomLabels.size - 1) * gap) / bottomWeightTotal
        var left = side
        var index = 0
        while (index < bottomLabels.size) {
            val keyWidth = bottomWeights[index] * unitWidth
            if (x >= left && x < left + keyWidth) {
                return index
            }
            left += keyWidth + gap
            index++
        }
        return -1
    }

    private fun shiftLetterUnitWidth(): Float =
        (
            (width / density - 2.0 * geometry.sidePadding - 8.0 * tokens.shape.keySpacing) /
                geometry.letterColumns * density
            ).toFloat()

    private fun drawHandle(canvas: Canvas) {
        val centerY = (geometry.handleStripHeight * density / 2.0).toFloat()
        val handleWidth = (geometry.handleWidth * density).toFloat()
        val handleHeight = (geometry.handleThickness * density).toFloat()
        keyPaint.color = secondaryTextColor
        canvas.drawRoundRect(
            width / 2f - handleWidth / 2f,
            centerY - handleHeight / 2f,
            width / 2f + handleWidth / 2f,
            centerY + handleHeight / 2f,
            keyRadiusPx,
            keyRadiusPx,
            keyPaint
        )
    }

    private fun drawRow(canvas: Canvas, index: Int, top: Float, height: Float) {
        when (index) {
            0 -> drawGlyphRow(canvas, top, height, toolbarGlyphs, toolbarColor, true)
            1 -> drawGlyphRow(
                canvas,
                top,
                height,
                editorialGlyphs,
                toolbarColor,
                true
            )
            2 -> drawSuggestionRow(canvas, top, height)
            3 -> drawKeyRow(canvas, top, height, numberLabels)
            4 -> drawLayoutRow(canvas, top, height, layout.rows[0])
            5 -> drawLayoutRow(canvas, top, height, layout.rows[1])
            6 -> drawShiftLetterRow(canvas, top, height, layout.rows[2])
            7 -> drawBottomRow(canvas, top, height)
            8 -> drawArrowRow(canvas, top, height)
        }
    }

    private fun drawGlyphRow(
        canvas: Canvas,
        top: Float,
        height: Float,
        glyphs: List<String>,
        background: Int,
        compact: Boolean
    ) {
        drawRowBackground(canvas, top, height, background)
        val side = (geometry.sidePadding * density).toFloat()
        val slotWidth = (width - 2f * side) / glyphs.size
        textPaint.color = iconColor
        textPaint.textSize = (
            if (compact) geometry.compactIconSize else geometry.iconSize
            ).toFloat() * density
        glyphs.forEachIndexed { index, glyph ->
            drawCenteredText(canvas, glyph, side + (index + 0.5f) * slotWidth, top, height)
        }
    }

    private fun drawSuggestionRow(canvas: Canvas, top: Float, height: Float) {
        drawRowBackground(canvas, top, height, suggestionColor)
        val side = (geometry.sidePadding * density).toFloat()
        val gap = (tokens.shape.keySpacing * density).toFloat()
        val slotWidth = (width - 2f * side - 2f * gap) / 3f
        for (index in 0 until 3) {
            val centerX = side + index * (slotWidth + gap) + slotWidth / 2f
            keyPaint.color = keyColor
            canvas.drawRoundRect(
                centerX - slotWidth * 0.4f,
                top + height * 0.2f,
                centerX + slotWidth * 0.4f,
                top + height * 0.8f,
                keyRadiusPx,
                keyRadiusPx,
                keyPaint
            )
        }
    }

    private fun drawKeyRow(canvas: Canvas, top: Float, height: Float, labels: List<String>) {
        val side = (geometry.sidePadding * density).toFloat()
        val gap = (tokens.shape.keySpacing * density).toFloat()
        val unitWidth = (measurement.letterKeyWidthDp * density).toFloat()
        labels.forEachIndexed { index, label ->
            drawKey(
                canvas,
                side + index * (unitWidth + gap),
                top,
                unitWidth,
                height,
                label
            )
        }
    }

    private fun drawLayoutRow(
        canvas: Canvas,
        top: Float,
        height: Float,
        keys: List<LayoutKey>
    ) {
        val side = (geometry.sidePadding * density).toFloat()
        val gap = (tokens.shape.keySpacing * density).toFloat()
        val unitWidth = (measurement.letterKeyWidthDp * density).toFloat()
        keys.forEachIndexed { index, key ->
            val left = side + key.x.toFloat() * unitWidth + index * gap
            drawKey(canvas, left, top, key.width.toFloat() * unitWidth, height, key.label)
        }
    }

    private fun drawShiftLetterRow(canvas: Canvas, top: Float, height: Float, keys: List<LayoutKey>) {
        val side = (geometry.sidePadding * density).toFloat()
        val gap = (tokens.shape.keySpacing * density).toFloat()
        val unitWidth = shiftLetterUnitWidth()
        drawKey(canvas, side, top, 1.5f * unitWidth, height, "⇧", true, geometry.iconSize)
        keys.forEachIndexed { index, key ->
            val left = side + key.x.toFloat() * unitWidth + (index + 1) * gap
            drawKey(canvas, left, top, key.width.toFloat() * unitWidth, height, key.label)
        }
        drawKey(
            canvas,
            side + 8.5f * unitWidth + (keys.size + 1) * gap,
            top,
            1.5f * unitWidth,
            height,
            "⌫",
            true,
            geometry.iconSize
        )
    }

    private fun drawBottomRow(canvas: Canvas, top: Float, height: Float) {
        val gap = (tokens.shape.keySpacing * density).toFloat()
        val side = (geometry.sidePadding * density).toFloat()
        val unitWidth = (width - 2f * side - (bottomLabels.size - 1) * gap) / bottomWeightTotal
        var left = side
        bottomLabels.forEachIndexed { index, label ->
            val keyWidth = bottomWeights[index] * unitWidth
            drawKey(
                canvas,
                left,
                top,
                keyWidth,
                height,
                label,
                index == 0 || index == 1 || index == 5,
                if (index == 1 || index == 5) geometry.iconSize else tokens.typography.keyTextSize
            )
            left += keyWidth + gap
        }
    }

    private fun drawArrowRow(canvas: Canvas, top: Float, height: Float) {
        val side = (geometry.sidePadding * density).toFloat()
        val unitWidth = (
            (width / density - 2.0 * geometry.sidePadding) / geometry.letterColumns * density
            ).toFloat()
        drawKey(canvas, side, top, 1.6f * unitWidth, height, "◀", true, geometry.iconSize)
        drawKey(
            canvas,
            side + 8.4f * unitWidth,
            top,
            1.6f * unitWidth,
            height,
            "▶",
            true,
            geometry.iconSize
        )
    }

    private fun drawKey(
        canvas: Canvas,
        left: Float,
        top: Float,
        keyWidth: Float,
        keyHeight: Float,
        label: String,
        function: Boolean = false,
        labelTextSizeSp: Double = tokens.typography.keyTextSize
    ) {
        keyPaint.color = if (function) functionColor else keyColor
        canvas.drawRoundRect(
            left,
            top,
            left + keyWidth,
            top + keyHeight,
            keyRadiusPx,
            keyRadiusPx,
            keyPaint
        )
        if (label.isNotEmpty()) {
            textPaint.color = keyTextColor
            textPaint.textSize = TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_SP,
                labelTextSizeSp.toFloat(),
                resources.displayMetrics
            )
            drawCenteredText(canvas, label, left + keyWidth / 2f, top, keyHeight)
        }
    }

    private fun drawRowBackground(canvas: Canvas, top: Float, height: Float, color: Int) {
        keyPaint.color = color
        canvas.drawRect(0f, top, width.toFloat(), top + height, keyPaint)
    }

    private fun drawCenteredText(canvas: Canvas, text: String, centerX: Float, top: Float, height: Float) {
        canvas.drawText(
            text,
            centerX,
            top + (height - textPaint.ascent() - textPaint.descent()) / 2f,
            textPaint
        )
    }
}
