package com.example.nexttrip.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nexttrip.ui.theme.NextTripTheme
import com.example.nexttrip.ui.theme.Sora

enum class SeatState { Available, Selected, Booked }

/** A bus seat: backrest, cushion and two armrests. Drawn on a 44x50 grid and scaled. */
@Composable
fun BusSeat(
    number: Int,
    state: SeatState,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    showNumber: Boolean = true,
) {
    val c = NextTripTheme.colors
    val fill: Color
    val stroke: Color
    when (state) {
        SeatState.Available -> { fill = c.surface2; stroke = c.bg }
        SeatState.Selected -> { fill = c.accent; stroke = if (c.isDark) c.accent else c.text }
        SeatState.Booked -> { fill = c.booked; stroke = c.muted }
    }
    val label = "Seat $number, " + state.name.lowercase()
    Box(
        modifier
            .size(44.dp, 50.dp)
            .then(
                if (onClick == null) Modifier
                else Modifier
                    .semantics { contentDescription = label }
                    .clickable(enabled = state != SeatState.Booked, role = Role.Checkbox, onClick = onClick),
            ),
    ) {
        Canvas(Modifier.size(44.dp, 50.dp)) {
            val s = size.width / 44f
            drawSeatShapes(s, fill, stroke, dashed = state == SeatState.Booked)
            if (state == SeatState.Booked) {
                val w = 2f * s
                drawLine(c.muted, Offset(15f * s, 11f * s), Offset(29f * s, 25f * s), w, StrokeCap.Round)
                drawLine(c.muted, Offset(29f * s, 11f * s), Offset(15f * s, 25f * s), w, StrokeCap.Round)
            }
        }
        if (showNumber && state != SeatState.Booked) {
            Text(
                number.toString(),
                modifier = Modifier.align(Alignment.TopCenter).padding(top = 11.dp),
                style = TextStyle(fontFamily = Sora, fontWeight = FontWeight.Bold, fontSize = 13.sp),
                color = if (state == SeatState.Selected) c.onAccent else c.text,
            )
        }
    }
}

private fun DrawScope.drawSeatShapes(s: Float, fill: Color, stroke: Color, dashed: Boolean) {
    val sw = 2f * s
    val effect = if (dashed) PathEffect.dashPathEffect(floatArrayOf(4f * s, 4f * s)) else null
    fun shape(x: Float, y: Float, w: Float, h: Float, r: Float) {
        val tl = Offset(x * s, y * s)
        val sz = Size(w * s, h * s)
        val cr = CornerRadius(r * s)
        drawRoundRect(fill, tl, sz, cr)
        drawRoundRect(stroke, tl, sz, cr, style = Stroke(sw, pathEffect = effect))
    }
    shape(1f, 22f, 7f, 24f, 3.5f)   // left armrest
    shape(36f, 22f, 7f, 24f, 3.5f)  // right armrest
    shape(7f, 2f, 30f, 32f, 10f)    // backrest
    shape(5f, 30f, 34f, 17f, 7f)    // cushion
}

/** 2 + aisle + 2 layout. Seat numbers run left to right, row by row (1..totalSeats). */
@Composable
fun SeatMap(
    totalSeats: Int,
    booked: Set<Int>,
    selected: Set<Int>,
    onToggle: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val rows = (totalSeats + 3) / 4
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        for (r in 0 until rows) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                for (i in 0 until 5) {
                    if (i == 2) { Spacer(Modifier.width(24.dp)); continue }
                    val n = r * 4 + (if (i < 2) i else i - 1) + 1
                    if (n > totalSeats) { Spacer(Modifier.size(44.dp, 50.dp)); continue }
                    val st = when {
                        n in booked -> SeatState.Booked
                        n in selected -> SeatState.Selected
                        else -> SeatState.Available
                    }
                    BusSeat(n, st, onClick = { onToggle(n) })
                }
            }
        }
    }
}
