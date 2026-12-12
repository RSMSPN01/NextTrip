package com.example.nexttrip.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nexttrip.ui.model.TripUi
import com.example.nexttrip.ui.model.rupees
import com.example.nexttrip.ui.theme.NextTripTheme
import com.example.nexttrip.ui.theme.Sora

private val Time = TextStyle(fontFamily = Sora, fontWeight = FontWeight.SemiBold, fontSize = 22.sp)

@Composable
fun TripCard(trip: TripUi, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val c = NextTripTheme.colors
    val shape = RoundedCornerShape(28.dp)
    Column(
        modifier
            .fillMaxWidth()
            .clip(shape)
            .background(c.surface)
            .border(1.dp, c.line, shape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(start = 18.dp, top = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(Modifier.fillMaxWidth().padding(end = 18.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(
                trip.busName,
                modifier = Modifier.weight(1f),
                style = TextStyle(fontFamily = Sora, fontWeight = FontWeight.SemiBold, fontSize = 16.sp),
                color = c.text,
            )
            NtTag(if (trip.isAc) "AC" else "Non-AC", if (trip.isAc) c.accentSoft else c.surface2)
        }
        Row(Modifier.fillMaxWidth().padding(end = 18.dp), verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text(trip.departure, style = Time, color = c.text)
                Text(trip.from, fontSize = 12.sp, color = c.muted)
            }
            RouteTrack(trip.duration, Modifier.weight(1f).padding(horizontal = 10.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text(trip.arrival, style = Time, color = c.text)
                Text(trip.to, fontSize = 12.sp, color = c.muted)
                if (trip.arrivesNextDay) Text("+1 day", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = c.text)
            }
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.SpaceBetween) {
            Column(Modifier.padding(bottom = 16.dp)) {
                Text("${trip.seatsLeft} seats left", fontSize = 13.sp, color = c.muted)
                Spacer(Modifier.height(6.dp))
                SeatMeter((trip.seatsLeft.toFloat() / trip.totalSeats).coerceIn(0f, 1f))
            }
            PriceTab(rupees(trip.price))
        }
    }
}

@Composable
private fun RouteTrack(duration: String, modifier: Modifier = Modifier) {
    val c = NextTripTheme.colors
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(duration, fontSize = 12.sp, color = c.muted)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(8.dp).background(c.accentText, CircleShape))
            Box(Modifier.weight(1f).height(2.dp).background(c.accentText))
            Box(
                Modifier.size(34.dp).clip(CircleShape).background(c.surface2).border(1.dp, c.line, CircleShape),
                contentAlignment = Alignment.Center,
            ) { Icon(Icons.Filled.DirectionsBus, contentDescription = null, tint = c.text, modifier = Modifier.size(18.dp)) }
            DashedLine(Modifier.weight(1f).height(2.dp))
            Box(Modifier.size(8.dp).border(2.dp, c.muted, CircleShape))
        }
    }
}

@Composable
private fun SeatMeter(fraction: Float) {
    val c = NextTripTheme.colors
    Box(Modifier.width(120.dp).height(6.dp).clip(RoundedCornerShape(3.dp)).background(c.surface2)) {
        Box(Modifier.fillMaxWidth(fraction).height(6.dp).clip(RoundedCornerShape(3.dp)).background(c.accentText))
    }
}

@Composable
private fun PriceTab(price: String) {
    val c = NextTripTheme.colors
    Row(
        Modifier
            .height(54.dp)
            .background(c.accent, RoundedCornerShape(topStart = 26.dp))
            .padding(start = 26.dp, end = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(price, style = TextStyle(fontFamily = Sora, fontWeight = FontWeight.Bold, fontSize = 20.sp), color = c.onAccent)
        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = c.onAccent, modifier = Modifier.size(18.dp))
    }
}
