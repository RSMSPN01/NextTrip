package com.example.nexttrip.navigation

import kotlinx.serialization.Serializable

@Serializable data object Login
@Serializable data object Signup
@Serializable data object Home
@Serializable data class Results(val from: String, val to: String, val date: String)
@Serializable data object BookingGraph
@Serializable data class BusDetails(val tripId: String)
@Serializable data object Passenger
@Serializable data object Payment
@Serializable data class Confirmation(val bookingId: String)
@Serializable data object MyBookings
@Serializable data class Ticket(val bookingId: String)
@Serializable data object Profile
