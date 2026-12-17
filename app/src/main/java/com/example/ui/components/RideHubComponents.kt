package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppLanguage
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import java.util.Locale

/**
 * Spring-animated tactile button with ripple + scale + haptic feedback.
 */
@Composable
fun BouncePrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    containerColor: Color = MaterialTheme.colorScheme.primary,
    contentColor: Color = Color.White,
    enabled: Boolean = true,
    tag: String = "bounce_button"
) {
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.95f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "btn_scale"
    )

    Button(
        onClick = {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onClick()
        },
        enabled = enabled,
        interactionSource = interactionSource,
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor
        ),
        shape = RoundedCornerShape(16.dp),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 13.dp),
        modifier = modifier
            .scale(scale)
            .defaultMinSize(minHeight = 48.dp)
            .testTag(tag)
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(19.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun BounceOutlinedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    tint: Color = MaterialTheme.colorScheme.primary,
    tag: String = "bounce_outlined_btn"
) {
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.96f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "outlined_scale"
    )

    OutlinedButton(
        onClick = {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onClick()
        },
        interactionSource = interactionSource,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.2.dp, tint.copy(alpha = 0.45f)),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = tint),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 11.dp),
        modifier = modifier
            .scale(scale)
            .defaultMinSize(minHeight = 48.dp)
            .testTag(tag)
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
        }
        Text(text, style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

/**
 * Animated language toggle pill (हिंदी / EN) usable on top bars and login screen.
 */
@Composable
fun LanguageTogglePill(
    currentLanguage: AppLanguage,
    onToggle: () -> Unit,
    lightOnBlue: Boolean = true,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    Surface(
        onClick = {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            onToggle()
        },
        shape = CircleShape,
        color = if (lightOnBlue) Color.White.copy(alpha = 0.18f) else MaterialTheme.colorScheme.primaryContainer,
        border = BorderStroke(1.dp, if (lightOnBlue) Color.White.copy(alpha = 0.45f) else RideBlueOutline),
        modifier = modifier.testTag("language_toggle_pill")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            Icon(
                Icons.Rounded.Language,
                contentDescription = "Toggle Language",
                tint = if (lightOnBlue) Color.White else MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(5.dp))
            Text(
                text = if (currentLanguage == AppLanguage.HINDI) "हिंदी | EN" else "EN | हिंदी",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = if (lightOnBlue) Color.White else MaterialTheme.colorScheme.primary
            )
        }
    }
}

/**
 * Pulsing live dot for active calls, online agents, SOS markers, and recording indicator.
 */
@Composable
fun PulsingLiveDot(
    color: Color,
    size: Dp = 10.dp,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "pulse_dot")
    val pulse by infinite.animateFloat(
        initialValue = 0.8f,
        targetValue = 2.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse_scale"
    )
    val alpha by infinite.animateFloat(
        initialValue = 0.55f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse_alpha"
    )

    Box(contentAlignment = Alignment.Center, modifier = modifier.size(size * 2.2f)) {
        Box(
            modifier = Modifier
                .size(size)
                .scale(pulse)
                .clip(CircleShape)
                .background(color.copy(alpha = alpha))
        )
        Box(
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(color)
        )
    }
}

/**
 * Animated status pill chip with crisp color-coded indicator.
 */
@Composable
fun StatusPillChip(
    label: String,
    fgColor: Color,
    bgColor: Color,
    pulsing: Boolean = false,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = CircleShape,
        color = bgColor,
        border = BorderStroke(1.dp, fgColor.copy(alpha = 0.25f)),
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            if (pulsing) {
                PulsingLiveDot(color = fgColor, size = 6.dp)
                Spacer(Modifier.width(4.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = fgColor,
                maxLines = 1
            )
        }
    }
}

/**
 * Staggered slide + fade reveal for list items.
 */
@Composable
fun StaggeredAnimatedItem(
    index: Int,
    content: @Composable () -> Unit
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay((index.coerceAtMost(8) * 35).toLong())
        visible = true
    }
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(260)) + slideInVertically(
            initialOffsetY = { it / 5 },
            animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMediumLow)
        )
    ) {
        content()
    }
}

/**
 * Live animated currency counter for ₹0.40 per resolved task earnings!
 */
@Composable
fun AnimatedRupeeCounter(
    amount: Double,
    color: Color = Color.White,
    fontSizeSp: Int = 28,
    modifier: Modifier = Modifier
) {
    val animatedVal by animateFloatAsState(
        targetValue = amount.toFloat(),
        animationSpec = tween(durationMillis = 750, easing = FastOutSlowInEasing),
        label = "rupee_counter"
    )
    Text(
        text = String.format(Locale.US, "₹%.2f", animatedVal),
        fontSize = fontSizeSp.sp,
        fontWeight = FontWeight.ExtraBold,
        color = color,
        modifier = modifier
    )
}

@Composable
fun AnimatedIntCounter(
    value: Int,
    suffix: String = "",
    color: Color = InkNavy,
    fontSizeSp: Int = 22,
    modifier: Modifier = Modifier
) {
    val animatedVal by animateIntAsState(
        targetValue = value,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "int_counter"
    )
    Text(
        text = "$animatedVal$suffix",
        fontSize = fontSizeSp.sp,
        fontWeight = FontWeight.Bold,
        color = color,
        modifier = modifier
    )
}

/**
 * Blue-gradient RideHub Header Banner with subtle atmospheric circles.
 */
@Composable
fun RideHubGradientHeader(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.linearGradient(
                    colors = listOf(primary, secondary)
                )
            )
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            drawCircle(
                color = Color.White.copy(alpha = 0.08f),
                radius = size.height * 0.85f,
                center = Offset(size.width * 0.92f, size.height * 0.12f)
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.06f),
                radius = size.height * 0.55f,
                center = Offset(size.width * 0.12f, size.height * 0.95f)
            )
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            content = content
        )
    }
}

/**
 * Lottie-style animated vector checkmark celebration overlay when a ticket closes (+₹0.40) or demo completes.
 */
@Composable
fun LottieStyleSuccessOverlay(
    message: String?,
    onDismiss: () -> Unit
) {
    AnimatedVisibility(
        visible = message != null,
        enter = fadeIn(tween(220)) + scaleIn(initialScale = 0.8f, animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)),
        exit = fadeOut(tween(220)) + scaleOut(targetScale = 0.85f)
    ) {
        val progress = remember { Animatable(0f) }
        LaunchedEffect(message) {
            progress.snapTo(0f)
            progress.animateTo(1f, tween(700, easing = FastOutSlowInEasing))
        }
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .background(InkNavy.copy(alpha = 0.45f))
        ) {
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = Color.White,
                shadowElevation = 16.dp,
                modifier = Modifier.padding(32.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(horizontal = 32.dp, vertical = 28.dp)
                ) {
                    Canvas(modifier = Modifier.size(84.dp)) {
                        val p = progress.value
                        // Expanding blue-white ring
                        drawCircle(
                            color = RideBlueSoft,
                            radius = size.minDimension * 0.48f * p
                        )
                        // Outer animated stroke arc
                        drawArc(
                            color = RideBluePrimary,
                            startAngle = -90f,
                            sweepAngle = 360f * p,
                            useCenter = false,
                            style = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round)
                        )
                        // Checkmark drawn progressively
                        if (p > 0.35f) {
                            val checkP = ((p - 0.35f) / 0.65f).coerceIn(0f, 1f)
                            val start = Offset(size.width * 0.28f, size.height * 0.52f)
                            val mid = Offset(size.width * 0.44f, size.height * 0.68f)
                            val end = Offset(size.width * 0.74f, size.height * 0.36f)
                            val leg1 = (checkP * 2f).coerceIn(0f, 1f)
                            drawLine(
                                color = StatusGreen,
                                start = start,
                                end = Offset(
                                    start.x + (mid.x - start.x) * leg1,
                                    start.y + (mid.y - start.y) * leg1
                                ),
                                strokeWidth = 7.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                            if (checkP > 0.5f) {
                                val leg2 = ((checkP - 0.5f) * 2f).coerceIn(0f, 1f)
                                drawLine(
                                    color = StatusGreen,
                                    start = mid,
                                    end = Offset(
                                        mid.x + (end.x - mid.x) * leg2,
                                        mid.y + (end.y - mid.y) * leg2
                                    ),
                                    strokeWidth = 7.dp.toPx(),
                                    cap = StrokeCap.Round
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = message.orEmpty(),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = InkNavy
                    )
                }
            }
        }
    }
}

fun formatDuration(seconds: Int): String {
    val m = seconds / 60
    val s = seconds % 60
    return String.format(Locale.US, "%02d:%02d", m, s)
}
