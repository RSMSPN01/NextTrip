package com.example.nexttrip.ui.results

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nexttrip.data.model.Trip
import com.example.nexttrip.data.repository.TripRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import javax.inject.Inject

enum class BusTypeFilter(val label: String) { All("All"), Ac("AC"), NonAc("Non-AC") }
enum class SortBy(val label: String) { Price("Price"), Departure("Departure time") }

sealed interface SearchUiState {
    data object Loading : SearchUiState
    data object Empty : SearchUiState
    data class Error(val message: String) : SearchUiState
    /** [trips] is already filtered and sorted; it can be empty when filters exclude everything. */
    data class Success(val trips: List<Trip>, val filter: BusTypeFilter, val sort: SortBy) : SearchUiState
}

private sealed interface Load {
    data object Loading : Load
    data class Failed(val message: String) : Load
    data class Loaded(val trips: List<Trip>) : Load
}

@HiltViewModel
class SearchViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repo: TripRepository,
) : ViewModel() {
    // Type-safe nav stores route args in the handle under their property names.
    val from: String = checkNotNull(savedStateHandle["from"])
    val to: String = checkNotNull(savedStateHandle["to"])
    val date: String = checkNotNull(savedStateHandle["date"])

    private val load = MutableStateFlow<Load>(Load.Loading)
    private val filter = MutableStateFlow(BusTypeFilter.All)
    private val sort = MutableStateFlow(SortBy.Departure)

    val state: StateFlow<SearchUiState> = combine(load, filter, sort) { l, f, s ->
        when (l) {
            Load.Loading -> SearchUiState.Loading
            is Load.Failed -> SearchUiState.Error(l.message)
            is Load.Loaded -> if (l.trips.isEmpty()) SearchUiState.Empty else {
                val shown = l.trips.filter {
                    when (f) {
                        BusTypeFilter.All -> true
                        BusTypeFilter.Ac -> it.busType == "AC"
                        BusTypeFilter.NonAc -> it.busType == "NON_AC"
                    }
                }
                // "HH:mm" strings sort correctly as text.
                SearchUiState.Success(
                    if (s == SortBy.Price) shown.sortedBy { it.price } else shown.sortedBy { it.departureTime },
                    f, s,
                )
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SearchUiState.Loading)

    init { search() }

    fun search() {
        load.value = Load.Loading
        viewModelScope.launch {
            load.value = repo.searchTrips(from, to, date).fold(
                onSuccess = { Load.Loaded(hideDeparted(it)) },
                onFailure = { Load.Failed("Could not load buses. Check your connection and try again.") },
            )
        }
    }

    // "HH:mm" strings compare correctly as text.
    private fun hideDeparted(trips: List<Trip>): List<Trip> {
        if (date != LocalDate.now().toString()) return trips
        val now = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"))
        return trips.filter { it.departureTime > now }
    }

    fun setFilter(value: BusTypeFilter) { filter.value = value }
    fun setSort(value: SortBy) { sort.value = value }
}
