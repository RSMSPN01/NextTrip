package com.example.nexttrip.ui.busdetails

import androidx.compose.runtime.Composable
import com.example.nexttrip.ui.PlaceholderScreen

@Composable
fun BusDetailsScreen(tripId: String, onContinue: () -> Unit) {
    PlaceholderScreen("BusDetails\n$tripId", "Passenger" to onContinue)
}
