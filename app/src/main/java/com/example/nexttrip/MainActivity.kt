package com.example.nexttrip

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import android.graphics.Color
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.DisposableEffect
import com.example.nexttrip.ui.theme.isDark
import com.example.nexttrip.navigation.AppNavHost
import com.example.nexttrip.ui.theme.NextTripTheme
import com.example.nexttrip.data.repository.AuthRepository
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.example.nexttrip.data.repository.SettingsRepository
import com.example.nexttrip.data.repository.ThemeMode
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject lateinit var authRepository: AuthRepository
    @Inject lateinit var settings: SettingsRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Read once up front so a stored Dark/Light choice does not flash the wrong theme on launch.
        val initialTheme = runBlocking { settings.themeMode.first() }
        setContent {
            val themeMode by settings.themeMode.collectAsState(initialTheme)
            val dark = themeMode.isDark()
            // Re-applied when the app theme changes, so system bar icons contrast with the app, not the OS.
            DisposableEffect(dark) {
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { dark },
                    navigationBarStyle = SystemBarStyle.auto(
                        Color.argb(0xe6, 0xFF, 0xFF, 0xFF), Color.argb(0x80, 0x1b, 0x1b, 0x16),
                    ) { dark },
                )
                onDispose {}
            }
            NextTripTheme(themeMode) {
                AppNavHost(startLoggedIn = authRepository.isLoggedIn)
            }
        }
    }
}
