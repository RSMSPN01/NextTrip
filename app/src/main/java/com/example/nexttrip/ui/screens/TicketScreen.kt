package com.example.nexttrip.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nexttrip.ui.components.BookingTicketFull
import com.example.nexttrip.ui.components.NextTripButton
import com.example.nexttrip.ui.model.BookingUi
import com.example.nexttrip.ui.theme.NextTripTheme
import com.example.nexttrip.ui.theme.Sora

/** Confirmation screen after payment. Also usable for a booking opened from My Bookings (change the button). */
@Composable
fun TicketScreen(
    booking: BookingUi,
    onHome: () -> Unit,
    title: String = "Booking confirmed",
    subtitle: String = "Show this QR code when you board.",
    buttonLabel: String = "Go to Home",
) {
    val c = NextTripTheme.colors
    Box(Modifier.fillMaxSize().background(c.bg)) {
        Column(
            Modifier.fillMaxSize().statusBarsPadding().verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 100.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(Modifier.size(56.dp).background(c.accent, CircleShape), contentAlignment = Alignment.Center) {
                Icon(Icons.Filled.Check, contentDescription = null, tint = c.onAccent, modifier = Modifier.size(28.dp))
            }
            Text(
                title, Modifier.padding(top = 12.dp),
                style = TextStyle(fontFamily = Sora, fontWeight = FontWeight.Bold, fontSize = 24.sp), color = c.text,
            )
            Text(subtitle, Modifier.padding(top = 6.dp), fontSize = 14.sp, color = c.muted)
            BookingTicketFull(booking, Modifier.padding(top = 20.dp))
        }
        NextTripButton(
            buttonLabel, onHome,
            Modifier.align(Alignment.BottomCenter).navigationBarsPadding().fillMaxWidth().padding(horizontal = 20.dp, vertical = 24.dp),
        )
    }
}

@Preview(showBackground = true, heightDp = 844, widthDp = 390)
@Composable
private fun TicketDark() = NextTripTheme(true) { TicketScreen(sampleBookings[0], onHome = {}) }

@Preview(showBackground = true, heightDp = 844, widthDp = 390)
@Composable
private fun TicketLight() = NextTripTheme(false) { TicketScreen(sampleBookings[0], onHome = {}) }
