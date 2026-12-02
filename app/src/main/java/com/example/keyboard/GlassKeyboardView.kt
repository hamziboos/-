package com.example.keyboard

import android.content.Context
import android.media.AudioManager
import android.view.HapticFeedbackConstants
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Mood
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.CommonKeyboardLayers
import com.example.data.LanguageRegistry
import com.example.data.WallpaperStorage
import com.example.model.KeyActionType
import com.example.model.KeyDef
import com.example.model.KeyboardConfig
import com.example.model.KeyboardLanguage
import com.example.model.KeyboardLayer
import com.example.model.ResolvedGlassTheme

@Composable
fun GlassKeyboardView(
    config: KeyboardConfig,
    controller: GlassKeyboardController,
    isSystemIme: Boolean,
    modifier: Modifier = Modifier
) {
    val theme = config.resolvedTheme()
    val activeLang = LanguageRegistry.getByCode(config.activeLanguageCode)
    val view = LocalView.current
    val context = LocalContext.current
    val audioManager = remember(context) {
        context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    }

    val wallpaperBitmap by produceState<ImageBitmap?>(initialValue = null, config.wallpaperPath) {
        value = WallpaperStorage.loadBitmap(config.wallpaperPath)
    }

    val triggerFeedback: () -> Unit = {
        if (config.hapticEnabled) {
            view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
        }
        if (config.soundEnabled) {
            audioManager?.playSoundEffect(AudioManager.FX_KEY_CLICK, 0.45f)
        }
    }

    val backdropAlpha = if (wallpaperBitmap != null) {
        (config.wallpaperDimAlpha + 0.12f).coerceIn(0.15f, 0.85f)
    } else {
        config.glassOpacity
    }

    val backdropBrush = Brush.verticalGradient(
        colors = listOf(
            theme.baseBgStart.copy(alpha = backdropAlpha),
            theme.baseBgEnd.copy(alpha = (backdropAlpha * 0.94f).coerceIn(0.18f, 0.95f))
        )
    )

    val sheenProgress = if (config.liquidGlassEnabled) {
        val infiniteTransition = rememberInfiniteTransition(label = "liquid_glass")
        infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 5200, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "liquid_sheen"
        ).value
    } else {
        0.3f
    }

    val sheenBrush = if (config.liquidGlassEnabled) {
        Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = if (theme.isDark) 0.18f else 0.42f),
                theme.accentColor.copy(alpha = 0.08f + 0.08f * sheenProgress),
                Color.Transparent,
                Color.White.copy(alpha = 0.10f * (1f - sheenProgress))
            ),
            start = Offset(x = sheenProgress * 320f, y = 0f),
            end = Offset(x = 640f + sheenProgress * 220f, y = 520f)
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = if (theme.isDark) 0.12f else 0.32f),
                Color.Transparent,
                theme.accentColor.copy(alpha = 0.07f)
            )
        )
    }

    val topBorderColor = theme.specularBorderTop.copy(
        alpha = (0.35f + config.borderIntensity * 0.65f).coerceIn(0.2f, 1f)
    )
    val bottomBorderColor = theme.specularBorderBottom.copy(
        alpha = (0.25f + config.borderIntensity * 0.55f).coerceIn(0.15f, 0.9f)
    )

    val keyboardShape = RoundedCornerShape(
        topStart = 22.dp,
        topEnd = 22.dp,
        bottomStart = if (isSystemIme) 0.dp else 20.dp,
        bottomEnd = if (isSystemIme) 0.dp else 20.dp
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(keyboardShape)
            .background(backdropBrush)
            .border(
                width = if (config.liquidGlassEnabled) 1.2.dp else 1.dp,
                brush = Brush.verticalGradient(listOf(topBorderColor, bottomBorderColor)),
                shape = keyboardShape
            )
            .testTag("glass_keyboard_root")
    ) {
        if (wallpaperBitmap != null) {
            Image(
                bitmap = wallpaperBitmap!!,
                contentDescription = "خلفية الكيبورد",
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(backdropBrush)
            )
        }

        Box(
            modifier = Modifier
                .matchParentSize()
                .background(sheenBrush)
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = 4.dp,
                    end = 4.dp,
                    top = 6.dp,
                    bottom = (6f + config.bottomPaddingDp).dp
                ),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.36f)
                    .height(2.5.dp)
                    .align(Alignment.CenterHorizontally)
                    .clip(CircleShape)
                    .background(theme.specularBorderTop.copy(alpha = 0.5f * config.borderIntensity))
            )

            SuggestionAndUtilityBar(
                config = config,
                theme = theme,
                activeLang = activeLang,
                controller = controller,
                isSystemIme = isSystemIme,
                onFeedback = triggerFeedback
            )

            AnimatedVisibility(visible = controller.isTranslateBarOpen) {
                TranslateGlassStrip(
                    theme = theme,
                    config = config,
                    controller = controller,
                    onFeedback = triggerFeedback
                )
            }

            controller.activeAltPopupKey?.let { altKey ->
                AlternateCharGlassStrip(
                    key = altKey,
                    theme = theme,
                    shiftActive = controller.shiftMode != ShiftMode.OFF,
                    onPick = { picked ->
                        triggerFeedback()
                        controller.commitAlternateChar(picked, config)
                    },
                    onDismiss = { controller.dismissAltPopup() }
                )
            }

            when (controller.currentLayer) {
                KeyboardLayer.EMOJI -> {
                    EmojiGlassPanel(
                        theme = theme,
                        controller = controller,
                        config = config,
                        onFeedback = triggerFeedback
                    )
                }

                KeyboardLayer.LANGUAGE_PICKER -> {
                    LanguageOverlayPanel(
                        theme = theme,
                        config = config,
                        controller = controller,
                        isSystemIme = isSystemIme,
                        onFeedback = triggerFeedback
                    )
                }

                KeyboardLayer.SNIPPETS -> {
                    SnippetsOverlayPanel(
                        theme = theme,
                        config = config,
                        controller = controller,
                        onFeedback = triggerFeedback
                    )
                }

                KeyboardLayer.ALPHA,
                KeyboardLayer.SYMBOLS_1,
                KeyboardLayer.SYMBOLS_2,
                KeyboardLayer.TRANSLATE -> {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            if (config.showNumberRow && controller.currentLayer == KeyboardLayer.ALPHA) {
                                KeyRow(
                                    keys = CommonKeyboardLayers.numberRowLatin,
                                    isTopAlphaRow = false,
                                    config = config,
                                    theme = theme,
                                    controller = controller,
                                    activeLang = activeLang,
                                    keyHeightDp = (config.keyHeightDp * 0.78f).coerceAtLeast(34f),
                                    onFeedback = triggerFeedback,
                                    view = view
                                )
                            }

                            val rows = when (controller.currentLayer) {
                                KeyboardLayer.SYMBOLS_1 -> CommonKeyboardLayers.symbolsPage1(activeLang.nativeName)
                                KeyboardLayer.SYMBOLS_2 -> CommonKeyboardLayers.symbolsPage2(activeLang.nativeName)
                                else -> {
                                    if (controller.shiftMode != ShiftMode.OFF && activeLang.shiftRows != null) {
                                        activeLang.shiftRows
                                    } else {
                                        activeLang.rows
                                    }
                                }
                            }

                            rows.forEachIndexed { rowIndex, rowKeys ->
                                KeyRow(
                                    keys = rowKeys,
                                    isTopAlphaRow = controller.currentLayer == KeyboardLayer.ALPHA && rowIndex == 0,
                                    config = config,
                                    theme = theme,
                                    controller = controller,
                                    activeLang = activeLang,
                                    keyHeightDp = config.keyHeightDp,
                                    onFeedback = triggerFeedback,
                                    view = view
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SuggestionAndUtilityBar(
    config: KeyboardConfig,
    theme: ResolvedGlassTheme,
    activeLang: KeyboardLanguage,
    controller: GlassKeyboardController,
    isSystemIme: Boolean,
    onFeedback: () -> Unit
) {
    val suggestions = controller.getSuggestions(config)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(38.dp)
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        GlassToolbarIcon(
            selected = controller.currentLayer == KeyboardLayer.EMOJI,
            theme = theme,
            onClick = {
                onFeedback()
                controller.selectLayer(KeyboardLayer.EMOJI)
            }
        ) {
            Icon(
                imageVector = Icons.Rounded.Mood,
                contentDescription = "إيموجي",
                tint = if (controller.currentLayer == KeyboardLayer.EMOJI) theme.accentColor else theme.keyTextColor,
                modifier = Modifier.size(19.dp)
            )
        }

        GlassToolbarIcon(
            selected = controller.isTranslateBarOpen,
            theme = theme,
            modifier = Modifier.testTag("toolbar_translate_btn"),
            onClick = {
                onFeedback()
                controller.toggleTranslateBar(config)
            }
        ) {
            Icon(
                imageVector = Icons.Rounded.Translate,
                contentDescription = "ترجمة جوجل",
                tint = if (controller.isTranslateBarOpen) theme.accentColor else theme.keyTextColor,
                modifier = Modifier.size(18.dp)
            )
        }

        GlassToolbarIcon(
            selected = controller.currentLayer == KeyboardLayer.LANGUAGE_PICKER,
            theme = theme,
            onClick = {
                onFeedback()
                controller.selectLayer(KeyboardLayer.LANGUAGE_PICKER)
            }
        ) {
            Text(
                text = activeLang.shortBadge,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = if (controller.currentLayer == KeyboardLayer.LANGUAGE_PICKER) theme.accentColor else theme.secondaryTextColor
            )
        }

        val inlineViews = controller.inlineAutofillViews
        if (inlineViews.isNotEmpty() && controller.currentLayer == KeyboardLayer.ALPHA) {
            LazyRow(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items(inlineViews, key = { System.identityHashCode(it) }) { inlineView ->
                    AndroidView(
                        factory = { ctx ->
                            FrameLayout(ctx).apply {
                                (inlineView.parent as? ViewGroup)?.removeView(inlineView)
                                addView(
                                    inlineView,
                                    FrameLayout.LayoutParams(
                                        ViewGroup.LayoutParams.WRAP_CONTENT,
                                        ViewGroup.LayoutParams.WRAP_CONTENT
                                    )
                                )
                            }
                        },
                        modifier = Modifier.height(34.dp)
                    )
                }
            }
        } else if (suggestions.isNotEmpty() && controller.currentLayer == KeyboardLayer.ALPHA) {
            LazyRow(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (activeLang.usesPinyinComposer && controller.currentWordBuffer.isNotEmpty()) {
                    item(key = "pinyin_buf") {
                        Surface(
                            color = theme.accentColor.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(0.8.dp, theme.accentColor.copy(alpha = 0.5f))
                        ) {
                            Text(
                                text = controller.currentWordBuffer,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = theme.accentColor,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
                items(suggestions, key = { it }) { word ->
                    Surface(
                        onClick = {
                            onFeedback()
                            controller.commitSuggestion(word, activeLang, config)
                        },
                        color = theme.keySurface.copy(alpha = if (theme.isDark) 0.12f else 0.65f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(0.6.dp, theme.specularBorderTop.copy(alpha = 0.35f))
                    ) {
                        Text(
                            text = word,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = theme.keyTextColor,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            maxLines = 1
                        )
                    }
                }
            }
        } else {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                GlassToolbarIcon(
                    selected = controller.currentLayer == KeyboardLayer.SNIPPETS,
                    theme = theme,
                    onClick = {
                        onFeedback()
                        controller.selectLayer(KeyboardLayer.SNIPPETS)
                    }
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Bookmark,
                        contentDescription = "العبارات السريعة",
                        tint = if (controller.currentLayer == KeyboardLayer.SNIPPETS) theme.accentColor else theme.keyTextColor,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Text(
                    text = activeLang.nativeName,
                    fontSize = 12.sp,
                    color = theme.secondaryTextColor.copy(alpha = 0.85f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center
                )
            }
        }

        GlassToolbarIcon(
            selected = false,
            theme = theme,
            onClick = {
                onFeedback()
                controller.openAppSettings()
            }
        ) {
            Icon(
                imageVector = Icons.Rounded.Settings,
                contentDescription = "إعدادات",
                tint = theme.keyTextColor.copy(alpha = 0.88f),
                modifier = Modifier.size(18.dp)
            )
        }

        if (isSystemIme) {
            GlassToolbarIcon(
                selected = false,
                theme = theme,
                onClick = {
                    onFeedback()
                    controller.hideKeyboard()
                }
            ) {
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = "إخفاء",
                    tint = theme.keyTextColor.copy(alpha = 0.88f),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun GlassToolbarIcon(
    selected: Boolean,
    theme: ResolvedGlassTheme,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    Surface(
        onClick = onClick,
        color = if (selected) {
            theme.accentColor.copy(alpha = 0.24f)
        } else {
            theme.keySurface.copy(alpha = if (theme.isDark) 0.11f else 0.55f)
        },
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(
            width = 0.8.dp,
            color = if (selected) theme.accentColor.copy(alpha = 0.7f) else theme.specularBorderTop.copy(alpha = 0.35f)
        ),
        modifier = modifier.size(34.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            content()
        }
    }
}

@Composable
private fun KeyRow(
    keys: List<KeyDef>,
    isTopAlphaRow: Boolean,
    config: KeyboardConfig,
    theme: ResolvedGlassTheme,
    controller: GlassKeyboardController,
    activeLang: KeyboardLanguage,
    keyHeightDp: Float,
    onFeedback: () -> Unit,
    view: View
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(config.horizontalKeySpacingDp.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        keys.forEachIndexed { idx, key ->
            val hintDigit = if (isTopAlphaRow && keys.size >= 9 && idx < 10) {
                ((idx + 1) % 10).toString()
            } else {
                null
            }
            val effectiveWeight = if (key.actionType == KeyActionType.BACKSPACE && config.compactBackspace) {
                1.0f
            } else {
                key.weight
            }
            GlassKeyButton(
                key = key,
                topHintDigit = hintDigit,
                config = config,
                theme = theme,
                controller = controller,
                activeLang = activeLang,
                keyHeightDp = keyHeightDp,
                onFeedback = onFeedback,
                view = view,
                modifier = Modifier.weight(effectiveWeight)
            )
        }
    }
}
