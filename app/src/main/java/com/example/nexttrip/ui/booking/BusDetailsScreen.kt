package com.example.nexttrip.ui.booking

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.nexttrip.ui.StateView
import com.example.nexttrip.ui.components.NtMessageCard
import com.example.nexttrip.ui.model.toUi
import com.example.nexttrip.ui.theme.NextTripTheme
import com.example.nexttrip.ui.screens.SeatSelectScreen as SeatSelectContent

@Composable
fun BusDetailsScreen(tripId: String, viewModel: BookingViewModel, onContinue: () -> Unit, onBack: () -> Unit) {
    LaunchedEffect(tripId) { viewModel.start(tripId) }
    val state by viewModel.tripState.collectAsStateWithLifecycle()
    val selected by viewModel.selectedSeats.collectAsStateWithLifecycle()
    var message by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(Unit) { viewModel.messages.collect { message = it } }

    Box(Modifier.fillMaxSize().background(NextTripTheme.colors.bg)) {
        when (val s = state) {
            TripState.Loading -> StateView()
            is TripState.Error -> StateView(s.message, viewModel::retry)
            is TripState.Loaded -> SeatSelectContent(
                trip = s.trip.toUi(),
                bookedSeats = s.trip.bookedSeats.toSet(),
                selectedSeats = selected.toSet(),
                onToggleSeat = viewModel::toggleSeat,
                onContinue = onContinue,
                onBack = onBack,
            )
        }
        message?.let {
            NtMessageCard(if ("booked by someone else" in it) "Seat unavailable" else "Heads up", it, { message = null })
        }
    }
}
