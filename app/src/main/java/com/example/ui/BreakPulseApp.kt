package com.example.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Air
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AppRoute
import com.example.data.AppTab
import com.example.data.MiniGameId
import com.example.ui.games.BubblePopGame
import com.example.ui.games.ColorCalmGame
import com.example.ui.games.MemoryPairGame
import com.example.ui.games.ZenStackGame
import com.example.ui.screens.BreatheScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.StatsScreen

@Composable
fun BreakPulseApp(viewModel: BreakPulseViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    AnimatedContent(
        targetState = state.route,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "app_route_transition",
    ) { route ->
        when (route) {
            AppRoute.Home -> MainShell(
                state = state,
                onSelectTab = viewModel::selectTab,
                onOpenGame = viewModel::openGame,
                onQuickShuffle = viewModel::openRandomGame,
                onBreatheComplete = viewModel::onBreatheFinished,
                onToggleHaptics = viewModel::setHapticsEnabled,
                onToggleSound = viewModel::setSoundEnabled,
                onSelectTheme = viewModel::setThemeMode,
                onResetProgress = viewModel::resetProgress,
            )

            is AppRoute.Game -> {
                when (route.gameId) {
                    MiniGameId.COLOR_CALM -> ColorCalmGame(
                        bestScore = state.stats.colorCalmBest,
                        isNewBest = state.lastGameNewBest,
                        hapticsEnabled = state.stats.hapticsEnabled,
                        soundEnabled = state.stats.soundEnabled,
                        onFinish = { score -> viewModel.onGameFinished(MiniGameId.COLOR_CALM, score, 1) },
                        onExit = viewModel::closeGame,
                    )

                    MiniGameId.ZEN_STACK -> ZenStackGame(
                        bestScore = state.stats.zenStackBest,
                        isNewBest = state.lastGameNewBest,
                        hapticsEnabled = state.stats.hapticsEnabled,
                        soundEnabled = state.stats.soundEnabled,
                        onFinish = { score -> viewModel.onGameFinished(MiniGameId.ZEN_STACK, score, 1) },
                        onExit = viewModel::closeGame,
                    )

                    MiniGameId.BUBBLE_POP -> BubblePopGame(
                        bestScore = state.stats.bubblePopBest,
                        isNewBest = state.lastGameNewBest,
                        hapticsEnabled = state.stats.hapticsEnabled,
                        soundEnabled = state.stats.soundEnabled,
                        onFinish = { score -> viewModel.onGameFinished(MiniGameId.BUBBLE_POP, score, 1) },
                        onExit = viewModel::closeGame,
                    )

                    MiniGameId.MEMORY_PAIR -> MemoryPairGame(
                        bestMoves = state.stats.memoryPairBestMoves,
                        isNewBest = state.lastGameNewBest,
                        hapticsEnabled = state.stats.hapticsEnabled,
                        soundEnabled = state.stats.soundEnabled,
                        onFinish = { moves -> viewModel.onGameFinished(MiniGameId.MEMORY_PAIR, moves, 1) },
                        onExit = viewModel::closeGame,
                    )
                }
            }
        }
    }
}

@Composable
private fun MainShell(
    state: BreakPulseUiState,
    onSelectTab: (AppTab) -> Unit,
    onOpenGame: (MiniGameId) -> Unit,
    onQuickShuffle: () -> Unit,
    onBreatheComplete: (String, Int) -> Unit,
    onToggleHaptics: (Boolean) -> Unit,
    onToggleSound: (Boolean) -> Unit,
    onSelectTheme: (com.example.data.ThemeMode) -> Unit,
    onResetProgress: () -> Unit,
) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        val tabContent: @Composable (Modifier) -> Unit = { mod ->
            AnimatedContent(
                targetState = state.selectedTab,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "tab_content_transition",
                modifier = mod,
            ) { tab ->
                when (tab) {
                    AppTab.GAMES -> HomeScreen(
                        stats = state.stats,
                        onOpenGame = onOpenGame,
                        onQuickShuffle = onQuickShuffle,
                        onOpenBreathe = { onSelectTab(AppTab.BREATHE) },
                    )

                    AppTab.BREATHE -> BreatheScreen(
                        hapticsEnabled = state.stats.hapticsEnabled,
                        soundEnabled = state.stats.soundEnabled,
                        onBreatheComplete = onBreatheComplete,
                    )

                    AppTab.STATS -> StatsScreen(
                        stats = state.stats,
                        onToggleHaptics = onToggleHaptics,
                        onToggleSound = onToggleSound,
                        onSelectTheme = onSelectTheme,
                        onResetProgress = onResetProgress,
                    )
                }
            }
        }

        if (useRail) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing),
            ) {
                NavigationRail(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                ) {
                    AppTab.entries.forEach { tab ->
                        val selected = tab == state.selectedTab
                        NavigationRailItem(
                            selected = selected,
                            onClick = { onSelectTab(tab) },
                            icon = {
                                Icon(
                                    imageVector = tabIcon(tab, selected),
                                    contentDescription = stringResource(tab.labelRes),
                                )
                            },
                            label = { Text(stringResource(tab.labelRes)) },
                            modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}"),
                        )
                    }
                }
                Box(modifier = Modifier.weight(1f)) {
                    tabContent(Modifier.fillMaxSize())
                }
            }
        } else {
            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
                bottomBar = {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    ) {
                        AppTab.entries.forEach { tab ->
                            val selected = tab == state.selectedTab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { onSelectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = tabIcon(tab, selected),
                                        contentDescription = stringResource(tab.labelRes),
                                    )
                                },
                                label = { Text(stringResource(tab.labelRes)) },
                                modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}"),
                            )
                        }
                    }
                },
            ) { innerPadding ->
                tabContent(
                    Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                )
            }
        }
    }
}

private fun tabIcon(tab: AppTab, selected: Boolean) = when (tab) {
    AppTab.GAMES -> if (selected) Icons.Rounded.SportsEsports else Icons.Outlined.SportsEsports
    AppTab.BREATHE -> if (selected) Icons.Rounded.Air else Icons.Outlined.Air
    AppTab.STATS -> if (selected) Icons.Rounded.BarChart else Icons.Outlined.BarChart
}
