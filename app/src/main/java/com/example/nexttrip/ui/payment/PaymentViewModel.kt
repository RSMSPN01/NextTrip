package com.example.nexttrip.ui.payment

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nexttrip.data.model.Booking
import com.example.nexttrip.data.repository.BookingDraft
import com.example.nexttrip.data.repository.BookingRepository
import com.example.nexttrip.data.repository.SeatsUnavailableException
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

const val PAYMENT_DELAY_MS = 2_000L

data class PaymentUiState(
    val simulateFailure: Boolean = false,
    /** Mock payment in progress (dialog visible). */
    val processing: Boolean = false,
    /** Payment taken, booking being written. */
    val booking: Boolean = false,
    /** Booking write failed; Retry reuses the payment instead of charging again. */
    val bookingFailed: Boolean = false,
) {
    val busy get() = processing || booking
}

sealed interface PaymentEvent {
    data class Message(val text: String) : PaymentEvent
    data class Confirmed(val booking: Booking) : PaymentEvent
    data class SeatsTaken(val seats: List<Int>) : PaymentEvent
}

@HiltViewModel
class PaymentViewModel @Inject constructor(private val repo: BookingRepository) : ViewModel() {
    private val _state = MutableStateFlow(PaymentUiState())
    val state: StateFlow<PaymentUiState> = _state

    private val _events = Channel<PaymentEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    private var job: Job? = null
    private var paymentId: String? = null
    // One booking ID per payment attempt, so retries cannot create a second booking.
    private var bookingId: String? = null

    fun setSimulateFailure(value: Boolean) = _state.update { it.copy(simulateFailure = value) }

    fun pay(draft: BookingDraft) {
        if (_state.value.busy) return // blocks double taps
        paymentId = null
        bookingId = UUID.randomUUID().toString()
        job = viewModelScope.launch {
            _state.update { it.copy(processing = true, bookingFailed = false) }
            delay(PAYMENT_DELAY_MS)
            if (_state.value.simulateFailure) {
                _state.update { it.copy(processing = false) }
                _events.send(PaymentEvent.Message("Payment failed, try again"))
                return@launch
            }
            val id = "MOCK-" + UUID.randomUUID().toString().take(8).uppercase()
            paymentId = id
            _state.update { it.copy(processing = false) }
            book(draft, id, bookingId!!)
        }
    }

    /** After a failed booking write: retry without a new payment. */
    fun retryBooking(draft: BookingDraft) {
        val id = paymentId ?: return pay(draft)
        val booking = bookingId ?: return pay(draft)
        if (_state.value.busy) return
        job = viewModelScope.launch { book(draft, id, booking) }
    }

    fun cancelPayment() {
        if (!_state.value.processing) return
        job?.cancel()
        _state.update { it.copy(processing = false) }
        _events.trySend(PaymentEvent.Message("Payment cancelled"))
    }

    private suspend fun book(draft: BookingDraft, paymentId: String, bookingId: String) {
        _state.update { it.copy(booking = true, bookingFailed = false) }
        repo.createBooking(draft, paymentId, bookingId).fold(
            onSuccess = {
                _state.update { it.copy(booking = false) }
                _events.send(PaymentEvent.Confirmed(it))
            },
            onFailure = { e ->
                if (e is SeatsUnavailableException) {
                    this.paymentId = null
                    this.bookingId = null
                    _state.update { it.copy(booking = false) }
                    _events.send(PaymentEvent.SeatsTaken(e.seats))
                } else {
                    _state.update { it.copy(booking = false, bookingFailed = true) }
                }
            },
        )
    }
}
