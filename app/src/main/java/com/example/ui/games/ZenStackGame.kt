package com.example.ui.games

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.audio.CalmFeedback
import com.example.data.MiniGameId
import com.example.ui.components.GameOverOverlay
import com.example.ui.components.GameTopBar
import com.example.ui.theme.CalmSky
import com.example.ui.theme.LavenderStone
import com.example.ui.theme.SoftPeach
import com.example.ui.theme.SoftSageBlock
import com.example.ui.theme.SunGold
import kotlin.math.abs

private data class StackBlock(
    val left: Float, // normalized [0..1]
    val width: Float,
    val level: Int,
    val color: Color,
)

private data class FallingSlice(
    val left: Float,
    val width: Float,
    val level: Int,
    val color: Color,
    var dropOffset: Float = 0f,
    var velocity: Float = 0f,
    var alpha: Float = 1f,
)

private val CeramicBlockColors = listOf(
    SoftSageBlock,
    Color(0xFFD5EBE3),
    CalmSky,
    SoftPeach,
    Color(0xFFE3DAC9),
    LavenderStone,
    Color(0xFF8AB5A8),
    SunGold,
)

@Composable
fun ZenStackGame(
    bestScore: Int,
    isNewBest: Boolean,
    hapticsEnabled: Boolean,
    soundEnabled: Boolean,
    onFinish: (Int) -> Unit,
    onExit: () -> Unit,
) {
    BackHandler { onExit() }

    val haptic = LocalHapticFeedback.current

    var roundKey by remember { mutableIntStateOf(0) }
    val blocks = remember(roundKey) {
        mutableStateListOf(
            StackBlock(left = 0.24f, width = 0.52f, level = 0, color = CeramicBlockColors[0])
        )
    }
    val slices = remember(roundKey) { mutableStateListOf<FallingSlice>() }
    var score by remember(roundKey) { mutableIntStateOf(0) }
    var perfectStreak by remember(roundKey) { mutableIntStateOf(0) }
    var isOver by remember(roundKey) { mutableStateOf(false) }

    var activeLeft by remember(roundKey) { mutableFloatStateOf(0f) }
    var activeWidth by remember(roundKey) { mutableFloatStateOf(0.52f) }
    var direction by remember(roundKey) { mutableFloatStateOf(1f) }
    var cameraLevel by remember(roundKey) { mutableFloatStateOf(0f) }
    var perfectRingAlpha by remember(roundKey) { mutableFloatStateOf(0f) }
    var perfectRingRadius by remember(roundKey) { mutableFloatStateOf(0f) }
    var perfectTextVisible by remember(roundKey) { mutableStateOf(false) }

    LaunchedEffect(roundKey, isOver) {
        var lastNanos = 0L
        while (true) {
            withFrameNanos { nanos ->
                if (lastNanos == 0L) {
                    lastNanos = nanos
                    return@withFrameNanos
                }
                val dt = ((nanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                lastNanos = nanos

                if (!isOver) {
                    val speed = (0.48f + score * 0.022f).coerceAtMost(1.12f)
                    activeLeft += direction * speed * dt
                    if (activeLeft + activeWidth >= 0.98f) {
                        activeLeft = 0.98f - activeWidth
                        direction = -1f
                    } else if (activeLeft <= 0.02f) {
                        activeLeft = 0.02f
                        direction = 1f
                    }
                }

                // Smoothly scroll camera up as the tower climbs
                val targetCamera = (blocks.size - 6).coerceAtLeast(0).toFloat()
                cameraLevel += (targetCamera - cameraLevel) * (dt * 6f).coerceAtMost(1f)

                // Animate falling trimmed slices
                for (i in slices.lastIndex downTo 0) {
                    val s = slices[i]
                    s.velocity += 2.6f * dt
                    s.dropOffset += s.velocity * dt
                    s.alpha -= dt * 1.1f
                    if (s.alpha <= 0f) {
                        slices.removeAt(i)
                    }
                }

                if (perfectRingAlpha > 0f) {
                    perfectRingAlpha = (perfectRingAlpha - dt * 1.6f).coerceAtLeast(0f)
                    perfectRingRadius += dt * 1.8f
                    if (perfectRingAlpha <= 0f) {
                        perfectTextVisible = false
                    }
                }
            }
        }
    }

    fun dropActiveBlock() {
        if (isOver) return
        val top = blocks.last()
        val overlapStart = maxOf(activeLeft, top.left)
        val overlapEnd = minOf(activeLeft + activeWidth, top.left + top.width)
        val overlapWidth = overlapEnd - overlapStart
        val activeColor = CeramicBlockColors[blocks.size % CeramicBlockColors.size]

        if (overlapWidth <= 0.008f) {
            // Missed completely — gentle drop and finish
            slices.add(
                FallingSlice(
                    left = activeLeft,
                    width = activeWidth,
                    level = blocks.size,
                    color = activeColor,
                )
            )
            isOver = true
            CalmFeedback.hapticStrong(haptic, hapticsEnabled)
            CalmFeedback.playComplete(soundEnabled)
            onFinish(score)
            return
        }

        val isPerfect = abs(activeLeft - top.left) <= 0.024f
        if (isPerfect) {
            perfectStreak += 1
            // Slight serene reward: regain a tiny bit of width on 3+ streak
            val newWidth = if (perfectStreak >= 3) (top.width + 0.02f).coerceAtMost(0.56f) else top.width
            val newLeft = (top.left - (newWidth - top.width) / 2f).coerceIn(0.02f, 0.98f - newWidth)
            blocks.add(
                StackBlock(
                    left = newLeft,
                    width = newWidth,
                    level = blocks.size,
                    color = activeColor,
                )
            )
            activeWidth = newWidth
            activeLeft = if (direction > 0f) 0.02f else 0.98f - newWidth
            perfectRingAlpha = 0.95f
            perfectRingRadius = 0.05f
            perfectTextVisible = true
            CalmFeedback.hapticTap(haptic, hapticsEnabled)
            CalmFeedback.playPerfect(soundEnabled)
        } else {
            perfectStreak = 0
            // Create trimmed slice piece
            if (activeLeft < top.left) {
                slices.add(
                    FallingSlice(
                        left = activeLeft,
                        width = top.left - activeLeft,
                        level = blocks.size,
                        color = activeColor,
                    )
                )
            } else if (activeLeft + activeWidth > top.left + top.width) {
                val sliceLeft = top.left + top.width
                slices.add(
                    FallingSlice(
                        left = sliceLeft,
                        width = (activeLeft + activeWidth) - sliceLeft,
                        level = blocks.size,
                        color = activeColor,
                    )
                )
            }

            blocks.add(
                StackBlock(
                    left = overlapStart,
                    width = overlapWidth,
                    level = blocks.size,
                    color = activeColor,
                )
            )
            activeWidth = overlapWidth
            activeLeft = if (direction > 0f) 0.02f else 0.98f - overlapWidth
            CalmFeedback.hapticTap(haptic, hapticsEnabled)
            CalmFeedback.playPop(soundEnabled, (score % 8) + 1)
        }

        score += 1
    }

    val topSky = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f)
    val midSky = MaterialTheme.colorScheme.background
    val baseMist = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
    val activeColor = CeramicBlockColors[blocks.size % CeramicBlockColors.size]
    val shadowTint = Color.Black.copy(alpha = 0.14f)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(topSky, midSky, baseMist),
                )
            )
            .safeDrawingPadding(),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            GameTopBar(
                title = stringResource(MiniGameId.ZEN_STACK.titleRes),
                primaryMetricLabel = stringResource(R.string.score_label),
                primaryMetricValue = score.toString(),
                onBack = onExit,
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize()
                    .testTag("zen_stack_play_area")
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) {
                        dropActiveBlock()
                    },
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val blockHeight = (size.height * 0.056f).coerceIn(30f, 56f)
                    val baseY = size.height * 0.80f
                    val corner = CornerRadius(14f, 14f)

                    fun levelToY(level: Float): Float = baseY - (level - cameraLevel) * (blockHeight + 4f)

                    // Subtle calm horizon lines
                    for (i in 0..4) {
                        val y = size.height * (0.18f + i * 0.16f)
                        drawLine(
                            color = Color.White.copy(alpha = 0.24f),
                            start = Offset(0f, y),
                            end = Offset(size.width, y),
                            strokeWidth = 2f,
                        )
                    }

                    // Pedestal base under level 0
                    val pedestalY = levelToY(-1f)
                    if (pedestalY < size.height + 200f) {
                        drawRoundRect(
                            color = Color(0xFF475B53).copy(alpha = 0.22f),
                            topLeft = Offset(size.width * 0.22f, pedestalY),
                            size = Size(size.width * 0.56f, size.height - pedestalY + 40f),
                            cornerRadius = CornerRadius(24f, 24f),
                        )
                    }

                    // Stacked ceramic blocks
                    for (block in blocks) {
                        val y = levelToY(block.level.toFloat())
                        if (y > size.height + blockHeight || y < -blockHeight * 2) continue
                        val x = block.left * size.width
                        val w = block.width * size.width

                        drawRoundRect(
                            color = shadowTint,
                            topLeft = Offset(x, y + 6f),
                            size = Size(w, blockHeight),
                            cornerRadius = corner,
                        )
                        drawRoundRect(
                            color = block.color,
                            topLeft = Offset(x, y),
                            size = Size(w, blockHeight),
                            cornerRadius = corner,
                        )
                        // Soft ceramic top highlight
                        drawRoundRect(
                            color = Color.White.copy(alpha = 0.28f),
                            topLeft = Offset(x + 4f, y + 3f),
                            size = Size((w - 8f).coerceAtLeast(0f), blockHeight * 0.24f),
                            cornerRadius = corner,
                        )
                    }

                    // Falling trimmed slices
                    for (slice in slices) {
                        val y = levelToY(slice.level.toFloat()) + slice.dropOffset * size.height * 0.35f
                        drawRoundRect(
                            color = slice.color.copy(alpha = slice.alpha.coerceIn(0f, 1f)),
                            topLeft = Offset(slice.left * size.width, y),
                            size = Size(slice.width * size.width, blockHeight),
                            cornerRadius = corner,
                        )
                    }

                    // Active moving block
                    if (!isOver) {
                        val y = levelToY(blocks.size.toFloat())
                        val x = activeLeft * size.width
                        val w = activeWidth * size.width
                        drawRoundRect(
                            color = shadowTint,
                            topLeft = Offset(x, y + 6f),
                            size = Size(w, blockHeight),
                            cornerRadius = corner,
                        )
                        drawRoundRect(
                            color = activeColor,
                            topLeft = Offset(x, y),
                            size = Size(w, blockHeight),
                            cornerRadius = corner,
                        )
                        drawRoundRect(
                            color = Color.White.copy(alpha = 0.35f),
                            topLeft = Offset(x + 4f, y + 3f),
                            size = Size((w - 8f).coerceAtLeast(0f), blockHeight * 0.26f),
                            cornerRadius = corner,
                        )
                    }

                    // Golden ripple on perfect placement
                    if (perfectRingAlpha > 0f && blocks.isNotEmpty()) {
                        val top = blocks.last()
                        val cx = (top.left + top.width / 2f) * size.width
                        val cy = levelToY(top.level.toFloat()) + blockHeight / 2f
                        drawCircle(
                            color = SunGold.copy(alpha = perfectRingAlpha),
                            radius = size.minDimension * perfectRingRadius * 0.35f,
                            center = Offset(cx, cy),
                            style = Stroke(width = 6f),
                        )
                    }
                }

                // Floating hint / perfect streak badge
                Column(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (perfectTextVisible) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                        ) {
                            Text(
                                text = if (perfectStreak > 1) {
                                    "${stringResource(R.string.zen_stack_perfect)} ×$perfectStreak"
                                } else {
                                    stringResource(R.string.zen_stack_perfect)
                                },
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                            )
                        }
                    } else if (score == 0) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                        ) {
                            Text(
                                text = stringResource(R.string.zen_stack_tap_hint),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp),
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
            }
        }

        val displayedBest = maxOf(bestScore, score)
        GameOverOverlay(
            visible = isOver,
            subtitle = "You balanced $score calm ceramic layers",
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
