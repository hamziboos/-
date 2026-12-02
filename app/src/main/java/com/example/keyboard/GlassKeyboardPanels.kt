package com.example.keyboard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CommonKeyboardLayers
import com.example.data.GoogleTranslateEngine
import com.example.data.LanguageRegistry
import com.example.model.KeyActionType
import com.example.model.KeyDef
import com.example.model.KeyboardConfig
import com.example.model.KeyboardLayer
import com.example.model.ResolvedGlassTheme

@Composable
fun TranslateGlassStrip(
    theme: ResolvedGlassTheme,
    config: KeyboardConfig,
    controller: GlassKeyboardController,
    onFeedback: () -> Unit
) {
    val context = LocalContext.current
    val srcLang = GoogleTranslateEngine.getOption(config.translateSourceCode)
    val dstLang = GoogleTranslateEngine.getOption(config.translateTargetCode)

    Surface(
        color = theme.popupSurface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, theme.accentColor.copy(alpha = 0.55f)),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp)
            .testTag("keyboard_translate_strip")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            // Header row: Source <-> Target + Google Translate App shortcut + Close
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Translate,
                    contentDescription = null,
                    tint = theme.accentColor,
                    modifier = Modifier.size(16.dp)
                )

                Surface(
                    onClick = {
                        onFeedback()
                        controller.cycleTranslateSource(config)
                    },
                    color = theme.keySurface.copy(alpha = if (theme.isDark) 0.14f else 0.7f),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(0.7.dp, theme.specularBorderTop.copy(alpha = 0.4f)),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = srcLang.arabicName,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = theme.keyTextColor,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 5.dp)
                    )
                }

                Surface(
                    onClick = {
                        onFeedback()
                        controller.swapTranslateLanguages(config)
                    },
                    color = theme.accentColor.copy(alpha = 0.22f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SwapHoriz,
                            contentDescription = "تبديل لغتي الترجمة",
                            tint = theme.accentColor,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Surface(
                    onClick = {
                        onFeedback()
                        controller.cycleTranslateTarget(config)
                    },
                    color = theme.keySurface.copy(alpha = if (theme.isDark) 0.14f else 0.7f),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(0.7.dp, theme.specularBorderTop.copy(alpha = 0.4f)),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = dstLang.arabicName,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = theme.accentColor,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 5.dp)
                    )
                }

                Surface(
                    onClick = {
                        onFeedback()
                        GoogleTranslateEngine.openInGoogleTranslate(
                            context = context,
                            text = controller.translateDraftText,
                            sourceCode = config.translateSourceCode,
                            targetCode = config.translateTargetCode
                        )
                    },
                    color = theme.keySurface.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Box(
                        modifier = Modifier.padding(6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.OpenInNew,
                            contentDescription = "فتح في ترجمة جوجل",
                            tint = theme.secondaryTextColor,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }

                Surface(
                    onClick = {
                        onFeedback()
                        controller.toggleTranslateBar(config)
                    },
                    color = theme.keySurface.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Box(
                        modifier = Modifier.padding(6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "إغلاق الترجمة",
                            tint = theme.keyTextColor.copy(alpha = 0.8f),
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }

            // Input draft + Live Google Translation result
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = controller.translateDraftText.ifEmpty { "اكتب النص هنا للترجمة الفورية…" },
                        fontSize = 12.5.sp,
                        color = if (controller.translateDraftText.isEmpty()) {
                            theme.secondaryTextColor.copy(alpha = 0.65f)
                        } else {
                            theme.keyTextColor
                        },
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    when {
                        controller.isTranslating -> {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(12.dp),
                                    strokeWidth = 1.6.dp,
                                    color = theme.accentColor
                                )
                                Text(
                                    text = "جاري الترجمة عبر ترجمة جوجل…",
                                    fontSize = 11.sp,
                                    color = theme.accentColor
                                )
                            }
                        }

                        controller.translateError != null -> {
                            Text(
                                text = controller.translateError.orEmpty(),
                                fontSize = 11.sp,
                                color = androidx.compose.ui.graphics.Color(0xFFFBBF24),
                                maxLines = 2
                            )
                        }

                        controller.translatedText.isNotBlank() -> {
                            Text(
                                text = controller.translatedText,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = theme.accentColor,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                if (controller.translatedText.isNotBlank() || controller.translateDraftText.isNotBlank()) {
                    Surface(
                        onClick = {
                            onFeedback()
                            controller.insertTranslatedText()
                        },
                        color = theme.accentColor,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.testTag("insert_translation_btn")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Send,
                                contentDescription = "إدراج الترجمة",
                                tint = theme.onAccentColor,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "إدراج",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = theme.onAccentColor
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AlternateCharGlassStrip(
    key: KeyDef,
    theme: ResolvedGlassTheme,
    shiftActive: Boolean,
    onPick: (String) -> Unit,
    onDismiss: () -> Unit
) {
    Surface(
        color = theme.popupSurface,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, theme.accentColor.copy(alpha = 0.65f)),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp)
    ) {
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val alts = key.longPressAlts.map { if (shiftActive) it.uppercase() else it }
            items(alts) { alt ->
                Surface(
                    onClick = { onPick(alt) },
                    color = theme.accentColor.copy(alpha = 0.18f),
                    shape = RoundedCornerShape(9.dp),
                    border = BorderStroke(0.7.dp, theme.specularBorderTop.copy(alpha = 0.4f))
                ) {
                    Text(
                        text = alt,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = theme.keyTextColor,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
            item {
                Surface(
                    onClick = onDismiss,
                    color = androidx.compose.ui.graphics.Color.Transparent,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "✕",
                        fontSize = 14.sp,
                        color = theme.secondaryTextColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun EmojiGlassPanel(
    theme: ResolvedGlassTheme,
    controller: GlassKeyboardController,
    config: KeyboardConfig,
    onFeedback: () -> Unit
) {
    val groups = CommonKeyboardLayers.emojiGroups
    val currentGroup = groups.getOrElse(controller.selectedEmojiGroupIndex) { groups.first() }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(225.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(groups.indices.toList()) { index ->
                val group = groups[index]
                val selected = controller.selectedEmojiGroupIndex == index
                Surface(
                    onClick = {
                        onFeedback()
                        controller.selectEmojiGroup(index)
                    },
                    color = if (selected) theme.accentColor.copy(alpha = 0.25f) else theme.keySurface.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(0.8.dp, if (selected) theme.accentColor else theme.specularBorderTop.copy(alpha = 0.3f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(text = group.icon, fontSize = 14.sp)
                        Text(
                            text = group.titleAr,
                            fontSize = 12.sp,
                            color = if (selected) theme.accentColor else theme.keyTextColor
                        )
                    }
                }
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 42.dp),
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            contentPadding = PaddingValues(4.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            items(currentGroup.emojis) { emoji ->
                Surface(
                    onClick = {
                        onFeedback()
                        controller.commitEmoji(emoji, config)
                    },
                    color = theme.keySurface.copy(alpha = if (theme.isDark) 0.08f else 0.5f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.height(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(text = emoji, fontSize = 21.sp)
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                onClick = {
                    onFeedback()
                    controller.selectLayer(KeyboardLayer.ALPHA)
                },
                color = theme.accentColor.copy(alpha = 0.24f),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(0.8.dp, theme.accentColor.copy(alpha = 0.6f))
            ) {
                Text(
                    text = "عودة للأحرف",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = theme.keyTextColor,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                )
            }

            Surface(
                onClick = {
                    onFeedback()
                    controller.onKeyPress(KeyDef(label = "⌫", actionType = KeyActionType.BACKSPACE), config)
                },
                color = theme.keySurface.copy(alpha = 0.16f),
                shape = RoundedCornerShape(10.dp)
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Backspace,
                        contentDescription = "حذف",
                        tint = theme.keyTextColor,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun LanguageOverlayPanel(
    theme: ResolvedGlassTheme,
    config: KeyboardConfig,
    controller: GlassKeyboardController,
    isSystemIme: Boolean,
    onFeedback: () -> Unit
) {
    val enabled = LanguageRegistry.getEnabledLanguages(config.enabledLanguageCodes)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(225.dp)
            .padding(horizontal = 6.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "اختر لغة الكتابة (${enabled.size} مفعّلة من ${LanguageRegistry.allLanguages.size})",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = theme.keyTextColor
            )
            Surface(
                onClick = {
                    onFeedback()
                    controller.selectLayer(KeyboardLayer.ALPHA)
                },
                color = theme.keySurface.copy(alpha = 0.16f),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = "إغلاق",
                    fontSize = 11.5.sp,
                    color = theme.secondaryTextColor,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(enabled, key = { it.code }) { lang ->
                val isSelected = lang.code == config.activeLanguageCode
                Surface(
                    onClick = {
                        onFeedback()
                        controller.switchLanguageExplicit(lang.code)
                    },
                    color = if (isSelected) theme.accentColor.copy(alpha = 0.28f) else theme.keySurface.copy(alpha = if (theme.isDark) 0.12f else 0.65f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(
                        width = if (isSelected) 1.2.dp else 0.7.dp,
                        color = if (isSelected) theme.accentColor else theme.specularBorderTop.copy(alpha = 0.35f)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = lang.nativeName,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = theme.keyTextColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = lang.arabicName,
                                fontSize = 11.sp,
                                color = theme.secondaryTextColor,
                                maxLines = 1
                            )
                        }
                        Text(
                            text = lang.shortBadge,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = theme.accentColor
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                onClick = {
                    onFeedback()
                    controller.openAppSettings()
                },
                color = theme.accentColor.copy(alpha = 0.22f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "إدارة كل اللغات (${LanguageRegistry.allLanguages.size}+)",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = theme.keyTextColor,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }
            if (isSystemIme) {
                Surface(
                    onClick = {
                        onFeedback()
                        controller.switchToSystemIme()
                    },
                    color = theme.keySurface.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(0.9f)
                ) {
                    Text(
                        text = "كيبورد النظام التالي",
                        fontSize = 12.sp,
                        color = theme.secondaryTextColor,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun SnippetsOverlayPanel(
    theme: ResolvedGlassTheme,
    config: KeyboardConfig,
    controller: GlassKeyboardController,
    onFeedback: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(225.dp)
            .padding(horizontal = 6.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "العبارات الجاهزة للإدراج السريع",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = theme.keyTextColor
            )
            Surface(
                onClick = {
                    onFeedback()
                    controller.selectLayer(KeyboardLayer.ALPHA)
                },
                color = theme.keySurface.copy(alpha = 0.16f),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = "عودة",
                    fontSize = 11.5.sp,
                    color = theme.secondaryTextColor,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }

        if (config.customSnippets.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "أضف عباراتك السريعة من تبويب الإعدادات في التطبيق.",
                    fontSize = 12.5.sp,
                    color = theme.secondaryTextColor,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(1),
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(config.customSnippets) { snippet ->
                    Surface(
                        onClick = {
                            onFeedback()
                            controller.commitSnippet(snippet, config)
                        },
                        color = theme.keySurface.copy(alpha = if (theme.isDark) 0.12f else 0.7f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(0.7.dp, theme.specularBorderTop.copy(alpha = 0.35f))
                    ) {
                        Text(
                            text = snippet,
                            fontSize = 13.5.sp,
                            color = theme.keyTextColor,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                        )
                    }
                }
            }
        }
    }
}
