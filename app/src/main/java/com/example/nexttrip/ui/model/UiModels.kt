package com.example.nexttrip.ui.model

import java.util.Locale

/** UI-only models. Map your domain/Firestore objects to these in the ViewModel. */
data class TripUi(
    val id: String,
    val busName: String,
    val isAc: Boolean,
    val from: String,
    val to: String,
    val departure: String,      // "06:00"
    val arrival: String,        // "11:30"
    val duration: String,       // "5h 30m"
    val arrivesNextDay: Boolean,
    val price: Int,
    val seatsLeft: Int,
    val totalSeats: Int,
    val dateLabel: String,      // "Sat, 12 Dec"
    val amenities: List<String> = emptyList(),
)

data class BookingUi(
    val id: String,
    val from: String,
    val to: String,
    val dateLabel: String,      // "Sat, 12 Dec"
    val departure: String,
    val arrival: String,
    val busName: String,
    val isAc: Boolean,
    val seats: List<Int>,
    val amount: Int,
    val passengers: List<String>, // "Aarav Mehta (9)"
) {
    val seatsLabel: String get() = (if (seats.size == 1) "Seat " else "Seats ") + seats.joinToString(", ")
    val amountLabel: String get() = rupees(amount)
}

fun rupees(amount: Int): String = "₹" + String.format(Locale.US, "%,d", amount)

data class UpcomingUi(val bookingId: String, val route: String, val whenLabel: String, val seatsLabel: String)

data class RouteUi(val from: String, val to: String, val priceLabel: String) {
    val name: String get() = "$from → $to"
}

enum class Gender(val label: String) { Male("Male"), Female("Female"), Other("Other") }

data class PassengerUi(val seat: Int, val name: String = "", val age: String = "", val gender: Gender = Gender.Male)

data class PaymentRow(val key: String, val value: String)
