package com.example.nexttrip.ui.payment

import app.cash.turbine.test
import com.example.nexttrip.data.model.Booking
import com.example.nexttrip.data.model.Trip
import com.example.nexttrip.data.repository.BookingDraft
import com.example.nexttrip.data.repository.BookingRepository
import com.example.nexttrip.data.repository.SeatsUnavailableException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

private class FakeBookingRepository(var result: Result<Booking>) : BookingRepository {
    var calls = 0
    val bookingIds = mutableListOf<String>()
    override suspend fun createBooking(draft: BookingDraft, paymentId: String, bookingId: String): Result<Booking> {
        calls++
        bookingIds += bookingId
        return result
    }
    override suspend fun getBooking(bookingId: String) = result
    override suspend fun getMyBookings(): Result<List<Booking>> = result.map { listOf(it) }
}

@OptIn(ExperimentalCoroutinesApi::class)
class PaymentViewModelTest {
    private val draft = BookingDraft(Trip(id = "t1"), listOf(3, 4), emptyList(), "9876543210", 900)

    @Before fun setUp() = Dispatchers.setMain(StandardTestDispatcher())
    @After fun tearDown() = Dispatchers.resetMain()

    @Test fun success_emitsConfirmed() = runTest {
        val repo = FakeBookingRepository(Result.success(Booking(id = "B1")))
        val vm = PaymentViewModel(repo)
        vm.events.test {
            vm.pay(draft)
            advanceUntilIdle()
            assertEquals(PaymentEvent.Confirmed(Booking(id = "B1")), awaitItem())
        }
        assertEquals(1, repo.calls)
        assertFalse(vm.state.value.busy)
    }

    @Test fun simulatedFailure_messagesAndSkipsBooking() = runTest {
        val repo = FakeBookingRepository(Result.success(Booking(id = "B1")))
        val vm = PaymentViewModel(repo)
        vm.setSimulateFailure(true)
        vm.events.test {
            vm.pay(draft)
            advanceUntilIdle()
            assertEquals(PaymentEvent.Message("Payment failed, try again"), awaitItem())
        }
        assertEquals(0, repo.calls)
        assertFalse(vm.state.value.busy)
    }

    @Test fun cancel_messagesAndSkipsBooking() = runTest {
        val repo = FakeBookingRepository(Result.success(Booking(id = "B1")))
        val vm = PaymentViewModel(repo)
        vm.events.test {
            vm.pay(draft)
            advanceTimeBy(500)
            assertTrue(vm.state.value.processing)
            vm.cancelPayment()
            advanceUntilIdle()
            assertEquals(PaymentEvent.Message("Payment cancelled"), awaitItem())
        }
        assertEquals(0, repo.calls)
        assertFalse(vm.state.value.busy)
    }

    @Test fun seatsUnavailable_emitsSeatsTaken() = runTest {
        val repo = FakeBookingRepository(Result.failure(SeatsUnavailableException(listOf(4))))
        val vm = PaymentViewModel(repo)
        vm.events.test {
            vm.pay(draft)
            advanceUntilIdle()
            assertEquals(PaymentEvent.SeatsTaken(listOf(4)), awaitItem())
        }
        assertFalse(vm.state.value.bookingFailed)
    }

    @Test fun otherError_allowsRetryWithoutRepaying() = runTest {
        val repo = FakeBookingRepository(Result.failure(RuntimeException("boom")))
        val vm = PaymentViewModel(repo)
        vm.pay(draft)
        advanceUntilIdle()
        assertTrue(vm.state.value.bookingFailed)
        repo.result = Result.success(Booking(id = "B2"))
        vm.events.test {
            vm.retryBooking(draft)
            advanceUntilIdle()
            assertEquals(PaymentEvent.Confirmed(Booking(id = "B2")), awaitItem())
        }
        assertEquals(2, repo.calls)
        assertEquals(1, repo.bookingIds.toSet().size) // same booking ID on retry
    }
}
