package com.example.nexttrip.data.model

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.ServerTimestamp

data class Booking(
    @DocumentId val id: String = "",
    val userId: String = "",
    val tripId: String = "",
    val seats: List<Int> = emptyList(),
    val passengers: List<Passenger> = emptyList(),
    val contactNumber: String = "",
    val amount: Int = 0,
    val status: String = "",
    val paymentId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    // Copy of the trip so bookings still display if the trip doc changes.
    val from: String = "",
    val to: String = "",
    val date: String = "",
    val departureTime: String = "",
    val arrivalTime: String = "",
    val busName: String = "",
    val busType: String = "",
)
