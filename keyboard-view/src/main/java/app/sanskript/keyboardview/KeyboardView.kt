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
import app.sanskript.keyboardview.longpress.NumberAlternatives
import app.sanskript.keyboardview.longpress.NumberContext
import app.sanskript.theme.ColorUtils
import app.sanskript.theme.ThemeTokens
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Bottom-row key widths in key units: symbols `#`, Symbol Hub, `,`, space, `.`, Enter.
 * Enter is 1.9 units so the primary action is easier to hit, with a larger drawn return mark; space keeps 3.5.
 */
internal val bottomRowWeights: List<Float> = listOf(1.4f, 1.2f, 1.0f, 4.0f, 1.0f, 1.2f, 1.9f)

/** Drawn legends for the weighted bottom row; one per weight, Enter included. */
internal val bottomLabels = listOf("", "", ",", "", ".", "", "")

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
            KeyboardPreset.COMFORT -> setOf(8)
            KeyboardPreset.BALANCED -> setOf(1, 8)
            KeyboardPreset.MINIMAL -> setOf(0, 1, 8)
            KeyboardPreset.FOCUS -> setOf(0, 1, 2, 8)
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
        if (weights.size != 7 || !xDp.isFinite()) return -1
        val minX = measurement.contentStartDp - measurement.sidePaddingDp
        val maxX = measurement.contentStartDp + measurement.contentWidthDp + measurement.sidePaddingDp
        if (xDp < minX || xDp >= maxX) return -1

        val gap = measurement.keySpacingDp
        val contentWidth = measurement.contentWidthDp
        val unitWidth = (contentWidth - 6.0 * gap) / 11.7
        val spacebarWidth = weights[3] * unitWidth
        val spacebarLeft = measurement.contentStartDp + (contentWidth - spacebarWidth) / 2.0

        val lefts = DoubleArray(7)
        val widths = DoubleArray(7)

        widths[3] = spacebarWidth
        lefts[3] = spacebarLeft

        widths[2] = weights[2] * unitWidth
        lefts[2] = spacebarLeft - gap - widths[2]

        widths[1] = weights[1] * unitWidth
        lefts[1] = lefts[2] - gap - widths[1]

        widths[0] = weights[0] * unitWidth
        lefts[0] = lefts[1] - gap - widths[0]

        widths[4] = weights[4] * unitWidth
        lefts[4] = spacebarLeft + spacebarWidth + gap

        widths[5] = weights[5] * unitWidth
        lefts[5] = lefts[4] + widths[4] + gap

        widths[6] = weights[6] * unitWidth
        lefts[6] = lefts[5] + widths[5] + gap

        for (i in 0 until 7) {
            val hitLeft = if (i == 0) minX else (lefts[i] - gap / 2.0)
            val hitRight = if (i == 6) maxX else (lefts[i] + widths[i] + gap / 2.0)
            if (xDp >= hitLeft && xDp < hitRight) return i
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
    private val suggestionTextColor = ColorUtils.toArgbInt(tokens.colors.suggestionText)
    var currentSuggestions: List<String> = listOf("the", "and", "to", "a", "of", "in", "is", "it", "you", "that", "he", "was", "for", "on", "are")
    private var suggestionScrollX: Float = 0f
    private var suggestionTouchDownX: Float = 0f
    private var suggestionScrollXAtDown: Float = 0f
    private var isDraggingSuggestions: Boolean = false

    fun setSuggestions(suggestions: List<String>) {
        currentSuggestions = suggestions
        suggestionScrollX = 0f
        invalidate()
    }
    private val keyTextColor = ColorUtils.toArgbInt(tokens.colors.keyText)
    private val iconColor = ColorUtils.toArgbInt(tokens.colors.toolbarIcon)
    private val accentColor = ColorUtils.toArgbInt(tokens.colors.accent)
    private val onAccentColor = ColorUtils.toArgbInt(tokens.colors.onAccent)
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
                touchHandler.postDelayed(this, 140)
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

    private var pressedHitIndex: Int = -1

    private val keyLongPressRunnable = Runnable {
        val keyId = pressedKeyId ?: return@Runnable
        if (touchDownRow < 0) return@Runnable

        val layoutAlternatives = mutableListOf<String>()
        if (touchDownRow in 4..6 && pressedHitIndex >= 0) {
            val rowIndex = touchDownRow - 4
            val keys = layout.rows.getOrNull(rowIndex)
            if (keys != null && pressedHitIndex in keys.indices) {
                val layoutKey = keys[pressedHitIndex]
                layoutAlternatives.addAll(layoutKey.accents)
                layoutAlternatives.addAll(layoutKey.longPress)
            }
        }

        val registryAlternatives = NumberAlternatives.getAlternatives(keyId.lowercase(), numberContext)
        val alternatives = (layoutAlternatives + registryAlternatives).distinct()

        if (alternatives.isNotEmpty()) {
            longPressTriggered = true
            performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
            popupManager.showPopup(keyId, alternatives, initialIndex = 0, context = numberContext)
            invalidate()
        }
    }

    fun setNumberContext(context: NumberContext) {
        numberContext = context
    }

    fun setLongPressTimeout(timeoutMs: Long) {
        longPressTimeoutMs = timeoutMs
    }

    fun isPopupShowing(): Boolean = popupManager.isShowing

    fun dismissPopup() {
        popupManager.dismiss()
        longPressTriggered = false
        invalidate()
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
        drawLongPressPopup(canvas)
    }

    private fun drawLongPressPopup(canvas: Canvas) {
        if (!popupManager.isShowing) return
        val options = popupManager.currentOptions
        if (options.isEmpty()) return

        val itemWidthPx = 48f * density
        val itemHeightPx = 48f * density
        val paddingPx = 8f * density
        val cornerRadiusPx = 16f * density

        val cols = if (options.size <= 6) options.size else ceil(options.size / 2f).toInt()
        val rows = if (options.size <= 6) 1 else 2

        val popupWidth = cols * itemWidthPx + 2 * paddingPx
        val popupHeight = rows * itemHeightPx + 2 * paddingPx

        val keyCenterX = pressedKeyX + pressedKeyWidth / 2f
        val keyboardCenterX = width / 2f
        var popupLeft = if (keyCenterX <= keyboardCenterX) {
            pressedKeyX
        } else {
            pressedKeyX + pressedKeyWidth - popupWidth
        }
        val margin = 8f * density
        val maxRight = width.toFloat() - margin
        popupLeft = popupLeft.coerceIn(margin, max(margin, maxRight - popupWidth))

        var popupTop = pressedKeyY - popupHeight - 10f * density
        if (popupTop < margin) {
            popupTop = pressedKeyY + pressedKeyHeight + 10f * density
        }

        val bgRect = android.graphics.RectF(popupLeft, popupTop, popupLeft + popupWidth, popupTop + popupHeight)
        keyPaint.color = ColorUtils.toArgbInt(tokens.colors.popupBackground)
        canvas.drawRoundRect(bgRect, cornerRadiusPx, cornerRadiusPx, keyPaint)

        keyPaint.style = Paint.Style.STROKE
        keyPaint.color = android.graphics.Color.argb(0x1F, 0x1E, 0x1E, 0x1E)
        keyPaint.strokeWidth = 1f * density
        canvas.drawRoundRect(bgRect, cornerRadiusPx, cornerRadiusPx, keyPaint)
        keyPaint.style = Paint.Style.FILL

        options.forEachIndexed { index, item ->
            val col = if (rows == 1) index else index % cols
            val row = if (rows == 1) 0 else index / cols

            val itemLeft = popupLeft + paddingPx + col * itemWidthPx
            val itemTop = popupTop + paddingPx + row * itemHeightPx

            val isSelected = index == popupManager.selectedIndex
            if (isSelected) {
                val pillInset = 4f * density
                val pillRect = android.graphics.RectF(
                    itemLeft + pillInset,
                    itemTop + pillInset,
                    itemLeft + itemWidthPx - pillInset,
                    itemTop + itemHeightPx - pillInset
                )
                keyPaint.color = ColorUtils.toArgbInt(tokens.colors.accent)
                canvas.drawRoundRect(pillRect, 10f * density, 10f * density, keyPaint)
            }

            textPaint.color = if (isSelected) onAccentColor else keyTextColor
            val textSizeSp = if (isSelected) 24f else 20f
            textPaint.textSize = TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_SP,
                textSizeSp,
                resources.displayMetrics
            )

            val centerX = itemLeft + itemWidthPx / 2f
            val centerY = itemTop + itemHeightPx / 2f - (textPaint.ascent() + textPaint.descent()) / 2f
            canvas.drawText(item, centerX, centerY, textPaint)
        }
    }

    private fun updatePopupSelection(x: Float, y: Float) {
        if (!popupManager.isShowing) return
        val options = popupManager.currentOptions
        if (options.isEmpty()) return

        val itemWidthPx = 48f * density
        val itemHeightPx = 48f * density
        val paddingPx = 8f * density

        val cols = if (options.size <= 6) options.size else ceil(options.size / 2f).toInt()
        val rows = if (options.size <= 6) 1 else 2

        val popupWidth = cols * itemWidthPx + 2 * paddingPx
        val popupHeight = rows * itemHeightPx + 2 * paddingPx

        val keyCenterX = pressedKeyX + pressedKeyWidth / 2f
        val keyboardCenterX = width / 2f
        var popupLeft = if (keyCenterX <= keyboardCenterX) {
            pressedKeyX
        } else {
            pressedKeyX + pressedKeyWidth - popupWidth
        }
        val margin = 8f * density
        val maxRight = width.toFloat() - margin
        popupLeft = popupLeft.coerceIn(margin, max(margin, maxRight - popupWidth))

        var popupTop = pressedKeyY - popupHeight - 10f * density
        if (popupTop < margin) {
            popupTop = pressedKeyY + pressedKeyHeight + 10f * density
        }

        val innerX = x - popupLeft - paddingPx
        val innerY = y - popupTop - paddingPx

        val deadZone = 80f * density
        val isWithin = x >= popupLeft - deadZone && x <= popupLeft + popupWidth + deadZone &&
            y >= popupTop - deadZone && y <= popupTop + popupHeight + deadZone

        if (!isWithin) {
            if (popupManager.selectedIndex != -1) {
                popupManager.updateSelection(-1)
                invalidate()
            }
            return
        }

        val col = (innerX / itemWidthPx).toInt().coerceIn(0, cols - 1)
        val row = (innerY / itemHeightPx).toInt().coerceIn(0, rows - 1)
        val idx = if (rows == 1) col else row * cols + col
        val newIndex = if (idx in options.indices) idx else options.lastIndex

        if (newIndex != popupManager.selectedIndex) {
            popupManager.updateSelection(newIndex)
            performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
            invalidate()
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
        android.util.Log.d("SanskriptTouch", "onTouchEvent action=${event.actionMasked} x=${event.x} y=${event.y}")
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

                android.util.Log.d("SanskriptLongPress", "ACTION_DOWN: x=${event.x}, y=${event.y}, row=$touchDownRow, numIndex=$pressedNumberIndex")

                imePickerLongPressTriggered = false

                if (touchDownRow == 8) {
                    pressedArrowDirection = arrowIndexAt(event.x)
                    dispatchArrows(event.x)
                    touchHandler.postDelayed(arrowRepeatRunnable, 300)
                    return true
                }

                if (touchDownRow == 2) {
                    suggestionTouchDownX = event.x
                    suggestionScrollXAtDown = suggestionScrollX
                    isDraggingSuggestions = false
                    return true
                }

                pressedHitIndex = -1

                if (touchDownRow == 3 && pressedNumberIndex in numberLabels.indices) {
                    pressedHitIndex = pressedNumberIndex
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
                        pressedHitIndex = hitIndex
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
                if (touchDownRow == 2) {
                    val deltaX = event.x - suggestionTouchDownX
                    if (abs(deltaX) > 4f * density) {
                        isDraggingSuggestions = true
                    }
                    if (isDraggingSuggestions) {
                        val contentWidth = (measurement.contentWidthDp * density).toFloat()
                        val chipWidthPx = 92f * density
                        val chipGapPx = 8f * density
                        val totalWidth = currentSuggestions.size * (chipWidthPx + chipGapPx) - chipGapPx
                        val maxScrollX = maxOf(0f, totalWidth - contentWidth)
                        suggestionScrollX = (suggestionScrollXAtDown - deltaX).coerceIn(0f, maxScrollX)
                        invalidate()
                    }
                    return true
                }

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

                if (popupManager.isShowing) {
                    updatePopupSelection(event.x, event.y)
                } else {
                    val cancelThresholdPx = 48f * density
                    if (dist > cancelThresholdPx) {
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

                if (touchDownRow == 2) {
                    if (!isDraggingSuggestions) {
                        val startX = (measurement.contentStartDp * density).toFloat()
                        val chipWidthPx = 92f * density
                        val chipGapPx = 8f * density
                        val clickedX = event.x - startX + suggestionScrollX
                        val index = (clickedX / (chipWidthPx + chipGapPx)).toInt()
                        val suggestion = currentSuggestions.getOrNull(index)
                        if (!suggestion.isNullOrEmpty()) {
                            inputTarget.sendText("$suggestion ")
                            performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                        }
                    }
                    isDraggingSuggestions = false
                    touchDownRow = -1
                    invalidate()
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
                    invalidate()
                    return true
                }

                if (!imePickerLongPressTriggered &&
                    !longPressTriggered &&
                    touchDownRow >= 0
                ) {
                    dispatchInputAt(touchDownX, event.y, overrideRow = touchDownRow)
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

    private fun dispatchInputAt(x: Float, y: Float, overrideRow: Int = -1) {
        val row = if (overrideRow >= 0) overrideRow else rowAtY(y)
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
        val hitIndex = if (pressedHitIndex in keys.indices) pressedHitIndex else KeyboardStackGeometry.letterKeyIndexAtDp(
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
        } else if (row == 6 && (hitIndex == -1 || pressedHitIndex == -1)) {
            val selected = inputTarget.getSelectedText()
            if (!selected.isNullOrEmpty() && shiftState.transformSelectedTextEnabled) {
                val transformed = TextTransformUtils.nextTransformedText(selected)
                inputTarget.replaceSelectedText(transformed)
            } else {
                shiftState.handleShiftTap(System.currentTimeMillis())
            }
            invalidate()
        } else if (row == 6 && hitIndex == keys.size) {
            val selected = inputTarget.getSelectedText()
            if (!selected.isNullOrEmpty()) {
                inputTarget.replaceSelectedText("")
            } else {
                inputTarget.deleteBackward()
            }
            invalidate()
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
            6 -> {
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
            4 -> drawLayoutRow(canvas, top, height, layout.rows[0], isTopRow = true)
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
        val micPx = ToolbarMetrics.micPx(height, slotWidth)
        val direction = layoutDirection
        DefaultToolbar.slots.forEachIndexed { index, tool ->
            val size = when (tool) {
                ToolbarTool.AI -> heroPillPx * ToolbarMetrics.HERO_GLYPH_RATIO
                ToolbarTool.MIC -> micPx * ToolbarMetrics.MIC_GLYPH_RATIO
                else -> glyphPx
            }
            toolbarPainter.draw(
                canvas = canvas,
                tool = tool,
                centerX = startX + (index + 0.5f) * slotWidth,
                centerY = top + height / 2f,
                sizePx = size,
                iconColor = iconColor,
                accentColor = accentColor,
                layoutDirection = direction,
                chipColor = keyColor,
                surfaceColor = toolbarColor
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
            val slotLeft = startX + index * (slotWidth + gap)
            val centerX = slotLeft + slotWidth / 2f
            keyPaint.color = keyColor
            val pillTop = top + height * 0.15f
            val pillBottom = top + height * 0.85f
            val pillRadius = (pillBottom - pillTop) / 2f
            canvas.drawRoundRect(
                slotLeft,
                pillTop,
                slotLeft + slotWidth,
                pillBottom,
                pillRadius,
                pillRadius,
                keyPaint
            )
            val suggestion = currentSuggestions.getOrNull(index) ?: ""
            if (suggestion.isNotEmpty()) {
                textPaint.color = suggestionTextColor
                textPaint.textSize = TypedValue.applyDimension(
                    TypedValue.COMPLEX_UNIT_SP,
                    if (index == 1) 16f else 15f,
                    resources.displayMetrics
                )
                drawCenteredText(canvas, suggestion, centerX, top, height)
            }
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
        keys: List<LayoutKey>,
        isTopRow: Boolean = false
    ) {
        val startX = (measurement.contentStartDp * density).toFloat()
        val gap = (measurement.keySpacingDp * density).toFloat()
        val unitWidth = (measurement.letterKeyWidthDp * density).toFloat()
        val isUppercase = shiftState.mode != ShiftMode.OFF || shifted
        keys.forEachIndexed { index, key ->
            val left = startX + key.x.toFloat() * unitWidth + index * gap
            val labelToDraw = if (isUppercase) key.label.uppercase() else key.label.lowercase()
            val keyWidth = key.width.toFloat() * unitWidth
            drawKey(canvas, left, top, keyWidth, height, labelToDraw)

            if (isTopRow && index in 0..9) {
                val numberHint = if (index == 9) "0" else (index + 1).toString()
                textPaint.textSize = minOf(
                    TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, 10f, resources.displayMetrics),
                    height * 0.28f
                )
                textPaint.color = secondaryTextColor
                canvas.drawText(
                    numberHint,
                    left + keyWidth * 0.80f,
                    top + height * 0.33f,
                    textPaint
                )
            }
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
            customTextColor = if (isShiftActive) onAccentColor else null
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
        val unitWidth = (contentWidth - 6f * gap) / 11.7f
        val spacebarWidth = bottomRowWeights[3] * unitWidth
        val spacebarLeft = startX + (contentWidth - spacebarWidth) / 2f

        val lefts = FloatArray(7)
        val widths = FloatArray(7)

        widths[3] = spacebarWidth
        lefts[3] = spacebarLeft

        widths[2] = bottomRowWeights[2] * unitWidth
        lefts[2] = spacebarLeft - gap - widths[2]

        widths[1] = bottomRowWeights[1] * unitWidth
        lefts[1] = lefts[2] - gap - widths[1]

        widths[0] = bottomRowWeights[0] * unitWidth
        lefts[0] = lefts[1] - gap - widths[0]

        widths[4] = bottomRowWeights[4] * unitWidth
        lefts[4] = spacebarLeft + spacebarWidth + gap

        widths[5] = bottomRowWeights[5] * unitWidth
        lefts[5] = lefts[4] + widths[4] + gap

        widths[6] = bottomRowWeights[6] * unitWidth
        lefts[6] = lefts[5] + widths[5] + gap

        bottomLabels.forEachIndexed { index, label ->
            val keyWidth = widths[index]
            val left = lefts[index]
            val isEnter = index == 6
            val isFunction = index == 0 || index == 1 || index == 5 || index == 6
            drawKey(
                canvas,
                left,
                top,
                keyWidth,
                height,
                label,
                isFunction,
                tokens.typography.keyTextSize,
                customBgColor = if (isEnter) ColorUtils.toArgbInt(tokens.colors.danger) else null,
                customTextColor = if (isEnter) android.graphics.Color.WHITE else null
            )
            val glyph = bottomRowGlyphAt(index)
            if (glyph != null) {
                keyGlyphPainter.draw(
                    canvas,
                    glyph,
                    left + keyWidth / 2f,
                    top + height / 2f,
                    (keyGlyphSizeDp(geometry.iconSize, index) * density).toFloat(),
                    if (isEnter) android.graphics.Color.WHITE else keyTextColor,
                    layoutDirection
                )
            }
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
        // Reference shape language (CR-0002): keys at least as wide as they are tall draw
        // as full stadium pills; narrower keys draw as rounded squares with the theme
        // corner radius.
        val radius = if (keyWidth >= keyHeight) {
            minOf(keyHeight / 2f, keyWidth / 2f)
        } else {
            minOf(keyRadiusPx, keyHeight / 2f, keyWidth / 2f)
        }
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
