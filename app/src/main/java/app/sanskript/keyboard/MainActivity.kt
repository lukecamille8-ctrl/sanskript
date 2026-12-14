package app.sanskript.keyboard

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : ComponentActivity() {

    private lateinit var statusText: TextView
    private lateinit var enableSettingsButton: Button
    private lateinit var chooseKeyboardButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val rootView = findViewById<View>(R.id.main)
        val initialLeft = rootView.paddingLeft
        val initialTop = rootView.paddingTop
        val initialRight = rootView.paddingRight
        val initialBottom = rootView.paddingBottom
        ViewCompat.setOnApplyWindowInsetsListener(rootView) { view, windowInsets ->
            val insets = windowInsets.getInsets(
                WindowInsetsCompat.Type.systemBars() or
                    WindowInsetsCompat.Type.ime() or
                    WindowInsetsCompat.Type.displayCutout()
            )
            view.setPadding(
                initialLeft + insets.left,
                initialTop + insets.top,
                initialRight + insets.right,
                initialBottom + insets.bottom
            )
            windowInsets
        }
        ViewCompat.requestApplyInsets(rootView)

        statusText = findViewById(R.id.statusText)
        enableSettingsButton = findViewById(R.id.enableSettingsButton)
        chooseKeyboardButton = findViewById(R.id.chooseKeyboardButton)

        enableSettingsButton.setOnClickListener {
            startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
        }

        chooseKeyboardButton.setOnClickListener {
            val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imm.showInputMethodPicker()
        }
    }

    override fun onResume() {
        super.onResume()
        updateKeyboardStatus()
    }

    private fun updateKeyboardStatus() {
        val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        val enabledImes = imm.enabledInputMethodList
        val pkgName = packageName

        val isEnabled = enabledImes.any { it.packageName == pkgName }
        val currentIme = Settings.Secure.getString(contentResolver, Settings.Secure.DEFAULT_INPUT_METHOD)
        val isSelected = currentIme != null && currentIme.startsWith(pkgName)

        when {
            isSelected -> {
                statusText.text = getString(R.string.status_ready)
                enableSettingsButton.isEnabled = false
                chooseKeyboardButton.isEnabled = false
            }
            isEnabled -> {
                statusText.text = getString(R.string.status_enabled_not_selected)
                enableSettingsButton.isEnabled = false
                chooseKeyboardButton.isEnabled = true
            }
            else -> {
                statusText.text = getString(R.string.status_disabled)
                enableSettingsButton.isEnabled = true
                chooseKeyboardButton.isEnabled = true
            }
        }
    }
}
