package com.example.nexttrip.data.repository

import com.example.nexttrip.data.model.Trip
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirebaseTripRepository @Inject constructor(
    private val firestore: FirebaseFirestore,
) : TripRepository {

    // Equality-only filters on three fields: served by single-field indexes, no composite index needed.
    override suspend fun searchTrips(from: String, to: String, date: String) = catching {
        firestore.collection("trips")
            .whereEqualTo("from", from)
            .whereEqualTo("to", to)
            .whereEqualTo("date", date)
            .get().await()
            .toObjects(Trip::class.java)
    }

    override suspend fun getTrip(tripId: String) = catching {
        firestore.collection("trips").document(tripId).get().await()
            .toObject(Trip::class.java) ?: error("Trip not found")
    }

    override fun observeTrip(tripId: String) = callbackFlow {
        val registration = firestore.collection("trips").document(tripId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) close(error) else trySend(snapshot?.toObject(Trip::class.java))
            }
        awaitClose { registration.remove() }
    }

    // Result.runCatching would swallow coroutine cancellation.
    private inline fun <T> catching(block: () -> T): Result<T> = try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }
}
