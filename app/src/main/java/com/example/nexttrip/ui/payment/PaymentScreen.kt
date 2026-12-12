package com.example.nexttrip.ui.payment

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.nexttrip.data.repository.BookingDraft
import com.example.nexttrip.ui.booking.BookingViewModel
import com.example.nexttrip.ui.booking.TripState

@Composable
fun PaymentScreen(
    viewModel: BookingViewModel,
    onConfirmed: (bookingId: String) -> Unit,
    onSeatsUnavailable: () -> Unit,
    onMissingSeats: () -> Unit,
    paymentViewModel: PaymentViewModel = hiltViewModel(),
) {
    val tripState by viewModel.tripState.collectAsStateWithLifecycle()
    val seats by viewModel.selectedSeats.collectAsStateWithLifecycle()
    val contact by viewModel.contact.collectAsStateWithLifecycle()
    val total by viewModel.total.collectAsStateWithLifecycle()
    val pay by paymentViewModel.state.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    var takenSeats by remember { mutableStateOf<List<Int>?>(null) }

    LaunchedEffect(Unit) {
        paymentViewModel.events.collect { e ->
            when (e) {
                is PaymentEvent.Message -> snackbar.showSnackbar(e.text)
                is PaymentEvent.Confirmed -> onConfirmed(e.booking.id)
                is PaymentEvent.SeatsTaken -> takenSeats = e.seats
            }
        }
    }

    val trip = (tripState as? TripState.Loaded)?.trip
    if (trip == null || seats.isEmpty()) {
        // Seats are also cleared by the seats-taken dialog; its own OK handler navigates.
        if (takenSeats == null) LaunchedEffect(Unit) { onMissingSeats() }
        if (takenSeats == null) return
    }
    val draft = trip?.let { BookingDraft(it, seats, viewModel.passengers(), contact, total) }

    Scaffold(contentWindowInsets = WindowInsets(0), snackbarHost = { SnackbarHost(snackbar) }) { padding ->
        Column(
            Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text("Booking summary", style = MaterialTheme.typography.titleLarge)
            if (trip != null) {
                Text("${trip.from} to ${trip.to}")
                Text("Date: ${trip.date}")
                Text("${trip.departureTime} to ${trip.arrivalTime}")
            }
            Text("Seats: ${seats.joinToString()}")
            Text("Passengers", style = MaterialTheme.typography.titleMedium)
            viewModel.passengers().forEach { Text("Seat ${it.seatNumber}: ${it.name}, ${it.age}, ${it.gender.name}") }
            Text("Contact: $contact")
            Text("Total: ₹$total", style = MaterialTheme.typography.titleLarge)

            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("Demo: simulate payment failure", Modifier.weight(1f))
                Switch(pay.simulateFailure, paymentViewModel::setSimulateFailure, enabled = !pay.busy)
            }
            if (pay.bookingFailed) {
                Text("Could not complete your booking. You won't be charged again.", color = MaterialTheme.colorScheme.error)
            }
            Button(
                onClick = {
                    draft ?: return@Button
                    if (pay.bookingFailed) paymentViewModel.retryBooking(draft) else paymentViewModel.pay(draft)
                },
                enabled = !pay.busy && draft != null,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    when {
                        pay.booking -> "Booking…"
                        pay.bookingFailed -> "Retry"
                        else -> "Pay ₹$total"
                    },
                )
            }
        }
    }

    if (pay.processing) {
        AlertDialog(
            onDismissRequest = {},
            title = { Text("Processing payment") },
            text = { Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                CircularProgressIndicator(); Text("Please wait…")
            } },
            confirmButton = { TextButton(onClick = paymentViewModel::cancelPayment) { Text("Cancel") } },
        )
    }

    takenSeats?.let { taken ->
        AlertDialog(
            onDismissRequest = {},
            title = { Text("Seats unavailable") },
            text = { Text("Some seats were just booked by someone else") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.removeSeats(taken)
                    takenSeats = null
                    onSeatsUnavailable()
                }) { Text("OK") }
            },
        )
    }
}
