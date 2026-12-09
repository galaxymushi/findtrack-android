package com.findtrack.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color

private val FindTrackLightScheme = lightColorScheme(
    primary = GreenPrimary,
    onPrimary = Color.White,
    primaryContainer = LightPalette.greenBadgeBg,
    onPrimaryContainer = LightPalette.greenTextAccent,
    secondary = LightPalette.greenTextAccent,
    onSecondary = Color.White,
    secondaryContainer = LightPalette.greenSoftBg,
    onSecondaryContainer = LightPalette.greenTextAccent,
    tertiary = UserBlue,
    background = LightPalette.pageBg,
    onBackground = LightPalette.textPrimary,
    surface = LightPalette.card,
    onSurface = LightPalette.textPrimary,
    surfaceVariant = LightPalette.chipBg,
    onSurfaceVariant = LightPalette.textSecondary,
    outline = LightPalette.divider,
    outlineVariant = LightPalette.divider,
    error = DangerRed,
    onError = Color.White
)

private val FindTrackDarkScheme = darkColorScheme(
    primary = Color(0xFF3FB87C),
    onPrimary = Color(0xFF07200F),
    primaryContainer = DarkPalette.greenBadgeBg,
    onPrimaryContainer = DarkPalette.greenTextAccent,
    secondary = DarkPalette.greenTextAccent,
    onSecondary = Color(0xFF07200F),
    secondaryContainer = DarkPalette.greenSoftBg,
    onSecondaryContainer = DarkPalette.greenTextAccent,
    tertiary = Color(0xFF7FB2FF),
    background = DarkPalette.pageBg,
    onBackground = DarkPalette.textPrimary,
    surface = DarkPalette.card,
    onSurface = DarkPalette.textPrimary,
    surfaceVariant = DarkPalette.chipBg,
    onSurfaceVariant = DarkPalette.textSecondary,
    outline = DarkPalette.divider,
    outlineVariant = DarkPalette.divider,
    error = Color(0xFFFF8A7A),
    onError = Color(0xFF2B0703)
)

/**
 * The approved green/white identity in light mode, with a matching deep-green
 * dark identity. [mode] comes from Settings (System, Light or Dark) so users
 * can pick and keep a mode even when the phone switches automatically.
 */
@Composable
fun FindTrackTheme(
    mode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val dark = when (mode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val palette = if (dark) DarkPalette else LightPalette
    CompositionLocalProvider(LocalFtPalette provides palette) {
        MaterialTheme(
            colorScheme = if (dark) FindTrackDarkScheme else FindTrackLightScheme,
            typography = FindTrackTypography,
            content = content
        )
    }
}
