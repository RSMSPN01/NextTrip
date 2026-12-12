package com.example.nexttrip.data.repository

import com.example.nexttrip.data.model.Booking
import com.example.nexttrip.data.model.Trip
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirebaseBookingRepository @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth,
) : BookingRepository {

    override suspend fun createBooking(draft: BookingDraft, paymentId: String, bookingId: String) = catching {
        val uid = auth.currentUser?.uid ?: error("Not signed in")
        val tripRef = firestore.collection("trips").document(draft.trip.id)
        val bookingRef = firestore.collection("bookings").document(bookingId)
        val booking = Booking(
            id = bookingRef.id,
            userId = uid,
            tripId = draft.trip.id,
            seats = draft.seats,
            passengers = draft.passengers,
            contactNumber = draft.contactNumber,
            amount = draft.amount,
            status = "CONFIRMED",
            paymentId = paymentId,
            from = draft.trip.from,
            to = draft.trip.to,
            date = draft.trip.date,
            departureTime = draft.trip.departureTime,
            arrivalTime = draft.trip.arrivalTime,
            busName = draft.trip.busName,
            busType = draft.trip.busType,
        )
        val saved = try {
            firestore.runTransaction { tx ->
                // A retry after an unknown outcome finds the booking already written.
                tx.get(bookingRef).toObject(Booking::class.java)?.let { return@runTransaction it }
                val trip = tx.get(tripRef).toObject(Trip::class.java) ?: error("Trip not found")
                val taken = draft.seats.filter { it in trip.bookedSeats }
                if (taken.isNotEmpty()) throw SeatsUnavailableException(taken)
                tx.update(tripRef, "bookedSeats", (trip.bookedSeats + draft.seats).distinct().sorted())
                tx.set(bookingRef, booking)
                booking.copy(createdAt = Timestamp.now())
            }.await()
        } catch (e: Exception) {
            // The SDK may wrap exceptions thrown inside the transaction.
            throw generateSequence<Throwable>(e) { it.cause }.filterIsInstance<SeatsUnavailableException>().firstOrNull() ?: e
        }
        saved
    }

    override suspend fun getBooking(bookingId: String) = catching {
        firestore.collection("bookings").document(bookingId).get().await()
            .toObject(Booking::class.java) ?: error("Booking not found")
    }

    override suspend fun getMyBookings() = catching {
        val uid = auth.currentUser?.uid ?: error("Not signed in")
        // Single equality filter: no composite index; sort in memory.
        firestore.collection("bookings").whereEqualTo("userId", uid).get().await()
            .toObjects(Booking::class.java)
            .sortedByDescending { it.createdAt }
    }

    private inline fun <T> catching(block: () -> T): Result<T> = try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }
}
