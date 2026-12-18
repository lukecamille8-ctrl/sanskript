package app.sanskript.keyboard.ime

import android.content.res.Configuration
import android.inputmethodservice.InputMethodService
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.KeyEvent
import android.view.View
import android.view.WindowInsetsController
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import app.sanskript.ime.BackPressHierarchy
import app.sanskript.ime.ImeBackLayer
import app.sanskript.ime.EnterActionResolver
import app.sanskript.ime.InputConnectionTarget
import app.sanskript.clipboard.ClipboardStore
import app.sanskript.clipboard.SystemClipboardBridge
import app.sanskript.keyboardlayouts.KeyboardLayout
import app.sanskript.keyboardlayouts.KeyboardLayoutParser
import app.sanskript.keyboardlayouts.LayoutFormatException
import app.sanskript.keyboardview.KeyboardView as RendererKeyboardView
import app.sanskript.theme.ColorUtils
import app.sanskript.theme.ThemeTokens
import java.io.File
import java.io.IOException
import java.util.concurrent.Executors

class SanskriptIME : InputMethodService() {
    private var rendererKeyboardView: RendererKeyboardView? = null
    private var inputView: View? = null
    private var layout: KeyboardLayout? = null
    private val inputViewLocation = IntArray(2)
    private val mainHandler = Handler(Looper.getMainLooper())
    private val layoutLoader = Executors.newSingleThreadExecutor { runnable ->
        Thread(runnable, "SanskriptLayoutLoader").apply { isDaemon = true }
    }
    private var destroyed = false
    private var currentSecureField = false
    private var lastEditorInfo: EditorInfo? = null
    private var inputViewActive = false

    // --- Clipboard (CR-0012, CL01/CL02/CL09): local persistence + system bridge --------
    private val clipboardExecutor = Executors.newSingleThreadExecutor { runnable ->
        Thread(runnable, "SanskriptClipboard").apply { isDaemon = true }
    }
    private val clipboardStore: ClipboardStore by lazy {
        ClipboardStore(File(filesDir, "clipboard"))
    }
    private var clipboardBridge: SystemClipboardBridge? = null
    private val backPressHierarchy by lazy {
        BackPressHierarchy(
            mapOf(
                // CR-0012: overlays dismiss top-down — Backspace editing menu, then the
                // Clipboard panel, then the universal library panel (detail → search →
                // panel) before the keyboard itself hides (docs/12 §9, K07).
                ImeBackLayer.HUB_OR_MODE to {
                    (rendererKeyboardView?.handleBackspaceMenuBack() ?: false) ||
                        (rendererKeyboardView?.handleClipboardBack() ?: false) ||
                        (rendererKeyboardView?.handleLibraryBack() ?: false)
                },
                ImeBackLayer.KEYBOARD to {
                    requestHideSelf(0)
                    true
                }
            )
        )
    }

    override fun onCreate() {
        super.onCreate()
        layoutLoader.execute {
            val parsedLayout = try {
                assets.open("layouts/qwerty.json").bufferedReader().use {
                    KeyboardLayoutParser.parse(it.readText())
                }
            } catch (error: IOException) {
                Log.e(TAG, "Unable to read the bundled QWERTY layout", error)
                return@execute
            } catch (error: LayoutFormatException) {
                Log.e(TAG, "The bundled QWERTY layout is invalid", error)
                return@execute
            }
            mainHandler.post {
                if (destroyed) return@post
                layout = parsedLayout
                if (inputView != null) {
                    val view = createRenderer(parsedLayout)
                    inputView = view
                    setInputView(view)
                    if (inputViewActive) {
                        applyEditorStateToRenderer(view, lastEditorInfo)
                    } else {
                        pushEnterAction(lastEditorInfo)
                    }
                }
            }
        }
    }

    override fun onCreateInputView(): View {
        val view = createRenderer(layout ?: KeyboardLayout.defaultQwerty())
        inputView = view
        return view
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        if (rendererKeyboardView == null) return
        val loadedLayout = layout ?: KeyboardLayout.defaultQwerty()
        val view = createRenderer(loadedLayout)
        inputView = view
        setInputView(view)
        if (inputViewActive) {
            applyEditorStateToRenderer(view, lastEditorInfo)
        } else {
            pushEnterAction(lastEditorInfo)
        }
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean {
        if (keyCode == KeyEvent.KEYCODE_BACK) {
            if (event.action == KeyEvent.ACTION_DOWN && event.repeatCount == 0) {
                backPressHierarchy.handleBack()
            }
            return true
        }
        return super.onKeyDown(keyCode, event)
    }

    override fun onDestroy() {
        destroyed = true
        stopClipboardCapture()
        clipboardExecutor.shutdownNow()
        layoutLoader.shutdownNow()
        super.onDestroy()
    }

    override fun onComputeInsets(outInsets: Insets) {
        super.onComputeInsets(outInsets)
        val renderer = rendererKeyboardView ?: return
        if (renderer.width == 0 || renderer.height == 0) return
        renderer.getLocationInWindow(inputViewLocation)
        val keyboardTop = inputViewLocation[1]
        outInsets.contentTopInsets = keyboardTop
        outInsets.visibleTopInsets = keyboardTop
        outInsets.touchableInsets = Insets.TOUCHABLE_INSETS_REGION
        outInsets.touchableRegion.set(
            inputViewLocation[0],
            inputViewLocation[1],
            inputViewLocation[0] + renderer.width,
            inputViewLocation[1] + renderer.height
        )
    }

    override fun onStartInput(editorInfo: EditorInfo?, restarting: Boolean) {
        super.onStartInput(editorInfo, restarting)
        lastEditorInfo = editorInfo
        pushEnterAction(editorInfo)
    }

    override fun onUpdateSelection(
        oldSelStart: Int,
        oldSelEnd: Int,
        newSelStart: Int,
        newSelEnd: Int,
        candidatesStart: Int,
        candidatesEnd: Int
    ) {
        super.onUpdateSelection(
            oldSelStart,
            oldSelEnd,
            newSelStart,
            newSelEnd,
            candidatesStart,
            candidatesEnd
        )
        rendererKeyboardView?.onExternalCursorMove()
    }

    override fun onStartInputView(editorInfo: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(editorInfo, restarting)
        lastEditorInfo = editorInfo
        inputViewActive = true
        val renderer = rendererKeyboardView ?: return
        applyEditorStateToRenderer(renderer, editorInfo)
    }

    private fun applyEditorStateToRenderer(renderer: RendererKeyboardView, editorInfo: EditorInfo?) {
        // New field: clear leftover shift state, then honor the field's capitalization
        // requirements (shift spec §4) — email, password, and URI fields never auto-cap.
        renderer.shiftState.reset()
        renderer.shiftState.autoCapitalizeEnabled = shouldAutoCapitalizeField(editorInfo)
        // Editing history never crosses fields; secure fields disable it entirely
        // (owner spec §5: history never restores unrelated text; K10 no key logging).
        currentSecureField = isSecureEditorField(editorInfo)
        renderer.onEditorFieldChanged(currentSecureField)
        // Clipboard privacy gate (CL09/K10): secure fields never capture or display.
        renderer.clipboardManager.captureEnabled = !currentSecureField
        renderer.setClipboardPrivacy(currentSecureField)
        startClipboardCapture(renderer)
        pushEnterAction(editorInfo)
        // Spacebar language indicator (CR-0004): the actual languages of the active
        // stack. The bundled default layout types English; multilingual layouts append
        // their codes ("FR • EN") when language switching lands (Stage 8).
        renderer.spacebarLabel = "EN"
    }

    override fun onFinishInputView(finishingInput: Boolean) {
        super.onFinishInputView(finishingInput)
        inputViewActive = false
        stopClipboardCapture()
    }

    override fun onFinishInput() {
        super.onFinishInput()
        inputViewActive = false
        stopClipboardCapture()
    }

    /**
     * Starts system-clipboard observation while the IME is active and reads the current
     * primary clip once on open (docs/05 §CL: background reads are restricted to the
     * default IME, so capture only runs while this IME lives; missed clips while the
     * process was killed are a documented platform limitation).
     */
    private fun startClipboardCapture(renderer: RendererKeyboardView) {
        val bridge = ensureClipboardBridge(renderer)
        renderer.clipboardManager.pruneExpired()
        if (!currentSecureField) {
            bridge.startListening()
            bridge.captureNow()
        }
        renderer.refreshClipboardPanel()
    }

    private fun stopClipboardCapture() {
        clipboardBridge?.stopListening()
        persistClipboard()
    }

    private fun ensureClipboardBridge(renderer: RendererKeyboardView): SystemClipboardBridge {
        clipboardBridge?.let { return it }
        val bridge = SystemClipboardBridge(this) { capture ->
            mainHandler.post {
                if (destroyed) return@post
                val view = rendererKeyboardView ?: return@post
                val saved = view.clipboardManager.addClip(
                    text = capture.plainText,
                    htmlText = capture.htmlText,
                    extraIsSensitive = capture.isSensitive,
                    isSecureField = currentSecureField
                )
                if (saved != null) {
                    view.refreshClipboardPanel()
                    persistClipboard()
                }
            }
        }
        clipboardBridge = bridge
        renderer.attachClipboardBridge(bridge)
        return bridge
    }

    /** Persists the clipboard snapshot off the main thread (atomic, checksummed). */
    private fun persistClipboard() {
        val view = rendererKeyboardView ?: return
        val snapshot = view.clipboardManager.exportSnapshot()
        val timestamp = view.clipboardManager.lastKnownTimestampMs()
        clipboardExecutor.execute {
            try {
                clipboardStore.save(snapshot, timestamp)
            } catch (error: Exception) {
                // The encoder validates sizes (IllegalArgumentException) alongside I/O
                // failures; log is content-free (ER03 / NoContentInLogs lint rule).
                Log.e(TAG, "Unable to persist local history store: ${error.javaClass.simpleName}")
            }
        }
    }

    /** Loads the persisted clipboard history into the renderer (off the main thread). */
    private fun restoreClipboard(renderer: RendererKeyboardView) {
        clipboardExecutor.execute {
            val snapshot = try {
                clipboardStore.load()
            } catch (error: RuntimeException) {
                // Content-free log only (ER03 / NoContentInLogs lint rule).
                Log.e(TAG, "Unable to read local history store: ${error.javaClass.simpleName}")
                return@execute
            }
            mainHandler.post {
                if (destroyed) return@post
                renderer.clipboardManager.restoreSnapshot(
                    snapshot.entries,
                    snapshot.lastKnownTimestampMs
                )
                renderer.refreshClipboardPanel()
            }
        }
    }

    /**
     * Resolves the editor's Enter action (owner brief §4.5) and pushes it to the
     * renderer so the key's icon and behavior follow the focused field
     * (`IME_ACTION_SEND` → Send, …; multiline/newline fields keep the return mark).
     */
    private fun pushEnterAction(editorInfo: EditorInfo?) {
        val renderer = rendererKeyboardView ?: return
        val action = EnterActionResolver.resolve(
            inputType = editorInfo?.inputType ?: EditorInfo.TYPE_NULL,
            imeOptions = editorInfo?.imeOptions ?: EditorInfo.IME_ACTION_UNSPECIFIED
        )
        renderer.setEnterAction(action)
    }

    private fun shouldAutoCapitalizeField(info: EditorInfo?): Boolean {
        if (info == null) return true
        if (info.inputType == EditorInfo.TYPE_NULL) return false
        val inputClass = info.inputType and EditorInfo.TYPE_MASK_CLASS
        val variation = info.inputType and EditorInfo.TYPE_MASK_VARIATION
        if (inputClass != EditorInfo.TYPE_CLASS_TEXT) return true
        return when (variation) {
            EditorInfo.TYPE_TEXT_VARIATION_EMAIL_ADDRESS,
            EditorInfo.TYPE_TEXT_VARIATION_WEB_EMAIL_ADDRESS,
            EditorInfo.TYPE_TEXT_VARIATION_PASSWORD,
            EditorInfo.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD,
            EditorInfo.TYPE_TEXT_VARIATION_WEB_PASSWORD,
            EditorInfo.TYPE_TEXT_VARIATION_URI -> false
            else -> true
        }
    }

    /**
     * True for password-style editors (text or numeric). Editing history and clipboard
     * capture are disabled for these fields (K10 secure-field restricted mode).
     */
    private fun isSecureEditorField(info: EditorInfo?): Boolean {
        if (info == null) return false
        if (info.inputType == EditorInfo.TYPE_NULL) return false
        val inputClass = info.inputType and EditorInfo.TYPE_MASK_CLASS
        val variation = info.inputType and EditorInfo.TYPE_MASK_VARIATION
        if (inputClass == EditorInfo.TYPE_CLASS_NUMBER &&
            variation == EditorInfo.TYPE_NUMBER_VARIATION_PASSWORD
        ) {
            return true
        }
        if (inputClass != EditorInfo.TYPE_CLASS_TEXT) return false
        return when (variation) {
            EditorInfo.TYPE_TEXT_VARIATION_PASSWORD,
            EditorInfo.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD,
            EditorInfo.TYPE_TEXT_VARIATION_WEB_PASSWORD -> true
            else -> false
        }
    }

    private fun createRenderer(layout: KeyboardLayout): RendererKeyboardView {
        val target = InputConnectionTarget(
            inputConnection = { currentInputConnection }
        )
        val tokens = ThemeTokens.paper()
        applyNavigationBarColor(tokens)
        return RendererKeyboardView(
            this,
            tokens,
            layout,
            target,
            onShowImePicker = {
                getSystemService(InputMethodManager::class.java).showInputMethodPicker()
            },
            onDismissKeyboard = { requestHideSelf(0) }
        )
            .also { renderer ->
                rendererKeyboardView = renderer
                // Clipboard (CR-0012): restore persisted history, attach the system
                // bridge, and persist after every panel mutation.
                renderer.onClipboardChanged = { persistClipboard() }
                ensureClipboardBridge(renderer)
                restoreClipboard(renderer)
            }
    }

    private fun applyNavigationBarColor(tokens: ThemeTokens) {
        val inputWindow = getWindow().window ?: return
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.VANILLA_ICE_CREAM) {
            @Suppress("DEPRECATION")
            run {
                inputWindow.navigationBarColor = ColorUtils.toArgbInt(tokens.colors.keyboardBackground)
            }
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            inputWindow.isNavigationBarContrastEnforced = false
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val isLightBg = ColorUtils.calculateLuminance(tokens.colors.keyboardBackground) > 0.5
            inputWindow.insetsController?.setSystemBarsAppearance(
                if (isLightBg) WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS else 0,
                WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS
            )
        }
    }

    private companion object {
        const val TAG = "SanskriptIME"
    }
}