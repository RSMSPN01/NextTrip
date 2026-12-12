package com.example.nexttrip.ui.confirmation

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.nexttrip.ui.ticket.BookingDetailHost
import com.example.nexttrip.ui.ticket.BookingDetailViewModel

@Composable
fun ConfirmationScreen(onDone: () -> Unit, viewModel: BookingDetailViewModel = hiltViewModel()) {
    BookingDetailHost(viewModel, title = "Booking confirmed") {
        Button(onClick = onDone, modifier = Modifier.fillMaxWidth()) { Text("Go to Home") }
    }
}
