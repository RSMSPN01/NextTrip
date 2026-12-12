package com.example.nexttrip.ui.results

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
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.nexttrip.data.model.Trip

@Composable
fun ResultsScreen(onSelectBus: (tripId: String) -> Unit, viewModel: SearchViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("${viewModel.from} to ${viewModel.to}", style = MaterialTheme.typography.titleLarge)
        Text(viewModel.date, style = MaterialTheme.typography.bodyMedium)

        when (val s = state) {
            SearchUiState.Loading -> Centered { CircularProgressIndicator() }
            SearchUiState.Empty -> Centered { Text("No buses found") }
            is SearchUiState.Error -> Centered {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(s.message)
                    Button(onClick = viewModel::search) { Text("Retry") }
                }
            }
            is SearchUiState.Success -> {
                ChipRow(BusTypeFilter.entries, s.filter, { it.label }, viewModel::setFilter)
                ChipRow(SortBy.entries, s.sort, { "Sort: ${it.label}" }, viewModel::setSort)
                if (s.trips.isEmpty()) {
                    Centered { Text("No buses match these filters") }
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(s.trips, key = { it.id }) { TripCard(it) { onSelectBus(it.id) } }
                    }
                }
            }
        }
    }
}

@Composable
private fun Centered(content: @Composable () -> Unit) =
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { content() }

@Composable
private fun <T> ChipRow(options: List<T>, selected: T, label: (T) -> String, onSelect: (T) -> Unit) {
    Row(Modifier.padding(vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEach {
            FilterChip(selected = it == selected, onClick = { onSelect(it) }, label = { Text(label(it)) })
        }
    }
}

@Composable
private fun TripCard(trip: Trip, onClick: () -> Unit) {
    Card(Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(trip.busName, style = MaterialTheme.typography.titleMedium)
                Text("₹${trip.price}", style = MaterialTheme.typography.titleMedium)
            }
            Text(if (trip.busType == "AC") "AC" else "Non-AC")
            Text("${trip.departureTime} to ${trip.arrivalTime}")
            Text("${trip.seatsLeft} seats left", style = MaterialTheme.typography.bodySmall)
        }
    }
}
