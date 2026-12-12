package com.example.nexttrip.ui.confirmation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.nexttrip.data.model.Booking
import com.example.nexttrip.data.repository.BookingRepository
import com.example.nexttrip.navigation.Confirmation
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface ConfirmationState {
    data object Loading : ConfirmationState
    data object Error : ConfirmationState
    data class Loaded(val booking: Booking) : ConfirmationState
}

@HiltViewModel
class ConfirmationViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repo: BookingRepository,
) : ViewModel() {
    private val bookingId = savedStateHandle.toRoute<Confirmation>().bookingId
    private val _state = MutableStateFlow<ConfirmationState>(ConfirmationState.Loading)
    val state: StateFlow<ConfirmationState> = _state

    init { load() }

    fun load() {
        _state.value = ConfirmationState.Loading
        viewModelScope.launch {
            _state.value = repo.getBooking(bookingId).fold(
                onSuccess = { ConfirmationState.Loaded(it) },
                onFailure = { ConfirmationState.Error },
            )
        }
    }
}
