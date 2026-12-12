package com.example.nexttrip.ui.mybookings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.nexttrip.data.model.Booking

@Composable
fun MyBookingsScreen(onOpenTicket: (bookingId: String) -> Unit, viewModel: MyBookingsViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    // Runs on every entry to the tab, so a new booking shows up.
    LaunchedEffect(Unit) { viewModel.load() }

    Box(Modifier.fillMaxSize()) {
        when (val s = state) {
            MyBookingsState.Loading -> CircularProgressIndicator(Modifier.align(Alignment.Center))
            MyBookingsState.Empty -> Text("No bookings yet", Modifier.align(Alignment.Center))
            MyBookingsState.Error -> Column(
                Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text("Could not load your bookings.")
                Button(onClick = viewModel::load) { Text("Retry") }
            }
            is MyBookingsState.Loaded -> LazyColumn(
                Modifier.fillMaxSize().padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item { Text("My bookings", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(top = 16.dp)) }
                items(s.bookings, key = { it.id }) { BookingCard(it) { onOpenTicket(it.id) } }
                item { Box(Modifier.padding(4.dp)) }
            }
        }
    }
}

@Composable
private fun BookingCard(b: Booking, onClick: () -> Unit) {
    Card(Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("${b.from} to ${b.to}", style = MaterialTheme.typography.titleMedium)
                Text("₹${b.amount}", style = MaterialTheme.typography.titleMedium)
            }
            Text("${b.date}, ${b.departureTime}")
            Text("Seats: ${b.seats.joinToString()}")
            Text(b.status, style = MaterialTheme.typography.bodySmall)
        }
    }
}
