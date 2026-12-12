package com.example.nexttrip.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nexttrip.data.model.Booking
import com.example.nexttrip.data.repository.BookingRepository
import com.example.nexttrip.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import javax.inject.Inject

data class HomeUiState(val userName: String = "", val upcoming: Booking? = null)

/** Name and next trip for the Home header. Both are optional decoration, so failures are ignored. */
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val users: UserRepository,
    private val bookings: BookingRepository,
) : ViewModel() {
    private val _state = MutableStateFlow(HomeUiState())
    val state: StateFlow<HomeUiState> = _state

    fun load() {
        viewModelScope.launch {
            users.getProfile().onSuccess { p -> _state.value = _state.value.copy(userName = p.name) }
        }
        viewModelScope.launch {
            bookings.getMyBookings().onSuccess { _state.value = _state.value.copy(upcoming = nextTrip(it)) }
        }
    }

    // "yyyy-MM-dd" and "HH:mm" strings compare correctly as text.
    private fun nextTrip(all: List<Booking>): Booking? {
        val today = LocalDate.now().toString()
        val now = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"))
        return all.filter { it.status == "CONFIRMED" && (it.date > today || (it.date == today && it.departureTime > now)) }
            .minWithOrNull(compareBy({ it.date }, { it.departureTime }))
    }
}
