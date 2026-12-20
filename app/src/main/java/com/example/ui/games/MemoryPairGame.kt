package com.example.ui.games

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Coffee
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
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
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private data class MemorySymbol(
    val pairId: Int,
    val label: String,
    val icon: ImageVector,
    val tint: Color,
)

private data class MemoryCardState(
    val id: Int,
    val symbol: MemorySymbol,
    val isFaceUp: Boolean = false,
    val isMatched: Boolean = false,
)

private val MemorySymbols = listOf(
    MemorySymbol(0, "Coffee", Icons.Rounded.Coffee, SoftPeach),
    MemorySymbol(1, "Leaf", Icons.Rounded.Eco, SoftSageBlock),
    MemorySymbol(2, "Sun", Icons.Rounded.WbSunny, SunGold),
    MemorySymbol(3, "Water", Icons.Rounded.WaterDrop, CalmSky),
    MemorySymbol(4, "Breeze", Icons.Rounded.Air, LavenderStone),
    MemorySymbol(5, "Spark", Icons.Rounded.AutoAwesome, Color(0xFFD97742)),
)

private fun buildShuffledDeck(): List<MemoryCardState> {
    val paired = (MemorySymbols + MemorySymbols).shuffled()
    return paired.mapIndexed { idx, symbol ->
        MemoryCardState(id = idx, symbol = symbol)
    }
}

@Composable
fun MemoryPairGame(
    bestMoves: Int,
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
    val cards = remember(roundKey) {
        mutableStateListOf<MemoryCardState>().apply { addAll(buildShuffledDeck()) }
    }
    var firstFlippedIndex by remember(roundKey) { mutableStateOf<Int?>(null) }
    var inputLocked by remember(roundKey) { mutableStateOf(false) }
    var moves by remember(roundKey) { mutableIntStateOf(0) }
    var elapsedSeconds by remember(roundKey) { mutableIntStateOf(0) }
    var matchedPairs by remember(roundKey) { mutableIntStateOf(0) }
    var isOver by remember(roundKey) { mutableStateOf(false) }

    LaunchedEffect(roundKey, isOver) {
        if (isOver) return@LaunchedEffect
        while (true) {
            delay(1000L)
            elapsedSeconds += 1
        }
    }

    fun onCardTapped(index: Int) {
        if (inputLocked || isOver) return
        val card = cards[index]
        if (card.isFaceUp || card.isMatched) return

        CalmFeedback.hapticTap(haptic, hapticsEnabled)
        CalmFeedback.playSoftTap(soundEnabled)
        cards[index] = card.copy(isFaceUp = true)

        val prevIndex = firstFlippedIndex
        if (prevIndex == null) {
            firstFlippedIndex = index
        } else {
            moves += 1
            firstFlippedIndex = null
            val prevCard = cards[prevIndex]
            if (prevCard.symbol.pairId == card.symbol.pairId) {
                cards[prevIndex] = prevCard.copy(isMatched = true)
                cards[index] = cards[index].copy(isMatched = true)
                matchedPairs += 1
                CalmFeedback.playPerfect(soundEnabled)

                if (matchedPairs == MemorySymbols.size) {
                    isOver = true
                    CalmFeedback.playComplete(soundEnabled)
                    onFinish(moves)
                }
            } else {
                inputLocked = true
                scope.launch {
                    delay(720L)
                    cards[prevIndex] = cards[prevIndex].copy(isFaceUp = false)
                    cards[index] = cards[index].copy(isFaceUp = false)
                    inputLocked = false
                }
            }
        }
    }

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
                title = stringResource(MiniGameId.MEMORY_PAIR.titleRes),
                primaryMetricLabel = stringResource(R.string.moves_label),
                primaryMetricValue = moves.toString(),
                timerSeconds = elapsedSeconds,
                onBack = onExit,
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 460.dp)
                    .padding(horizontal = 24.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                ) {
                    Text(
                        text = "$matchedPairs / ${MemorySymbols.size} pairs",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                }
                if (bestMoves > 0) {
                    Text(
                        text = "${stringResource(R.string.best_prefix)}: $bestMoves moves",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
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
                    val columns = 3
                    val rows = 4
                    val gap = 12.dp
                    val maxCardWidth = (minOf(maxWidth, 420.dp) - gap * (columns - 1)) / columns
                    val maxCardHeight = (minOf(maxHeight, 560.dp) - gap * (rows - 1)) / rows
                    val boardWidth = minOf(maxCardWidth, maxCardHeight * 0.88f) * columns + gap * (columns - 1)

                    Column(
                        modifier = Modifier.widthIn(max = boardWidth),
                        verticalArrangement = Arrangement.spacedBy(gap),
                    ) {
                        for (r in 0 until rows) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(gap),
                            ) {
                                for (c in 0 until columns) {
                                    val idx = r * columns + c
                                    val card = cards[idx]
                                    MemoryCardItem(
                                        card = card,
                                        onClick = { onCardTapped(idx) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(0.88f)
                                            .testTag("memory_card_$idx"),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Text(
                text = stringResource(R.string.memory_pair_hint),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 14.dp),
            )
        }

        val displayedBest = when {
            bestMoves == 0 -> moves
            moves == 0 -> bestMoves
            else -> minOf(bestMoves, moves)
        }
        GameOverOverlay(
            visible = isOver,
            subtitle = "Matched all pairs in ${elapsedSeconds}s",
            scoreLabel = stringResource(R.string.moves_label),
            scoreValue = moves.toString(),
            bestLabel = stringResource(R.string.best_prefix),
            bestValue = displayedBest.toString(),
            isNewBest = isNewBest,
            onReplay = { roundKey += 1 },
            onHome = onExit,
        )
    }
}

@Composable
private fun MemoryCardItem(
    card: MemoryCardState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val rotation by animateFloatAsState(
        targetValue = if (card.isFaceUp || card.isMatched) 180f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "card_flip",
    )
    val matchScale by animateFloatAsState(
        targetValue = if (card.isMatched) 0.94f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "card_match_scale",
    )
    val density = LocalDensity.current.density

    Box(
        modifier = modifier
            .graphicsLayer {
                rotationY = rotation
                scaleX = matchScale
                scaleY = matchScale
                cameraDistance = 12f * density
            }
            .clip(RoundedCornerShape(22.dp))
            .clickable(
                enabled = !card.isMatched && !card.isFaceUp,
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(),
                onClick = onClick,
            ),
    ) {
        if (rotation <= 90f) {
            // Card back
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.primary)
                    .border(
                        width = 1.5.dp,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(22.dp),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.22f)),
                )
            }
        } else {
            // Card face (flipped back horizontally so icon isn't mirrored)
            Surface(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { rotationY = 180f },
                shape = RoundedCornerShape(22.dp),
                color = if (card.isMatched) {
                    card.symbol.tint.copy(alpha = 0.22f)
                } else {
                    MaterialTheme.colorScheme.surface
                },
                tonalElevation = if (card.isMatched) 0.dp else 3.dp,
                shadowElevation = if (card.isMatched) 0.dp else 2.dp,
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .border(
                            width = if (card.isMatched) 2.dp else 1.dp,
                            color = if (card.isMatched) card.symbol.tint.copy(alpha = 0.65f)
                            else MaterialTheme.colorScheme.outlineVariant,
                            shape = RoundedCornerShape(22.dp),
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(card.symbol.tint.copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = card.symbol.icon,
                                contentDescription = card.symbol.label,
                                tint = card.symbol.tint,
                                modifier = Modifier.size(24.dp),
                            )
                        }
                        Text(
                            text = card.symbol.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}
