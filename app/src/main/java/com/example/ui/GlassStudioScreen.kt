package com.example.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Animation
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Flare
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.keyboard.GlassKeyboardController
import com.example.keyboard.GlassKeyboardView
import com.example.keyboard.KeyboardInputTarget
import com.example.model.GlassThemeStyle
import com.example.model.KeyButtonShape
import com.example.model.KeyPressEffect
import com.example.model.KeyPressMotion
import com.example.model.KeyTapParticle
import com.example.model.PopupSpeed
import com.example.model.ThemeCategory
import kotlin.math.roundToInt

@Composable
fun GlassStudioScreen(
    uiState: GlassBoardUiState,
    onSelectGlassTheme: (GlassThemeStyle) -> Unit,
    onThemeSearchChange: (String) -> Unit,
    onSelectThemeCategory: (ThemeCategory?) -> Unit,
    onSelectKeyPressEffect: (KeyPressEffect) -> Unit,
    onSelectKeyPressMotion: (KeyPressMotion) -> Unit,
    onSelectKeyTapParticle: (KeyTapParticle) -> Unit,
    onToggleAlwaysOnGlow: (Boolean) -> Unit,
    onSelectKeyButtonShape: (KeyButtonShape) -> Unit,
    onToggleShowKeyBackground: (Boolean) -> Unit,
    onToggleShowKeyBorders: (Boolean) -> Unit,
    onToggleSquircleCorners: (Boolean) -> Unit,
    onToggleCompactBackspace: (Boolean) -> Unit,
    onHorizontalSpacingChange: (Float) -> Unit,
    onToggleLargeLabels: (Boolean) -> Unit,
    onToggleTopRowNumbersHint: (Boolean) -> Unit,
    onToggleLongPressSymbolsHint: (Boolean) -> Unit,
    onSelectPopupSpeed: (PopupSpeed) -> Unit,
    onBottomPaddingChange: (Float) -> Unit,
    onToggleLiquidGlass: (Boolean) -> Unit,
    onPickWallpaper: (Uri, Boolean) -> Unit,
    onClearWallpaper: () -> Unit,
    onWallpaperDimChange: (Float) -> Unit,
    onApplyCustomColors: (Long, Long, Long, Long) -> Unit,
    onGlassOpacityChange: (Float) -> Unit,
    onBorderIntensityChange: (Float) -> Unit,
    onCornerRadiusChange: (Float) -> Unit,
    onKeyHeightChange: (Float) -> Unit,
    onSelectLanguage: (String) -> Unit,
    onUpdateTranslatePair: (String, String) -> Unit,
    onCommitPlayground: (String) -> Unit,
    onDeletePlayground: (Int) -> Unit,
    onGetBeforeCursor: (Int) -> String,
    modifier: Modifier = Modifier
) {
    var showColorDesigner by remember { mutableStateOf(false) }
    var pendingExtractTheme by remember { mutableStateOf(false) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onPickWallpaper(uri, pendingExtractTheme)
        }
    }

    val previewController = remember {
        GlassKeyboardController(
            inputTarget = object : KeyboardInputTarget {
                override fun commitText(text: String) = onCommitPlayground(text)
                override fun deleteBeforeCursor(count: Int) = onDeletePlayground(count)
                override fun getTextBeforeCursor(length: Int): String = onGetBeforeCursor(length)
                override fun performEditorActionOrNewline() = onCommitPlayground("\n")
                override fun switchToNextSystemIme() {}
                override fun openAppSettings() {}
                override fun hideKeyboard() {}
            },
            onSelectLanguage = onSelectLanguage,
            onUpdateTranslatePair = onUpdateTranslatePair
        )
    }

    val query = uiState.themeSearchQuery.trim().lowercase()
    val filteredThemes = remember(uiState.themeSearchQuery, uiState.selectedThemeCategory) {
        GlassThemeStyle.entries.filter { style ->
            val matchCat = uiState.selectedThemeCategory == null || style.category == uiState.selectedThemeCategory
            val matchQuery = query.isEmpty() ||
                style.titleAr.lowercase().contains(query) ||
                style.subtitleAr.lowercase().contains(query)
            matchCat && matchQuery
        }
    }
    val themeRows = remember(filteredThemes) { filteredThemes.chunked(3) }
    val motionRows = remember { KeyPressMotion.entries.chunked(3) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxSize()
                .testTag("glass_studio_list"),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item(key = "studio_header") {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "استوديو الثيمات والمظهر",
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Text(
                        text = "تصفح ${GlassThemeStyle.entries.size} ثيماً زجاجياً وكريستالياً، صمّم بألوانك أو اختر صورة خلفية مع حركات الأزرار.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item(key = "studio_live_preview") {
                GlassBackdropStage(
                    backdropStyle = uiState.backdropStyle,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(modifier = Modifier.padding(top = 12.dp)) {
                        GlassKeyboardView(
                            config = uiState.config,
                            controller = previewController,
                            isSystemIme = false
                        )
                    }
                }
            }

            item(key = "custom_builder_card") {
                CustomStudioBuilderCard(
                    config = uiState.config,
                    onOpenColorDesigner = { showColorDesigner = true },
                    onPickWallpaperOnly = {
                        pendingExtractTheme = false
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    onPickThemeFromPhoto = {
                        pendingExtractTheme = true
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    onClearWallpaper = onClearWallpaper,
                    onWallpaperDimChange = onWallpaperDimChange,
                    onLiquidGlassToggle = onToggleLiquidGlass
                )
            }

            item(key = "themes_section_title") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "معرض الثيمات (${filteredThemes.size} ثيم)",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }

                    OutlinedTextField(
                        value = uiState.themeSearchQuery,
                        onValueChange = onThemeSearchChange,
                        placeholder = { Text("ابحث عن ثيم بالاسم أو اللون…") },
                        leadingIcon = { Icon(imageVector = Icons.Rounded.Search, contentDescription = null) },
                        trailingIcon = {
                            if (uiState.themeSearchQuery.isNotEmpty()) {
                                IconButton(onClick = { onThemeSearchChange("") }) {
                                    Icon(imageVector = Icons.Rounded.Clear, contentDescription = "مسح البحث")
                                }
                            }
                        },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("theme_search_input"),
                        shape = MaterialTheme.shapes.small
                    )

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.testTag("theme_category_chips")
                    ) {
                        item(key = "all") {
                            FilterChip(
                                selected = uiState.selectedThemeCategory == null,
                                onClick = { onSelectThemeCategory(null) },
                                label = { Text("الكل") }
                            )
                        }
                        items(ThemeCategory.entries, key = { it.name }) { category ->
                            FilterChip(
                                selected = uiState.selectedThemeCategory == category,
                                onClick = {
                                    onSelectThemeCategory(
                                        if (uiState.selectedThemeCategory == category) null else category
                                    )
                                },
                                label = { Text(category.labelAr) }
                            )
                        }
                    }
                }
            }

            items(themeRows, key = { row -> row.joinToString("_") { it.name } }) { rowThemes ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowThemes.forEach { style ->
                        MiniThemeGridCard(
                            style = style,
                            config = uiState.config,
                            selected = uiState.config.themeStyle == style,
                            onClick = { onSelectGlassTheme(style) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    repeat(3 - rowThemes.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }

            item(key = "effects_section_title") {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Flare,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary
                    )
                    Text(
                        text = "الإضاءة والأشكال عند الضغط",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }

            item(key = "press_effects_row") {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.testTag("press_effects_carousel")
                ) {
                    items(KeyPressEffect.entries, key = { it.name }) { effect ->
                        KeyPressEffectCard(
                            effect = effect,
                            selected = uiState.config.keyPressEffect == effect,
                            onClick = { onSelectKeyPressEffect(effect) }
                        )
                    }
                }
            }

            item(key = "lighting_particles_card") {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StudioToggleRow(
                            title = "توهج دائم للأزرار المميزة",
                            subtitle = "الأزرار الملونة (الإدخال وShift والحذف) تتوهج بهالة ضوئية باستمرار",
                            checked = uiState.config.alwaysOnGlow,
                            onCheckedChange = onToggleAlwaysOnGlow,
                            testTag = "toggle_always_on_glow"
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        ParticleAndSpeedControls(
                            selectedParticle = uiState.config.keyTapParticle,
                            onSelectParticle = onSelectKeyTapParticle,
                            selectedSpeed = uiState.config.popupSpeed,
                            onSelectSpeed = onSelectPopupSpeed
                        )
                    }
                }
            }

            item(key = "key_motions_section_title") {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Animation,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "حركة الزر عند الضغط",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }

            items(motionRows, key = { row -> "motion_" + row.joinToString("_") { it.name } }) { rowMotions ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowMotions.forEach { motion ->
                        KeyMotionGridCard(
                            motion = motion,
                            selected = uiState.config.keyPressMotion == motion,
                            onSelect = { onSelectKeyPressMotion(motion) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            item(key = "key_shapes_section_title") {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Widgets,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "شكل أزرار لوحة المفاتيح",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }

            item(key = "key_shapes_row") {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.testTag("key_shapes_carousel")
                ) {
                    items(KeyButtonShape.entries, key = { it.name }) { buttonShape ->
                        KeyShapeOptionCard(
                            shapeOption = buttonShape,
                            cornerRadiusDp = uiState.config.keyCornerRadiusDp,
                            themeStyle = uiState.config.themeStyle,
                            config = uiState.config,
                            selected = uiState.config.keyButtonShape == buttonShape,
                            onClick = { onSelectKeyButtonShape(buttonShape) }
                        )
                    }
                }
            }

            item(key = "sliders_and_geometry_card") {
                val cfg = uiState.config
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "تفاصيل الأزرار والأبعاد",
                            style = MaterialTheme.typography.titleMedium
                        )

                        StudioToggleRow(
                            title = "خلفية الأزرار",
                            subtitle = "إظهار جسم الزجاج خلف كل حرف (أو إخفاؤه لحروف عائمة)",
                            checked = cfg.showKeyBackground,
                            onCheckedChange = onToggleShowKeyBackground,
                            testTag = "toggle_key_background"
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        StudioToggleRow(
                            title = "إطار حول الأزرار",
                            subtitle = "إظهار حواف مضيئة تحيط بكل مفتاح",
                            checked = cfg.showKeyBorders,
                            onCheckedChange = onToggleShowKeyBorders,
                            testTag = "toggle_key_borders"
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        StudioToggleRow(
                            title = "زوايا سكويركل",
                            subtitle = "انحناء ناعم متصل مثل أيقونات الآيفون",
                            checked = cfg.squircleCorners,
                            onCheckedChange = onToggleSquircleCorners,
                            testTag = "toggle_squircle"
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        StudioToggleRow(
                            title = "زر حذف بحجم زر عادي",
                            subtitle = "بدلاً من أن يكون أعرض من الحروف وتأخذ الحروف المساحة الزائدة",
                            checked = cfg.compactBackspace,
                            onCheckedChange = onToggleCompactBackspace,
                            testTag = "toggle_compact_backspace"
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        StudioToggleRow(
                            title = "أحرف كبيرة",
                            subtitle = "تكبير حجم خط الحروف لوضوح أعلى",
                            checked = cfg.largeKeyLabels,
                            onCheckedChange = onToggleLargeLabels,
                            testTag = "toggle_large_labels"
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        StudioToggleRow(
                            title = "أرقام على حروف الصف الأول",
                            subtitle = "إظهار أرقام صغيرة (1-0) في زاوية حروف الصف العلوي",
                            checked = cfg.showTopRowNumbersHint,
                            onCheckedChange = onToggleTopRowNumbersHint,
                            testTag = "toggle_top_row_numbers_hint"
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        StudioToggleRow(
                            title = "رموز على الحروف",
                            subtitle = "عرض الرمز الإضافي للضغط المطوّل في زاوية كل مفتاح",
                            checked = cfg.showLongPressSymbolsHint,
                            onCheckedChange = onToggleLongPressSymbolsHint,
                            testTag = "toggle_long_press_symbols_hint"
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        GlassSliderRow(
                            title = "شفافية الزجاج والخلفية",
                            valueText = "${(cfg.glassOpacity * 100).roundToInt()}%",
                            value = cfg.glassOpacity,
                            valueRange = 0.20f..1.0f,
                            onValueChange = onGlassOpacityChange,
                            testTag = "slider_opacity"
                        )
                        GlassSliderRow(
                            title = "توهج الحواف الزجاجية",
                            valueText = "${(cfg.borderIntensity * 100).roundToInt()}%",
                            value = cfg.borderIntensity,
                            valueRange = 0.15f..1.0f,
                            onValueChange = onBorderIntensityChange,
                            testTag = "slider_border"
                        )
                        GlassSliderRow(
                            title = if (cfg.keyButtonShape.supportsCustomRadius) {
                                "انحناء زوايا الأزرار"
                            } else {
                                "انحناء الزوايا (تلقائي لهذا الشكل)"
                            },
                            valueText = "${cfg.keyCornerRadiusDp.roundToInt()} dp",
                            value = cfg.keyCornerRadiusDp,
                            valueRange = 0f..22f,
                            enabled = cfg.keyButtonShape.supportsCustomRadius,
                            onValueChange = onCornerRadiusChange,
                            testTag = "slider_radius"
                        )
                        GlassSliderRow(
                            title = "المسافة بين الأزرار بالعرض",
                            valueText = "${cfg.horizontalKeySpacingDp.roundToInt()} dp",
                            value = cfg.horizontalKeySpacingDp,
                            valueRange = 2f..8f,
                            onValueChange = onHorizontalSpacingChange,
                            testTag = "slider_horizontal_spacing"
                        )
                        GlassSliderRow(
                            title = "ارتفاع المفاتيح",
                            valueText = "${cfg.keyHeightDp.roundToInt()} dp",
                            value = cfg.keyHeightDp,
                            valueRange = 40f..58f,
                            onValueChange = onKeyHeightChange,
                            testTag = "slider_height"
                        )
                        GlassSliderRow(
                            title = "المسافة من أسفل الشاشة",
                            valueText = "${cfg.bottomPaddingDp.roundToInt()} dp",
                            value = cfg.bottomPaddingDp,
                            valueRange = 0f..28f,
                            onValueChange = onBottomPaddingChange,
                            testTag = "slider_bottom_padding"
                        )
                    }
                }
            }

            item(key = "studio_bottom_spacer") {
                Spacer(modifier = Modifier.height(14.dp))
            }
        }
    }

    if (showColorDesigner) {
        CustomColorDesignerDialog(
            config = uiState.config,
            onApplyColors = onApplyCustomColors,
            onDismiss = { showColorDesigner = false }
        )
    }
}
