package com.example.nexttrip.ui.payment

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import com.example.nexttrip.ui.components.NtMessageCard
import com.example.nexttrip.ui.model.PaymentRow
import com.example.nexttrip.ui.model.dateLabel
import com.example.nexttrip.ui.model.toUi
import com.example.nexttrip.ui.theme.NextTripTheme
import com.example.nexttrip.ui.screens.PaymentScreen as PaymentContent
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.nexttrip.data.repository.BookingDraft
import com.example.nexttrip.ui.booking.BookingViewModel
import com.example.nexttrip.ui.booking.TripState
import com.example.nexttrip.util.arrivalLabel

@Composable
fun PaymentScreen(
    viewModel: BookingViewModel,
    onBack: () -> Unit,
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
    // Title and text of the card to show, or null.
    var message by remember { mutableStateOf<Pair<String, String>?>(null) }
    // Stored as text so the dialog survives rotation.
    var takenText by rememberSaveable { mutableStateOf<String?>(null) }
    val takenSeats = takenText?.split(",")?.map(String::toInt)
    // Leaving mid-booking would cancel the write and lose its result, inviting a double booking.
    BackHandler(enabled = pay.busy) {}
    LaunchedEffect(pay.bookingFailed) {
        if (pay.bookingFailed) message = "Heads up" to "Could not complete your booking. Tap Pay to retry, you won't be charged again."
    }

    LaunchedEffect(Unit) {
        paymentViewModel.events.collect { e ->
            when (e) {
                is PaymentEvent.Message -> message = (if (e.text.startsWith("Payment failed")) "Payment failed" else "Heads up") to e.text
                is PaymentEvent.Confirmed -> onConfirmed(e.booking.id)
                is PaymentEvent.SeatsTaken -> takenText = e.seats.joinToString(",")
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

    Box(Modifier.fillMaxSize()) {
        if (trip != null) {
            PaymentContent(
                trip = trip.toUi(),
                rows = listOf(
                    PaymentRow("Date", dateLabel(trip.date)),
                    PaymentRow("Time", "${trip.departureTime} → ${arrivalLabel(trip.departureTime, trip.arrivalTime)}"),
                    PaymentRow("Seats", seats.joinToString(", ")),
                    PaymentRow("Passengers", viewModel.passengers().joinToString { it.name }),
                ),
                seatCount = seats.size,
                total = total,
                simulateFailure = pay.simulateFailure,
                paying = pay.busy,
                onSimulateFailure = paymentViewModel::setSimulateFailure,
                onPay = {
                    draft ?: return@PaymentContent
                    if (pay.bookingFailed) paymentViewModel.retryBooking(draft) else paymentViewModel.pay(draft)
                },
                onBack = { if (!pay.busy) onBack() },
            )
        } else {
            Box(Modifier.fillMaxSize().background(NextTripTheme.colors.bg))
        }
    }

    if (pay.processing) {
        val c = NextTripTheme.colors
        AlertDialog(
            onDismissRequest = {},
            title = { Text("Processing payment") },
            text = { Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                CircularProgressIndicator(color = c.accentText); Text("Please wait…")
            } },
            confirmButton = {
                TextButton(onClick = paymentViewModel::cancelPayment, colors = ButtonDefaults.textButtonColors(contentColor = c.text)) { Text("Cancel") }
            },
        )
    }

    message?.let { (title, text) -> NtMessageCard(title, text, { message = null }) }

    takenSeats?.let { taken ->
        NtMessageCard("Seat unavailable", "Some seats were just booked by someone else", {
            viewModel.removeSeats(taken)
            takenText = null
            onSeatsUnavailable()
        })
    }
}
