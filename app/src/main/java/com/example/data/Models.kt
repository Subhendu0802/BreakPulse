package com.example.data

import androidx.annotation.StringRes
import com.example.R

enum class MiniGameId(
    @StringRes val titleRes: Int,
    @StringRes val subtitleRes: Int,
    val estimatedSeconds: Int,
    val lowerIsBetter: Boolean = false,
) {
    COLOR_CALM(
        titleRes = R.string.game_color_calm_title,
        subtitleRes = R.string.game_color_calm_sub,
        estimatedSeconds = 45,
    ),
    ZEN_STACK(
        titleRes = R.string.game_zen_stack_title,
        subtitleRes = R.string.game_zen_stack_sub,
        estimatedSeconds = 60,
    ),
    BUBBLE_POP(
        titleRes = R.string.game_bubble_pop_title,
        subtitleRes = R.string.game_bubble_pop_sub,
        estimatedSeconds = 45,
    ),
    MEMORY_PAIR(
        titleRes = R.string.game_memory_pair_title,
        subtitleRes = R.string.game_memory_pair_sub,
        estimatedSeconds = 60,
        lowerIsBetter = true,
    ),
}

enum class AppTab(@StringRes val labelRes: Int) {
    GAMES(R.string.nav_games),
    BREATHE(R.string.nav_breathe),
    STATS(R.string.nav_stats),
}

sealed interface AppRoute {
    data object Home : AppRoute
    data class Game(val gameId: MiniGameId) : AppRoute
}

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK,
}

enum class BreatheMode(
    @StringRes val titleRes: Int,
    @StringRes val descRes: Int,
    val phases: List<BreathePhase>,
    val totalCycles: Int,
) {
    BOX(
        titleRes = R.string.breathe_box_mode,
        descRes = R.string.breathe_box_desc,
        phases = listOf(
            BreathePhase(R.string.phase_inhale, 4, 0.35f, 1.0f),
            BreathePhase(R.string.phase_hold, 4, 1.0f, 1.0f),
            BreathePhase(R.string.phase_exhale, 4, 1.0f, 0.35f),
            BreathePhase(R.string.phase_rest, 4, 0.35f, 0.35f),
        ),
        totalCycles = 4,
    ),
    EYE_RESET(
        titleRes = R.string.breathe_eye_mode,
        descRes = R.string.breathe_eye_desc,
        phases = listOf(
            BreathePhase(R.string.phase_look_away, 20, 0.45f, 0.95f),
            BreathePhase(R.string.phase_blink, 5, 0.95f, 0.45f),
        ),
        totalCycles = 2,
    ),
    RELAX_478(
        titleRes = R.string.breathe_relax_mode,
        descRes = R.string.breathe_relax_desc,
        phases = listOf(
            BreathePhase(R.string.phase_inhale, 4, 0.35f, 1.0f),
            BreathePhase(R.string.phase_hold, 7, 1.0f, 1.0f),
            BreathePhase(R.string.phase_exhale, 8, 1.0f, 0.35f),
        ),
        totalCycles = 3,
    ),
}

data class BreathePhase(
    @StringRes val labelRes: Int,
    val durationSeconds: Int,
    val startScale: Float,
    val endScale: Float,
)

data class SessionEntry(
    val id: String,
    val title: String,
    val summary: String,
    val timestampMillis: Long,
    val category: String,
)

data class BreakStats(
    val breaksToday: Int = 0,
    val totalBreaks: Int = 0,
    val totalMinutes: Int = 0,
    val streakDays: Int = 0,
    val colorCalmBest: Int = 0,
    val zenStackBest: Int = 0,
    val bubblePopBest: Int = 0,
    val memoryPairBestMoves: Int = 0, // 0 means not played yet; lower is better
    val recentSessions: List<SessionEntry> = emptyList(),
    val hapticsEnabled: Boolean = true,
    val soundEnabled: Boolean = true,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
) {
    fun bestFor(gameId: MiniGameId): Int = when (gameId) {
        MiniGameId.COLOR_CALM -> colorCalmBest
        MiniGameId.ZEN_STACK -> zenStackBest
        MiniGameId.BUBBLE_POP -> bubblePopBest
        MiniGameId.MEMORY_PAIR -> memoryPairBestMoves
    }
}
