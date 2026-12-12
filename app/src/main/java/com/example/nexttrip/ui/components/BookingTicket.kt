package com.example.nexttrip.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nexttrip.ui.model.BookingUi
import com.example.nexttrip.ui.theme.NextTripDark
import com.example.nexttrip.ui.theme.NextTripTheme
import com.example.nexttrip.ui.theme.Sora
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter

private val StubWidth = 100.dp

/** Horizontal ticket for the My Bookings list: details | perforation | stub (QR + amount). */
@Composable
fun BookingTicketCard(booking: BookingUi, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val c = NextTripTheme.colors
    val shape = remember { TicketShape(24.dp, 11.dp, TicketNotch.AtXFromEnd(StubWidth)) }
    Row(
        modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .clip(shape)
            .background(c.surface)
            .border(1.dp, c.line, shape)
            .clickable(role = Role.Button, onClick = onClick),
    ) {
        Column(Modifier.weight(1f).padding(horizontal = 18.dp, vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            NtTag("CONFIRMED", c.accentSoft)
            Text(
                "${booking.from} → ${booking.to}",
                style = TextStyle(fontFamily = Sora, fontWeight = FontWeight.SemiBold, fontSize = 17.sp),
                color = c.text,
            )
            Text("${booking.dateLabel} · ${booking.departure}", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = c.text)
            Text(booking.seatsLabel, fontSize = 13.sp, color = c.muted)
        }
        DashedLine(Modifier.width(2.dp).fillMaxHeight().padding(vertical = 14.dp), vertical = true)
        Column(
            Modifier.width(StubWidth - 2.dp).fillMaxHeight().padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterVertically),
        ) {
            QrCode(booking.id, Modifier.size(40.dp), padding = 3.dp)
            Text(
                booking.amountLabel,
                style = TextStyle(fontFamily = Sora, fontWeight = FontWeight.Bold, fontSize = 16.sp),
                color = c.accentText,
                textAlign = TextAlign.Center,
            )
        }
    }
}

/** Vertical ticket for the confirmation screen: header band, details, perforation, QR. */
@Composable
fun BookingTicketFull(booking: BookingUi, modifier: Modifier = Modifier) {
    val c = NextTripTheme.colors
    val density = LocalDensity.current
    var topPx by remember { mutableIntStateOf(0) }
    val notchY = with(density) { topPx.toDp() } - 12.dp
    val shape = remember(notchY) { TicketShape(28.dp, 13.dp, TicketNotch.AtYFromTop(notchY)) }

    Column(modifier.fillMaxWidth().clip(shape).background(c.surface).border(1.dp, c.line, shape)) {
        Column(Modifier.onSizeChanged { topPx = it.height }) {
            Row(
                Modifier.fillMaxWidth().height(44.dp).background(c.accent).padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    "NextTrip",
                    Modifier.weight(1f),
                    style = TextStyle(fontFamily = Sora, fontWeight = FontWeight.Bold, fontSize = 15.sp),
                    color = c.onAccent,
                )
                Text("BUS TICKET", fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp, color = c.onAccent)
            }
            Column(Modifier.padding(start = 20.dp, end = 20.dp, top = 16.dp)) {
                Text(
                    "${booking.from} → ${booking.to}",
                    style = TextStyle(fontFamily = Sora, fontWeight = FontWeight.Bold, fontSize = 20.sp),
                    color = c.text,
                )
                Text(
                    "${booking.dateLabel} · ${booking.departure} → ${booking.arrival}",
                    Modifier.padding(top = 6.dp), fontSize = 14.sp, fontWeight = FontWeight.Medium, color = c.text,
                )
                Text(
                    "${booking.busName} · ${if (booking.isAc) "AC" else "Non-AC"}",
                    Modifier.padding(top = 4.dp), fontSize = 13.sp, color = c.muted,
                )
                Row(Modifier.padding(top = 16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    InfoBox("Seats", booking.seats.joinToString(", "), Modifier.weight(1f))
                    InfoBox("Amount", booking.amountLabel, Modifier.weight(1f))
                }
            }
            Box(Modifier.fillMaxWidth().height(24.dp), contentAlignment = Alignment.Center) {
                DashedLine(Modifier.fillMaxWidth().padding(horizontal = 18.dp).height(2.dp))
            }
        }
        Column(
            Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            QrCode(booking.id, Modifier.size(150.dp), padding = 12.dp, rounded = true)
            Text("Booking ID", Modifier.padding(top = 12.dp), fontSize = 12.sp, color = c.muted)
            Text(
                booking.id.take(8).uppercase(),
                style = TextStyle(fontFamily = Sora, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, letterSpacing = 2.sp),
                color = c.text,
            )
            Text(
                booking.passengers.joinToString(" · "),
                Modifier.padding(top = 8.dp), fontSize = 13.sp, color = c.muted, textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun InfoBox(label: String, value: String, modifier: Modifier = Modifier) {
    val c = NextTripTheme.colors
    Column(modifier.clip(RoundedCornerShape(16.dp)).background(c.surface2).padding(horizontal = 14.dp, vertical = 10.dp)) {
        Text(label, fontSize = 12.sp, color = c.muted)
        Text(value, style = TextStyle(fontFamily = Sora, fontWeight = FontWeight.SemiBold, fontSize = 16.sp), color = c.text)
    }
}

/** QR drawn from a ZXing BitMatrix. Always dark-on-white so scanners read it in both themes. */
@Composable
fun QrCode(
    content: String,
    modifier: Modifier = Modifier,
    padding: androidx.compose.ui.unit.Dp = 0.dp,
    rounded: Boolean = false,
) {
    val matrix = remember(content) {
        QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, 1, 1, mapOf(EncodeHintType.MARGIN to 0))
    }
    val bg = Modifier.clip(RoundedCornerShape(if (rounded) 16.dp else 6.dp)).background(Color.White).padding(padding)
    Canvas(modifier.then(bg)) {
        val n = matrix.width
        val cell = size.width / n
        for (y in 0 until n) for (x in 0 until n) {
            if (matrix[x, y]) {
                drawRect(NextTripDark, Offset(x * cell, y * cell), androidx.compose.ui.geometry.Size(cell + 0.5f, cell + 0.5f))
            }
        }
    }
}
