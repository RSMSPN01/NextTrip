package com.example.nexttrip.ui.passenger

import com.example.nexttrip.data.model.Gender
import com.example.nexttrip.ui.booking.PassengerInput
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class PassengerValidationTest {
    @Test fun name_blankRejected() {
        assertNotNull(nameError(PassengerInput(name = "  ")))
        assertNull(nameError(PassengerInput(name = "Asha")))
    }

    @Test fun age_mustBe1To120() {
        listOf("", "0", "121", "abc").forEach { assertNotNull(it, ageError(PassengerInput(age = it))) }
        listOf("1", "35", "120").forEach { assertNull(it, ageError(PassengerInput(age = it))) }
    }

    @Test fun gender_required() {
        assertNotNull(genderError(PassengerInput()))
        assertNull(genderError(PassengerInput(gender = Gender.Other)))
    }

    @Test fun contact_tenDigitsStartingSixToNine() {
        listOf("", "98765", "5876543210", "98765432101", "98765abcde").forEach { assertNotNull(it, contactError(it)) }
        listOf("9876543210", "6000000000").forEach { assertNull(it, contactError(it)) }
    }
}
