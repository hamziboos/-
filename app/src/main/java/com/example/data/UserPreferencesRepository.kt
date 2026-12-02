package com.example.data

import android.content.Context
import android.net.Uri
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.GlassThemeStyle
import com.example.model.KeyButtonShape
import com.example.model.KeyPressEffect
import com.example.model.KeyPressMotion
import com.example.model.KeyTapParticle
import com.example.model.KeyboardConfig
import com.example.model.PopupSpeed
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.keyboardDataStore: DataStore<Preferences> by preferencesDataStore(name = "glass_keyboard_prefs")

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val THEME_STYLE = stringPreferencesKey("glass_theme_style")
        val KEY_PRESS_EFFECT = stringPreferencesKey("key_press_effect")
        val KEY_PRESS_MOTION = stringPreferencesKey("key_press_motion")
        val KEY_TAP_PARTICLE = stringPreferencesKey("key_tap_particle")
        val ALWAYS_ON_GLOW = booleanPreferencesKey("always_on_glow")
        val KEY_BUTTON_SHAPE = stringPreferencesKey("key_button_shape")
        val SHOW_KEY_BACKGROUND = booleanPreferencesKey("show_key_background")
        val SHOW_KEY_BORDERS = booleanPreferencesKey("show_key_borders")
        val SQUIRCLE_CORNERS = booleanPreferencesKey("squircle_corners")
        val COMPACT_BACKSPACE = booleanPreferencesKey("compact_backspace")
        val HORIZONTAL_SPACING = floatPreferencesKey("horizontal_key_spacing")
        val LARGE_KEY_LABELS = booleanPreferencesKey("large_key_labels")
        val TOP_ROW_NUMBERS_HINT = booleanPreferencesKey("top_row_numbers_hint")
        val LONG_PRESS_SYMBOLS_HINT = booleanPreferencesKey("long_press_symbols_hint")
        val POPUP_SPEED = stringPreferencesKey("popup_speed")
        val BOTTOM_PADDING = floatPreferencesKey("bottom_padding_dp")
        val LIQUID_GLASS = booleanPreferencesKey("liquid_glass_enabled")
        val WALLPAPER_PATH = stringPreferencesKey("wallpaper_path")
        val WALLPAPER_DIM = floatPreferencesKey("wallpaper_dim_alpha")
        val CUSTOM_BG_HEX = longPreferencesKey("custom_bg_hex")
        val CUSTOM_KEY_HEX = longPreferencesKey("custom_key_hex")
        val CUSTOM_TEXT_HEX = longPreferencesKey("custom_text_hex")
        val CUSTOM_ACCENT_HEX = longPreferencesKey("custom_accent_hex")
        val GLASS_OPACITY = floatPreferencesKey("glass_opacity")
        val BORDER_INTENSITY = floatPreferencesKey("border_intensity")
        val KEY_CORNER_RADIUS = floatPreferencesKey("key_corner_radius")
        val KEY_HEIGHT = floatPreferencesKey("key_height")
        val SHOW_NUMBER_ROW = booleanPreferencesKey("show_number_row")
        val HAPTIC_ENABLED = booleanPreferencesKey("haptic_enabled")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val KEY_PREVIEW = booleanPreferencesKey("key_preview_enabled")
        val AUTO_CAPS = booleanPreferencesKey("auto_capitalize")
        val DOUBLE_SPACE_PERIOD = booleanPreferencesKey("double_space_period")
        val ENABLED_LANGUAGES = stringPreferencesKey("enabled_languages_ordered")
        val ACTIVE_LANGUAGE = stringPreferencesKey("active_language_code")
        val TRANSLATE_SOURCE = stringPreferencesKey("translate_source_code")
        val TRANSLATE_TARGET = stringPreferencesKey("translate_target_code")
        val APP_THEME_MODE = stringPreferencesKey("app_theme_mode")
        val CUSTOM_SNIPPETS = stringPreferencesKey("custom_snippets_v1")
    }

    private val defaultConfig = KeyboardConfig()

    val configFlow: Flow<KeyboardConfig> = context.keyboardDataStore.data.map { prefs ->
        val themeStyle = prefs[Keys.THEME_STYLE]
            ?.let { runCatching { GlassThemeStyle.valueOf(it) }.getOrNull() }
            ?: defaultConfig.themeStyle

        val pressEffect = prefs[Keys.KEY_PRESS_EFFECT]
            ?.let { runCatching { KeyPressEffect.valueOf(it) }.getOrNull() }
            ?: defaultConfig.keyPressEffect

        val pressMotion = prefs[Keys.KEY_PRESS_MOTION]
            ?.let { runCatching { KeyPressMotion.valueOf(it) }.getOrNull() }
            ?: defaultConfig.keyPressMotion

        val tapParticle = prefs[Keys.KEY_TAP_PARTICLE]
            ?.let { runCatching { KeyTapParticle.valueOf(it) }.getOrNull() }
            ?: defaultConfig.keyTapParticle

        val keyButtonShape = prefs[Keys.KEY_BUTTON_SHAPE]
            ?.let { runCatching { KeyButtonShape.valueOf(it) }.getOrNull() }
            ?: defaultConfig.keyButtonShape

        val popupSpeed = prefs[Keys.POPUP_SPEED]
            ?.let { runCatching { PopupSpeed.valueOf(it) }.getOrNull() }
            ?: defaultConfig.popupSpeed

        val appThemeMode = prefs[Keys.APP_THEME_MODE]
            ?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() }
            ?: defaultConfig.appThemeMode

        val enabledLangs = prefs[Keys.ENABLED_LANGUAGES]
            ?.split(",")
            ?.filter { it.isNotBlank() }
            ?.takeIf { it.isNotEmpty() }
            ?: defaultConfig.enabledLanguageCodes

        val activeLang = prefs[Keys.ACTIVE_LANGUAGE]
            ?.takeIf { it in enabledLangs }
            ?: enabledLangs.firstOrNull()
            ?: defaultConfig.activeLanguageCode

        val snippetsRaw = prefs[Keys.CUSTOM_SNIPPETS]
        val snippets = if (snippetsRaw == null) {
            defaultConfig.customSnippets
        } else if (snippetsRaw.isBlank()) {
            emptyList()
        } else {
            snippetsRaw.split("|").map { Uri.decode(it) }.filter { it.isNotBlank() }
        }

        KeyboardConfig(
            themeStyle = themeStyle,
            keyPressEffect = pressEffect,
            keyPressMotion = pressMotion,
            keyTapParticle = tapParticle,
            alwaysOnGlow = prefs[Keys.ALWAYS_ON_GLOW] ?: defaultConfig.alwaysOnGlow,
            keyButtonShape = keyButtonShape,
            showKeyBackground = prefs[Keys.SHOW_KEY_BACKGROUND] ?: defaultConfig.showKeyBackground,
            showKeyBorders = prefs[Keys.SHOW_KEY_BORDERS] ?: defaultConfig.showKeyBorders,
            squircleCorners = prefs[Keys.SQUIRCLE_CORNERS] ?: defaultConfig.squircleCorners,
            compactBackspace = prefs[Keys.COMPACT_BACKSPACE] ?: defaultConfig.compactBackspace,
            horizontalKeySpacingDp = (prefs[Keys.HORIZONTAL_SPACING] ?: defaultConfig.horizontalKeySpacingDp).coerceIn(2f, 8f),
            largeKeyLabels = prefs[Keys.LARGE_KEY_LABELS] ?: defaultConfig.largeKeyLabels,
            showTopRowNumbersHint = prefs[Keys.TOP_ROW_NUMBERS_HINT] ?: defaultConfig.showTopRowNumbersHint,
            showLongPressSymbolsHint = prefs[Keys.LONG_PRESS_SYMBOLS_HINT] ?: defaultConfig.showLongPressSymbolsHint,
            popupSpeed = popupSpeed,
            bottomPaddingDp = (prefs[Keys.BOTTOM_PADDING] ?: defaultConfig.bottomPaddingDp).coerceIn(0f, 28f),
            liquidGlassEnabled = prefs[Keys.LIQUID_GLASS] ?: defaultConfig.liquidGlassEnabled,
            wallpaperPath = prefs[Keys.WALLPAPER_PATH]?.takeIf { it.isNotBlank() },
            wallpaperDimAlpha = (prefs[Keys.WALLPAPER_DIM] ?: defaultConfig.wallpaperDimAlpha).coerceIn(0f, 0.8f),
            customBgHex = prefs[Keys.CUSTOM_BG_HEX] ?: defaultConfig.customBgHex,
            customKeyHex = prefs[Keys.CUSTOM_KEY_HEX] ?: defaultConfig.customKeyHex,
            customTextHex = prefs[Keys.CUSTOM_TEXT_HEX] ?: defaultConfig.customTextHex,
            customAccentHex = prefs[Keys.CUSTOM_ACCENT_HEX] ?: defaultConfig.customAccentHex,
            glassOpacity = (prefs[Keys.GLASS_OPACITY] ?: defaultConfig.glassOpacity).coerceIn(0.20f, 1.0f),
            borderIntensity = (prefs[Keys.BORDER_INTENSITY] ?: defaultConfig.borderIntensity).coerceIn(0.15f, 1.0f),
            keyCornerRadiusDp = (prefs[Keys.KEY_CORNER_RADIUS] ?: defaultConfig.keyCornerRadiusDp).coerceIn(0f, 22f),
            keyHeightDp = (prefs[Keys.KEY_HEIGHT] ?: defaultConfig.keyHeightDp).coerceIn(40f, 58f),
            showNumberRow = prefs[Keys.SHOW_NUMBER_ROW] ?: defaultConfig.showNumberRow,
            hapticEnabled = prefs[Keys.HAPTIC_ENABLED] ?: defaultConfig.hapticEnabled,
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: defaultConfig.soundEnabled,
            keyPreviewEnabled = prefs[Keys.KEY_PREVIEW] ?: defaultConfig.keyPreviewEnabled,
            autoCapitalize = prefs[Keys.AUTO_CAPS] ?: defaultConfig.autoCapitalize,
            doubleSpacePeriod = prefs[Keys.DOUBLE_SPACE_PERIOD] ?: defaultConfig.doubleSpacePeriod,
            enabledLanguageCodes = enabledLangs,
            activeLanguageCode = activeLang,
            translateSourceCode = prefs[Keys.TRANSLATE_SOURCE] ?: defaultConfig.translateSourceCode,
            translateTargetCode = prefs[Keys.TRANSLATE_TARGET] ?: defaultConfig.translateTargetCode,
            appThemeMode = appThemeMode,
            customSnippets = snippets
        )
    }

    suspend fun setGlassThemeStyle(style: GlassThemeStyle) {
        context.keyboardDataStore.edit {
            it[Keys.THEME_STYLE] = style.name
            if (style == GlassThemeStyle.SNOW_EMERALD) {
                it[Keys.KEY_BUTTON_SHAPE] = KeyButtonShape.ROUNDED_RECT.name
                it[Keys.SHOW_KEY_BACKGROUND] = true
                it[Keys.SQUIRCLE_CORNERS] = true
                it[Keys.COMPACT_BACKSPACE] = true
                it[Keys.KEY_CORNER_RADIUS] = 13f
                it[Keys.GLASS_OPACITY] = 0.96f
                it[Keys.TOP_ROW_NUMBERS_HINT] = true
                it.remove(Keys.WALLPAPER_PATH)
            }
        }
    }

    suspend fun setKeyPressEffect(effect: KeyPressEffect) {
        context.keyboardDataStore.edit { it[Keys.KEY_PRESS_EFFECT] = effect.name }
    }

    suspend fun setKeyPressMotion(motion: KeyPressMotion) {
        context.keyboardDataStore.edit { it[Keys.KEY_PRESS_MOTION] = motion.name }
    }

    suspend fun setKeyTapParticle(particle: KeyTapParticle) {
        context.keyboardDataStore.edit { it[Keys.KEY_TAP_PARTICLE] = particle.name }
    }

    suspend fun setAlwaysOnGlow(enabled: Boolean) {
        context.keyboardDataStore.edit { it[Keys.ALWAYS_ON_GLOW] = enabled }
    }

    suspend fun setKeyButtonShape(shape: KeyButtonShape) {
        context.keyboardDataStore.edit { it[Keys.KEY_BUTTON_SHAPE] = shape.name }
    }

    suspend fun setShowKeyBackground(enabled: Boolean) {
        context.keyboardDataStore.edit { it[Keys.SHOW_KEY_BACKGROUND] = enabled }
    }

    suspend fun setShowKeyBorders(enabled: Boolean) {
        context.keyboardDataStore.edit { it[Keys.SHOW_KEY_BORDERS] = enabled }
    }

    suspend fun setSquircleCorners(enabled: Boolean) {
        context.keyboardDataStore.edit { it[Keys.SQUIRCLE_CORNERS] = enabled }
    }

    suspend fun setCompactBackspace(enabled: Boolean) {
        context.keyboardDataStore.edit { it[Keys.COMPACT_BACKSPACE] = enabled }
    }

    suspend fun setHorizontalKeySpacing(value: Float) {
        context.keyboardDataStore.edit { it[Keys.HORIZONTAL_SPACING] = value.coerceIn(2f, 8f) }
    }

    suspend fun setLargeKeyLabels(enabled: Boolean) {
        context.keyboardDataStore.edit { it[Keys.LARGE_KEY_LABELS] = enabled }
    }

    suspend fun setTopRowNumbersHint(enabled: Boolean) {
        context.keyboardDataStore.edit { it[Keys.TOP_ROW_NUMBERS_HINT] = enabled }
    }

    suspend fun setLongPressSymbolsHint(enabled: Boolean) {
        context.keyboardDataStore.edit { it[Keys.LONG_PRESS_SYMBOLS_HINT] = enabled }
    }

    suspend fun setPopupSpeed(speed: PopupSpeed) {
        context.keyboardDataStore.edit { it[Keys.POPUP_SPEED] = speed.name }
    }

    suspend fun setBottomPadding(value: Float) {
        context.keyboardDataStore.edit { it[Keys.BOTTOM_PADDING] = value.coerceIn(0f, 28f) }
    }

    suspend fun setLiquidGlassEnabled(enabled: Boolean) {
        context.keyboardDataStore.edit { it[Keys.LIQUID_GLASS] = enabled }
    }

    suspend fun setWallpaperPath(path: String?) {
        context.keyboardDataStore.edit {
            if (path.isNullOrBlank()) it.remove(Keys.WALLPAPER_PATH) else it[Keys.WALLPAPER_PATH] = path
        }
    }

    suspend fun setWallpaperDimAlpha(value: Float) {
        context.keyboardDataStore.edit { it[Keys.WALLPAPER_DIM] = value.coerceIn(0f, 0.8f) }
    }

    suspend fun setCustomThemeColors(bgHex: Long, keyHex: Long, textHex: Long, accentHex: Long) {
        context.keyboardDataStore.edit {
            it[Keys.CUSTOM_BG_HEX] = bgHex
            it[Keys.CUSTOM_KEY_HEX] = keyHex
            it[Keys.CUSTOM_TEXT_HEX] = textHex
            it[Keys.CUSTOM_ACCENT_HEX] = accentHex
            it[Keys.THEME_STYLE] = GlassThemeStyle.CUSTOM.name
        }
    }

    suspend fun setGlassOpacity(value: Float) {
        context.keyboardDataStore.edit { it[Keys.GLASS_OPACITY] = value.coerceIn(0.20f, 1.0f) }
    }

    suspend fun setBorderIntensity(value: Float) {
        context.keyboardDataStore.edit { it[Keys.BORDER_INTENSITY] = value.coerceIn(0.15f, 1.0f) }
    }

    suspend fun setKeyCornerRadius(value: Float) {
        context.keyboardDataStore.edit { it[Keys.KEY_CORNER_RADIUS] = value.coerceIn(0f, 22f) }
    }

    suspend fun setKeyHeight(value: Float) {
        context.keyboardDataStore.edit { it[Keys.KEY_HEIGHT] = value.coerceIn(40f, 58f) }
    }

    suspend fun setShowNumberRow(enabled: Boolean) {
        context.keyboardDataStore.edit { it[Keys.SHOW_NUMBER_ROW] = enabled }
    }

    suspend fun setHapticEnabled(enabled: Boolean) {
        context.keyboardDataStore.edit { it[Keys.HAPTIC_ENABLED] = enabled }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.keyboardDataStore.edit { it[Keys.SOUND_ENABLED] = enabled }
    }

    suspend fun setKeyPreviewEnabled(enabled: Boolean) {
        context.keyboardDataStore.edit { it[Keys.KEY_PREVIEW] = enabled }
    }

    suspend fun setAutoCapitalize(enabled: Boolean) {
        context.keyboardDataStore.edit { it[Keys.AUTO_CAPS] = enabled }
    }

    suspend fun setDoubleSpacePeriod(enabled: Boolean) {
        context.keyboardDataStore.edit { it[Keys.DOUBLE_SPACE_PERIOD] = enabled }
    }

    suspend fun setActiveLanguage(code: String) {
        context.keyboardDataStore.edit { prefs ->
            val current = prefs[Keys.ENABLED_LANGUAGES]
                ?.split(",")
                ?.filter { it.isNotBlank() }
                ?.toMutableList()
                ?: defaultConfig.enabledLanguageCodes.toMutableList()
            if (code !in current) {
                current.add(code)
                prefs[Keys.ENABLED_LANGUAGES] = current.joinToString(",")
            }
            prefs[Keys.ACTIVE_LANGUAGE] = code
        }
    }

    suspend fun setTranslateLanguages(sourceCode: String, targetCode: String) {
        context.keyboardDataStore.edit { prefs ->
            prefs[Keys.TRANSLATE_SOURCE] = sourceCode
            prefs[Keys.TRANSLATE_TARGET] = targetCode
        }
    }

    suspend fun toggleLanguageEnabled(code: String) {
        context.keyboardDataStore.edit { prefs ->
            val current = prefs[Keys.ENABLED_LANGUAGES]
                ?.split(",")
                ?.filter { it.isNotBlank() }
                ?.toMutableList()
                ?: defaultConfig.enabledLanguageCodes.toMutableList()

            if (code in current) {
                if (current.size > 1) {
                    current.remove(code)
                }
            } else {
                current.add(code)
            }
            prefs[Keys.ENABLED_LANGUAGES] = current.joinToString(",")
            val active = prefs[Keys.ACTIVE_LANGUAGE] ?: defaultConfig.activeLanguageCode
            if (active !in current) {
                prefs[Keys.ACTIVE_LANGUAGE] = current.first()
            }
        }
    }

    suspend fun setEnabledLanguages(codes: List<String>) {
        if (codes.isEmpty()) return
        context.keyboardDataStore.edit { prefs ->
            val clean = codes.distinct()
            prefs[Keys.ENABLED_LANGUAGES] = clean.joinToString(",")
            val active = prefs[Keys.ACTIVE_LANGUAGE] ?: defaultConfig.activeLanguageCode
            if (active !in clean) {
                prefs[Keys.ACTIVE_LANGUAGE] = clean.first()
            }
        }
    }

    suspend fun setAppThemeMode(mode: ThemeMode) {
        context.keyboardDataStore.edit { it[Keys.APP_THEME_MODE] = mode.name }
    }

    suspend fun addSnippet(text: String) {
        val clean = text.trim()
        if (clean.isBlank()) return
        context.keyboardDataStore.edit { prefs ->
            val existing = prefs[Keys.CUSTOM_SNIPPETS]?.let { raw ->
                if (raw.isBlank()) mutableListOf()
                else raw.split("|").map { Uri.decode(it) }.filter { it.isNotBlank() }.toMutableList()
            } ?: defaultConfig.customSnippets.toMutableList()
            if (clean !in existing) {
                existing.add(0, clean)
            }
            prefs[Keys.CUSTOM_SNIPPETS] = existing.take(20).joinToString("|") { Uri.encode(it) }
        }
    }

    suspend fun deleteSnippet(text: String) {
        context.keyboardDataStore.edit { prefs ->
            val existing = prefs[Keys.CUSTOM_SNIPPETS]?.let { raw ->
                if (raw.isBlank()) mutableListOf()
                else raw.split("|").map { Uri.decode(it) }.filter { it.isNotBlank() }.toMutableList()
            } ?: defaultConfig.customSnippets.toMutableList()
            existing.remove(text)
            prefs[Keys.CUSTOM_SNIPPETS] = existing.joinToString("|") { Uri.encode(it) }
        }
    }
}
