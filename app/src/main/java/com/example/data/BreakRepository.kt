package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID

private val Context.breakDataStore: DataStore<Preferences> by preferencesDataStore(name = "break_pulse_prefs")

class BreakRepository(private val context: Context) {

    private object Keys {
        val BREAKS_TODAY = intPreferencesKey("breaks_today")
        val TOTAL_BREAKS = intPreferencesKey("total_breaks")
        val TOTAL_MINUTES = intPreferencesKey("total_minutes")
        val STREAK_DAYS = intPreferencesKey("streak_days")
        val LAST_ACTIVE_DAY = stringPreferencesKey("last_active_day")
        val COLOR_CALM_BEST = intPreferencesKey("color_calm_best")
        val ZEN_STACK_BEST = intPreferencesKey("zen_stack_best")
        val BUBBLE_POP_BEST = intPreferencesKey("bubble_pop_best")
        val MEMORY_PAIR_BEST_MOVES = intPreferencesKey("memory_pair_best_moves")
        val RECENT_SESSIONS = stringPreferencesKey("recent_sessions")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val THEME_MODE = stringPreferencesKey("theme_mode")
    }

    val statsFlow: Flow<BreakStats> = context.breakDataStore.data
        .catch { err ->
            if (err is IOException) emit(androidx.datastore.preferences.core.emptyPreferences())
            else throw err
        }
        .map { prefs ->
            val today = todayKey()
            val lastDay = prefs[Keys.LAST_ACTIVE_DAY].orEmpty()
            val rawToday = prefs[Keys.BREAKS_TODAY] ?: 0
            val rawStreak = prefs[Keys.STREAK_DAYS] ?: 0
            val effectiveToday = if (lastDay == today) rawToday else 0
            val effectiveStreak = if (lastDay == today || lastDay == yesterdayKey()) rawStreak else 0

            val themeMode = when (prefs[Keys.THEME_MODE]) {
                ThemeMode.LIGHT.name -> ThemeMode.LIGHT
                ThemeMode.DARK.name -> ThemeMode.DARK
                else -> ThemeMode.SYSTEM
            }

            BreakStats(
                breaksToday = effectiveToday,
                totalBreaks = prefs[Keys.TOTAL_BREAKS] ?: 0,
                totalMinutes = prefs[Keys.TOTAL_MINUTES] ?: 0,
                streakDays = effectiveStreak,
                colorCalmBest = prefs[Keys.COLOR_CALM_BEST] ?: 0,
                zenStackBest = prefs[Keys.ZEN_STACK_BEST] ?: 0,
                bubblePopBest = prefs[Keys.BUBBLE_POP_BEST] ?: 0,
                memoryPairBestMoves = prefs[Keys.MEMORY_PAIR_BEST_MOVES] ?: 0,
                recentSessions = decodeSessions(prefs[Keys.RECENT_SESSIONS].orEmpty()),
                hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
                soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
                themeMode = themeMode,
            )
        }

    suspend fun recordGameCompletion(
        gameId: MiniGameId,
        score: Int,
        minutesSpent: Int = 1,
    ): Boolean {
        var isNewBest = false
        context.breakDataStore.edit { prefs ->
            val today = todayKey()
            val yesterday = yesterdayKey()
            val lastDay = prefs[Keys.LAST_ACTIVE_DAY].orEmpty()

            val prevToday = if (lastDay == today) (prefs[Keys.BREAKS_TODAY] ?: 0) else 0
            val prevStreak = prefs[Keys.STREAK_DAYS] ?: 0
            val newStreak = when (lastDay) {
                today -> prevStreak.coerceAtLeast(1)
                yesterday -> prevStreak + 1
                else -> 1
            }

            prefs[Keys.LAST_ACTIVE_DAY] = today
            prefs[Keys.BREAKS_TODAY] = prevToday + 1
            prefs[Keys.TOTAL_BREAKS] = (prefs[Keys.TOTAL_BREAKS] ?: 0) + 1
            prefs[Keys.TOTAL_MINUTES] = (prefs[Keys.TOTAL_MINUTES] ?: 0) + minutesSpent.coerceAtLeast(1)
            prefs[Keys.STREAK_DAYS] = newStreak

            val title: String
            val summary: String
            when (gameId) {
                MiniGameId.COLOR_CALM -> {
                    title = "Color Calm"
                    summary = "Score $score"
                    val prev = prefs[Keys.COLOR_CALM_BEST] ?: 0
                    if (score > prev) {
                        prefs[Keys.COLOR_CALM_BEST] = score
                        isNewBest = true
                    }
                }
                MiniGameId.ZEN_STACK -> {
                    title = "Zen Stack"
                    summary = "$score stacked"
                    val prev = prefs[Keys.ZEN_STACK_BEST] ?: 0
                    if (score > prev) {
                        prefs[Keys.ZEN_STACK_BEST] = score
                        isNewBest = true
                    }
                }
                MiniGameId.BUBBLE_POP -> {
                    title = "Bubble Pop"
                    summary = "Score $score"
                    val prev = prefs[Keys.BUBBLE_POP_BEST] ?: 0
                    if (score > prev) {
                        prefs[Keys.BUBBLE_POP_BEST] = score
                        isNewBest = true
                    }
                }
                MiniGameId.MEMORY_PAIR -> {
                    title = "Memory Pair"
                    summary = "$score moves"
                    val prev = prefs[Keys.MEMORY_PAIR_BEST_MOVES] ?: 0
                    if (score > 0 && (prev == 0 || score < prev)) {
                        prefs[Keys.MEMORY_PAIR_BEST_MOVES] = score
                        isNewBest = true
                    }
                }
            }

            val updated = listOf(
                SessionEntry(
                    id = UUID.randomUUID().toString(),
                    title = title,
                    summary = if (isNewBest) "$summary • New best" else summary,
                    timestampMillis = System.currentTimeMillis(),
                    category = gameId.name,
                )
            ) + decodeSessions(prefs[Keys.RECENT_SESSIONS].orEmpty())
            prefs[Keys.RECENT_SESSIONS] = encodeSessions(updated.take(15))
        }
        return isNewBest
    }

    suspend fun recordBreatheCompletion(label: String, minutesSpent: Int = 1) {
        context.breakDataStore.edit { prefs ->
            val today = todayKey()
            val yesterday = yesterdayKey()
            val lastDay = prefs[Keys.LAST_ACTIVE_DAY].orEmpty()

            val prevToday = if (lastDay == today) (prefs[Keys.BREAKS_TODAY] ?: 0) else 0
            val prevStreak = prefs[Keys.STREAK_DAYS] ?: 0
            val newStreak = when (lastDay) {
                today -> prevStreak.coerceAtLeast(1)
                yesterday -> prevStreak + 1
                else -> 1
            }

            prefs[Keys.LAST_ACTIVE_DAY] = today
            prefs[Keys.BREAKS_TODAY] = prevToday + 1
            prefs[Keys.TOTAL_BREAKS] = (prefs[Keys.TOTAL_BREAKS] ?: 0) + 1
            prefs[Keys.TOTAL_MINUTES] = (prefs[Keys.TOTAL_MINUTES] ?: 0) + minutesSpent.coerceAtLeast(1)
            prefs[Keys.STREAK_DAYS] = newStreak

            val updated = listOf(
                SessionEntry(
                    id = UUID.randomUUID().toString(),
                    title = label,
                    summary = "${minutesSpent.coerceAtLeast(1)} min calm pause",
                    timestampMillis = System.currentTimeMillis(),
                    category = "BREATHE",
                )
            ) + decodeSessions(prefs[Keys.RECENT_SESSIONS].orEmpty())
            prefs[Keys.RECENT_SESSIONS] = encodeSessions(updated.take(15))
        }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        context.breakDataStore.edit { it[Keys.HAPTICS_ENABLED] = enabled }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.breakDataStore.edit { it[Keys.SOUND_ENABLED] = enabled }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.breakDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun resetProgress() {
        context.breakDataStore.edit { prefs ->
            val haptics = prefs[Keys.HAPTICS_ENABLED] ?: true
            val sound = prefs[Keys.SOUND_ENABLED] ?: true
            val theme = prefs[Keys.THEME_MODE] ?: ThemeMode.SYSTEM.name
            prefs.clear()
            prefs[Keys.HAPTICS_ENABLED] = haptics
            prefs[Keys.SOUND_ENABLED] = sound
            prefs[Keys.THEME_MODE] = theme
        }
    }

    private fun todayKey(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    private fun yesterdayKey(): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -1)
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
    }

    private fun encodeSessions(list: List<SessionEntry>): String =
        list.joinToString(separator = "\n") { entry ->
            listOf(
                entry.id,
                entry.title.replace("|", " "),
                entry.summary.replace("|", " "),
                entry.timestampMillis.toString(),
                entry.category,
            ).joinToString("|")
        }

    private fun decodeSessions(raw: String): List<SessionEntry> {
        if (raw.isBlank()) return emptyList()
        return raw.lines().mapNotNull { line ->
            val parts = line.split("|")
            if (parts.size < 5) null
            else SessionEntry(
                id = parts[0],
                title = parts[1],
                summary = parts[2],
                timestampMillis = parts[3].toLongOrNull() ?: 0L,
                category = parts[4],
            )
        }
    }
}
