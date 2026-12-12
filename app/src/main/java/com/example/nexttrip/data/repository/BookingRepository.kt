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
    /** Atomically reserves the seats on the trip and writes the booking. */
    suspend fun createBooking(draft: BookingDraft, paymentId: String): Result<Booking>
    suspend fun getBooking(bookingId: String): Result<Booking>
}
