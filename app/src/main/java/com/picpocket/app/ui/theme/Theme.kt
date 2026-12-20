package com.picpocket.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val PicPocketDarkColorScheme = darkColorScheme(
    primary = ElectricLime,
    onPrimary = Obsidian,
    primaryContainer = ElectricLimeDim,
    onPrimaryContainer = AmberGlow,
    secondary = HotCoral,
    onSecondary = Obsidian,
    secondaryContainer = HotCoralDim,
    onSecondaryContainer = ColorTokens.CoralBright,
    tertiary = CyanPrism,
    onTertiary = Obsidian,
    tertiaryContainer = CyanPrismDim,
    onTertiaryContainer = CyanPrism,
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
    error = HotCoral,
    onError = Obsidian,
    errorContainer = HotCoralDim,
    onErrorContainer = ColorTokens.CoralBright
)

private object ColorTokens {
    val CoralBright = androidx.compose.ui.graphics.Color(0xFFFF9C84)
}

val PicPocketShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun PicPocketTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = PicPocketDarkColorScheme,
        typography = PicPocketTypography,
        shapes = PicPocketShapes,
        content = content
    )
}
