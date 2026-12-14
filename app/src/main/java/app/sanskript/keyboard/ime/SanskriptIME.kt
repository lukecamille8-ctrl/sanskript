package app.sanskript.keyboard.ime

import android.inputmethodservice.InputMethodService
import android.view.View
import android.widget.Button
import android.widget.LinearLayout

/**
 * WALKING SKELETON ONLY (Stage 0 verification).
 * Proves the keyboard installs, appears, types, deletes, adds a space and sends Enter.
 * Replaced in Stage 2 by the real 9-row KeyboardView (docs/18_UI_SPEC_KEYBOARD_AND_SPANEL.md).
 */
class SanskriptIME : InputMethodService() {

    override fun onCreateInputView(): View {
        val root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.setBackgroundColor(0xFF1C1C1E.toInt())
        root.setPadding(8, 8, 8, 8)
        root.addView(letterRow(listOf("q", "w", "e", "r", "t", "y", "u", "i", "o", "p")))
        root.addView(letterRow(listOf("a", "s", "d", "f", "g", "h", "j", "k", "l")))
        root.addView(actionRow())
        return root
    }

    private fun letterRow(keys: List<String>): LinearLayout {
        val row = LinearLayout(this)
        row.orientation = LinearLayout.HORIZONTAL
        for (key in keys) {
            row.addView(
                makeKey(key) { currentInputConnection?.commitText(key, 1) },
                LinearLayout.LayoutParams(0, KEY_HEIGHT_PX, 1f).apply { setMargins(4, 4, 4, 4) }
            )
        }
        return row
    }

    private fun actionRow(): LinearLayout {
        val row = LinearLayout(this)
        row.orientation = LinearLayout.HORIZONTAL
        row.addView(
            makeKey("⌫") { currentInputConnection?.deleteSurroundingText(1, 0) },
            LinearLayout.LayoutParams(0, KEY_HEIGHT_PX, 1.5f).apply { setMargins(4, 4, 4, 4) }
        )
        row.addView(
            makeKey("space") { currentInputConnection?.commitText(" ", 1) },
            LinearLayout.LayoutParams(0, KEY_HEIGHT_PX, 4f).apply { setMargins(4, 4, 4, 4) }
        )
        row.addView(
            makeKey("⏎") { sendDefaultEditorAction(true) },
            LinearLayout.LayoutParams(0, KEY_HEIGHT_PX, 1.5f).apply { setMargins(4, 4, 4, 4) }
        )
        return row
    }

    private fun makeKey(label: String, onTap: () -> Unit): Button {
        val button = Button(this)
        button.text = label
        button.isAllCaps = false
        button.setTextColor(0xFFF2F2F7.toInt())
        button.setBackgroundColor(0xFF2C2C2E.toInt())
        button.setOnClickListener { onTap() }
        return button
    }

    companion object {
        private const val KEY_HEIGHT_PX = 140
    }
}