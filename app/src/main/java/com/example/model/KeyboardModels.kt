package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.ThemeMode

enum class KeyPressEffect(
    val titleAr: String,
    val subtitleAr: String,
    val previewColors: List<Color>
) {
    CLASSIC(
        titleAr = "زجاجي هادئ",
        subtitleAr = "توهج كلاسيكي ناعم بلون الثيم",
        previewColors = listOf(Color(0xFF94A3B8), Color(0xFFE2E8F0))
    ),
    CYAN_PULSE(
        titleAr = "توهج سماوي",
        subtitleAr = "وميض سماوي مشرق عند لمس كل مفتاح",
        previewColors = listOf(Color(0xFF06B6D4), Color(0xFF38BDF8))
    ),
    RAINBOW_PRISM(
        titleAr = "انتشار ألوان الطيف",
        subtitleAr = "تغيّر لون الإضاءة تلقائياً مع كل ضغطة",
        previewColors = listOf(
            Color(0xFFFF4D6D),
            Color(0xFFFFB703),
            Color(0xFF10B981),
            Color(0xFF38BDF8),
            Color(0xFFA855F7)
        )
    ),
    NEON_EDGE(
        titleAr = "إطار نيون متوهج",
        subtitleAr = "حدود نيون ساطعة مع هالة ضوئية حول الزر",
        previewColors = listOf(Color(0xFFE879F9), Color(0xFF22D3EE))
    ),
    GLASS_RIPPLE(
        titleAr = "موجة ماء زجاجية",
        subtitleAr = "موجة دائرية شفافة تتوسع داخل المفتاح",
        previewColors = listOf(Color(0xFF2DD4BF), Color(0xFF60A5FA))
    ),
    AURORA_FLASH(
        titleAr = "شفق ثنائي الألوان",
        subtitleAr = "مزيج متدرج من البنفسجي والأخضر الفيروزي",
        previewColors = listOf(Color(0xFFA78BFA), Color(0xFF34D399))
    )
}

enum class KeyPressMotion(val titleAr: String) {
    NONE("بدون"),
    SHAKE("هزّة"),
    TILT("ميلان"),
    BOUNCE("نطّة"),
    ZOOM_IN("تكبير"),
    SQUISH("ضغطة"),
    JELLY("جيلي"),
    FLIP("لفّة"),
    DIVE("غوص")
}

enum class KeyTapParticle(val titleAr: String, val symbol: String) {
    NONE("بدون", ""),
    SPARKLES("شرارات", "✦"),
    HEARTS("قلوب", "♥"),
    STARS("نجوم", "★"),
    BUBBLES("فقاعات", "●"),
    FLOWERS("ورود", "✿")
}

enum class PopupSpeed(val titleAr: String, val durationMs: Int) {
    NORMAL("عادي", 160),
    FAST("سريع", 70),
    INSTANT("فوري", 0)
}

enum class KeyActionType {
    CHAR,
    SHIFT,
    BACKSPACE,
    SYMBOLS,
    GLOBE,
    SPACE,
    ENTER,
    EMOJI
}

data class KeyDef(
    val label: String,
    val output: String = label,
    val shiftLabel: String = label.uppercase(),
    val shiftOutput: String = output.uppercase(),
    val longPressAlts: List<String> = emptyList(),
    val actionType: KeyActionType = KeyActionType.CHAR,
    val weight: Float = 1f
)

enum class ScriptFamily(val labelAr: String) {
    ARABIC("العربية والممتدة"),
    LATIN("اللاتينية"),
    CYRILLIC("السيريلية واليونانية"),
    INDIC("الهندية والبنغالية"),
    CJK_KOREAN("الشرق آسيوية"),
    TIFINAGH_OTHER("الأمازيغية والتايلاندية")
}

data class KeyboardLanguage(
    val code: String,
    val nativeName: String,
    val arabicName: String,
    val shortBadge: String,
    val scriptFamily: ScriptFamily,
    val isRtl: Boolean,
    val hasShift: Boolean,
    val rows: List<List<KeyDef>>,
    val shiftRows: List<List<KeyDef>>? = null,
    val sampleWords: List<String> = emptyList(),
    val usesHangulComposer: Boolean = false,
    val usesPinyinComposer: Boolean = false
)

enum class KeyButtonShape(
    val titleAr: String,
    val subtitleAr: String,
    val supportsCustomRadius: Boolean
) {
    ROUNDED_RECT(
        titleAr = "مستطيل منحني",
        subtitleAr = "مستطيل زجاجي بحواف قابلة للتعديل",
        supportsCustomRadius = true
    ),
    CIRCLE(
        titleAr = "دائري",
        subtitleAr = "أزرار دائرية متناسقة بلمسة حديثة",
        supportsCustomRadius = false
    ),
    SQUARE(
        titleAr = "مربع",
        subtitleAr = "أزرار مربعة هندسية بزوايا حادة",
        supportsCustomRadius = false
    ),
    PILL(
        titleAr = "كبسولة",
        subtitleAr = "أزرار بيضاوية ناعمة باستدارة كاملة",
        supportsCustomRadius = false
    ),
    CUT_CORNER(
        titleAr = "مشطوف كريستالي",
        subtitleAr = "زوايا مقصوصة بتصميم زجاجي ماسي",
        supportsCustomRadius = true
    )
}

enum class KeyboardLayer {
    ALPHA,
    SYMBOLS_1,
    SYMBOLS_2,
    EMOJI,
    LANGUAGE_PICKER,
    SNIPPETS,
    TRANSLATE
}

data class KeyboardConfig(
    val themeStyle: GlassThemeStyle = GlassThemeStyle.SNOW_EMERALD,
    val keyPressEffect: KeyPressEffect = KeyPressEffect.CLASSIC,
    val keyPressMotion: KeyPressMotion = KeyPressMotion.SQUISH,
    val keyTapParticle: KeyTapParticle = KeyTapParticle.NONE,
    val alwaysOnGlow: Boolean = false,
    val keyButtonShape: KeyButtonShape = KeyButtonShape.ROUNDED_RECT,
    val showKeyBackground: Boolean = true,
    val showKeyBorders: Boolean = true,
    val squircleCorners: Boolean = true,
    val compactBackspace: Boolean = true,
    val horizontalKeySpacingDp: Float = 4.5f,
    val largeKeyLabels: Boolean = false,
    val showTopRowNumbersHint: Boolean = true,
    val showLongPressSymbolsHint: Boolean = false,
    val popupSpeed: PopupSpeed = PopupSpeed.FAST,
    val bottomPaddingDp: Float = 6f,
    val liquidGlassEnabled: Boolean = false,
    val wallpaperPath: String? = null,
    val wallpaperDimAlpha: Float = 0.35f,
    val customBgHex: Long = 0xFF0E1B2E,
    val customKeyHex: Long = 0xFFFFFFFF,
    val customTextHex: Long = 0xFFF8FAFC,
    val customAccentHex: Long = 0xFF38BDF8,
    val glassOpacity: Float = 0.96f,
    val borderIntensity: Float = 0.78f,
    val keyCornerRadiusDp: Float = 13f,
    val keyHeightDp: Float = 48f,
    val showNumberRow: Boolean = true,
    val hapticEnabled: Boolean = true,
    val soundEnabled: Boolean = false,
    val keyPreviewEnabled: Boolean = true,
    val autoCapitalize: Boolean = true,
    val doubleSpacePeriod: Boolean = true,
    val enabledLanguageCodes: List<String> = listOf("ar", "en", "fr", "es", "tr", "ru", "ko", "zh"),
    val activeLanguageCode: String = "ar",
    val translateSourceCode: String = "ar",
    val translateTargetCode: String = "en",
    val appThemeMode: ThemeMode = ThemeMode.DARK,
    val customSnippets: List<String> = listOf(
        "السلام عليكم ورحمة الله وبركاته",
        "شكراً جزيلاً لك",
        "أراك قريباً إن شاء الله"
    )
) {
    fun resolvedTheme(): ResolvedGlassTheme = themeStyle.resolve(this)
}

data class ImeActivationStatus(
    val isEnabledInSystem: Boolean = false,
    val isDefaultIme: Boolean = false
)

enum class PreviewBackdropStyle(val labelAr: String) {
    AURORA_MESH("تدرج الشفق"),
    CYBER_GRID("شبكة نيون"),
    SUNSET_SILK("غروب دافئ"),
    LIGHT_WALLPAPER("خلفية نهارية")
}
