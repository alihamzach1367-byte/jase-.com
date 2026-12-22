package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val JaseDarkColorScheme = darkColorScheme(
    primary = TikTokCyan,
    onPrimary = ObsidianBg,
    primaryContainer = SurfaceCardElevated,
    onPrimaryContainer = TikTokCyan,
    secondary = TikTokMagenta,
    onSecondary = Color.White,
    secondaryContainer = SurfaceCard,
    onSecondaryContainer = TikTokMagenta,
    tertiary = NeonPurple,
    onTertiary = Color.White,
    background = ObsidianBg,
    onBackground = TextPrimary,
    surface = SurfaceDark,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceCard,
    onSurfaceVariant = TextSecondary,
    outline = SurfaceBorder,
    outlineVariant = SurfaceCardElevated
)

private val JaseLightColorScheme = darkColorScheme(
    // We prioritize the modern dark creator studio look for Jase by default
    primary = TikTokCyan,
    onPrimary = ObsidianBg,
    primaryContainer = SurfaceCardElevated,
    onPrimaryContainer = TikTokCyan,
    secondary = TikTokMagenta,
    onSecondary = Color.White,
    secondaryContainer = SurfaceCard,
    onSecondaryContainer = TikTokMagenta,
    tertiary = NeonPurple,
    onTertiary = Color.White,
    background = ObsidianBg,
    onBackground = TextPrimary,
    surface = SurfaceDark,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceCard,
    onSurfaceVariant = TextSecondary,
    outline = SurfaceBorder,
    outlineVariant = SurfaceCardElevated
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Use our handcrafted Jase TikTok creator palette for high visual distinction
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = JaseDarkColorScheme,
        typography = Typography,
        content = content
    )
}
