package com.example.nexttrip.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf

val LocalNextTripColors = staticCompositionLocalOf { DarkNextTripColors }

object NextTripTheme {
    val colors: NextTripColors
        @Composable @ReadOnlyComposable get() = LocalNextTripColors.current
}

@Composable
fun NextTripTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val c = if (darkTheme) DarkNextTripColors else LightNextTripColors
    val scheme = if (darkTheme) {
        darkColorScheme(
            primary = c.accent, onPrimary = c.onAccent, background = c.bg, onBackground = c.text,
            surface = c.surface, onSurface = c.text, surfaceVariant = c.surface2,
            onSurfaceVariant = c.muted, outline = c.line,
        )
    } else {
        lightColorScheme(
            primary = c.accent, onPrimary = c.onAccent, background = c.bg, onBackground = c.text,
            surface = c.surface, onSurface = c.text, surfaceVariant = c.surface2,
            onSurfaceVariant = c.muted, outline = c.line,
        )
    }
    CompositionLocalProvider(LocalNextTripColors provides c) {
        MaterialTheme(colorScheme = scheme, typography = Typography, content = content)
    }
}
