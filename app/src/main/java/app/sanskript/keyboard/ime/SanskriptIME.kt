package app.sanskript.keyboard.ime

import android.content.res.Configuration
import android.inputmethodservice.InputMethodService
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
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
    private var legacyKeyboardView: KeyboardView? = null
    private var rendererKeyboardView: RendererKeyboardView? = null
    private var inputView: View? = null
    private var layout: KeyboardLayout? = null
    private val inputViewLocation = IntArray(2)
    private val mainHandler = Handler(Looper.getMainLooper())
    private val layoutLoader = Executors.newSingleThreadExecutor { runnable ->
        Thread(runnable, "SanskriptLayoutLoader").apply { isDaemon = true }
    }
    private var destroyed = false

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
        val view = layout?.let(::createRenderer) ?: createLegacyView()
        inputView = view
        return view
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        val loadedLayout = layout ?: return
        if (rendererKeyboardView == null) return
        val view = createRenderer(loadedLayout)
        inputView = view
        setInputView(view)
    }

    override fun onDestroy() {
        destroyed = true
        layoutLoader.shutdownNow()
        super.onDestroy()
    }

    override fun onComputeInsets(outInsets: Insets) {
        super.onComputeInsets(outInsets)
        val renderer = rendererKeyboardView
        if (renderer != null && renderer.width > 0 && renderer.height > 0) {
            renderer.getLocationInWindow(inputViewLocation)
            val keyboardTop = inputViewLocation[1] + renderer.keyboardRowsTopInsetPx
            outInsets.contentTopInsets = keyboardTop
            outInsets.visibleTopInsets = keyboardTop
            outInsets.touchableInsets = Insets.TOUCHABLE_INSETS_REGION
            outInsets.touchableRegion.set(
                inputViewLocation[0],
                inputViewLocation[1],
                inputViewLocation[0] + renderer.width,
                inputViewLocation[1] + renderer.height
            )
            return
        }

        val spikeView = legacyKeyboardView ?: return
        if (spikeView.width == 0 || spikeView.height == 0) return
        spikeView.getLocationInWindow(inputViewLocation)
        val keyboardTop = inputViewLocation[1] + spikeView.keyboardTopInset
        outInsets.contentTopInsets = keyboardTop
        outInsets.visibleTopInsets = keyboardTop
        outInsets.touchableInsets = Insets.TOUCHABLE_INSETS_REGION
        spikeView.fillTouchableRegion(
            outInsets.touchableRegion,
            inputViewLocation[0],
            inputViewLocation[1]
        )
    }

    private fun createLegacyView(): View {
        val tokens = ThemeTokens.paper()
        applyNavigationBarColor(tokens)
        return KeyboardView(this, tokens) { action ->
            when (action) {
                KeyboardKeyAction.BACKSPACE -> currentInputConnection?.deleteSurroundingText(1, 0)
                KeyboardKeyAction.SPACE -> currentInputConnection?.commitText(" ", 1)
                KeyboardKeyAction.ENTER -> sendDefaultEditorAction(true)
                is KeyboardKeyAction.Character -> currentInputConnection?.commitText(action.value, 1)
            }
        }.also { legacyKeyboardView = it }
    }

    private fun createRenderer(layout: KeyboardLayout): RendererKeyboardView {
        val target = InputConnectionTarget(
            inputConnection = { currentInputConnection },
            enterAction = {
                val action = (currentInputEditorInfo?.imeOptions ?: EditorInfo.IME_ACTION_NONE) and
                    EditorInfo.IME_MASK_ACTION
                if (action != EditorInfo.IME_ACTION_NONE && action != EditorInfo.IME_ACTION_UNSPECIFIED) {
                    sendDefaultEditorAction(true)
                } else {
                    currentInputConnection?.commitText("\n", 1) ?: false
                }
            }
        )
        legacyKeyboardView = null
        val tokens = ThemeTokens.paper()
        applyNavigationBarColor(tokens)
        return RendererKeyboardView(
            this,
            tokens,
            layout,
            target,
            onShowImePicker = {
                getSystemService(InputMethodManager::class.java).showInputMethodPicker()
            }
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
    }

    private companion object {
        const val TAG = "SanskriptIME"
    }
}