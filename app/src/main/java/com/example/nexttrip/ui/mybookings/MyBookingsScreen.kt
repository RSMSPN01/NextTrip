package com.example.nexttrip.ui.mybookings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.nexttrip.ui.StateView
import com.example.nexttrip.ui.model.toUi
import com.example.nexttrip.ui.theme.NextTripTheme
import com.example.nexttrip.ui.screens.MyBookingsScreen as MyBookingsContent

@Composable
fun MyBookingsScreen(onOpenTicket: (bookingId: String) -> Unit, viewModel: MyBookingsViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    // Runs on every entry to the tab, so a new booking shows up.
    LaunchedEffect(Unit) { viewModel.load() }

    Box(Modifier.fillMaxSize().background(NextTripTheme.colors.bg)) {
        when (val s = state) {
            MyBookingsState.Loading -> StateView()
            MyBookingsState.Empty -> StateView("No bookings yet")
            MyBookingsState.Error -> StateView("Could not load your bookings.", viewModel::load)
            // The repository returns newest first.
            is MyBookingsState.Loaded -> MyBookingsContent(s.bookings.map { it.toUi() }) { onOpenTicket(it.id) }
        }
    }
}
