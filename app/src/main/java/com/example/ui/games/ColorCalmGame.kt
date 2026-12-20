package com.example.ui.games

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.audio.CalmFeedback
import com.example.data.MiniGameId
import com.example.ui.components.GameOverOverlay
import com.example.ui.components.GameTopBar
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import kotlin.random.Random

private data class CalmRound(
    val gridSize: Int,
    val baseColor: Color,
    val oddColor: Color,
    val oddIndex: Int,
)

private val CalmPaletteHues = floatArrayOf(
    158f, // Eucalyptus sage
    22f,  // Warm terracotta
    202f, // Mist sky
    36f,  // Sunlit ochre
    260f, // Soft lavender stone
    176f, // Seafoam
    346f, // Muted rose clay
    88f,  // Moss leaf
)

private fun generateRound(level: Int): CalmRound {
    val gridSize = when {
        level < 2 -> 2
        level < 5 -> 3
        level < 9 -> 4
        else -> 5
    }
    val hue = CalmPaletteHues[Random.nextInt(CalmPaletteHues.size)] + Random.nextFloat() * 14f - 7f
    val wrappedHue = ((hue % 360f) + 360f) % 360f
    val saturation = 0.28f + Random.nextFloat() * 0.22f
    val baseLightness = 0.56f + Random.nextFloat() * 0.14f

    // Smooth difficulty curve that stays gentle and pleasant on tired eyes
    val delta = (0.19f - level * 0.011f).coerceAtLeast(0.055f)
    val oddLightness = if (baseLightness > 0.64f) {
        (baseLightness - delta).coerceAtLeast(0.32f)
    } else {
        (baseLightness + delta).coerceAtMost(0.84f)
    }

    val totalTiles = gridSize * gridSize
    return CalmRound(
        gridSize = gridSize,
        baseColor = Color.hsl(wrappedHue, saturation, baseLightness),
        oddColor = Color.hsl(wrappedHue, (saturation + 0.04f).coerceAtMost(0.65f), oddLightness),
        oddIndex = Random.nextInt(totalTiles),
    )
}

@Composable
fun ColorCalmGame(
    bestScore: Int,
    isNewBest: Boolean,
    hapticsEnabled: Boolean,
    soundEnabled: Boolean,
    onFinish: (Int) -> Unit,
    onExit: () -> Unit,
) {
    BackHandler { onExit() }

    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    var roundKey by remember { mutableIntStateOf(0) }
    var level by remember(roundKey) { mutableIntStateOf(1) }
    var score by remember(roundKey) { mutableIntStateOf(0) }
    var streak by remember(roundKey) { mutableIntStateOf(0) }
    var timeLeft by remember(roundKey) { mutableIntStateOf(45) }
    var isOver by remember(roundKey) { mutableStateOf(false) }
    var round by remember(roundKey) { mutableStateOf(generateRound(1)) }
    var feedbackLabel by remember { mutableStateOf<String?>(null) }
    val shakeOffset = remember { Animatable(0f) }

    LaunchedEffect(roundKey, isOver) {
        if (isOver) return@LaunchedEffect
        while (timeLeft > 0) {
            delay(1000L)
            timeLeft -= 1
        }
        isOver = true
        CalmFeedback.playComplete(soundEnabled)
        onFinish(score)
    }

    val timeFraction by animateFloatAsState(
        targetValue = (timeLeft / 45f).coerceIn(0f, 1f),
        label = "color_calm_timer",
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding(),
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            GameTopBar(
                title = stringResource(MiniGameId.COLOR_CALM.titleRes),
                primaryMetricLabel = stringResource(R.string.score_label),
                primaryMetricValue = score.toString(),
                timerSeconds = timeLeft,
                onBack = onExit,
            )

            LinearProgressIndicator(
                progress = { timeFraction },
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
                    .padding(horizontal = 20.dp, vertical = 4.dp)
                    .height(6.dp)
                    .clip(RoundedCornerShape(50)),
                color = if (timeLeft <= 8) MaterialTheme.colorScheme.secondary
                else MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceContainer,
                strokeCap = StrokeCap.Round,
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                ) {
                    Text(
                        text = "${stringResource(R.string.level_label)} $level • ${round.gridSize}×${round.gridSize}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                }

                AnimatedVisibility(
                    visible = streak >= 2,
                    enter = fadeIn(),
                    exit = fadeOut(),
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                    ) {
                        Text(
                            text = "${stringResource(R.string.combo_label)} ×$streak",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                contentAlignment = Alignment.Center,
            ) {
                BoxWithConstraints(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    val boardSize = minOf(maxWidth, maxHeight, 440.dp)
                    val tileGap = when (round.gridSize) {
                        2 -> 14.dp
                        3 -> 12.dp
                        4 -> 9.dp
                        else -> 7.dp
                    }
                    val cornerRadius = when (round.gridSize) {
                        2 -> 28.dp
                        3 -> 22.dp
                        4 -> 18.dp
                        else -> 14.dp
                    }

                    Surface(
                        modifier = Modifier
                            .size(boardSize)
                            .offset { IntOffset(shakeOffset.value.roundToInt(), 0) },
                        shape = RoundedCornerShape(30.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        tonalElevation = 1.dp,
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(tileGap),
                        ) {
                            for (r in 0 until round.gridSize) {
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(tileGap),
                                ) {
                                    for (c in 0 until round.gridSize) {
                                        val idx = r * round.gridSize + c
                                        val isOdd = idx == round.oddIndex
                                        val tileColor = if (isOdd) round.oddColor else round.baseColor
                                        val popScale by animateFloatAsState(
                                            targetValue = 1f,
                                            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                                            label = "tile_scale",
                                        )

                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .aspectRatio(1f)
                                                .graphicsLayer {
                                                    scaleX = popScale
                                                    scaleY = popScale
                                                }
                                                .clip(RoundedCornerShape(cornerRadius))
                                                .background(tileColor)
                                                .semantics {
                                                    contentDescription = "Color tile ${idx + 1}"
                                                }
                                                .testTag(if (isOdd) "color_calm_odd_tile" else "color_calm_tile_$idx")
                                                .clickable(
                                                    enabled = !isOver,
                                                    interactionSource = remember { MutableInteractionSource() },
                                                    indication = ripple(color = Color.White.copy(alpha = 0.45f)),
                                                ) {
                                                    if (isOdd) {
                                                        val bonus = if (streak >= 4) 2 else 1
                                                        score += bonus
                                                        streak += 1
                                                        level += 1
                                                        CalmFeedback.hapticTap(haptic, hapticsEnabled)
                                                        CalmFeedback.playPop(soundEnabled, streak)
                                                        feedbackLabel = if (bonus > 1) "+$bonus • Calm eyes" else "+1"
                                                        round = generateRound(level)
                                                        scope.launch {
                                                            delay(600L)
                                                            feedbackLabel = null
                                                        }
                                                    } else {
                                                        streak = 0
                                                        timeLeft = (timeLeft - 2).coerceAtLeast(0)
                                                        CalmFeedback.hapticStrong(haptic, hapticsEnabled)
                                                        CalmFeedback.playError(soundEnabled)
                                                        feedbackLabel = "-2s"
                                                        scope.launch {
                                                            shakeOffset.animateTo(16f, spring(stiffness = Spring.StiffnessHigh))
                                                            shakeOffset.animateTo(-14f, spring(stiffness = Spring.StiffnessHigh))
                                                            shakeOffset.animateTo(8f, spring(stiffness = Spring.StiffnessHigh))
                                                            shakeOffset.animateTo(0f, spring(stiffness = Spring.StiffnessMedium))
                                                            delay(450L)
                                                            feedbackLabel = null
                                                        }
                                                    }
                                                },
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Box(
                modifier = Modifier
                    .height(36.dp)
                    .padding(horizontal = 24.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = feedbackLabel ?: stringResource(R.string.color_calm_hint),
                    style = if (feedbackLabel != null) {
                        MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    } else {
                        MaterialTheme.typography.bodyMedium
                    },
                    color = when {
                        feedbackLabel == "-2s" -> MaterialTheme.colorScheme.error
                        feedbackLabel != null -> MaterialTheme.colorScheme.primary
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    textAlign = TextAlign.Center,
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }

        val displayedBest = maxOf(bestScore, score)
        GameOverOverlay(
            visible = isOver,
            subtitle = "You cleared ${level - 1} calm shades",
            scoreLabel = stringResource(R.string.score_label),
            scoreValue = score.toString(),
            bestLabel = stringResource(R.string.best_prefix),
            bestValue = displayedBest.toString(),
            isNewBest = isNewBest,
            onReplay = { roundKey += 1 },
            onHome = onExit,
        )
    }
}
