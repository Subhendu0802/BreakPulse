package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppRoute
import com.example.data.AppTab
import com.example.data.BreakRepository
import com.example.data.BreakStats
import com.example.data.MiniGameId
import com.example.data.ThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class BreakPulseUiState(
    val selectedTab: AppTab = AppTab.GAMES,
    val route: AppRoute = AppRoute.Home,
    val stats: BreakStats = BreakStats(),
    val lastGameNewBest: Boolean = false,
)

class BreakPulseViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = BreakRepository(application.applicationContext)

    private val _uiState = MutableStateFlow(BreakPulseUiState())
    val uiState: StateFlow<BreakPulseUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.statsFlow.collect { stats ->
                _uiState.update { it.copy(stats = stats) }
            }
        }
    }

    fun selectTab(tab: AppTab) {
        _uiState.update { it.copy(selectedTab = tab, route = AppRoute.Home) }
    }

    fun openGame(gameId: MiniGameId) {
        _uiState.update { it.copy(route = AppRoute.Game(gameId), lastGameNewBest = false) }
    }

    fun openRandomGame() {
        val current = (_uiState.value.route as? AppRoute.Game)?.gameId
        val candidates = MiniGameId.entries.filter { it != current }
        val next = candidates.random()
        openGame(next)
    }

    fun closeGame() {
        _uiState.update { it.copy(route = AppRoute.Home, lastGameNewBest = false) }
    }

    fun onGameFinished(gameId: MiniGameId, score: Int, minutesSpent: Int = 1) {
        viewModelScope.launch {
            val isNewBest = repository.recordGameCompletion(
                gameId = gameId,
                score = score,
                minutesSpent = minutesSpent,
            )
            _uiState.update { it.copy(lastGameNewBest = isNewBest) }
        }
    }

    fun onBreatheFinished(modeLabel: String, minutesSpent: Int = 1) {
        viewModelScope.launch {
            repository.recordBreatheCompletion(label = modeLabel, minutesSpent = minutesSpent)
        }
    }

    fun setHapticsEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setHapticsEnabled(enabled) }
    }

    fun setSoundEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setSoundEnabled(enabled) }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { repository.setThemeMode(mode) }
    }

    fun resetProgress() {
        viewModelScope.launch { repository.resetProgress() }
    }
}
