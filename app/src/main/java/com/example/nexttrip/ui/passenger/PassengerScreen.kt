package com.example.nexttrip.ui.passenger

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.nexttrip.data.model.Gender
import com.example.nexttrip.ui.booking.BookingViewModel
import com.example.nexttrip.ui.booking.PassengerInput

private val PHONE = Regex("^[6-9][0-9]{9}$")
private fun nameError(i: PassengerInput) = if (i.name.isBlank()) "Enter a name" else null
private fun ageError(i: PassengerInput) = if ((i.age.toIntOrNull() ?: 0) !in 1..120) "Enter an age (1-120)" else null
private fun genderError(i: PassengerInput) = if (i.gender == null) "Select a gender" else null
private fun contactError(c: String) = if (!PHONE.matches(c)) "Enter 10 digits starting with 6-9" else null

@Composable
fun PassengerScreen(viewModel: BookingViewModel, onContinue: () -> Unit, onMissingSeats: () -> Unit) {
    val seats by viewModel.selectedSeats.collectAsStateWithLifecycle()
    val inputs by viewModel.inputs.collectAsStateWithLifecycle()
    val contact by viewModel.contact.collectAsStateWithLifecycle()

    // Happens when the graph's ViewModel was recreated (e.g. process death).
    if (seats.isEmpty()) {
        LaunchedEffect(Unit) { onMissingSeats() }
        return
    }

    val valid = contactError(contact) == null && seats.all {
        val i = inputs[it] ?: PassengerInput()
        nameError(i) == null && ageError(i) == null && genderError(i) == null
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        bottomBar = {
            Surface(tonalElevation = 3.dp) {
                Button(onClick = onContinue, enabled = valid, modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                    Text("Continue")
                }
            }
        },
    ) { padding ->
        LazyColumn(
            Modifier.padding(padding).fillMaxSize().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item { Text("Passenger details", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(top = 16.dp)) }
            items(seats, key = { it }) { seat ->
                val input = inputs[seat] ?: PassengerInput()
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Seat $seat", style = MaterialTheme.typography.titleMedium)
                        Field("Name", input.name, nameError(input), KeyboardType.Text) {
                            viewModel.setInput(seat, input.copy(name = it))
                        }
                        Field("Age", input.age, ageError(input), KeyboardType.Number) {
                            viewModel.setInput(seat, input.copy(age = it.filter(Char::isDigit).take(3)))
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Gender.entries.forEach { g ->
                                FilterChip(
                                    selected = input.gender == g,
                                    onClick = { viewModel.setInput(seat, input.copy(gender = g)) },
                                    label = { Text(g.name) },
                                )
                            }
                        }
                    }
                }
            }
            item {
                Field("Contact number", contact, contactError(contact), KeyboardType.Phone) {
                    viewModel.setContact(it.filter(Char::isDigit).take(10))
                }
            }
        }
    }
}

/** Shows the error only once the user has typed something. */
@Composable
private fun Field(label: String, value: String, error: String?, type: KeyboardType, onChange: (String) -> Unit) {
    val show = error != null && value.isNotEmpty()
    OutlinedTextField(
        value, onChange, label = { Text(label) }, singleLine = true,
        isError = show,
        supportingText = { if (show) Text(error!!) },
        keyboardOptions = KeyboardOptions(keyboardType = type),
        modifier = Modifier.fillMaxWidth(),
    )
}
