package com.example.nexttrip.ui.ticket

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.nexttrip.data.model.Booking
import com.example.nexttrip.ui.components.QrCode

/** Loading / error / content wrapper used by Confirmation and Ticket. */
@Composable
fun BookingDetailHost(
    viewModel: BookingDetailViewModel,
    title: String,
    footer: @Composable () -> Unit = {},
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    Box(Modifier.fillMaxSize()) {
        when (val s = state) {
            BookingDetailState.Loading -> CircularProgressIndicator(Modifier.align(Alignment.Center))
            BookingDetailState.Error -> Column(
                Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text("Could not load the booking details.")
                Button(onClick = viewModel::load) { Text("Retry") }
                footer()
            }
            is BookingDetailState.Loaded -> Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(title, style = MaterialTheme.typography.headlineMedium)
                BookingDetailsContent(s.booking)
                footer()
            }
        }
    }
}

@Composable
fun BookingDetailsContent(b: Booking) {
    Text("Booking ID: ${b.id}")
    QrCode(b.id)
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text("${b.from} to ${b.to}", style = MaterialTheme.typography.titleMedium)
        Text("${b.busName} (${if (b.busType == "AC") "AC" else "Non-AC"})")
        Text("Date: ${b.date}")
        Text("${b.departureTime} to ${b.arrivalTime}")
        Text("Seats: ${b.seats.joinToString()}")
        Text("Passengers: ${b.passengers.joinToString { it.name }}")
        Text("Status: ${b.status}")
        Text("Amount paid: ₹${b.amount}", style = MaterialTheme.typography.titleMedium)
    }
}
