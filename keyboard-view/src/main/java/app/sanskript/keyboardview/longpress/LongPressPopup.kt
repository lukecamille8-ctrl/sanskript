package app.sanskript.keyboardview.longpress

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.os.Build
import android.util.TypedValue
import android.view.Gravity
import android.view.HapticFeedbackConstants
import android.view.View
import android.view.ViewGroup
import android.widget.PopupWindow
import app.sanskript.theme.ColorUtils
import app.sanskript.theme.ThemeTokens
import kotlin.math.ceil
import kotlin.math.max

/**
 * Floating long-press alternatives popup rendered in its own window ABOVE the keyboard
 * (owner request CR-0012: popups appear upward, never downward; docs/18 §8 "overlay
 * region above the keyboard, never clipped").
 *
 * The window is non-touchable and non-focusable: every motion event keeps streaming to
 * [app.sanskript.keyboardview.KeyboardView], which owns slide-selection and release, so
 * the popup never interrupts the gesture (ADR-0008 overlay ownership stays with the
 * keyboard view; this window is only the visual surface).
 */
class LongPressPopup(
    private val context: Context,
    private val tokens: ThemeTokens,
    private val onSelected: (String) -> Unit
) {
    private var popupWindow: PopupWindow? = null
    private var popupView: LongPressPopupView? = null
    private var currentAlternatives: List<String> = emptyList()
    var selectedIndex: Int = -1
        private set

    val isShowing: Boolean
        get() = popupWindow?.isShowing == true

    fun show(
        parentView: View,
        anchorKeyX: Float,
        anchorKeyY: Float,
        keyWidth: Float,
        keyHeight: Float,
        alternatives: List<String>,
        initialIndex: Int = -1
    ) {
        dismiss()
        if (alternatives.isEmpty()) return
        currentAlternatives = alternatives
        // -1 = nothing highlighted: a plain release cancels instead of committing.
        selectedIndex = initialIndex.coerceIn(-1, alternatives.lastIndex)

        val density = context.resources.displayMetrics.density
        val popupView = LongPressPopupView(context, tokens, alternatives, selectedIndex)
        this.popupView = popupView

        val popupWidth = popupView.measuredWidthPx
        val popupHeight = popupView.measuredHeightPx

        val parentLocation = IntArray(2)
        parentView.getLocationOnScreen(parentLocation)
        val parentX = parentLocation[0]
        val parentY = parentLocation[1]

        val screenWidth = context.resources.displayMetrics.widthPixels
        val keyCenterXOnScreen = parentX + anchorKeyX + keyWidth / 2f
        val keyTopYOnScreen = parentY + anchorKeyY

        var desiredX = (keyCenterXOnScreen - popupWidth / 2f).toInt()
        val margin = (8 * density).toInt()
        desiredX = desiredX.coerceIn(margin, max(margin, screenWidth - popupWidth - margin))

        // UPWARD, in screen coordinates: the space above the keyboard belongs to the
        // host app window, so even the top number row gets its popup above the key —
        // the in-view downward flip never happens here. The below-key fallback only
        // applies when the key is so high on screen that no room exists above at all.
        var desiredY = (keyTopYOnScreen - popupHeight - 10 * density).toInt()
        if (desiredY < margin) {
            desiredY = (keyTopYOnScreen + keyHeight + 10 * density).toInt()
        }

        popupWindow = PopupWindow(
            popupView,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            false
        ).apply {
            isFocusable = false
            isTouchable = false
            isOutsideTouchable = false
            isClippingEnabled = false
            // Official PopupWindow API (API 29+): forces FLAG_LAYOUT_IN_SCREEN so x/y
            // from getLocationOnScreen are absolute screen coordinates. On API 24–28
            // isClippingEnabled = false allows positioning above the parent IME window
            // without requiring a hidden/deprecated setter.
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                setIsLaidOutInScreen(true)
            }
            inputMethodMode = PopupWindow.INPUT_METHOD_NOT_NEEDED
            elevation = 16f * density
            if (parentView.windowToken != null) {
                try {
                    // Gravity.NO_GRAVITY == LEFT|TOP per the official docs.
                    showAtLocation(parentView, Gravity.NO_GRAVITY, desiredX, desiredY)
                } catch (e: Exception) {
                    android.util.Log.e("LongPressPopup", "Failed to show popup window", e)
                }
            }
        }
    }

    fun updateTouchPosition(screenX: Float, screenY: Float) {
        val view = popupView ?: return
        val location = IntArray(2)
        view.getLocationOnScreen(location)
        val vx = location[0].toFloat()
        val vy = location[1].toFloat()
        val vw = view.measuredWidthPx.toFloat()
        val vh = view.measuredHeightPx.toFloat()

        val density = context.resources.displayMetrics.density
        val deadZone = 80f * density
        val isWithinDeadZone = screenX >= vx - deadZone && screenX <= vx + vw + deadZone &&
            screenY >= vy - deadZone && screenY <= vy + vh + deadZone

        if (!isWithinDeadZone) {
            if (selectedIndex != -1) {
                selectedIndex = -1
                view.setSelectedIndex(-1)
            }
            return
        }

        val relX = screenX - vx
        val relY = screenY - vy
        val newIndex = view.indexFromRelativeCoords(relX, relY)
        if (newIndex != selectedIndex) {
            selectedIndex = newIndex
            view.setSelectedIndex(newIndex)
            if (newIndex in currentAlternatives.indices) {
                view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
            }
        }
    }

    fun selectCurrentAndDismiss(): String? {
        val idx = selectedIndex
        val selected = if (idx in currentAlternatives.indices) currentAlternatives[idx] else null
        dismiss()
        if (selected != null) {
            onSelected(selected)
        }
        return selected
    }

    fun dismiss() {
        try {
            popupWindow?.dismiss()
        } catch (_: Exception) {}
        popupWindow = null
        popupView = null
        selectedIndex = -1
    }

    private class LongPressPopupView(
        context: Context,
        private val tokens: ThemeTokens,
        private val alternatives: List<String>,
        initialIndex: Int
    ) : View(context) {

        private val density = resources.displayMetrics.density
        private val itemWidthPx = 48f * density
        private val itemHeightPx = 48f * density
        private val paddingPx = 8f * density
        private val cornerRadiusPx = 16f * density

        val cols: Int = if (alternatives.size <= 6) alternatives.size else ceil(alternatives.size / 2f).toInt()
        val rows: Int = if (alternatives.size <= 6) 1 else 2

        val measuredWidthPx: Int = (cols * itemWidthPx + 2 * paddingPx).toInt()
        val measuredHeightPx: Int = (rows * itemHeightPx + 2 * paddingPx).toInt()

        private var selectedIdx = initialIndex

        private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = ColorUtils.toArgbInt(tokens.colors.popupBackground)
            style = Paint.Style.FILL
        }

        private val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#33FFFFFF")
            style = Paint.Style.STROKE
            strokeWidth = 1f * density
        }

        private val highlightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = ColorUtils.toArgbInt(tokens.colors.accent)
            style = Paint.Style.FILL
        }

        private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
        }

        private val keyTextColorInt = ColorUtils.toArgbInt(tokens.colors.keyText)
        private val onAccentColorInt = ColorUtils.toArgbInt(tokens.colors.onAccent)

        private val containerRect = RectF()
        private val pillRect = RectF()

        init {
            setPadding(paddingPx.toInt(), paddingPx.toInt(), paddingPx.toInt(), paddingPx.toInt())
        }

        fun setSelectedIndex(idx: Int) {
            if (selectedIdx != idx) {
                selectedIdx = idx
                invalidate()
            }
        }

        fun indexFromRelativeCoords(relX: Float, relY: Float): Int {
            val innerX = relX - paddingPx
            val innerY = relY - paddingPx
            if (innerX < 0f || innerY < 0f) return -1
            val col = (innerX / itemWidthPx).toInt()
            val row = (innerY / itemHeightPx).toInt()
            if (col !in 0 until cols || row !in 0 until rows) return -1

            val idx = if (rows == 1) col else row * cols + col
            return if (idx in alternatives.indices) idx else -1
        }

        override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
            setMeasuredDimension(measuredWidthPx, measuredHeightPx)
        }

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)

            containerRect.set(0f, 0f, width.toFloat(), height.toFloat())
            canvas.drawRoundRect(containerRect, cornerRadiusPx, cornerRadiusPx, bgPaint)
            canvas.drawRoundRect(containerRect, cornerRadiusPx, cornerRadiusPx, borderPaint)

            alternatives.forEachIndexed { index, item ->
                val col = if (rows == 1) index else index % cols
                val row = if (rows == 1) 0 else index / cols

                val itemLeft = paddingPx + col * itemWidthPx
                val itemTop = paddingPx + row * itemHeightPx

                val isSelected = index == selectedIdx
                if (isSelected) {
                    val pillInset = 4f * density
                    pillRect.set(
                        itemLeft + pillInset,
                        itemTop + pillInset,
                        itemLeft + itemWidthPx - pillInset,
                        itemTop + itemHeightPx - pillInset
                    )
                    canvas.drawRoundRect(pillRect, 10f * density, 10f * density, highlightPaint)
                }

                textPaint.color = if (isSelected) onAccentColorInt else keyTextColorInt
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
    }
}
