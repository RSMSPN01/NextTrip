package com.example.nexttrip.ui.passenger

import com.example.nexttrip.ui.booking.PassengerInput

private val PHONE = Regex("^[6-9][0-9]{9}$")

fun nameError(i: PassengerInput) = if (i.name.isBlank()) "Enter a name" else null
fun ageError(i: PassengerInput) = if ((i.age.toIntOrNull() ?: 0) !in 1..120) "Enter an age (1-120)" else null
fun genderError(i: PassengerInput) = if (i.gender == null) "Select a gender" else null
fun contactError(c: String) = if (!PHONE.matches(c)) "Enter 10 digits starting with 6-9" else null
