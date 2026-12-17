package app.sanskript.clipboard

import android.content.ClipData
import android.content.ClipDescription
import android.content.ClipboardManager
import android.content.Context
import android.os.Build

/**
 * Snapshot read from Android's system [ClipboardManager].
 * Never logged; inspected through [SensitiveContentDetector] before storing.
 */
data class SystemClipCapture(
    val plainText: String,
    val htmlText: String? = null,
    val isSensitive: Boolean = false
)

/**
 * Bridges Android's system [ClipboardManager] with Sanskript's local [ClipboardManager]
 * while the IME is active (CL01, CL06, CL09).
 *
 * Respects Android platform rules: background clipboard reads are restricted to the default
 * IME, so capture runs via [ClipboardManager.OnPrimaryClipChangedListener] while the IME is
 * alive plus an explicit read-on-open. Honors `ClipDescription.EXTRA_IS_SENSITIVE`.
 */
class SystemClipboardBridge(
    private val context: Context,
    private val onSystemClip: (SystemClipCapture) -> Unit
) {
    private val systemClipboard: ClipboardManager? =
        context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager

    private var listening = false

    private val listener = ClipboardManager.OnPrimaryClipChangedListener {
        captureNow()
    }

    /** Starts observing primary clip changes while the IME is active. */
    fun startListening() {
        if (listening) return
        val manager = systemClipboard ?: return
        manager.addPrimaryClipChangedListener(listener)
        listening = true
    }

    /** Stops observing primary clip changes when the IME finishes or destroys. */
    fun stopListening() {
        if (!listening) return
        val manager = systemClipboard ?: return
        manager.removePrimaryClipChangedListener(listener)
        listening = false
    }

    /** Reads the current system primary clip if allowed and forwards it to [onSystemClip]. */
    fun captureNow() {
        val capture = readPrimaryClip() ?: return
        onSystemClip(capture)
    }

    /** Reads the current system primary clip without mutating state. */
    fun readPrimaryClip(): SystemClipCapture? {
        val manager = systemClipboard ?: return null
        return try {
            if (!manager.hasPrimaryClip()) return null
            val clip = manager.primaryClip ?: return null
            if (clip.itemCount <= 0) return null
            val sensitive = isMarkedSensitive(clip.description)
            val item = clip.getItemAt(0)
            val html = item.htmlText?.takeIf { it.isNotBlank() }
            val plain = item.coerceToText(context)?.toString()
                ?: item.text?.toString()
                ?: return null
            if (plain.isBlank()) return null
            SystemClipCapture(plainText = plain, htmlText = html, isSensitive = sensitive)
        } catch (_: SecurityException) {
            // Background read denied by platform when IME is not the active default IME.
            null
        } catch (_: RuntimeException) {
            null
        }
    }

    /** Copies [plainText] (and optional [htmlText]) to the Android system clipboard (CL06). */
    fun copyToSystemClipboard(label: String, plainText: String, htmlText: String? = null): Boolean {
        val manager = systemClipboard ?: return false
        return try {
            val clip = if (!htmlText.isNullOrBlank()) {
                ClipData.newHtmlText(label, plainText, htmlText)
            } else {
                ClipData.newPlainText(label, plainText)
            }
            manager.setPrimaryClip(clip)
            true
        } catch (_: RuntimeException) {
            false
        }
    }

    private fun isMarkedSensitive(description: ClipDescription?): Boolean {
        if (description == null) return false
        val extras = description.extras ?: return false
        // API 33+ marks sensitive clips with EXTRA_IS_SENSITIVE; older apps used the
        // de-facto "android.content.extra.IS_SENSITIVE" key. Honor both, never capture.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            extras.getBoolean(ClipDescription.EXTRA_IS_SENSITIVE, false)
        ) {
            return true
        }
        return extras.getBoolean("android.content.extra.IS_SENSITIVE", false)
    }
}
