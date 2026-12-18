package app.sanskript.keyboard

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.util.TypedValue
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import app.sanskript.clipboard.ClipboardStore
import java.io.File
import java.util.concurrent.Executors

class MainActivity : ComponentActivity() {

    private lateinit var statusText: TextView
    private lateinit var enableSettingsButton: Button
    private lateinit var chooseKeyboardButton: Button
    private lateinit var featureList: LinearLayout
    private lateinit var clipboardDetailText: TextView
    private val featureExecutor = Executors.newSingleThreadExecutor { runnable ->
        Thread(runnable, "SanskriptFeatureStatus").apply { isDaemon = true }
    }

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
        featureList = findViewById(R.id.featureList)

        enableSettingsButton.setOnClickListener {
            startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
        }

        chooseKeyboardButton.setOnClickListener {
            val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imm.showInputMethodPicker()
        }

        buildFeatureList()
    }

    override fun onResume() {
        super.onResume()
        updateKeyboardStatus()
        refreshClipboardCount()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            updateKeyboardStatus()
            refreshClipboardCount()
        }
    }

    override fun onDestroy() {
        featureExecutor.shutdownNow()
        super.onDestroy()
    }

    /**
     * Honest feature list (CR-0012): every row names a feature that is implemented and
     * wired in the keyboard; the clipboard row shows the live locally-stored clip count
     * read from the same persisted store the IME writes.
     */
    private fun buildFeatureList() {
        featureList.removeAllViews()
        clipboardDetailText = addFeatureRow(
            name = getString(R.string.feature_clipboard_name),
            detail = getString(R.string.feature_clipboard_detail_empty)
        )
        addFeatureRow(
            name = getString(R.string.feature_editing_name),
            detail = getString(R.string.feature_editing_detail)
        )
        addFeatureRow(
            name = getString(R.string.feature_library_name),
            detail = getString(R.string.feature_library_detail)
        )
        addFeatureRow(
            name = getString(R.string.feature_calculator_name),
            detail = getString(R.string.feature_calculator_detail)
        )
    }

    private fun addFeatureRow(name: String, detail: String): TextView {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            val pad = (12 * resources.displayMetrics.density).toInt()
            setPadding(0, pad, 0, pad)
        }
        val nameView = TextView(this).apply {
            text = name
            textSize = 15f
            val typed = TypedValue()
            if (theme.resolveAttribute(android.R.attr.textColorPrimary, typed, true)) {
                setTextColor(getColor(typed.resourceId))
            }
        }
        val statusView = TextView(this).apply {
            text = getString(R.string.feature_status_active)
            textSize = 12f
            setTextColor(getColor(R.color.feature_status_active))
        }
        val detailView = TextView(this).apply {
            text = detail
            textSize = 13f
            alpha = 0.75f
        }
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            addView(
                nameView,
                LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            )
            addView(statusView)
        }
        row.addView(header)
        row.addView(detailView)
        featureList.addView(row)
        return detailView
    }

    /** Reads the persisted clipboard snapshot off the main thread and updates the row. */
    private fun refreshClipboardCount() {
        if (!::clipboardDetailText.isInitialized) return
        featureExecutor.execute {
            val count = try {
                ClipboardStore(File(filesDir, "clipboard")).load().entries.size
            } catch (error: RuntimeException) {
                0
            }
            runOnUiThread {
                if (!::clipboardDetailText.isInitialized) return@runOnUiThread
                clipboardDetailText.text = if (count > 0) {
                    resources.getQuantityString(R.plurals.feature_clipboard_detail_count, count, count)
                } else {
                    getString(R.string.feature_clipboard_detail_empty)
                }
            }
        }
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
