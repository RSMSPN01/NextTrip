package com.example.nexttrip.ui.ticket

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel

@Composable
fun TicketScreen(viewModel: BookingDetailViewModel = hiltViewModel()) {
    BookingDetailHost(viewModel, title = "Your ticket")
}
