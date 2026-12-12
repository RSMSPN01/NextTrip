package com.example.nexttrip.data.model

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId

data class Booking(
    @DocumentId val id: String = "",
    val userId: String = "",
    val tripId: String = "",
    val seats: List<Int> = emptyList(),
    val passengers: List<Passenger> = emptyList(),
    val contactNumber: String = "",
    val totalAmount: Int = 0,
    val status: String = "",
    val createdAt: Timestamp? = null,
)
