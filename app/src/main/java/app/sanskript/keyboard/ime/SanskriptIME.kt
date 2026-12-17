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
import app.sanskript.keyboardlayouts.KeyboardLayout
import app.sanskript.keyboardlayouts.KeyboardLayoutParser
import app.sanskript.keyboardlayouts.LayoutFormatException
import app.sanskript.keyboardview.KeyboardView as RendererKeyboardView
import app.sanskript.theme.ColorUtils
import app.sanskript.theme.ThemeTokens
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
    private val backPressHierarchy by lazy {
        BackPressHierarchy(
            mapOf(
                // CR-0012: the Backspace editing menu dismisses first, then the universal
                // library panel closes (detail → search → panel) before the keyboard
                // itself hides (docs/12 §9, K07).
                ImeBackLayer.HUB_OR_MODE to {
                    (rendererKeyboardView?.handleBackspaceMenuBack() ?: false) ||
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
        pushEnterAction(editorInfo)
    }

    override fun onStartInputView(editorInfo: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(editorInfo, restarting)
        val renderer = rendererKeyboardView ?: return
        // New field: clear leftover shift state, then honor the field's capitalization
        // requirements (shift spec §4) — email, password, and URI fields never auto-cap.
        renderer.shiftState.reset()
        renderer.shiftState.autoCapitalizeEnabled = shouldAutoCapitalizeField(editorInfo)
        // Editing history never crosses fields; secure fields disable it entirely
        // (owner spec §5: history never restores unrelated text; K10 no key logging).
        renderer.onEditorFieldChanged(isSecureEditorField(editorInfo))
        pushEnterAction(editorInfo)
        // Spacebar language indicator (CR-0004): the actual languages of the active
        // stack. The bundled default layout types English; multilingual layouts append
        // their codes ("FR • EN") when language switching lands (Stage 8).
        renderer.spacebarLabel = "EN"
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
            .also { rendererKeyboardView = it }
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