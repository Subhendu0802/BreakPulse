package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RemoveRedEye
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.audio.CalmFeedback
import com.example.data.BreatheMode
import kotlinx.coroutines.delay

@Composable
fun BreatheScreen(
    hapticsEnabled: Boolean,
    soundEnabled: Boolean,
    onBreatheComplete: (modeLabel: String, minutesSpent: Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    var selectedMode by remember { mutableStateOf(BreatheMode.BOX) }
    var isRunning by remember { mutableStateOf(false) }
    var completed by remember { mutableStateOf(false) }
    var currentCycle by remember { mutableIntStateOf(1) }
    var phaseIndex by remember { mutableIntStateOf(0) }
    var phaseRemaining by remember { mutableIntStateOf(selectedMode.phases.first().durationSeconds) }
    var targetScale by remember { mutableFloatStateOf(0.55f) }
    var totalElapsedSec by remember { mutableIntStateOf(0) }

    val activeModeLabel = stringResource(selectedMode.titleRes)

    LaunchedEffect(isRunning, selectedMode) {
        if (!isRunning) {
            targetScale = 0.55f
            return@LaunchedEffect
        }
        completed = false
        currentCycle = 1
        phaseIndex = 0
        totalElapsedSec = 0

        outer@ for (cycle in 1..selectedMode.totalCycles) {
            currentCycle = cycle
            for ((idx, phase) in selectedMode.phases.withIndex()) {
                phaseIndex = idx
                targetScale = phase.endScale
                CalmFeedback.hapticTap(haptic, hapticsEnabled)
                CalmFeedback.playBreathCue(soundEnabled, rising = phase.endScale >= phase.startScale)
                for (sec in phase.durationSeconds downTo 1) {
                    phaseRemaining = sec
                    delay(1000L)
                    totalElapsedSec += 1
                }
            }
        }

        isRunning = false
        completed = true
        CalmFeedback.playComplete(soundEnabled)
        onBreatheComplete(activeModeLabel, (totalElapsedSec / 60).coerceAtLeast(1))
    }

    val currentPhase = selectedMode.phases.getOrNull(phaseIndex) ?: selectedMode.phases.first()
    val animatedScale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = tween(
            durationMillis = if (isRunning) currentPhase.durationSeconds * 1000 else 650,
        ),
        label = "breathe_aura_scale",
    )

    val totalDurationSec = remember(selectedMode) {
        selectedMode.phases.sumOf { it.durationSeconds } * selectedMode.totalCycles
    }
    val sessionProgress = if (isRunning) {
        (totalElapsedSec.toFloat() / totalDurationSec.coerceAtLeast(1)).coerceIn(0f, 1f)
    } else if (completed) 1f else 0f

    val primaryColor = MaterialTheme.colorScheme.primary
    val primaryContainer = MaterialTheme.colorScheme.primaryContainer
    val tertiaryColor = MaterialTheme.colorScheme.tertiary
    val trackColor = MaterialTheme.colorScheme.surfaceContainerHigh

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        horizontalAlignment = Alignment.CenterHorizontally,
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp),
            ) {
                Text(
                    text = stringResource(R.string.breathe_title),
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = stringResource(R.string.breathe_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // Mode Selector Row
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                BreatheMode.entries.forEach { mode ->
                    val isSelected = mode == selectedMode
                    val icon = when (mode) {
                        BreatheMode.BOX -> Icons.Rounded.Air
                        BreatheMode.EYE_RESET -> Icons.Rounded.RemoveRedEye
                        BreatheMode.RELAX_478 -> Icons.Rounded.SelfImprovement
                    }
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("breathe_mode_${mode.name.lowercase()}")
                            .clip(RoundedCornerShape(20.dp))
                            .clickable(
                                enabled = !isRunning,
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(),
                            ) {
                                selectedMode = mode
                                completed = false
                                phaseRemaining = mode.phases.first().durationSeconds
                            },
                        shape = RoundedCornerShape(20.dp),
                        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surfaceContainerLow,
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(22.dp),
                            )
                            Text(
                                text = stringResource(mode.titleRes),
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer
                                else MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }

        // Layered Breathing Lotus Orb
        item {
            Box(
                modifier = Modifier
                    .size(290.dp)
                    .padding(8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val maxRadius = size.minDimension / 2f

                    // Outer progress track
                    drawArc(
                        color = trackColor,
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = Offset(8f, 8f),
                        size = Size(size.width - 16f, size.height - 16f),
                        style = Stroke(width = 10f, cap = StrokeCap.Round),
                    )
                    if (sessionProgress > 0f) {
                        drawArc(
                            color = primaryColor,
                            startAngle = -90f,
                            sweepAngle = 360f * sessionProgress,
                            useCenter = false,
                            topLeft = Offset(8f, 8f),
                            size = Size(size.width - 16f, size.height - 16f),
                            style = Stroke(width = 10f, cap = StrokeCap.Round),
                        )
                    }

                    // Layered soft organic aura circles
                    val r1 = maxRadius * 0.84f * animatedScale
                    val r2 = maxRadius * 0.66f * animatedScale
                    val r3 = maxRadius * 0.50f * animatedScale

                    drawCircle(
                        color = primaryContainer.copy(alpha = 0.52f),
                        radius = r1,
                        center = center,
                    )
                    drawCircle(
                        color = tertiaryColor.copy(alpha = 0.24f),
                        radius = r2,
                        center = center,
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(primaryColor.copy(alpha = 0.90f), primaryColor),
                            center = Offset(center.x - r3 * 0.2f, center.y - r3 * 0.2f),
                            radius = r3 * 1.4f,
                        ),
                        radius = r3,
                        center = center,
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    if (completed) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = stringResource(R.string.breathe_done),
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(36.dp),
                        )
                    } else {
                        Text(
                            text = if (isRunning) "${phaseRemaining}s" else "${totalDurationSec}s",
                            style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onPrimary,
                        )
                    }
                    if (isRunning) {
                        Text(
                            text = "Cycle $currentCycle/${selectedMode.totalCycles}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f),
                        )
                    }
                }
            }
        }

        // Phase instruction & description
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 420.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = when {
                        completed -> stringResource(R.string.breathe_done)
                        isRunning -> stringResource(currentPhase.labelRes)
                        else -> stringResource(R.string.phase_ready)
                    },
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = stringResource(selectedMode.descRes),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                AnimatedVisibility(
                    visible = completed,
                    enter = fadeIn(),
                    exit = fadeOut(),
                ) {
                    Text(
                        text = "Logged to your refresh streak",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }

        // Primary Start / Stop Action
        item {
            if (isRunning) {
                OutlinedButton(
                    onClick = { isRunning = false },
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 320.dp)
                        .height(54.dp)
                        .testTag("breathe_stop_button"),
                    shape = RoundedCornerShape(18.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Stop,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.breathe_stop),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            } else {
                Button(
                    onClick = {
                        completed = false
                        isRunning = true
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 320.dp)
                        .height(54.dp)
                        .testTag("breathe_start_button"),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.breathe_start),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}
