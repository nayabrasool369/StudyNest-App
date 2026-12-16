package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.model.SkyMood
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.LocalSkillMapTokens
import com.example.ui.theme.MidnightNavy
import com.example.viewmodel.CelebrationEvent

/**
 * Interactive 3D SKY Mascot container using the consistent bundled 3D SKY render
 * with smooth floating animation, mood status ring, press physics, and hover feedback.
 */
@Composable
fun SkyAvatarView(
    mood: SkyMood,
    isSpeaking: Boolean = false,
    isListening: Boolean = false,
    size: Dp = 104.dp,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "sky_float")
    val floatOffset by infiniteTransition.animateFloat(
        initialValue = -3f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "sky_bob"
    )
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isSpeaking || isListening) 1.07f else 1.02f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isSpeaking || isListening) 600 else 2000),
            repeatMode = RepeatMode.Reverse
        ),
        label = "sky_pulse"
    )

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1f,
        animationSpec = spring(dampingRatio = 0.6f),
        label = "sky_press"
    )

    val ringColor = when {
        isListening -> EmeraldSuccess
        isSpeaking -> CyanAccent
        mood == SkyMood.CELEBRATING -> EmeraldSuccess
        mood == SkyMood.FOCUSED -> ElectricBlue
        else -> CyanAccent
    }

    Box(
        modifier = modifier
            .size(size)
            .offset(y = floatOffset.dp)
            .scale(pressScale * pulseScale)
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    colors = listOf(ringColor.copy(alpha = 0.28f), MidnightNavy)
                )
            )
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = onClick
                    )
                } else Modifier
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = ringColor.copy(alpha = 0.75f),
                style = Stroke(width = 3.dp.toPx())
            )
        }
        Image(
            painter = painterResource(id = R.drawable.img_sky_mascot),
            contentDescription = stringResource(R.string.cd_sky_mascot),
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .padding(4.dp)
                .clip(CircleShape)
        )
    }
}

/**
 * Compact consistent vector-animated SKY face visor for chat bubbles and navigation headers,
 * preserving SKY's pearl-white shell, midnight navy visor, electric blue ear fins, and glowing cyan eyes.
 */
@Composable
fun SkyMiniVisor(
    mood: SkyMood = SkyMood.CURIOUS,
    isSpeaking: Boolean = false,
    modifier: Modifier = Modifier.size(38.dp)
) {
    val infiniteTransition = rememberInfiniteTransition(label = "mini_sky")
    val blinkProgress by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200),
            repeatMode = RepeatMode.Restart
        ),
        label = "blink"
    )
    val eyeScaleY = if (blinkProgress > 0.94f) 0.15f else 1f
    val mouthPulse by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 280),
            repeatMode = RepeatMode.Reverse
        ),
        label = "speak"
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Electric blue ear fins
        drawRoundRect(
            color = ElectricBlue,
            topLeft = Offset(w * 0.02f, h * 0.30f),
            size = Size(w * 0.14f, h * 0.40f),
            cornerRadius = CornerRadius(w * 0.07f)
        )
        drawRoundRect(
            color = ElectricBlue,
            topLeft = Offset(w * 0.84f, h * 0.30f),
            size = Size(w * 0.14f, h * 0.40f),
            cornerRadius = CornerRadius(w * 0.07f)
        )

        // Pearl white outer shell
        drawRoundRect(
            color = Color(0xFFF5F8FF),
            topLeft = Offset(w * 0.09f, h * 0.08f),
            size = Size(w * 0.82f, h * 0.84f),
            cornerRadius = CornerRadius(w * 0.32f)
        )

        // Midnight navy visor
        drawRoundRect(
            color = MidnightNavy,
            topLeft = Offset(w * 0.17f, h * 0.20f),
            size = Size(w * 0.66f, h * 0.60f),
            cornerRadius = CornerRadius(w * 0.22f)
        )

        // Glowing cyan eyes
        val eyeHeight = h * 0.13f * eyeScaleY
        val eyeY = h * 0.42f - eyeHeight / 2f
        val eyeColor = if (mood == SkyMood.CELEBRATING) EmeraldSuccess else CyanAccent
        drawRoundRect(
            color = eyeColor,
            topLeft = Offset(w * 0.30f, eyeY),
            size = Size(w * 0.13f, eyeHeight),
            cornerRadius = CornerRadius(w * 0.06f)
        )
        drawRoundRect(
            color = eyeColor,
            topLeft = Offset(w * 0.57f, eyeY),
            size = Size(w * 0.13f, eyeHeight),
            cornerRadius = CornerRadius(w * 0.06f)
        )

        // Expressive smile / speaking waveform
        if (isSpeaking) {
            drawLine(
                color = CyanAccent,
                start = Offset(w * 0.38f, h * 0.63f),
                end = Offset(w * 0.62f, h * 0.63f),
                strokeWidth = (h * 0.07f * mouthPulse).coerceAtLeast(2f),
                cap = StrokeCap.Round
            )
        } else {
            val smilePath = Path().apply {
                moveTo(w * 0.39f, h * 0.60f)
                quadraticTo(w * 0.50f, h * 0.69f, w * 0.61f, h * 0.60f)
            }
            drawPath(
                path = smilePath,
                color = eyeColor,
                style = Stroke(width = w * 0.055f, cap = StrokeCap.Round)
            )
        }
    }
}

@Composable
fun SkySpeechBubble(
    message: String,
    modifier: Modifier = Modifier,
    onDismiss: (() -> Unit)? = null
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.88f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.25f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.weight(1f)
            )
            if (onDismiss != null) {
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Dismiss tip",
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

/**
 * Interactive 7-Day XP Activity Chart built with Jetpack Compose Canvas and tap inspection.
 */
@Composable
fun WeeklyXpChart(
    dailyXp: List<Long>,
    weeklyGoal: Long,
    modifier: Modifier = Modifier
) {
    val normalized = remember(dailyXp) {
        if (dailyXp.size == 7) dailyXp else List(7) { dailyXp.getOrElse(it) { 0L } }
    }
    val dayLabels = remember { listOf("D-6", "D-5", "D-4", "D-3", "D-2", "Yest", "Today") }
    var selectedIndex by remember { mutableIntStateOf(6) }
    var hoveredIndex by remember { mutableIntStateOf(-1) }
    val activeIdx = if (hoveredIndex in 0..6) hoveredIndex else selectedIndex

    val maxVal = (normalized.maxOrNull() ?: 0L).coerceAtLeast(100L)
    val primaryBarColor = MaterialTheme.colorScheme.secondary
    val todayBarColor = LocalSkillMapTokens.current.cyan
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val labelColor = MaterialTheme.colorScheme.onSurfaceVariant

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "7-Day Momentum",
                style = MaterialTheme.typography.titleMedium
            )
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Text(
                    text = "${dayLabels[activeIdx]}: ${normalized[activeIdx]} XP",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp)
                .pointerInput(normalized) {
                    awaitPointerEventScope {
                        while (true) {
                            val event = awaitPointerEvent()
                            val x = event.changes.firstOrNull()?.position?.x ?: continue
                            val colWidth = size.width / 7f
                            val idx = (x / colWidth).toInt().coerceIn(0, 6)
                            if (event.type == PointerEventType.Move) {
                                hoveredIndex = idx
                            } else if (event.type == PointerEventType.Exit) {
                                hoveredIndex = -1
                            } else if (event.type == PointerEventType.Press) {
                                selectedIndex = idx
                            }
                        }
                    }
                }
        ) {
            val colWidth = size.width / 7f
            val barWidth = (colWidth * 0.44f).coerceAtMost(28.dp.toPx())
            val maxBarHeight = size.height - 12.dp.toPx()

            normalized.forEachIndexed { index, value ->
                val xCenter = colWidth * index + colWidth / 2f
                val left = xCenter - barWidth / 2f
                val ratio = (value.toFloat() / maxVal.toFloat()).coerceIn(0.06f, 1f)
                val barHeight = maxBarHeight * ratio

                // Background rail
                drawRoundRect(
                    color = trackColor,
                    topLeft = Offset(left, 6.dp.toPx()),
                    size = Size(barWidth, maxBarHeight),
                    cornerRadius = CornerRadius(8.dp.toPx())
                )
                // Active XP bar
                val color = when {
                    index == activeIdx -> todayBarColor
                    index == 6 -> primaryBarColor
                    else -> primaryBarColor.copy(alpha = 0.65f)
                }
                drawRoundRect(
                    color = color,
                    topLeft = Offset(left, 6.dp.toPx() + (maxBarHeight - barHeight)),
                    size = Size(barWidth, barHeight),
                    cornerRadius = CornerRadius(8.dp.toPx())
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            dayLabels.forEachIndexed { idx, label ->
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (idx == activeIdx) MaterialTheme.colorScheme.secondary else labelColor,
                    fontWeight = if (idx == activeIdx) FontWeight.Bold else FontWeight.Normal,
                    modifier = Modifier
                        .clickable { selectedIndex = idx }
                        .padding(horizontal = 4.dp, vertical = 4.dp)
                )
            }
        }
        val weeklyTotal = normalized.sum()
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Weekly milestone target: $weeklyGoal XP • Active week: $weeklyTotal XP",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun SkeletonCard(
    height: Dp = 110.dp,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "skeleton")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.75f,
        animationSpec = infiniteRepeatable(
            animation = tween(900),
            repeatMode = RepeatMode.Reverse
        ),
        label = "skeleton_alpha"
    )
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = alpha))
    )
}

@Composable
fun CelebrationOverlay(
    event: CelebrationEvent?,
    onDismiss: () -> Unit
) {
    AnimatedVisibility(
        visible = event != null,
        enter = fadeIn() + scaleIn(initialScale = 0.88f, animationSpec = spring(dampingRatio = 0.7f)),
        exit = fadeOut()
    ) {
        if (event != null) {
            Dialog(onDismissRequest = onDismiss) {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_achievement_showcase),
                            contentDescription = stringResource(R.string.cd_achievement_banner),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(136.dp)
                                .clip(RoundedCornerShape(16.dp))
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = LocalSkillMapTokens.current.successContainer
                        ) {
                            Text(
                                text = "+${event.xpGained} XP EARNED",
                                style = MaterialTheme.typography.labelLarge,
                                color = LocalSkillMapTokens.current.success,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = event.title,
                            style = MaterialTheme.typography.headlineSmall,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = event.subtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        Button(
                            onClick = onDismiss,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("celebration_continue_button")
                        ) {
                            Text("Keep Exploring")
                        }
                    }
                }
            }
        }
    }
}
