package com.example.nexttrip.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

val NextTripYellow = Color(0xFFF0FA43)
val NextTripDark = Color(0xFF101827)
val NextTripWhite = Color(0xFFFFFFFF)

/** Every colour the UI uses, one set per theme. Read via NextTripTheme.colors. */
@Immutable
data class NextTripColors(
    val isDark: Boolean,
    val bg: Color,
    val surface: Color,
    val surface2: Color,
    val line: Color,
    val text: Color,
    val muted: Color,
    val accent: Color,
    val onAccent: Color,
    val accentText: Color,
    val accentSoft: Color,
    val booked: Color,
)

val DarkNextTripColors = NextTripColors(
    isDark = true,
    bg = Color(0xFF101827),
    surface = Color(0xFF172238),
    surface2 = Color(0xFF1F2D4A),
    line = Color(0x17FFFFFF),
    text = Color(0xFFFFFFFF),
    muted = Color(0xFF9AA5B8),
    accent = NextTripYellow,
    onAccent = NextTripDark,
    accentText = NextTripYellow,
    accentSoft = Color(0x24F0FA43),
    booked = Color(0xFF0B1220),
)

// Softer yellow in light mode so it blends in instead of popping.
val LightNextTripColors = NextTripColors(
    isDark = false,
    bg = Color(0xFFFFFFFF),
    surface = Color(0xFFF6F7EC),
    surface2 = Color(0xFFEAEDE0),
    line = Color(0x1A101827),
    text = Color(0xFF101827),
    muted = Color(0xFF566075),
    accent = Color(0xFFE4EA86),
    onAccent = Color(0xFF101827),
    accentText = Color(0xFF101827),
    accentSoft = Color(0x80E4EA86),
    booked = Color(0xFFE1E3D6),
)
