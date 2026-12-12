package com.example.nexttrip.ui.ticket

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nexttrip.data.model.Booking
import com.example.nexttrip.data.repository.BookingRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface BookingDetailState {
    data object Loading : BookingDetailState
    data object Error : BookingDetailState
    data class Loaded(val booking: Booking) : BookingDetailState
}

/** Shared by Confirmation and Ticket: both routes have a `bookingId` argument. */
@HiltViewModel
class BookingDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repo: BookingRepository,
) : ViewModel() {
    private val bookingId: String = checkNotNull(savedStateHandle["bookingId"])
    private val _state = MutableStateFlow<BookingDetailState>(BookingDetailState.Loading)
    val state: StateFlow<BookingDetailState> = _state

    init { load() }

    fun load() {
        _state.value = BookingDetailState.Loading
        viewModelScope.launch {
            _state.value = repo.getBooking(bookingId).fold(
                onSuccess = { BookingDetailState.Loaded(it) },
                onFailure = { BookingDetailState.Error },
            )
        }
    }
}
