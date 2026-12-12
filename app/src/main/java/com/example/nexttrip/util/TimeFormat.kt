package com.example.nexttrip.util

/** "HH:mm" strings compare correctly as text; an earlier arrival means the bus arrives after midnight. */
fun arrivalLabel(departureTime: String, arrivalTime: String): String =
    if (arrivalTime < departureTime) "$arrivalTime +1 day" else arrivalTime
