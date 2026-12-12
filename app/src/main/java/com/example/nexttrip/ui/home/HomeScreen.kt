package com.example.nexttrip.ui.home

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.nexttrip.ui.components.NtMessageCard
import com.example.nexttrip.ui.model.RouteUi
import com.example.nexttrip.ui.model.UpcomingUi
import com.example.nexttrip.ui.model.dateLabel
import com.example.nexttrip.ui.theme.NextTripTheme
import com.example.nexttrip.util.CITIES
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset
import com.example.nexttrip.ui.screens.HomeScreen as HomeContent

// Prices match the seed script's base fares.
private val POPULAR_ROUTES = listOf(RouteUi("Delhi", "Jaipur", "from ₹500"), RouteUi("Chandigarh", "Shimla", "from ₹300"))
private const val PICK = "Select city"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onSearch: (from: String, to: String, date: String) -> Unit,
    onOpenTicket: (bookingId: String) -> Unit,
    onProfile: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    var from by rememberSaveable { mutableStateOf<String?>(null) }
    var to by rememberSaveable { mutableStateOf<String?>(null) }
    var date by rememberSaveable { mutableStateOf(LocalDate.now().toString()) }
    var showPicker by rememberSaveable { mutableStateOf(false) }
    // Which city field is open: "from", "to" or null.
    var cityField by rememberSaveable { mutableStateOf<String?>(null) }
    val state by viewModel.state.collectAsStateWithLifecycle()
    var message by remember { mutableStateOf<String?>(null) }
    // Runs on every entry to the tab, so a new booking shows up.
    LaunchedEffect(Unit) { viewModel.load() }

    val today = LocalDate.now()
    val upcoming = state.upcoming?.let {
        UpcomingUi(it.id, "${it.from} → ${it.to}", "${dateLabel(it.date)}, ${it.departureTime}",
            (if (it.seats.size == 1) "Seat " else "Seats ") + it.seats.joinToString(", "))
    }

    Box(Modifier.fillMaxSize()) {
        HomeContent(
            greeting = when (LocalTime.now().hour) { in 5..11 -> "Good morning"; in 12..16 -> "Good afternoon"; else -> "Good evening" },
            userName = state.userName.ifBlank { "Traveller" },
            from = from ?: PICK,
            to = to ?: PICK,
            dateLabel = dateLabel(date),
            isToday = date == today.toString(),
            isTomorrow = date == today.plusDays(1).toString(),
            upcoming = upcoming,
            popularRoutes = POPULAR_ROUTES,
            onFrom = { cityField = "from" },
            onTo = { cityField = "to" },
            onSwap = { from = to.also { to = from } },
            onPickDate = { showPicker = true },
            onToday = { date = today.toString() },
            onTomorrow = { date = today.plusDays(1).toString() },
            onSearch = {
                val f = from
                val t = to
                if (f == null || t == null || f == t) {
                    message = "Pick two different cities"
                } else {
                    // The default date can be stale if the app stayed open past midnight.
                    onSearch(f, t, maxOf(date, LocalDate.now().toString()))
                }
            },
            onUpcoming = { onOpenTicket(it.bookingId) },
            onRoute = { from = it.from; to = it.to },
            onProfile = onProfile,
        )
    }

    message?.let { NtMessageCard("Heads up", it, { message = null }) }

    cityField?.let { field ->
        AlertDialog(
            onDismissRequest = { cityField = null },
            title = { Text(if (field == "from") "From" else "To") },
            text = {
                Column {
                    CITIES.forEach { city ->
                        TextButton(colors = ButtonDefaults.textButtonColors(contentColor = NextTripTheme.colors.text), onClick = {
                            if (field == "from") from = city else to = city
                            cityField = null
                        }) { Text(city) }
                    }
                }
            },
            confirmButton = {},
            dismissButton = { TextButton(colors = ButtonDefaults.textButtonColors(contentColor = NextTripTheme.colors.text), onClick = { cityField = null }) { Text("Cancel") } },
        )
    }

    if (showPicker) {
        // DatePicker works in UTC midnight millis.
        val todayUtc = LocalDate.now().atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = LocalDate.parse(date).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli(),
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long) = utcTimeMillis >= todayUtc
            },
        )
        DatePickerDialog(
            onDismissRequest = { showPicker = false },
            confirmButton = {
                TextButton(colors = ButtonDefaults.textButtonColors(contentColor = NextTripTheme.colors.text), onClick = {
                    pickerState.selectedDateMillis?.let {
                        date = Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate().toString()
                    }
                    showPicker = false
                }) { Text("OK") }
            },
            dismissButton = { TextButton(colors = ButtonDefaults.textButtonColors(contentColor = NextTripTheme.colors.text), onClick = { showPicker = false }) { Text("Cancel") } },
        ) {
            val c = NextTripTheme.colors
            // Today's date is drawn in the primary colour, which is yellow in light mode.
            DatePicker(pickerState, colors = DatePickerDefaults.colors(todayContentColor = c.text, todayDateBorderColor = c.text))
        }
    }
}
