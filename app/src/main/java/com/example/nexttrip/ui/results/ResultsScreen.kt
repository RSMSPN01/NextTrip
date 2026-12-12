package com.example.nexttrip.ui.results

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.nexttrip.ui.StateView
import com.example.nexttrip.ui.model.dateLabel
import com.example.nexttrip.ui.model.toUi
import com.example.nexttrip.ui.screens.BusFilter
import com.example.nexttrip.ui.screens.TripSort
import com.example.nexttrip.ui.theme.NextTripTheme
import com.example.nexttrip.ui.screens.ResultsScreen as ResultsContent

@Composable
fun ResultsScreen(onSelectBus: (tripId: String) -> Unit, onBack: () -> Unit, viewModel: SearchViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val success = state as? SearchUiState.Success

    Box(Modifier.fillMaxSize().background(NextTripTheme.colors.bg)) {
        ResultsContent(
            from = viewModel.from,
            to = viewModel.to,
            dateLabel = dateLabel(viewModel.date),
            trips = success?.trips?.map { it.toUi() }.orEmpty(),
            // The ViewModel's enums have the same names as the UI ones.
            filter = BusFilter.valueOf((success?.filter ?: BusTypeFilter.All).name),
            sort = TripSort.valueOf((success?.sort ?: SortBy.Departure).name),
            onFilter = { viewModel.setFilter(BusTypeFilter.valueOf(it.name)) },
            onSort = { viewModel.setSort(SortBy.valueOf(it.name)) },
            onTrip = { onSelectBus(it.id) },
            onBack = onBack,
        )
        // Over the list area, below the header and chips.
        val overlay = Modifier.padding(top = 200.dp)
        when (val s = state) {
            SearchUiState.Loading -> StateView(modifier = overlay)
            SearchUiState.Empty -> StateView("No buses found", modifier = overlay)
            is SearchUiState.Error -> StateView(s.message, viewModel::search, overlay)
            is SearchUiState.Success -> if (s.trips.isEmpty()) StateView("No buses match these filters", modifier = overlay)
        }
    }
}
