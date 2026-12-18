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
import app.sanskript.enginemath.calculator.CalculatorEngine
import app.sanskript.keyboardview.calculator.CalcDrawerItem
import app.sanskript.keyboardview.calculator.CalcDrawerPage
import app.sanskript.keyboardview.calculator.CalcEffect
import app.sanskript.keyboardview.calculator.CalcKeyId
import app.sanskript.keyboardview.calculator.CalcKeyGlyph
import app.sanskript.keyboardview.calculator.CalcKeyStyle
import app.sanskript.keyboardview.calculator.CalcDrawerContent
import app.sanskript.keyboardview.calculator.CalcRect
import app.sanskript.keyboardview.calculator.CalculatorGeometry
import app.sanskript.keyboardview.calculator.CalculatorPressTarget
import app.sanskript.keyboardview.calculator.CalculatorState
import app.sanskript.keyboardview.library.LibraryPanelController
import app.sanskript.keyboardview.library.LibraryPanelLayout
import app.sanskript.keyboardview.library.LibraryPanelState
import app.sanskript.symbols.LibraryDatabase
import app.sanskript.symbols.LibraryItem
import app.sanskript.symbols.LibraryRepository
import app.sanskript.symbols.LibraryTab
import app.sanskript.symbols.UserLibraryStore
import app.sanskript.clipboard.ClipEntry
import app.sanskript.clipboard.ClipboardManager
import app.sanskript.clipboard.ClipboardPanelReducer
import app.sanskript.clipboard.ClipboardPanelState
import app.sanskript.clipboard.ClipboardTab
import app.sanskript.clipboard.SystemClipboardBridge
import java.io.File
import java.util.concurrent.Executors
import app.sanskript.keyboardview.longpress.NumberAlternatives
import app.sanskript.keyboardview.longpress.NumberContext
import app.sanskript.theme.ColorUtils
import app.sanskript.theme.ThemeTokens
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/** Bottom-row key widths in key units: Symbol Library, comma, emoji, space, AI, period, Enter. */
internal val bottomRowWeights: List<Float> = listOf(1.8f, 0.9f, 1.0f, 5.1f, 1.0f, 0.9f, 1.8f)

/** Drawn legends for the weighted bottom row; one per weight, Enter included. */
internal val bottomLabels = listOf("", ",", "", "", "", ".", "")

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

    /** Clamps a theme radius to the keyboard's shared rounded-rectangle proportion. */
    internal fun keyCornerRadiusPx(
        requestedRadiusPx: Double,
        keyHeightPx: Double,
        keyWidthPx: Double,
        radiusHeightRatio: Double
    ): Double = minOf(requestedRadiusPx, keyHeightPx * radiusHeightRatio, keyWidthPx * 0.5)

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
            KeyboardPreset.BALANCED -> setOf(1, 2, 8)
            KeyboardPreset.MINIMAL -> setOf(0, 1)
            KeyboardPreset.FOCUS -> setOf(0, 1, 2)
        }
        val hiddenRows = if (isLandscape) {
            baseHiddenRows + setOf(1, 2, 8)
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
                    KeyboardPreset.COMFORT -> 0.74
                    KeyboardPreset.BALANCED -> 0.74
                    KeyboardPreset.MINIMAL -> 0.64
                    KeyboardPreset.FOCUS -> 0.64
                }
            } else {
                // Portrait: preserve the six-section Balanced row tokens at a 914dp
                // reference height. Other presets keep their documented stack proportions.
                when (preset) {
                    KeyboardPreset.COMFORT -> 0.46
                    KeyboardPreset.BALANCED -> 0.337
                    KeyboardPreset.MINIMAL -> 0.37
                    KeyboardPreset.FOCUS -> 0.33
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
        // Key spacing comes straight from the theme token (ThemeShape.keySpacing).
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

    /** Returns one key's left edge on the shared layout pitch grid. */
    fun layoutKeyLeftDp(key: LayoutKey, measurement: KeyboardStackMeasurement): Double =
        measurement.contentStartDp + key.x * (measurement.letterKeyWidthDp + measurement.keySpacingDp)

    /** Returns the visual width of a key, including any gaps spanned by a multi-unit key. */
    fun layoutKeyWidthDp(key: LayoutKey, measurement: KeyboardStackMeasurement): Double =
        key.width * measurement.letterKeyWidthDp + maxOf(0.0, key.width - 1.0) * measurement.keySpacingDp

    /** Returns the horizontal center of a layout key on the shared pitch grid. */
    fun layoutKeyCenterDp(key: LayoutKey, measurement: KeyboardStackMeasurement): Double =
        layoutKeyLeftDp(key, measurement) + layoutKeyWidthDp(key, measurement) / 2.0

    /** Returns the Shift key width that fills the remaining left edge without moving letter anchors. */
    fun shiftKeyWidthDp(keys: List<LayoutKey>, measurement: KeyboardStackMeasurement): Double {
        if (keys.isEmpty()) return 0.0
        return (layoutKeyLeftDp(keys.first(), measurement) - measurement.contentStartDp - measurement.keySpacingDp)
            .coerceAtLeast(0.0)
    }

    /** Returns the Backspace key's left edge after the final letter and one standard gap. */
    fun backspaceLeftDp(keys: List<LayoutKey>, measurement: KeyboardStackMeasurement): Double {
        if (keys.isEmpty()) return measurement.contentStartDp
        val last = keys.last()
        return layoutKeyLeftDp(last, measurement) + layoutKeyWidthDp(last, measurement) + measurement.keySpacingDp
    }

    /** Returns the Backspace key width that fills the remaining right edge. */
    fun backspaceKeyWidthDp(keys: List<LayoutKey>, measurement: KeyboardStackMeasurement): Double =
        (measurement.contentStartDp + measurement.contentWidthDp - backspaceLeftDp(keys, measurement))
            .coerceAtLeast(0.0)

    /**
     * Returns the shared edge-key width in dp: the left/right cursor arrows, the "#123" key,
     * and Enter all render at exactly this width so the keyboard's edge columns stay balanced.
     */
    fun edgeKeyWidthDp(measurement: KeyboardStackMeasurement): Double =
        bottomRowWeights[6] * bottomRowUnitWidthDp(measurement)

    /** Returns the bottom-row unit width in dp for the current weights and measurement. */
    fun bottomRowUnitWidthDp(
        measurement: KeyboardStackMeasurement,
        weights: List<Float> = bottomRowWeights
    ): Double =
        (measurement.contentWidthDp - (weights.size - 1) * measurement.keySpacingDp) / weights.sum()

    /** Returns a bottom-row key's left edge using the same weighted rectangles as drawing. */
    fun bottomRowKeyLeftDp(
        index: Int,
        weights: List<Float>,
        measurement: KeyboardStackMeasurement
    ): Double {
        if (index !in weights.indices) return measurement.contentStartDp
        val unitWidth = bottomRowUnitWidthDp(measurement, weights)
        var left = measurement.contentStartDp
        var i = 0
        while (i < index) {
            left += weights[i] * unitWidth + measurement.keySpacingDp
            i++
        }
        return left
    }

    /** Returns a bottom-row key's rendered width. */
    fun bottomRowKeyWidthDp(
        index: Int,
        weights: List<Float>,
        measurement: KeyboardStackMeasurement
    ): Double = if (index in weights.indices) {
        weights[index] * bottomRowUnitWidthDp(measurement, weights)
    } else {
        0.0
    }

    /** Returns a bottom-row key's horizontal center. */
    fun bottomRowKeyCenterDp(
        index: Int,
        weights: List<Float>,
        measurement: KeyboardStackMeasurement
    ): Double = bottomRowKeyLeftDp(index, weights, measurement) +
        bottomRowKeyWidthDp(index, weights, measurement) / 2.0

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
        measurement: KeyboardStackMeasurement
    ): Int {
        if (keys.isEmpty() || !xDp.isFinite()) return -1
        val minX = measurement.contentStartDp - measurement.sidePaddingDp
        val maxX = measurement.contentStartDp + measurement.contentWidthDp + measurement.sidePaddingDp
        if (xDp < minX || xDp >= maxX) return -1

        val gap = measurement.keySpacingDp
        if (row == 6) {
            val firstLeft = layoutKeyLeftDp(keys.first(), measurement)
            val shiftVisualRight = firstLeft - gap
            val shiftHitRight = (shiftVisualRight + firstLeft) / 2.0
            if (xDp < shiftHitRight) return -1

            var index = 0
            while (index < keys.size) {
                val key = keys[index]
                val left = layoutKeyLeftDp(key, measurement)
                val right = left + layoutKeyWidthDp(key, measurement)
                val hitLeft = if (index == 0) shiftHitRight else {
                    val previous = keys[index - 1]
                    val previousRight = layoutKeyLeftDp(previous, measurement) + layoutKeyWidthDp(previous, measurement)
                    (previousRight + left) / 2.0
                }
                val nextLeft = if (index == keys.lastIndex) {
                    backspaceLeftDp(keys, measurement)
                } else {
                    layoutKeyLeftDp(keys[index + 1], measurement)
                }
                val hitRight = (right + nextLeft) / 2.0
                if (xDp >= hitLeft && xDp < hitRight) return index
                index++
            }
            return if (xDp >= backspaceLeftDp(keys, measurement) - gap / 2.0 && xDp < maxX) keys.size else -1
        }

        var index = 0
        while (index < keys.size) {
            val key = keys[index]
            val left = layoutKeyLeftDp(key, measurement)
            val right = left + layoutKeyWidthDp(key, measurement)
            val hitLeft = if (index == 0) minX else {
                val prev = keys[index - 1]
                val prevRight = layoutKeyLeftDp(prev, measurement) + layoutKeyWidthDp(prev, measurement)
                (prevRight + left) / 2.0
            }
            val hitRight = if (index == keys.size - 1) maxX else {
                val next = keys[index + 1]
                val nextLeft = layoutKeyLeftDp(next, measurement)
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
        val unitWidth = bottomRowUnitWidthDp(measurement, weights)
        var left = measurement.contentStartDp
        var index = 0
        while (index < weights.size) {
            val width = weights[index] * unitWidth
            val hitLeft = if (index == 0) minX else left - gap / 2.0
            val right = left + width
            val hitRight = if (index == weights.lastIndex) maxX else right + gap / 2.0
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
    fun arrowKeyIndexAtDp(xDp: Double, measurement: KeyboardStackMeasurement): Int {
        if (!xDp.isFinite()) return -1
        val minX = measurement.contentStartDp - measurement.sidePaddingDp
        val maxX = measurement.contentStartDp + measurement.contentWidthDp + measurement.sidePaddingDp
        val arrowWidth = edgeKeyWidthDp(measurement)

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

    /** Stack row index of the cursor-arrow row. */
    const val ARROW_ROW_INDEX = 8

    /**
     * Whether ACTION_UP should (re-)dispatch the key under the original touch-down row.
     *
     * Every row except the arrow row dispatches on UP because press visuals resolve there.
     * The arrow row fires its move on ACTION_DOWN and owns the long-press repeat; a second
     * dispatch on UP would move the cursor twice per tap (regression: field showed "1ab"
     * after seed "ab" + one left tap + digit).
     */
    fun shouldDispatchInputOnUp(
        touchDownRow: Int,
        longPressTriggered: Boolean,
        imePickerTriggered: Boolean,
        movedBeyondTouchSlop: Boolean = false
    ): Boolean = !imePickerTriggered && !longPressTriggered && touchDownRow >= 0 &&
        touchDownRow != ARROW_ROW_INDEX && !movedBeyondTouchSlop

    fun shouldSelectSuggestionOnUp(
        isDragging: Boolean,
        movedBeyondTouchSlop: Boolean
    ): Boolean = !isDragging && !movedBeyondTouchSlop
}

internal enum class BottomRowLongPressAction {
    SHOW_IME_PICKER
}

internal fun resolveBottomRowLongPressAction(
    keyIndex: Int,
    isLongPress: Boolean
): BottomRowLongPressAction? =
    if (keyIndex == 0 && isLongPress) BottomRowLongPressAction.SHOW_IME_PICKER else null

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
    private val onDismissKeyboard: () -> Unit = {},
    private var preset: KeyboardPreset = KeyboardPreset.BALANCED
) : View(context) {
    private val toolbarPainter = ToolbarIconPainter()
    private val keyGlyphPainter = KeyGlyphPainter()

    // --- Clipboard panel (CR-0012, CL01–CL09/CL17) --------------------------------------
    /** Shared clipboard history; the IME attaches persistence + the system bridge. */
    val clipboardManager = ClipboardManager()

    /** Notifies the IME after any history mutation so it can persist the snapshot. */
    var onClipboardChanged: (() -> Unit)? = null

    private var clipboardBridge: SystemClipboardBridge? = null
    private var clipboardPanelState = ClipboardPanelState()
    private var clipboardPrivacyLocked = false
    private var clipboardScrollPx = 0f
    private var clipboardScrollStartY = 0f
    private var clipboardScrollStartPx = 0f
    private var clipboardChipScrollPx = 0f
    private var clipboardChipScrollStartX = 0f
    private var clipboardChipScrollStartPx = 0f
    private var clipboardDragging = false
    private var clipboardChipDragging = false
    private var clipboardPressedCard = -1
    private var clipboardPressedTab: ClipboardTab? = null
    private var clipboardPressedHeader: ClipboardPanelLayout.HeaderHit? = null
    private var clipboardPressedChip = -1
    private var clipboardPressedSearchKey: ClipboardPanelLayout.SearchKeyHit? = null
    private var clipboardLongPressTriggered = false

    /** Per-frame wrap memo for clip card titles/bodies (scroll redraws reuse cached lines). */
    private val clipboardWrapMemo = ClipboardPanelLayout.WrapMemo()
    private val editorialGlyphs = listOf("↶", "↷", "⛶", "✂", "⧉", "▣", "Aa", "⌕", "B", "I", "›")
    private val numberLabels = (1..10).map { if (it == 10) "0" else it.toString() }
    private val density = resources.displayMetrics.density
    private val geometry = tokens.keyboardGeometry
    private val keyPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        isFakeBoldText = false
        strokeWidth = 0f
        // CR-0012 (owner request): less-bold key ink. Consumes the theme typography
        // weight token (Paper ships 300); API 28+ maps the weight exactly, older
        // platforms fall back to the regular sans-serif face.
        typeface = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            android.graphics.Typeface.create(
                android.graphics.Typeface.SANS_SERIF,
                tokens.typography.weight.coerceIn(1, 1000),
                false
            )
        } else {
            android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.NORMAL)
        }
    }
    private val keyColor = ColorUtils.toArgbInt(tokens.colors.keyBackground)
    private val functionColor = ColorUtils.toArgbInt(tokens.colors.functionKeyBackground)
    private val keyboardColor = ColorUtils.toArgbInt(tokens.colors.keyboardBackground)
    private val toolbarColor = ColorUtils.toArgbInt(tokens.colors.toolbarBackground)
    private val suggestionTextColor = ColorUtils.toArgbInt(tokens.colors.suggestionText)
    var currentSuggestions: List<String> = listOf("the", "and", "to", "a", "of", "in", "is", "it", "you", "that", "he", "was", "for", "on", "are")
    private var suggestionScrollX: Float = 0f
    private var suggestionTouchDownX: Float = 0f
    private var suggestionScrollXAtDown: Float = 0f
    private var isDraggingSuggestions: Boolean = false

    /**
     * Enter action resolved from the active editor's `EditorInfo` (owner brief §4.5:
     * the key's mark follows the IME action). The IME pushes it on every field change.
     */
    var enterAction: app.sanskript.ime.EnterAction = app.sanskript.ime.EnterAction.KEY_EVENT
        private set

    /** Pushes the Enter action resolved for the newly focused editor. */
    fun setEnterAction(action: app.sanskript.ime.EnterAction) {
        if (enterAction == action) return
        enterAction = action
        invalidate()
    }

    /**
     * Spacebar language indicator (CR-0004, owner brief §5): the actual enabled
     * languages, e.g. `"EN"` or `"FR • EN"` once multilingual layouts are active.
     * The IME owns the value; empty by default so the spacebar stays unlabelled
     * until real language state exists (never hard-coded).
     */
    var spacebarLabel: String = ""
        set(value) {
            if (field == value) return
            field = value
            invalidate()
        }

    // --- Enter long-press menu (vertical glide-select list, docs/18 §8) ----------------
    private var enterMenuShowing = false
    private var enterMenuItems: List<EnterMenuItem> = emptyList()
    private var enterMenuSelectedIndex = -1
    private var enterMenuShowAnimationStartMs = 0L
    private var enterSwipeConsumed = false
    private val pendingEnterSwipe = PendingEnterSwipe()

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
    private val panelBgColor = ColorUtils.toArgbInt(tokens.colors.spanelBackground)
    private val panelSurfaceColor = ColorUtils.toArgbInt(tokens.colors.spanelSurface)
    private val panelTextColor = ColorUtils.toArgbInt(tokens.colors.spanelText)
    private val panelSecondaryColor = ColorUtils.toArgbInt(tokens.colors.spanelSecondaryText)
    private val dangerColor = ColorUtils.toArgbInt(tokens.colors.danger)
    private val pressedColor = ColorUtils.toArgbInt(tokens.colors.keyPressedBackground)
    private val keyRadiusPx = (tokens.shape.keyRadius * density).toFloat()
    private var safeInsetLeftPx = 0
    private var safeInsetRightPx = 0
    private var navigationInsetBottomPx = 0
    private var measurement = measureInitial()
    private var touchDownRow = -1
    private var shifted = false
    private var capsLock = false
    val shiftState = ShiftCommandState()

    /** Arrow-row direction while pressed: 0 = left, 1 = right, -1 = none. */
    private var pressedArrowDirection = -1

    /**
     * Long-press repeat for the cursor arrows (owner request): the first move fires on
     * touch-down, the repeat starts after [ARROW_REPEAT_START_DELAY_MS] and keeps firing
     * every [ARROW_REPEAT_INTERVAL_MS] while the key stays held.
     */
    private val arrowRepeatRunnable = object : Runnable {
        override fun run() {
            when (pressedArrowDirection) {
                0 -> inputTarget.moveLeft()
                1 -> inputTarget.moveRight()
            }
            if (pressedArrowDirection in 0..1) {
                touchHandler.postDelayed(this, ARROW_REPEAT_INTERVAL_MS)
            }
        }
    }

    // --- Backspace Mini Editing Center (G05/G24/T20/AL11; owner spec) -------------------
    /** Keyboard-originated undo/redo history with validated, windowed transactions. */
    private val editingHistory = EditingHistoryTracker()

    /** Floating Undo/Redo/Delete-word menu opened by hold + upward swipe on Backspace. */
    private val backspaceMenu = BackspaceEditingMenu()
    private var backspaceMenuShowAnimationStartMs = 0L
    private var backspaceMenuPressedIndex = -1

    /** True when the current sequence started with a DOWN on the already-open menu (tap mode). */
    private var backspaceMenuTapMode = false

    /** Three-mode Backspace gesture state machine: tap / accelerating hold / swipe-up menu. */
    private val backspaceGesture = BackspaceGestureController()

    /** True while the active touch sequence on Backspace is owned by [backspaceGesture]. */
    private var backspaceOwnedGesture = false

    /**
     * Hold classification timer: fires once [BackspaceGestureController.repeatStartDelayMs]
     * elapses; starts the accelerating repeat or, with an active selection, deletes the
     * selection exactly once (owner spec §4: never continue past a selection).
     */
    private val backspaceHoldTimer = Runnable {
        applyBackspaceEffects(backspaceGesture.onHoldElapsed(android.os.SystemClock.uptimeMillis()))
        if (backspaceGesture.phase == BackspaceGesturePhase.REPEATING) {
            touchHandler.postDelayed(backspaceRepeatRunnable, backspaceGesture.currentRepeatIntervalMs())
        }
    }

    /**
     * Accelerating repeat deletion: one grapheme cluster per tick (never half an emoji),
     * interval shrinking toward the floor; release stops immediately (owner spec §4).
     */
    private val backspaceRepeatRunnable = object : Runnable {
        override fun run() {
            if (backspaceGesture.phase != BackspaceGesturePhase.REPEATING) return
            executeBackspaceDelete()
            touchHandler.postDelayed(this, backspaceGesture.currentRepeatIntervalMs())
        }
    }
    private val touchHandler = Handler(Looper.getMainLooper())
    private val gestureArbiter = GestureArbiter(
        holdDelayMs = ViewConfiguration.getLongPressTimeout().toLong()
    )
    private val independentTapTracker = IndependentTapTracker()
    private var primaryPointerId = -1
    private var primaryPointerLifted = false
    private var pressedBottomKeyIndex = -1
    private var pressedNumberIndex = -1
    private var imePickerLongPressTriggered = false
    private val imePickerLongPress = Runnable {
        val action = resolveBottomRowLongPressAction(pressedBottomKeyIndex, isLongPress = true)
        if (touchDownRow == 7 && action == BottomRowLongPressAction.SHOW_IME_PICKER &&
            gestureArbiter.onHold()
        ) {
            gestureArbiter.onPopupOpened()
            independentTapTracker.claimPointerOwnership()
            imePickerLongPressTriggered = true
            onShowImePicker()
        }
    }

    val popupManager = PopupManager()
    private var popupShowAnimationStartMs: Long = 0L

    /**
     * Floating-window renderer for long-press popups (CR-0012): popups appear UPWARD
     * above the pressed key in their own non-touchable window, so even top-row keys
     * never flip the popup downward over the keys below. Canvas drawing remains the
     * fallback when the view has no window token (layout preview / detached state).
     */
    private var longPressOverlay: app.sanskript.keyboardview.longpress.LongPressPopup? = null
    private var popupOverlayActive = false
    private val windowLocationCache = IntArray(2)

    // --- Bimanual calculator panel (CR-0005, TL01/MF01) --------------------------------
    private var calculatorOpen = false
    private var calculatorState = CalculatorState()
    private var calculatorPressedTarget: CalculatorPressTarget? = null
    /** true while a drawer drag is scrolling content (suppresses long-press). */
    private var calculatorScrolling = false
    private var calculatorTabScrolling = false

    /** Drawer drag start Y for scroll gesture detection. */
    private var calculatorScrollStartY = 0f
    private var calculatorScrollStartX = 0f

    /** Drawer drag accumulated scroll offset while dragging. */
    private var calculatorScrollStartPx = 0f
    private var calculatorTabScrollStartPx = 0f
    private var calculatorDrawerScrollPx = 0f
    private var calculatorTabScrollPx = 0f
    private var calculatorLongPressTriggered = false
    private val calculatorLongPress = Runnable {
        val target = calculatorPressedTarget
        if (target is CalculatorPressTarget.DrawerItem &&
            target.item is CalcDrawerItem.HistoryEntry &&
            target.page == CalcDrawerPage.HISTORY
        ) {
            calculatorLongPressTriggered = true
            calculatorState = calculatorState.onDrawerItem(
                CalcDrawerPage.HISTORY,
                target.item,
                longPress = true
            ).first
            calculatorPressedTarget = null
            invalidate()
        }
    }

    /** True while the calculator panel replaces the keyboard rows. */
    fun isCalculatorOpen(): Boolean = calculatorOpen

    /** Opens the calculator panel (toolbar calculator icon). */
    fun openCalculator() {
        calculatorOpen = true
        if (clipboardPanelState.open) closeClipboardPanel()
        dismissPopup()
        calculatorPressedTarget = null
        calculatorTabScrollPx = 0f
        calculatorDrawerScrollPx = 0f
        invalidate()
    }

    /** Closes the calculator panel and resets its session state. */
    fun closeCalculator() {
        calculatorOpen = false
        calculatorState = calculatorState.reset()
        calculatorPressedTarget = null
        calculatorDrawerScrollPx = 0f
        calculatorTabScrollPx = 0f
        invalidate()
    }

    var numberContext: NumberContext = NumberContext.ORDINARY
        private set
    var longPressTimeoutMs: Long = ViewConfiguration.getLongPressTimeout().toLong()

    // --- Universal library panel (CR-0011/ADR-0010) --------------------------------
    // The panel replaces the keyboard rows inside this view (calculator-panel
    // pattern): outer IME height, insets, and the active InputTarget are untouched.
    private val libraryExecutor = Executors.newSingleThreadExecutor { runnable ->
        Thread(runnable, "SanskriptLibraryLoader").apply { isDaemon = true }
    }
    private val libraryStore by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        UserLibraryStore(File(context.filesDir, "library")).also { store ->
            libraryExecutor.execute { store.load() }
        }
    }
    private val libraryRepository by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        LibraryRepository(LibraryDatabase(context), libraryStore)
    }
    private val libraryController: LibraryPanelController =
        LibraryPanelController(
            repositoryProvider = { libraryRepository },
            storeProvider = { libraryStore },
            background = libraryExecutor,
            mainHandler = touchHandler,
            onStateChanged = { invalidate() },
            onInsert = { payload ->
                val sent = inputTarget.sendText(payload)
                if (sent) {
                    recordInsertedText(payload)
                    // Rev 6 §69.5: grid taps confirm with pressed-state + haptic
                    // only; the "Inserted" pill is reserved for the detail
                    // sheet's Insert button and anchors to that sheet.
                    if (libraryController.state.detail != null) {
                        libraryLastInsertedAtMs = android.os.SystemClock.uptimeMillis()
                    }
                    performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                    invalidate()
                }
                sent
            },
            onCopy = { text -> copyToClipboard(text) },
        )
    private var libraryScrollPx = 0f
    private var libraryChipScrollPx = 0f
    private var libraryChipScrollStartX = 0f
    private var libraryChipScrollStartPx = 0f
    private var libraryChipDragging = false
    private var libraryGridDragging = false
    private var libraryScrollStartY = 0f
    private var libraryScrollStartPx = 0f
    private var libraryPressedCell: Pair<Int, Int>? = null
    private var libraryPressedChipIndex = -1
    private var libraryPressedSearchKey: LibraryPanelLayout.SearchKeyHit? = null
    private var libraryLongPressTriggered = false
    private var libraryLastInsertedAtMs = 0L
    private var libraryHasGlyphCache = HashMap<Int, Boolean>()
    private val libraryGridLongPress = Runnable {
        val cell = libraryPressedCell ?: return@Runnable
        if (libraryGridDragging || libraryLongPressTriggered) return@Runnable
        libraryLongPressTriggered = true
        val item = libraryController.state.results.getOrNull(cell.first * libraryColumns() + cell.second)
        if (item != null) {
            performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
            libraryController.openDetail(item)
        }
        libraryPressedCell = null
        invalidate()
    }

    /** True while the UniversalLibraryPanel replaces the keyboard rows. */
    fun isLibraryOpen(): Boolean = libraryController.state.open

    /** Opens the shared panel on [tab] (bottom-row index 0 / 2 entry points). */
    fun openLibraryPanel(tab: LibraryTab) {
        if (calculatorOpen) closeCalculator()
        if (clipboardPanelState.open) closeClipboardPanel()
        libraryController.dispatch(LibraryPanelState.Action.Open(tab))
    }

    /** Closes the panel and returns to the ordinary keyboard rows. */
    fun closeLibraryPanel() {
        libraryController.dispatch(LibraryPanelState.Action.Close)
    }

    /**
     * Back order (docs/12 §9, K07): detail sheet → search mode → panel;
     * returns false when the panel is not open so the IME can hide the keyboard.
     */
    fun handleLibraryBack(): Boolean = libraryController.handleBack()

    private fun libraryColumns(): Int =
        LibraryPanelLayout.gridSpec(width / density).columns

    private fun copyToClipboard(text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? android.content.ClipboardManager
        clipboard?.setPrimaryClip(android.content.ClipData.newPlainText("character", text))
    }

    private var touchDownX: Float = 0f
    private var touchDownY: Float = 0f
    private var longPressTriggered = false

    private var pressedKeyId: String? = null
    private var pressedKeyX: Float = 0f
    private var pressedKeyY: Float = 0f
    private var pressedKeyWidth: Float = 0f
    private var pressedKeyHeight: Float = 0f

    private var pressedHitIndex: Int = -1

    /**
     * Raw hit-test zone of the pressed letter-row key, including the special row-6
     * zones (`-1` = shift, `keys.size` = backspace) so draw can tint the exact
     * pressed keycap; [pressedHitIndex] alone cannot distinguish shift from backspace.
     */
    private var pressedZone: Int = Int.MIN_VALUE

    private val keyLongPressRunnable = Runnable {
        if (touchDownRow < 0 || gestureArbiter.movedBeyondSlop) return@Runnable

        // Enter long-press opens the contextual action menu (owner brief §4.5, G07):
        // a vertical glide-select list of only the actions valid for this editor.
        if (touchDownRow == 7 && pressedBottomKeyIndex == 6) {
            val items = EnterMenuBuilder.build(enterAction)
            if (items.isEmpty()) return@Runnable
            if (!gestureArbiter.onHold()) return@Runnable
            gestureArbiter.onPopupOpened()
            independentTapTracker.claimPointerOwnership()
            longPressTriggered = true
            performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
            enterMenuItems = items
            // No option pre-selected: a plain release without sliding cancels.
            enterMenuSelectedIndex = -1
            enterMenuShowing = true
            enterMenuShowAnimationStartMs = android.os.SystemClock.uptimeMillis()
            invalidate()
            return@Runnable
        }

        val keyId = pressedKeyId ?: return@Runnable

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
            if (!gestureArbiter.onHold()) return@Runnable
            gestureArbiter.onPopupOpened()
            independentTapTracker.claimPointerOwnership()
            longPressTriggered = true
            performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
            // No option is pre-selected: releasing without sliding cancels predictably.
            popupManager.showPopup(keyId, alternatives, initialIndex = -1, context = numberContext)
            popupShowAnimationStartMs = android.os.SystemClock.uptimeMillis()
            showLongPressOverlay(alternatives)
            invalidate()
        }
    }

    /**
     * Shows the long-press alternatives in a floating window above the pressed key when
     * attached to the IME window; otherwise the in-canvas popup remains the renderer.
     */
    private fun showLongPressOverlay(alternatives: List<String>) {
        if (!isAttachedToWindow || windowToken == null) return
        val overlay = longPressOverlay ?: app.sanskript.keyboardview.longpress.LongPressPopup(
            context = context,
            tokens = tokens,
            onSelected = { selected ->
                inputTarget.sendText(selected)
                recordInsertedText(selected)
                performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
            }
        ).also { longPressOverlay = it }
        overlay.show(
            parentView = this,
            anchorKeyX = pressedKeyX,
            anchorKeyY = pressedKeyY,
            keyWidth = pressedKeyWidth,
            keyHeight = pressedKeyHeight,
            alternatives = alternatives,
            initialIndex = -1
        )
        popupOverlayActive = overlay.isShowing
    }

    /** Maps a view-local motion event to screen coordinates for the overlay popup. */
    private fun updateOverlayPopupSelection(event: MotionEvent) {
        val overlay = longPressOverlay ?: return
        getLocationOnScreen(windowLocationCache)
        overlay.updateTouchPosition(
            windowLocationCache[0] + event.x,
            windowLocationCache[1] + event.y
        )
    }

    /** Long-press on a clip card copies it to the system clipboard (docs/18 §12.1). */
    private val clipboardCardLongPress = Runnable {
        val index = clipboardPressedCard
        if (index < 0 || clipboardDragging || clipboardLongPressTriggered) return@Runnable
        clipboardLongPressTriggered = true
        val clip = clipboardPanelState.clips.getOrNull(index)
        if (clip != null) {
            copyClipToSystem(clip)
            showClipboardBanner(context.getString(R.string.clipboard_banner_copied))
            performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
        }
        clipboardPressedCard = -1
        invalidate()
    }

    private val gestureCallbackCancellation = GestureCallbackCancellation(
        removeCallback = { callback -> touchHandler.removeCallbacks(callback) },
        keyLongPress = keyLongPressRunnable,
        imePickerLongPress = imePickerLongPress,
        deleteRepeat = backspaceRepeatRunnable,
        backspaceHold = backspaceHoldTimer,
        arrowRepeat = arrowRepeatRunnable,
        calculatorHistoryLongPress = calculatorLongPress,
        clipboardCardLongPress = clipboardCardLongPress
    )

    fun setNumberContext(context: NumberContext) {
        numberContext = context
    }

    fun setLongPressTimeout(timeoutMs: Long) {
        longPressTimeoutMs = timeoutMs.coerceAtLeast(0L)
        gestureArbiter.setHoldDelayMs(longPressTimeoutMs)
    }

    fun isPopupShowing(): Boolean = popupManager.isShowing

    fun dismissPopup() {
        popupManager.dismiss()
        if (popupOverlayActive) {
            longPressOverlay?.dismiss()
            popupOverlayActive = false
        }
        dismissEnterMenu()
        dismissBackspaceMenu()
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
        if (calculatorOpen) {
            drawCalculatorPanel(canvas)
            return
        }
        if (clipboardPanelState.open) {
            drawClipboardPanel(canvas)
            return
        }
        if (libraryController.state.open) {
            drawLibraryPanel(canvas)
            return
        }
        var visibleIndex = 0
        while (visibleIndex < measurement.visibleRows.size) {
            val rowIndex = measurement.visibleRows[visibleIndex]
            val top = (measurement.rowTopsDp[rowIndex] * density).toFloat()
            val height = (measurement.rowHeightsDp[rowIndex] * density).toFloat()
            drawRow(canvas, rowIndex, top, height)
            visibleIndex++
        }
        drawLongPressPopup(canvas)
        drawEnterMenu(canvas)
        drawBackspaceMenu(canvas)
    }

    /** Geometry of the long-press popup, shared by drawing and slide-selection. */
    private data class PopupFrame(
        val left: Float,
        val top: Float,
        val width: Float,
        val height: Float,
        val cols: Int,
        val rows: Int,
        val itemWidthPx: Float,
        val itemHeightPx: Float,
        val paddingPx: Float
    )

    /**
     * Computes the compact popup frame for the pressed key (owner request: smaller
     * popup, anchored top-left when the key sits in the left half and top-right when it
     * sits in the right half, never clipped by the screen edges).
     */
    private fun popupFrame(options: List<String>): PopupFrame {
        val itemWidthPx = POPUP_ITEM_SIZE_DP * density
        val itemHeightPx = POPUP_ITEM_SIZE_DP * density
        val itemGapPx = POPUP_ITEM_GAP_DP * density
        val paddingPx = POPUP_PADDING_DP * density
        val cornerRadiusPx = POPUP_CORNER_RADIUS_DP * density

        val cols = if (options.size <= POPUP_MAX_SINGLE_ROW_ITEMS) {
            options.size
        } else {
            ceil(options.size / 2f).toInt()
        }
        val rows = if (options.size <= POPUP_MAX_SINGLE_ROW_ITEMS) 1 else 2

        val popupWidth = cols * itemWidthPx + (cols - 1) * itemGapPx + 2 * paddingPx
        val popupHeight = rows * itemHeightPx + (rows - 1) * itemGapPx + 2 * paddingPx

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

        // Owner request (CR-0012): the canvas fallback popup ALWAYS appears upward —
        // when the key sits too high for the full popup, clamp to the view's top edge
        // instead of flipping below the key. (The floating-window path, which is the
        // live renderer on device, positions in screen coordinates above the keyboard.)
        val popupTop = (pressedKeyY - popupHeight - 10f * density).coerceAtLeast(2f * density)
        return PopupFrame(
            left = popupLeft,
            top = popupTop,
            width = popupWidth,
            height = popupHeight,
            cols = cols,
            rows = rows,
            itemWidthPx = itemWidthPx,
            itemHeightPx = itemHeightPx,
            paddingPx = paddingPx
        )
    }

    private fun drawLongPressPopup(canvas: Canvas) {
        // The floating overlay window renders the popup when attached (CR-0012 upward
        // popups); canvas drawing is the no-window-token fallback only.
        if (!popupManager.isShowing || popupOverlayActive) return
        val options = popupManager.currentOptions
        if (options.isEmpty()) return

        val frame = popupFrame(options)
        val cornerRadiusPx = POPUP_CORNER_RADIUS_DP * density
        val itemGapPx = POPUP_ITEM_GAP_DP * density

        // Appear animation (long-press spec): the popup scales up from the pressed key
        // and fades in over ~90ms; skipped when system Reduce Motion is active (Rev 6 §74.8).
        val progress = if (isReducedMotion()) {
            1f
        } else {
            val elapsed = (android.os.SystemClock.uptimeMillis() - popupShowAnimationStartMs)
                .coerceAtLeast(0L)
            (elapsed.toFloat() / POPUP_APPEAR_ANIMATION_MS).coerceIn(0f, 1f)
        }
        val eased = 1f - (1f - progress) * (1f - progress)

        canvas.save()
        if (progress < 1f) {
            val pivotX = frame.left + frame.width / 2f
            val pivotY = frame.top + frame.height
            val scale = 0.88f + 0.12f * eased
            canvas.translate(pivotX, pivotY)
            canvas.scale(scale, scale)
            canvas.translate(-pivotX, -pivotY)
        }
        val drawAlpha = (255f * eased).toInt().coerceIn(0, 255)
        keyPaint.alpha = drawAlpha
        textPaint.alpha = drawAlpha

        val bgRect = android.graphics.RectF(
            frame.left,
            frame.top,
            frame.left + frame.width,
            frame.top + frame.height
        )
        keyPaint.color = ColorUtils.toArgbInt(tokens.colors.popupBackground)
        canvas.drawRoundRect(bgRect, cornerRadiusPx, cornerRadiusPx, keyPaint)

        keyPaint.style = Paint.Style.STROKE
        keyPaint.color = android.graphics.Color.argb(0x1F, 0x1E, 0x1E, 0x1E)
        keyPaint.strokeWidth = 1f * density
        canvas.drawRoundRect(bgRect, cornerRadiusPx, cornerRadiusPx, keyPaint)
        keyPaint.style = Paint.Style.FILL

        options.forEachIndexed { index, item ->
            val col = if (frame.rows == 1) index else index % frame.cols
            val row = if (frame.rows == 1) 0 else index / frame.cols

            val itemLeft = frame.left + frame.paddingPx +
                col * (frame.itemWidthPx + itemGapPx)
            val itemTop = frame.top + frame.paddingPx +
                row * (frame.itemHeightPx + itemGapPx)

            val isSelected = index == popupManager.selectedIndex
            if (isSelected) {
                val pillInset = 3f * density
                val pillRect = android.graphics.RectF(
                    itemLeft + pillInset,
                    itemTop + pillInset,
                    itemLeft + frame.itemWidthPx - pillInset,
                    itemTop + frame.itemHeightPx - pillInset
                )
                keyPaint.color = ColorUtils.toArgbInt(tokens.colors.accent)
                canvas.drawRoundRect(pillRect, 9f * density, 9f * density, keyPaint)
            }

            textPaint.color = if (isSelected) onAccentColor else keyTextColor
            // Scale glyph with the (small) popup item so windows stay low-profile.
            textPaint.textSize = frame.itemHeightPx * (if (isSelected) 0.56f else 0.48f)

            val centerX = itemLeft + frame.itemWidthPx / 2f
            val centerY = itemTop + frame.itemHeightPx / 2f - (textPaint.ascent() + textPaint.descent()) / 2f
            canvas.drawText(item, centerX, centerY, textPaint)
        }
        keyPaint.alpha = 255
        textPaint.alpha = 255
        canvas.restore()
        if (progress < 1f) {
            postInvalidateOnAnimation()
        }
    }

    private fun updatePopupSelection(x: Float, y: Float) {
        if (!popupManager.isShowing) return
        val options = popupManager.currentOptions
        if (options.isEmpty()) return

        val frame = popupFrame(options)
        val itemGapPx = POPUP_ITEM_GAP_DP * density

        val innerX = x - frame.left - frame.paddingPx
        val innerY = y - frame.top - frame.paddingPx

        val deadZone = 80f * density
        // Horizontal dead zone keeps slide-selection smooth at the popup's side edges.
        // Vertically, only a small tolerance below the popup is honored: a finger still
        // on the base key (below the popup) must keep the selection empty so a plain
        // release cancels instead of committing the first alternative.
        val bottomTolerance = 8f * density
        val isWithin = x >= frame.left - deadZone && x <= frame.left + frame.width + deadZone &&
            y >= frame.top - deadZone && y <= frame.top + frame.height + bottomTolerance

        if (!isWithin) {
            if (popupManager.selectedIndex != -1) {
                popupManager.updateSelection(-1)
                invalidate()
            }
            return
        }

        val pitchX = frame.itemWidthPx + itemGapPx
        val pitchY = frame.itemHeightPx + itemGapPx
        val col = (innerX / pitchX).toInt().coerceIn(0, frame.cols - 1)
        val row = (innerY / pitchY).toInt().coerceIn(0, frame.rows - 1)
        val idx = if (frame.rows == 1) col else row * frame.cols + col
        val newIndex = if (idx in options.indices) idx else -1

        if (newIndex != popupManager.selectedIndex) {
            popupManager.updateSelection(newIndex)
            if (newIndex >= 0) {
                performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
            }
            invalidate()
        }
    }

    // --- Enter long-press menu (vertical glide-select, docs/18 §8) ---------------------

    /**
     * Rect of the Enter key in view coordinates, shared by menu anchoring and the
     * swipe handler; derived from the same weight math as [drawBottomRow] so the
     * menu always sits exactly above the drawn key.
     */
    private fun enterKeyRect(): android.graphics.RectF {
        val left = (
            KeyboardStackGeometry.bottomRowKeyLeftDp(6, bottomRowWeights, measurement) * density
            ).toFloat()
        val width = (
            KeyboardStackGeometry.bottomRowKeyWidthDp(6, bottomRowWeights, measurement) * density
            ).toFloat()
        val top = (measurement.rowTopsDp[7] * density).toFloat()
        val height = (measurement.rowHeightsDp[7] * density).toFloat()
        return android.graphics.RectF(
            left,
            top,
            left + width,
            top + height
        )
    }

    /** Vertical menu frame: one 48dp icon row per action, anchored above the Enter key. */
    private fun enterMenuFrame(): PopupFrame {
        val densityPx = density
        val itemWidthPx = minOf(
            ENTER_MENU_ITEM_WIDTH_DP * densityPx,
            (measurement.contentWidthDp * densityPx).toFloat()
        )
        val itemHeightPx = ENTER_MENU_ITEM_HEIGHT_DP * densityPx
        val itemGapPx = POPUP_ITEM_GAP_DP * densityPx
        val paddingPx = ENTER_MENU_PADDING_DP * densityPx
        val rows = enterMenuItems.size
        val popupWidth = itemWidthPx + 2 * paddingPx
        val popupHeight = rows * itemHeightPx + (rows - 1) * itemGapPx + 2 * paddingPx

        val key = enterKeyRect()
        val keyCenterX = key.centerX()
        val keyboardCenterX = width / 2f
        var popupLeft = keyCenterX - popupWidth / 2f
        val margin = 8f * densityPx
        val maxRight = width.toFloat() - margin
        popupLeft = popupLeft.coerceIn(margin, max(margin, maxRight - popupWidth))

        var popupTop = key.top - popupHeight - 10f * densityPx
        if (popupTop < margin) {
            popupTop = key.bottom + 10f * densityPx
        }
        return PopupFrame(
            left = popupLeft,
            top = popupTop,
            width = popupWidth,
            height = popupHeight,
            cols = 1,
            rows = rows,
            itemWidthPx = itemWidthPx,
            itemHeightPx = itemHeightPx,
            paddingPx = paddingPx
        )
    }

    /** Icon for a menu item; SUBMIT borrows the editor action's own mark. */
    private fun enterMenuItemGlyph(item: EnterMenuItem): KeyGlyph = when (item) {
        EnterMenuItem.NEW_LINE -> KeyGlyph.RETURN
        EnterMenuItem.SUBMIT -> enterGlyphFor(enterAction)
        EnterMenuItem.DONE -> KeyGlyph.CHECK
        EnterMenuItem.NEXT_FIELD -> KeyGlyph.ARROW_FORWARD
        EnterMenuItem.DISMISS -> KeyGlyph.KEYBOARD_HIDE
    }

    private fun drawEnterMenu(canvas: Canvas) {
        if (!enterMenuShowing) return
        val items = enterMenuItems
        if (items.isEmpty()) return

        val frame = enterMenuFrame()
        val cornerRadiusPx = POPUP_CORNER_RADIUS_DP * density
        val itemGapPx = POPUP_ITEM_GAP_DP * density

        // Same appear animation as the letter popups; skipped under Reduce Motion (Rev 6 §74.8).
        val progress = if (isReducedMotion()) {
            1f
        } else {
            val elapsed = (android.os.SystemClock.uptimeMillis() - enterMenuShowAnimationStartMs)
                .coerceAtLeast(0L)
            (elapsed.toFloat() / POPUP_APPEAR_ANIMATION_MS).coerceIn(0f, 1f)
        }
        val eased = 1f - (1f - progress) * (1f - progress)

        canvas.save()
        if (progress < 1f) {
            val pivotX = frame.left + frame.width / 2f
            val pivotY = frame.top + frame.height
            val scale = 0.88f + 0.12f * eased
            canvas.translate(pivotX, pivotY)
            canvas.scale(scale, scale)
            canvas.translate(-pivotX, -pivotY)
        }
        val drawAlpha = (255f * eased).toInt().coerceIn(0, 255)
        keyPaint.alpha = drawAlpha
        textPaint.alpha = drawAlpha

        val bgRect = android.graphics.RectF(
            frame.left,
            frame.top,
            frame.left + frame.width,
            frame.top + frame.height
        )
        keyPaint.color = ColorUtils.toArgbInt(tokens.colors.popupBackground)
        canvas.drawRoundRect(bgRect, cornerRadiusPx, cornerRadiusPx, keyPaint)

        keyPaint.style = Paint.Style.STROKE
        keyPaint.color = android.graphics.Color.argb(0x1F, 0x1E, 0x1E, 0x1E)
        keyPaint.strokeWidth = 1f * density
        canvas.drawRoundRect(bgRect, cornerRadiusPx, cornerRadiusPx, keyPaint)
        keyPaint.style = Paint.Style.FILL

        items.forEachIndexed { index, item ->
            val itemTop = frame.top + frame.paddingPx +
                index * (frame.itemHeightPx + itemGapPx)

            val isSelected = index == enterMenuSelectedIndex
            if (isSelected) {
                val pillInset = 3f * density
                val pillRect = android.graphics.RectF(
                    frame.left + frame.paddingPx + pillInset,
                    itemTop + pillInset,
                    frame.left + frame.paddingPx + frame.itemWidthPx - pillInset,
                    itemTop + frame.itemHeightPx - pillInset
                )
                keyPaint.color = accentColor
                canvas.drawRoundRect(pillRect, 9f * density, 9f * density, keyPaint)
            }

            keyGlyphPainter.draw(
                canvas,
                enterMenuItemGlyph(item),
                frame.left + frame.paddingPx + frame.itemWidthPx / 2f,
                itemTop + frame.itemHeightPx / 2f,
                (frame.itemHeightPx * 0.46f).coerceAtMost(
                    ENTER_MENU_ICON_MAX_DP * density
                ),
                if (isSelected) onAccentColor else keyTextColor
            )
        }
        keyPaint.alpha = 255
        textPaint.alpha = 255
        canvas.restore()
        if (progress < 1f) {
            postInvalidateOnAnimation()
        }
    }

    /** Slide-selection for the vertical menu; dead zone outside the popup cancels. */
    private fun updateEnterMenuSelection(x: Float, y: Float) {
        if (!enterMenuShowing) return
        val frame = enterMenuFrame()
        val itemGapPx = POPUP_ITEM_GAP_DP * density

        val innerY = y - frame.top - frame.paddingPx
        // docs/12 §4: glide dead zone "outside popup by 48dp"; a finger still on the
        // base key below the popup keeps the selection empty so release cancels.
        val deadZone = 48f * density
        val bottomTolerance = 8f * density
        val isWithin = x >= frame.left - deadZone && x <= frame.left + frame.width + deadZone &&
            y >= frame.top - deadZone && y <= frame.top + frame.height + bottomTolerance

        val newIndex = if (!isWithin) {
            -1
        } else {
            val idx = (innerY / (frame.itemHeightPx + itemGapPx)).toInt()
            if (idx in enterMenuItems.indices) idx else -1
        }

        if (newIndex != enterMenuSelectedIndex) {
            enterMenuSelectedIndex = newIndex
            if (newIndex >= 0) {
                performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
            }
            invalidate()
        }
    }

    /** Executes the selected menu item once and closes the menu. */
    private fun commitEnterMenuSelection() {
        val index = enterMenuSelectedIndex
        val items = enterMenuItems
        dismissEnterMenu()
        if (index !in items.indices) return
        performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
        when (items[index]) {
            EnterMenuItem.NEW_LINE -> {
                inputTarget.performEnter(app.sanskript.ime.EnterAction.NEWLINE)
                recordInsertedText("\n")
            }
            EnterMenuItem.SUBMIT -> inputTarget.performEnter(enterAction)
            EnterMenuItem.DONE -> {
                inputTarget.performEnter(app.sanskript.ime.EnterAction.DONE)
                onDismissKeyboard()
            }
            EnterMenuItem.NEXT_FIELD -> inputTarget.performEnter(app.sanskript.ime.EnterAction.NEXT)
            EnterMenuItem.DISMISS -> onDismissKeyboard()
        }
        if (shiftState.autoCapitalizeEnabled && inputTarget.shouldAutoCapitalize()) {
            shiftState.triggerAutoCapitalize()
        }
        invalidate()
    }

    private fun dismissEnterMenu() {
        enterMenuShowing = false
        enterMenuItems = emptyList()
        enterMenuSelectedIndex = -1
        longPressTriggered = false
        invalidate()
    }

    // --- Backspace Mini Editing Center: menu geometry, draw, actions -------------------

    /** Rect of the Backspace key in view coordinates (row 6, right edge zone). */
    private fun backspaceKeyRect(): android.graphics.RectF {
        val keys = layout.rows[2]
        val left = (KeyboardStackGeometry.backspaceLeftDp(keys, measurement) * density).toFloat()
        val keyWidth = (KeyboardStackGeometry.backspaceKeyWidthDp(keys, measurement) * density).toFloat()
        val top = (measurement.rowTopsDp[6] * density).toFloat()
        val height = (measurement.rowHeightsDp[6] * density).toFloat()
        return android.graphics.RectF(left, top, left + keyWidth, top + height)
    }

    /**
     * Editing-menu frame: three 48dp icon+label rows anchored ABOVE the Backspace key
     * (owner spec: the menu reveals upward; row 6 always leaves room above it), clamped
     * to the view margins. Falls below the key only when no space exists above at all.
     */
    private fun backspaceMenuFrame(): PopupFrame {
        val itemWidthPx = minOf(
            BACKSPACE_MENU_ITEM_WIDTH_DP * density,
            (measurement.contentWidthDp * density).toFloat()
        )
        val itemHeightPx = ENTER_MENU_ITEM_HEIGHT_DP * density
        val itemGapPx = POPUP_ITEM_GAP_DP * density
        val paddingPx = ENTER_MENU_PADDING_DP * density
        val rows = backspaceMenu.items.size.coerceAtLeast(1)
        val popupWidth = itemWidthPx + 2 * paddingPx
        val popupHeight = rows * itemHeightPx + (rows - 1) * itemGapPx + 2 * paddingPx

        val key = backspaceKeyRect()
        val margin = 8f * density
        var popupLeft = key.right - popupWidth
        popupLeft = popupLeft.coerceIn(margin, max(margin, width.toFloat() - margin - popupWidth))

        var popupTop = key.top - popupHeight - 10f * density
        if (popupTop < margin) {
            popupTop = key.bottom + 10f * density
        }
        return PopupFrame(
            left = popupLeft,
            top = popupTop,
            width = popupWidth,
            height = popupHeight,
            cols = 1,
            rows = rows,
            itemWidthPx = itemWidthPx,
            itemHeightPx = itemHeightPx,
            paddingPx = paddingPx
        )
    }

    /** Strict hit-test for tap mode: only enabled chips inside the frame are tappable. */
    private fun backspaceMenuIndexAt(x: Float, y: Float): Int {
        if (!isPointInBackspaceMenuFrame(x, y)) return -1
        val frame = backspaceMenuFrame()
        val innerY = y - frame.top - frame.paddingPx
        if (innerY < 0f) return -1
        val itemGapPx = POPUP_ITEM_GAP_DP * density
        val index = (innerY / (frame.itemHeightPx + itemGapPx)).toInt()
        if (index !in backspaceMenu.items.indices) return -1
        if (!backspaceMenu.items[index].enabled) return -1
        return index
    }

    private fun isPointInBackspaceMenuFrame(x: Float, y: Float): Boolean {
        if (!backspaceMenu.isShowing) return false
        val frame = backspaceMenuFrame()
        return x >= frame.left && x <= frame.left + frame.width &&
            y >= frame.top && y <= frame.top + frame.height
    }

    /** Glide-select for the editing menu; 48dp dead zone outside cancels (docs/12 §4). */
    private fun updateBackspaceMenuSelection(x: Float, y: Float) {
        if (!backspaceMenu.isShowing) return
        val frame = backspaceMenuFrame()
        val itemGapPx = POPUP_ITEM_GAP_DP * density
        val deadZone = 48f * density
        val bottomTolerance = 8f * density
        val isWithin = x >= frame.left - deadZone && x <= frame.left + frame.width + deadZone &&
            y >= frame.top - deadZone && y <= frame.top + frame.height + bottomTolerance

        val newIndex = if (!isWithin) {
            -1
        } else {
            val innerY = y - frame.top - frame.paddingPx
            val idx = (innerY / (frame.itemHeightPx + itemGapPx)).toInt()
            if (idx in backspaceMenu.items.indices && backspaceMenu.items[idx].enabled) idx else -1
        }

        if (newIndex != backspaceMenu.selectedIndex) {
            backspaceMenu.updateSelection(newIndex)
            if (newIndex >= 0) {
                performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
            }
            invalidate()
        }
    }

    /** Executes the selected enabled chip exactly once and closes the menu. */
    private fun commitBackspaceMenuSelection() {
        val item = backspaceMenu.selectedEnabledItem()
        dismissBackspaceMenu()
        if (item == null) return
        performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
        when (item.action) {
            BackspaceMenuAction.UNDO -> editingHistory.undo(inputTarget)
            BackspaceMenuAction.REDO -> editingHistory.redo(inputTarget)
            BackspaceMenuAction.DELETE_WORD -> {
                val deleted = inputTarget.deleteWordBeforeWithText()
                recordDeletedText(deleted)
            }
        }
        invalidate()
    }

    private fun dismissBackspaceMenu() {
        backspaceMenu.dismiss()
        backspaceMenuPressedIndex = -1
        backspaceGesture.onMenuDismissed()
        invalidate()
    }

    private fun openBackspaceMenu() {
        // Close the delete group first: everything deleted during the hold stays ONE
        // undo transaction the user can restore from the menu they just opened.
        editingHistory.closeDeleteGroup()
        independentTapTracker.claimPointerOwnership()
        longPressTriggered = true
        backspaceMenuTapMode = false
        performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
        backspaceMenu.show(
            canUndo = editingHistory.canUndo(inputTarget),
            canRedo = editingHistory.canRedo(inputTarget)
        )
        backspaceMenuShowAnimationStartMs = android.os.SystemClock.uptimeMillis()
        invalidate()
    }

    private fun drawBackspaceMenu(canvas: Canvas) {
        if (!backspaceMenu.isShowing) return
        val items = backspaceMenu.items
        if (items.isEmpty()) return

        val frame = backspaceMenuFrame()
        val cornerRadiusPx = POPUP_CORNER_RADIUS_DP * density
        val itemGapPx = POPUP_ITEM_GAP_DP * density

        // Same appear animation as the other menus; skipped under Reduce Motion (Rev 6 §74.8).
        val progress = if (isReducedMotion()) {
            1f
        } else {
            val elapsed = (android.os.SystemClock.uptimeMillis() - backspaceMenuShowAnimationStartMs)
                .coerceAtLeast(0L)
            (elapsed.toFloat() / POPUP_APPEAR_ANIMATION_MS).coerceIn(0f, 1f)
        }
        val eased = 1f - (1f - progress) * (1f - progress)

        canvas.save()
        if (progress < 1f) {
            val pivotX = frame.left + frame.width / 2f
            val pivotY = frame.top + frame.height
            val scale = 0.88f + 0.12f * eased
            canvas.translate(pivotX, pivotY)
            canvas.scale(scale, scale)
            canvas.translate(-pivotX, -pivotY)
        }
        val drawAlpha = (255f * eased).toInt().coerceIn(0, 255)
        keyPaint.alpha = drawAlpha

        val bgRect = android.graphics.RectF(
            frame.left,
            frame.top,
            frame.left + frame.width,
            frame.top + frame.height
        )
        keyPaint.color = ColorUtils.toArgbInt(tokens.colors.popupBackground)
        canvas.drawRoundRect(bgRect, cornerRadiusPx, cornerRadiusPx, keyPaint)

        keyPaint.style = Paint.Style.STROKE
        keyPaint.color = android.graphics.Color.argb(0x1F, 0x1E, 0x1E, 0x1E)
        keyPaint.strokeWidth = 1f * density
        canvas.drawRoundRect(bgRect, cornerRadiusPx, cornerRadiusPx, keyPaint)
        keyPaint.style = Paint.Style.FILL

        items.forEachIndexed { index, item ->
            val itemTop = frame.top + frame.paddingPx +
                index * (frame.itemHeightPx + itemGapPx)
            val isSelected = index == backspaceMenu.selectedIndex && item.enabled
            if (isSelected) {
                val pillInset = 3f * density
                val pillRect = android.graphics.RectF(
                    frame.left + frame.paddingPx + pillInset,
                    itemTop + pillInset,
                    frame.left + frame.paddingPx + frame.itemWidthPx - pillInset,
                    itemTop + frame.itemHeightPx - pillInset
                )
                keyPaint.color = accentColor
                canvas.drawRoundRect(pillRect, 9f * density, 9f * density, keyPaint)
            }

            // Disabled chips render at 38% alpha (docs/18 §5) and never execute.
            val baseColor = if (isSelected) onAccentColor else keyTextColor
            val itemColor = if (item.enabled) {
                applyAlpha(baseColor, drawAlpha / 255f)
            } else {
                applyAlpha(baseColor, (drawAlpha / 255f) * DISABLED_ITEM_ALPHA)
            }

            keyGlyphPainter.draw(
                canvas,
                backspaceMenuGlyph(item.action),
                frame.left + frame.paddingPx + BACKSPACE_MENU_ICON_CENTER_DP * density,
                itemTop + frame.itemHeightPx / 2f,
                (frame.itemHeightPx * 0.46f).coerceAtMost(ENTER_MENU_ICON_MAX_DP * density),
                itemColor,
                layoutDirection
            )

            textPaint.color = itemColor
            textPaint.textSize = frame.itemHeightPx * BACKSPACE_MENU_LABEL_RATIO
            textPaint.textAlign = Paint.Align.LEFT
            canvas.drawText(
                backspaceMenuLabel(item.action),
                frame.left + frame.paddingPx + BACKSPACE_MENU_LABEL_X_DP * density,
                itemTop + frame.itemHeightPx / 2f - (textPaint.ascent() + textPaint.descent()) / 2f,
                textPaint
            )
            textPaint.textAlign = Paint.Align.CENTER
        }
        keyPaint.alpha = 255
        textPaint.alpha = 255
        canvas.restore()
        if (progress < 1f) {
            postInvalidateOnAnimation()
        }
    }

    private fun backspaceMenuGlyph(action: BackspaceMenuAction): KeyGlyph = when (action) {
        BackspaceMenuAction.UNDO -> KeyGlyph.UNDO
        BackspaceMenuAction.REDO -> KeyGlyph.REDO
        BackspaceMenuAction.DELETE_WORD -> KeyGlyph.DELETE_WORD
    }

    private fun backspaceMenuLabel(action: BackspaceMenuAction): String = context.getString(
        when (action) {
            BackspaceMenuAction.UNDO -> R.string.backspace_menu_undo
            BackspaceMenuAction.REDO -> R.string.backspace_menu_redo
            BackspaceMenuAction.DELETE_WORD -> R.string.backspace_menu_delete_word
        }
    )

    /** Re-applies an alpha fraction to an ARGB color without touching hue. */
    private fun applyAlpha(color: Int, fraction: Float): Int {
        val clamped = fraction.coerceIn(0f, 1f)
        val alpha = (((color ushr 24) and 0xFF) * clamped).toInt().coerceIn(0, 255)
        return (color and 0x00FFFFFF) or (alpha shl 24)
    }

    // --- Backspace gesture effects + history recording ---------------------------------

    private fun applyBackspaceEffects(effects: List<BackspaceEffect>) {
        for (effect in effects) {
            when (effect) {
                BackspaceEffect.DeleteOnce -> executeBackspaceDelete()
                BackspaceEffect.StartRepeat -> {
                    editingHistory.openDeleteGroup()
                    performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                }
                BackspaceEffect.RepeatTick -> executeBackspaceDelete()
                BackspaceEffect.StopRepeat -> {
                    touchHandler.removeCallbacks(backspaceRepeatRunnable)
                    editingHistory.closeDeleteGroup()
                }
                BackspaceEffect.OpenMenu -> openBackspaceMenu()
                BackspaceEffect.ReleaseMenuPointer -> Unit // handled in finishPrimaryTouch
                BackspaceEffect.DismissMenu -> dismissBackspaceMenu()
            }
        }
    }

    /** One grapheme-cluster-safe deletion (selection whole), recorded for undo. */
    private fun executeBackspaceDelete() {
        val deleted = inputTarget.deleteGraphemeBackwardWithText()
        if (deleted != null) {
            recordDeletedText(deleted)
            performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
        }
        backspaceGesture.onRepeatTickExecuted()
    }

    /** Records a keyboard-originated insertion with its post-edit context window. */
    private fun recordInsertedText(text: String) {
        if (text.isEmpty()) return
        val before = inputTarget.getTextBeforeCursor(
            EditingHistoryTracker.CONTEXT_WINDOW + text.length
        ).orEmpty()
        val context = if (before.endsWith(text)) {
            before.substring(0, before.length - text.length)
        } else {
            before
        }
        editingHistory.recordInsertion(text, context)
    }

    /** Records a keyboard-originated deletion with the context remaining before the cursor. */
    private fun recordDeletedText(deleted: String?) {
        if (deleted.isNullOrEmpty()) return
        val context = inputTarget.getTextBeforeCursor(EditingHistoryTracker.CONTEXT_WINDOW).orEmpty()
        editingHistory.recordDeletion(deleted, context)
    }

    /** Records a replacement (e.g. Shift case-cycle transform) as one undo step. */
    private fun recordReplacementText(oldText: String, newText: String) {
        if (oldText == newText) return
        val before = inputTarget.getTextBeforeCursor(
            EditingHistoryTracker.CONTEXT_WINDOW + newText.length
        ).orEmpty()
        val context = if (before.endsWith(newText)) {
            before.substring(0, before.length - newText.length)
        } else {
            before
        }
        editingHistory.recordReplacement(oldText, newText, context)
    }

    /** Field lifecycle hook (owner spec §5): clears undo history on every field switch and
     * disables tracking in secure fields so sensitive text is never held in memory.
     */
    fun onEditorFieldChanged(isSecureField: Boolean) {
        editingHistory.clear()
        editingHistory.setEnabled(!isSecureField)
        dismissBackspaceMenu()
    }

    /** Host selection update hook: drops undo/redo entries whose context no longer matches. */
    fun onExternalCursorMove() {
        editingHistory.onExternalCursorMove(inputTarget)
    }

    /** Respects system Reduce Motion / animator duration scale (Rev 6 §74.8). */
    private fun isReducedMotion(): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            !android.animation.ValueAnimator.areAnimatorsEnabled()
        } else {
            android.provider.Settings.Global.getFloat(
                context.contentResolver,
                android.provider.Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            ) == 0f
        }

    /** Back order (K07): the editing menu dismisses before panels and keyboard hide. */
    fun handleBackspaceMenuBack(): Boolean {
        if (!backspaceMenu.isShowing) return false
        dismissBackspaceMenu()
        return true
    }

    /** True while the Backspace editing menu owns the overlay. */
    fun isBackspaceMenuShowing(): Boolean = backspaceMenu.isShowing

    override fun onDetachedFromWindow() {
        gestureCallbackCancellation.cancelPending()
        gestureArbiter.onCancel()
        independentTapTracker.cancelAll()
        pendingEnterSwipe.cancel()
        calculatorTouchCancel()
        clipboardTouchCancel()
        dismissPopup()
        backspaceGesture.reset()
        backspaceOwnedGesture = false
        editingHistory.closeDeleteGroup()
        touchDownRow = -1
        pressedBottomKeyIndex = -1
        pressedKeyId = null
        pressedArrowDirection = -1
        imePickerLongPressTriggered = false
        longPressTriggered = false
        primaryPointerId = -1
        primaryPointerLifted = false
        super.onDetachedFromWindow()
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                if (calculatorOpen) {
                    calculatorTouchDown(event)
                    return true
                }
                if (clipboardPanelState.open) {
                    clipboardTouchDown(event)
                    return true
                }
                if (libraryController.state.open) {
                    libraryTouchDown(event)
                    return true
                }
                if (backspaceMenu.isShowing) {
                    // Tap mode (owner spec §7): tapping an enabled chip selects/executes it;
                    // tapping a disabled chip inside the frame keeps the menu open safely;
                    // tapping outside the menu dismisses it.
                    if (!isPointInBackspaceMenuFrame(event.x, event.y)) {
                        dismissBackspaceMenu()
                        return true
                    }
                    backspaceMenuPressedIndex = backspaceMenuIndexAt(event.x, event.y)
                    backspaceMenuTapMode = backspaceMenuPressedIndex >= 0
                    backspaceMenu.updateSelection(backspaceMenuPressedIndex)
                    invalidate()
                    return true
                }
                primaryPointerId = event.getPointerId(event.actionIndex)
                primaryPointerLifted = false
                independentTapTracker.cancelAll()
                touchDownX = event.x
                touchDownY = event.y
                touchDownRow = rowAtY(event.y)
                gestureArbiter.onDown(event.x / density, event.y / density, event.eventTime)
                longPressTriggered = false
                pressedKeyId = null
                enterSwipeConsumed = false
                pendingEnterSwipe.cancel()

                pressedBottomKeyIndex = if (touchDownRow == 7) bottomRowIndexAt(event.x) else -1
                pressedNumberIndex = if (touchDownRow == 3) {
                    KeyboardStackGeometry.numberKeyIndexAtDp(
                        xDp = (event.x / density).toDouble(),
                        measurement = measurement,
                        keyCount = numberLabels.size
                    )
                } else -1


                imePickerLongPressTriggered = false

                if (touchDownRow == KeyboardStackGeometry.ARROW_ROW_INDEX) {
                    pressedArrowDirection = arrowRowIndexAt(event.x)
                    dispatchArrowDirection(pressedArrowDirection)
                    performClick()
                    touchHandler.postDelayed(arrowRepeatRunnable, ARROW_REPEAT_START_DELAY_MS)
                    return true
                }

                if (touchDownRow == 2) {
                    suggestionTouchDownX = event.x
                    suggestionScrollXAtDown = suggestionScrollX
                    isDraggingSuggestions = false
                    return true
                }

                pressedHitIndex = -1
                pressedZone = Int.MIN_VALUE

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
                        measurement = measurement
                    )
                    pressedZone = hitIndex
                    if (hitIndex in keys.indices) {
                        pressedHitIndex = hitIndex
                        val key = keys[hitIndex]
                        pressedKeyId = if (shiftState.mode != ShiftMode.OFF || shifted) key.label.uppercase() else key.label
                        pressedKeyX = (
                            KeyboardStackGeometry.layoutKeyLeftDp(key, measurement) * density
                            ).toFloat()
                        pressedKeyY = (measurement.rowTopsDp[touchDownRow] * density).toFloat()
                        pressedKeyWidth = (
                            KeyboardStackGeometry.layoutKeyWidthDp(key, measurement) * density
                            ).toFloat()
                        pressedKeyHeight = (measurement.rowHeightsDp[touchDownRow] * density).toFloat()
                        touchHandler.postDelayed(keyLongPressRunnable, longPressTimeoutMs)
                    } else if (touchDownRow == 6 && hitIndex == keys.size) {
                        // Backspace Mini Editing Center: classification starts now; nothing
                        // is deleted before the gesture is a tap, a classified hold, or an
                        // intentional upward swipe (owner spec §7).
                        val hasSelection = !inputTarget.getSelectedText().isNullOrEmpty()
                        backspaceGesture.onDown(
                            event.x / density,
                            event.y / density,
                            event.eventTime,
                            hasSelection
                        )
                        backspaceOwnedGesture = true
                        touchHandler.postDelayed(backspaceHoldTimer, backspaceGesture.repeatStartDelayMs())
                    }
                } else if (touchDownRow == 7) {
                    if (pressedBottomKeyIndex == 1) pressedKeyId = ","
                    if (pressedBottomKeyIndex == 5) pressedKeyId = "."
                    if (pressedKeyId != null) {
                        pressedKeyX = (
                            KeyboardStackGeometry.bottomRowKeyLeftDp(pressedBottomKeyIndex, bottomRowWeights, measurement) * density
                            ).toFloat()
                        pressedKeyY = (measurement.rowTopsDp[7] * density).toFloat()
                        pressedKeyWidth = (
                            KeyboardStackGeometry.bottomRowKeyWidthDp(pressedBottomKeyIndex, bottomRowWeights, measurement) * density
                            ).toFloat()
                        pressedKeyHeight = (measurement.rowHeightsDp[7] * density).toFloat()
                        touchHandler.postDelayed(keyLongPressRunnable, longPressTimeoutMs)
                    } else if (pressedBottomKeyIndex == 6) {
                        // Enter: long-press opens the action menu; a vertical drag
                        // before the timeout becomes the newline/hide swipe instead.
                        touchHandler.postDelayed(keyLongPressRunnable, longPressTimeoutMs)
                    } else if (resolveBottomRowLongPressAction(
                            pressedBottomKeyIndex,
                            isLongPress = true
                        ) != null
                    ) {
                        touchHandler.postDelayed(
                            imePickerLongPress,
                            longPressTimeoutMs
                        )
                    }
                }
                return true
            }
            MotionEvent.ACTION_POINTER_DOWN -> {
                if (libraryController.state.open || clipboardPanelState.open) {
                    // Overlay ownership (ADR-0008): the panel owns the gesture;
                    // secondary pointers are cancelled and ignored (docs/12 §9).
                    return true
                }
                if (!calculatorOpen && event.pointerCount == 2 && touchDownRow >= 0 &&
                    !popupManager.isShowing && !enterMenuShowing && !backspaceMenu.isShowing &&
                    !independentTapTracker.ownsPointerSequence()
                ) {
                    val pointerIndex = event.actionIndex
                    val pointerId = event.getPointerId(pointerIndex)
                    val x = event.getX(pointerIndex)
                    val y = event.getY(pointerIndex)
                    val row = rowAtY(y)
                    if (row in 3..7) {
                        independentTapTracker.onDown(
                            pointerId = pointerId,
                            x = x / density,
                            y = y / density,
                            row = row,
                            timestampMs = event.eventTime
                        )
                    }
                }
                return true
            }
            MotionEvent.ACTION_MOVE -> {
                if (calculatorOpen) {
                    calculatorTouchMove(event)
                    return true
                }
                if (clipboardPanelState.open) {
                    clipboardTouchMove(event)
                    return true
                }
                if (libraryController.state.open) {
                    libraryTouchMove(event)
                    return true
                }
                updateIndependentPointerMovement(event)
                if (primaryPointerLifted) return true
                if (touchDownRow == 2) {
                    val deltaX = event.x - suggestionTouchDownX
                    if (abs(deltaX) > 4f * density) {
                        isDraggingSuggestions = true
                    }
                    if (isDraggingSuggestions) {
                        val contentWidth = (measurement.contentWidthDp * density).toFloat()
                        val chipWidthPx = SUGGESTION_CHIP_WIDTH_DP * density
                        val chipGapPx = SUGGESTION_CHIP_GAP_DP * density
                        val totalWidth = currentSuggestions.size * (chipWidthPx + chipGapPx) - chipGapPx
                        val maxScrollX = maxOf(0f, totalWidth - contentWidth)
                        suggestionScrollX = (suggestionScrollXAtDown - deltaX).coerceIn(0f, maxScrollX)
                        invalidate()
                    }
                    return true
                }

                val dist = hypot(event.x - touchDownX, event.y - touchDownY)
                gestureArbiter.onMove(event.x / density, event.y / density, event.eventTime)

                if (gestureArbiter.movedBeyondSlop) {
                    touchHandler.removeCallbacks(keyLongPressRunnable)
                    touchHandler.removeCallbacks(imePickerLongPress)
                    // Backspace owns its own slop + upward-drift classification so a
                    // gradual upward swipe between 8dp and 48dp is not cancelled early.
                    if (!backspaceOwnedGesture) {
                        touchHandler.removeCallbacks(backspaceHoldTimer)
                        touchHandler.removeCallbacks(backspaceRepeatRunnable)
                    }
                }

                if (touchDownRow == KeyboardStackGeometry.ARROW_ROW_INDEX) {
                    val newDir = arrowRowIndexAt(event.x)
                    if (newDir != pressedArrowDirection) {
                        touchHandler.removeCallbacks(arrowRepeatRunnable)
                        pressedArrowDirection = newDir
                        if (newDir >= 0) {
                            dispatchArrowDirection(newDir)
                            touchHandler.postDelayed(arrowRepeatRunnable, ARROW_REPEAT_START_DELAY_MS)
                        }
                    }
                }

                if (enterMenuShowing) {
                    updateEnterMenuSelection(event.x, event.y)
                    return true
                }

                if (backspaceMenu.isShowing) {
                    // Glide-select over the editing chips (owner spec §7); the menu owns
                    // the pointer until release or dismissal.
                    updateBackspaceMenuSelection(event.x, event.y)
                    return true
                }

                // Enter swipe (docs/01 §4.5): up = newline, down = done/hide, 48dp.
                // The swipe owns the gesture at threshold, but its action waits for UP so
                // ACTION_CANCEL can discard it without changing host text or hiding IME.
                if (touchDownRow == 7 && pressedBottomKeyIndex == 6 && !enterSwipeConsumed) {
                    val swipe = EnterSwipeResolver.resolve(
                        event.y - touchDownY,
                        ENTER_SWIPE_THRESHOLD_DP * density
                    )
                    if (swipe != null) {
                        touchHandler.removeCallbacks(keyLongPressRunnable)
                        enterSwipeConsumed = true
                        pendingEnterSwipe.capture(swipe)
                        invalidate()
                        return true
                    }
                }

                // Backspace three-mode classification (owner spec §1): an intentional
                // upward swipe opens the Editing Center and stops any running repeat;
                // other slop movement cancels the pending tap/repeat forward-only.
                if (backspaceOwnedGesture) {
                    applyBackspaceEffects(
                        backspaceGesture.onMove(event.x / density, event.y / density)
                    )
                    if (backspaceGesture.phase == BackspaceGesturePhase.CONSUMED ||
                        backspaceGesture.phase == BackspaceGesturePhase.MENU_OPEN
                    ) {
                        touchHandler.removeCallbacks(backspaceHoldTimer)
                    }
                }

                if (popupManager.isShowing) {
                    if (popupOverlayActive) {
                        updateOverlayPopupSelection(event)
                    } else {
                        updatePopupSelection(event.x, event.y)
                    }
                } else {
                    val repeatCancelThresholdPx = 48f * density
                    if (dist > repeatCancelThresholdPx) {
                        touchHandler.removeCallbacks(arrowRepeatRunnable)
                    }
                }
                return true
            }
            MotionEvent.ACTION_UP -> {
                if (calculatorOpen) {
                    calculatorTouchUp(event)
                    return true
                }
                if (clipboardPanelState.open) {
                    clipboardTouchUp(event)
                    return true
                }
                if (libraryController.state.open) {
                    libraryTouchUp(event)
                    return true
                }
                val actionIndex = event.actionIndex
                val pointerId = event.getPointerId(actionIndex)
                if (pointerId == primaryPointerId) {
                    finishPrimaryTouch(
                        x = event.getX(actionIndex),
                        y = event.getY(actionIndex),
                        timestampMs = event.eventTime
                    )
                    primaryPointerId = -1
                    primaryPointerLifted = false
                } else {
                    dispatchIndependentPointerTap(
                        independentTapTracker.onUp(
                        pointerId = event.getPointerId(actionIndex),
                        x = event.getX(actionIndex) / density,
                        y = event.getY(actionIndex) / density,
                            timestampMs = event.eventTime,
                            holdDelayMs = longPressTimeoutMs
                    )
                    )
                }
                return true
            }
            MotionEvent.ACTION_POINTER_UP -> {
                if (calculatorOpen) return true
                if (libraryController.state.open || clipboardPanelState.open) {
                    // Overlay ownership (ADR-0008): while the panel owns the primary
                    // gesture, secondary pointers are ignored until the sequence ends.
                    return true
                }
                val pointerIndex = event.actionIndex
                val pointerId = event.getPointerId(pointerIndex)
                if (pointerId == primaryPointerId) {
                    finishPrimaryTouch(
                        x = event.getX(pointerIndex),
                        y = event.getY(pointerIndex),
                        timestampMs = event.eventTime
                    )
                    primaryPointerLifted = true
                    primaryPointerId = -1
                } else {
                    dispatchIndependentPointerTap(
                        independentTapTracker.onUp(
                            pointerId = pointerId,
                            x = event.getX(pointerIndex) / density,
                            y = event.getY(pointerIndex) / density,
                            timestampMs = event.eventTime,
                            holdDelayMs = longPressTimeoutMs
                        )
                    )
                }
                return true
            }
            MotionEvent.ACTION_CANCEL -> {
                if (calculatorOpen) {
                    gestureCallbackCancellation.cancelPending()
                    calculatorTouchCancel()
                    return true
                }
                if (clipboardPanelState.open) {
                    gestureCallbackCancellation.cancelPending()
                    clipboardTouchCancel()
                    return true
                }
                if (libraryController.state.open) {
                    libraryTouchCancel()
                    return true
                }
                gestureArbiter.onCancel()
                independentTapTracker.cancelAll()
                gestureCallbackCancellation.cancelPending()
                pressedArrowDirection = -1
                dismissPopup()
                dismissEnterMenu()
                applyBackspaceEffects(backspaceGesture.onCancel())
                backspaceOwnedGesture = false
                editingHistory.closeDeleteGroup()
                touchDownRow = -1
                pressedBottomKeyIndex = -1
                pressedKeyId = null
                imePickerLongPressTriggered = false
                longPressTriggered = false
                pendingEnterSwipe.cancel()
                primaryPointerId = -1
                primaryPointerLifted = false
                return true
            }
        }
        return true
    }

    private fun updateIndependentPointerMovement(event: MotionEvent) {
        for (index in 0 until event.pointerCount) {
            independentTapTracker.onMove(
                pointerId = event.getPointerId(index),
                x = event.getX(index) / density,
                y = event.getY(index) / density
            )
        }
    }

    private fun finishPrimaryTouch(x: Float, y: Float, timestampMs: Long) {
        val resolvedGesture = gestureArbiter.onUp(x / density, y / density, timestampMs)
        val movedBeyondTouchSlop = gestureArbiter.movedBeyondSlop
        val holdResolved = resolvedGesture == GestureState.HOLD ||
            resolvedGesture == GestureState.POPUP_SELECT
        touchHandler.removeCallbacks(keyLongPressRunnable)
        touchHandler.removeCallbacks(imePickerLongPress)
        touchHandler.removeCallbacks(backspaceHoldTimer)
        touchHandler.removeCallbacks(backspaceRepeatRunnable)
        touchHandler.removeCallbacks(arrowRepeatRunnable)
        pressedArrowDirection = -1

        val enterSwipe = pendingEnterSwipe.consume()
        if (enterSwipe != null) {
            performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
            when (enterSwipe) {
                EnterSwipe.NEWLINE -> {
                    inputTarget.performEnter(app.sanskript.ime.EnterAction.NEWLINE)
                    recordInsertedText("\n")
                }
                EnterSwipe.HIDE -> onDismissKeyboard()
            }
            touchDownRow = -1
            pressedBottomKeyIndex = -1
            pressedKeyId = null
            invalidate()
            return
        }

        if (touchDownRow == 2) {
            if (KeyboardStackGeometry.shouldSelectSuggestionOnUp(
                    isDragging = isDraggingSuggestions,
                    movedBeyondTouchSlop = movedBeyondTouchSlop
                )
            ) {
                val startX = (measurement.contentStartDp * density).toFloat()
                val chipWidthPx = SUGGESTION_CHIP_WIDTH_DP * density
                val chipGapPx = SUGGESTION_CHIP_GAP_DP * density
                val clickedX = x - startX + suggestionScrollX
                val index = (clickedX / (chipWidthPx + chipGapPx)).toInt()
                val suggestion = currentSuggestions.getOrNull(index)
                if (!suggestion.isNullOrEmpty()) {
                    inputTarget.sendText("$suggestion ")
                    recordInsertedText("$suggestion ")
                    performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                }
            }
            isDraggingSuggestions = false
            touchDownRow = -1
            invalidate()
            return
        }

        if (popupManager.isShowing) {
            if (popupOverlayActive) {
                // The floating window owns selection; releasing with no highlighted
                // item cancels without inserting anything.
                longPressOverlay?.selectCurrentAndDismiss()
                popupOverlayActive = false
            } else {
                val selected = popupManager.selectCurrentOption()
                if (selected != null) {
                    inputTarget.sendText(selected)
                    recordInsertedText(selected)
                    performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                }
            }
            popupManager.dismiss()
            longPressTriggered = false
            touchDownRow = -1
            pressedBottomKeyIndex = -1
            pressedKeyId = null
            invalidate()
            return
        }

        if (enterMenuShowing) {
            // Slide-select release commits a highlighted action; releasing on the key or dead zone cancels.
            commitEnterMenuSelection()
            touchDownRow = -1
            pressedBottomKeyIndex = -1
            pressedKeyId = null
            invalidate()
            return
        }

        if (backspaceMenu.isShowing) {
            // Release on a hovered enabled chip commits it (glide-select). Without a
            // hover: a swipe-opened menu stays open for tapping (owner spec §7 compact
            // chips are tappable); a tap-mode sequence dismisses like any popup.
            if (backspaceMenu.selectedEnabledItem() != null) {
                commitBackspaceMenuSelection()
            } else if (backspaceMenuTapMode) {
                dismissBackspaceMenu()
            }
            backspaceMenuPressedIndex = -1
            backspaceMenuTapMode = false
            backspaceGesture.onMenuDismissed()
            backspaceOwnedGesture = false
            touchDownRow = -1
            pressedBottomKeyIndex = -1
            pressedKeyId = null
            invalidate()
            return
        }

        if (backspaceOwnedGesture) {
            // The controller owns this Backspace sequence: a classified tap deletes
            // once, release stops an active repeat immediately (owner spec §4).
            applyBackspaceEffects(backspaceGesture.onUp())
            backspaceOwnedGesture = false
            editingHistory.closeDeleteGroup()
            touchDownRow = -1
            pressedBottomKeyIndex = -1
            pressedKeyId = null
            pressedZone = Int.MIN_VALUE
            invalidate()
            return
        }

        // Arrow row fired on down and repeats while held, so it must never dispatch again on release.
        if (!enterSwipeConsumed &&
            KeyboardStackGeometry.shouldDispatchInputOnUp(
                touchDownRow = touchDownRow,
                longPressTriggered = longPressTriggered || holdResolved,
                imePickerTriggered = imePickerLongPressTriggered,
                movedBeyondTouchSlop = movedBeyondTouchSlop
            )
        ) {
            dispatchInputAt(touchDownX, y, overrideRow = touchDownRow)
            performClick()
        }
        touchDownRow = -1
        pressedBottomKeyIndex = -1
        pressedKeyId = null
    }

    private fun dispatchIndependentPointerTap(tap: IndependentPointerTap?) {
        if (tap == null || tap.row !in 3..7 || popupManager.isShowing || enterMenuShowing ||
            backspaceMenu.isShowing || independentTapTracker.ownsPointerSequence()
        ) return

        val xPx = tap.downX * density
        val yPx = tap.downY * density
        val priorHitIndex = pressedHitIndex
        if (tap.row in 4..6) {
            val rowKeys = layout.rows[tap.row - 4]
            pressedHitIndex = KeyboardStackGeometry.letterKeyIndexAtDp(
                xDp = tap.downX.toDouble(),
                row = tap.row,
                keys = rowKeys,
                measurement = measurement
            )
        }
        dispatchInputAt(xPx, yPx, overrideRow = tap.row)
        pressedHitIndex = priorHitIndex
        performClick()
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
            0 -> dispatchToolbarTap(x)
            3 -> dispatchNumber(x)
            4, 5, 6 -> dispatchLetter(row, x)
            7 -> dispatchBottomRow(x)
            8 -> dispatchArrowDirection(arrowRowIndexAt(x))
        }
    }

    /** Routes a toolbar icon tap. Only wired tools act; the rest stay visual (registry). */
    private fun dispatchToolbarTap(x: Float) {
        val startX = (measurement.contentStartDp * density).toFloat()
        val contentWidth = (measurement.contentWidthDp * density).toFloat()
        val slotWidth = contentWidth / DefaultToolbar.SLOT_COUNT
        val index = (((x - startX) / slotWidth).toInt()).coerceIn(0, DefaultToolbar.slots.size - 1)
        val tool = DefaultToolbar.slots[index]
        if (tool == ToolbarTool.CALCULATOR) {
            openCalculator()
            performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
        } else if (tool == ToolbarTool.CLIPBOARD) {
            // CR-0012: the toolbar clipboard opens the full in-IME Clipboard panel.
            // A current editor selection is saved first, with a confirming banner.
            val selectedText = inputTarget.getSelectedText()
            var banner: String? = null
            if (!selectedText.isNullOrEmpty()) {
                val saved = clipboardManager.addClip(selectedText)
                if (saved != null) {
                    banner = context.getString(R.string.clipboard_banner_saved_selection)
                    notifyClipboardChanged()
                }
            }
            openClipboardPanel(banner)
            performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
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
            recordInsertedText(numberLabels[index])
        }
    }

    private fun dispatchLetter(row: Int, x: Float) {
        val rowIndex = row - 4
        val keys = layout.rows[rowIndex]
        val hitIndex = if (pressedHitIndex in keys.indices) pressedHitIndex else KeyboardStackGeometry.letterKeyIndexAtDp(
            xDp = (x / density).toDouble(),
            row = row,
            keys = keys,
            measurement = measurement
        )
        if (hitIndex in keys.indices) {
            val label = keys[hitIndex].label
            val isUppercase = shiftState.mode != ShiftMode.OFF || shifted
            val charToSend = if (isUppercase) label.uppercase() else label.lowercase()
            inputTarget.sendText(charToSend)
            recordInsertedText(charToSend)
            shiftState.handleLetterComposed()
            invalidate()
        } else if (row == 6 && hitIndex == keys.size) {
            // Backspace clears an active text selection whole (owner request), else it
            // steps back one grapheme cluster; every deletion is undoable (T20/AL11).
            // The primary touch sequence is owned by [backspaceGesture]; this branch
            // serves independent secondary-thumb taps.
            val deleted = inputTarget.deleteGraphemeBackwardWithText()
            recordDeletedText(deleted)
            invalidate()
        } else if (row == 6 && hitIndex == -1 && pressedHitIndex == -1) {
            // Shift zone only (letterKeyIndexAtDp returns -1 for Shift). The backspace
            // zone reports keys.size and must never reach this transform branch.
            val selected = inputTarget.getSelectedText()
            if (!selected.isNullOrEmpty() && shiftState.transformSelectedTextEnabled) {
                val transformed = TextTransformUtils.nextTransformedText(selected)
                inputTarget.replaceSelectedText(transformed)
                recordReplacementText(selected, transformed)
            } else {
                shiftState.handleShiftTap(System.currentTimeMillis())
            }
            invalidate()
        }
    }

    private fun dispatchBottomRow(x: Float) {
        when (bottomRowIndexAt(x)) {
            0 -> {
                // CR-0011/ADR-0010: far-left Symbols key opens Characters & Symbols.
                openLibraryPanel(LibraryTab.CHARACTERS)
            }
            1 -> {
                inputTarget.sendText(",")
                recordInsertedText(",")
            }
            2 -> {
                // CR-0011/ADR-0010: smiley key opens Visuals & Expressions.
                openLibraryPanel(LibraryTab.VISUALS)
            }
            3 -> {
                inputTarget.commitSpace()
                recordInsertedText(" ")
                if (shiftState.autoCapitalizeEnabled && inputTarget.shouldAutoCapitalize()) {
                    shiftState.triggerAutoCapitalize()
                }
            }
            5 -> {
                inputTarget.sendText(".")
                recordInsertedText(".")
                if (shiftState.autoCapitalizeEnabled && inputTarget.shouldAutoCapitalize()) {
                    shiftState.triggerAutoCapitalize()
                }
            }
            6 -> {
                // Enter under shift (docs/12 §9 + ADR-0002): Command mode exits cleanly
                // and Enter behaves normally (never double-fires); one-shot shift and
                // caps lock turn the tap into Shift+Enter = plain newline (desktop
                // convention), consuming the one-shot like a letter tap does.
                ShiftAwareEnterDispatcher.dispatch(shiftState, enterAction) { action ->
                    inputTarget.performEnter(action)
                    if (action == app.sanskript.ime.EnterAction.NEWLINE) {
                        recordInsertedText("\n")
                    }
                }
                if (shiftState.autoCapitalizeEnabled && inputTarget.shouldAutoCapitalize()) {
                    shiftState.triggerAutoCapitalize()
                }
            }
        }
        invalidate()
    }

    /**
     * Resolves an x coordinate on the sparse arrow row to `0` (left arrow), `1` (right
     * arrow), or `-1` (empty center), sharing [KeyboardStackGeometry.arrowKeyIndexAtDp]
     * with the drawn key edges so hit targets match visuals exactly.
     */
    private fun arrowRowIndexAt(x: Float): Int =
        KeyboardStackGeometry.arrowKeyIndexAtDp(
            xDp = (x / density).toDouble(),
            measurement = measurement
        )

    private fun dispatchArrowDirection(direction: Int) {
        when (direction) {
            0 -> inputTarget.moveLeft()
            1 -> inputTarget.moveRight()
        }
    }

    private fun bottomRowIndexAt(x: Float): Int =
        KeyboardStackGeometry.bottomRowIndexAtDp(
            xDp = (x / density).toDouble(),
            weights = bottomRowWeights,
            measurement = measurement
        )

    // --- Universal library panel: draw + touch (CR-0011/ADR-0010) -----------------

    private var cachedEmojiGroups: List<app.sanskript.symbols.LibraryCategory> = emptyList()
    private var emojiGroupsRequested = false

    private fun libraryChipLabels(): List<String> =
        when (libraryController.state.activeTab) {
            LibraryTab.CHARACTERS -> LibraryRepository.CHARACTER_CATEGORIES_LABELS
            LibraryTab.VISUALS ->
                (listOf("recent", "favorites") + cachedEmojiGroups.map { it.id })
                    .map { id -> libraryChipLabel(id) }
        }

    private fun libraryChipIds(): List<String> =
        when (libraryController.state.activeTab) {
            LibraryTab.CHARACTERS -> LibraryRepository.CHARACTER_CATEGORIES_IDS
            LibraryTab.VISUALS -> listOf("recent", "favorites") + cachedEmojiGroups.map { it.id }
        }

    private fun libraryChipLabel(id: String): String =
        when (id) {
            "recent" -> context.getString(R.string.library_chip_recent)
            "favorites" -> context.getString(R.string.library_chip_favorites)
            else -> cachedEmojiGroups.firstOrNull { it.id == id }?.label
                ?: LibraryRepository.CHARACTER_CATEGORIES_LABELS.getOrNull(
                    LibraryRepository.CHARACTER_CATEGORIES_IDS.indexOf(id)
                )
                ?: id
        }

    private fun ensureEmojiGroups() {
        if (emojiGroupsRequested) return
        emojiGroupsRequested = true
        libraryExecutor.execute {
            val groups = try {
                libraryRepository.emojiGroups()
            } catch (error: RuntimeException) {
                emptyList()
            }
            touchHandler.post {
                cachedEmojiGroups = groups
                invalidate()
            }
        }
    }

    private fun libraryChipWidths(): List<Float> =
        LibraryPanelLayout.chipWidths(libraryChipLabels()) { label ->
            libraryChipTextPaint.measureText(label)
        }

    private fun drawLibraryPanel(canvas: Canvas) {
        val state = libraryController.state
        val widthDp = width / density
        val heightDp = height / density
        keyPaint.color = panelBgColor
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), keyPaint)
        if (state.activeTab == LibraryTab.VISUALS) ensureEmojiGroups()
        val regions = LibraryPanelLayout.regions(heightDp, state.searchMode)
        drawLibraryHeader(canvas, widthDp)
        if (LibraryPanelLayout.chipRailVisible(heightDp)) {
            drawLibraryChips(canvas, widthDp, regions.chipTop)
        }
        drawLibraryGrid(canvas, widthDp, regions)
        if (state.searchMode) {
            drawLibrarySearchKeyboard(canvas, widthDp, heightDp, regions.searchKeyboardTop)
        }
        if (state.detail != null) {
            drawLibraryDetail(canvas, widthDp, heightDp)
        }
        drawLibraryInsertedFeedback(canvas, widthDp, heightDp)
    }

    /**
     * Quiet, non-blocking confirmation after inserting from the detail sheet
     * (Rev 6 §69.5/§73.2). Grid taps rely on pressed-state + haptic and never
     * raise this pill; the pill is anchored to the detail sheet in the free
     * band between the code-point line and the action buttons, so it never
     * obscures grid cells, keyboard controls, or the next character.
     */
    private fun drawLibraryInsertedFeedback(canvas: Canvas, widthDp: Float, heightDp: Float) {
        if (libraryLastInsertedAtMs == 0L) return
        if (libraryController.state.detail == null) {
            libraryLastInsertedAtMs = 0L
            return
        }
        val elapsed = (android.os.SystemClock.uptimeMillis() - libraryLastInsertedAtMs).coerceAtLeast(0L)
        if (elapsed >= LIBRARY_INSERTED_MS) {
            libraryLastInsertedAtMs = 0L
            return
        }
        val alphaFraction = if (isReducedMotion() || elapsed < LIBRARY_INSERTED_MS - 250L) {
            1f
        } else {
            ((LIBRARY_INSERTED_MS - elapsed) / 250f).coerceIn(0f, 1f)
        }
        val pillWidth = 96f * density
        val pillHeight = 28f * density
        val sheetTop = (heightDp - LibraryPanelLayout.DETAIL_HEIGHT) * density
        // Free band between the code-point baseline (sheetTop + 54dp) and the
        // action buttons (sheetTop + 94dp); the pill floats there, centered.
        val bandCenter = sheetTop + 76f * density
        val centerX = (widthDp / 2f) * density
        val top = bandCenter - pillHeight / 2f
        val bottom = top + pillHeight
        keyPaint.color = applyAlpha(panelSurfaceColor, alphaFraction)
        canvas.drawRoundRect(
            centerX - pillWidth / 2f,
            top,
            centerX + pillWidth / 2f,
            bottom,
            pillHeight / 2f,
            pillHeight / 2f,
            keyPaint
        )
        libraryChipTextPaint.textSize = LIBRARY_CHIP_TEXT_SIZE * density
        libraryChipTextPaint.color = applyAlpha(panelTextColor, alphaFraction)
        canvas.drawText(
            context.getString(R.string.library_inserted),
            centerX,
            (top + bottom) / 2f + libraryChipTextPaint.textSize / 3f,
            libraryChipTextPaint
        )
        libraryChipTextPaint.color = panelTextColor
        postInvalidateDelayed(60L)
    }

    private fun drawLibraryHeader(canvas: Canvas, widthDp: Float) {
        val state = libraryController.state
        val headerHeightPx = LibraryPanelLayout.HEADER_HEIGHT * density
        // Close control.
        drawLibraryTile(
            canvas,
            leftPx = 0f,
            topPx = 0f,
            widthPx = LibraryPanelLayout.CLOSE_WIDTH * density,
            heightPx = headerHeightPx,
            fillColor = panelBgColor,
            pressed = libraryPressedHeader is LibraryPanelLayout.HeaderHit.Close,
        )
        libraryGlyphTextPaint.textSize = LIBRARY_HEADER_GLYPH_SIZE * density
        canvas.drawText(
            "✕",
            LibraryPanelLayout.CLOSE_WIDTH * density / 2f,
            headerHeightPx / 2f - (libraryGlyphTextPaint.textSize / 4f),
            libraryGlyphTextPaint,
        )
        // Two primary tabs (master spec §0.1: exactly two, always visible).
        val tabsWidth =
            widthDp - LibraryPanelLayout.CLOSE_WIDTH - LibraryPanelLayout.SEARCH_PILL_WIDTH
        val tabWidth = tabsWidth / 2f
        val tabs = listOf(
            LibraryTab.CHARACTERS to context.getString(R.string.library_tab_characters),
            LibraryTab.VISUALS to context.getString(R.string.library_tab_visuals),
        )
        tabs.forEachIndexed { index, (tab, label) ->
            val active = state.activeTab == tab
            drawLibraryTile(
                canvas,
                leftPx = (LibraryPanelLayout.CLOSE_WIDTH + index * tabWidth) * density,
                topPx = 6f * density,
                widthPx = (tabWidth - 4f) * density,
                heightPx = (LibraryPanelLayout.HEADER_HEIGHT - 12f) * density,
                fillColor = if (active) accentColor else panelSurfaceColor,
                pressed = (libraryPressedHeader as? LibraryPanelLayout.HeaderHit.Tab)?.tab == tab,
            )
            libraryChipTextPaint.textSize = LIBRARY_TAB_TEXT_SIZE * density
            libraryChipTextPaint.color = if (active) onAccentColor else panelTextColor
            var drawnLabel = label
            val maxWidth = (tabWidth - 14f) * density
            while (
                libraryChipTextPaint.measureText(drawnLabel) > maxWidth && drawnLabel.length > 3
            ) {
                drawnLabel = drawnLabel.dropLast(2)
            }
            if (drawnLabel != label) drawnLabel += "…"
            canvas.drawText(
                drawnLabel,
                (LibraryPanelLayout.CLOSE_WIDTH + index * tabWidth + tabWidth / 2f) * density,
                6f * density + (LibraryPanelLayout.HEADER_HEIGHT - 12f) * density / 2f +
                    libraryChipTextPaint.textSize / 3f,
                libraryChipTextPaint,
            )
        }
        // Search pill (same header height — no extra row, master spec §34.2).
        drawLibraryTile(
            canvas,
            leftPx = (widthDp - LibraryPanelLayout.SEARCH_PILL_WIDTH) * density,
            topPx = 6f * density,
            widthPx = (LibraryPanelLayout.SEARCH_PILL_WIDTH - 4f) * density,
            heightPx = (LibraryPanelLayout.HEADER_HEIGHT - 12f) * density,
            fillColor = panelSurfaceColor,
            pressed = libraryPressedHeader is LibraryPanelLayout.HeaderHit.SearchPill,
        )
        libraryChipTextPaint.textSize = LIBRARY_TAB_TEXT_SIZE * density
        libraryChipTextPaint.color = panelSecondaryColor
        val query = state.query
        val searchHint = if (state.activeTab == LibraryTab.CHARACTERS) {
            context.getString(R.string.library_search_characters)
        } else {
            context.getString(R.string.library_search_visuals)
        }
        val pillText = if (state.searchMode && query.isNotEmpty()) query else "⌕ $searchHint"
        canvas.drawText(
            fitClipboardText(pillText, (LibraryPanelLayout.SEARCH_PILL_WIDTH - 12f) * density),
            (widthDp - LibraryPanelLayout.SEARCH_PILL_WIDTH / 2f - 2f) * density,
            6f * density + (LibraryPanelLayout.HEADER_HEIGHT - 12f) * density / 2f +
                libraryChipTextPaint.textSize / 3f,
            libraryChipTextPaint,
        )
        libraryChipTextPaint.color = panelTextColor
    }

    private fun drawLibraryChips(canvas: Canvas, widthDp: Float, chipTop: Float) {
        val state = libraryController.state
        val ids = libraryChipIds()
        val labels = libraryChipLabels()
        val widths = LibraryPanelLayout.chipWidths(labels) { label ->
            libraryChipTextPaint.measureText(label)
        }
        val hasRecents = libraryController.hasRecents()
        var chipLeft = LibraryPanelLayout.GRID_H_PADDING - libraryChipScrollPx
        val chipCenterY = (chipTop + LibraryPanelLayout.CHIP_RAIL_HEIGHT / 2f) * density
        libraryChipTextPaint.textSize = LIBRARY_CHIP_TEXT_SIZE * density
        ids.forEachIndexed { index, id ->
            val chipWidth = widths.getOrNull(index) ?: return@forEachIndexed
            val leftPx = chipLeft * density
            val rightPx = (chipLeft + chipWidth) * density
            if (rightPx >= 0 && leftPx <= width.toFloat()) {
                // D-65 fix: when landing with categoryId == null, highlight the chip that
                // actually backs the displayed grid (punctuation if Characters has no recents).
                val selected = state.categoryId == id || (
                    state.categoryId == null && (
                        (hasRecents && id == "recent") ||
                            (!hasRecents && state.activeTab == LibraryTab.CHARACTERS && id == "punctuation")
                        )
                    )
                keyPaint.color = if (selected) accentColor else panelSurfaceColor
                canvas.drawRoundRect(
                    leftPx,
                    (chipTop + (LibraryPanelLayout.CHIP_RAIL_HEIGHT - LibraryPanelLayout.CHIP_HEIGHT) / 2f) * density,
                    rightPx,
                    (chipTop + (LibraryPanelLayout.CHIP_RAIL_HEIGHT + LibraryPanelLayout.CHIP_HEIGHT) / 2f) * density,
                    LibraryPanelLayout.CHIP_HEIGHT / 2f * density,
                    LibraryPanelLayout.CHIP_HEIGHT / 2f * density,
                    keyPaint,
                )
                libraryChipTextPaint.color = if (selected) onAccentColor else panelSecondaryColor
                canvas.drawText(
                    labels.getOrElse(index) { id },
                    (chipLeft + chipWidth / 2f) * density,
                    chipCenterY + libraryChipTextPaint.textSize / 3f,
                    libraryChipTextPaint,
                )
                libraryChipTextPaint.color = panelTextColor
            }
            chipLeft += chipWidth + LibraryPanelLayout.CHIP_GAP
        }
        // Clamp chip scroll to content.
        val contentWidth = LibraryPanelLayout.chipRailContentWidth(widths) + widthDp / 2f
        libraryChipScrollPx = libraryChipScrollPx.coerceIn(0f, max(0f, contentWidth - widthDp / 2f))
    }

    private fun drawLibraryGrid(canvas: Canvas, widthDp: Float, regions: LibraryPanelLayout.Regions) {
        val state = libraryController.state
        val spec = LibraryPanelLayout.gridSpec(widthDp)
        val results = state.results
        if (results.isEmpty()) {
            drawLibraryEmptyState(canvas, widthDp, regions)
            return
        }
        val rowPitch = (LibraryPanelLayout.GRID_CELL + LibraryPanelLayout.GRID_GAP) * density
        val gridTopPx = regions.gridTop * density
        val gridBottomPx = regions.gridBottom * density
        val totalRows = ceil(results.size / spec.columns.toFloat()).toInt()
        val firstRow = max(0, (libraryScrollPx / (LibraryPanelLayout.GRID_CELL + LibraryPanelLayout.GRID_GAP)).toInt() - 1)
        val lastRow = min(totalRows - 1, firstRow + ((gridBottomPx - gridTopPx) / rowPitch).toInt() + 1)
        for (row in firstRow..lastRow) {
            for (column in 0 until spec.columns) {
                val index = row * spec.columns + column
                if (index >= results.size) break
                val item = results[index]
                val leftPx = (spec.leftPadding + column * (spec.cellWidth + LibraryPanelLayout.GRID_GAP)) * density
                val topPx = gridTopPx + row * rowPitch - libraryScrollPx
                val pressed = libraryPressedCell == (row to column)
                // Rev 6 §67.3/§69.3: keep the character grid flat and calm without heavy
                // per-cell cards; surface tint appears only on press/selection feedback.
                if (pressed || state.activeTab == LibraryTab.VISUALS) {
                    drawLibraryTile(
                        canvas,
                        leftPx = leftPx,
                        topPx = topPx,
                        widthPx = spec.cellWidth * density,
                        heightPx = LibraryPanelLayout.GRID_CELL * density,
                        fillColor = if (pressed) pressedColor else panelBgColor,
                        pressed = pressed,
                    )
                }
                drawLibraryGlyph(canvas, item, leftPx, topPx, spec.cellWidth * density)
            }
        }
        val contentHeightPx = totalRows * rowPitch
        libraryScrollPx = libraryScrollPx.coerceAtLeast(0f)
        val maxScroll = max(0f, contentHeightPx - (gridBottomPx - gridTopPx))
        libraryScrollPx = libraryScrollPx.coerceAtMost(maxScroll)
    }

    /** Draws one grid glyph; missing glyphs show their code point honestly. */
    private fun drawLibraryGlyph(
        canvas: Canvas,
        item: LibraryItem,
        leftPx: Float,
        topPx: Float,
        cellWidthPx: Float,
    ) {
        val centerX = leftPx + cellWidthPx / 2f
        val centerY = topPx + LibraryPanelLayout.GRID_CELL * density / 2f
        when (item) {
            is LibraryItem.Emoji -> {
                libraryEmojiTextPaint.textSize = LIBRARY_EMOJI_TEXT_SIZE * density
                canvas.drawText(item.entry.sequence, centerX, centerY + libraryEmojiTextPaint.textSize / 3f, libraryEmojiTextPaint)
            }

            is LibraryItem.Character -> {
                val combining = item.entry.cls == app.sanskript.symbols.CharacterClass.COMBINING
                val glyph = (if (combining) "◌" else "") + item.entry.payload
                if (hasCachedGlyph(item.entry.codePoint)) {
                    libraryGlyphTextPaint.textSize = LIBRARY_GLYPH_TEXT_SIZE * density
                    canvas.drawText(glyph, centerX, centerY + libraryGlyphTextPaint.textSize / 3f, libraryGlyphTextPaint)
                } else {
                    // No font coverage: explain instead of faking (master spec §9.1).
                    libraryCodePointPaint.textSize = LIBRARY_CODEPOINT_TEXT_SIZE * density
                    canvas.drawText(
                        "U+%04X".format(item.entry.codePoint),
                        centerX,
                        centerY + libraryCodePointPaint.textSize / 3f,
                        libraryCodePointPaint,
                    )
                }
            }
        }
    }

    private fun hasCachedGlyph(codePoint: Int): Boolean {
        val cached = libraryHasGlyphCache[codePoint]
        if (cached != null) return cached
        val has = libraryGlyphTextPaint.hasGlyph(String(Character.toChars(codePoint)))
        if (libraryHasGlyphCache.size > LIBRARY_GLYPH_CACHE_LIMIT) libraryHasGlyphCache.clear()
        libraryHasGlyphCache[codePoint] = has
        return has
    }

    private fun drawLibraryEmptyState(
        canvas: Canvas,
        widthDp: Float,
        regions: LibraryPanelLayout.Regions,
    ) {
        val state = libraryController.state
        val centerY = (regions.gridTop + regions.gridBottom) / 2f * density
        libraryChipTextPaint.textSize = LIBRARY_TAB_TEXT_SIZE * density
        libraryChipTextPaint.color = panelSecondaryColor
        val message = when {
            state.loading -> context.getString(R.string.library_empty_loading)
            state.query.isNotBlank() && state.activeTab == LibraryTab.CHARACTERS ->
                context.getString(R.string.library_empty_no_results_characters)
            state.query.isNotBlank() ->
                context.getString(R.string.library_empty_no_results_visuals)
            state.categoryId == "recent" -> context.getString(R.string.library_empty_recent)
            state.categoryId == "favorites" -> context.getString(R.string.library_empty_favorites)
            else -> context.getString(R.string.library_empty_default)
        }
        val lines = wrapClipboardText(message, (widthDp - 32f) * density, 2)
        lines.forEachIndexed { index, line ->
            canvas.drawText(
                line,
                widthDp / 2f * density,
                centerY + (index - (lines.size - 1) / 2f) * 18f * density,
                libraryChipTextPaint
            )
        }
        libraryChipTextPaint.color = panelTextColor
    }

    private fun drawLibrarySearchKeyboard(
        canvas: Canvas,
        widthDp: Float,
        heightDp: Float,
        keyboardTop: Float,
    ) {
        val usable = widthDp - 2 * LibraryPanelLayout.SEARCH_KEYBOARD_VERTICAL_PADDING
        val keyPitch = usable / LibraryPanelLayout.SEARCH_KEYBOARD_COLUMNS
        val pitchY = LibraryPanelLayout.SEARCH_KEY_HEIGHT + LibraryPanelLayout.SEARCH_KEY_GAP
        for (rowIndex in 0 until LibraryPanelLayout.SEARCH_KEYBOARD_ROWS) {
            for (column in 0 until LibraryPanelLayout.SEARCH_KEYBOARD_COLUMNS) {
                val centerX = LibraryPanelLayout.SEARCH_KEYBOARD_VERTICAL_PADDING +
                    column * keyPitch + keyPitch / 2f
                val centerY = keyboardTop + LibraryPanelLayout.SEARCH_KEYBOARD_VERTICAL_PADDING +
                    rowIndex * pitchY + LibraryPanelLayout.SEARCH_KEY_HEIGHT / 2f
                val hit = LibraryPanelLayout.searchKeyAt(widthDp, heightDp, centerX, centerY)
                    ?: continue
                val label = when (hit) {
                    is LibraryPanelLayout.SearchKeyHit.Letter -> hit.letter.toString()
                    LibraryPanelLayout.SearchKeyHit.Backspace -> "⌫"
                    LibraryPanelLayout.SearchKeyHit.Space -> "space"
                    LibraryPanelLayout.SearchKeyHit.Done -> "✓"
                }
                val pressed = hit == libraryPressedSearchKey
                val leftPx =
                    (LibraryPanelLayout.SEARCH_KEYBOARD_VERTICAL_PADDING + column * keyPitch) * density
                val topPx =
                    (keyboardTop + LibraryPanelLayout.SEARCH_KEYBOARD_VERTICAL_PADDING + rowIndex * pitchY) * density
                keyPaint.color = if (pressed) pressedColor else panelSurfaceColor
                canvas.drawRoundRect(
                    leftPx,
                    topPx,
                    leftPx + (keyPitch - LibraryPanelLayout.SEARCH_KEY_GAP) * density,
                    topPx + LibraryPanelLayout.SEARCH_KEY_HEIGHT * density,
                    keyRadiusPx,
                    keyRadiusPx,
                    keyPaint,
                )
                libraryChipTextPaint.textSize = if (label.length > 1) {
                    LIBRARY_SEARCH_KEY_TEXT_SIZE * 0.8f * density
                } else {
                    LIBRARY_SEARCH_KEY_TEXT_SIZE * density
                }
                canvas.drawText(
                    label,
                    leftPx + (keyPitch - LibraryPanelLayout.SEARCH_KEY_GAP) * density / 2f,
                    topPx + LibraryPanelLayout.SEARCH_KEY_HEIGHT * density / 2f +
                        libraryChipTextPaint.textSize / 3f,
                    libraryChipTextPaint,
                )
            }
        }
    }

    private fun drawLibraryDetail(canvas: Canvas, widthDp: Float, heightDp: Float) {
        val item = libraryController.state.detail ?: return
        val sheetTop = (heightDp - LibraryPanelLayout.DETAIL_HEIGHT) * density
        keyPaint.color = panelSurfaceColor
        canvas.drawRoundRect(
            4f * density,
            sheetTop,
            width.toFloat() - 4f * density,
            height.toFloat() - 4f * density,
            keyRadiusPx,
            keyRadiusPx,
            keyPaint,
        )
        // Glyph preview (large) + name/code point lines.
        drawLibraryGlyph(
            canvas,
            item,
            leftPx = 12f * density,
            topPx = sheetTop + 10f * density,
            cellWidthPx = 56f * density,
        )
        libraryChipTextPaint.textSize = LIBRARY_TAB_TEXT_SIZE * density
        val name = when (item) {
            is LibraryItem.Character -> item.entry.name.lowercase().replaceFirstChar { it.uppercase() }
            is LibraryItem.Emoji -> item.entry.name
        }
        canvas.drawText(name, 84f * density, sheetTop + 30f * density, libraryChipTextPaint)
        libraryCodePointPaint.textSize = LIBRARY_CODEPOINT_TEXT_SIZE * density
        val codeLine = when (item) {
            is LibraryItem.Character -> "U+%04X".format(item.entry.codePoint)
            is LibraryItem.Emoji -> item.entry.codePoints.split(" ")
                .joinToString(" ") { "U+$it" }
        }
        canvas.drawText(codeLine, 84f * density, sheetTop + 54f * density, libraryCodePointPaint)
        // Action buttons: Insert / Copy / Favorite.
        val buttons = LibraryPanelLayout.detailButtonRects(widthDp, heightDp)
        val labels = listOf(
            context.getString(R.string.library_action_insert),
            context.getString(R.string.library_action_copy),
            if (libraryController.isFavorite(item)) {
                context.getString(R.string.library_action_unfavorite)
            } else {
                context.getString(R.string.library_action_favorite)
            },
        )
        buttons.forEachIndexed { index, rect ->
            val pressed = libraryPressedDetailButton == index
            keyPaint.color = if (pressed) pressedColor else panelBgColor
            canvas.drawRoundRect(
                rect.left * density,
                rect.top * density,
                rect.right * density,
                (rect.top + rect.height) * density,
                keyRadiusPx,
                keyRadiusPx,
                keyPaint,
            )
            libraryChipTextPaint.textSize = LIBRARY_CHIP_TEXT_SIZE * density
            canvas.drawText(
                labels[index],
                (rect.left + rect.right) / 2f * density,
                rect.top * density + rect.height * density / 2f + libraryChipTextPaint.textSize / 3f,
                libraryChipTextPaint,
            )
        }
    }

    private fun drawLibraryTile(
        canvas: Canvas,
        leftPx: Float,
        topPx: Float,
        widthPx: Float,
        heightPx: Float,
        fillColor: Int,
        pressed: Boolean,
    ) {
        keyPaint.color = fillColor
        canvas.drawRoundRect(
            leftPx,
            topPx,
            leftPx + widthPx,
            topPx + heightPx,
            keyRadiusPx,
            keyRadiusPx,
            keyPaint,
        )
        if (pressed) {
            keyPaint.color = pressedColor
            canvas.drawRoundRect(
                leftPx,
                topPx,
                leftPx + widthPx,
                topPx + heightPx,
                keyRadiusPx,
                keyRadiusPx,
                keyPaint,
            )
        }
    }

    private var libraryPressedHeader: LibraryPanelLayout.HeaderHit? = null
    private var libraryPressedDetailButton = -1
    private val libraryGlyphTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        color = panelTextColor
    }
    private val libraryEmojiTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        color = panelTextColor
    }
    private val libraryChipTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        color = panelTextColor
    }
    private val libraryCodePointPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        color = panelSecondaryColor
    }

    private fun libraryTouchDown(event: MotionEvent) {
        val state = libraryController.state
        val widthDp = width / density
        val heightDp = height / density
        val xDp = event.x / density
        val yDp = event.y / density
        touchDownX = event.x
        touchDownY = event.y
        libraryLongPressTriggered = false
        libraryGridDragging = false
        libraryChipDragging = false
        libraryPressedCell = null
        libraryPressedChipIndex = -1
        libraryPressedHeader = null
        libraryPressedSearchKey = null
        libraryPressedDetailButton = -1
        if (state.detail != null) {
            libraryPressedDetailButton =
                LibraryPanelLayout.detailButtonAt(widthDp, heightDp, xDp, yDp)
            return
        }
        val regions = LibraryPanelLayout.regions(heightDp, state.searchMode)
        if (state.searchMode && yDp >= regions.searchKeyboardTop) {
            libraryPressedSearchKey =
                LibraryPanelLayout.searchKeyAt(widthDp, heightDp, xDp, yDp)
            invalidate()
            return
        }
        if (yDp < regions.headerTop + LibraryPanelLayout.HEADER_HEIGHT) {
            libraryPressedHeader = LibraryPanelLayout.headerHitAt(widthDp, xDp, yDp)
            invalidate()
            return
        }
        val chipIndex = LibraryPanelLayout.chipIndexAt(
            libraryChipWidths(),
            libraryChipScrollPx,
            xDp,
            yDp,
            heightDp,
        )
        if (chipIndex >= 0) {
            libraryPressedChipIndex = chipIndex
            libraryChipScrollStartX = event.x
            libraryChipScrollStartPx = libraryChipScrollPx
            invalidate()
            return
        }
        val cell = LibraryPanelLayout.gridCellAt(
            widthDp,
            heightDp,
            state.searchMode,
            libraryScrollPx,
            xDp,
            yDp,
        )
        if (cell != null) {
            libraryPressedCell = cell
            libraryScrollStartY = event.y
            libraryScrollStartPx = libraryScrollPx
            touchHandler.postDelayed(libraryGridLongPress, longPressTimeoutMs)
            invalidate()
        }
    }

    private fun libraryTouchMove(event: MotionEvent) {
        val state = libraryController.state
        val movedPx = hypot(event.x - touchDownX, event.y - touchDownY)
        val slopPx = 8f * density
        if (libraryPressedCell != null && movedPx > slopPx) {
            touchHandler.removeCallbacks(libraryGridLongPress)
            libraryPressedCell = null
            libraryGridDragging = true
            invalidate()
        }
        if (libraryGridDragging) {
            val regions = LibraryPanelLayout.regions(
                height / density,
                state.searchMode
            )
            val viewport = (regions.gridBottom - regions.gridTop) * density
            libraryController.loadMoreIfNeeded(libraryScrollPx, viewport)
            val totalRows = ceil(
                state.results.size / LibraryPanelLayout.gridSpec(width / density).columns.toFloat()
            ).toInt()
            val contentHeight = totalRows *
                (LibraryPanelLayout.GRID_CELL + LibraryPanelLayout.GRID_GAP) * density
            val maxScroll = max(0f, contentHeight - viewport)
            libraryScrollPx = (libraryScrollStartPx - (event.y - libraryScrollStartY))
                .coerceIn(0f, maxScroll)
            libraryController.dispatch(LibraryPanelState.Action.ScrollTo(libraryScrollPx))
            invalidate()
            return
        }
        if (libraryPressedChipIndex >= 0 && movedPx > slopPx && abs(event.x - libraryChipScrollStartX) > abs(event.y - touchDownY)) {
            libraryChipDragging = true
            libraryPressedChipIndex = -1
        }
        if (libraryChipDragging) {
            val contentWidth = LibraryPanelLayout.chipRailContentWidth(libraryChipWidths())
            val maxScroll = max(0f, contentWidth - width / density + width / density / 2f)
            libraryChipScrollPx =
                (libraryChipScrollStartPx - (event.x - libraryChipScrollStartX)).coerceIn(0f, maxScroll)
            invalidate()
        }
    }

    private fun libraryTouchUp(event: MotionEvent) {
        val state = libraryController.state
        val widthDp = width / density
        val heightDp = height / density
        val xDp = event.x / density
        val yDp = event.y / density
        val scrolled = libraryGridDragging || libraryChipDragging
        touchHandler.removeCallbacks(libraryGridLongPress)
        if (state.detail != null) {
            val button = LibraryPanelLayout.detailButtonAt(widthDp, heightDp, xDp, yDp)
            if (button >= 0) {
                libraryController.onDetailButton(button)
            } else if (yDp < heightDp - LibraryPanelLayout.DETAIL_HEIGHT) {
                libraryController.dispatch(LibraryPanelState.Action.DetailClose)
            }
            libraryPressedDetailButton = -1
            invalidate()
            return
        }
        val pressedHeader = libraryPressedHeader
        libraryPressedHeader = null
        if (!scrolled && pressedHeader != null) {
            when (pressedHeader) {
                LibraryPanelLayout.HeaderHit.Close -> closeLibraryPanel()
                is LibraryPanelLayout.HeaderHit.Tab ->
                    libraryController.dispatch(LibraryPanelState.Action.SwitchTab(pressedHeader.tab))
                LibraryPanelLayout.HeaderHit.SearchPill ->
                    libraryController.dispatch(LibraryPanelState.Action.SearchActivate)
            }
            invalidate()
            return
        }
        val pressedChip = libraryPressedChipIndex
        libraryPressedChipIndex = -1
        if (!scrolled && pressedChip >= 0 && !state.searchMode) {
            val ids = libraryChipIds()
            ids.getOrNull(pressedChip)?.let { id ->
                libraryController.dispatch(LibraryPanelState.Action.CategorySelect(id))
            }
            invalidate()
            return
        }
        if (state.searchMode && yDp >= LibraryPanelLayout.regions(heightDp, true).searchKeyboardTop) {
            val hit = LibraryPanelLayout.searchKeyAt(widthDp, heightDp, xDp, yDp)
            val pressed = libraryPressedSearchKey
            libraryPressedSearchKey = null
            if (!scrolled && hit != null && hit == pressed) {
                libraryController.onSearchKey(hit)
            }
            invalidate()
            return
        }
        val pressedCell = libraryPressedCell
        libraryPressedCell = null
        if (!scrolled && !libraryLongPressTriggered && pressedCell != null) {
            val upCell = LibraryPanelLayout.gridCellAt(
                widthDp,
                heightDp,
                state.searchMode,
                libraryScrollPx,
                xDp,
                yDp,
            )
            if (upCell == pressedCell) {
                val columns = LibraryPanelLayout.gridSpec(widthDp).columns
                libraryController.state.results.getOrNull(pressedCell.first * columns + pressedCell.second)
                    ?.let { item ->
                        libraryController.insert(item)
                    }
            }
        }
        libraryLongPressTriggered = false
        invalidate()
    }

    private fun libraryTouchCancel() {
        touchHandler.removeCallbacks(libraryGridLongPress)
        libraryPressedCell = null
        libraryPressedChipIndex = -1
        libraryPressedHeader = null
        libraryPressedSearchKey = null
        libraryPressedDetailButton = -1
        libraryGridDragging = false
        libraryChipDragging = false
        libraryLongPressTriggered = false
        invalidate()
    }

    // --- Clipboard panel: public API, draw, touch (CR-0012, docs/18 §12.1) --------------

    /** True while the Clipboard panel replaces the keyboard rows. */
    fun isClipboardOpen(): Boolean = clipboardPanelState.open

    /** Connects the system-clipboard bridge owned by the IME service. */
    fun attachClipboardBridge(bridge: SystemClipboardBridge?) {
        clipboardBridge = bridge
    }

    /**
     * Secure-field / incognito gate (K10, CL09): while locked, the panel shows a privacy
     * notice and no clip contents; capture is disabled on the manager by the IME.
     */
    fun setClipboardPrivacy(locked: Boolean) {
        if (clipboardPrivacyLocked == locked) return
        clipboardPrivacyLocked = locked
        if (clipboardPanelState.open) {
            clipboardPanelState = ClipboardPanelReducer.open(
                clipboardPanelState,
                clipboardManager,
                privacyLocked = locked,
                privacyMessage = if (locked) context.getString(R.string.clipboard_privacy_locked) else null
            )
            invalidate()
        }
    }

    /** Opens the Clipboard panel (toolbar slot 2). Panels are mutually exclusive. */
    fun openClipboardPanel(banner: String? = null) {
        if (calculatorOpen) closeCalculator()
        if (libraryController.state.open) closeLibraryPanel()
        clipboardScrollPx = 0f
        clipboardChipScrollPx = 0f
        clipboardPanelState = ClipboardPanelReducer.open(
            clipboardPanelState,
            clipboardManager,
            privacyLocked = clipboardPrivacyLocked,
            privacyMessage = if (clipboardPrivacyLocked) {
                context.getString(R.string.clipboard_privacy_locked)
            } else {
                null
            },
            banner = banner
        )
        invalidate()
    }

    /** Closes the Clipboard panel. */
    fun closeClipboardPanel() {
        clipboardPanelState = clipboardPanelState.copy(open = false, statusBanner = null)
        invalidate()
    }

    /** Re-runs the reducer against the live manager (system clip arrived, mutation…). */
    fun refreshClipboardPanel() {
        if (!clipboardPanelState.open) return
        clipboardPanelState = ClipboardPanelReducer.refresh(clipboardPanelState, clipboardManager)
        invalidate()
    }

    /** Back order (K07): search mode closes first, then the panel. */
    fun handleClipboardBack(): Boolean {
        if (!clipboardPanelState.open) return false
        val next = clipboardPanelState.handleBack() ?: return false
        clipboardPanelState = if (next.open) {
            ClipboardPanelReducer.refresh(next, clipboardManager)
        } else {
            next
        }
        invalidate()
        return true
    }

    private fun copyClipToSystem(clip: ClipEntry) {
        val bridge = clipboardBridge
        if (bridge != null) {
            bridge.copyToSystemClipboard("Sanskript clip", clip.content, clip.htmlText)
        } else {
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE)
                as? android.content.ClipboardManager
            val data = if (!clip.htmlText.isNullOrBlank()) {
                android.content.ClipData.newHtmlText("Sanskript clip", clip.content, clip.htmlText)
            } else {
                android.content.ClipData.newPlainText("Sanskript clip", clip.content)
            }
            clipboard?.setPrimaryClip(data)
        }
    }

    private fun showClipboardBanner(message: String) {
        clipboardPanelState = clipboardPanelState.copy(statusBanner = message)
        touchHandler.postDelayed({
            clipboardPanelState = clipboardPanelState.copy(statusBanner = null)
            invalidate()
        }, CLIPBOARD_BANNER_MS)
    }

    private fun notifyClipboardChanged() {
        onClipboardChanged?.invoke()
    }

    private fun clipboardFoldersVisible(): Boolean =
        clipboardPanelState.activeTab == ClipboardTab.FOLDERS && !clipboardPanelState.searchMode

    private fun clipboardChipLabels(): List<String> = clipboardPanelState.folders

    private fun clipboardChipWidthsDp(): List<Float> {
        libraryChipTextPaint.textSize = (ClipboardPanelLayout.META_TEXT_SIZE + 2f) * density
        return ClipboardPanelLayout.chipWidths(clipboardChipLabels()) { label ->
            libraryChipTextPaint.measureText(label) / density
        }
    }

    private fun drawClipboardPanel(canvas: Canvas) {
        val state = clipboardPanelState
        val widthDp = width / density
        val heightDp = height / density
        keyPaint.color = panelBgColor
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), keyPaint)

        val foldersVisible = clipboardFoldersVisible()
        val regions = ClipboardPanelLayout.regions(heightDp, state.searchMode, foldersVisible)
        drawClipboardHeader(canvas, widthDp, state)
        drawClipboardTabs(canvas, widthDp, state)
        if (foldersVisible) {
            drawClipboardFolderChips(canvas, widthDp, state, regions.chipTop)
        }
        when {
            state.privacyLocked -> drawClipboardMessage(
                canvas, widthDp, regions,
                context.getString(R.string.clipboard_privacy_locked)
            )
            state.clips.isEmpty() -> drawClipboardMessage(canvas, widthDp, regions, clipboardEmptyMessage(state))
            else -> drawClipboardCards(canvas, widthDp, heightDp, state, regions)
        }
        if (state.searchMode) {
            drawClipboardSearchKeyboard(canvas, widthDp, heightDp, regions.searchKeyboardTop)
        }
        drawClipboardBanner(canvas, widthDp, heightDp, state)
    }

    private fun clipboardEmptyMessage(state: ClipboardPanelState): String = context.getString(
        when {
            state.query.isNotBlank() -> R.string.clipboard_empty_search
            state.activeTab == ClipboardTab.PINS -> R.string.clipboard_empty_pins
            state.activeTab == ClipboardTab.FOLDERS -> R.string.clipboard_empty_folder
            else -> R.string.clipboard_empty_recent
        }
    )

    private fun drawClipboardHeader(canvas: Canvas, widthDp: Float, state: ClipboardPanelState) {
        val headerHeightPx = ClipboardPanelLayout.HEADER_HEIGHT * density
        // Close button.
        drawLibraryTile(
            canvas, 0f, 0f,
            ClipboardPanelLayout.CLOSE_WIDTH * density, headerHeightPx,
            panelBgColor,
            clipboardPressedHeader is ClipboardPanelLayout.HeaderHit.Close
        )
        libraryGlyphTextPaint.textSize = 18f * density
        libraryGlyphTextPaint.color = panelTextColor
        canvas.drawText(
            "✕",
            ClipboardPanelLayout.CLOSE_WIDTH * density / 2f,
            headerHeightPx / 2f + libraryGlyphTextPaint.textSize / 3f,
            libraryGlyphTextPaint
        )
        // Title.
        libraryChipTextPaint.textSize = ClipboardPanelLayout.TITLE_TEXT_SIZE * density
        libraryChipTextPaint.color = panelTextColor
        val title = context.getString(R.string.clipboard_panel_title)
        canvas.drawText(
            title,
            (ClipboardPanelLayout.CLOSE_WIDTH + 8f) * density,
            headerHeightPx / 2f + libraryChipTextPaint.textSize / 3f,
            libraryChipTextPaint
        )
        // Clear-unpinned button.
        val clearLeft = widthDp - ClipboardPanelLayout.SEARCH_PILL_WIDTH - ClipboardPanelLayout.CLEAR_WIDTH
        drawLibraryTile(
            canvas, clearLeft * density, 6f * density,
            (ClipboardPanelLayout.CLEAR_WIDTH - 4f) * density,
            (ClipboardPanelLayout.HEADER_HEIGHT - 12f) * density,
            panelSurfaceColor,
            clipboardPressedHeader is ClipboardPanelLayout.HeaderHit.Clear
        )
        libraryChipTextPaint.textSize = ClipboardPanelLayout.META_TEXT_SIZE + 2f * density
        libraryChipTextPaint.color = panelSecondaryColor
        canvas.drawText(
            context.getString(R.string.clipboard_clear_unpinned),
            (clearLeft + (ClipboardPanelLayout.CLEAR_WIDTH - 4f) / 2f) * density,
            headerHeightPx / 2f + libraryChipTextPaint.textSize / 3f,
            libraryChipTextPaint
        )
        // Search pill.
        val searchLeft = widthDp - ClipboardPanelLayout.SEARCH_PILL_WIDTH
        drawLibraryTile(
            canvas, searchLeft * density, 6f * density,
            (ClipboardPanelLayout.SEARCH_PILL_WIDTH - 4f) * density,
            (ClipboardPanelLayout.HEADER_HEIGHT - 12f) * density,
            panelSurfaceColor,
            clipboardPressedHeader is ClipboardPanelLayout.HeaderHit.SearchPill
        )
        libraryChipTextPaint.color = panelSecondaryColor
        val pillText = if (state.searchMode && state.query.isNotEmpty()) {
            state.query
        } else {
            "⌕ " + context.getString(R.string.clipboard_search_label)
        }
        canvas.drawText(
            fitClipboardText(pillText, (ClipboardPanelLayout.SEARCH_PILL_WIDTH - 12f) * density),
            (searchLeft + (ClipboardPanelLayout.SEARCH_PILL_WIDTH - 4f) / 2f) * density,
            headerHeightPx / 2f + libraryChipTextPaint.textSize / 3f,
            libraryChipTextPaint
        )
        libraryChipTextPaint.color = panelTextColor
    }

    private fun drawClipboardTabs(canvas: Canvas, widthDp: Float, state: ClipboardPanelState) {
        val tabTop = ClipboardPanelLayout.HEADER_HEIGHT * density
        val tabHeight = (ClipboardPanelLayout.TAB_ROW_HEIGHT - 8f) * density
        val tabWidth = widthDp / 3f
        val tabs = listOf(
            ClipboardTab.RECENT to R.string.clipboard_tab_recent,
            ClipboardTab.PINS to R.string.clipboard_tab_pins,
            ClipboardTab.FOLDERS to R.string.clipboard_tab_folders
        )
        tabs.forEachIndexed { index, (tab, labelRes) ->
            val active = state.activeTab == tab
            drawLibraryTile(
                canvas,
                (index * tabWidth + 4f) * density, tabTop + 4f * density,
                (tabWidth - 8f) * density, tabHeight,
                if (active) accentColor else panelSurfaceColor,
                clipboardPressedTab == tab
            )
            libraryChipTextPaint.textSize = ClipboardPanelLayout.TITLE_TEXT_SIZE * density
            libraryChipTextPaint.color = if (active) onAccentColor else panelSecondaryColor
            canvas.drawText(
                context.getString(labelRes),
                (index * tabWidth + tabWidth / 2f) * density,
                tabTop + 4f * density + tabHeight / 2f + libraryChipTextPaint.textSize / 3f,
                libraryChipTextPaint
            )
        }
        libraryChipTextPaint.color = panelTextColor
    }

    private fun drawClipboardFolderChips(canvas: Canvas, widthDp: Float, state: ClipboardPanelState, chipTop: Float) {
        val widths = clipboardChipWidthsDp()
        val labels = clipboardChipLabels()
        var chipLeft = ClipboardPanelLayout.GRID_H_PADDING - clipboardChipScrollPx
        val chipCenterY = (chipTop + ClipboardPanelLayout.CHIP_RAIL_HEIGHT / 2f) * density
        libraryChipTextPaint.textSize = ClipboardPanelLayout.META_TEXT_SIZE + 2f * density
        labels.forEachIndexed { index, label ->
            val chipWidth = widths.getOrNull(index) ?: return@forEachIndexed
            val leftPx = chipLeft * density
            val rightPx = (chipLeft + chipWidth) * density
            if (rightPx >= 0 && leftPx <= width.toFloat()) {
                val selected = label == state.selectedFolder
                keyPaint.color = if (selected) accentColor else panelSurfaceColor
                canvas.drawRoundRect(
                    leftPx,
                    (chipTop + (ClipboardPanelLayout.CHIP_RAIL_HEIGHT - ClipboardPanelLayout.CHIP_HEIGHT) / 2f) * density,
                    rightPx,
                    (chipTop + (ClipboardPanelLayout.CHIP_RAIL_HEIGHT + ClipboardPanelLayout.CHIP_HEIGHT) / 2f) * density,
                    ClipboardPanelLayout.CHIP_HEIGHT / 2f * density,
                    ClipboardPanelLayout.CHIP_HEIGHT / 2f * density,
                    keyPaint
                )
                libraryChipTextPaint.color = if (selected) onAccentColor else panelSecondaryColor
                canvas.drawText(
                    label,
                    (chipLeft + chipWidth / 2f) * density,
                    chipCenterY + libraryChipTextPaint.textSize / 3f,
                    libraryChipTextPaint
                )
                libraryChipTextPaint.color = panelTextColor
            }
            chipLeft += chipWidth + ClipboardPanelLayout.CHIP_GAP
        }
        val contentWidth = ClipboardPanelLayout.chipRailContentWidth(widths) + widthDp / 2f
        clipboardChipScrollPx = clipboardChipScrollPx.coerceIn(0f, maxOf(0f, contentWidth - widthDp / 2f))
    }

    private fun drawClipboardCards(
        canvas: Canvas,
        widthDp: Float,
        heightDp: Float,
        state: ClipboardPanelState,
        regions: ClipboardPanelLayout.Regions
    ) {
        val foldersVisible = clipboardFoldersVisible()
        val count = state.clips.size
        val listTopPx = regions.listTop * density
        val listBottomPx = regions.listBottom * density
        val rowPitchPx = (ClipboardPanelLayout.CARD_HEIGHT + ClipboardPanelLayout.CARD_GAP) * density
        val totalRows = ClipboardPanelLayout.rowCount(count)
        val firstRow = maxOf(0, (clipboardScrollPx / rowPitchPx).toInt() - 1)
        val lastRow = min(
            totalRows - 1,
            firstRow + ((listBottomPx - listTopPx) / rowPitchPx).toInt() + 1
        )
        val cardWidthDp = ClipboardPanelLayout.cardWidth(widthDp)
        val cardWidthPx = cardWidthDp * density
        val cardHeightPx = ClipboardPanelLayout.CARD_HEIGHT * density
        val scrollDp = clipboardScrollPx / density
        val startIndex = firstRow * ClipboardPanelLayout.COLUMN_COUNT
        val endIndex = min(count - 1, (lastRow + 1) * ClipboardPanelLayout.COLUMN_COUNT - 1)
        for (index in startIndex..endIndex) {
            val clip = state.clips[index]
            val cardLeftPx = ClipboardPanelLayout.cardLeft(widthDp, index) * density
            val topPx = ClipboardPanelLayout.cardTop(heightDp, state.searchMode, foldersVisible, scrollDp, index) * density
            if (topPx > listBottomPx || topPx + cardHeightPx < listTopPx) continue
            val pressed = clipboardPressedCard == index
            drawLibraryTile(
                canvas, cardLeftPx, topPx, cardWidthPx, cardHeightPx,
                if (pressed) pressedColor else panelSurfaceColor,
                pressed
            )
            drawClipboardCardContent(canvas, clip, cardLeftPx, topPx, cardWidthPx)
        }
        val maxScrollPx = ClipboardPanelLayout.maxScroll(heightDp, state.searchMode, foldersVisible, count) * density
        clipboardScrollPx = clipboardScrollPx.coerceIn(0f, maxScrollPx)
    }

    private fun drawClipboardCardContent(canvas: Canvas, clip: ClipEntry, cardLeft: Float, cardTop: Float, cardWidth: Float) {
        val pad = 10f * density
        val textWidth = maxOf(0f, cardWidth - 2 * pad)
        val cardHeightPx = ClipboardPanelLayout.CARD_HEIGHT * density
        val actionSizePx = ClipboardPanelLayout.CARD_ACTION_SIZE * density

        canvas.save()
        canvas.clipRect(cardLeft, cardTop, cardLeft + cardWidth, cardTop + cardHeightPx)

        // Title block: optional pin glyph on line 1, max 2 wrapped lines (owner spec).
        var titleLeft = cardLeft + pad
        var firstTitleWidth = textWidth
        if (clip.isPinned) {
            keyGlyphPainter.draw(
                canvas, KeyGlyph.PIN,
                cardLeft + pad + 6f * density,
                cardTop + 16f * density,
                14f * density,
                accentColor
            )
            val pinReserve = 18f * density
            titleLeft += pinReserve
            firstTitleWidth = maxOf(0f, textWidth - pinReserve)
        }
        libraryChipTextPaint.textSize = ClipboardPanelLayout.TITLE_TEXT_SIZE * density
        libraryChipTextPaint.color = panelTextColor
        libraryChipTextPaint.textAlign = Paint.Align.LEFT
        val titleLines = clipboardWrapMemo.getOrWrap(
            clip.displayTitle.replace('\n', ' '),
            textWidth,
            ClipboardPanelLayout.TITLE_MAX_LINES,
            firstLineMaxWidth = firstTitleWidth
        ) { libraryChipTextPaint.measureText(it) }
        titleLines.forEachIndexed { lineIndex, line ->
            val x = if (lineIndex == 0) titleLeft else cardLeft + pad
            val y = cardTop + (20f + lineIndex * ClipboardPanelLayout.TITLE_LINE_HEIGHT) * density
            canvas.drawText(line, x, y, libraryChipTextPaint)
        }

        // Body preview: max 4 wrapped lines (owner spec).
        libraryChipTextPaint.textSize = ClipboardPanelLayout.BODY_TEXT_SIZE * density
        libraryChipTextPaint.color = panelSecondaryColor
        val bodyLines = clipboardWrapMemo.getOrWrap(
            clip.content.replace('\n', ' '),
            textWidth,
            ClipboardPanelLayout.BODY_MAX_LINES
        ) { libraryChipTextPaint.measureText(it) }
        val bodyStartDp = 8f + ClipboardPanelLayout.TITLE_MAX_LINES * ClipboardPanelLayout.TITLE_LINE_HEIGHT + 16f
        bodyLines.forEachIndexed { lineIndex, line ->
            canvas.drawText(
                line,
                cardLeft + pad,
                cardTop + (bodyStartDp + lineIndex * ClipboardPanelLayout.BODY_LINE_HEIGHT) * density,
                libraryChipTextPaint
            )
        }

        // Bottom bar: compact metadata (left) + Pin & Delete action buttons (right).
        val actionRowTop = cardTop + cardHeightPx - actionSizePx
        val actionCenterY = actionRowTop + actionSizePx / 2f
        val deleteCenterX = cardLeft + cardWidth - actionSizePx / 2f
        val pinCenterX = cardLeft + cardWidth - actionSizePx * 1.5f
        val metaMaxWidth = maxOf(0f, cardWidth - pad - actionSizePx * 2f - 4f * density)

        libraryChipTextPaint.textSize = ClipboardPanelLayout.META_TEXT_SIZE * density
        libraryChipTextPaint.color = panelSecondaryColor
        val charLabel = resources.getQuantityString(R.plurals.clipboard_char_count, clip.charCount, clip.charCount)
        val wordLabel = resources.getQuantityString(R.plurals.clipboard_word_count, clip.wordCount, clip.wordCount)
        val fullMeta = context.getString(
            R.string.clipboard_meta_format,
            clip.clipType.name.lowercase(),
            charLabel,
            wordLabel
        ) + " · " + relativeClipboardTime(clip.timestampMs)
        canvas.drawText(
            fitClipboardText(fullMeta, metaMaxWidth),
            cardLeft + pad,
            actionCenterY + libraryChipTextPaint.textSize / 3f,
            libraryChipTextPaint
        )
        libraryChipTextPaint.textAlign = Paint.Align.CENTER

        keyGlyphPainter.draw(
            canvas, KeyGlyph.PIN, pinCenterX, actionCenterY, 18f * density,
            if (clip.isPinned) accentColor else panelSecondaryColor
        )
        keyGlyphPainter.draw(
            canvas, KeyGlyph.TRASH, deleteCenterX, actionCenterY, 18f * density, panelSecondaryColor
        )
        canvas.restore()
    }

    private fun drawClipboardMessage(
        canvas: Canvas,
        widthDp: Float,
        regions: ClipboardPanelLayout.Regions,
        message: String
    ) {
        val centerY = (regions.listTop + regions.listBottom) / 2f * density
        libraryChipTextPaint.textSize = ClipboardPanelLayout.EMPTY_TEXT_SIZE * density
        libraryChipTextPaint.color = panelSecondaryColor
        libraryChipTextPaint.textAlign = Paint.Align.CENTER
        val lines = wrapClipboardText(message, (widthDp - 48f) * density, 3)
        lines.forEachIndexed { index, line ->
            canvas.drawText(
                line,
                widthDp / 2f * density,
                centerY + (index - (lines.size - 1) / 2f) * 18f * density,
                libraryChipTextPaint
            )
        }
        libraryChipTextPaint.color = panelTextColor
    }

    private fun drawClipboardSearchKeyboard(canvas: Canvas, widthDp: Float, heightDp: Float, keyboardTop: Float) {
        val usable = widthDp - 2 * ClipboardPanelLayout.SEARCH_KEYBOARD_VERTICAL_PADDING
        val keyPitch = usable / ClipboardPanelLayout.SEARCH_KEYBOARD_COLUMNS
        val pitchY = ClipboardPanelLayout.SEARCH_KEY_HEIGHT + ClipboardPanelLayout.SEARCH_KEY_GAP
        for (rowIndex in 0 until ClipboardPanelLayout.SEARCH_KEYBOARD_ROWS) {
            for (column in 0 until ClipboardPanelLayout.SEARCH_KEYBOARD_COLUMNS) {
                val centerX = ClipboardPanelLayout.SEARCH_KEYBOARD_VERTICAL_PADDING +
                    column * keyPitch + keyPitch / 2f
                val centerY = keyboardTop + ClipboardPanelLayout.SEARCH_KEYBOARD_VERTICAL_PADDING +
                    rowIndex * pitchY + ClipboardPanelLayout.SEARCH_KEY_HEIGHT / 2f
                val hit = ClipboardPanelLayout.searchKeyAt(widthDp, heightDp, centerX, centerY)
                    ?: continue
                val label = when (hit) {
                    is ClipboardPanelLayout.SearchKeyHit.Letter -> hit.letter.toString()
                    ClipboardPanelLayout.SearchKeyHit.Backspace -> "⌫"
                    ClipboardPanelLayout.SearchKeyHit.Space -> "space"
                    ClipboardPanelLayout.SearchKeyHit.Done -> "✓"
                }
                val pressed = hit == clipboardPressedSearchKey
                val leftPx = (ClipboardPanelLayout.SEARCH_KEYBOARD_VERTICAL_PADDING + column * keyPitch) * density
                val topPx = (keyboardTop + ClipboardPanelLayout.SEARCH_KEYBOARD_VERTICAL_PADDING + rowIndex * pitchY) * density
                keyPaint.color = if (pressed) pressedColor else panelSurfaceColor
                canvas.drawRoundRect(
                    leftPx, topPx,
                    leftPx + (keyPitch - ClipboardPanelLayout.SEARCH_KEY_GAP) * density,
                    topPx + ClipboardPanelLayout.SEARCH_KEY_HEIGHT * density,
                    keyRadiusPx, keyRadiusPx, keyPaint
                )
                libraryChipTextPaint.textSize = if (label.length > 1) {
                    (ClipboardPanelLayout.TITLE_TEXT_SIZE - 2f) * density
                } else {
                    ClipboardPanelLayout.TITLE_TEXT_SIZE * density
                }
                libraryChipTextPaint.color = panelTextColor
                canvas.drawText(
                    label,
                    leftPx + (keyPitch - ClipboardPanelLayout.SEARCH_KEY_GAP) * density / 2f,
                    topPx + ClipboardPanelLayout.SEARCH_KEY_HEIGHT * density / 2f + libraryChipTextPaint.textSize / 3f,
                    libraryChipTextPaint
                )
            }
        }
    }

    private fun drawClipboardBanner(canvas: Canvas, widthDp: Float, heightDp: Float, state: ClipboardPanelState) {
        val banner = state.statusBanner ?: return
        val bannerWidth = minOf(widthDp - 32f, 320f)
        val left = (widthDp - bannerWidth) / 2f * density
        val bottom = (heightDp - 12f) * density
        val top = bottom - 32f * density
        keyPaint.color = panelSurfaceColor
        canvas.drawRoundRect(left, top, left + bannerWidth * density, bottom, 16f * density, 16f * density, keyPaint)
        libraryChipTextPaint.textSize = ClipboardPanelLayout.BODY_TEXT_SIZE * density
        libraryChipTextPaint.color = panelTextColor
        libraryChipTextPaint.textAlign = Paint.Align.CENTER
        canvas.drawText(
            fitClipboardText(banner, bannerWidth * density - 24f * density),
            widthDp / 2f * density,
            (top + bottom) / 2f + libraryChipTextPaint.textSize / 3f,
            libraryChipTextPaint
        )
        libraryChipTextPaint.textAlign = Paint.Align.CENTER
    }

    /** Truncates [text] with an ellipsis until it fits [maxWidthPx]. */
    private fun fitClipboardText(text: String, maxWidthPx: Float): String =
        ClipboardPanelLayout.fitText(text, maxWidthPx) { libraryChipTextPaint.measureText(it) }

    /** Greedy word wrap into at most [maxLines] lines, ellipsizing overflow cleanly. */
    private fun wrapClipboardText(
        text: String,
        maxWidthPx: Float,
        maxLines: Int,
        firstLineMaxWidthPx: Float = maxWidthPx
    ): List<String> = ClipboardPanelLayout.wrapText(
        text = text,
        maxWidth = maxWidthPx,
        maxLines = maxLines,
        firstLineMaxWidth = firstLineMaxWidthPx
    ) { libraryChipTextPaint.measureText(it) }

    /** Compact relative age for card meta rows (UI localization lands in Stage 8). */
    private fun relativeClipboardTime(timestampMs: Long): String {
        val delta = maxOf(0L, System.currentTimeMillis() - timestampMs)
        val minutes = delta / 60_000L
        return when {
            minutes < 1 -> "now"
            minutes < 60 -> "${minutes}m ago"
            minutes < 60 * 24 -> "${minutes / 60}h ago"
            else -> "${minutes / (60 * 24)}d ago"
        }
    }

    private fun clipboardTouchDown(event: MotionEvent) {
        val widthDp = width / density
        val heightDp = height / density
        val xDp = event.x / density
        val yDp = event.y / density
        touchDownX = event.x
        touchDownY = event.y
        clipboardLongPressTriggered = false
        clipboardDragging = false
        clipboardChipDragging = false
        clipboardPressedCard = -1
        clipboardPressedTab = null
        clipboardPressedHeader = null
        clipboardPressedChip = -1
        clipboardPressedSearchKey = null

        val state = clipboardPanelState
        if (state.searchMode && yDp >= ClipboardPanelLayout.regions(heightDp, true, false).searchKeyboardTop) {
            clipboardPressedSearchKey = ClipboardPanelLayout.searchKeyAt(widthDp, heightDp, xDp, yDp)
            invalidate()
            return
        }
        val header = ClipboardPanelLayout.headerHitAt(widthDp, xDp, yDp)
        if (header != null) {
            clipboardPressedHeader = header
            invalidate()
            return
        }
        val tab = ClipboardPanelLayout.tabAt(widthDp, xDp, yDp)
        if (tab != null) {
            clipboardPressedTab = tab
            invalidate()
            return
        }
        if (clipboardFoldersVisible()) {
            val regions = ClipboardPanelLayout.regions(heightDp, state.searchMode, true)
            val chipIndex = ClipboardPanelLayout.chipIndexAt(
                clipboardChipWidthsDp(), clipboardChipScrollPx, xDp, yDp, regions.chipTop
            )
            if (chipIndex >= 0) {
                clipboardPressedChip = chipIndex
                clipboardChipScrollStartX = event.x
                clipboardChipScrollStartPx = clipboardChipScrollPx
                invalidate()
                return
            }
        }
        val cardIndex = ClipboardPanelLayout.cardIndexAt(
            widthDp, heightDp, state.searchMode, clipboardFoldersVisible(),
            clipboardScrollPx / density, state.clips.size, xDp, yDp
        )
        if (cardIndex >= 0) {
            clipboardPressedCard = cardIndex
            clipboardScrollStartY = event.y
            clipboardScrollStartPx = clipboardScrollPx
            touchHandler.postDelayed(clipboardCardLongPress, longPressTimeoutMs)
            invalidate()
        }
    }

    private fun clipboardTouchMove(event: MotionEvent) {
        val state = clipboardPanelState
        val widthDp = width / density
        val heightDp = height / density
        val moved = hypot(event.x - touchDownX, event.y - touchDownY)
        val slopPx = 8f * density
        if (clipboardPressedCard >= 0 && moved > slopPx) {
            touchHandler.removeCallbacks(clipboardCardLongPress)
            clipboardPressedCard = -1
            clipboardDragging = true
            invalidate()
        }
        if (clipboardDragging) {
            val regions = ClipboardPanelLayout.regions(heightDp, state.searchMode, clipboardFoldersVisible())
            val totalRows = ClipboardPanelLayout.rowCount(state.clips.size)
            val contentHeight = if (totalRows == 0) {
                0f
            } else {
                (totalRows * (ClipboardPanelLayout.CARD_HEIGHT + ClipboardPanelLayout.CARD_GAP) - ClipboardPanelLayout.CARD_GAP) * density
            }
            val viewport = (regions.listBottom - regions.listTop) * density
            val maxScroll = maxOf(0f, contentHeight - viewport)
            clipboardScrollPx = (clipboardScrollStartPx - (event.y - clipboardScrollStartY)).coerceIn(0f, maxScroll)
            invalidate()
            return
        }
        if (clipboardPressedChip >= 0 && moved > slopPx &&
            abs(event.x - clipboardChipScrollStartX) > abs(event.y - touchDownY)
        ) {
            clipboardChipDragging = true
            clipboardPressedChip = -1
        }
        if (clipboardChipDragging) {
            val contentWidth = ClipboardPanelLayout.chipRailContentWidth(clipboardChipWidthsDp())
            val maxScroll = maxOf(0f, contentWidth - widthDp + widthDp / 2f)
            clipboardChipScrollPx =
                (clipboardChipScrollStartPx - (event.x - clipboardChipScrollStartX) / density).coerceIn(0f, maxScroll)
            invalidate()
        }
    }

    private fun clipboardTouchUp(event: MotionEvent) {
        val state = clipboardPanelState
        val widthDp = width / density
        val heightDp = height / density
        val xDp = event.x / density
        val yDp = event.y / density
        val scrolled = clipboardDragging || clipboardChipDragging
        touchHandler.removeCallbacks(clipboardCardLongPress)

        if (state.searchMode && yDp >= ClipboardPanelLayout.regions(heightDp, true, false).searchKeyboardTop) {
            val hit = ClipboardPanelLayout.searchKeyAt(widthDp, heightDp, xDp, yDp)
            val pressed = clipboardPressedSearchKey
            clipboardPressedSearchKey = null
            if (!scrolled && hit != null && hit == pressed) {
                handleClipboardSearchKey(hit)
            }
            invalidate()
            return
        }

        val header = clipboardPressedHeader
        clipboardPressedHeader = null
        if (!scrolled && header != null && ClipboardPanelLayout.headerHitAt(widthDp, xDp, yDp) == header) {
            when (header) {
                ClipboardPanelLayout.HeaderHit.Close -> closeClipboardPanel()
                ClipboardPanelLayout.HeaderHit.SearchPill -> {
                    clipboardPanelState = ClipboardPanelReducer.toggleSearch(state, clipboardManager)
                }
                ClipboardPanelLayout.HeaderHit.Clear -> {
                    clipboardManager.clearUnpinned()
                    notifyClipboardChanged()
                    clipboardPanelState = ClipboardPanelReducer.refresh(state, clipboardManager)
                    showClipboardBanner(context.getString(R.string.clipboard_banner_cleared))
                }
            }
            performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
            invalidate()
            return
        }

        val tab = clipboardPressedTab
        clipboardPressedTab = null
        if (!scrolled && tab != null && ClipboardPanelLayout.tabAt(widthDp, xDp, yDp) == tab) {
            clipboardPanelState = ClipboardPanelReducer.selectTab(state, tab, clipboardManager)
            clipboardScrollPx = 0f
            performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
            invalidate()
            return
        }

        val chip = clipboardPressedChip
        clipboardPressedChip = -1
        if (!scrolled && chip >= 0) {
            val folder = clipboardChipLabels().getOrNull(chip)
            if (folder != null) {
                clipboardPanelState = ClipboardPanelReducer.selectFolder(state, folder, clipboardManager)
                clipboardScrollPx = 0f
                performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                invalidate()
                return
            }
        }

        val card = clipboardPressedCard
        clipboardPressedCard = -1
        if (!scrolled && !clipboardLongPressTriggered && card >= 0) {
            val clip = state.clips.getOrNull(card)
            val cardLeft = ClipboardPanelLayout.cardLeft(widthDp, card)
            val cardWidth = ClipboardPanelLayout.cardWidth(widthDp)
            val cardTop = ClipboardPanelLayout.cardTop(
                heightDp, state.searchMode, clipboardFoldersVisible(), clipboardScrollPx / density, card
            )
            val action = if (clip != null) {
                ClipboardPanelLayout.cardActionAt(cardLeft, cardTop, cardWidth, xDp, yDp)
            } else {
                null
            }
            if (clip != null && action != null) {
                when (action) {
                    ClipboardPanelLayout.CardAction.BODY -> {
                        // Tap = paste (docs/18 §12.1); the paste is undoable like any insert.
                        inputTarget.sendText(clip.content)
                        recordInsertedText(clip.content)
                        performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                        closeClipboardPanel()
                        return
                    }
                    ClipboardPanelLayout.CardAction.PIN -> {
                        clipboardManager.togglePin(clip.id)
                        notifyClipboardChanged()
                        clipboardPanelState = ClipboardPanelReducer.refresh(state, clipboardManager)
                        performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                    }
                    ClipboardPanelLayout.CardAction.DELETE -> {
                        clipboardManager.deleteClip(clip.id)
                        notifyClipboardChanged()
                        clipboardPanelState = ClipboardPanelReducer.refresh(state, clipboardManager)
                        performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                    }
                }
            }
        }
        clipboardLongPressTriggered = false
        invalidate()
    }

    private fun handleClipboardSearchKey(hit: ClipboardPanelLayout.SearchKeyHit) {
        val state = clipboardPanelState
        clipboardPanelState = when (hit) {
            is ClipboardPanelLayout.SearchKeyHit.Letter ->
                ClipboardPanelReducer.updateQuery(state, state.query + hit.letter, clipboardManager)
            ClipboardPanelLayout.SearchKeyHit.Backspace ->
                ClipboardPanelReducer.updateQuery(state, state.query.dropLast(1), clipboardManager)
            ClipboardPanelLayout.SearchKeyHit.Space ->
                ClipboardPanelReducer.updateQuery(state, state.query + " ", clipboardManager)
            ClipboardPanelLayout.SearchKeyHit.Done ->
                ClipboardPanelReducer.toggleSearch(state, clipboardManager)
        }
        clipboardScrollPx = 0f
        performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
    }

    private fun clipboardTouchCancel() {
        touchHandler.removeCallbacks(clipboardCardLongPress)
        clipboardPressedCard = -1
        clipboardPressedTab = null
        clipboardPressedHeader = null
        clipboardPressedChip = -1
        clipboardPressedSearchKey = null
        clipboardDragging = false
        clipboardChipDragging = false
        clipboardLongPressTriggered = false
        invalidate()
    }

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
        val menuPx = ToolbarMetrics.menuPx(height, slotWidth)
        val micPx = ToolbarMetrics.micPx(height, slotWidth)
        val direction = layoutDirection
        DefaultToolbar.slots.forEachIndexed { index, tool ->
            // Seven evenly distributed slots (owner brief §2C): identical glyph boxes
            // and vertical alignment everywhere except the anchored Menu grid and the
            // microphone's round chip, which the owner asked to render bigger (CR-0012).
            val size = when (tool) {
                ToolbarTool.MIC -> micPx * ToolbarMetrics.MIC_GLYPH_RATIO
                ToolbarTool.MENU -> menuPx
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

    /**
     * Draws the scrollable suggestion strip (owner request): one candidate at a
     * fixed pitch, laid out left-to-right and offset by [suggestionScrollX].
     * Owner request: the strip has **no background** — neither a row wash nor a
     * pill per candidate; text floats directly on the keyboard canvas. The strip
     * clips to the content area and shares its chip metrics with the touch
     * handler, so taps land exactly on the drawn candidates.
     */
    private fun drawSuggestionRow(canvas: Canvas, top: Float, height: Float) {
        val startX = (measurement.contentStartDp * density).toFloat()
        val contentWidth = (measurement.contentWidthDp * density).toFloat()
        val chipWidthPx = SUGGESTION_CHIP_WIDTH_DP * density
        val chipGapPx = SUGGESTION_CHIP_GAP_DP * density

        canvas.save()
        canvas.clipRect(startX, top, startX + contentWidth, top + height)
        currentSuggestions.forEachIndexed { index, suggestion ->
            if (suggestion.isEmpty()) return@forEachIndexed
            val chipLeft = startX + index * (chipWidthPx + chipGapPx) - suggestionScrollX
            if (chipLeft > startX + contentWidth || chipLeft + chipWidthPx < startX) {
                return@forEachIndexed
            }
            textPaint.color = suggestionTextColor
            textPaint.textSize = TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_SP,
                SUGGESTION_TEXT_SP,
                resources.displayMetrics
            )
            drawCenteredText(canvas, suggestion, chipLeft + chipWidthPx / 2f, top, height)
        }
        canvas.restore()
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
                label,
                labelTextSizeSp = NUMBER_KEY_TEXT_SP,
                pressed = touchDownRow == 3 && pressedNumberIndex == index
            )
        }
    }

    private fun drawLayoutRow(
        canvas: Canvas,
        top: Float,
        height: Float,
        keys: List<LayoutKey>
    ) {
        val isUppercase = shiftState.mode != ShiftMode.OFF || shifted
        keys.forEachIndexed { index, key ->
            val left = (KeyboardStackGeometry.layoutKeyLeftDp(key, measurement) * density).toFloat()
            val labelToDraw = if (isUppercase) key.label.uppercase() else key.label.lowercase()
            val keyWidth = (KeyboardStackGeometry.layoutKeyWidthDp(key, measurement) * density).toFloat()
            drawKey(
                canvas,
                left,
                top,
                keyWidth,
                height,
                labelToDraw,
                pressed = (touchDownRow == 4 || touchDownRow == 5) && pressedZone == index
            )
        }
    }

    private fun drawShiftLetterRow(canvas: Canvas, top: Float, height: Float, keys: List<LayoutKey>) {
        val startX = (measurement.contentStartDp * density).toFloat()
        val shiftWidth = (KeyboardStackGeometry.shiftKeyWidthDp(keys, measurement) * density).toFloat()
        val backspaceLeft = (KeyboardStackGeometry.backspaceLeftDp(keys, measurement) * density).toFloat()
        val backspaceWidth = (KeyboardStackGeometry.backspaceKeyWidthDp(keys, measurement) * density).toFloat()

        val isShiftActive = shiftState.mode != ShiftMode.OFF || shifted
        // Icon-first shift/backspace marks (docs/11 §4: `arrow_upward` filled when on,
        // underline dot = caps lock; `backspace` outline), replacing the old text glyphs.
        val shiftGlyph = when (shiftState.mode) {
            ShiftMode.OFF -> if (shifted) KeyGlyph.SHIFT_FILLED else KeyGlyph.SHIFT
            ShiftMode.ONE_SHOT -> KeyGlyph.SHIFT_FILLED
            ShiftMode.CAPS_LOCK -> KeyGlyph.CAPS_LOCK
            ShiftMode.COMMAND_MODE -> null
        }

        val shiftPressed = touchDownRow == 6 && pressedZone == -1
        drawKey(
            canvas = canvas,
            left = startX,
            top = top,
            keyWidth = shiftWidth,
            keyHeight = height,
            label = if (shiftGlyph == null) "⌘" else "",
            function = true,
            pressed = shiftPressed,
            customBgColor = if (isShiftActive) accentColor else null,
            customTextColor = if (isShiftActive) onAccentColor else null
        )
        if (shiftGlyph != null) {
            keyGlyphPainter.draw(
                canvas,
                shiftGlyph,
                startX + shiftWidth / 2f,
                top + height / 2f,
                (geometry.iconSize * density).toFloat(),
                if (isShiftActive) onAccentColor else keyTextColor
            )
        }

        val isUppercase = isShiftActive
        keys.forEachIndexed { index, key ->
            val left = (KeyboardStackGeometry.layoutKeyLeftDp(key, measurement) * density).toFloat()
            val labelToDraw = if (isUppercase) key.label.uppercase() else key.label.lowercase()
            val keyWidth = (KeyboardStackGeometry.layoutKeyWidthDp(key, measurement) * density).toFloat()
            drawKey(
                canvas,
                left,
                top,
                keyWidth,
                height,
                labelToDraw,
                pressed = touchDownRow == 6 && pressedZone == index
            )
        }
        drawKey(
            canvas,
            backspaceLeft,
            top,
            backspaceWidth,
            height,
            "",
            true,
            pressed = touchDownRow == 6 && pressedZone == keys.size
        )
        keyGlyphPainter.draw(
            canvas,
            KeyGlyph.BACKSPACE,
            backspaceLeft + backspaceWidth / 2f,
            top + height / 2f,
            (geometry.iconSize * density).toFloat(),
            keyTextColor
        )
    }

    private fun drawBottomRow(canvas: Canvas, top: Float, height: Float) {
        val gap = (measurement.keySpacingDp * density).toFloat()
        val startX = (measurement.contentStartDp * density).toFloat()
        val unitWidth = (KeyboardStackGeometry.bottomRowUnitWidthDp(measurement) * density).toFloat()
        var left = startX
        var spacebarCenterX = 0f

        bottomLabels.forEachIndexed { index, label ->
            val keyWidth = bottomRowWeights[index] * unitWidth
            val isEnter = index == 6
            val isFunction = index == 0 || index == 2 || index == 4 || index == 6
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
                customTextColor = if (isEnter) android.graphics.Color.WHITE else null,
                pressed = touchDownRow == 7 && pressedBottomKeyIndex == index && !isEnter
            )
            if (index == 3) spacebarCenterX = left + keyWidth / 2f
            // Enter's mark follows the editor action (docs/11 §4); other keys are static.
            val glyph = if (index == 6) enterGlyphFor(enterAction) else bottomRowGlyphAt(index)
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
            left += keyWidth + gap
        }

        // Spacebar language indicator (CR-0004): subtle, centered, actual languages only —
        // set by the IME when language state exists (e.g. "EN", "FR • EN"); empty → none.
        val currentSpacebarLabel = spacebarLabel
        if (!currentSpacebarLabel.isNullOrEmpty()) {
            textPaint.color = secondaryTextColor
            textPaint.textSize = TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_SP,
                SPACEBAR_LABEL_SP,
                resources.displayMetrics
            )
            drawCenteredText(
                canvas,
                currentSpacebarLabel,
                spacebarCenterX,
                top,
                height
            )
        }
    }

    private fun drawArrowRow(canvas: Canvas, top: Float, height: Float) {
        val startX = (measurement.contentStartDp * density).toFloat()
        val contentWidth = (measurement.contentWidthDp * density).toFloat()
        // Same width as "#" and Enter so the keyboard's edge columns stay balanced.
        val arrowWidth = (KeyboardStackGeometry.edgeKeyWidthDp(measurement) * density).toFloat()
        val glyphPx = minOf(height * 0.54f, arrowWidth * 0.58f)

        val leftPressed = pressedArrowDirection == 0
        drawKey(
            canvas,
            startX,
            top,
            arrowWidth,
            height,
            "",
            true,
            customBgColor = if (leftPressed) accentColor else null
        )
        keyGlyphPainter.draw(
            canvas,
            KeyGlyph.ARROW_LEFT,
            startX + arrowWidth / 2f,
            top + height / 2f,
            glyphPx,
            if (leftPressed) onAccentColor else keyTextColor
        )

        val rightLeft = startX + contentWidth - arrowWidth
        val rightPressed = pressedArrowDirection == 1
        drawKey(
            canvas,
            rightLeft,
            top,
            arrowWidth,
            height,
            "",
            true,
            customBgColor = if (rightPressed) accentColor else null
        )
        keyGlyphPainter.draw(
            canvas,
            KeyGlyph.ARROW_RIGHT,
            rightLeft + arrowWidth / 2f,
            top + height / 2f,
            glyphPx,
            if (rightPressed) onAccentColor else keyTextColor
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
        customTextColor: Int? = null,
        pressed: Boolean = false
    ) {
        keyPaint.color = when {
            customBgColor != null -> customBgColor
            pressed -> pressedColor
            function -> functionColor
            else -> keyColor
        }
        // Shape language: soft rounded keycaps driven by the theme's `keyRadius` token
        // (13dp on Paper), clamped to the key's own size so compact landscape keys and
        // chips never over-round.
        val radius = KeyboardStackGeometry.keyCornerRadiusPx(
            requestedRadiusPx = keyRadiusPx.toDouble(),
            keyHeightPx = keyHeight.toDouble(),
            keyWidthPx = keyWidth.toDouble(),
            radiusHeightRatio = tokens.shape.keyRadiusHeightRatio
        ).toFloat()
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

    // --- Bimanual calculator panel (CR-0005, TL01/MF01) --------------------------------

    /** Assembles the panel geometry from the shared stack measurement (px). */
    private fun calculatorGeometry(): CalculatorGeometry? {
        if (!calculatorOpen) return null
        val startX = (measurement.contentStartDp * density).toFloat()
        val contentWidth = (measurement.contentWidthDp * density).toFloat()
        val displayTop = CALC_DISPLAY_TOP_DP * density
        val displayHeight = CALC_DISPLAY_HEIGHT_DP * density
        val keypadTop = displayTop + displayHeight + CALC_KEYPAD_GAP_DP * density
        val stackBottom = (measurement.stackHeightDp * density).toFloat()
        val keypadBottom = stackBottom - CALC_PADDING_DP * density
        if (keypadBottom - keypadTop < CALC_MIN_KEYPAD_HEIGHT_DP * density) return null
        return CalculatorGeometry(
            contentStart = startX,
            contentWidth = contentWidth,
            displayTop = displayTop,
            displayHeight = displayHeight,
            keypadTop = keypadTop,
            keypadBottom = keypadBottom,
            gap = CALC_KEYPAD_GAP_DP * density,
            minimumTouchTarget = 48f * density
        )
    }

    /** Resolves the panel target under (x, y), or null. */
    private fun calculatorHitTarget(x: Float, y: Float): CalculatorPressTarget? {
        val geometry = calculatorGeometry() ?: return null
        // Display chips first (they overlay the display card).
        val chips = geometry.displayChips(
            memoryVisible = calculatorState.isMemorySet,
            radixVisible = calculatorState.radix != 10
        )
        for ((chip, rect) in chips) {
            if (rect.contains(x, y)) return CalculatorPressTarget.Chip(chip)
        }
        // fn drawer tabs and grid (when open).
        if (calculatorState.drawerPage != null) {
            for ((page, rect) in geometry.drawerTabRects(calculatorTabScrollPx)) {
                if (rect.left >= geometry.contentStart && rect.right <= geometry.contentStart + geometry.contentWidth &&
                    rect.contains(x, y)
                ) return CalculatorPressTarget.Tab(page)
            }
            val page = calculatorState.drawerPage ?: return null
            val items = CalcDrawerContent.items(page, calculatorState)
            val fullWidth = page == CalcDrawerPage.HISTORY
            for ((item, rect) in geometry.drawerGridRects(items, calculatorDrawerScrollPx, fullWidth)) {
                if (item is CalcDrawerItem.Info) continue
                if (rect.contains(x, y)) return CalculatorPressTarget.DrawerItem(page, item)
            }
            return null
        }
        return geometry.keyAt(x, y, calculatorState.shiftLatched)
            ?.let { CalculatorPressTarget.Key(it) }
    }

    private fun calculatorTouchDown(event: MotionEvent) {
        val target = calculatorHitTarget(event.x, event.y)
        calculatorPressedTarget = target
        calculatorLongPressTriggered = false
        calculatorScrolling = false
        calculatorTabScrolling = false
        calculatorScrollStartY = event.y
        calculatorScrollStartX = event.x
        calculatorScrollStartPx = calculatorDrawerScrollPx
        calculatorTabScrollStartPx = calculatorTabScrollPx
        if (target is CalculatorPressTarget.DrawerItem &&
            target.item is CalcDrawerItem.HistoryEntry
        ) {
            touchHandler.postDelayed(calculatorLongPress, longPressTimeoutMs)
        }
        performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
        invalidate()
    }

    private fun calculatorTouchMove(event: MotionEvent) {
        val geometry = calculatorGeometry() ?: return
        val target = calculatorPressedTarget
        val inTabStrip = calculatorState.drawerPage != null &&
            event.y >= geometry.keypadTop && event.y <= geometry.keypadTop + geometry.tabRowHeight &&
            event.x >= geometry.contentStart && event.x <= geometry.contentStart + geometry.contentWidth
        if (inTabStrip && (target is CalculatorPressTarget.Tab || target == null) && !calculatorScrolling) {
            val dx = event.x - calculatorScrollStartX
            val dy = event.y - calculatorScrollStartY
            val slop = ViewConfiguration.get(context).scaledTouchSlop
            if (!calculatorTabScrolling && abs(dx) > slop && abs(dx) > abs(dy)) {
                calculatorTabScrolling = true
                calculatorPressedTarget = null
                touchHandler.removeCallbacks(calculatorLongPress)
            }
            if (calculatorTabScrolling) {
                calculatorTabScrollPx = (calculatorTabScrollStartPx - dx)
                    .coerceIn(0f, geometry.maxDrawerTabScroll())
                invalidate()
                return
            }
        }
        // History page drags scroll the tape (visible alternative to clipped entries).
        if (calculatorState.drawerPage == CalcDrawerPage.HISTORY &&
            (target is CalculatorPressTarget.DrawerItem || target == null) &&
            !calculatorLongPressTriggered
        ) {
            val dy = event.y - calculatorScrollStartY
            if (!calculatorScrolling && abs(dy) > ViewConfiguration.get(context).scaledTouchSlop) {
                calculatorScrolling = true
                calculatorPressedTarget = null
                touchHandler.removeCallbacks(calculatorLongPress)
            }
            if (calculatorScrolling) {
                val items = CalcDrawerContent.items(CalcDrawerPage.HISTORY, calculatorState)
                calculatorDrawerScrollPx = (calculatorScrollStartPx - dy)
                    .coerceIn(0f, geometry.maxScroll(items))
                invalidate()
                return
            }
        }
        val pressed = calculatorHitTarget(event.x, event.y)
        if (pressed != target) {
            calculatorPressedTarget = pressed
            if (target is CalculatorPressTarget.DrawerItem) {
                touchHandler.removeCallbacks(calculatorLongPress)
            }
            invalidate()
        }
    }

    private fun calculatorTouchUp(event: MotionEvent) {
        touchHandler.removeCallbacks(calculatorLongPress)
        val target = calculatorPressedTarget
        calculatorPressedTarget = null
        if (calculatorTabScrolling) {
            calculatorTabScrolling = false
            invalidate()
            return
        }
        if (calculatorScrolling) {
            calculatorScrolling = false
            invalidate()
            return
        }
        if (target == null || calculatorLongPressTriggered) {
            invalidate()
            return
        }
        // Fire only when the finger releases on the same target it pressed.
        if (calculatorHitTarget(event.x, event.y) != target) {
            invalidate()
            return
        }
        dispatchCalculatorTarget(target)
        invalidate()
    }

    private fun calculatorTouchCancel() {
        calculatorPressedTarget = null
        calculatorScrolling = false
        calculatorTabScrolling = false
        calculatorLongPressTriggered = false
        invalidate()
    }

    private fun dispatchCalculatorTarget(target: CalculatorPressTarget) {
        when (target) {
            is CalculatorPressTarget.Chip -> when (target.chip) {
                CalculatorGeometry.CalcChip.CLOSE -> closeCalculator()
                CalculatorGeometry.CalcChip.ANGLE ->
                    calculatorState = calculatorState.copy(degrees = !calculatorState.degrees)
                CalculatorGeometry.CalcChip.MEMORY -> calculatorOpenDrawer(CalcDrawerPage.MEMORY)
                CalculatorGeometry.CalcChip.RADIX -> calculatorOpenDrawer(CalcDrawerPage.PROG)
            }
            is CalculatorPressTarget.Tab -> {
                // Tapping the open page's tab closes the drawer (fn behavior).
                if (calculatorState.drawerPage == target.page) {
                    calculatorState = calculatorState.copy(drawerPage = null)
                } else {
                    calculatorOpenDrawer(target.page)
                }
            }
            is CalculatorPressTarget.Key -> {
                val (state, effect) = calculatorState.onKey(
                    target.slot.resolve(calculatorState.shiftLatched)
                )
                calculatorState = state
                handleCalculatorEffect(effect)
            }
            is CalculatorPressTarget.DrawerItem -> {
                val (state, effect) = calculatorState.onDrawerItem(target.page, target.item)
                calculatorState = state
                handleCalculatorEffect(effect)
            }
        }
    }

    private fun calculatorOpenDrawer(page: CalcDrawerPage) {
        calculatorState = calculatorState.copy(drawerPage = page)
        calculatorDrawerScrollPx = 0f
        val geometry = calculatorGeometry()
        if (geometry != null) calculatorTabScrollPx = geometry.revealDrawerTab(page, calculatorTabScrollPx)
    }

    private fun handleCalculatorEffect(effect: CalcEffect?) {
        if (effect is CalcEffect.InsertAndClose) {
            inputTarget.sendText(effect.text)
            recordInsertedText(effect.text)
            closeCalculator()
        }
    }

    private fun drawCalculatorPanel(canvas: Canvas) {
        val geometry = calculatorGeometry() ?: return
        keyPaint.color = panelBgColor
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), keyPaint)
        drawCalculatorDisplay(canvas, geometry)
        if (calculatorState.drawerPage != null) {
            drawCalculatorDrawer(canvas, geometry)
        } else {
            drawCalculatorKeypad(canvas, geometry)
        }
    }

    private fun drawCalculatorDisplay(canvas: Canvas, geometry: CalculatorGeometry) {
        val display = geometry.displayRect()
        val radius = CALC_DISPLAY_RADIUS_DP * density
        keyPaint.color = panelSurfaceColor
        canvas.drawRoundRect(
            display.left, display.top, display.right, display.bottom,
            radius, radius, keyPaint
        )

        // Chip row: ✕ · DEG/RAD · M (when set) · base (when ≠ DEC).
        val chips = geometry.displayChips(
            memoryVisible = calculatorState.isMemorySet,
            radixVisible = calculatorState.radix != 10
        )
        textPaint.textSize = CALC_CHIP_TEXT_SP * density
        for ((chip, rect) in chips) {
            keyPaint.color = keyboardColor
            canvas.drawRoundRect(
                rect.left, rect.top, rect.right, rect.bottom,
                rect.height / 2f, rect.height / 2f, keyPaint
            )
            textPaint.color = panelSecondaryColor
            val label = when (chip) {
                CalculatorGeometry.CalcChip.CLOSE -> "✕"
                CalculatorGeometry.CalcChip.ANGLE -> if (calculatorState.degrees) "DEG" else "RAD"
                CalculatorGeometry.CalcChip.MEMORY -> "M"
                CalculatorGeometry.CalcChip.RADIX -> radixLabel(calculatorState.radix)
            }
            canvas.drawText(
                label,
                rect.centerX,
                rect.centerY + CALC_CHIP_TEXT_SP * density * 0.36f,
                textPaint
            )
        }

        // Expression line with error caret (docs/25: caret at the offending character).
        // After `=` the expression holds the result itself, so it renders once, big —
        // never as a duplicate small line over the live preview.
        val expr = calculatorState.expression
        val error = calculatorState.error
        val afterEquals = calculatorState.awaitingNewNumber && expr.isNotEmpty()
        val pad = CALC_DISPLAY_PAD_DP * density
        textPaint.textAlign = Paint.Align.RIGHT
        if (expr.isNotEmpty() && !afterEquals) {
            textPaint.color = panelSecondaryColor
            textPaint.textSize = CALC_EXPR_TEXT_SP * density
            canvas.save()
            canvas.clipRect(display.left, display.top, display.right, display.bottom)
            canvas.drawText(expr, display.right - pad, display.top + CALC_EXPR_BASELINE_DP * density, textPaint)
            canvas.restore()
        }
        if (error != null) {
            textPaint.color = dangerColor
            val errorLabel = calculatorErrorLabel(error.code)
            textPaint.textSize = (
                fitCalculatorLabelSp(
                    errorLabel,
                    display.width - pad * 2f,
                    CALC_ERROR_TEXT_SP.toDouble(),
                    0f
                ) * density
                ).toFloat()
            canvas.save()
            canvas.clipRect(display.left, display.top, display.right, display.bottom)
            canvas.drawText(errorLabel, display.right - pad, display.top + CALC_RESULT_BASELINE_DP * density, textPaint)
            canvas.restore()
            if (error.position in expr.indices) {
                textPaint.textSize = CALC_EXPR_TEXT_SP * density
                val prefixWidth = textPaint.measureText(expr.substring(0, error.position))
                val charWidth = textPaint.measureText(expr, error.position, error.position + 1)
                val full = textPaint.measureText(expr)
                val caretX = display.right - pad - full + prefixWidth + charWidth / 2f
                textPaint.color = dangerColor
                canvas.drawText("^", caretX, display.top + CALC_EXPR_BASELINE_DP * density + CALC_EXPR_TEXT_SP * density * 1.05f, textPaint)
            }
        } else {
            val resultText = if (afterEquals) expr else calculatorState.format(calculatorState.liveResult().value)
            if (resultText != null) {
                textPaint.color = panelTextColor
                textPaint.textSize = CALC_RESULT_TEXT_SP * density
                textPaint.isFakeBoldText = true
                canvas.save()
                canvas.clipRect(display.left, display.top, display.right, display.bottom)
                canvas.drawText(resultText, display.right - pad, display.top + CALC_RESULT_BASELINE_DP * density, textPaint)
                canvas.restore()
                textPaint.isFakeBoldText = false
            }
        }
        textPaint.textAlign = Paint.Align.CENTER
    }

    private fun calculatorErrorLabel(code: CalculatorEngine.ErrorCode): String = context.getString(
        when (code) {
            CalculatorEngine.ErrorCode.SYNTAX -> R.string.calculator_error_syntax
            CalculatorEngine.ErrorCode.UNKNOWN_TOKEN -> R.string.calculator_error_unknown_token
            CalculatorEngine.ErrorCode.DOMAIN -> R.string.calculator_error_domain
            CalculatorEngine.ErrorCode.DIVIDE_BY_ZERO -> R.string.calculator_error_divide_by_zero
            CalculatorEngine.ErrorCode.OVERFLOW -> R.string.calculator_error_overflow
            CalculatorEngine.ErrorCode.UNDERFLOW -> R.string.calculator_error_underflow
            CalculatorEngine.ErrorCode.NEEDS_REAL -> R.string.calculator_error_needs_real
            CalculatorEngine.ErrorCode.ARGUMENT -> R.string.calculator_error_argument
        }
    )

    private fun radixLabel(radix: Int): String = when (radix) {
        16 -> "HEX"
        2 -> "BIN"
        8 -> "OCT"
        else -> "DEC"
    }

    private fun drawCalculatorKeypad(canvas: Canvas, geometry: CalculatorGeometry) {
        val shift = calculatorState.shiftLatched
        val rects = geometry.keyRects(shift)
        for ((slot, rect) in rects) {
            if (shift && slot.shiftSwap != null) continue // the swap key covers this slot
            val id = slot.resolve(shift)
            val pressed = (calculatorPressedTarget as? CalculatorPressTarget.Key)?.slot == slot
            drawCalculatorKey(canvas, rect, id, pressed)
        }
    }

    private fun drawCalculatorKey(canvas: Canvas, rect: CalcRect, id: CalcKeyId, pressed: Boolean) {
        val accent = pressed || id.style == CalcKeyStyle.ACCENT ||
            (id == CalcKeyId.SHIFT && calculatorState.shiftLatched)
        val background = if (accent) accentColor else null
        val glyph: KeyGlyph? = when {
            id == CalcKeyId.ENTER -> KeyGlyph.RETURN
            id == CalcKeyId.BACKSPACE -> KeyGlyph.BACKSPACE
            id == CalcKeyId.SHIFT ->
                if (calculatorState.shiftLatched) KeyGlyph.SHIFT_FILLED else KeyGlyph.SHIFT
            else -> null
        }
        if (glyph != null) {
            drawKey(
                canvas = canvas,
                left = rect.left,
                top = rect.top,
                keyWidth = rect.width,
                keyHeight = rect.height,
                label = "",
                function = id.style != CalcKeyStyle.NUMPAD,
                customBgColor = background,
                customTextColor = if (accent) onAccentColor else panelTextColor
            )
            keyGlyphPainter.draw(
                canvas,
                glyph,
                rect.centerX,
                rect.centerY,
                minOf(rect.height * 0.5f, rect.width * 0.34f),
                if (accent) onAccentColor else panelTextColor
            )
        } else {
            drawKey(
                canvas = canvas,
                left = rect.left,
                top = rect.top,
                keyWidth = rect.width,
                keyHeight = rect.height,
                label = id.label,
                function = id.style != CalcKeyStyle.NUMPAD,
                labelTextSizeSp = calculatorKeyTextSp(id, rect.width),
                customBgColor = background,
                customTextColor = if (accent) onAccentColor else panelTextColor
            )
        }
    }

    /**
     * Legend size hierarchy (docs/18 §12.0): digits largest, word keys smaller, and any
     * legend shrinks further until it fits inside its key — labels never collide with
     * their neighbours on narrow screens.
     */
    private fun calculatorKeyTextSp(id: CalcKeyId, keyWidthPx: Float): Double {
        val preferred = when {
            id.style == CalcKeyStyle.NUMPAD -> CALC_NUMPAD_TEXT_SP
            id.label.length >= 3 -> CALC_SMALL_KEY_TEXT_SP
            else -> CALC_KEY_TEXT_SP_D
        }
        return fitCalculatorLabelSp(id.label, keyWidthPx, preferred, (CALC_KEY_LEGEND_INSET_DP * density).toFloat())
    }

    private fun fitCalculatorLabelSp(label: String, widthPx: Float, preferredSp: Double, insetPx: Float): Double {
        var sp = preferredSp
        textPaint.textSize = (sp * density).toFloat()
        val maxWidth = widthPx - insetPx
        while (sp > CALC_MIN_LEGEND_SP && textPaint.measureText(label) > maxWidth) {
            sp -= 1.0
            textPaint.textSize = (sp * density).toFloat()
        }
        return sp
    }

    private fun drawCalculatorDrawer(canvas: Canvas, geometry: CalculatorGeometry) {
        val page = calculatorState.drawerPage ?: return
        // Tab row.
        val tabs = geometry.drawerTabRects(calculatorTabScrollPx)
        canvas.save()
        canvas.clipRect(
            geometry.contentStart,
            geometry.keypadTop,
            geometry.contentStart + geometry.contentWidth,
            geometry.keypadTop + geometry.tabRowHeight
        )
        for ((tabPage, rect) in tabs) {
            if (rect.right <= geometry.contentStart || rect.left >= geometry.contentStart + geometry.contentWidth) continue
            val active = tabPage == page
            val pressed = calculatorPressedTarget == CalculatorPressTarget.Tab(tabPage)
            keyPaint.color = if (active || pressed) accentColor else keyboardColor
            canvas.drawRoundRect(
                rect.left, rect.top, rect.right, rect.bottom,
                rect.height / 2f, rect.height / 2f, keyPaint
            )
            textPaint.color = if (active || pressed) onAccentColor else panelSecondaryColor
            textPaint.textAlign = Paint.Align.CENTER
            textPaint.textSize = (fitCalculatorLabelSp(tabPage.label, rect.width, CALC_CHIP_TEXT_SP.toDouble(), 6f * density) * density).toFloat()
            canvas.drawText(
                tabPage.label,
                rect.centerX,
                rect.centerY + CALC_CHIP_TEXT_SP * density * 0.36f,
                textPaint
            )
        }
        canvas.restore()
        // Page content, clipped to the drawer area.
        val items = CalcDrawerContent.items(page, calculatorState)
        val fullWidth = page == CalcDrawerPage.HISTORY
        val contentTop = geometry.drawerContentTop()
        val contentBottom = geometry.keypadBottom
        canvas.save()
        canvas.clipRect(0f, contentTop, width.toFloat(), contentBottom)
        for ((item, rect) in geometry.drawerGridRects(items, calculatorDrawerScrollPx, fullWidth)) {
            val pressedTarget = calculatorPressedTarget as? CalculatorPressTarget.DrawerItem
            val pressed = pressedTarget?.item == item && pressedTarget?.page == page
            when (item) {
                is CalcDrawerItem.Info -> {
                    textPaint.color = panelSecondaryColor
                    textPaint.textAlign = Paint.Align.LEFT
                    textPaint.textSize = (fitCalculatorLabelSp(item.label, rect.width - CALC_DISPLAY_PAD_DP * density, CALC_CHIP_TEXT_SP.toDouble(), 0f) * density).toFloat()
                    canvas.drawText(
                        item.label,
                        rect.left + CALC_DISPLAY_PAD_DP * density,
                        rect.centerY + CALC_CHIP_TEXT_SP * density * 0.36f,
                        textPaint
                    )
                    textPaint.textAlign = Paint.Align.CENTER
                }
                is CalcDrawerItem.HistoryEntry -> {
                    keyPaint.color = if (pressed) accentColor else panelSurfaceColor
                    canvas.drawRoundRect(
                        rect.left, rect.top, rect.right, rect.bottom,
                        CALC_DRAWER_ROW_RADIUS_DP * density, CALC_DRAWER_ROW_RADIUS_DP * density, keyPaint
                    )
                    textPaint.color = if (pressed) onAccentColor else panelTextColor
                    textPaint.textSize = CALC_EXPR_TEXT_SP * density
                    textPaint.textAlign = Paint.Align.LEFT
                    canvas.save()
                    canvas.clipRect(rect.left, rect.top, rect.right, rect.bottom)
                    canvas.drawText(
                        item.label,
                        rect.left + CALC_DISPLAY_PAD_DP * density,
                        rect.centerY + CALC_EXPR_TEXT_SP * density * 0.36f,
                        textPaint
                    )
                    canvas.restore()
                    textPaint.textAlign = Paint.Align.CENTER
                }
                else -> {
                    drawKey(
                        canvas = canvas,
                        left = rect.left,
                        top = rect.top,
                        keyWidth = rect.width,
                        keyHeight = rect.height,
                        label = calculatorDrawerLabel(item),
                        function = true,
                        labelTextSizeSp = fitCalculatorLabelSp(calculatorDrawerLabel(item), rect.width, CALC_DRAWER_KEY_TEXT_SP.toDouble(), (CALC_KEY_LEGEND_INSET_DP * density).toFloat()),
                        customBgColor = if (pressed) accentColor else null,
                        customTextColor = if (pressed) onAccentColor else panelTextColor
                    )
                }
            }
        }
        canvas.restore()
    }

    private fun calculatorDrawerLabel(item: CalcDrawerItem): String = when (item) {
        is CalcDrawerItem.Token -> item.label
        is CalcDrawerItem.MemoryAction -> item.label
        is CalcDrawerItem.AngleChip -> if (calculatorState.degrees) "RAD" else "DEG"
        is CalcDrawerItem.BaseChip -> item.label
        is CalcDrawerItem.DisplayFormChip -> item.label
        is CalcDrawerItem.PrecisionChip -> item.label
        is CalcDrawerItem.RoundingChip -> item.label
        CalcDrawerItem.SdChip -> "S⇄"
        is CalcDrawerItem.Info -> item.label
        is CalcDrawerItem.HistoryEntry -> item.label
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
        /**
         * Largest legend size as a fraction of key height; 0.65 puts cap height at the
         * reference's ~46% of the keycap (CR-0002 follow-up key-look match).
         */
        const val LEGEND_HEIGHT_RATIO = 0.65f

        /** Universal library panel text metrics (CR-0011); dp units. */
        const val LIBRARY_HEADER_GLYPH_SIZE = 18f
        const val LIBRARY_TAB_TEXT_SIZE = 13f
        const val LIBRARY_CHIP_TEXT_SIZE = 12f
        const val LIBRARY_GLYPH_TEXT_SIZE = 24f
        const val LIBRARY_EMOJI_TEXT_SIZE = 26f
        const val LIBRARY_CODEPOINT_TEXT_SIZE = 9f
        const val LIBRARY_SEARCH_KEY_TEXT_SIZE = 14f
        const val LIBRARY_GLYPH_CACHE_LIMIT = 4096

        /** Cursor-arrow long-press repeat timing (owner request). */
        const val ARROW_REPEAT_START_DELAY_MS = 300L
        const val ARROW_REPEAT_INTERVAL_MS = 140L

        /** Backspace Editing Center menu metrics (owner spec §7: compact chips, 48dp rows). */
        const val BACKSPACE_MENU_ITEM_WIDTH_DP = 220f
        const val BACKSPACE_MENU_ICON_CENTER_DP = 30f
        const val BACKSPACE_MENU_LABEL_X_DP = 54f
        const val BACKSPACE_MENU_LABEL_RATIO = 0.34f

        /** Disabled menu-item opacity (docs/18 §5: disabled = 38% alpha). */
        const val DISABLED_ITEM_ALPHA = 0.38f

        /** Transient clipboard banner lifetime (docs/19 §5: undo/confirm banners). */
        const val CLIPBOARD_BANNER_MS = 2500L

        /** Quiet library insertion confirmation lifetime (Rev 6 §69.5/§73.2). */
        const val LIBRARY_INSERTED_MS = 1200L

        /** Compact long-press popup metrics (owner request: small, low-profile windows). */
        const val POPUP_ITEM_SIZE_DP = 32f
        const val POPUP_ITEM_GAP_DP = 3f
        const val POPUP_PADDING_DP = 6f
        const val POPUP_CORNER_RADIUS_DP = 12f
        const val POPUP_MAX_SINGLE_ROW_ITEMS = 5
        const val POPUP_APPEAR_ANIMATION_MS = 90f

        /**
         * Enter long-press menu metrics (docs/18 §8: vertical list of 48dp icon rows).
         */
        const val ENTER_MENU_ITEM_WIDTH_DP = 200f
        const val ENTER_MENU_ITEM_HEIGHT_DP = 48f
        const val ENTER_MENU_PADDING_DP = 6f
        const val ENTER_MENU_ICON_MAX_DP = 26f

        /** Enter swipe threshold (docs/01 §4.5: swipe up newline, swipe down hide, 48dp). */
        const val ENTER_SWIPE_THRESHOLD_DP = 48f

        /** Scrollable suggestion strip metrics, shared by draw and touch. */
        const val SUGGESTION_CHIP_WIDTH_DP = 92f
        const val SUGGESTION_CHIP_GAP_DP = 8f

        /** Suggestion word size (docs/18 §6: 16sp cells). */
        const val SUGGESTION_TEXT_SP = 16f

        /** Number-row digits render a step under letters (docs/18 §1: digits 20sp). */
        const val NUMBER_KEY_TEXT_SP = 20.0

        /** Spacebar language-indicator size (subtle, per CR-0004). */
        const val SPACEBAR_LABEL_SP = 13f

        /** Bimanual calculator panel metrics (CR-0005, docs/18 §12). */
        const val CALC_DISPLAY_TOP_DP = 6
        const val CALC_DISPLAY_HEIGHT_DP = 54
        const val CALC_DISPLAY_RADIUS_DP = 14
        const val CALC_DISPLAY_PAD_DP = 12
        const val CALC_EXPR_BASELINE_DP = 20
        const val CALC_RESULT_BASELINE_DP = 47
        const val CALC_KEYPAD_GAP_DP = 5
        const val CALC_PADDING_DP = 8
        const val CALC_CHIP_SIZE_DP = 30
        const val CALC_CHIP_GAP_DP = 6
        const val CALC_CHIP_TEXT_SP = 11f
        const val CALC_EXPR_TEXT_SP = 15f
        const val CALC_RESULT_TEXT_SP = 26f
        const val CALC_ERROR_TEXT_SP = 13f
        const val CALC_MIN_KEYPAD_HEIGHT_DP = 160f
        const val CALC_NUMPAD_TEXT_SP = 22.0
        const val CALC_SMALL_KEY_TEXT_SP = 16.0

        /** Legend fitting: horizontal padding kept inside the key, smallest allowed size. */
        const val CALC_KEY_LEGEND_INSET_DP = 10.0
        const val CALC_MIN_LEGEND_SP = 11.0
        const val CALC_KEY_TEXT_SP_D = 20.0
        const val CALC_DRAWER_KEY_TEXT_SP = 17.0
        const val CALC_DRAWER_ROW_RADIUS_DP = 12
        const val CALC_MAX_EXPRESSION_CHARS = 120
    }
}
