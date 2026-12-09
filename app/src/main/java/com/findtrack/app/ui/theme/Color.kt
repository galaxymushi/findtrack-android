package com.findtrack.app.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * Brand accents that do not change between light and dark mode. They carry the
 * approved green identity and stay readable on both page backgrounds, so they
 * are plain constants and can also be used outside composition (draw scopes,
 * Canvas code, pure helper functions).
 */
val GreenPrimary = Color(0xFF1E7A46)        // buttons, active nav, accents
val GreenPrimaryDark = Color(0xFF15603A)    // pressed state
val UserBlue = Color(0xFF2F7DF6)
val DangerRed = Color(0xFFC0392B)
val SignalMedium = Color(0xFFD9922E)
val SignalWeak = Color(0xFFC05A3A)

// Map palette (stylized offline vector map matching the design's cartography).
// The map keeps its own cartography colors in both modes, like a paper map.
val MapLand = Color(0xFFEFF3F0)
val MapWater = Color(0xFFCBE2F1)
val MapPark = Color(0xFFD9EBD3)
val MapRoad = Color(0xFFFFFFFF)
val MapRoadCasing = Color(0xFFE3E9E4)
val MapLabel = Color(0xFF8CA096)

/**
 * All surfaces, text and soft fills that must flip with the theme. Screens read
 * them through the short property names below, so a screen never has to know
 * which mode is active.
 */
data class FtPalette(
    val pageBg: Color,
    val card: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color,
    val chipBg: Color,
    val divider: Color,
    val farBadgeBg: Color,
    val farBadgeText: Color,
    val greenSoftBg: Color,
    val greenBadgeBg: Color,
    val greenInfoBg: Color,
    val greenTextAccent: Color,
    val radarRing: Color,
    val radarFill: Color
)

/** The approved light identity. */
val LightPalette = FtPalette(
    pageBg = Color(0xFFF4F7F5),
    card = Color(0xFFFFFFFF),
    textPrimary = Color(0xFF16241D),
    textSecondary = Color(0xFF77877F),
    textTertiary = Color(0xFF9AA8A1),
    chipBg = Color(0xFFEDF1EF),
    divider = Color(0xFFEFF2F0),
    farBadgeBg = Color(0xFFEDF1F1),
    farBadgeText = Color(0xFF67766F),
    greenSoftBg = Color(0xFFE9F5EC),
    greenBadgeBg = Color(0xFFDDF1E3),
    greenInfoBg = Color(0xFFE7F4EB),
    greenTextAccent = Color(0xFF1B6E43),
    radarRing = Color(0xFFCBE8D3),
    radarFill = Color(0xFFE4F4E9)
)

/**
 * Dark identity: deep green-tinted surfaces with the same green accent, so the
 * app keeps its character at night and users keep dark-friendly battery use.
 */
val DarkPalette = FtPalette(
    pageBg = Color(0xFF0E1512),
    card = Color(0xFF17201B),
    textPrimary = Color(0xFFE9F1EC),
    textSecondary = Color(0xFFA2B3A9),
    textTertiary = Color(0xFF7D8E85),
    chipBg = Color(0xFF232E28),
    divider = Color(0xFF26332C),
    farBadgeBg = Color(0xFF232E28),
    farBadgeText = Color(0xFFAAB9B0),
    greenSoftBg = Color(0xFF1B2A22),
    greenBadgeBg = Color(0xFF1E3527),
    greenInfoBg = Color(0xFF17261E),
    greenTextAccent = Color(0xFF7FD7A3),
    radarRing = Color(0xFF24402F),
    radarFill = Color(0xFF16261D)
)

val LocalFtPalette = staticCompositionLocalOf { LightPalette }

// --------------------------------------------------------------- page colors

val PageBg: Color @Composable @ReadOnlyComposable get() = LocalFtPalette.current.pageBg

val CardWhite: Color @Composable @ReadOnlyComposable get() = LocalFtPalette.current.card

// ------------------------------------------------------------------- text

val TextPrimary: Color @Composable @ReadOnlyComposable get() = LocalFtPalette.current.textPrimary

val TextSecondary: Color @Composable @ReadOnlyComposable get() = LocalFtPalette.current.textSecondary

val TextTertiary: Color @Composable @ReadOnlyComposable get() = LocalFtPalette.current.textTertiary

// ---------------------------------------------------------------- soft fills

val ChipDefaultBg: Color @Composable @ReadOnlyComposable get() = LocalFtPalette.current.chipBg

val DividerColor: Color @Composable @ReadOnlyComposable get() = LocalFtPalette.current.divider

val FarBadgeBg: Color @Composable @ReadOnlyComposable get() = LocalFtPalette.current.farBadgeBg

val FarBadgeText: Color @Composable @ReadOnlyComposable get() = LocalFtPalette.current.farBadgeText

val GreenSoftBg: Color @Composable @ReadOnlyComposable get() = LocalFtPalette.current.greenSoftBg

val GreenBadgeBg: Color @Composable @ReadOnlyComposable get() = LocalFtPalette.current.greenBadgeBg

val GreenInfoBg: Color @Composable @ReadOnlyComposable get() = LocalFtPalette.current.greenInfoBg

val GreenTextAccent: Color @Composable @ReadOnlyComposable get() = LocalFtPalette.current.greenTextAccent

val GreenRadarRing: Color @Composable @ReadOnlyComposable get() = LocalFtPalette.current.radarRing

val GreenRadarFill: Color @Composable @ReadOnlyComposable get() = LocalFtPalette.current.radarFill
