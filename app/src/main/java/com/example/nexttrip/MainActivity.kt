package com.example.nexttrip

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.nexttrip.navigation.AppNavHost
import com.example.nexttrip.ui.theme.NextTripTheme
import com.example.nexttrip.data.repository.AuthRepository
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject lateinit var authRepository: AuthRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NextTripTheme {
                AppNavHost(startLoggedIn = authRepository.isLoggedIn)
            }
        }
    }
}
