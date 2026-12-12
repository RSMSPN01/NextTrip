package com.example.nexttrip.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nexttrip.ui.components.NextTripButton
import com.example.nexttrip.ui.components.NtChip
import com.example.nexttrip.ui.components.NtField
import com.example.nexttrip.ui.components.ScreenTitleRow
import com.example.nexttrip.ui.components.StepIndicator
import com.example.nexttrip.ui.model.Gender
import com.example.nexttrip.ui.model.PassengerUi
import com.example.nexttrip.ui.theme.NextTripTheme
import com.example.nexttrip.ui.theme.Sora

@Composable
fun PassengerScreen(
    passengers: List<PassengerUi>,
    contact: String,
    totalLabel: String,
    canContinue: Boolean,
    onPassengerChange: (index: Int, PassengerUi) -> Unit,
    onContact: (String) -> Unit,
    onContinue: () -> Unit,
    onBack: () -> Unit,
) {
    val c = NextTripTheme.colors
    Box(Modifier.fillMaxSize().background(c.bg).imePadding()) {
        Column(
            Modifier.fillMaxSize().statusBarsPadding().verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            ScreenTitleRow("Passenger details", null, onBack)
            StepIndicator(current = 1)
            passengers.forEachIndexed { i, p ->
                val shape = RoundedCornerShape(24.dp)
                Column(
                    Modifier.fillMaxWidth().clip(shape).background(c.surface).border(1.dp, c.line, shape).padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Passenger ${i + 1}", Modifier.weight(1f), style = TextStyle(fontFamily = Sora, fontWeight = FontWeight.SemiBold, fontSize = 16.sp), color = c.text)
                        Box(Modifier.clip(RoundedCornerShape(12.dp)).background(c.accentSoft).padding(horizontal = 10.dp, vertical = 4.dp)) {
                            Text("Seat ${p.seat}", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = c.text)
                        }
                    }
                    NtField("Full name", p.name, { onPassengerChange(i, p.copy(name = it)) }, placeholder = "As on ID")
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Bottom) {
                        NtField("Age", p.age, { onPassengerChange(i, p.copy(age = it.filter(Char::isDigit).take(3))) }, Modifier.width(96.dp), placeholder = "28", keyboardType = KeyboardType.Number)
                        Row(Modifier.weight(1f).padding(bottom = 10.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Gender.entries.forEach { g -> NtChip(g.label, p.gender == g, { onPassengerChange(i, p.copy(gender = g)) }) }
                        }
                    }
                }
            }
            NtField("Contact number", contact, { onContact(it.filter(Char::isDigit).take(10)) }, prefix = "+91  ", placeholder = "98765 43210", keyboardType = KeyboardType.Phone)
        }
        Row(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)).background(c.surface)
                .navigationBarsPadding().padding(horizontal = 20.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Column(Modifier.weight(1f)) {
                Text("${passengers.size} ${if (passengers.size == 1) "seat" else "seats"}", fontSize = 13.sp, color = c.muted)
                Text(totalLabel, style = TextStyle(fontFamily = Sora, fontWeight = FontWeight.Bold, fontSize = 22.sp), color = c.accentText)
            }
            NextTripButton("Continue", onContinue, Modifier.width(168.dp), enabled = canContinue)
        }
    }
}

private val previewPassengers = listOf(PassengerUi(9, "Aarav Mehta", "28", Gender.Male), PassengerUi(10, "Riya Mehta", "26", Gender.Female))

@Preview(showBackground = true, heightDp = 844, widthDp = 390)
@Composable
private fun PassengerDark() = NextTripTheme(true) { PassengerScreen(previewPassengers, "9876543210", "₹1,500", true, { _, _ -> }, {}, {}, {}) }

@Preview(showBackground = true, heightDp = 844, widthDp = 390)
@Composable
private fun PassengerLight() = NextTripTheme(false) { PassengerScreen(previewPassengers, "9876543210", "₹1,500", true, { _, _ -> }, {}, {}, {}) }
