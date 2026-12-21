package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val AetherguildColorScheme = darkColorScheme(
    primary = GuildGold,
    onPrimary = ObsidianBg,
    primaryContainer = GuildGoldDark,
    onPrimaryContainer = GuildGold,
    secondary = AetherCyan,
    onSecondary = ObsidianBg,
    secondaryContainer = AetherCyanDark,
    onSecondaryContainer = AetherCyan,
    tertiary = AmethystArcane,
    onTertiary = ObsidianBg,
    background = ObsidianBg,
    onBackground = ParchmentText,
    surface = ObsidianSurface,
    onSurface = ParchmentText,
    surfaceVariant = ObsidianSurfaceHigh,
    onSurfaceVariant = SlateMutedText,
    outline = ObsidianOutline,
    error = EmberCoral,
    onError = ObsidianBg,
    errorContainer = EmberCoralDark,
    onErrorContainer = EmberCoral
)

private val AetherguildShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun AetherguildTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = AetherguildColorScheme,
        typography = AetherguildTypography,
        shapes = AetherguildShapes,
        content = content
    )
}
