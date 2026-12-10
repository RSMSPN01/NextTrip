package com.example.nexttrip.ui.passenger

import androidx.compose.runtime.Composable
import com.example.nexttrip.ui.PlaceholderScreen

@Composable
fun PassengerScreen(onContinue: () -> Unit) {
    PlaceholderScreen("Passenger", "Payment" to onContinue)
}
