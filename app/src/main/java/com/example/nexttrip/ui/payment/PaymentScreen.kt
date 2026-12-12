package com.example.nexttrip.ui.payment

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.nexttrip.ui.booking.BookingViewModel
import com.example.nexttrip.ui.booking.TripState

// Summary only; the Pay button arrives in Phase 4.
@Composable
fun PaymentScreen(viewModel: BookingViewModel, onMissingSeats: () -> Unit) {
    val state by viewModel.tripState.collectAsStateWithLifecycle()
    val seats by viewModel.selectedSeats.collectAsStateWithLifecycle()
    val contact by viewModel.contact.collectAsStateWithLifecycle()
    val total by viewModel.total.collectAsStateWithLifecycle()
    val trip = (state as? TripState.Loaded)?.trip

    if (trip == null || seats.isEmpty()) {
        LaunchedEffect(Unit) { onMissingSeats() }
        return
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text("Booking summary", style = MaterialTheme.typography.titleLarge)
        Text("${trip.from} to ${trip.to}")
        Text("Date: ${trip.date}")
        Text("${trip.departureTime} to ${trip.arrivalTime}")
        Text("Seats: ${seats.joinToString()}")
        Text("Passengers", style = MaterialTheme.typography.titleMedium)
        viewModel.passengers().forEach { Text("Seat ${it.seatNumber}: ${it.name}, ${it.age}, ${it.gender.name}") }
        Text("Contact: $contact")
        Text("Total: ₹$total", style = MaterialTheme.typography.titleLarge)
    }
}
