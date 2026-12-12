package com.example.nexttrip.ui.booking

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nexttrip.data.model.Gender
import com.example.nexttrip.data.model.Passenger
import com.example.nexttrip.data.model.Trip
import com.example.nexttrip.data.repository.TripRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

const val MAX_SEATS = 6

sealed interface TripState {
    data object Loading : TripState
    data class Error(val message: String) : TripState
    data class Loaded(val trip: Trip) : TripState
}

/** Raw form text for one seat's passenger. */
data class PassengerInput(val name: String = "", val age: String = "", val gender: Gender? = null)

@HiltViewModel
class BookingViewModel @Inject constructor(private val repo: TripRepository) : ViewModel() {
    private var tripId: String? = null
    private var job: Job? = null

    private val _tripState = MutableStateFlow<TripState>(TripState.Loading)
    val tripState: StateFlow<TripState> = _tripState

    private val _selectedSeats = MutableStateFlow<List<Int>>(emptyList())
    val selectedSeats: StateFlow<List<Int>> = _selectedSeats

    private val _inputs = MutableStateFlow<Map<Int, PassengerInput>>(emptyMap())
    val inputs: StateFlow<Map<Int, PassengerInput>> = _inputs

    private val _contact = MutableStateFlow("")
    val contact: StateFlow<String> = _contact

    val total: StateFlow<Int> = combine(_tripState, _selectedSeats) { t, seats ->
        ((t as? TripState.Loaded)?.trip?.price ?: 0) * seats.size
    }.stateIn(viewModelScope, SharingStarted.Eagerly, 0)

    private val _messages = Channel<String>(Channel.BUFFERED)
    val messages = _messages.receiveAsFlow()

    /** Called whenever BusDetails opens; same trip keeps the selection, a different trip resets everything. */
    fun start(id: String) {
        if (id != tripId) load(id)
    }

    fun retry() { tripId?.let(::load) }

    private fun load(id: String) {
        tripId = id
        _selectedSeats.value = emptyList()
        _inputs.value = emptyMap()
        _contact.value = ""
        _tripState.value = TripState.Loading
        job?.cancel()
        job = viewModelScope.launch {
            repo.observeTrip(id)
                .catch { _tripState.value = TripState.Error("Could not load this bus. Check your connection and try again.") }
                .collect { trip ->
                    if (trip == null) {
                        _tripState.value = TripState.Error("This trip is no longer available.")
                    } else {
                        dropTakenSeats(trip)
                        _tripState.value = TripState.Loaded(trip)
                    }
                }
        }
    }

    private fun dropTakenSeats(trip: Trip) {
        val taken = _selectedSeats.value.filter { it in trip.bookedSeats }
        if (taken.isEmpty()) return
        removeSeats(taken)
        _messages.trySend("Seat ${taken.joinToString()} was just booked by someone else")
    }

    fun removeSeats(seats: List<Int>) {
        _selectedSeats.update { it - seats.toSet() }
        _inputs.update { it - seats.toSet() }
    }

    fun toggleSeat(seat: Int) {
        val current = _selectedSeats.value
        when {
            seat in current -> _selectedSeats.value = current - seat
            current.size >= MAX_SEATS -> _messages.trySend("You can select up to $MAX_SEATS seats")
            else -> _selectedSeats.value = (current + seat).sorted()
        }
    }

    fun setInput(seat: Int, input: PassengerInput) = _inputs.update { it + (seat to input) }
    fun setContact(value: String) { _contact.value = value }

    fun passengers(): List<Passenger> = _selectedSeats.value.map { seat ->
        val i = _inputs.value[seat] ?: PassengerInput()
        Passenger(i.name.trim(), i.age.toIntOrNull() ?: 0, i.gender ?: Gender.Male, seat)
    }
}
