package com.example.nexttrip.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nexttrip.ui.components.DashedLine
import com.example.nexttrip.ui.components.NtTag
import com.example.nexttrip.ui.components.ScreenTitleRow
import com.example.nexttrip.ui.components.StepIndicator
import com.example.nexttrip.ui.model.PaymentRow
import com.example.nexttrip.ui.model.TripUi
import com.example.nexttrip.ui.model.rupees
import com.example.nexttrip.ui.theme.NextTripTheme
import com.example.nexttrip.ui.theme.Sora

@Composable
fun PaymentScreen(
    trip: TripUi,
    rows: List<PaymentRow>,      // Date, Time, Seats, Passengers
    seatCount: Int,
    total: Int,
    simulateFailure: Boolean,
    paying: Boolean,
    onSimulateFailure: (Boolean) -> Unit,
    onPay: () -> Unit,
    onBack: () -> Unit,
) {
    val c = NextTripTheme.colors
    val card = RoundedCornerShape(24.dp)
    Box(Modifier.fillMaxSize().background(c.bg)) {
        Column(
            Modifier.fillMaxSize().statusBarsPadding().verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 110.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            ScreenTitleRow("Payment", null, onBack)
            StepIndicator(current = 2)
            Column(Modifier.fillMaxWidth().clip(card).background(c.surface).border(1.dp, c.line, card).padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(trip.busName, Modifier.weight(1f), style = TextStyle(fontFamily = Sora, fontWeight = FontWeight.SemiBold, fontSize = 17.sp), color = c.text)
                    NtTag(if (trip.isAc) "AC" else "Non-AC", if (trip.isAc) c.accentSoft else c.surface2)
                }
                Text("${trip.from} → ${trip.to}", fontSize = 14.sp, color = c.muted)
                rows.forEach { r ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(r.key, fontSize = 14.sp, color = c.muted)
                        Text(r.value, Modifier.weight(1f).padding(start = 16.dp), fontSize = 14.sp, fontWeight = FontWeight.Medium, color = c.text, textAlign = TextAlign.End)
                    }
                }
                DashedLine(Modifier.fillMaxWidth().height(2.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("$seatCount ${if (seatCount == 1) "seat" else "seats"} × ${rupees(trip.price)}", fontSize = 14.sp, color = c.muted)
                    Text(rupees(total), fontSize = 14.sp, color = c.text)
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Total", style = TextStyle(fontFamily = Sora, fontWeight = FontWeight.SemiBold, fontSize = 16.sp), color = c.text)
                    Text(rupees(total), style = TextStyle(fontFamily = Sora, fontWeight = FontWeight.Bold, fontSize = 22.sp), color = c.accentText)
                }
            }
            Row(
                Modifier.fillMaxWidth().clip(card).background(c.surface).border(1.dp, c.line, card).padding(16.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Box(Modifier.size(44.dp).background(c.accentSoft, CircleShape), contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.CreditCard, contentDescription = null, tint = c.text)
                }
                Column {
                    Text("Demo payment", style = TextStyle(fontFamily = Sora, fontWeight = FontWeight.SemiBold, fontSize = 15.sp), color = c.text)
                    Text("No real money is charged.", fontSize = 13.sp, color = c.muted)
                }
            }
            Row(
                Modifier.fillMaxWidth().clip(card).background(c.surface).border(1.dp, c.line, card).padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Demo: simulate payment failure", Modifier.weight(1f), fontSize = 14.sp, color = c.text)
                Switch(
                    checked = simulateFailure, onCheckedChange = onSimulateFailure,
                    colors = SwitchDefaults.colors(checkedTrackColor = c.accent, checkedThumbColor = c.onAccent, uncheckedTrackColor = c.surface2, uncheckedThumbColor = c.muted, uncheckedBorderColor = c.line),
                )
            }
        }
        Box(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)).background(c.surface)
                .navigationBarsPadding().padding(horizontal = 20.dp, vertical = 16.dp),
        ) {
            Row(
                Modifier.fillMaxWidth().height(56.dp).clip(RoundedCornerShape(28.dp))
                    .background(if (paying) c.surface2 else c.accent)
                    .clickable(enabled = !paying, role = Role.Button, onClick = onPay),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
            ) {
                Icon(Icons.Filled.Lock, contentDescription = null, tint = if (paying) c.muted else c.onAccent, modifier = Modifier.size(20.dp))
                Text(
                    if (paying) "Processing…" else "Pay ${rupees(total)}",
                    style = TextStyle(fontFamily = Sora, fontWeight = FontWeight.SemiBold, fontSize = 16.sp),
                    color = if (paying) c.muted else c.onAccent,
                )
            }
        }
    }
}

private val previewRows = listOf(
    PaymentRow("Date", "Sat, 12 Dec"), PaymentRow("Time", "06:00 → 11:30"),
    PaymentRow("Seats", "9, 10"), PaymentRow("Passengers", "Aarav Mehta, Riya Mehta"),
)

@Preview(showBackground = true, heightDp = 844, widthDp = 390)
@Composable
private fun PaymentDark() = NextTripTheme(true) { PaymentScreen(sampleTrips[0], previewRows, 2, 1500, false, false, {}, {}, {}) }

@Preview(showBackground = true, heightDp = 844, widthDp = 390)
@Composable
private fun PaymentLight() = NextTripTheme(false) { PaymentScreen(sampleTrips[0], previewRows, 2, 1500, false, false, {}, {}, {}) }
