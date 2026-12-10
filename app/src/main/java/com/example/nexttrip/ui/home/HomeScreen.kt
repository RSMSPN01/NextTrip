package com.example.nexttrip.ui.home

import androidx.compose.runtime.Composable
import com.example.nexttrip.ui.PlaceholderScreen

@Composable
fun HomeScreen(onSearch: () -> Unit) {
    PlaceholderScreen("Home", "Results" to onSearch)
}
