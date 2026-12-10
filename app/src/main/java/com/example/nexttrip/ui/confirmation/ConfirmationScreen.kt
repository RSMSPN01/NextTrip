package com.example.nexttrip.ui.confirmation

import androidx.compose.runtime.Composable
import com.example.nexttrip.ui.PlaceholderScreen

@Composable
fun ConfirmationScreen(onDone: () -> Unit) {
    PlaceholderScreen("Confirmation", "MyBookings" to onDone)
}
