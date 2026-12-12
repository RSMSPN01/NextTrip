package com.example.nexttrip.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nexttrip.ui.components.BookingTicketCard
import com.example.nexttrip.ui.model.BookingUi
import com.example.nexttrip.ui.theme.NextTripTheme
import com.example.nexttrip.ui.theme.Sora

/** Stateless. Bottom navigation stays in your existing scaffold; bottom padding leaves room for it. */
@Composable
fun MyBookingsScreen(bookings: List<BookingUi>, onBooking: (BookingUi) -> Unit) {
    val c = NextTripTheme.colors
    Column(Modifier.fillMaxSize().background(c.bg).statusBarsPadding().padding(top = 32.dp)) {
        Text(
            "My bookings", Modifier.padding(horizontal = 20.dp),
            style = TextStyle(fontFamily = Sora, fontWeight = FontWeight.Bold, fontSize = 30.sp), color = c.text,
        )
        Text("Newest first", Modifier.padding(start = 20.dp, top = 6.dp), fontSize = 14.sp, color = c.muted)
        LazyColumn(
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            items(bookings, key = { it.id }) { BookingTicketCard(it, onClick = { onBooking(it) }) }
        }
    }
}

internal val sampleBookings = listOf(
    BookingUi("4KQ9XT2M7A1", "Chandigarh", "Delhi", "Sat, 12 Dec", "06:00", "11:30", "Himachal Express", true, listOf(9, 10), 1500, listOf("Aarav Mehta (9)", "Riya Mehta (10)")),
    BookingUi("8TQ2LM9X3B5", "Delhi", "Jaipur", "Mon, 8 Dec", "05:30", "10:30", "Rajdhani Link", true, listOf(14), 700, listOf("Aarav Mehta (14)")),
    BookingUi("2HD7PQ4N6C8", "Chandigarh", "Shimla", "Fri, 28 Nov", "06:30", "09:30", "Hill Queen", false, listOf(3, 4), 1200, listOf("Neha (3)", "Karan (4)")),
)

@Preview(showBackground = true, heightDp = 844, widthDp = 390)
@Composable
private fun BookingsDark() = NextTripTheme(true) { MyBookingsScreen(sampleBookings) {} }

@Preview(showBackground = true, heightDp = 844, widthDp = 390)
@Composable
private fun BookingsLight() = NextTripTheme(false) { MyBookingsScreen(sampleBookings) {} }
