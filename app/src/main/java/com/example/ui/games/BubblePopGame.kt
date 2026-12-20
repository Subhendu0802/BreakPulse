package com.example.ui.games

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.audio.CalmFeedback
import com.example.data.MiniGameId
import com.example.ui.components.GameOverOverlay
import com.example.ui.components.GameTopBar
import com.example.ui.theme.CalmSky
import com.example.ui.theme.SoftPeach
import com.example.ui.theme.SoftSageBlock
import com.example.ui.theme.SunGold
import kotlinx.coroutines.delay
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

private data class CalmOrb(
    val id: Long,
    var xNorm: Float,
    var yNorm: Float,
    val baseXNorm: Float,
    val radiusPxFactor: Float, // fraction of minDimension
    val speed: Float,
    val swayPhase: Float,
    val color: Color,
    val isGolden: Boolean,
)

private data class PopRipple(
    val xNorm: Float,
    val yNorm: Float,
    val color: Color,
    var progress: Float = 0f,
)

private val OrbPalette = listOf(
    SoftSageBlock,
    CalmSky,
    SoftPeach,
    Color(0xFFA7C6BA),
    Color(0xFF9C96BF),
)

@Composable
fun BubblePopGame(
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
    var score by remember(roundKey) { mutableIntStateOf(0) }
    var poppedCount by remember(roundKey) { mutableIntStateOf(0) }
    var combo by remember(roundKey) { mutableIntStateOf(0) }
    var lastPopMs by remember(roundKey) { mutableLongStateOf(0L) }
    var timeLeft by remember(roundKey) { mutableIntStateOf(45) }
    var isOver by remember(roundKey) { mutableStateOf(false) }
    var nextId by remember(roundKey) { mutableLongStateOf(1L) }
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }

    val orbs = remember(roundKey) { mutableStateListOf<CalmOrb>() }
    val ripples = remember(roundKey) { mutableStateListOf<PopRipple>() }

    fun spawnOrb(startY: Float = 1.08f) {
        val isGolden = Random.nextFloat() < 0.16f
        val x = 0.13f + Random.nextFloat() * 0.74f
        orbs.add(
            CalmOrb(
                id = nextId++,
                xNorm = x,
                yNorm = startY,
                baseXNorm = x,
                radiusPxFactor = if (isGolden) 0.068f else (0.065f + Random.nextFloat() * 0.042f),
                speed = if (isGolden) 0.24f else (0.14f + Random.nextFloat() * 0.11f),
                swayPhase = Random.nextFloat() * 6.28f,
                color = if (isGolden) SunGold else OrbPalette[Random.nextInt(OrbPalette.size)],
                isGolden = isGolden,
            )
        )
    }

    // Seed initial orbs nicely across screen
    LaunchedEffect(roundKey) {
        repeat(6) { idx ->
            spawnOrb(startY = 0.30f + idx * 0.13f)
        }
    }

    // Countdown timer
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

    // Smooth bubble drift & ripple physics
    LaunchedEffect(roundKey, isOver) {
        var lastNanos = 0L
        var elapsed = 0f
        var spawnTimer = 0f
        while (!isOver) {
            withFrameNanos { nanos ->
                if (lastNanos == 0L) {
                    lastNanos = nanos
                    return@withFrameNanos
                }
                val dt = ((nanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                lastNanos = nanos
                elapsed += dt
                spawnTimer += dt

                if (spawnTimer >= 0.62f && orbs.size < 13) {
                    spawnTimer = 0f
                    spawnOrb()
                }

                for (i in orbs.lastIndex downTo 0) {
                    val orb = orbs[i]
                    val newY = orb.yNorm - orb.speed * dt
                    val newX = (orb.baseXNorm + sin(elapsed * 1.4f + orb.swayPhase) * 0.035f)
                        .coerceIn(0.10f, 0.90f)
                    if (newY < -0.14f) {
                        orbs.removeAt(i)
                    } else {
                        orbs[i] = orb.copy(xNorm = newX, yNorm = newY)
                    }
                }

                for (i in ripples.lastIndex downTo 0) {
                    val r = ripples[i]
                    val next = r.progress + dt * 2.2f
                    if (next >= 1f) {
                        ripples.removeAt(i)
                    } else {
                        ripples[i] = r.copy(progress = next)
                    }
                }
            }
        }
    }

    val timeFraction by animateFloatAsState(
        targetValue = (timeLeft / 45f).coerceIn(0f, 1f),
        label = "bubble_timer",
    )

    val bgTop = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
    val bgBottom = MaterialTheme.colorScheme.background

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(bgTop, bgBottom)))
            .safeDrawingPadding(),
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            GameTopBar(
                title = stringResource(MiniGameId.BUBBLE_POP.titleRes),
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

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
                    .padding(horizontal = 20.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.bubble_pop_hint),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (combo >= 2) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                    ) {
                        Text(
                            text = "×$combo",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize()
                    .testTag("bubble_pop_canvas")
                    .onSizeChanged { canvasSize = it }
                    .pointerInput(isOver, roundKey) {
                        detectTapGestures { offset ->
                            if (isOver || canvasSize.width == 0 || canvasSize.height == 0) return@detectTapGestures
                            val w = canvasSize.width.toFloat()
                            val h = canvasSize.height.toFloat()
                            val minDim = minOf(w, h)
                            val hitIdx = orbs.indexOfLast { orb ->
                                val cx = orb.xNorm * w
                                val cy = orb.yNorm * h
                                val radius = (orb.radiusPxFactor * minDim) * 1.25f // generous thumb hit target
                                hypot(offset.x - cx, offset.y - cy) <= radius
                            }
                            if (hitIdx >= 0) {
                                val orb = orbs.removeAt(hitIdx)
                                val now = System.currentTimeMillis()
                                combo = if (now - lastPopMs < 1300L) combo + 1 else 1
                                lastPopMs = now
                                val points = if (orb.isGolden) 3 else 1
                                score += points
                                poppedCount += 1
                                ripples.add(PopRipple(orb.xNorm, orb.yNorm, orb.color))
                                CalmFeedback.hapticTap(haptic, hapticsEnabled)
                                if (orb.isGolden) {
                                    CalmFeedback.playPerfect(soundEnabled)
                                } else {
                                    CalmFeedback.playPop(soundEnabled, combo)
                                }
                            }
                        }
                    },
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val minDim = size.minDimension

                    // Expanding pop ripples
                    for (r in ripples) {
                        val center = Offset(r.xNorm * size.width, r.yNorm * size.height)
                        val radius = minDim * (0.06f + r.progress * 0.14f)
                        val alpha = (1f - r.progress).coerceIn(0f, 1f)
                        drawCircle(
                            color = r.color.copy(alpha = alpha * 0.7f),
                            radius = radius,
                            center = center,
                            style = Stroke(width = 6f * alpha + 1f),
                        )
                        drawCircle(
                            color = Color.White.copy(alpha = alpha * 0.5f),
                            radius = radius * 0.65f,
                            center = center,
                            style = Stroke(width = 3f * alpha + 1f),
                        )
                    }

                    // Iridescent floating orbs
                    for (orb in orbs) {
                        val center = Offset(orb.xNorm * size.width, orb.yNorm * size.height)
                        val radius = orb.radiusPxFactor * minDim

                        // Outer soft halo for golden bonus orbs
                        if (orb.isGolden) {
                            drawCircle(
                                color = SunGold.copy(alpha = 0.24f),
                                radius = radius * 1.24f,
                                center = center,
                            )
                        }

                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.85f),
                                    orb.color.copy(alpha = 0.62f),
                                    orb.color.copy(alpha = 0.85f),
                                ),
                                center = Offset(center.x - radius * 0.28f, center.y - radius * 0.28f),
                                radius = radius * 1.35f,
                            ),
                            radius = radius,
                            center = center,
                        )
                        drawCircle(
                            color = Color.White.copy(alpha = 0.62f),
                            radius = radius,
                            center = center,
                            style = Stroke(width = 2.5f),
                        )
                        // Specular shine highlight
                        drawCircle(
                            color = Color.White.copy(alpha = 0.75f),
                            radius = radius * 0.22f,
                            center = Offset(center.x - radius * 0.34f, center.y - radius * 0.34f),
                        )
                    }
                }
            }
        }

        val displayedBest = maxOf(bestScore, score)
        GameOverOverlay(
            visible = isOver,
            subtitle = "You popped $poppedCount calm orbs",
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
