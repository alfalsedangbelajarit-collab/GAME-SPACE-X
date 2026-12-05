package com.fall.gamespacex.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val GameSpaceDarkScheme = darkColorScheme(
    primary = NeonOrange,
    onPrimary = ObsidianBlack,
    secondary = GoldYellow,
    onSecondary = ObsidianBlack,
    tertiary = NeonRed,
    onTertiary = TextPrimary,
    background = ObsidianBlack,
    onBackground = TextPrimary,
    surface = ObsidianSurface,
    onSurface = TextPrimary,
    surfaceVariant = ObsidianElevated,
    onSurfaceVariant = TextSecondary,
    outline = ObsidianBorder
)

@Composable
fun GameSpaceXTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = GameSpaceDarkScheme,
        typography = GameSpaceTypography,
        content = content
    )
}
