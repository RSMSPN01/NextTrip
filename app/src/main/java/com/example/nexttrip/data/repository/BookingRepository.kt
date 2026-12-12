package com.example.nexttrip.data.repository

import com.example.nexttrip.data.model.Booking
import com.example.nexttrip.data.model.Passenger
import com.example.nexttrip.data.model.Trip

data class BookingDraft(
    val trip: Trip,
    val seats: List<Int>,
    val passengers: List<Passenger>,
    val contactNumber: String,
    val amount: Int,
)

class SeatsUnavailableException(val seats: List<Int>) : Exception("Seats already booked: $seats")

interface BookingRepository {
    /**
     * Atomically reserves the seats on the trip and writes the booking. Idempotent per [bookingId]:
     * if that booking already exists it is returned as success without touching the trip.
     */
    suspend fun createBooking(draft: BookingDraft, paymentId: String, bookingId: String): Result<Booking>
    suspend fun getBooking(bookingId: String): Result<Booking>
    /** Current user's bookings, newest first. */
    suspend fun getMyBookings(): Result<List<Booking>>
}
