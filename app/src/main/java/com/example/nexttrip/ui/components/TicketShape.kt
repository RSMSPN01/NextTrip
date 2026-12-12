package com.example.nexttrip.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection

sealed interface TicketNotch {
    /** Half-circle bites in the top and bottom edges, [fromEnd] from the right edge (horizontal ticket). */
    data class AtXFromEnd(val fromEnd: Dp) : TicketNotch
    /** Half-circle bites in the left and right edges, [fromTop] from the top (vertical ticket). */
    data class AtYFromTop(val fromTop: Dp) : TicketNotch
}

/** Rounded rectangle with two semicircular notches, like a torn ticket. */
class TicketShape(
    private val corner: Dp,
    private val notchRadius: Dp,
    private val notch: TicketNotch,
) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val r = with(density) { corner.toPx() }
        val nr = with(density) { notchRadius.toPx() }
        val base = Path().apply {
            addRoundRect(RoundRect(0f, 0f, size.width, size.height, CornerRadius(r)))
        }
        val cut = Path()
        when (notch) {
            is TicketNotch.AtXFromEnd -> {
                val x = size.width - with(density) { notch.fromEnd.toPx() }
                cut.addOval(Rect(Offset(x, 0f), nr))
                cut.addOval(Rect(Offset(x, size.height), nr))
            }
            is TicketNotch.AtYFromTop -> {
                val y = with(density) { notch.fromTop.toPx() }
                cut.addOval(Rect(Offset(0f, y), nr))
                cut.addOval(Rect(Offset(size.width, y), nr))
            }
        }
        val result = Path.combine(PathOperation.Difference, base, cut)
        return Outline.Generic(result)
    }
}
