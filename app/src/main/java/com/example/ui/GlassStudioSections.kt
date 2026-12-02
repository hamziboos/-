package com.example.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.GlassThemeStyle
import com.example.model.KeyButtonShape
import com.example.model.KeyPressEffect
import com.example.model.KeyPressMotion
import com.example.model.KeyTapParticle
import com.example.model.KeyboardConfig
import com.example.model.PopupSpeed
import kotlinx.coroutines.launch

@Composable
fun MiniThemeGridCard(
    style: GlassThemeStyle,
    config: KeyboardConfig,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = style.resolve(config)
    val shape = RoundedCornerShape(14.dp)

    Column(
        modifier = modifier
            .clip(shape)
            .clickable(onClick = onClick)
            .testTag("glass_theme_card_${style.name}"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(Brush.verticalGradient(listOf(palette.baseBgStart, palette.baseBgEnd)))
                .border(
                    width = if (selected) 2.2.dp else 1.dp,
                    color = if (selected) palette.accentColor else palette.specularBorderTop.copy(alpha = 0.45f),
                    shape = shape
                )
                .padding(horizontal = 5.dp, vertical = 6.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                val miniRows = listOf(
                    listOf("ض", "ص", "ث", "ق", "ف", "غ"),
                    listOf("ش", "س", "ي", "ب", "ل", "ا"),
                    listOf("ئ", "ء", "ؤ", "ر", "ى", "⌫")
                )
                miniRows.forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        row.forEach { ch ->
                            val isDel = ch == "⌫"
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(14.dp)
                                    .clip(RoundedCornerShape(3.5.dp))
                                    .background(
                                        when {
                                            isDel && palette.backspaceHighlight != null -> palette.backspaceHighlight
                                            isDel -> palette.specialKeySurface.copy(alpha = 0.35f)
                                            else -> palette.keySurface.copy(alpha = if (palette.isDark) 0.16f else 0.88f)
                                        }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = ch,
                                    fontSize = 6.5.sp,
                                    color = palette.keyTextColor,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1.2f)
                            .height(14.dp)
                            .clip(RoundedCornerShape(3.5.dp))
                            .background(palette.specialKeySurface.copy(alpha = 0.3f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "123", fontSize = 6.sp, color = palette.keyTextColor)
                    }
                    Box(
                        modifier = Modifier
                            .weight(3.2f)
                            .height(14.dp)
                            .clip(RoundedCornerShape(3.5.dp))
                            .background(palette.keySurface.copy(alpha = if (palette.isDark) 0.16f else 0.88f))
                    )
                    Box(
                        modifier = Modifier
                            .weight(1.4f)
                            .height(14.dp)
                            .clip(RoundedCornerShape(3.5.dp))
                            .background(
                                if (palette.enterUsesKeySurface) palette.keySurface else palette.accentColor
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "↵",
                            fontSize = 7.sp,
                            color = if (palette.enterUsesKeySurface) palette.keyTextColor else palette.onAccentColor
                        )
                    }
                }
            }

            if (selected) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "مختار",
                    tint = palette.accentColor,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .size(16.dp)
                )
            }
        }

        Text(
            text = style.titleAr,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            ),
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun KeyPressEffectCard(
    effect: KeyPressEffect,
    selected: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .widthIn(min = 172.dp, max = 205.dp)
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick)
            .testTag("press_effect_card_${effect.name}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = if (selected) 1.6.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .height(14.dp)
                        .weight(1f)
                        .clip(CircleShape)
                        .background(Brush.horizontalGradient(effect.previewColors))
                )
                if (selected) {
                    Spacer(modifier = Modifier.size(6.dp))
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = "مفعّل",
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Text(
                text = effect.titleAr,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = effect.subtitleAr,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun KeyShapeOptionCard(
    shapeOption: KeyButtonShape,
    cornerRadiusDp: Float,
    themeStyle: GlassThemeStyle,
    config: KeyboardConfig,
    selected: Boolean,
    onClick: () -> Unit
) {
    val palette = themeStyle.resolve(config)
    val previewShape = when (shapeOption) {
        KeyButtonShape.ROUNDED_RECT -> RoundedCornerShape(cornerRadiusDp.dp)
        KeyButtonShape.CIRCLE -> CircleShape
        KeyButtonShape.SQUARE -> RoundedCornerShape(2.dp)
        KeyButtonShape.PILL -> CircleShape
        KeyButtonShape.CUT_CORNER -> CutCornerShape(cornerRadiusDp.coerceAtLeast(6f).dp)
    }
    val previewWidth = when (shapeOption) {
        KeyButtonShape.CIRCLE, KeyButtonShape.SQUARE -> 34.dp
        else -> 54.dp
    }

    Card(
        modifier = Modifier
            .widthIn(min = 166.dp, max = 196.dp)
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick)
            .testTag("key_shape_card_${shapeOption.name}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = if (selected) 1.6.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(width = previewWidth, height = 34.dp)
                        .clip(previewShape)
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    palette.keySurface.copy(alpha = 0.25f),
                                    palette.accentColor.copy(alpha = 0.35f)
                                )
                            )
                        )
                        .border(1.2.dp, palette.accentColor, previewShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "ع",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                if (selected) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = "مختار",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Text(
                text = shapeOption.titleAr,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = shapeOption.subtitleAr,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun KeyMotionGridCard(
    motion: KeyPressMotion,
    selected: Boolean,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier
) {
    val anim = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    val mp = anim.value

    Card(
        modifier = modifier
            .clip(MaterialTheme.shapes.medium)
            .clickable {
                onSelect()
                scope.launch {
                    anim.snapTo(0f)
                    anim.animateTo(
                        targetValue = 1f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessHigh
                        )
                    )
                    anim.animateTo(0f, animationSpec = tween(150))
                }
            }
            .testTag("key_motion_card_${motion.name}"),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
            } else {
                MaterialTheme.colorScheme.surface
            }
        ),
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .graphicsLayer {
                        when (motion) {
                            KeyPressMotion.NONE -> Unit
                            KeyPressMotion.SQUISH -> { scaleX = 1f - 0.14f * mp; scaleY = 1f - 0.14f * mp }
                            KeyPressMotion.BOUNCE -> { translationY = -10f * mp }
                            KeyPressMotion.ZOOM_IN -> { scaleX = 1f + 0.18f * mp; scaleY = 1f + 0.18f * mp }
                            KeyPressMotion.TILT -> { rotationZ = 10f * mp }
                            KeyPressMotion.SHAKE -> { translationX = kotlin.math.sin(mp * Math.PI.toFloat() * 4f) * 6f }
                            KeyPressMotion.DIVE -> { scaleX = 1f - 0.18f * mp; scaleY = 1f - 0.18f * mp; rotationX = 18f * mp }
                            KeyPressMotion.FLIP -> { rotationY = 30f * mp }
                            KeyPressMotion.JELLY -> { scaleX = 1f + 0.16f * mp; scaleY = 1f - 0.14f * mp }
                        }
                    }
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        if (selected) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.surfaceVariant
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "A",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                )
            }
            Text(
                text = motion.titleAr,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun CustomStudioBuilderCard(
    config: KeyboardConfig,
    onOpenColorDesigner: () -> Unit,
    onPickWallpaperOnly: () -> Unit,
    onPickThemeFromPhoto: () -> Unit,
    onClearWallpaper: () -> Unit,
    onWallpaperDimChange: (Float) -> Unit,
    onLiquidGlassToggle: (Boolean) -> Unit
) {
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
                text = "صمّم ثيمك وخلفية الزجاج",
                style = MaterialTheme.typography.titleMedium
            )

            Surface(
                onClick = onOpenColorDesigner,
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("open_custom_color_designer_btn")
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Palette,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "صمّم ثيماً بألوانك",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "اختر لون الخلفية والأزرار والحروف وزر الإدخال بحرية",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onPickWallpaperOnly,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("pick_wallpaper_btn"),
                    shape = MaterialTheme.shapes.small
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Image,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("اختيار صورة خلفية", maxLines = 1)
                }

                OutlinedButton(
                    onClick = onPickThemeFromPhoto,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("theme_from_photo_btn"),
                    shape = MaterialTheme.shapes.small
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoFixHigh,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("ثيم من صورة", maxLines = 1)
                }
            }

            if (config.wallpaperPath != null) {
                GlassSliderRow(
                    title = "تعتيم صورة الخلفية لوضوح الحروف",
                    valueText = "${(config.wallpaperDimAlpha * 100).toInt()}%",
                    value = config.wallpaperDimAlpha,
                    valueRange = 0f..0.75f,
                    onValueChange = onWallpaperDimChange,
                    testTag = "slider_wallpaper_dim"
                )

                OutlinedButton(
                    onClick = onClearWallpaper,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 44.dp),
                    shape = MaterialTheme.shapes.small
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("إزالة صورة الخلفية")
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            StudioToggleRow(
                title = "زجاج سائل متحرك",
                subtitle = "إضاءة زجاجية متموجة ولمعان حي على سطح الكيبورد",
                checked = config.liquidGlassEnabled,
                onCheckedChange = onLiquidGlassToggle,
                testTag = "toggle_liquid_glass",
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.WaterDrop,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            )
        }
    }
}

@Composable
fun CustomColorDesignerDialog(
    config: KeyboardConfig,
    onApplyColors: (bgHex: Long, keyHex: Long, textHex: Long, accentHex: Long) -> Unit,
    onDismiss: () -> Unit
) {
    var bgHex by remember { mutableLongStateOf(config.customBgHex) }
    var keyHex by remember { mutableLongStateOf(config.customKeyHex) }
    var textHex by remember { mutableLongStateOf(config.customTextHex) }
    var accentHex by remember { mutableLongStateOf(config.customAccentHex) }

    val bgSwatches = listOf(0xFF0E1B2E, 0xFF1A103D, 0xFF090D12, 0xFF280B1D, 0xFF051C16, 0xFF2A1220, 0xFFEAF2FA)
    val keySwatches = listOf(0xFFFFFFFF, 0xFFD8E4F0, 0xFFE9D5FF, 0xFFFCE7F3, 0xFFFFF3E0, 0xFFCCFBF1, 0xFF1E293B)
    val textSwatches = listOf(0xFFF8FAFC, 0xFFE2E8F0, 0xFF0F172A, 0xFF7DD3FC, 0xFFFDE68A, 0xFFFBCFE8)
    val accentSwatches = listOf(0xFF38BDF8, 0xFF2DD4BF, 0xFFA78BFA, 0xFFF472B6, 0xFFFBBF24, 0xFF10B981, 0xFFFB7185)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "صمّم ثيماً بألوانك",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SwatchPickerRow("لون الخلفية", bgSwatches, bgHex) { bgHex = it }
                SwatchPickerRow("لون المفاتيح", keySwatches, keyHex) { keyHex = it }
                SwatchPickerRow("لون الحروف", textSwatches, textHex) { textHex = it }
                SwatchPickerRow("لون زر الإدخال والتمييز", accentSwatches, accentHex) { accentHex = it }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onApplyColors(bgHex, keyHex, textHex, accentHex)
                    onDismiss()
                },
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("تطبيق الثيم المخصّص")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("إلغاء")
            }
        }
    )
}

@Composable
private fun SwatchPickerRow(
    label: String,
    swatches: List<Long>,
    selectedHex: Long,
    onPick: (Long) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(text = label, style = MaterialTheme.typography.labelLarge)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(swatches) { hex ->
                val isSelected = hex == selectedHex
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Color(hex.toInt()))
                        .border(
                            width = if (isSelected) 2.5.dp else 1.dp,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                            shape = CircleShape
                        )
                        .clickable { onPick(hex) }
                )
            }
        }
    }
}

@Composable
fun StudioToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
    leadingIcon: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        if (leadingIcon != null) {
            leadingIcon()
            Spacer(modifier = Modifier.width(10.dp))
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(text = title, style = MaterialTheme.typography.titleSmall)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag)
        )
    }
}

@Composable
fun GlassSliderRow(
    title: String,
    valueText: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    enabled: Boolean = true,
    onValueChange: (Float) -> Unit,
    testTag: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                color = if (enabled) {
                    MaterialTheme.colorScheme.onSurface
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = if (enabled) 0.6f else 0.3f),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = valueText,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            enabled = enabled,
            modifier = Modifier.testTag(testTag)
        )
    }
}

@Composable
fun ParticleAndSpeedControls(
    selectedParticle: KeyTapParticle,
    onSelectParticle: (KeyTapParticle) -> Unit,
    selectedSpeed: PopupSpeed,
    onSelectSpeed: (PopupSpeed) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(text = "أشكال تتطاير من الزر", style = MaterialTheme.typography.titleSmall)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(KeyTapParticle.entries, key = { it.name }) { particle ->
                FilterChip(
                    selected = selectedParticle == particle,
                    onClick = { onSelectParticle(particle) },
                    label = {
                        Text(
                            text = if (particle.symbol.isNotEmpty()) "${particle.symbol} ${particle.titleAr}" else particle.titleAr
                        )
                    }
                )
            }
        }

        Text(text = "سرعة ظهور الحرف", style = MaterialTheme.typography.titleSmall)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PopupSpeed.entries.forEach { speed ->
                FilterChip(
                    selected = selectedSpeed == speed,
                    onClick = { onSelectSpeed(speed) },
                    modifier = Modifier.weight(1f),
                    label = {
                        Text(
                            text = speed.titleAr,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                )
            }
        }
    }
}
