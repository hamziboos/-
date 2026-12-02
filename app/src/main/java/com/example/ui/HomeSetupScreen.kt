package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.LanguageRegistry
import com.example.keyboard.GlassKeyboardController
import com.example.keyboard.GlassKeyboardView
import com.example.keyboard.KeyboardInputTarget
import com.example.model.ImeActivationStatus
import com.example.model.PreviewBackdropStyle
import com.example.ui.theme.StatusActiveGreen
import com.example.ui.theme.StatusWarningAmber

@Composable
fun HomeSetupScreen(
    uiState: GlassBoardUiState,
    onOpenImeSettings: () -> Unit,
    onShowImePicker: () -> Unit,
    onSelectBackdrop: (PreviewBackdropStyle) -> Unit,
    onSelectLanguage: (String) -> Unit,
    onUpdateTranslatePair: (String, String) -> Unit,
    onCommitPlayground: (String) -> Unit,
    onDeletePlayground: (Int) -> Unit,
    onGetBeforeCursor: (Int) -> String,
    onClearPlayground: () -> Unit,
    onNavigateToLanguages: () -> Unit,
    onNavigateToStudio: () -> Unit,
    modifier: Modifier = Modifier
) {
    val playgroundController = remember {
        GlassKeyboardController(
            inputTarget = object : KeyboardInputTarget {
                override fun commitText(text: String) = onCommitPlayground(text)
                override fun deleteBeforeCursor(count: Int) = onDeletePlayground(count)
                override fun getTextBeforeCursor(length: Int): String = onGetBeforeCursor(length)
                override fun performEditorActionOrNewline() = onCommitPlayground("\n")
                override fun switchToNextSystemIme() = onShowImePicker()
                override fun openAppSettings() = onNavigateToStudio()
                override fun hideKeyboard() {}
            },
            onSelectLanguage = onSelectLanguage,
            onUpdateTranslatePair = onUpdateTranslatePair
        )
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxSize()
                .testTag("home_setup_list"),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item(key = "header_hero") {
                ActivationStatusCard(
                    status = uiState.imeStatus,
                    enabledLangCount = uiState.config.enabledLanguageCodes.size,
                    totalLangCount = LanguageRegistry.allLanguages.size,
                    onOpenImeSettings = onOpenImeSettings,
                    onShowImePicker = onShowImePicker
                )
            }

            item(key = "playground_header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "معاينة وتجربة الزجاج مباشرة",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = "اكتب بالكيبورد الزجاجي أدناه وجرّب تبديل اللغات والشفافية",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = onClearPlayground,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("clear_playground_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CleaningServices,
                            contentDescription = "مسح النص",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            item(key = "backdrop_chips") {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    items(PreviewBackdropStyle.entries, key = { it.name }) { style ->
                        FilterChip(
                            selected = uiState.backdropStyle == style,
                            onClick = { onSelectBackdrop(style) },
                            modifier = Modifier.heightIn(min = 42.dp),
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Layers,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = { Text(style.labelAr) }
                        )
                    }
                }
            }

            item(key = "glass_playground_stage") {
                GlassBackdropStage(
                    backdropStyle = uiState.backdropStyle,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Frosted glass text output box inside the stage
                        Surface(
                            color = Color(0xFF0A1420).copy(alpha = 0.56f),
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 8.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "شاشة التجربة الفورية",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color(0xFF7DD3FC)
                                    )
                                    val activeLang = LanguageRegistry.getByCode(uiState.config.activeLanguageCode)
                                    Text(
                                        text = "${activeLang.nativeName} (${activeLang.shortBadge})",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color(0xFFA7F3D0)
                                    )
                                }
                                Text(
                                    text = uiState.playgroundValue.text.ifEmpty { "ابدأ بالكتابة عبر المفاتيح الزجاجية…" },
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (uiState.playgroundValue.text.isEmpty()) {
                                        Color.White.copy(alpha = 0.55f)
                                    } else {
                                        Color.White
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 52.dp)
                                        .testTag("playground_text_display")
                                )
                            }
                        }

                        // Real interactive GlassKeyboardView right inside the app!
                        GlassKeyboardView(
                            config = uiState.config,
                            controller = playgroundController,
                            isSystemIme = false
                        )
                    }
                }
            }

            item(key = "quick_shortcuts") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onNavigateToLanguages,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("quick_languages_btn"),
                        shape = MaterialTheme.shapes.small
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SwapHoriz,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("تفعيل كل اللغات (${LanguageRegistry.allLanguages.size})")
                    }

                    OutlinedButton(
                        onClick = onNavigateToStudio,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("quick_studio_btn"),
                        shape = MaterialTheme.shapes.small
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Palette,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("تعديل الزجاج")
                    }
                }
            }

            item(key = "system_ime_test_field") {
                var systemTestText = androidx.compose.runtime.remember {
                    androidx.compose.runtime.mutableStateOf("")
                }
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Keyboard,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "اختبار كيبورد النظام الفعلي",
                                style = MaterialTheme.typography.titleSmall
                            )
                        }
                        OutlinedTextField(
                            value = systemTestText.value,
                            onValueChange = { systemTestText.value = it },
                            placeholder = { Text("اضغط هنا لاستدعاء لوحة مفاتيح النظام على هاتفك…") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("system_ime_test_input"),
                            shape = MaterialTheme.shapes.small
                        )
                    }
                }
            }

            item(key = "home_developer_card") {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_developer_card"),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                                        MaterialTheme.colorScheme.secondary.copy(alpha = 0.06f),
                                        Color.Transparent
                                    )
                                )
                            )
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                            shape = CircleShape,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
                            modifier = Modifier.size(42.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Code,
                                    contentDescription = stringResource(R.string.developer_section_title),
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = stringResource(R.string.developer_section_title),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = stringResource(R.string.developer_credit_message),
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            item(key = "home_bottom_spacer") {
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun ActivationStatusCard(
    status: ImeActivationStatus,
    enabledLangCount: Int,
    totalLangCount: Int,
    onOpenImeSettings: () -> Unit,
    onShowImePicker: () -> Unit
) {
    val isFullyActive = status.isEnabledInSystem && status.isDefaultIme
    val accent = if (isFullyActive) StatusActiveGreen else StatusWarningAmber

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("activation_status_card"),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                            MaterialTheme.colorScheme.secondary.copy(alpha = 0.06f),
                            Color.Transparent
                        )
                    )
                )
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = "كيبورد زهراء • GlassBoard",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "$enabledLangCount لغة نشطة من أصل $totalLangCount لغة عالمية",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Surface(
                    color = accent.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.4f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = if (isFullyActive) Icons.Rounded.CheckCircle else Icons.Rounded.Tune,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = when {
                                isFullyActive -> "مفعّل وجاهز"
                                status.isEnabledInSystem -> "بانتظار التعيين"
                                else -> "يحتاج تفعيل"
                            },
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = accent
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onOpenImeSettings,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("enable_ime_btn"),
                    shape = MaterialTheme.shapes.small,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (status.isEnabledInSystem) {
                            MaterialTheme.colorScheme.secondaryContainer
                        } else {
                            MaterialTheme.colorScheme.primary
                        },
                        contentColor = if (status.isEnabledInSystem) {
                            MaterialTheme.colorScheme.onSecondaryContainer
                        } else {
                            MaterialTheme.colorScheme.onPrimary
                        }
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (status.isEnabledInSystem) "1. مفعّل بالنظام ✓" else "1. تفعيل الكيبورد",
                        maxLines = 1
                    )
                }

                Button(
                    onClick = onShowImePicker,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("pick_ime_btn"),
                    shape = MaterialTheme.shapes.small
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Keyboard,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (status.isDefaultIme) "2. الكيبورد الافتراضي ✓" else "2. اختياره الآن",
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
fun GlassBackdropStage(
    backdropStyle: PreviewBackdropStyle,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(24.dp))
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            when (backdropStyle) {
                PreviewBackdropStyle.AURORA_MESH -> {
                    drawRect(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFF0A1628), Color(0xFF132D46), Color(0xFF1E1B4B))
                        )
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xAA06B6D4), Color.Transparent),
                            center = Offset(size.width * 0.2f, size.height * 0.25f),
                            radius = size.width * 0.55f
                        ),
                        center = Offset(size.width * 0.2f, size.height * 0.25f),
                        radius = size.width * 0.55f
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0x998B5CF6), Color.Transparent),
                            center = Offset(size.width * 0.85f, size.height * 0.7f),
                            radius = size.width * 0.55f
                        ),
                        center = Offset(size.width * 0.85f, size.height * 0.7f),
                        radius = size.width * 0.55f
                    )
                }

                PreviewBackdropStyle.CYBER_GRID -> {
                    drawRect(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFF06131C), Color(0xFF092230))
                        )
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0x9910B981), Color.Transparent),
                            center = Offset(size.width * 0.5f, size.height * 0.55f),
                            radius = size.width * 0.6f
                        ),
                        center = Offset(size.width * 0.5f, size.height * 0.55f),
                        radius = size.width * 0.6f
                    )
                    val step = 34.dp.toPx()
                    var x = 0f
                    while (x < size.width) {
                        drawLine(Color(0x2238BDF8), Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
                        x += step
                    }
                    var y = 0f
                    while (y < size.height) {
                        drawLine(Color(0x2238BDF8), Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
                        y += step
                    }
                }

                PreviewBackdropStyle.SUNSET_SILK -> {
                    drawRect(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFF3B0764), Color(0xFF9D174D), Color(0xFFD97706))
                        )
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xAAFB7185), Color.Transparent),
                            center = Offset(size.width * 0.3f, size.height * 0.65f),
                            radius = size.width * 0.55f
                        ),
                        center = Offset(size.width * 0.3f, size.height * 0.65f),
                        radius = size.width * 0.55f
                    )
                }

                PreviewBackdropStyle.LIGHT_WALLPAPER -> {
                    drawRect(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFFDBEAFE), Color(0xFFE0F2FE), Color(0xFFF3E8FF))
                        )
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0x8838BDF8), Color.Transparent),
                            center = Offset(size.width * 0.8f, size.height * 0.35f),
                            radius = size.width * 0.5f
                        ),
                        center = Offset(size.width * 0.8f, size.height * 0.35f),
                        radius = size.width * 0.5f
                    )
                }
            }
        }
        content()
    }
}
