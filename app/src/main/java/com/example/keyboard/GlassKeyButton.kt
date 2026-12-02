package com.example.keyboard

import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.automirrored.rounded.KeyboardReturn
import androidx.compose.material.icons.rounded.KeyboardCapslock
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.model.KeyActionType
import com.example.model.KeyButtonShape
import com.example.model.KeyDef
import com.example.model.KeyPressEffect
import com.example.model.KeyPressMotion
import com.example.model.KeyTapParticle
import com.example.model.KeyboardConfig
import com.example.model.KeyboardLanguage
import com.example.model.KeyboardLayer
import com.example.model.ResolvedGlassTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun GlassKeyButton(
    key: KeyDef,
    topHintDigit: String?,
    config: KeyboardConfig,
    theme: ResolvedGlassTheme,
    controller: GlassKeyboardController,
    activeLang: KeyboardLanguage,
    keyHeightDp: Float,
    onFeedback: () -> Unit,
    view: View,
    modifier: Modifier = Modifier
) {
    var isPressed by remember { mutableStateOf(false) }
    var dragAccumulator by remember { mutableFloatStateOf(0f) }
    var activeBurstColor by remember { mutableStateOf(theme.accentColor) }
    val rippleProgress = remember { Animatable(0f) }
    val glowAlpha = remember { Animatable(0f) }
    val motionProgress = remember { Animatable(0f) }
    val particleProgress = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()

    val triggerVisualEffect: () -> Unit = {
        activeBurstColor = when (config.keyPressEffect) {
            KeyPressEffect.CLASSIC -> theme.accentColor
            KeyPressEffect.CYAN_PULSE -> Color(0xFF22D3EE)
            KeyPressEffect.RAINBOW_PRISM -> controller.nextRainbowColor()
            KeyPressEffect.NEON_EDGE -> Color(0xFFE879F9)
            KeyPressEffect.GLASS_RIPPLE -> Color(0xFF2DD4BF)
            KeyPressEffect.AURORA_FLASH -> Color(0xFFA78BFA)
        }
        scope.launch {
            glowAlpha.snapTo(1f)
            glowAlpha.animateTo(0f, animationSpec = tween(durationMillis = 360))
        }
        if (config.keyPressEffect == KeyPressEffect.GLASS_RIPPLE ||
            config.keyPressEffect == KeyPressEffect.RAINBOW_PRISM ||
            config.keyPressEffect == KeyPressEffect.CYAN_PULSE
        ) {
            scope.launch {
                rippleProgress.snapTo(0.15f)
                rippleProgress.animateTo(1f, animationSpec = tween(durationMillis = 320))
                rippleProgress.snapTo(0f)
            }
        }
        if (config.keyPressMotion != KeyPressMotion.NONE) {
            scope.launch {
                motionProgress.snapTo(0f)
                motionProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessHigh
                    )
                )
                motionProgress.animateTo(0f, animationSpec = tween(durationMillis = 120))
            }
        }
        if (config.keyTapParticle != KeyTapParticle.NONE) {
            scope.launch {
                particleProgress.snapTo(0.05f)
                particleProgress.animateTo(1f, animationSpec = tween(durationMillis = 440))
                particleProgress.snapTo(0f)
            }
        }
    }

    LaunchedEffect(isPressed, key.actionType) {
        if (isPressed && key.actionType == KeyActionType.BACKSPACE) {
            delay(380L)
            while (isPressed) {
                if (config.hapticEnabled) {
                    view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                }
                triggerVisualEffect()
                controller.onKeyPress(key, config)
                delay(55L)
            }
        }
    }

    val isSpecial = key.actionType != KeyActionType.CHAR && key.actionType != KeyActionType.SPACE
    val isEnter = key.actionType == KeyActionType.ENTER
    val isShiftActive = key.actionType == KeyActionType.SHIFT && controller.shiftMode != ShiftMode.OFF

    val pressEffectTint = when (config.keyPressEffect) {
        KeyPressEffect.CLASSIC -> theme.accentColor.copy(alpha = 0.34f)
        KeyPressEffect.CYAN_PULSE -> Color(0xFF22D3EE).copy(alpha = 0.44f)
        KeyPressEffect.RAINBOW_PRISM -> activeBurstColor.copy(alpha = 0.48f)
        KeyPressEffect.NEON_EDGE -> Color(0xFFE879F9).copy(alpha = 0.38f)
        KeyPressEffect.GLASS_RIPPLE -> Color(0xFF2DD4BF).copy(alpha = 0.36f)
        KeyPressEffect.AURORA_FLASH -> Color(0xFFA78BFA).copy(alpha = 0.44f)
    }

    val baseAlpha = when {
        theme.keyShadowColor != null && config.showKeyBackground -> 0.98f
        isEnter -> 0.88f
        isShiftActive -> 0.42f
        !config.showKeyBackground -> 0f
        isSpecial -> if (theme.isDark) 0.22f else 0.72f
        else -> if (theme.isDark) 0.14f else 0.86f
    }

    val isBackspaceHighlighted = key.actionType == KeyActionType.BACKSPACE && theme.backspaceHighlight != null

    val fillColor by animateColorAsState(
        targetValue = when {
            isEnter && theme.enterUsesKeySurface -> if (isPressed) pressEffectTint else theme.keySurface.copy(alpha = 0.98f)
            isEnter -> if (isPressed) activeBurstColor else theme.accentColor.copy(alpha = baseAlpha)
            isBackspaceHighlighted -> if (isPressed) activeBurstColor else theme.backspaceHighlight!!.copy(alpha = 0.96f)
            isShiftActive -> theme.accentColor.copy(alpha = 0.38f)
            isPressed -> pressEffectTint
            !config.showKeyBackground -> Color.Transparent
            isSpecial -> theme.specialKeySurface.copy(
                alpha = if (theme.keyShadowColor != null) 0.98f else if (theme.isDark) 0.18f else 0.90f
            )
            else -> theme.keySurface.copy(alpha = baseAlpha)
        },
        animationSpec = tween(durationMillis = config.popupSpeed.durationMs.coerceAtLeast(40)),
        label = "key_fill"
    )

    val effectiveRadius = if (config.squircleCorners) {
        (config.keyCornerRadiusDp * 1.25f).coerceAtMost(24f)
    } else {
        config.keyCornerRadiusDp
    }

    val shape = when (config.keyButtonShape) {
        KeyButtonShape.ROUNDED_RECT -> RoundedCornerShape(effectiveRadius.dp)
        KeyButtonShape.CIRCLE -> CircleShape
        KeyButtonShape.SQUARE -> RoundedCornerShape(2.dp)
        KeyButtonShape.PILL -> CircleShape
        KeyButtonShape.CUT_CORNER -> CutCornerShape(effectiveRadius.dp)
    }
    val popupShape = when (config.keyButtonShape) {
        KeyButtonShape.SQUARE -> RoundedCornerShape(4.dp)
        KeyButtonShape.CUT_CORNER -> CutCornerShape(effectiveRadius.coerceAtLeast(6f).dp)
        KeyButtonShape.CIRCLE, KeyButtonShape.PILL -> RoundedCornerShape(22.dp)
        KeyButtonShape.ROUNDED_RECT -> RoundedCornerShape((effectiveRadius + 2f).coerceAtLeast(10f).dp)
    }

    val borderTopAlpha = (0.30f + config.borderIntensity * 0.55f).coerceIn(0.2f, 0.95f)
    val activeGlow = glowAlpha.value
    val showBorder = config.showKeyBorders || isPressed || activeGlow > 0.05f || isShiftActive || (config.alwaysOnGlow && isSpecial)

    val borderBrush = if (isPressed || activeGlow > 0.05f || isShiftActive || (config.alwaysOnGlow && isSpecial)) {
        val rimColor = when {
            isShiftActive -> theme.accentColor
            config.alwaysOnGlow && isSpecial && !isPressed && activeGlow <= 0.05f -> theme.accentColor
            config.keyPressEffect == KeyPressEffect.NEON_EDGE -> Color(0xFF22D3EE)
            config.keyPressEffect == KeyPressEffect.AURORA_FLASH -> Color(0xFF34D399)
            else -> activeBurstColor
        }
        val glowFactor = if (config.alwaysOnGlow && isSpecial) maxOf(activeGlow, 0.45f) else activeGlow
        Brush.verticalGradient(
            colors = listOf(
                rimColor.copy(alpha = (0.5f + 0.5f * glowFactor).coerceIn(0.45f, 1f)),
                activeBurstColor.copy(alpha = (0.3f + 0.5f * glowFactor).coerceIn(0.30f, 0.92f))
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                theme.specularBorderTop.copy(alpha = borderTopAlpha),
                theme.specularBorderBottom.copy(alpha = borderTopAlpha * 0.45f)
            )
        )
    }

    val displayText = when (key.actionType) {
        KeyActionType.ENTER -> if (controller.isTranslateBarOpen) "ترجم" else controller.imeActionLabel
        KeyActionType.SPACE -> activeLang.nativeName
        KeyActionType.CHAR -> if (controller.shiftMode != ShiftMode.OFF) key.shiftLabel else key.label
        else -> key.label
    }

    val cornerHint = when {
        key.actionType != KeyActionType.CHAR -> null
        config.showTopRowNumbersHint && topHintDigit != null -> topHintDigit
        config.showLongPressSymbolsHint && key.longPressAlts.isNotEmpty() -> key.longPressAlts.first()
        else -> null
    }

    val mp = motionProgress.value
    val motionModifier = Modifier.graphicsLayer {
        when (config.keyPressMotion) {
            KeyPressMotion.NONE -> {
                val s = if (isPressed) 0.96f else 1f
                scaleX = s
                scaleY = s
            }
            KeyPressMotion.SQUISH -> {
                val s = 1f - 0.10f * mp
                scaleX = s
                scaleY = s
            }
            KeyPressMotion.BOUNCE -> {
                translationY = -12f * mp
                val s = 1f + 0.05f * mp
                scaleX = s
                scaleY = s
            }
            KeyPressMotion.ZOOM_IN -> {
                val s = 1f + 0.14f * mp
                scaleX = s
                scaleY = s
            }
            KeyPressMotion.TILT -> {
                rotationZ = 8f * mp
            }
            KeyPressMotion.SHAKE -> {
                translationX = kotlin.math.sin(mp * Math.PI.toFloat() * 4f) * 6f
            }
            KeyPressMotion.DIVE -> {
                val s = 1f - 0.15f * mp
                scaleX = s
                scaleY = s
                rotationX = 16f * mp
            }
            KeyPressMotion.FLIP -> {
                rotationY = 26f * mp
            }
            KeyPressMotion.JELLY -> {
                scaleX = 1f + 0.12f * mp
                scaleY = 1f - 0.10f * mp
            }
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .height(keyHeightDp.dp)
            .zIndex(if (isPressed || particleProgress.value > 0.02f) 10f else 0f),
        contentAlignment = Alignment.Center
    ) {
        val isCompactCircleKey = config.keyButtonShape == KeyButtonShape.CIRCLE &&
            key.weight <= 1.15f &&
            key.actionType != KeyActionType.SPACE
        val keyVisualModifier = if (isCompactCircleKey) {
            val circleDiameter = minOf(maxWidth, keyHeightDp.dp)
            Modifier.size(circleDiameter)
        } else {
            Modifier
                .fillMaxWidth()
                .height(keyHeightDp.dp)
        }

        if (particleProgress.value > 0.02f && config.keyTapParticle != KeyTapParticle.NONE) {
            val pp = particleProgress.value
            val pAlpha = (1f - pp).coerceIn(0f, 1f)
            Row(
                modifier = Modifier
                    .offset { IntOffset(0, -((12f + pp * 44f).dp.toPx().roundToInt())) }
                    .alpha(pAlpha),
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = config.keyTapParticle.symbol,
                    fontSize = 11.sp,
                    color = activeBurstColor
                )
                Text(
                    text = config.keyTapParticle.symbol,
                    fontSize = 14.sp,
                    color = theme.accentColor
                )
            }
        }

        if (isPressed && config.keyPreviewEnabled && key.actionType == KeyActionType.CHAR) {
            Box(
                modifier = Modifier
                    .offset { IntOffset(0, -((keyHeightDp + 14).dp.toPx().roundToInt())) }
                    .size(width = 46.dp, height = 52.dp)
                    .clip(popupShape)
                    .background(theme.popupSurface)
                    .border(1.2.dp, activeBurstColor.copy(alpha = 0.85f), popupShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = displayText,
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Bold,
                    color = theme.keyTextColor
                )
            }
        }

        val pointerModifier = if (key.actionType == KeyActionType.SPACE) {
            Modifier
                .pointerInput(config.activeLanguageCode, config.enabledLanguageCodes) {
                    detectHorizontalDragGestures(
                        onDragStart = { dragAccumulator = 0f },
                        onHorizontalDrag = { _, dragAmount -> dragAccumulator += dragAmount },
                        onDragEnd = {
                            if (dragAccumulator > 55f) {
                                onFeedback()
                                triggerVisualEffect()
                                controller.onSwipeSpacebar(toNext = false, config = config)
                            } else if (dragAccumulator < -55f) {
                                onFeedback()
                                triggerVisualEffect()
                                controller.onSwipeSpacebar(toNext = true, config = config)
                            }
                            dragAccumulator = 0f
                        }
                    )
                }
                .pointerInput(key, config) {
                    detectTapGestures(
                        onPress = {
                            isPressed = true
                            triggerVisualEffect()
                            tryAwaitRelease()
                            isPressed = false
                        },
                        onTap = {
                            onFeedback()
                            controller.onKeyPress(key, config)
                        },
                        onLongPress = {
                            onFeedback()
                            controller.selectLayer(KeyboardLayer.LANGUAGE_PICKER)
                        }
                    )
                }
        } else {
            Modifier.pointerInput(key, config, controller.shiftMode) {
                detectTapGestures(
                    onPress = {
                        isPressed = true
                        triggerVisualEffect()
                        tryAwaitRelease()
                        isPressed = false
                    },
                    onTap = {
                        onFeedback()
                        controller.onKeyPress(key, config)
                    },
                    onLongPress = {
                        if (key.longPressAlts.isNotEmpty()) {
                            onFeedback()
                            controller.openAltPopup(key)
                        } else if (key.actionType == KeyActionType.GLOBE) {
                            onFeedback()
                            controller.switchToSystemIme()
                        }
                    }
                )
            }
        }

        val shadowLipColor = theme.keyShadowColor
        val hasShadowLip = shadowLipColor != null &&
            (config.showKeyBackground || isBackspaceHighlighted || isEnter)
        val lipBottomPadding = if (hasShadowLip) 2.5.dp else 0.dp

        Box(
            modifier = keyVisualModifier
                .then(motionModifier)
                .then(pointerModifier),
            contentAlignment = Alignment.Center
        ) {
            if (hasShadowLip) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clip(shape)
                        .background(
                            if (isBackspaceHighlighted) Color(0xFF158B34) else shadowLipColor!!
                        )
                )
            }

            Box(
                modifier = Modifier
                    .matchParentSize()
                    .padding(bottom = lipBottomPadding)
                    .clip(shape)
                    .background(fillColor)
                    .then(
                        if (config.showKeyBackground || isEnter || isBackspaceHighlighted) {
                            Modifier.background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.White.copy(alpha = if (theme.isDark) 0.11f else 0.35f),
                                        Color.Transparent
                                    )
                                )
                            )
                        } else {
                            Modifier
                        }
                    )
                    .then(
                        if (showBorder) {
                            val borderW = when {
                                config.keyPressEffect == KeyPressEffect.NEON_EDGE && activeGlow > 0.1f -> 1.6.dp
                                config.alwaysOnGlow && isSpecial -> 1.3.dp
                                else -> 0.85.dp
                            }
                            Modifier.border(width = borderW, brush = borderBrush, shape = shape)
                        } else {
                            Modifier
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
            if (activeGlow > 0.01f || rippleProgress.value > 0.01f || (config.alwaysOnGlow && isSpecial)) {
                Canvas(modifier = Modifier.matchParentSize()) {
                    if (rippleProgress.value > 0.01f) {
                        val radius = size.maxDimension * 0.72f * rippleProgress.value
                        drawCircle(
                            color = activeBurstColor.copy(alpha = (1f - rippleProgress.value) * 0.45f),
                            radius = radius
                        )
                    }
                    if (activeGlow > 0.01f) {
                        val brush = if (config.keyPressEffect == KeyPressEffect.AURORA_FLASH) {
                            Brush.horizontalGradient(
                                listOf(
                                    Color(0xFFA78BFA).copy(alpha = activeGlow * 0.42f),
                                    Color(0xFF34D399).copy(alpha = activeGlow * 0.42f)
                                )
                            )
                        } else {
                            Brush.radialGradient(
                                listOf(
                                    activeBurstColor.copy(alpha = activeGlow * 0.40f),
                                    Color.Transparent
                                )
                            )
                        }
                        drawRect(brush = brush)
                    } else if (config.alwaysOnGlow && isSpecial) {
                        drawRect(
                            brush = Brush.radialGradient(
                                listOf(
                                    theme.accentColor.copy(alpha = 0.22f),
                                    Color.Transparent
                                )
                            )
                        )
                    }
                }
            }

            when (key.actionType) {
                KeyActionType.BACKSPACE -> {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Backspace,
                        contentDescription = "حذف",
                        tint = if (isBackspaceHighlighted) Color(0xFF111827) else theme.keyTextColor,
                        modifier = Modifier.size(19.dp)
                    )
                }

                KeyActionType.SHIFT -> {
                    Icon(
                        imageVector = Icons.Rounded.KeyboardCapslock,
                        contentDescription = "تبديل الأحرف",
                        tint = if (isShiftActive) theme.accentColor else theme.keyTextColor,
                        modifier = Modifier.size(21.dp)
                    )
                }

                KeyActionType.GLOBE -> {
                    Icon(
                        imageVector = Icons.Rounded.Language,
                        contentDescription = "تبديل اللغة",
                        tint = theme.secondaryTextColor,
                        modifier = Modifier.size(19.dp)
                    )
                }

                KeyActionType.ENTER -> {
                    val enterTint = if (theme.enterUsesKeySurface) theme.keyTextColor else theme.onAccentColor
                    if (displayText == "↵") {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardReturn,
                            contentDescription = "إدخال",
                            tint = enterTint,
                            modifier = Modifier.size(20.dp)
                        )
                    } else {
                        Text(
                            text = displayText,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = enterTint,
                            maxLines = 1
                        )
                    }
                }

                KeyActionType.SPACE -> {
                    if (theme.keyShadowColor != null) {
                        Text(
                            text = displayText,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = theme.secondaryTextColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SwapHoriz,
                                contentDescription = null,
                                tint = theme.secondaryTextColor.copy(alpha = 0.65f),
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = displayText,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = theme.keyTextColor.copy(alpha = 0.88f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                else -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 2.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        val baseFontSp = if (config.largeKeyLabels) 20.5f else 17.5f
                        Text(
                            text = displayText,
                            fontSize = if (displayText.length > 2) 12.5.sp else baseFontSp.sp,
                            fontWeight = if (isSpecial) FontWeight.SemiBold else FontWeight.Medium,
                            color = if (isSpecial) theme.secondaryTextColor else theme.keyTextColor,
                            maxLines = 1
                        )
                        if (cornerHint != null) {
                            Text(
                                text = cornerHint,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Medium,
                                color = theme.secondaryTextColor.copy(alpha = 0.72f),
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(top = 2.dp, end = 3.dp)
                            )
                        } else if (key.longPressAlts.isNotEmpty() && key.actionType == KeyActionType.CHAR) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(top = 4.dp, end = 4.dp)
                                    .size(3.5.dp)
                                    .clip(CircleShape)
                                    .background(theme.accentColor.copy(alpha = 0.55f))
                            )
                        }
                    }
                }
            }
            }
        }
    }
}
