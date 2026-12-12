package com.example.nexttrip.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nexttrip.ui.theme.NextTripTheme
import com.example.nexttrip.ui.theme.Sora

@Composable
fun BackButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val c = NextTripTheme.colors
    Box(
        modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(c.surface)
            .border(1.dp, c.line, CircleShape)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = c.text)
    }
}

@Composable
fun NextTripButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val c = NextTripTheme.colors
    Box(
        modifier
            .height(56.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(if (enabled) c.accent else c.surface2)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text,
            style = TextStyle(fontFamily = Sora, fontWeight = FontWeight.SemiBold, fontSize = 16.sp),
            color = if (enabled) c.onAccent else c.muted,
        )
    }
}

@Composable
fun NtChip(text: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val c = NextTripTheme.colors
    val shape = RoundedCornerShape(18.dp)
    Box(
        modifier
            .height(36.dp)
            .clip(shape)
            .background(if (selected) c.accent else c.surface)
            .border(1.dp, if (selected) c.accent else c.line, shape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text,
            fontSize = 14.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            color = if (selected) c.onAccent else c.text,
        )
    }
}

@Composable
fun NtTag(text: String, container: Color, modifier: Modifier = Modifier) {
    val c = NextTripTheme.colors
    Box(modifier.clip(RoundedCornerShape(12.dp)).background(container).padding(horizontal = 10.dp, vertical = 4.dp)) {
        Text(text, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = c.text)
    }
}

@Composable
fun DashedLine(
    modifier: Modifier = Modifier,
    color: Color = NextTripTheme.colors.muted,
    vertical: Boolean = false,
    thickness: Dp = 2.dp,
) {
    Canvas(modifier) {
        val effect = PathEffect.dashPathEffect(floatArrayOf(8.dp.toPx(), 6.dp.toPx()))
        if (vertical) {
            drawLine(color, Offset(size.width / 2, 0f), Offset(size.width / 2, size.height), thickness.toPx(), pathEffect = effect)
        } else {
            drawLine(color, Offset(0f, size.height / 2), Offset(size.width, size.height / 2), thickness.toPx(), pathEffect = effect)
        }
    }
}

@Composable
fun ScreenTitleRow(title: String, subtitle: String?, onBack: () -> Unit, modifier: Modifier = Modifier) {
    val c = NextTripTheme.colors
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        BackButton(onBack)
        androidx.compose.foundation.layout.Column {
            Text(title, style = TextStyle(fontFamily = Sora, fontWeight = FontWeight.SemiBold, fontSize = 18.sp), color = c.text)
            if (subtitle != null) Text(subtitle, fontSize = 13.sp, color = c.muted)
        }
    }
}

fun Modifier.describe(text: String): Modifier = semantics { contentDescription = text }
