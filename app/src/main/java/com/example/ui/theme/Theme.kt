package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val BreakPulseLightScheme = lightColorScheme(
    primary = SagePrimary,
    onPrimary = Color.White,
    primaryContainer = SageContainer,
    onPrimaryContainer = OnSageContainer,
    secondary = TerracottaSecondary,
    onSecondary = Color.White,
    secondaryContainer = TerracottaContainer,
    onSecondaryContainer = OnTerracottaContainer,
    tertiary = MistTertiary,
    onTertiary = Color.White,
    tertiaryContainer = MistContainer,
    onTertiaryContainer = OnMistContainer,
    background = WarmCreamBg,
    onBackground = ForestInk,
    surface = WarmSurface,
    onSurface = ForestInk,
    surfaceVariant = WarmSurfaceHigh,
    onSurfaceVariant = ForestInkMuted,
    surfaceContainerLowest = WarmSurface,
    surfaceContainerLow = WarmSurfaceLow,
    surfaceContainer = WarmSurfaceHigh,
    surfaceContainerHigh = WarmSurfaceHighest,
    surfaceContainerHighest = WarmOutlineVariant,
    outline = WarmOutline,
    outlineVariant = WarmOutlineVariant,
    error = ErrorCoral,
    onError = Color.White,
)

private val BreakPulseDarkScheme = darkColorScheme(
    primary = DarkSagePrimary,
    onPrimary = DarkOnSage,
    primaryContainer = DarkSageContainer,
    onPrimaryContainer = DarkOnSageContainer,
    secondary = DarkTerracotta,
    onSecondary = DarkOnTerracotta,
    secondaryContainer = DarkTerracottaContainer,
    onSecondaryContainer = DarkOnTerracottaContainer,
    tertiary = DarkMist,
    onTertiary = DarkOnMist,
    tertiaryContainer = DarkMistContainer,
    onTertiaryContainer = DarkOnMistContainer,
    background = DarkForestBg,
    onBackground = DarkInk,
    surface = DarkForestSurface,
    onSurface = DarkInk,
    surfaceVariant = DarkForestHigh,
    onSurfaceVariant = DarkInkMuted,
    surfaceContainerLowest = DarkForestBg,
    surfaceContainerLow = DarkForestLow,
    surfaceContainer = DarkForestHigh,
    surfaceContainerHigh = DarkForestHighest,
    surfaceContainerHighest = Color(0xFF33423B),
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    error = Color(0xFFF28B82),
    onError = Color(0xFF3E0A0A),
)

@Composable
fun BreakPulseTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) BreakPulseDarkScheme else BreakPulseLightScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = BreakPulseTypography,
        shapes = BreakPulseShapes,
        content = content,
    )
}
