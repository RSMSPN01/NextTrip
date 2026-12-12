package com.example.nexttrip

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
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
        enableEdgeToEdge()
        // Read once up front so a stored Dark/Light choice does not flash the wrong theme on launch.
        val initialTheme = runBlocking { settings.themeMode.first() }
        setContent {
            val themeMode by settings.themeMode.collectAsState(initialTheme)
            NextTripTheme(themeMode) {
                AppNavHost(startLoggedIn = authRepository.isLoggedIn)
            }
        }
    }
}
