package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val FootballDarkColorScheme = darkColorScheme(
    primary = EmeraldPrimary,
    onPrimary = PitchBlack,
    primaryContainer = EmeraldContainer,
    onPrimaryContainer = OnEmeraldContainer,
    secondary = SageSecondary,
    onSecondary = PitchBlack,
    secondaryContainer = SageContainer,
    onSecondaryContainer = TextPrimary,
    tertiary = TrophyGold,
    onTertiary = PitchBlack,
    tertiaryContainer = TrophyGoldContainer,
    onTertiaryContainer = TrophyGold,
    background = PitchBlack,
    onBackground = TextPrimary,
    surface = PitchSurface,
    onSurface = TextPrimary,
    surfaceVariant = PitchSurfaceVariant,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = PitchBlack,
    surfaceContainerLow = PitchSurface,
    surfaceContainer = PitchSurfaceVariant,
    surfaceContainerHigh = PitchSurfaceHigh,
    surfaceContainerHighest = PitchSurfaceHighest,
    outline = PitchBorder,
    outlineVariant = PitchBorderSubtle,
    error = LossCrimson,
    onError = TextPrimary,
    errorContainer = LossCrimsonContainer,
    onErrorContainer = LossCrimson
)

val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun FootballUniverseTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = FootballDarkColorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
