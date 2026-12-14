package app.sanskript.keyboard.ime

import android.inputmethodservice.InputMethodService
import android.view.View
import app.sanskript.theme.ThemeTokens

class SanskriptIME : InputMethodService() {
    private var keyboardView: KeyboardView? = null
    private val inputViewLocation = IntArray(2)

    override fun onCreateInputView(): View {
        return KeyboardView(this, ThemeTokens()) { action ->
            when (action) {
                KeyboardKeyAction.BACKSPACE -> currentInputConnection?.deleteSurroundingText(1, 0)
                KeyboardKeyAction.SPACE -> currentInputConnection?.commitText(" ", 1)
                KeyboardKeyAction.ENTER -> sendDefaultEditorAction(true)
                is KeyboardKeyAction.Character -> currentInputConnection?.commitText(action.value, 1)
            }
        }.also { keyboardView = it }
    }

    override fun onComputeInsets(outInsets: Insets) {
        super.onComputeInsets(outInsets)
        val view = keyboardView ?: return
        if (view.width == 0 || view.height == 0) return

        view.getLocationInWindow(inputViewLocation)
        val keyboardTop = inputViewLocation[1] + view.keyboardTopInset
        outInsets.contentTopInsets = keyboardTop
        outInsets.visibleTopInsets = keyboardTop
        outInsets.touchableInsets = Insets.TOUCHABLE_INSETS_REGION
        view.fillTouchableRegion(
            outInsets.touchableRegion,
            inputViewLocation[0],
            inputViewLocation[1]
        )
    }
}