package com.example.keyboard

import android.view.View
import android.view.inputmethod.EditorInfo
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import com.example.data.GoogleTranslateEngine
import com.example.data.LanguageRegistry
import com.example.data.TextCompositionEngine
import com.example.data.TranslationResult
import com.example.model.KeyActionType
import com.example.model.KeyDef
import com.example.model.KeyboardConfig
import com.example.model.KeyboardLanguage
import com.example.model.KeyboardLayer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class ShiftMode {
    OFF,
    ONCE,
    CAPS_LOCK
}

interface KeyboardInputTarget {
    fun commitText(text: String)
    fun deleteBeforeCursor(count: Int)
    fun getTextBeforeCursor(length: Int): String
    fun performEditorActionOrNewline()
    fun switchToNextSystemIme()
    fun openAppSettings()
    fun hideKeyboard()
}

class GlassKeyboardController(
    private val inputTarget: KeyboardInputTarget,
    private val onSelectLanguage: (String) -> Unit,
    private val onUpdateTranslatePair: (String, String) -> Unit = { _, _ -> }
) {
    private val controllerScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var translateJob: Job? = null

    var currentLayer by mutableStateOf(KeyboardLayer.ALPHA)
        private set

    var isTranslateBarOpen by mutableStateOf(false)
        private set

    var translateDraftText by mutableStateOf("")
        private set

    var translatedText by mutableStateOf("")
        private set

    var isTranslating by mutableStateOf(false)
        private set

    var translateError by mutableStateOf<String?>(null)
        private set

    var shiftMode by mutableStateOf(ShiftMode.OFF)
        private set

    var selectedEmojiGroupIndex by mutableIntStateOf(0)
        private set

    var currentWordBuffer by mutableStateOf("")
        private set

    var activeAltPopupKey by mutableStateOf<KeyDef?>(null)
        private set

    var imeActionLabel by mutableStateOf("↵")
        private set

    var inlineAutofillViews by mutableStateOf<List<View>>(emptyList())
        private set

    private var rainbowColorIndex by mutableIntStateOf(0)
    private var lastShiftTapMs by mutableLongStateOf(0L)
    private var lastSpaceTapMs by mutableLongStateOf(0L)

    private val rainbowColors = listOf(
        Color(0xFFFF4D6D),
        Color(0xFFFF9E00),
        Color(0xFFFACC15),
        Color(0xFF10B981),
        Color(0xFF38BDF8),
        Color(0xFF818CF8),
        Color(0xFFE879F9)
    )

    fun nextRainbowColor(): Color {
        val color = rainbowColors[rainbowColorIndex % rainbowColors.size]
        rainbowColorIndex = (rainbowColorIndex + 1) % rainbowColors.size
        return color
    }

    fun onStartInput(editorInfo: EditorInfo?, config: KeyboardConfig) {
        currentWordBuffer = ""
        activeAltPopupKey = null
        inlineAutofillViews = emptyList()
        val inputClass = (editorInfo?.inputType ?: 0) and EditorInfo.TYPE_MASK_CLASS
        currentLayer = if (
            inputClass == EditorInfo.TYPE_CLASS_NUMBER ||
            inputClass == EditorInfo.TYPE_CLASS_PHONE ||
            inputClass == EditorInfo.TYPE_CLASS_DATETIME
        ) {
            KeyboardLayer.SYMBOLS_1
        } else {
            KeyboardLayer.ALPHA
        }

        val action = (editorInfo?.imeOptions ?: 0) and EditorInfo.IME_MASK_ACTION
        imeActionLabel = when (action) {
            EditorInfo.IME_ACTION_SEARCH -> "بحث"
            EditorInfo.IME_ACTION_SEND -> "إرسال"
            EditorInfo.IME_ACTION_GO -> "انتقال"
            EditorInfo.IME_ACTION_NEXT -> "التالي"
            EditorInfo.IME_ACTION_DONE -> "تم"
            else -> "↵"
        }

        val lang = LanguageRegistry.getByCode(config.activeLanguageCode)
        shiftMode = if (config.autoCapitalize && lang.hasShift && !lang.isRtl && currentLayer == KeyboardLayer.ALPHA) {
            val before = getActiveBeforeCursor(3)
            if (before.isEmpty() || before.endsWith(". ") || before.endsWith("\n")) {
                ShiftMode.ONCE
            } else {
                ShiftMode.OFF
            }
        } else {
            ShiftMode.OFF
        }
    }

    fun toggleTranslateBar(config: KeyboardConfig) {
        isTranslateBarOpen = !isTranslateBarOpen
        if (isTranslateBarOpen) {
            if (currentLayer == KeyboardLayer.EMOJI ||
                currentLayer == KeyboardLayer.LANGUAGE_PICKER ||
                currentLayer == KeyboardLayer.SNIPPETS
            ) {
                currentLayer = KeyboardLayer.ALPHA
            }
            if (translateDraftText.isNotBlank()) {
                scheduleTranslation(config)
            }
        } else {
            translateJob?.cancel()
            isTranslating = false
            translateError = null
        }
    }

    fun cycleTranslateSource(config: KeyboardConfig) {
        val next = GoogleTranslateEngine.nextOption(config.translateSourceCode, config.translateTargetCode)
        onUpdateTranslatePair(next.code, config.translateTargetCode)
        scheduleTranslation(config.copy(translateSourceCode = next.code))
    }

    fun cycleTranslateTarget(config: KeyboardConfig) {
        val next = GoogleTranslateEngine.nextOption(config.translateTargetCode, config.translateSourceCode)
        onUpdateTranslatePair(config.translateSourceCode, next.code)
        scheduleTranslation(config.copy(translateTargetCode = next.code))
    }

    fun swapTranslateLanguages(config: KeyboardConfig) {
        val newSrc = config.translateTargetCode
        val newDst = config.translateSourceCode
        onUpdateTranslatePair(newSrc, newDst)
        if (translatedText.isNotBlank()) {
            translateDraftText = translatedText
        }
        scheduleTranslation(config.copy(translateSourceCode = newSrc, translateTargetCode = newDst))
    }

    fun clearTranslateDraft() {
        translateJob?.cancel()
        translateDraftText = ""
        translatedText = ""
        isTranslating = false
        translateError = null
        currentWordBuffer = ""
    }

    fun insertTranslatedText() {
        val toInsert = translatedText.ifBlank { translateDraftText }
        if (toInsert.isNotBlank()) {
            inputTarget.commitText(toInsert)
            clearTranslateDraft()
            isTranslateBarOpen = false
        }
    }

    fun selectLayer(layer: KeyboardLayer) {
        activeAltPopupKey = null
        currentLayer = if (currentLayer == layer && layer != KeyboardLayer.ALPHA) {
            KeyboardLayer.ALPHA
        } else {
            layer
        }
    }

    fun selectEmojiGroup(index: Int) {
        selectedEmojiGroupIndex = index
    }

    fun openAltPopup(key: KeyDef) {
        if (key.longPressAlts.isNotEmpty()) {
            activeAltPopupKey = key
        }
    }

    fun dismissAltPopup() {
        activeAltPopupKey = null
    }

    fun commitAlternateChar(charText: String, config: KeyboardConfig) {
        activeAltPopupKey = null
        val lang = LanguageRegistry.getByCode(config.activeLanguageCode)
        commitRegularChar(charText, lang, config)
    }

    fun onKeyPress(key: KeyDef, config: KeyboardConfig) {
        activeAltPopupKey = null
        val lang = LanguageRegistry.getByCode(config.activeLanguageCode)

        when (key.actionType) {
            KeyActionType.CHAR -> {
                val out = if (shiftMode != ShiftMode.OFF) key.shiftOutput else key.output
                commitRegularChar(out, lang, config)
            }
            KeyActionType.SHIFT -> handleShiftTap()
            KeyActionType.BACKSPACE -> handleBackspace(lang, config)
            KeyActionType.SYMBOLS -> {
                currentWordBuffer = ""
                currentLayer = when (currentLayer) {
                    KeyboardLayer.ALPHA -> KeyboardLayer.SYMBOLS_1
                    KeyboardLayer.SYMBOLS_1 -> if (key.label == "=\\<") KeyboardLayer.SYMBOLS_2 else KeyboardLayer.ALPHA
                    KeyboardLayer.SYMBOLS_2 -> KeyboardLayer.SYMBOLS_1
                    else -> KeyboardLayer.SYMBOLS_1
                }
            }
            KeyActionType.GLOBE -> {
                val next = LanguageRegistry.nextLanguage(config.activeLanguageCode, config.enabledLanguageCodes)
                currentWordBuffer = ""
                shiftMode = ShiftMode.OFF
                onSelectLanguage(next.code)
            }
            KeyActionType.SPACE -> handleSpaceTap(lang, config)
            KeyActionType.ENTER -> {
                if (isTranslateBarOpen) {
                    if (translatedText.isNotBlank()) {
                        insertTranslatedText()
                    } else {
                        scheduleTranslation(config, immediate = true)
                    }
                } else if (lang.usesPinyinComposer && currentWordBuffer.isNotEmpty()) {
                    commitToActiveTarget(currentWordBuffer, config)
                    currentWordBuffer = ""
                } else {
                    currentWordBuffer = ""
                    inputTarget.performEditorActionOrNewline()
                }
            }
            KeyActionType.EMOJI -> selectLayer(KeyboardLayer.EMOJI)
        }
    }

    fun onSwipeSpacebar(toNext: Boolean, config: KeyboardConfig) {
        val next = if (toNext) {
            LanguageRegistry.nextLanguage(config.activeLanguageCode, config.enabledLanguageCodes)
        } else {
            LanguageRegistry.previousLanguage(config.activeLanguageCode, config.enabledLanguageCodes)
        }
        currentWordBuffer = ""
        shiftMode = ShiftMode.OFF
        onSelectLanguage(next.code)
    }

    fun commitEmoji(emoji: String, config: KeyboardConfig = KeyboardConfig()) {
        currentWordBuffer = ""
        commitToActiveTarget(emoji, config)
    }

    fun commitSnippet(snippet: String, config: KeyboardConfig = KeyboardConfig()) {
        currentWordBuffer = ""
        commitToActiveTarget(snippet, config)
        currentLayer = KeyboardLayer.ALPHA
    }

    fun commitSuggestion(suggestion: String, lang: KeyboardLanguage, config: KeyboardConfig = KeyboardConfig()) {
        if (lang.usesPinyinComposer) {
            if (currentWordBuffer.isNotEmpty()) {
                deleteFromActiveTarget(currentWordBuffer.length, config)
                currentWordBuffer = ""
            }
            commitToActiveTarget(suggestion, config)
        } else {
            if (currentWordBuffer.isNotEmpty()) {
                deleteFromActiveTarget(currentWordBuffer.length, config)
            }
            commitToActiveTarget("$suggestion ", config)
            currentWordBuffer = ""
        }
    }

    fun switchLanguageExplicit(code: String) {
        currentWordBuffer = ""
        shiftMode = ShiftMode.OFF
        currentLayer = KeyboardLayer.ALPHA
        onSelectLanguage(code)
    }

    fun switchToSystemIme() {
        inputTarget.switchToNextSystemIme()
    }

    fun openAppSettings() {
        inputTarget.openAppSettings()
    }

    fun hideKeyboard() {
        inputTarget.hideKeyboard()
    }

    fun getSuggestions(config: KeyboardConfig): List<String> {
        val lang = LanguageRegistry.getByCode(config.activeLanguageCode)
        return TextCompositionEngine.getWordSuggestions(lang, currentWordBuffer)
    }

    fun updateInlineAutofillViews(views: List<View>) {
        inlineAutofillViews = views
    }

    fun clearInlineAutofillViews() {
        inlineAutofillViews = emptyList()
    }

    fun handleBackPress(): Boolean {
        if (activeAltPopupKey != null) {
            activeAltPopupKey = null
            return true
        }
        if (isTranslateBarOpen) {
            translateJob?.cancel()
            isTranslating = false
            translateError = null
            isTranslateBarOpen = false
            return true
        }
        if (currentLayer != KeyboardLayer.ALPHA) {
            currentLayer = KeyboardLayer.ALPHA
            return true
        }
        return false
    }

    private fun commitToActiveTarget(text: String, config: KeyboardConfig) {
        if (isTranslateBarOpen) {
            translateDraftText += text
            scheduleTranslation(config)
        } else {
            inputTarget.commitText(text)
        }
    }

    private fun deleteFromActiveTarget(count: Int, config: KeyboardConfig) {
        if (isTranslateBarOpen) {
            if (translateDraftText.isNotEmpty()) {
                translateDraftText = translateDraftText.dropLast(count.coerceAtMost(translateDraftText.length))
                if (translateDraftText.isBlank()) {
                    translatedText = ""
                    translateError = null
                    isTranslating = false
                } else {
                    scheduleTranslation(config)
                }
            }
        } else {
            inputTarget.deleteBeforeCursor(count)
        }
    }

    private fun getActiveBeforeCursor(length: Int): String {
        return if (isTranslateBarOpen) {
            translateDraftText.takeLast(length)
        } else {
            inputTarget.getTextBeforeCursor(length)
        }
    }

    private fun scheduleTranslation(config: KeyboardConfig, immediate: Boolean = false) {
        translateJob?.cancel()
        val draft = translateDraftText.trim()
        if (draft.isEmpty()) {
            translatedText = ""
            isTranslating = false
            translateError = null
            return
        }
        translateJob = controllerScope.launch {
            if (!immediate) delay(360L)
            isTranslating = true
            translateError = null
            when (val res = GoogleTranslateEngine.translateText(
                text = draft,
                sourceCode = config.translateSourceCode,
                targetCode = config.translateTargetCode
            )) {
                is TranslationResult.Success -> {
                    translatedText = res.translatedText
                    translateError = null
                }
                is TranslationResult.Error -> {
                    translateError = res.messageAr
                }
            }
            isTranslating = false
        }
    }

    private fun commitRegularChar(out: String, lang: KeyboardLanguage, config: KeyboardConfig) {
        if (lang.usesHangulComposer && out.length == 1) {
            val prev = getActiveBeforeCursor(1).firstOrNull()
            val step = TextCompositionEngine.processHangulInput(prev, out[0])
            if (step.deleteBeforeCursor > 0) {
                deleteFromActiveTarget(step.deleteBeforeCursor, config)
            }
            commitToActiveTarget(step.commitText, config)
        } else {
            commitToActiveTarget(out, config)
        }

        if (out.length == 1 && (out[0].isLetterOrDigit() || out == "'")) {
            currentWordBuffer += out
        } else {
            currentWordBuffer = ""
        }

        if (shiftMode == ShiftMode.ONCE) {
            shiftMode = ShiftMode.OFF
        }
        if (lang.usesPinyinComposer && currentWordBuffer.length > 10) {
            currentWordBuffer = currentWordBuffer.takeLast(10)
        }
        if (!config.autoCapitalize && shiftMode == ShiftMode.ONCE) {
            shiftMode = ShiftMode.OFF
        }
    }

    private fun handleShiftTap() {
        val now = System.currentTimeMillis()
        shiftMode = when (shiftMode) {
            ShiftMode.OFF -> ShiftMode.ONCE
            ShiftMode.ONCE -> if (now - lastShiftTapMs < 400L) ShiftMode.CAPS_LOCK else ShiftMode.OFF
            ShiftMode.CAPS_LOCK -> ShiftMode.OFF
        }
        lastShiftTapMs = now
    }

    private fun handleBackspace(lang: KeyboardLanguage, config: KeyboardConfig) {
        if (lang.usesHangulComposer) {
            val prev = getActiveBeforeCursor(1).firstOrNull()
            val step = TextCompositionEngine.processHangulBackspace(prev)
            if (step != null) {
                deleteFromActiveTarget(step.deleteBeforeCursor, config)
                commitToActiveTarget(step.commitText, config)
                return
            }
        }
        deleteFromActiveTarget(1, config)
        if (currentWordBuffer.isNotEmpty()) {
            currentWordBuffer = currentWordBuffer.dropLast(1)
        }
    }

    private fun handleSpaceTap(lang: KeyboardLanguage, config: KeyboardConfig) {
        if (lang.usesPinyinComposer && currentWordBuffer.isNotEmpty()) {
            val top = TextCompositionEngine.getPinyinCandidates(currentWordBuffer).firstOrNull()
            if (top != null) {
                deleteFromActiveTarget(currentWordBuffer.length, config)
                commitToActiveTarget(top, config)
                currentWordBuffer = ""
                return
            }
        }

        val now = System.currentTimeMillis()
        if (config.doubleSpacePeriod && now - lastSpaceTapMs < 350L) {
            val before = getActiveBeforeCursor(2)
            if (before.endsWith(" ") && before.length >= 2 && !before[0].isWhitespace()) {
                deleteFromActiveTarget(1, config)
                commitToActiveTarget(". ", config)
                currentWordBuffer = ""
                lastSpaceTapMs = 0L
                if (config.autoCapitalize && lang.hasShift && !lang.isRtl) {
                    shiftMode = ShiftMode.ONCE
                }
                return
            }
        }
        lastSpaceTapMs = now
        currentWordBuffer = ""
        commitToActiveTarget(" ", config)

        if (config.autoCapitalize && lang.hasShift && !lang.isRtl) {
            val before = getActiveBeforeCursor(3)
            if (before.endsWith(". ") || before.endsWith("! ") || before.endsWith("? ")) {
                shiftMode = ShiftMode.ONCE
            }
        }
    }
}
