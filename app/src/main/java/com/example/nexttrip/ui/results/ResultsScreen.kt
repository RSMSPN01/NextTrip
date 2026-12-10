package com.example.nexttrip.ui.results

import androidx.compose.runtime.Composable
import com.example.nexttrip.ui.PlaceholderScreen

@Composable
fun ResultsScreen(from: String, to: String, date: String, onSelectBus: () -> Unit) {
    PlaceholderScreen("Results\n$from to $to, $date", "BusDetails" to onSelectBus)
}
