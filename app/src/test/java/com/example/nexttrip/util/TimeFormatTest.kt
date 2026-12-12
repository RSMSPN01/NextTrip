package com.example.nexttrip.util

import org.junit.Assert.assertEquals
import org.junit.Test

class TimeFormatTest {
    @Test fun sameDayArrival_isPlain() = assertEquals("11:30", arrivalLabel("06:00", "11:30"))
    @Test fun pastMidnight_getsPlusOneDay() = assertEquals("03:30 +1 day", arrivalLabel("22:00", "03:30"))
}
