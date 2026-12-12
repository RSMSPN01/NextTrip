package com.example.nexttrip.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nexttrip.ui.components.BusSeat
import com.example.nexttrip.ui.components.DashedLine
import com.example.nexttrip.ui.components.NextTripButton
import com.example.nexttrip.ui.components.NtTag
import com.example.nexttrip.ui.components.ScreenTitleRow
import com.example.nexttrip.ui.components.SeatMap
import com.example.nexttrip.ui.components.SeatState
import com.example.nexttrip.ui.model.TripUi
import com.example.nexttrip.ui.model.rupees
import com.example.nexttrip.ui.theme.NextTripTheme
import com.example.nexttrip.ui.theme.Sora

private const val MAX_SEATS = 6

@Composable
fun SeatSelectScreen(
    trip: TripUi,
    bookedSeats: Set<Int>,
    selectedSeats: Set<Int>,
    onToggleSeat: (Int) -> Unit,
    onContinue: () -> Unit,
    onBack: () -> Unit,
) {
    val c = NextTripTheme.colors
    Box(Modifier.fillMaxSize().background(c.bg)) {
        Column(
            Modifier.fillMaxSize().statusBarsPadding().verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 120.dp),
        ) {
            ScreenTitleRow("Select seats", null, onBack)
            TripSummary(trip, Modifier.padding(top = 16.dp))
            if (trip.amenities.isNotEmpty()) {
                Row(Modifier.padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    trip.amenities.take(3).forEach { a ->
                        Box(
                            Modifier.clip(RoundedCornerShape(18.dp)).background(c.surface)
                                .border(1.dp, c.line, RoundedCornerShape(18.dp)).padding(horizontal = 12.dp, vertical = 8.dp),
                        ) { Text(a, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = c.text) }
                    }
                }
            }
            Legend(Modifier.padding(top = 14.dp).align(Alignment.CenterHorizontally))
            Text(
                "Front of bus", Modifier.padding(top = 10.dp).align(Alignment.CenterHorizontally),
                fontSize = 12.sp, color = c.muted,
            )
            SeatMap(
                trip.totalSeats, bookedSeats, selectedSeats,
                onToggle = { n -> if (n in selectedSeats || selectedSeats.size < MAX_SEATS) onToggleSeat(n) },
                modifier = Modifier.padding(top = 6.dp).align(Alignment.CenterHorizontally),
            )
        }
        BottomBar(
            seats = selectedSeats.sorted(),
            total = selectedSeats.size * trip.price,
            onContinue = onContinue,
            modifier = Modifier.align(Alignment.BottomCenter),
        )
    }
}

@Composable
private fun TripSummary(trip: TripUi, modifier: Modifier = Modifier) {
    val c = NextTripTheme.colors
    val shape = RoundedCornerShape(24.dp)
    Column(
        modifier.fillMaxWidth().clip(shape).background(c.surface).border(1.dp, c.line, shape).padding(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                trip.busName, Modifier.weight(1f),
                style = TextStyle(fontFamily = Sora, fontWeight = FontWeight.SemiBold, fontSize = 17.sp), color = c.text,
            )
            NtTag(if (trip.isAc) "AC" else "Non-AC", if (trip.isAc) c.accentSoft else c.surface2)
        }
        Text("${trip.from} → ${trip.to} · ${trip.dateLabel}", fontSize = 13.sp, color = c.muted)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            val t = TextStyle(fontFamily = Sora, fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
            Text(trip.departure, style = t, color = c.text)
            DashedLine(Modifier.weight(1f).height(2.dp))
            Text(trip.arrival, style = t, color = c.text)
            Text("${rupees(trip.price)} / seat", fontSize = 13.sp, color = c.muted)
        }
    }
}

@Composable
private fun Legend(modifier: Modifier = Modifier) {
    val c = NextTripTheme.colors
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(20.dp), verticalAlignment = Alignment.CenterVertically) {
        LegendItem("Available", SeatState.Available)
        LegendItem("Selected", SeatState.Selected)
        LegendItem("Booked", SeatState.Booked)
    }
}

@Composable
private fun LegendItem(label: String, state: SeatState) {
    val c = NextTripTheme.colors
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(Modifier.size(22.dp, 25.dp), contentAlignment = Alignment.Center) {
            BusSeat(0, state, null, Modifier.requiredSize(44.dp, 50.dp).scale(0.5f), showNumber = false)
        }
        Text(label, fontSize = 12.sp, color = c.muted)
    }
}

@Composable
private fun BottomBar(seats: List<Int>, total: Int, onContinue: () -> Unit, modifier: Modifier = Modifier) {
    val c = NextTripTheme.colors
    Row(
        modifier.fillMaxWidth()
            .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
            .background(c.surface)
            .navigationBarsPadding()
            .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                if (seats.isEmpty()) "Pick up to $MAX_SEATS seats" else "Seats " + seats.joinToString(", "),
                fontSize = 13.sp, color = c.muted,
            )
            Text(
                rupees(total),
                style = TextStyle(fontFamily = Sora, fontWeight = FontWeight.Bold, fontSize = 22.sp), color = c.accentText,
            )
        }
        NextTripButton("Continue", onContinue, Modifier.width(168.dp), enabled = seats.isNotEmpty())
    }
}

@Preview(showBackground = true, heightDp = 844, widthDp = 390)
@Composable
private fun SeatsDark() = NextTripTheme(true) {
    SeatSelectScreen(sampleTrips[0].copy(amenities = listOf("WiFi", "Charging point", "Water")), setOf(2, 4, 7, 11, 14, 17, 18, 22, 25), setOf(9, 10), {}, {}, {})
}

@Preview(showBackground = true, heightDp = 844, widthDp = 390)
@Composable
private fun SeatsLight() = NextTripTheme(false) {
    SeatSelectScreen(sampleTrips[0].copy(amenities = listOf("WiFi", "Charging point", "Water")), setOf(2, 4, 7, 11, 14, 17, 18, 22, 25), setOf(9, 10), {}, {}, {})
}
