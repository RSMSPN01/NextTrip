package com.example.nexttrip.ui.confirmation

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
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.nexttrip.data.model.Booking
import com.example.nexttrip.ui.components.QrCode

@Composable
fun ConfirmationScreen(onDone: () -> Unit, viewModel: ConfirmationViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    Box(Modifier.fillMaxSize()) {
        when (val s = state) {
            ConfirmationState.Loading -> CircularProgressIndicator(Modifier.align(Alignment.Center))
            ConfirmationState.Error -> Column(
                Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text("Your booking is confirmed, but we could not load the details.")
                Button(onClick = viewModel::load) { Text("Retry") }
                Button(onClick = onDone) { Text("Go to Home") }
            }
            is ConfirmationState.Loaded -> Details(s.booking, onDone)
        }
    }
}

@Composable
private fun Details(b: Booking, onDone: () -> Unit) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text("Booking confirmed", style = MaterialTheme.typography.headlineMedium)
        Text("Booking ID: ${b.id}")
        QrCode(b.id)
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("${b.from} to ${b.to}", style = MaterialTheme.typography.titleMedium)
            Text("${b.busName} (${if (b.busType == "AC") "AC" else "Non-AC"})")
            Text("Date: ${b.date}")
            Text("${b.departureTime} to ${b.arrivalTime}")
            Text("Seats: ${b.seats.joinToString()}")
            Text("Passengers: ${b.passengers.joinToString { it.name }}")
            Text("Amount paid: ₹${b.amount}", style = MaterialTheme.typography.titleMedium)
        }
        Button(onClick = onDone, modifier = Modifier.fillMaxWidth()) { Text("Go to Home") }
    }
}
