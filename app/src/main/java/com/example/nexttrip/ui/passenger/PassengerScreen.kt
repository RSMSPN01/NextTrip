package com.example.nexttrip.ui.passenger

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.nexttrip.ui.booking.BookingViewModel
import com.example.nexttrip.ui.booking.PassengerInput
import com.example.nexttrip.ui.model.PassengerUi
import com.example.nexttrip.ui.model.rupees
import com.example.nexttrip.ui.model.toData
import com.example.nexttrip.ui.model.toUi
import com.example.nexttrip.ui.screens.PassengerScreen as PassengerContent

@Composable
fun PassengerScreen(viewModel: BookingViewModel, onContinue: () -> Unit, onMissingSeats: () -> Unit, onBack: () -> Unit) {
    val seats by viewModel.selectedSeats.collectAsStateWithLifecycle()
    val inputs by viewModel.inputs.collectAsStateWithLifecycle()
    val contact by viewModel.contact.collectAsStateWithLifecycle()
    val total by viewModel.total.collectAsStateWithLifecycle()

    // Happens when the graph's ViewModel was recreated (e.g. process death).
    if (seats.isEmpty()) {
        LaunchedEffect(Unit) { onMissingSeats() }
        return
    }

    // The screen shows Male until another gender is picked, and passengers() defaults to Male too.
    val valid = contactError(contact) == null && seats.all {
        val i = inputs[it] ?: PassengerInput()
        nameError(i) == null && ageError(i) == null
    }

    PassengerContent(
        passengers = seats.map { seat ->
            val i = inputs[seat] ?: PassengerInput()
            PassengerUi(seat, i.name, i.age, (i.gender ?: com.example.nexttrip.data.model.Gender.Male).toUi())
        },
        contact = contact,
        totalLabel = rupees(total),
        canContinue = valid,
        onPassengerChange = { index, p -> viewModel.setInput(seats[index], PassengerInput(p.name, p.age, p.gender.toData())) },
        onContact = viewModel::setContact,
        onContinue = onContinue,
        onBack = onBack,
    )
}
