package com.example.nexttrip.ui.mybookings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nexttrip.data.model.Booking
import com.example.nexttrip.data.repository.BookingRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface MyBookingsState {
    data object Loading : MyBookingsState
    data object Error : MyBookingsState
    data object Empty : MyBookingsState
    data class Loaded(val bookings: List<Booking>) : MyBookingsState
}

@HiltViewModel
class MyBookingsViewModel @Inject constructor(private val repo: BookingRepository) : ViewModel() {
    private val _state = MutableStateFlow<MyBookingsState>(MyBookingsState.Loading)
    val state: StateFlow<MyBookingsState> = _state

    /** Keeps showing the current list while refreshing in the background. */
    fun load() {
        if (_state.value !is MyBookingsState.Loaded) _state.value = MyBookingsState.Loading
        viewModelScope.launch {
            repo.getMyBookings().fold(
                onSuccess = { _state.value = if (it.isEmpty()) MyBookingsState.Empty else MyBookingsState.Loaded(it) },
                onFailure = { if (_state.value !is MyBookingsState.Loaded) _state.value = MyBookingsState.Error },
            )
        }
    }
}
