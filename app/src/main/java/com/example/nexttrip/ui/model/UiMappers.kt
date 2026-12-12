package com.example.nexttrip.ui.model

import com.example.nexttrip.data.model.Booking
import com.example.nexttrip.data.model.Trip
import com.example.nexttrip.util.arrivalLabel
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val DATE_LABEL = DateTimeFormatter.ofPattern("EEE, d MMM", Locale.ENGLISH)

/** "2026-12-12" -> "Sat, 12 Dec". Falls back to the raw text if it is not an ISO date. */
fun dateLabel(isoDate: String): String =
    runCatching { LocalDate.parse(isoDate).format(DATE_LABEL) }.getOrDefault(isoDate)

private fun minutes(hhmm: String): Int = hhmm.substringBefore(':').toInt() * 60 + hhmm.substringAfter(':').toInt()

/** "HH:mm" to "HH:mm", crossing midnight when arrival is earlier. */
private fun duration(dep: String, arr: String): String {
    val total = (minutes(arr) - minutes(dep) + 24 * 60) % (24 * 60)
    return "${total / 60}h ${total % 60}m"
}

fun Trip.toUi() = TripUi(
    id = id, busName = busName, isAc = busType == "AC", from = from, to = to,
    departure = departureTime, arrival = arrivalTime,
    duration = duration(departureTime, arrivalTime), arrivesNextDay = arrivalTime < departureTime,
    price = price, seatsLeft = totalSeats - bookedSeats.size, totalSeats = totalSeats,
    dateLabel = dateLabel(date), amenities = amenities,
)

fun Booking.toUi() = BookingUi(
    id = id, from = from, to = to, dateLabel = dateLabel(date),
    departure = departureTime, arrival = arrivalLabel(departureTime, arrivalTime),
    busName = busName, isAc = busType == "AC", seats = seats, amount = amount,
    passengers = passengers.map { "${it.name} (${it.seatNumber})" },
)

fun Gender.toData() = com.example.nexttrip.data.model.Gender.valueOf(name)
fun com.example.nexttrip.data.model.Gender.toUi() = Gender.valueOf(name)
