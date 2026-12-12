package com.example.nexttrip.data.repository

import com.example.nexttrip.data.model.Trip
import kotlinx.coroutines.flow.Flow

interface TripRepository {
    suspend fun searchTrips(from: String, to: String, date: String): Result<List<Trip>>
    suspend fun getTrip(tripId: String): Result<Trip>

    /** Live updates; emits null if the trip doc does not exist. Fails the flow on listener error. */
    fun observeTrip(tripId: String): Flow<Trip?>
}
