package com.example.nexttrip.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nexttrip.ui.components.NtChip
import com.example.nexttrip.ui.components.ScreenTitleRow
import com.example.nexttrip.ui.components.TripCard
import com.example.nexttrip.ui.model.TripUi
import com.example.nexttrip.ui.theme.NextTripTheme

enum class BusFilter(val label: String) { All("All"), Ac("AC"), NonAc("Non-AC") }
enum class TripSort(val label: String) { Price("Price"), Departure("Departure") }

/** Stateless: the ViewModel owns trips, filter and sort. */
@Composable
fun ResultsScreen(
    from: String,
    to: String,
    dateLabel: String,
    trips: List<TripUi>,
    filter: BusFilter,
    sort: TripSort,
    onFilter: (BusFilter) -> Unit,
    onSort: (TripSort) -> Unit,
    onTrip: (TripUi) -> Unit,
    onBack: () -> Unit,
) {
    val c = NextTripTheme.colors
    Column(Modifier.fillMaxSize().background(c.bg).statusBarsPadding().padding(top = 24.dp)) {
        ScreenTitleRow("$from → $to", "$dateLabel · ${trips.size} buses", onBack, Modifier.padding(horizontal = 20.dp))
        Row(Modifier.padding(start = 20.dp, top = 20.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            BusFilter.entries.forEach { NtChip(it.label, it == filter, { onFilter(it) }) }
        }
        Row(
            Modifier.padding(start = 20.dp, top = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Sort by", fontSize = 13.sp, color = c.muted)
            TripSort.entries.forEach { NtChip(it.label, it == sort, { onSort(it) }) }
        }
        LazyColumn(
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(trips, key = { it.id }) { TripCard(it, onClick = { onTrip(it) }) }
        }
    }
}

internal val sampleTrips = listOf(
    TripUi("1", "Himachal Express", true, "Chandigarh", "Delhi", "06:00", "11:30", "5h 30m", false, 750, 36, 40, "Sat, 12 Dec"),
    TripUi("2", "Punjab Roadways", false, "Chandigarh", "Delhi", "13:30", "19:00", "5h 30m", false, 500, 38, 40, "Sat, 12 Dec"),
    TripUi("3", "Night Rider", true, "Chandigarh", "Delhi", "22:00", "03:30", "5h 30m", true, 700, 35, 40, "Sat, 12 Dec"),
)

@Preview(showBackground = true, heightDp = 844, widthDp = 390)
@Composable
private fun ResultsDark() = NextTripTheme(true) {
    ResultsScreen("Chandigarh", "Delhi", "Sat, 12 Dec", sampleTrips, BusFilter.All, TripSort.Departure, {}, {}, {}, {})
}

@Preview(showBackground = true, heightDp = 844, widthDp = 390)
@Composable
private fun ResultsLight() = NextTripTheme(false) {
    ResultsScreen("Chandigarh", "Delhi", "Sat, 12 Dec", sampleTrips, BusFilter.All, TripSort.Departure, {}, {}, {}, {})
}
