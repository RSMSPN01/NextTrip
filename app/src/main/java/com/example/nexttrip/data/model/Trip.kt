package com.example.nexttrip.data.model

import com.google.firebase.firestore.DocumentId

data class Trip(
    @DocumentId val id: String = "",
    val from: String = "",
    val to: String = "",
    val date: String = "",
    val departureTime: String = "",
    val arrivalTime: String = "",
    val price: Int = 0,
    val busName: String = "",
    val busType: String = "",
    val amenities: List<String> = emptyList(),
    val totalSeats: Int = 40,
    val bookedSeats: List<Int> = emptyList(),
) {
    val seatsLeft: Int get() = totalSeats - bookedSeats.size
}
