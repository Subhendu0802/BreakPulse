package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Coffee
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.BreakStats
import com.example.data.MiniGameId
import com.example.ui.theme.CalmSky
import com.example.ui.theme.SoftPeach
import com.example.ui.theme.SoftSageBlock
import com.example.ui.theme.SunGold
import java.util.Calendar

@Composable
fun HomeScreen(
    stats: BreakStats,
    onOpenGame: (MiniGameId) -> Unit,
    onQuickShuffle: () -> Unit,
    onOpenBreathe: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val greeting = remember {
        when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
            in 5..11 -> "Morning reset"
            in 12..16 -> "Afternoon pause"
            in 17..21 -> "Evening unwind"
            else -> "Quiet break"
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        val isWide = maxWidth >= 600.dp

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            // App header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Text(
                            text = stringResource(R.string.tagline),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier
                            .testTag("home_breathe_chip")
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(),
                                onClick = onOpenBreathe,
                            ),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Air,
                                contentDescription = stringResource(R.string.nav_breathe),
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = stringResource(R.string.nav_breathe),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                        }
                    }
                }
            }

            // Editorial Hero Banner
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                        .clip(RoundedCornerShape(28.dp)),
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_banner),
                        contentDescription = "Sunlit calm desk break sanctuary",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    // Soft readability gradient scrim on the left side
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        Color(0xE61B2622),
                                        Color(0x991B2622),
                                        Color(0x221B2622),
                                    ),
                                )
                            ),
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(22.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color.White.copy(alpha = 0.18f),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Spa,
                                    contentDescription = null,
                                    tint = Color(0xFFF7F5F0),
                                    modifier = Modifier.size(14.dp),
                                )
                                Text(
                                    text = greeting,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color(0xFFF7F5F0),
                                )
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = "Step back.\nPlay for a minute.",
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color(0xFFFBF9F5),
                            )
                            Button(
                                onClick = onQuickShuffle,
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("quick_refresh_button"),
                                shape = RoundedCornerShape(50),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.secondary,
                                    contentColor = Color.White,
                                ),
                                contentPadding = PaddingValues(horizontal = 20.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Shuffle,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = stringResource(R.string.quick_shuffle),
                                    style = MaterialTheme.typography.labelLarge,
                                )
                            }
                        }
                    }
                }
            }

            // Today's 3-Metric Strip
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    MetricPillCard(
                        icon = Icons.Rounded.Coffee,
                        value = stats.breaksToday.toString(),
                        label = stringResource(R.string.breaks_today_label),
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        iconTint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f),
                    )
                    MetricPillCard(
                        icon = Icons.Rounded.LocalFireDepartment,
                        value = "${stats.streakDays}d",
                        label = stringResource(R.string.streak_label),
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        iconTint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.weight(1f),
                    )
                    MetricPillCard(
                        icon = Icons.Rounded.Schedule,
                        value = stats.totalMinutes.toString(),
                        label = stringResource(R.string.minutes_label),
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        iconTint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            // Section Title
            item {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = stringResource(R.string.section_mini_games),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = stringResource(R.string.section_mini_games_sub),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Game Cards Grid
            if (isWide) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            GameShowcaseCard(
                                gameId = MiniGameId.COLOR_CALM,
                                bestScore = stats.colorCalmBest,
                                drawableRes = R.drawable.img_color_calm,
                                onClick = { onOpenGame(MiniGameId.COLOR_CALM) },
                                modifier = Modifier.weight(1f),
                            )
                            GameShowcaseCard(
                                gameId = MiniGameId.ZEN_STACK,
                                bestScore = stats.zenStackBest,
                                drawableRes = R.drawable.img_zen_stack,
                                onClick = { onOpenGame(MiniGameId.ZEN_STACK) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            GameShowcaseCard(
                                gameId = MiniGameId.BUBBLE_POP,
                                bestScore = stats.bubblePopBest,
                                drawableRes = R.drawable.img_bubble_pop,
                                onClick = { onOpenGame(MiniGameId.BUBBLE_POP) },
                                modifier = Modifier.weight(1f),
                            )
                            GameShowcaseCard(
                                gameId = MiniGameId.MEMORY_PAIR,
                                bestScore = stats.memoryPairBestMoves,
                                drawableRes = null,
                                onClick = { onOpenGame(MiniGameId.MEMORY_PAIR) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            } else {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        GameShowcaseCard(
                            gameId = MiniGameId.ZEN_STACK,
                            bestScore = stats.zenStackBest,
                            drawableRes = R.drawable.img_zen_stack,
                            onClick = { onOpenGame(MiniGameId.ZEN_STACK) },
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            CompactGameCard(
                                gameId = MiniGameId.COLOR_CALM,
                                bestScore = stats.colorCalmBest,
                                drawableRes = R.drawable.img_color_calm,
                                onClick = { onOpenGame(MiniGameId.COLOR_CALM) },
                                modifier = Modifier.weight(1f),
                            )
                            CompactGameCard(
                                gameId = MiniGameId.BUBBLE_POP,
                                bestScore = stats.bubblePopBest,
                                drawableRes = R.drawable.img_bubble_pop,
                                onClick = { onOpenGame(MiniGameId.BUBBLE_POP) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                        GameShowcaseCard(
                            gameId = MiniGameId.MEMORY_PAIR,
                            bestScore = stats.memoryPairBestMoves,
                            drawableRes = null,
                            onClick = { onOpenGame(MiniGameId.MEMORY_PAIR) },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun MetricPillCard(
    icon: ImageVector,
    value: String,
    label: String,
    containerColor: Color,
    iconTint: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = containerColor,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(iconTint.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(16.dp),
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun GameShowcaseCard(
    gameId: MiniGameId,
    bestScore: Int,
    drawableRes: Int?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bestText = when {
        bestScore <= 0 -> stringResource(R.string.not_played_yet)
        gameId.lowerIsBetter -> "${stringResource(R.string.best_prefix)}: $bestScore moves"
        else -> "${stringResource(R.string.best_prefix)}: $bestScore"
    }

    Surface(
        modifier = modifier
            .testTag("game_card_${gameId.name.lowercase()}")
            .clip(RoundedCornerShape(24.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(),
                onClick = onClick,
            ),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        shadowElevation = 2.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .clip(RoundedCornerShape(18.dp)),
            ) {
                if (drawableRes != null) {
                    Image(
                        painter = painterResource(drawableRes),
                        contentDescription = stringResource(gameId.titleRes),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    MemoryPairArtwork(modifier = Modifier.fillMaxSize())
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                    ) {
                        Text(
                            text = "~${gameId.estimatedSeconds}s",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                    }
                }
                Text(
                    text = stringResource(gameId.titleRes),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = stringResource(gameId.subtitleRes),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = bestText,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.primary,
                )
            }

            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = stringResource(R.string.play_now),
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(24.dp),
                )
            }
        }
    }
}

@Composable
private fun CompactGameCard(
    gameId: MiniGameId,
    bestScore: Int,
    drawableRes: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bestText = if (bestScore > 0) "${stringResource(R.string.best_prefix)}: $bestScore"
    else "~${gameId.estimatedSeconds}s"

    Surface(
        modifier = modifier
            .testTag("game_card_${gameId.name.lowercase()}")
            .clip(RoundedCornerShape(24.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(),
                onClick = onClick,
            ),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        shadowElevation = 2.dp,
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(112.dp)
                    .clip(RoundedCornerShape(18.dp)),
            ) {
                Image(
                    painter = painterResource(drawableRes),
                    contentDescription = stringResource(gameId.titleRes),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.Black.copy(alpha = 0.45f),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp),
                ) {
                    Text(
                        text = bestText,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = stringResource(gameId.titleRes),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = 4.dp),
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = stringResource(gameId.subtitleRes),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
            )
        }
    }
}

@Composable
private fun MemoryPairArtwork(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.background(
            Brush.linearGradient(
                listOf(
                    MaterialTheme.colorScheme.primaryContainer,
                    MaterialTheme.colorScheme.tertiaryContainer,
                )
            )
        ),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            rotate(degrees = -12f, pivot = Offset(w * 0.36f, h * 0.56f)) {
                drawRoundRect(
                    color = SoftSageBlock,
                    topLeft = Offset(w * 0.14f, h * 0.24f),
                    size = Size(w * 0.44f, h * 0.56f),
                    cornerRadius = CornerRadius(18f, 18f),
                )
            }
            rotate(degrees = 10f, pivot = Offset(w * 0.62f, h * 0.52f)) {
                drawRoundRect(
                    color = Color(0xFFFCFBF8),
                    topLeft = Offset(w * 0.40f, h * 0.20f),
                    size = Size(w * 0.44f, h * 0.56f),
                    cornerRadius = CornerRadius(18f, 18f),
                )
            }
            drawCircle(
                color = SoftPeach.copy(alpha = 0.85f),
                radius = w * 0.12f,
                center = Offset(w * 0.62f, h * 0.46f),
            )
            drawCircle(
                color = SunGold.copy(alpha = 0.7f),
                radius = w * 0.06f,
                center = Offset(w * 0.28f, h * 0.34f),
            )
            drawCircle(
                color = CalmSky.copy(alpha = 0.7f),
                radius = w * 0.05f,
                center = Offset(w * 0.78f, h * 0.78f),
            )
        }
        Icon(
            imageVector = Icons.Rounded.Eco,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier
                .align(Alignment.Center)
                .size(20.dp)
                .padding(start = 2.dp),
        )
        Icon(
            imageVector = Icons.Rounded.WbSunny,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.secondary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(10.dp)
                .size(16.dp),
        )
        Icon(
            imageVector = Icons.Rounded.AutoAwesome,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.75f),
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(10.dp)
                .size(14.dp),
        )
    }
}
