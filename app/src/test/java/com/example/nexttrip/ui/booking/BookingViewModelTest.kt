package com.example.nexttrip.ui.booking

import app.cash.turbine.test
import com.example.nexttrip.data.model.Trip
import com.example.nexttrip.data.repository.TripRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

private class FakeTripRepository : TripRepository {
    val trips = mutableMapOf<String, MutableStateFlow<Trip?>>()
    fun put(trip: Trip) { trips.getOrPut(trip.id) { MutableStateFlow(null) }.value = trip }
    override suspend fun searchTrips(from: String, to: String, date: String) = Result.success(emptyList<Trip>())
    override suspend fun getTrip(tripId: String) = Result.failure<Trip>(NotImplementedError())
    override fun observeTrip(tripId: String): Flow<Trip?> = trips.getOrPut(tripId) { MutableStateFlow(null) }
}

@OptIn(ExperimentalCoroutinesApi::class)
class BookingViewModelTest {
    private val repo = FakeTripRepository().apply {
        put(Trip(id = "t1", price = 100, totalSeats = 40))
        put(Trip(id = "t2", price = 250, totalSeats = 40))
    }

    @Before fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())
    @After fun tearDown() = Dispatchers.resetMain()

    @Test fun seatLimit_sixThenMessage() = runTest {
        val vm = BookingViewModel(repo).apply { start("t1") }
        vm.messages.test {
            (1..7).forEach(vm::toggleSeat)
            assertEquals((1..6).toList(), vm.selectedSeats.value)
            assertEquals("You can select up to 6 seats", awaitItem())
        }
    }

    @Test fun toggleTwice_deselects() = runTest {
        val vm = BookingViewModel(repo).apply { start("t1") }
        vm.toggleSeat(5); vm.toggleSeat(5)
        assertTrue(vm.selectedSeats.value.isEmpty())
    }

    @Test fun total_isPriceTimesSeats() = runTest {
        val vm = BookingViewModel(repo).apply { start("t2") }
        backgroundScope.launch { vm.total.collect {} }
        vm.toggleSeat(1); vm.toggleSeat(2)
        assertEquals(500, vm.total.value)
    }

    @Test fun sameTrip_keepsSelection() = runTest {
        val vm = BookingViewModel(repo).apply { start("t1") }
        vm.toggleSeat(3)
        vm.start("t1")
        assertEquals(listOf(3), vm.selectedSeats.value)
    }

    @Test fun differentTrip_resetsEverything() = runTest {
        val vm = BookingViewModel(repo).apply { start("t1") }
        vm.toggleSeat(3)
        vm.setInput(3, PassengerInput(name = "Asha"))
        vm.setContact("9876543210")
        vm.start("t2")
        assertTrue(vm.selectedSeats.value.isEmpty())
        assertTrue(vm.inputs.value.isEmpty())
        assertEquals("", vm.contact.value)
    }

    @Test fun seatBookedByOthers_isDroppedWithMessage() = runTest {
        val vm = BookingViewModel(repo).apply { start("t1") }
        vm.toggleSeat(3); vm.toggleSeat(4)
        vm.messages.test {
            repo.put(Trip(id = "t1", price = 100, totalSeats = 40, bookedSeats = listOf(4)))
            assertEquals("Seat 4 was just booked by someone else", awaitItem())
        }
        assertEquals(listOf(3), vm.selectedSeats.value)
    }
}
