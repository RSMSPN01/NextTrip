package com.example.nexttrip.ui.ticket

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.nexttrip.ui.StateView
import com.example.nexttrip.ui.model.toUi
import com.example.nexttrip.ui.theme.NextTripTheme
import com.example.nexttrip.ui.screens.TicketScreen as TicketContent

/** Used by both the Confirmation and Ticket routes: both carry a `bookingId`. */
@Composable
fun TicketScreen(onHome: () -> Unit, fromBookings: Boolean = false, viewModel: BookingDetailViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    Box(Modifier.fillMaxSize().background(NextTripTheme.colors.bg)) {
        when (val s = state) {
            BookingDetailState.Loading -> StateView()
            BookingDetailState.Error -> StateView("Could not load the booking details.", viewModel::load)
            is BookingDetailState.Loaded -> if (fromBookings) {
                TicketContent(s.booking.toUi(), onHome, "Your ticket", "Show this QR code when you board.", "Back")
            } else {
                TicketContent(s.booking.toUi(), onHome)
            }
        }
    }
}
