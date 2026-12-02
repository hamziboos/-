package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ImeStatusHelper
import com.example.data.LanguageRegistry
import com.example.data.UserPreferencesRepository
import com.example.data.WallpaperStorage
import com.example.model.GlassThemeStyle
import com.example.model.ImeActivationStatus
import com.example.model.KeyButtonShape
import com.example.model.KeyPressEffect
import com.example.model.KeyPressMotion
import com.example.model.KeyTapParticle
import com.example.model.KeyboardConfig
import com.example.model.KeyboardLanguage
import com.example.model.PopupSpeed
import com.example.model.PreviewBackdropStyle
import com.example.model.ScriptFamily
import com.example.model.ThemeCategory
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class GlassBoardUiState(
    val config: KeyboardConfig = KeyboardConfig(),
    val imeStatus: ImeActivationStatus = ImeActivationStatus(),
    val languageSearchQuery: String = "",
    val selectedScriptFilter: ScriptFamily? = null,
    val filteredLanguages: List<KeyboardLanguage> = LanguageRegistry.allLanguages,
    val themeSearchQuery: String = "",
    val selectedThemeCategory: ThemeCategory? = null,
    val playgroundValue: TextFieldValue = TextFieldValue(
        text = "مرحباً بك في كيبورد زهراء ✨",
        selection = TextRange("مرحباً بك في كيبورد زهراء ✨".length)
    ),
    val backdropStyle: PreviewBackdropStyle = PreviewBackdropStyle.AURORA_MESH
)

sealed class UiFeedbackEvent {
    data class Message(val textAr: String, val isError: Boolean = false) : UiFeedbackEvent()
}

class GlassBoardViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsRepo = UserPreferencesRepository(application.applicationContext)

    private val imeStatusFlow = MutableStateFlow(
        ImeStatusHelper.checkStatus(application.applicationContext)
    )
    private val languageSearchFlow = MutableStateFlow("")
    private val scriptFilterFlow = MutableStateFlow<ScriptFamily?>(null)
    private val themeSearchFlow = MutableStateFlow("")
    private val themeCategoryFlow = MutableStateFlow<ThemeCategory?>(null)
    private val playgroundValueFlow = MutableStateFlow(
        TextFieldValue(
            text = "مرحباً بك في كيبورد زهراء ✨",
            selection = TextRange("مرحباً بك في كيبورد زهراء ✨".length)
        )
    )
    private val backdropStyleFlow = MutableStateFlow(PreviewBackdropStyle.AURORA_MESH)

    private val _events = MutableSharedFlow<UiFeedbackEvent>()
    val events: SharedFlow<UiFeedbackEvent> = _events.asSharedFlow()

    val uiState: StateFlow<GlassBoardUiState> = combine(
        prefsRepo.configFlow,
        imeStatusFlow,
        languageSearchFlow,
        scriptFilterFlow,
        themeSearchFlow,
        themeCategoryFlow,
        playgroundValueFlow,
        backdropStyleFlow
    ) { values ->
        val config = values[0] as KeyboardConfig
        val imeStatus = values[1] as ImeActivationStatus
        val search = values[2] as String
        val scriptFilter = values[3] as ScriptFamily?
        val themeSearch = values[4] as String
        val themeCategory = values[5] as ThemeCategory?
        val playground = values[6] as TextFieldValue
        val backdrop = values[7] as PreviewBackdropStyle

        val query = search.trim().lowercase()
        val filtered = LanguageRegistry.allLanguages.filter { lang ->
            val matchesScript = scriptFilter == null || lang.scriptFamily == scriptFilter
            val matchesQuery = query.isEmpty() ||
                lang.arabicName.lowercase().contains(query) ||
                lang.nativeName.lowercase().contains(query) ||
                lang.code.lowercase().contains(query) ||
                lang.shortBadge.lowercase().contains(query)
            matchesScript && matchesQuery
        }

        GlassBoardUiState(
            config = config,
            imeStatus = imeStatus,
            languageSearchQuery = search,
            selectedScriptFilter = scriptFilter,
            filteredLanguages = filtered,
            themeSearchQuery = themeSearch,
            selectedThemeCategory = themeCategory,
            playgroundValue = playground,
            backdropStyle = backdrop
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = GlassBoardUiState()
    )

    fun refreshImeStatus() {
        imeStatusFlow.value = ImeStatusHelper.checkStatus(getApplication())
    }

    fun openSystemImeSettings() {
        runCatching {
            ImeStatusHelper.openSystemImeSettings(getApplication())
        }.onFailure {
            viewModelScope.launch {
                _events.emit(UiFeedbackEvent.Message("تعذر فتح إعدادات لوحة المفاتيح في النظام", isError = true))
            }
        }
    }

    fun showImePicker() {
        val ok = ImeStatusHelper.showImePicker(getApplication())
        if (!ok) {
            viewModelScope.launch {
                _events.emit(UiFeedbackEvent.Message("تعذر فتح منتقي لوحات المفاتيح", isError = true))
            }
        }
    }

    fun setBackdropStyle(style: PreviewBackdropStyle) {
        backdropStyleFlow.value = style
    }

    fun updateThemeSearch(query: String) {
        themeSearchFlow.value = query
    }

    fun selectThemeCategory(category: ThemeCategory?) {
        themeCategoryFlow.value = category
    }

    fun commitToPlayground(text: String) {
        val current = playgroundValueFlow.value
        val start = current.selection.min.coerceIn(0, current.text.length)
        val end = current.selection.max.coerceIn(0, current.text.length)
        val updated = current.text.replaceRange(start, end, text)
        val newCursor = start + text.length
        playgroundValueFlow.value = TextFieldValue(
            text = updated,
            selection = TextRange(newCursor)
        )
    }

    fun deleteFromPlayground(count: Int) {
        val current = playgroundValueFlow.value
        val start = current.selection.min.coerceIn(0, current.text.length)
        val end = current.selection.max.coerceIn(0, current.text.length)
        if (start != end) {
            val updated = current.text.removeRange(start, end)
            playgroundValueFlow.value = TextFieldValue(updated, TextRange(start))
        } else if (start > 0) {
            val deleteStart = (start - count).coerceAtLeast(0)
            val updated = current.text.removeRange(deleteStart, start)
            playgroundValueFlow.value = TextFieldValue(updated, TextRange(deleteStart))
        }
    }

    fun getPlaygroundTextBeforeCursor(length: Int): String {
        val current = playgroundValueFlow.value
        val cursor = current.selection.min.coerceIn(0, current.text.length)
        val start = (cursor - length).coerceAtLeast(0)
        return current.text.substring(start, cursor)
    }

    fun clearPlaygroundText() {
        playgroundValueFlow.value = TextFieldValue("", TextRange(0))
    }

    fun updateLanguageSearch(query: String) {
        languageSearchFlow.value = query
    }

    fun selectScriptFilter(family: ScriptFamily?) {
        scriptFilterFlow.value = family
    }

    fun setActiveLanguage(code: String) {
        viewModelScope.launch { prefsRepo.setActiveLanguage(code) }
    }

    fun toggleLanguageEnabled(code: String) {
        viewModelScope.launch {
            val currentEnabled = uiState.value.config.enabledLanguageCodes
            if (currentEnabled.size <= 1 && code in currentEnabled) {
                _events.emit(UiFeedbackEvent.Message("يجب إبقاء لغة واحدة على الأقل مفعّلة", isError = true))
                return@launch
            }
            prefsRepo.toggleLanguageEnabled(code)
        }
    }

    fun enableAllLanguages() {
        viewModelScope.launch {
            prefsRepo.setEnabledLanguages(LanguageRegistry.allLanguages.map { it.code })
            _events.emit(UiFeedbackEvent.Message("تم تفعيل جميع اللغات (${LanguageRegistry.allLanguages.size} لغة)"))
        }
    }

    fun enablePopularLanguages() {
        viewModelScope.launch {
            prefsRepo.setEnabledLanguages(listOf("ar", "en", "fr", "es", "de", "tr", "ru", "ko", "zh"))
            _events.emit(UiFeedbackEvent.Message("تم اختيار حزمة اللغات الأكثر استخداماً"))
        }
    }

    fun setGlassThemeStyle(style: GlassThemeStyle) {
        viewModelScope.launch { prefsRepo.setGlassThemeStyle(style) }
    }

    fun setKeyPressEffect(effect: KeyPressEffect) {
        viewModelScope.launch { prefsRepo.setKeyPressEffect(effect) }
    }

    fun setKeyPressMotion(motion: KeyPressMotion) {
        viewModelScope.launch { prefsRepo.setKeyPressMotion(motion) }
    }

    fun setKeyTapParticle(particle: KeyTapParticle) {
        viewModelScope.launch { prefsRepo.setKeyTapParticle(particle) }
    }

    fun setAlwaysOnGlow(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setAlwaysOnGlow(enabled) }
    }

    fun setKeyButtonShape(shape: KeyButtonShape) {
        viewModelScope.launch { prefsRepo.setKeyButtonShape(shape) }
    }

    fun setShowKeyBackground(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setShowKeyBackground(enabled) }
    }

    fun setShowKeyBorders(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setShowKeyBorders(enabled) }
    }

    fun setSquircleCorners(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setSquircleCorners(enabled) }
    }

    fun setCompactBackspace(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setCompactBackspace(enabled) }
    }

    fun setHorizontalKeySpacing(value: Float) {
        viewModelScope.launch { prefsRepo.setHorizontalKeySpacing(value) }
    }

    fun setLargeKeyLabels(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setLargeKeyLabels(enabled) }
    }

    fun setTopRowNumbersHint(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setTopRowNumbersHint(enabled) }
    }

    fun setLongPressSymbolsHint(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setLongPressSymbolsHint(enabled) }
    }

    fun setPopupSpeed(speed: PopupSpeed) {
        viewModelScope.launch { prefsRepo.setPopupSpeed(speed) }
    }

    fun setBottomPadding(value: Float) {
        viewModelScope.launch { prefsRepo.setBottomPadding(value) }
    }

    fun setLiquidGlassEnabled(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setLiquidGlassEnabled(enabled) }
    }

    fun setWallpaperFromPhoto(uri: Uri, extractTheme: Boolean) {
        viewModelScope.launch {
            val extracted = WallpaperStorage.savePickedImage(
                context = getApplication(),
                uri = uri,
                extractTheme = extractTheme
            )
            if (extracted != null) {
                prefsRepo.setWallpaperPath(extracted.wallpaperPath)
                if (extractTheme) {
                    prefsRepo.setCustomThemeColors(
                        bgHex = extracted.bgHex,
                        keyHex = 0xFFFFFFFF,
                        textHex = extracted.textHex,
                        accentHex = extracted.accentHex
                    )
                    _events.emit(UiFeedbackEvent.Message("تم إنشاء ثيم متناسق وتعيين الصورة كخلفية"))
                } else {
                    _events.emit(UiFeedbackEvent.Message("تم تعيين صورة الخلفية للكيبورد بنجاح"))
                }
            } else {
                _events.emit(UiFeedbackEvent.Message("تعذر قراءة الصورة المختارة", isError = true))
            }
        }
    }

    fun clearWallpaper() {
        viewModelScope.launch {
            WallpaperStorage.clearWallpaper(getApplication())
            prefsRepo.setWallpaperPath(null)
            _events.emit(UiFeedbackEvent.Message("تمت إزالة صورة الخلفية"))
        }
    }

    fun setWallpaperDimAlpha(value: Float) {
        viewModelScope.launch { prefsRepo.setWallpaperDimAlpha(value) }
    }

    fun setCustomThemeColors(bgHex: Long, keyHex: Long, textHex: Long, accentHex: Long) {
        viewModelScope.launch {
            prefsRepo.setCustomThemeColors(bgHex, keyHex, textHex, accentHex)
        }
    }

    fun setTranslateLanguages(sourceCode: String, targetCode: String) {
        viewModelScope.launch { prefsRepo.setTranslateLanguages(sourceCode, targetCode) }
    }

    fun setGlassOpacity(value: Float) {
        viewModelScope.launch { prefsRepo.setGlassOpacity(value) }
    }

    fun setBorderIntensity(value: Float) {
        viewModelScope.launch { prefsRepo.setBorderIntensity(value) }
    }

    fun setKeyCornerRadius(value: Float) {
        viewModelScope.launch { prefsRepo.setKeyCornerRadius(value) }
    }

    fun setKeyHeight(value: Float) {
        viewModelScope.launch { prefsRepo.setKeyHeight(value) }
    }

    fun setShowNumberRow(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setShowNumberRow(enabled) }
    }

    fun setHapticEnabled(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setHapticEnabled(enabled) }
    }

    fun setSoundEnabled(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setSoundEnabled(enabled) }
    }

    fun setKeyPreviewEnabled(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setKeyPreviewEnabled(enabled) }
    }

    fun setAutoCapitalize(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setAutoCapitalize(enabled) }
    }

    fun setDoubleSpacePeriod(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setDoubleSpacePeriod(enabled) }
    }

    fun setAppThemeMode(mode: ThemeMode) {
        viewModelScope.launch { prefsRepo.setAppThemeMode(mode) }
    }

    fun addSnippet(text: String) {
        viewModelScope.launch {
            if (text.isBlank()) return@launch
            prefsRepo.addSnippet(text)
            _events.emit(UiFeedbackEvent.Message("تمت إضافة العبارة السريعة"))
        }
    }

    fun deleteSnippet(text: String) {
        viewModelScope.launch {
            prefsRepo.deleteSnippet(text)
            _events.emit(UiFeedbackEvent.Message("تم حذف العبارة"))
        }
    }
}
