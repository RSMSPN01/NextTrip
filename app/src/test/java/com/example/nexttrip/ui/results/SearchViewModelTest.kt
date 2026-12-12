package com.example.nexttrip.ui.results

import androidx.lifecycle.SavedStateHandle
import com.example.nexttrip.data.model.Trip
import com.example.nexttrip.data.repository.TripRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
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
import java.time.LocalDate

private class FakeTripRepository(var result: Result<List<Trip>>) : TripRepository {
    var calls = 0
    override suspend fun searchTrips(from: String, to: String, date: String): Result<List<Trip>> {
        calls++
        return result
    }
    override suspend fun getTrip(tripId: String) = Result.failure<Trip>(NotImplementedError())
    override fun observeTrip(tripId: String): Flow<Trip?> = emptyFlow()
}

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModelTest {
    private val future = LocalDate.now().plusDays(3).toString()
    private val trips = listOf(
        Trip(id = "a", busType = "AC", price = 700, departureTime = "13:00"),
        Trip(id = "b", busType = "NON_AC", price = 400, departureTime = "22:00"),
        Trip(id = "c", busType = "AC", price = 500, departureTime = "06:00"),
    )

    @Before fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())
    @After fun tearDown() = Dispatchers.resetMain()

    private fun vm(repo: FakeTripRepository, date: String = future) = SearchViewModel(
        SavedStateHandle(mapOf("from" to "Delhi", "to" to "Jaipur", "date" to date)), repo,
    )

    private fun TestScope2.ids(vm: SearchViewModel) = (vm.state.value as SearchUiState.Success).trips.map { it.id }

    @Test fun defaultSort_isDepartureTime() = runTest {
        val vm = vm(FakeTripRepository(Result.success(trips)))
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.state.collect {} }
        assertEquals(listOf("c", "a", "b"), ids(vm))
    }

    @Test fun sortByPrice() = runTest {
        val vm = vm(FakeTripRepository(Result.success(trips)))
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.state.collect {} }
        vm.setSort(SortBy.Price)
        assertEquals(listOf("b", "c", "a"), ids(vm))
    }

    @Test fun busTypeFilter() = runTest {
        val vm = vm(FakeTripRepository(Result.success(trips)))
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.state.collect {} }
        vm.setFilter(BusTypeFilter.Ac)
        assertEquals(listOf("c", "a"), ids(vm))
        vm.setFilter(BusTypeFilter.NonAc)
        assertEquals(listOf("b"), ids(vm))
    }

    @Test fun filterExcludingAll_isSuccessWithEmptyList() = runTest {
        val vm = vm(FakeTripRepository(Result.success(listOf(trips[0]))))
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.state.collect {} }
        vm.setFilter(BusTypeFilter.NonAc)
        assertTrue(ids(vm).isEmpty())
    }

    @Test fun noTrips_isEmpty() = runTest {
        val vm = vm(FakeTripRepository(Result.success(emptyList())))
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.state.collect {} }
        assertEquals(SearchUiState.Empty, vm.state.value)
    }

    @Test fun failure_isErrorAndRetryReloads() = runTest {
        val repo = FakeTripRepository(Result.failure(RuntimeException("net")))
        val vm = vm(repo)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.state.collect {} }
        assertTrue(vm.state.value is SearchUiState.Error)
        repo.result = Result.success(trips)
        vm.search()
        assertTrue(vm.state.value is SearchUiState.Success)
        assertEquals(2, repo.calls)
    }

    @Test fun today_hidesDepartedTrips() = runTest {
        // 00:00 has always passed (or is exactly now), so it is hidden; the future date keeps everything.
        val midnight = Trip(id = "m", departureTime = "00:00")
        val today = vm(FakeTripRepository(Result.success(listOf(midnight))), LocalDate.now().toString())
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { today.state.collect {} }
        assertEquals(SearchUiState.Empty, today.state.value)

        val later = vm(FakeTripRepository(Result.success(listOf(midnight))))
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { later.state.collect {} }
        assertEquals(listOf("m"), ids(later))
    }
}

private typealias TestScope2 = kotlinx.coroutines.test.TestScope
