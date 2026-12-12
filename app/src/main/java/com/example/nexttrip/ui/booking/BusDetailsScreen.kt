package com.example.nexttrip.ui.booking

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.nexttrip.data.model.Trip

private const val SEATS_PER_ROW = 4

@Composable
fun BusDetailsScreen(tripId: String, viewModel: BookingViewModel, onContinue: () -> Unit) {
    LaunchedEffect(tripId) { viewModel.start(tripId) }
    val state by viewModel.tripState.collectAsStateWithLifecycle()
    val selected by viewModel.selectedSeats.collectAsStateWithLifecycle()
    val total by viewModel.total.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    LaunchedEffect(Unit) { viewModel.messages.collect { snackbar.showSnackbar(it) } }

    // Outer Scaffold already applies system insets.
    Scaffold(
        contentWindowInsets = WindowInsets(0),
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = {
            if (state is TripState.Loaded) {
                Surface(tonalElevation = 3.dp) {
                    Row(
                        Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(if (selected.isEmpty()) "No seats selected" else "Seats: ${selected.joinToString()}")
                            if (selected.isNotEmpty()) Text("₹$total", style = MaterialTheme.typography.titleMedium)
                        }
                        Button(onClick = onContinue, enabled = selected.isNotEmpty()) { Text("Continue") }
                    }
                }
            }
        },
    ) { padding ->
        Box(Modifier.padding(padding).fillMaxSize()) {
            when (val s = state) {
                TripState.Loading -> CircularProgressIndicator(Modifier.align(Alignment.Center))
                is TripState.Error -> Column(
                    Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(s.message)
                    Button(onClick = viewModel::retry) { Text("Retry") }
                }
                is TripState.Loaded -> TripContent(s.trip, selected, viewModel::toggleSeat)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TripContent(trip: Trip, selected: List<Int>, onToggle: (Int) -> Unit) {
    val rows = (1..trip.totalSeats).chunked(SEATS_PER_ROW)
    LazyColumn(
        Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.padding(top = 16.dp)) {
                Text(trip.busName, style = MaterialTheme.typography.headlineSmall)
                Text(if (trip.busType == "AC") "AC" else "Non-AC")
                Text("${trip.from} to ${trip.to}, ${trip.date}")
                Text("${trip.departureTime} to ${trip.arrivalTime}")
                Text("₹${trip.price} per seat", style = MaterialTheme.typography.titleMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    trip.amenities.forEach { AssistChip(onClick = {}, label = { Text(it) }) }
                }
            }
        }
        item { Legend() }
        items(rows, key = { it.first() }) { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                row.forEachIndexed { col, seat ->
                    if (col == SEATS_PER_ROW / 2) Spacer(Modifier.width(32.dp))
                    Seat(seat, booked = seat in trip.bookedSeats, selected = seat in selected) { onToggle(seat) }
                }
            }
        }
        item { Spacer(Modifier.size(8.dp)) }
    }
}

@Composable
private fun Seat(number: Int, booked: Boolean, selected: Boolean, onClick: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val bg = when {
        booked -> scheme.outlineVariant
        selected -> scheme.primary
        else -> Color.Transparent
    }
    val label = when {
        booked -> "Seat $number, booked"
        selected -> "Seat $number, selected"
        else -> "Seat $number, available"
    }
    Box(
        Modifier
            .padding(4.dp)
            .size(48.dp)
            .border(BorderStroke(1.dp, if (booked) scheme.outlineVariant else scheme.primary), RoundedCornerShape(8.dp))
            .then(Modifier.semantics { contentDescription = label })
            .let { if (booked) it else it.clickable(onClick = onClick) },
        contentAlignment = Alignment.Center,
    ) {
        Surface(Modifier.fillMaxSize(), color = bg, shape = RoundedCornerShape(8.dp)) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    "$number",
                    color = if (selected) scheme.onPrimary else if (booked) scheme.onSurfaceVariant else scheme.onSurface,
                )
            }
        }
    }
}

@Composable
private fun Legend() {
    val scheme = MaterialTheme.colorScheme
    Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
        LegendItem(Color.Transparent, scheme.primary, "Available")
        LegendItem(scheme.primary, scheme.primary, "Selected")
        LegendItem(scheme.outlineVariant, scheme.outlineVariant, "Booked")
    }
}

@Composable
private fun LegendItem(fill: Color, border: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(Modifier.size(16.dp).border(1.dp, border, RoundedCornerShape(4.dp)).then(Modifier), contentAlignment = Alignment.Center) {
            Surface(Modifier.fillMaxSize(), color = fill, shape = RoundedCornerShape(4.dp)) {}
        }
        Text(label, style = MaterialTheme.typography.bodySmall)
    }
}
