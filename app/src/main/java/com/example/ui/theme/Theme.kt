package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val OptiqDarkColorScheme = darkColorScheme(
    primary = AmberLock,
    onPrimary = Obsidian,
    primaryContainer = AmberContainer,
    onPrimaryContainer = AmberGlow,
    secondary = EmeraldReady,
    onSecondary = Obsidian,
    secondaryContainer = EmeraldContainer,
    onSecondaryContainer = EmeraldReady,
    tertiary = SkyInfo,
    onTertiary = Obsidian,
    background = Obsidian,
    onBackground = AlabasterInk,
    surface = StudioSlate,
    onSurface = AlabasterInk,
    surfaceVariant = GraphiteCard,
    onSurfaceVariant = MutedSteel,
    surfaceContainerLowest = Obsidian,
    surfaceContainerLow = StudioSlate,
    surfaceContainer = GraphiteCard,
    surfaceContainerHigh = ElevatedControl,
    surfaceContainerHighest = SubtleHairline,
    outline = SubtleHairline,
    outlineVariant = ElevatedControl,
    error = CoralAlert,
    onError = Obsidian,
    errorContainer = CoralContainer,
    onErrorContainer = CoralAlert
)

val OptiqShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun OptiqTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = OptiqDarkColorScheme,
        typography = OptiqTypography,
        shapes = OptiqShapes,
        content = content
    )
}
