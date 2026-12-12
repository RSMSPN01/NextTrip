package com.example.nexttrip.data.model

enum class Gender { Male, Female, Other }

data class Passenger(
    val name: String = "",
    val age: Int = 0,
    val gender: Gender = Gender.Male,
    val seatNumber: Int = 0,
)
