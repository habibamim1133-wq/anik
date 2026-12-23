package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val VTaperDarkColorScheme = darkColorScheme(
    primary = EmberOrange,
    onPrimary = Color(0xFF1A0A02),
    primaryContainer = EmberOrangeDark,
    onPrimaryContainer = TextIvory,
    secondary = HunterGold,
    onSecondary = Color(0xFF1A1200),
    secondaryContainer = HunterGoldDeep,
    onSecondaryContainer = TextIvory,
    tertiary = StatusCyan,
    onTertiary = Color(0xFF001A26),
    background = ObsidianBg,
    onBackground = TextIvory,
    surface = ObsidianSurface,
    onSurface = TextIvory,
    surfaceVariant = ObsidianCard,
    onSurfaceVariant = TextSteel,
    surfaceContainerLowest = ObsidianBg,
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = ObsidianCard,
    surfaceContainerHigh = ObsidianElevated,
    surfaceContainerHighest = Color(0xFF283042),
    outline = ObsidianBorder,
    outlineVariant = Color(0xFF1F2533),
    error = StatusCrimson,
    onError = Color.White,
)

private val VTaperShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun VTaperTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = VTaperDarkColorScheme,
        typography = VTaperTypography,
        shapes = VTaperShapes,
        content = content
    )
}
