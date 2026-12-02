package com.example.ime

import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.inputmethodservice.InputMethodService
import android.os.Build
import android.os.Bundle
import android.util.Size
import android.view.KeyEvent
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InlineSuggestionsRequest
import android.view.inputmethod.InlineSuggestionsResponse
import android.widget.inline.InlinePresentationSpec
import androidx.annotation.RequiresApi
import androidx.autofill.inline.UiVersions
import androidx.autofill.inline.common.TextViewStyle
import androidx.autofill.inline.common.ViewStyle
import androidx.autofill.inline.v1.InlineSuggestionUi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.example.MainActivity
import com.example.data.UserPreferencesRepository
import com.example.keyboard.GlassKeyboardController
import com.example.keyboard.GlassKeyboardView
import com.example.keyboard.KeyboardInputTarget
import com.example.model.KeyboardConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

class GlassKeyboardService :
    InputMethodService(),
    LifecycleOwner,
    ViewModelStoreOwner,
    SavedStateRegistryOwner {

    private val lifecycleRegistry = LifecycleRegistry(this)
    private val savedStateRegistryController = SavedStateRegistryController.create(this)
    private val serviceViewModelStore = ViewModelStore()
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private lateinit var prefsRepo: UserPreferencesRepository
    private val configState = MutableStateFlow(KeyboardConfig())

    private lateinit var controller: GlassKeyboardController

    override val lifecycle: Lifecycle
        get() = lifecycleRegistry

    override val viewModelStore: ViewModelStore
        get() = serviceViewModelStore

    override val savedStateRegistry: SavedStateRegistry
        get() = savedStateRegistryController.savedStateRegistry

    override fun onCreate() {
        super.onCreate()
        savedStateRegistryController.performRestore(null)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)

        prefsRepo = UserPreferencesRepository(applicationContext)
        controller = GlassKeyboardController(
            inputTarget = ImeInputTarget(),
            onSelectLanguage = { langCode ->
                serviceScope.launch {
                    prefsRepo.setActiveLanguage(langCode)
                }
            },
            onUpdateTranslatePair = { src, dst ->
                serviceScope.launch {
                    prefsRepo.setTranslateLanguages(src, dst)
                }
            }
        )

        serviceScope.launch {
            prefsRepo.configFlow.collect { latest ->
                configState.value = latest
                configureImeWindow(latest)
            }
        }
    }

    override fun onEvaluateFullscreenMode(): Boolean = false

    override fun onCreateInputView(): View {
        attachTreeOwnersToImeWindow()
        configureImeWindow(configState.value)

        val composeView = ComposeView(this).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setViewTreeLifecycleOwner(this@GlassKeyboardService)
            setViewTreeViewModelStoreOwner(this@GlassKeyboardService)
            setViewTreeSavedStateRegistryOwner(this@GlassKeyboardService)
            setContent {
                val config by configState.collectAsState()
                val safeImeInsets = WindowInsets.navigationBars.union(
                    WindowInsets.displayCutout.only(
                        WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom
                    )
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(safeImeInsets)
                ) {
                    GlassKeyboardView(
                        config = config,
                        controller = controller,
                        isSystemIme = true
                    )
                }
            }
        }
        return composeView
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        attachTreeOwnersToImeWindow()
        configureImeWindow(configState.value)
        controller.onStartInput(info, configState.value)
    }

    override fun onWindowShown() {
        super.onWindowShown()
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_START)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)
    }

    override fun onWindowHidden() {
        super.onWindowHidden()
        controller.clearInlineAutofillViews()
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_PAUSE)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_STOP)
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (keyCode == KeyEvent.KEYCODE_BACK && isInputViewShown && controller.handleBackPress()) {
            return true
        }
        return super.onKeyDown(keyCode, event)
    }

    @RequiresApi(Build.VERSION_CODES.R)
    override fun onCreateInlineSuggestionsRequest(uiExtras: Bundle): InlineSuggestionsRequest {
        val density = resources.displayMetrics.density
        val minSize = Size((72f * density).toInt(), (34f * density).toInt())
        val maxSize = Size((220f * density).toInt(), (40f * density).toInt())

        val theme = configState.value.resolvedTheme()
        val textColor = theme.keyTextColor.toArgb()
        val chipBgColor = theme.keySurface.copy(alpha = if (theme.isDark) 0.22f else 0.96f).toArgb()

        val style = InlineSuggestionUi.newStyleBuilder()
            .setChipStyle(
                ViewStyle.Builder()
                    .setBackgroundColor(chipBgColor)
                    .setPadding(
                        (12f * density).toInt(),
                        (4f * density).toInt(),
                        (12f * density).toInt(),
                        (4f * density).toInt()
                    )
                    .build()
            )
            .setTitleStyle(
                TextViewStyle.Builder()
                    .setTextColor(textColor)
                    .setTextSize(13f)
                    .build()
            )
            .setSubtitleStyle(
                TextViewStyle.Builder()
                    .setTextColor(theme.secondaryTextColor.toArgb())
                    .setTextSize(11f)
                    .build()
            )
            .build()

        val stylesBundle = UiVersions.newStylesBuilder()
            .addStyle(style)
            .build()

        val spec = InlinePresentationSpec.Builder(minSize, maxSize)
            .setStyle(stylesBundle)
            .build()

        return InlineSuggestionsRequest.Builder(listOf(spec))
            .setMaxSuggestionCount(4)
            .build()
    }

    @RequiresApi(Build.VERSION_CODES.R)
    override fun onInlineSuggestionsResponse(response: InlineSuggestionsResponse): Boolean {
        val suggestions = response.inlineSuggestions
        if (suggestions.isEmpty()) {
            controller.clearInlineAutofillViews()
            return false
        }
        val density = resources.displayMetrics.density
        val targetSize = Size((170f * density).toInt(), (34f * density).toInt())
        val executor = ContextCompat.getMainExecutor(this)
        val inflated = mutableListOf<View>()
        val total = suggestions.size
        var completed = 0

        suggestions.forEach { suggestion ->
            runCatching {
                suggestion.inflate(this, targetSize, executor) { inlineView ->
                    if (inlineView != null) {
                        inflated.add(inlineView)
                    }
                    completed++
                    if (completed >= total) {
                        controller.updateInlineAutofillViews(inflated.toList())
                    }
                }
            }.onFailure {
                completed++
                if (completed >= total) {
                    controller.updateInlineAutofillViews(inflated.toList())
                }
            }
        }
        return true
    }

    override fun onDestroy() {
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
        serviceViewModelStore.clear()
        serviceScope.cancel()
        super.onDestroy()
    }

    private fun attachTreeOwnersToImeWindow() {
        val decor = window?.window?.decorView ?: return
        decor.setViewTreeLifecycleOwner(this)
        decor.setViewTreeViewModelStoreOwner(this)
        decor.setViewTreeSavedStateRegistryOwner(this)
        window?.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
    }

    private fun configureImeWindow(config: KeyboardConfig) {
        val imeWindow = window?.window ?: return
        imeWindow.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        val theme = config.resolvedTheme()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            WindowCompat.setDecorFitsSystemWindows(imeWindow, false)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            imeWindow.isNavigationBarContrastEnforced = false
        }
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.VANILLA_ICE_CREAM) {
            @Suppress("DEPRECATION")
            imeWindow.navigationBarColor = Color.TRANSPARENT
        }
        WindowCompat.getInsetsController(imeWindow, imeWindow.decorView).isAppearanceLightNavigationBars =
            !theme.isDark

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            runCatching {
                imeWindow.addFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND)
                val params = imeWindow.attributes
                val blurRadius = ((1f - config.glassOpacity) * 90f).toInt().coerceIn(18, 64)
                params.blurBehindRadius = blurRadius
                imeWindow.attributes = params
            }
        }
    }

    private inner class ImeInputTarget : KeyboardInputTarget {

        override fun commitText(text: String) {
            currentInputConnection?.commitText(text, 1)
        }

        override fun deleteBeforeCursor(count: Int) {
            val ic = currentInputConnection ?: return
            val selected = ic.getSelectedText(0)
            if (!selected.isNullOrEmpty()) {
                ic.commitText("", 1)
            } else {
                ic.deleteSurroundingText(count, 0)
            }
        }

        override fun getTextBeforeCursor(length: Int): String {
            return currentInputConnection?.getTextBeforeCursor(length, 0)?.toString().orEmpty()
        }

        override fun performEditorActionOrNewline() {
            val ic = currentInputConnection ?: return
            val editorInfo = currentInputEditorInfo
            val action = (editorInfo?.imeOptions ?: 0) and EditorInfo.IME_MASK_ACTION
            val noEnterAction = ((editorInfo?.imeOptions ?: 0) and EditorInfo.IME_FLAG_NO_ENTER_ACTION) != 0

            if (!noEnterAction &&
                action != EditorInfo.IME_ACTION_NONE &&
                action != EditorInfo.IME_ACTION_UNSPECIFIED
            ) {
                ic.performEditorAction(action)
            } else {
                ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER))
                ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER))
            }
        }

        override fun switchToNextSystemIme() {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                switchToNextInputMethod(false)
            } else {
                @Suppress("DEPRECATION")
                switchToNextInputMethod(false)
            }
        }

        override fun openAppSettings() {
            val intent = Intent(this@GlassKeyboardService, MainActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            }
            startActivity(intent)
        }

        override fun hideKeyboard() {
            requestHideSelf(0)
        }
    }
}
