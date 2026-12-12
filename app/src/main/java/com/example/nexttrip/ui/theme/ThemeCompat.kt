package com.example.nexttrip.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.example.nexttrip.data.repository.ThemeMode

/** LIGHT -> false, DARK -> true, anything else (SYSTEM) -> follow the phone. */
private fun ThemeMode.resolve(systemDark: Boolean): Boolean = when (name.uppercase()) {
    "DARK" -> true
    "LIGHT" -> false
    else -> systemDark
}

val ThemeMode.isDark: Boolean
    @Composable @ReadOnlyComposable get() = resolve(isSystemInDarkTheme())

@JvmName("isDarkFn")
@Composable
@ReadOnlyComposable
fun ThemeMode.isDark(): Boolean = resolve(isSystemInDarkTheme())

@Composable
fun NextTripTheme(themeMode: ThemeMode, content: @Composable () -> Unit) {
    NextTripTheme(darkTheme = themeMode.isDark, content = content)
}