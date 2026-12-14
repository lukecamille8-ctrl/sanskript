package app.sanskript.keyboardview

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.util.TypedValue
import android.view.HapticFeedbackConstants
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.view.WindowInsets
import android.view.WindowManager
import app.sanskript.ime.InputTarget
import app.sanskript.keyboardlayouts.KeyboardLayout
import app.sanskript.keyboardlayouts.LayoutKey
import app.sanskript.keyboardview.longpress.LongPressPopup
import app.sanskript.keyboardview.longpress.NumberAlternatives
import app.sanskript.keyboardview.longpress.NumberContext
import app.sanskript.theme.ColorUtils
import app.sanskript.theme.ThemeTokens
import kotlin.math.hypot
import kotlin.math.roundToInt

/**
 * Bottom-row key widths in key units: symbols `#`, Symbol Hub, `,`, space, `.`, Enter.
 * Enter is 1.9 units so the primary action is easier to hit, with a larger drawn return mark; space keeps 3.5.
 */
internal val bottomRowWeights: List<Float> = listOf(1.4f, 1.2f, 1f, 3.5f, 1f, 1.9f)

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
 * @property rowHeightsDp Measured heights for each of the nine rows (0.0 when hidden).
 * @property visibleRows Row indexes visible in the selected preset.
 * @property handleStripHeightDp Scaled handle-strip height.
 * @property sidePaddingDp Scaled horizontal side padding.
 * @property keySpacingDp Scaled horizontal gap between keys.
 * @property bottomPaddingDp Scaled bottom padding after the last visible row.
 * @property contentStartDp Horizontal start offset inside left window insets and side padding.
 * @property contentWidthDp Drawable horizontal span inside window insets and side padding.
 * @property verticalScale Vertical scale factor applied relative to baseline theme geometry.
 * @property isLandscape Whether the keyboard was measured in a landscape container.
 */
data class KeyboardStackMeasurement(
    val stackHeightDp: Double,
    val letterKeyWidthDp: Double,
    val rowTopsDp: List<Double>,
    val rowHeightsDp: List<Double>,
    val visibleRows: List<Int>,
    val handleStripHeightDp: Double,
    val sidePaddingDp: Double,
    val keySpacingDp: Double,
    val bottomPaddingDp: Double,
    val contentStartDp: Double,
    val contentWidthDp: Double,
    val verticalScale: Double,
    val isLandscape: Boolean
)

/** Pure geometry and touch hit-test calculations shared by measurement and JVM tests. */
object KeyboardStackGeometry {
    /** Android minimum accessible touch target dimension in dp. */
    const val MIN_TOUCH_TARGET_DP = 48.0

    private const val REFERENCE_WIDTH_DP = 411.0
    private const val ROW_COUNT = 9

    /**
     * Measures the 9-row stack for a width, height, preset, and optional horizontal insets
     * using dynamic height ratios and relative screen-percentage proportions.
     */
    fun measure(
        widthDp: Double,
        heightDp: Double = 0.0,
        preset: KeyboardPreset,
        tokens: ThemeTokens,
        leftInsetDp: Double = 0.0,
        rightInsetDp: Double = 0.0
    ): KeyboardStackMeasurement {
        require(widthDp.isFinite() && widthDp > 0.0) { "widthDp must be finite and positive" }
        require(heightDp.isFinite() && heightDp >= 0.0) { "heightDp must be finite and non-negative" }
        require(leftInsetDp.isFinite() && leftInsetDp >= 0.0) { "leftInsetDp must be finite and non-negative" }
        require(rightInsetDp.isFinite() && rightInsetDp >= 0.0) { "rightInsetDp must be finite and non-negative" }

        val geometry = tokens.keyboardGeometry
        require(geometry.rowHeights.size == ROW_COUNT && geometry.rowGaps.size == ROW_COUNT - 1) {
            "Theme geometry must define nine row heights and eight row gaps"
        }
        require(geometry.rowHeights.all { it.isFinite() && it >= 0.0 }) {
            "Theme row heights must be finite and non-negative"
        }
        require(geometry.rowGaps.all { it.isFinite() && it >= 0.0 }) {
            "Theme row gaps must be finite and non-negative"
        }
        require(tokens.shape.keySpacing.isFinite() && tokens.shape.keySpacing >= 0.0) {
            "Theme key spacing must be finite and non-negative"
        }

        val usableWidthDp = widthDp - leftInsetDp - rightInsetDp
        require(usableWidthDp > 0.0) { "widthDp must exceed horizontal window insets" }

        val isLandscape = heightDp > 0.0 && widthDp > heightDp
        val baseHiddenRows = when (preset) {
            KeyboardPreset.COMFORT -> emptySet()
            KeyboardPreset.BALANCED -> setOf(1)
            KeyboardPreset.MINIMAL -> setOf(0, 1)
            KeyboardPreset.FOCUS -> setOf(0, 1, 2)
        }
        val hiddenRows = if (isLandscape) {
            baseHiddenRows + setOf(0, 1, 8)
        } else {
            baseHiddenRows
        }

        val lastVisibleRow = (ROW_COUNT - 1 downTo 0).firstOrNull { it !in hiddenRows } ?: -1
        var baselineStackHeight = geometry.handleStripHeight + geometry.bottomPadding
        for (index in 0 until ROW_COUNT) {
            if (index !in hiddenRows) {
                baselineStackHeight += geometry.rowHeights[index]
            }
            if (index < geometry.rowGaps.size && index < lastVisibleRow) {
                baselineStackHeight += geometry.rowGaps[index]
            }
        }

        val stackHeightDp = if (heightDp > 0.0) {
            val ratio = if (isLandscape) {
                when (preset) {
                    KeyboardPreset.COMFORT -> 0.50
                    KeyboardPreset.BALANCED -> 0.46
                    KeyboardPreset.MINIMAL -> 0.42
                    KeyboardPreset.FOCUS -> 0.38
                }
            } else {
                when (preset) {
                    KeyboardPreset.COMFORT -> 0.38
                    KeyboardPreset.BALANCED -> 0.35
                    KeyboardPreset.MINIMAL -> 0.31
                    KeyboardPreset.FOCUS -> 0.27
                }
            }
            heightDp * ratio
        } else {
            baselineStackHeight
        }

        val verticalScale = if (heightDp > 0.0 && baselineStackHeight > 0.0) {
            stackHeightDp / baselineStackHeight
        } else {
            1.0
        }
        val horizontalScale = if (heightDp > 0.0) usableWidthDp / REFERENCE_WIDTH_DP else 1.0
        val sidePaddingDp = geometry.sidePadding * horizontalScale
        val keySpacingDp = tokens.shape.keySpacing * horizontalScale
        val handleStripHeightDp = geometry.handleStripHeight * verticalScale
        val bottomPaddingDp = geometry.bottomPadding * verticalScale

        val rowTops = ArrayList<Double>(ROW_COUNT)
        val rowHeights = ArrayList<Double>(ROW_COUNT)
        var top = handleStripHeightDp

        for (index in 0 until ROW_COUNT) {
            rowTops.add(top)
            val rowHeight = if (index in hiddenRows) 0.0 else geometry.rowHeights[index] * verticalScale
            rowHeights.add(rowHeight)
            top += rowHeight
            if (index < geometry.rowGaps.size && index < lastVisibleRow) {
                top += geometry.rowGaps[index] * verticalScale
            }
        }

        val contentWidthDp = usableWidthDp - 2.0 * sidePaddingDp
        val keyWidth = (contentWidthDp - (geometry.letterColumns - 1) * keySpacingDp) / geometry.letterColumns
        require(keyWidth > 0.0) { "widthDp is too small for keyboard padding and key gaps" }

        return KeyboardStackMeasurement(
            stackHeightDp = stackHeightDp,
            letterKeyWidthDp = keyWidth,
            rowTopsDp = rowTops,
            rowHeightsDp = rowHeights,
            visibleRows = (0 until ROW_COUNT).filterNot(hiddenRows::contains),
            handleStripHeightDp = handleStripHeightDp,
            sidePaddingDp = sidePaddingDp,
            keySpacingDp = keySpacingDp,
            bottomPaddingDp = bottomPaddingDp,
            contentStartDp = leftInsetDp + sidePaddingDp,
            contentWidthDp = contentWidthDp,
            verticalScale = verticalScale,
            isLandscape = isLandscape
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

    /**
     * Resolves a vertical touch coordinate in dp to a visible row index with zero dead gaps
     * between adjacent rows and expanded minimum touch bounds up to [MIN_TOUCH_TARGET_DP].
     */
    fun rowAtYDp(yDp: Double, measurement: KeyboardStackMeasurement): Int {
        val visible = measurement.visibleRows
        if (visible.isEmpty() || !yDp.isFinite()) return -1
        val count = visible.size
        var index = 0
        while (index < count) {
            val row = visible[index]
            val rowTop = measurement.rowTopsDp[row]
            val rowHeight = measurement.rowHeightsDp[row]
            val rowBottom = rowTop + rowHeight
            val rowCenter = rowTop + rowHeight / 2.0

            val topBound = if (index == 0) {
                minOf(rowTop, rowCenter - MIN_TOUCH_TARGET_DP / 2.0).coerceAtLeast(0.0)
            } else {
                val prevRow = visible[index - 1]
                val prevBottom = measurement.rowTopsDp[prevRow] + measurement.rowHeightsDp[prevRow]
                (prevBottom + rowTop) / 2.0
            }

            val bottomBound = if (index == count - 1) {
                maxOf(rowBottom, rowCenter + MIN_TOUCH_TARGET_DP / 2.0)
                    .coerceAtMost(measurement.stackHeightDp)
                    .coerceAtLeast(rowBottom)
            } else {
                val nextRow = visible[index + 1]
                val nextTop = measurement.rowTopsDp[nextRow]
                (rowBottom + nextTop) / 2.0
            }

            if (yDp >= topBound && yDp < bottomBound) return row
            index++
        }
        return -1
    }

    /** Returns the shift-row letter unit width in dp matching visual rendering. */
    fun shiftLetterUnitWidthDp(measurement: KeyboardStackMeasurement, letterColumns: Int): Double =
        (measurement.contentWidthDp - 8.0 * measurement.keySpacingDp) / letterColumns

    /** Returns the arrow-row unit width in dp matching visual rendering. */
    fun arrowRowUnitWidthDp(measurement: KeyboardStackMeasurement, letterColumns: Int): Double =
        (measurement.contentWidthDp - measurement.keySpacingDp) / letterColumns

    /** Hit-tests a uniform key row (numbers) with midpoint partitioning and no dead gaps. */
    fun numberKeyIndexAtDp(xDp: Double, measurement: KeyboardStackMeasurement, keyCount: Int): Int {
        if (keyCount <= 0 || !xDp.isFinite()) return -1
        val minX = measurement.contentStartDp - measurement.sidePaddingDp
        val maxX = measurement.contentStartDp + measurement.contentWidthDp + measurement.sidePaddingDp
        if (xDp < minX || xDp >= maxX) return -1

        val keyWidth = measurement.letterKeyWidthDp
        val pitch = keyWidth + measurement.keySpacingDp
        var index = 0
        while (index < keyCount) {
            val left = measurement.contentStartDp + index * pitch
            val right = left + keyWidth
            val hitLeft = if (index == 0) minX else (left - measurement.keySpacingDp / 2.0)
            val hitRight = if (index == keyCount - 1) maxX else (right + measurement.keySpacingDp / 2.0)
            if (xDp >= hitLeft && xDp < hitRight) return index
            index++
        }
        return -1
    }

    /**
     * Hit-tests a letter row with midpoint partitioning and no dead gaps.
     * For the shift row (row 6), returns `-1` for Shift, `0 until keys.size` for letters,
     * and `keys.size` for Delete.
     */
    fun letterKeyIndexAtDp(
        xDp: Double,
        row: Int,
        keys: List<LayoutKey>,
        measurement: KeyboardStackMeasurement,
        letterColumns: Int
    ): Int {
        if (keys.isEmpty() || !xDp.isFinite()) return -1
        val minX = measurement.contentStartDp - measurement.sidePaddingDp
        val maxX = measurement.contentStartDp + measurement.contentWidthDp + measurement.sidePaddingDp
        if (xDp < minX || xDp >= maxX) return -1

        val gap = measurement.keySpacingDp
        if (row == 6) {
            val unitWidth = shiftLetterUnitWidthDp(measurement, letterColumns)
            val shiftLeft = measurement.contentStartDp
            val shiftRight = shiftLeft + 1.5 * unitWidth
            val deleteLeft = measurement.contentStartDp + 8.5 * unitWidth + (keys.size + 1) * gap
            val deleteRight = deleteLeft + 1.5 * unitWidth

            val firstLetterLeft = measurement.contentStartDp + keys[0].x * unitWidth + gap
            val shiftHitRight = (shiftRight + firstLetterLeft) / 2.0
            if (xDp < shiftHitRight) return -1

            var index = 0
            while (index < keys.size) {
                val key = keys[index]
                val left = measurement.contentStartDp + key.x * unitWidth + (index + 1) * gap
                val right = left + key.width * unitWidth
                val nextLeft = if (index == keys.size - 1) {
                    deleteLeft
                } else {
                    measurement.contentStartDp + keys[index + 1].x * unitWidth + (index + 2) * gap
                }
                val hitRight = (right + nextLeft) / 2.0
                if (xDp < hitRight) return index
                index++
            }
            return if (xDp < maxX.coerceAtLeast(deleteRight)) keys.size else -1
        }

        val unitWidth = measurement.letterKeyWidthDp
        var index = 0
        while (index < keys.size) {
            val key = keys[index]
            val left = measurement.contentStartDp + key.x * unitWidth + index * gap
            val right = left + key.width * unitWidth
            val hitLeft = if (index == 0) minX else {
                val prev = keys[index - 1]
                val prevRight = measurement.contentStartDp + prev.x * unitWidth + (index - 1) * gap + prev.width * unitWidth
                (prevRight + left) / 2.0
            }
            val hitRight = if (index == keys.size - 1) maxX else {
                val next = keys[index + 1]
                val nextLeft = measurement.contentStartDp + next.x * unitWidth + (index + 1) * gap
                (right + nextLeft) / 2.0
            }
            if (xDp >= hitLeft && xDp < hitRight) return index
            index++
        }
        return -1
    }

    /** Hit-tests the weighted bottom row with midpoint partitioning and no dead gaps. */
    fun bottomRowIndexAtDp(
        xDp: Double,
        weights: List<Float>,
        measurement: KeyboardStackMeasurement
    ): Int {
        if (weights.isEmpty() || !xDp.isFinite()) return -1
        val minX = measurement.contentStartDp - measurement.sidePaddingDp
        val maxX = measurement.contentStartDp + measurement.contentWidthDp + measurement.sidePaddingDp
        if (xDp < minX || xDp >= maxX) return -1

        val gap = measurement.keySpacingDp
        var totalWeight = 0.0
        var wIndex = 0
        while (wIndex < weights.size) {
            totalWeight += weights[wIndex]
            wIndex++
        }
        if (totalWeight <= 0.0) return -1

        val unitWidth = (measurement.contentWidthDp - (weights.size - 1) * gap) / totalWeight
        var left = measurement.contentStartDp
        var index = 0
        while (index < weights.size) {
            val keyWidth = weights[index] * unitWidth
            val right = left + keyWidth
            val hitLeft = if (index == 0) minX else (left - gap / 2.0)
            val hitRight = if (index == weights.size - 1) maxX else (right + gap / 2.0)
            if (xDp >= hitLeft && xDp < hitRight) return index
            left = right + gap
            index++
        }
        return -1
    }

    /**
     * Hit-tests the sparse arrow row (`0` = left arrow, `1` = right arrow, `-1` = center empty),
     * expanding each arrow's touch target to at least [MIN_TOUCH_TARGET_DP] wide.
     */
    fun arrowKeyIndexAtDp(xDp: Double, measurement: KeyboardStackMeasurement, letterColumns: Int): Int {
        if (!xDp.isFinite()) return -1
        val minX = measurement.contentStartDp - measurement.sidePaddingDp
        val maxX = measurement.contentStartDp + measurement.contentWidthDp + measurement.sidePaddingDp
        val unitWidth = arrowRowUnitWidthDp(measurement, letterColumns)
        val arrowWidth = 1.6 * unitWidth

        val leftArrowCenter = measurement.contentStartDp + arrowWidth / 2.0
        val leftHalf = maxOf(arrowWidth / 2.0, MIN_TOUCH_TARGET_DP / 2.0)
        val rightArrowLeft = measurement.contentStartDp + measurement.contentWidthDp - arrowWidth
        val rightArrowCenter = rightArrowLeft + arrowWidth / 2.0
        val rightHalf = maxOf(arrowWidth / 2.0, MIN_TOUCH_TARGET_DP / 2.0)

        val midScreen = (leftArrowCenter + rightArrowCenter) / 2.0
        val leftHitMin = minX
        val leftHitMax = minOf(midScreen, leftArrowCenter + leftHalf)
        val rightHitMin = maxOf(midScreen, rightArrowCenter - rightHalf)
        val rightHitMax = maxX

        if (xDp >= leftHitMin && xDp < leftHitMax) return 0
        if (xDp >= rightHitMin && xDp < rightHitMax) return 1
        return -1
    }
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
    private var preset: KeyboardPreset = KeyboardPreset.BALANCED
) : View(context) {
    private val toolbarPainter = ToolbarIconPainter()
    private val keyGlyphPainter = KeyGlyphPainter()
    private val editorialGlyphs = listOf("↶", "↷", "⛶", "✂", "⧉", "▣", "Aa", "⌕", "B", "I", "›")
    private val numberLabels = (1..10).map { if (it == 10) "0" else it.toString() }
    private val bottomLabels = listOf("", "", ",", "", ".", "")
    private val bottomWeightTotal = bottomRowWeights.sum()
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
    private val accentColor = ColorUtils.toArgbInt(tokens.colors.accent)
    private val secondaryTextColor = ColorUtils.toArgbInt(tokens.colors.keySecondaryText)
    private val keyRadiusPx = (tokens.shape.keyRadius * density).toFloat()
    private var safeInsetLeftPx = 0
    private var safeInsetRightPx = 0
    private var navigationInsetBottomPx = 0
    private var measurement = measureInitial()
    private var touchDownRow = -1
    private var shifted = false
    private var capsLock = false
    val shiftState = ShiftCommandState()

    private var pressedArrowDirection = -1
    private val arrowRepeatRunnable = object : Runnable {
        override fun run() {
            if (pressedArrowDirection >= 0) {
                when (pressedArrowDirection) {
                    0 -> inputTarget.moveLeft()
                    1 -> inputTarget.moveRight()
                    2 -> inputTarget.moveUp()
                    3 -> inputTarget.moveDown()
                }
                touchHandler.postDelayed(this, 60)
            }
        }
    }

    private val deleteRepeat = object : Runnable {
        override fun run() {
            inputTarget.deleteBackward()
            touchHandler.postDelayed(this, 60)
        }
    }
    private val touchHandler = Handler(Looper.getMainLooper())
    private var pressedBottomKeyIndex = -1
    private var pressedNumberIndex = -1
    private var imePickerLongPressTriggered = false
    private val imePickerLongPress = Runnable {
        val action = resolveBottomRowLongPressAction(pressedBottomKeyIndex, isLongPress = true)
        if (touchDownRow == 7 && action == BottomRowLongPressAction.SHOW_IME_PICKER) {
            imePickerLongPressTriggered = true
            onShowImePicker()
        }
    }

    val popupManager = PopupManager()
    private var longPressPopup: LongPressPopup? = null
    var numberContext: NumberContext = NumberContext.ORDINARY
        private set
    var longPressTimeoutMs: Long = ViewConfiguration.getLongPressTimeout().toLong()

    private var touchDownX: Float = 0f
    private var touchDownY: Float = 0f
    private var longPressTriggered = false

    private var pressedKeyId: String? = null
    private var pressedKeyX: Float = 0f
    private var pressedKeyY: Float = 0f
    private var pressedKeyWidth: Float = 0f
    private var pressedKeyHeight: Float = 0f

    private val keyLongPressRunnable = Runnable {
        val keyId = pressedKeyId ?: return@Runnable
        val alternatives = NumberAlternatives.getAlternatives(keyId, numberContext)
        if (alternatives.isNotEmpty()) {
            longPressTriggered = true
            performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
            popupManager.showPopup(keyId, alternatives, initialIndex = 0, context = numberContext)
            longPressPopup = LongPressPopup(context, tokens) { selected ->
                inputTarget.sendText(selected)
            }.apply {
                show(
                    parentView = this@KeyboardView,
                    anchorKeyX = pressedKeyX,
                    anchorKeyY = pressedKeyY,
                    keyWidth = pressedKeyWidth,
                    keyHeight = pressedKeyHeight,
                    alternatives = alternatives,
                    initialIndex = 0
                )
            }
        }
    }

    fun setNumberContext(context: NumberContext) {
        numberContext = context
    }

    fun setLongPressTimeout(timeoutMs: Long) {
        longPressTimeoutMs = timeoutMs
    }

    fun isPopupShowing(): Boolean = popupManager.isShowing || (longPressPopup?.isShowing == true)

    fun dismissPopup() {
        longPressPopup?.dismiss()
        longPressPopup = null
        popupManager.dismiss()
        longPressTriggered = false
    }

    /** Top inset of the key rows, below the toolbar and suggestion rows, in pixels. */
    val keyboardRowsTopInsetPx: Int
        get() = (measurement.rowTopsDp[3] * density).roundToInt()

    override fun onApplyWindowInsets(insets: WindowInsets): WindowInsets {
        val bottomInset: Int
        val leftInset: Int
        val rightInset: Int
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val navType = WindowInsets.Type.navigationBars() or WindowInsets.Type.captionBar()
            val cutoutType = WindowInsets.Type.displayCutout()
            val navVisible = insets.getInsets(navType)
            val navIgnoring = insets.getInsetsIgnoringVisibility(navType)
            val cutout = insets.getInsets(cutoutType)
            bottomInset = maxOf(navVisible.bottom, navIgnoring.bottom, cutout.bottom)
            leftInset = maxOf(navVisible.left, navIgnoring.left, cutout.left)
            rightInset = maxOf(navVisible.right, navIgnoring.right, cutout.right)
        } else {
            @Suppress("DEPRECATION")
            run {
                bottomInset = insets.systemWindowInsetBottom
                leftInset = insets.systemWindowInsetLeft
                rightInset = insets.systemWindowInsetRight
            }
        }
        if (navigationInsetBottomPx != bottomInset ||
            safeInsetLeftPx != leftInset ||
            safeInsetRightPx != rightInset
        ) {
            navigationInsetBottomPx = bottomInset
            safeInsetLeftPx = leftInset
            safeInsetRightPx = rightInset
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
        val (screenWidthPx, screenHeightPx) = usableWindowSizePx()
        val widthPx = resolveSize(screenWidthPx, widthMeasureSpec)
        measurement = KeyboardStackGeometry.measure(
            widthDp = (widthPx / density).toDouble(),
            heightDp = (screenHeightPx / density).toDouble(),
            preset = preset,
            tokens = tokens,
            leftInsetDp = (safeInsetLeftPx / density).toDouble(),
            rightInsetDp = (safeInsetRightPx / density).toDouble()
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
            val height = (measurement.rowHeightsDp[rowIndex] * density).toFloat()
            drawRow(canvas, rowIndex, top, height)
            visibleIndex++
        }
    }

    override fun onDetachedFromWindow() {
        touchHandler.removeCallbacks(imePickerLongPress)
        touchHandler.removeCallbacks(keyLongPressRunnable)
        touchHandler.removeCallbacks(arrowRepeatRunnable)
        dismissPopup()
        super.onDetachedFromWindow()
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                touchDownX = event.x
                touchDownY = event.y
                touchDownRow = rowAtY(event.y)
                longPressTriggered = false
                pressedKeyId = null

                pressedBottomKeyIndex = if (touchDownRow == 7) bottomRowIndexAt(event.x) else -1
                pressedNumberIndex = if (touchDownRow == 3) {
                    KeyboardStackGeometry.numberKeyIndexAtDp(
                        xDp = (event.x / density).toDouble(),
                        measurement = measurement,
                        keyCount = numberLabels.size
                    )
                } else -1

                imePickerLongPressTriggered = false

                if (touchDownRow == 8) {
                    pressedArrowDirection = arrowIndexAt(event.x)
                    dispatchArrows(event.x)
                    touchHandler.postDelayed(arrowRepeatRunnable, 300)
                    return true
                }

                if (touchDownRow == 3 && pressedNumberIndex in numberLabels.indices) {
                    pressedKeyId = numberLabels[pressedNumberIndex]
                    val unitWidth = (measurement.letterKeyWidthDp * density).toFloat()
                    val gap = (measurement.keySpacingDp * density).toFloat()
                    val startX = (measurement.contentStartDp * density).toFloat()
                    pressedKeyX = startX + pressedNumberIndex * (unitWidth + gap)
                    pressedKeyY = (measurement.rowTopsDp[3] * density).toFloat()
                    pressedKeyWidth = unitWidth
                    pressedKeyHeight = (measurement.rowHeightsDp[3] * density).toFloat()
                    touchHandler.postDelayed(keyLongPressRunnable, longPressTimeoutMs)
                } else if (touchDownRow in 4..6) {
                    val rowIndex = touchDownRow - 4
                    val keys = layout.rows[rowIndex]
                    val hitIndex = KeyboardStackGeometry.letterKeyIndexAtDp(
                        xDp = (event.x / density).toDouble(),
                        row = touchDownRow,
                        keys = keys,
                        measurement = measurement,
                        letterColumns = geometry.letterColumns
                    )
                    if (hitIndex in keys.indices) {
                        val key = keys[hitIndex]
                        pressedKeyId = if (shiftState.mode != ShiftMode.OFF || shifted) key.label.uppercase() else key.label
                        val unitWidth = (measurement.letterKeyWidthDp * density).toFloat()
                        val gap = (measurement.keySpacingDp * density).toFloat()
                        val startX = (measurement.contentStartDp * density).toFloat()
                        pressedKeyX = startX + hitIndex * (unitWidth + gap)
                        pressedKeyY = (measurement.rowTopsDp[touchDownRow] * density).toFloat()
                        pressedKeyWidth = unitWidth
                        pressedKeyHeight = (measurement.rowHeightsDp[touchDownRow] * density).toFloat()
                        touchHandler.postDelayed(keyLongPressRunnable, longPressTimeoutMs)
                    } else if (touchDownRow == 6 && hitIndex == keys.size) {
                        touchHandler.postDelayed(deleteRepeat, 400)
                    }
                } else if (touchDownRow == 7) {
                    if (pressedBottomKeyIndex == 2) pressedKeyId = ","
                    if (pressedBottomKeyIndex == 4) pressedKeyId = "."
                    if (pressedKeyId != null) {
                        val gap = (measurement.keySpacingDp * density).toFloat()
                        val startX = (measurement.contentStartDp * density).toFloat()
                        val contentWidth = (measurement.contentWidthDp * density).toFloat()
                        val unitWidth = (contentWidth - (bottomLabels.size - 1) * gap) / bottomWeightTotal
                        var left = startX
                        for (i in 0 until pressedBottomKeyIndex) {
                            left += bottomRowWeights[i] * unitWidth + gap
                        }
                        pressedKeyX = left
                        pressedKeyY = (measurement.rowTopsDp[7] * density).toFloat()
                        pressedKeyWidth = bottomRowWeights[pressedBottomKeyIndex] * unitWidth
                        pressedKeyHeight = (measurement.rowHeightsDp[7] * density).toFloat()
                        touchHandler.postDelayed(keyLongPressRunnable, longPressTimeoutMs)
                    } else if (resolveBottomRowLongPressAction(
                            pressedBottomKeyIndex,
                            isLongPress = true
                        ) != null
                    ) {
                        touchHandler.postDelayed(
                            imePickerLongPress,
                            ViewConfiguration.getLongPressTimeout().toLong()
                        )
                    }
                }
                return true
            }
            MotionEvent.ACTION_MOVE -> {
                val slop = ViewConfiguration.get(context).scaledTouchSlop.toFloat()
                val dist = hypot(event.x - touchDownX, event.y - touchDownY)

                if (touchDownRow == 8) {
                    val newDir = arrowIndexAt(event.x)
                    if (newDir != pressedArrowDirection) {
                        touchHandler.removeCallbacks(arrowRepeatRunnable)
                        pressedArrowDirection = newDir
                        if (newDir >= 0) {
                            dispatchArrows(event.x)
                            touchHandler.postDelayed(arrowRepeatRunnable, 300)
                        }
                    }
                }

                if (longPressPopup?.isShowing == true) {
                    longPressPopup?.updateTouchPosition(event.rawX, event.rawY)
                    popupManager.updateSelection(longPressPopup?.selectedIndex ?: -1)
                } else {
                    if (dist > slop) {
                        touchHandler.removeCallbacks(keyLongPressRunnable)
                        touchHandler.removeCallbacks(imePickerLongPress)
                        touchHandler.removeCallbacks(deleteRepeat)
                        touchHandler.removeCallbacks(arrowRepeatRunnable)
                    }
                }
                return true
            }
            MotionEvent.ACTION_UP -> {
                touchHandler.removeCallbacks(keyLongPressRunnable)
                touchHandler.removeCallbacks(imePickerLongPress)
                touchHandler.removeCallbacks(deleteRepeat)
                touchHandler.removeCallbacks(arrowRepeatRunnable)
                pressedArrowDirection = -1

                if (longPressPopup?.isShowing == true) {
                    val selected = longPressPopup?.selectCurrentAndDismiss()
                    popupManager.dismiss()
                    longPressTriggered = false
                    if (selected != null) {
                        inputTarget.sendText(selected)
                        performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                    }
                    touchDownRow = -1
                    pressedBottomKeyIndex = -1
                    pressedKeyId = null
                    return true
                }

                if (popupManager.isShowing) {
                    val selected = popupManager.selectCurrentOption()
                    popupManager.dismiss()
                    longPressTriggered = false
                    if (selected != null) {
                        inputTarget.sendText(selected)
                        performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                    }
                    touchDownRow = -1
                    pressedBottomKeyIndex = -1
                    pressedKeyId = null
                    return true
                }

                if (!imePickerLongPressTriggered &&
                    !longPressTriggered &&
                    touchDownRow >= 0 &&
                    touchDownRow == rowAtY(event.y)
                ) {
                    dispatchInputAt(event.x, event.y)
                    performClick()
                }
                touchDownRow = -1
                pressedBottomKeyIndex = -1
                pressedKeyId = null
                return true
            }
            MotionEvent.ACTION_CANCEL -> {
                touchHandler.removeCallbacks(keyLongPressRunnable)
                touchHandler.removeCallbacks(imePickerLongPress)
                touchHandler.removeCallbacks(deleteRepeat)
                touchHandler.removeCallbacks(arrowRepeatRunnable)
                pressedArrowDirection = -1
                dismissPopup()
                touchDownRow = -1
                pressedBottomKeyIndex = -1
                pressedKeyId = null
                imePickerLongPressTriggered = false
                longPressTriggered = false
                return true
            }
        }
        return true
    }

    override fun performClick(): Boolean {
        super.performClick()
        return true
    }

    private fun measureInitial(): KeyboardStackMeasurement {
        val (widthPx, heightPx) = usableWindowSizePx()
        return KeyboardStackGeometry.measure(
            widthDp = (widthPx / density).toDouble(),
            heightDp = (heightPx / density).toDouble(),
            preset = preset,
            tokens = tokens
        )
    }

    private fun usableWindowSizePx(): Pair<Int, Int> {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val windowManager = context.getSystemService(WindowManager::class.java)
            if (windowManager != null) {
                val metrics = windowManager.maximumWindowMetrics
                val bounds = metrics.bounds
                val sysInsets = metrics.windowInsets.getInsetsIgnoringVisibility(
                    WindowInsets.Type.statusBars() or WindowInsets.Type.displayCutout()
                )
                val usableWidth = bounds.width().coerceAtLeast(1)
                val usableHeight = (bounds.height() - sysInsets.top - sysInsets.bottom).coerceAtLeast(1)
                if (bounds.width() > 0 && bounds.height() > 0) {
                    return usableWidth to usableHeight
                }
            }
        }
        return resources.displayMetrics.widthPixels.coerceAtLeast(1) to
            resources.displayMetrics.heightPixels.coerceAtLeast(1)
    }

    private fun dispatchInputAt(x: Float, y: Float) {
        val row = rowAtY(y)
        when (row) {
            3 -> dispatchNumber(x)
            4, 5, 6 -> dispatchLetter(row, x)
            7 -> dispatchBottomRow(x)
            8 -> dispatchArrows(x)
        }
    }

    private fun rowAtY(y: Float): Int =
        KeyboardStackGeometry.rowAtYDp((y / density).toDouble(), measurement)

    private fun dispatchNumber(x: Float) {
        val index = KeyboardStackGeometry.numberKeyIndexAtDp(
            xDp = (x / density).toDouble(),
            measurement = measurement,
            keyCount = numberLabels.size
        )
        if (index in numberLabels.indices) {
            inputTarget.sendText(numberLabels[index])
        }
    }

    private fun dispatchLetter(row: Int, x: Float) {
        val rowIndex = row - 4
        val keys = layout.rows[rowIndex]
        val hitIndex = KeyboardStackGeometry.letterKeyIndexAtDp(
            xDp = (x / density).toDouble(),
            row = row,
            keys = keys,
            measurement = measurement,
            letterColumns = geometry.letterColumns
        )
        if (hitIndex in keys.indices) {
            val label = keys[hitIndex].label
            val isUppercase = shiftState.mode != ShiftMode.OFF || shifted
            val charToSend = if (isUppercase) label.uppercase() else label.lowercase()
            inputTarget.sendText(charToSend)
            shiftState.handleLetterComposed()
            invalidate()
        } else if (row == 6 && hitIndex == -1) {
            val selected = inputTarget.getSelectedText()
            if (!selected.isNullOrEmpty() && shiftState.transformSelectedTextEnabled) {
                val transformed = TextTransformUtils.nextTransformedText(selected)
                inputTarget.replaceSelectedText(transformed)
            } else {
                shiftState.handleShiftTap(System.currentTimeMillis())
            }
            invalidate()
        } else if (row == 6 && hitIndex == keys.size) {
            inputTarget.deleteBackward()
        }
    }

    private fun dispatchBottomRow(x: Float) {
        when (bottomRowIndexAt(x)) {
            2 -> inputTarget.sendText(",")
            3 -> {
                inputTarget.commitSpace()
                if (shiftState.autoCapitalizeEnabled && inputTarget.shouldAutoCapitalize()) {
                    shiftState.triggerAutoCapitalize()
                }
            }
            4 -> {
                inputTarget.sendText(".")
                if (shiftState.autoCapitalizeEnabled && inputTarget.shouldAutoCapitalize()) {
                    shiftState.triggerAutoCapitalize()
                }
            }
            5 -> {
                inputTarget.commitEnter()
                if (shiftState.autoCapitalizeEnabled && inputTarget.shouldAutoCapitalize()) {
                    shiftState.triggerAutoCapitalize()
                }
            }
        }
        invalidate()
    }

    private fun arrowIndexAt(x: Float): Int {
        val width = (measurement.contentWidthDp * density).coerceAtLeast(1.0)
        return ((x - measurement.contentStartDp * density) / (width / 4f)).toInt().coerceIn(0, 3)
    }

    private fun dispatchArrows(x: Float) {
        val index = arrowIndexAt(x)
        when (index) {
            0 -> inputTarget.moveLeft()
            1 -> inputTarget.moveRight()
            2 -> inputTarget.moveUp()
            3 -> inputTarget.moveDown()
        }
    }

    private fun bottomRowIndexAt(x: Float): Int =
        KeyboardStackGeometry.bottomRowIndexAtDp(
            xDp = (x / density).toDouble(),
            weights = bottomRowWeights,
            measurement = measurement
        )

    private fun drawHandle(canvas: Canvas) {
        val centerY = (measurement.handleStripHeightDp * density / 2.0).toFloat()
        val centerX = ((measurement.contentStartDp + measurement.contentWidthDp / 2.0) * density).toFloat()
        val handleWidth = (geometry.handleWidth * measurement.verticalScale.coerceAtMost(1.5) * density).toFloat()
        val handleHeight = (geometry.handleThickness * measurement.verticalScale.coerceAtMost(1.5) * density).toFloat()
        keyPaint.color = secondaryTextColor
        canvas.drawRoundRect(
            centerX - handleWidth / 2f,
            centerY - handleHeight / 2f,
            centerX + handleWidth / 2f,
            centerY + handleHeight / 2f,
            keyRadiusPx,
            keyRadiusPx,
            keyPaint
        )
    }

    private fun drawRow(canvas: Canvas, index: Int, top: Float, height: Float) {
        when (index) {
            0 -> drawToolbar(canvas, top, height)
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

    private fun drawToolbar(canvas: Canvas, top: Float, height: Float) {
        drawRowBackground(canvas, top, height, toolbarColor)
        val startX = (measurement.contentStartDp * density).toFloat()
        val contentWidth = (measurement.contentWidthDp * density).toFloat()
        val slotWidth = contentWidth / DefaultToolbar.SLOT_COUNT
        val glyphPx = ToolbarMetrics.glyphPx(height, slotWidth)
        val heroPillPx = ToolbarMetrics.heroPx(height, slotWidth)
        val direction = layoutDirection
        DefaultToolbar.slots.forEachIndexed { index, tool ->
            val size = if (tool == ToolbarTool.AI) heroPillPx else glyphPx
            toolbarPainter.draw(
                canvas = canvas,
                tool = tool,
                centerX = startX + (index + 0.5f) * slotWidth,
                centerY = top + height / 2f,
                sizePx = size,
                iconColor = iconColor,
                accentColor = accentColor,
                layoutDirection = direction
            )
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
        val startX = (measurement.contentStartDp * density).toFloat()
        val contentWidth = (measurement.contentWidthDp * density).toFloat()
        val slotWidth = contentWidth / glyphs.size
        val requestedPx = (if (compact) geometry.compactIconSize else geometry.iconSize).toFloat() * density
        textPaint.color = iconColor
        textPaint.textSize = minOf(requestedPx, height * 0.62f, slotWidth * 0.70f)
        glyphs.forEachIndexed { index, glyph ->
            drawCenteredText(canvas, glyph, startX + (index + 0.5f) * slotWidth, top, height)
        }
    }

    private fun drawSuggestionRow(canvas: Canvas, top: Float, height: Float) {
        drawRowBackground(canvas, top, height, suggestionColor)
        val startX = (measurement.contentStartDp * density).toFloat()
        val contentWidth = (measurement.contentWidthDp * density).toFloat()
        val gap = (measurement.keySpacingDp * density).toFloat()
        val slotWidth = (contentWidth - 2f * gap) / 3f
        for (index in 0 until 3) {
            val centerX = startX + index * (slotWidth + gap) + slotWidth / 2f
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
        val startX = (measurement.contentStartDp * density).toFloat()
        val gap = (measurement.keySpacingDp * density).toFloat()
        val unitWidth = (measurement.letterKeyWidthDp * density).toFloat()
        labels.forEachIndexed { index, label ->
            drawKey(
                canvas,
                startX + index * (unitWidth + gap),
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
        val startX = (measurement.contentStartDp * density).toFloat()
        val gap = (measurement.keySpacingDp * density).toFloat()
        val unitWidth = (measurement.letterKeyWidthDp * density).toFloat()
        val isUppercase = shiftState.mode != ShiftMode.OFF || shifted
        keys.forEachIndexed { index, key ->
            val left = startX + key.x.toFloat() * unitWidth + index * gap
            val labelToDraw = if (isUppercase) key.label.uppercase() else key.label.lowercase()
            drawKey(canvas, left, top, key.width.toFloat() * unitWidth, height, labelToDraw)
        }
    }

    private fun drawShiftLetterRow(canvas: Canvas, top: Float, height: Float, keys: List<LayoutKey>) {
        val startX = (measurement.contentStartDp * density).toFloat()
        val gap = (measurement.keySpacingDp * density).toFloat()
        val unitWidth = (KeyboardStackGeometry.shiftLetterUnitWidthDp(measurement, geometry.letterColumns) * density).toFloat()

        val isShiftActive = shiftState.mode != ShiftMode.OFF || shifted
        val shiftIcon = when (shiftState.mode) {
            ShiftMode.OFF -> if (shifted) "⬆" else "⇧"
            ShiftMode.ONE_SHOT -> "⬆"
            ShiftMode.CAPS_LOCK -> "⇪"
            ShiftMode.COMMAND_MODE -> "⌘"
        }

        drawKey(
            canvas = canvas,
            left = startX,
            top = top,
            keyWidth = 1.5f * unitWidth,
            keyHeight = height,
            label = shiftIcon,
            function = true,
            labelTextSizeSp = geometry.iconSize,
            customBgColor = if (isShiftActive) accentColor else null,
            customTextColor = if (isShiftActive) android.graphics.Color.WHITE else null
        )

        val isUppercase = isShiftActive
        keys.forEachIndexed { index, key ->
            val left = startX + key.x.toFloat() * unitWidth + (index + 1) * gap
            val labelToDraw = if (isUppercase) key.label.uppercase() else key.label.lowercase()
            drawKey(canvas, left, top, key.width.toFloat() * unitWidth, height, labelToDraw)
        }
        drawKey(
            canvas,
            startX + 8.5f * unitWidth + (keys.size + 1) * gap,
            top,
            1.5f * unitWidth,
            height,
            "⌫",
            true,
            geometry.iconSize
        )
    }

    private fun drawBottomRow(canvas: Canvas, top: Float, height: Float) {
        val gap = (measurement.keySpacingDp * density).toFloat()
        val startX = (measurement.contentStartDp * density).toFloat()
        val contentWidth = (measurement.contentWidthDp * density).toFloat()
        val unitWidth = (contentWidth - (bottomLabels.size - 1) * gap) / bottomWeightTotal
        var left = startX
        bottomLabels.forEachIndexed { index, label ->
            val keyWidth = bottomRowWeights[index] * unitWidth
            drawKey(
                canvas,
                left,
                top,
                keyWidth,
                height,
                label,
                index == 0 || index == 1 || index == 5,
                tokens.typography.keyTextSize
            )
            val glyph = bottomRowGlyphAt(index)
            if (glyph != null) {
                keyGlyphPainter.draw(
                    canvas,
                    glyph,
                    left + keyWidth / 2f,
                    top + height / 2f,
                    (keyGlyphSizeDp(geometry.iconSize, index) * density).toFloat(),
                    keyTextColor,
                    layoutDirection
                )
            }
            left += keyWidth + gap
        }
    }

    private fun drawArrowRow(canvas: Canvas, top: Float, height: Float) {
        val startX = (measurement.contentStartDp * density).toFloat()
        val contentWidth = (measurement.contentWidthDp * density).toFloat()
        val unitWidth = (KeyboardStackGeometry.arrowRowUnitWidthDp(measurement, geometry.letterColumns) * density).toFloat()
        val arrowWidth = 1.6f * unitWidth
        drawKey(canvas, startX, top, arrowWidth, height, "◀", true, geometry.iconSize)
        drawKey(
            canvas,
            startX + contentWidth - arrowWidth,
            top,
            arrowWidth,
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
        labelTextSizeSp: Double = tokens.typography.keyTextSize,
        customBgColor: Int? = null,
        customTextColor: Int? = null
    ) {
        keyPaint.color = customBgColor ?: if (function) functionColor else keyColor
        val radius = minOf(keyRadiusPx, keyHeight / 2f, keyWidth / 2f)
        canvas.drawRoundRect(
            left,
            top,
            left + keyWidth,
            top + keyHeight,
            radius,
            radius,
            keyPaint
        )
        if (label.isNotEmpty()) {
            textPaint.color = customTextColor ?: keyTextColor
            val requestedPx = TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_SP,
                labelTextSizeSp.toFloat(),
                resources.displayMetrics
            )
            textPaint.textSize = minOf(
                requestedPx,
                keyHeight * LEGEND_HEIGHT_RATIO,
                keyWidth * 0.72f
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

    private companion object {
        /** Largest legend size as a fraction of key height on standard keys. */
        const val LEGEND_HEIGHT_RATIO = 0.56f
    }
}
