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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowOutward
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nexttrip.ui.components.Avatar
import com.example.nexttrip.ui.components.NextTripButton
import com.example.nexttrip.ui.components.NextTripLogo
import com.example.nexttrip.ui.components.NtChip
import com.example.nexttrip.ui.model.RouteUi
import com.example.nexttrip.ui.model.UpcomingUi
import com.example.nexttrip.ui.theme.NextTripTheme
import com.example.nexttrip.ui.theme.Sora

/**
 * Stateless home. From / To / date open your existing pickers via the callbacks.
 * The bottom bar (NextTripBottomBar) lives in the main scaffold, not here.
 */
@Composable
fun HomeScreen(
    greeting: String,
    userName: String,
    from: String,
    to: String,
    dateLabel: String,
    isToday: Boolean,
    isTomorrow: Boolean,
    upcoming: UpcomingUi?,
    popularRoutes: List<RouteUi>,
    onFrom: () -> Unit,
    onTo: () -> Unit,
    onSwap: () -> Unit,
    onPickDate: () -> Unit,
    onToday: () -> Unit,
    onTomorrow: () -> Unit,
    onSearch: () -> Unit,
    onUpcoming: (UpcomingUi) -> Unit,
    onRoute: (RouteUi) -> Unit,
    onProfile: () -> Unit,
) {
    val c = NextTripTheme.colors
    Column(
        Modifier.fillMaxSize().background(c.bg).statusBarsPadding().verticalScroll(rememberScrollState())
            .padding(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 120.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            NextTripLogo(44.dp)
            Column(Modifier.weight(1f)) {
                Text(greeting, fontSize = 13.sp, color = c.muted)
                Text(userName, style = TextStyle(fontFamily = Sora, fontWeight = FontWeight.SemiBold, fontSize = 18.sp), color = c.text)
            }
            Avatar(userName, 44.dp, Modifier.clickable(role = Role.Button, onClick = onProfile))
        }
        Text(
            "Where to next?", Modifier.padding(top = 24.dp),
            style = TextStyle(fontFamily = Sora, fontWeight = FontWeight.Bold, fontSize = 30.sp, lineHeight = 34.sp), color = c.text,
        )
        val card = RoundedCornerShape(28.dp)
        Column(
            Modifier.padding(top = 20.dp).fillMaxWidth().clip(card).background(c.surface).border(1.dp, c.line, card).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    PlaceCell("From", from, onFrom)
                    PlaceCell("To", to, onTo)
                }
                Box(
                    Modifier.align(Alignment.CenterEnd).padding(end = 16.dp).size(44.dp).clip(CircleShape).background(c.accent)
                        .clickable(role = Role.Button, onClick = onSwap),
                    contentAlignment = Alignment.Center,
                ) { Icon(Icons.Filled.SwapVert, contentDescription = "Swap from and to", tint = c.onAccent) }
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    Modifier.weight(1f).clip(RoundedCornerShape(16.dp)).clickable(role = Role.Button, onClick = onPickDate).padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(Icons.Filled.CalendarMonth, contentDescription = null, tint = c.muted)
                    Text(dateLabel, fontSize = 15.sp, fontWeight = FontWeight.Medium, color = c.text)
                }
                NtChip("Today", isToday, onToday)
                NtChip("Tomorrow", isTomorrow, onTomorrow)
            }
            Row(
                Modifier.fillMaxWidth().height(56.dp).clip(RoundedCornerShape(28.dp)).background(c.accent).clickable(role = Role.Button, onClick = onSearch),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
            ) {
                Icon(Icons.Filled.Search, contentDescription = null, tint = c.onAccent)
                Text("Search buses", style = TextStyle(fontFamily = Sora, fontWeight = FontWeight.SemiBold, fontSize = 16.sp), color = c.onAccent)
            }
        }
        if (upcoming != null) {
            val up = RoundedCornerShape(24.dp)
            Row(
                Modifier.padding(top = 16.dp).fillMaxWidth().clip(up).background(c.accentSoft).clickable(role = Role.Button) { onUpcoming(upcoming) }.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("Upcoming trip", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = c.text)
                    Text(upcoming.route, style = TextStyle(fontFamily = Sora, fontWeight = FontWeight.SemiBold, fontSize = 17.sp), color = c.text)
                    Text("${upcoming.whenLabel} · ${upcoming.seatsLabel}", fontSize = 13.sp, color = c.text)
                }
                Box(Modifier.size(44.dp).background(c.accent, CircleShape), contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.ArrowOutward, contentDescription = "Open ticket", tint = c.onAccent)
                }
            }
        }
        if (popularRoutes.isNotEmpty()) {
            Text("Popular routes", Modifier.padding(top = 24.dp), style = TextStyle(fontFamily = Sora, fontWeight = FontWeight.SemiBold, fontSize = 18.sp), color = c.text)
            Row(Modifier.padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                popularRoutes.take(2).forEach { r ->
                    Column(
                        Modifier.weight(1f).clip(RoundedCornerShape(20.dp)).background(c.surface).border(1.dp, c.line, RoundedCornerShape(20.dp))
                            .clickable(role = Role.Button) { onRoute(r) }.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(r.name, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = c.text)
                        Text(r.priceLabel, fontSize = 13.sp, color = c.accentText, fontWeight = FontWeight.Medium)
                    }
                }
            }
        }
    }
}

@Composable
private fun PlaceCell(label: String, value: String, onClick: () -> Unit) {
    val c = NextTripTheme.colors
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(c.surface2).clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Text(label, fontSize = 12.sp, color = c.muted)
        Text(value, style = TextStyle(fontFamily = Sora, fontWeight = FontWeight.SemiBold, fontSize = 18.sp), color = c.text)
    }
}

private val previewRoutes = listOf(RouteUi("Delhi", "Jaipur", "from ₹500"), RouteUi("Chandigarh", "Shimla", "from ₹300"))

@Preview(showBackground = true, heightDp = 844, widthDp = 390)
@Composable
private fun HomeDark() = NextTripTheme(true) {
    HomeScreen("Good morning", "Aarav", "Chandigarh", "Delhi", "Sat, 12 Dec", true, false,
        UpcomingUi("1", "Chandigarh → Delhi", "Tomorrow · 06:00", "Seats 9, 10"), previewRoutes,
        {}, {}, {}, {}, {}, {}, {}, {}, {}, {})
}

@Preview(showBackground = true, heightDp = 844, widthDp = 390)
@Composable
private fun HomeLight() = NextTripTheme(false) {
    HomeScreen("Good morning", "Aarav", "Chandigarh", "Delhi", "Sat, 12 Dec", true, false,
        UpcomingUi("1", "Chandigarh → Delhi", "Tomorrow · 06:00", "Seats 9, 10"), previewRoutes,
        {}, {}, {}, {}, {}, {}, {}, {}, {}, {})
}
