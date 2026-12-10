package com.example.nexttrip.ui.login

import androidx.compose.runtime.Composable
import com.example.nexttrip.ui.PlaceholderScreen

@Composable
fun LoginScreen(onLogin: () -> Unit) {
    PlaceholderScreen("Login", "Home" to onLogin)
}
