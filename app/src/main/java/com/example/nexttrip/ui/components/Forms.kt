package com.example.nexttrip.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nexttrip.ui.theme.NextTripDark
import com.example.nexttrip.ui.theme.NextTripTheme
import com.example.nexttrip.ui.theme.NextTripYellow
import com.example.nexttrip.ui.theme.Sora

/** Labelled text field in the NextTrip style. */
@Composable
fun NtField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    leadingIcon: ImageVector? = null,
    prefix: String? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    password: Boolean = false,
    readOnly: Boolean = false,
    enabled: Boolean = true,
) {
    val c = NextTripTheme.colors
    Column(modifier) {
        Text(label, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = c.muted)
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth().padding(top = 6.dp).heightIn(min = 56.dp).semantics { contentDescription = label },
            singleLine = true,
            readOnly = readOnly,
            enabled = enabled,
            shape = RoundedCornerShape(16.dp),
            placeholder = { Text(placeholder, color = c.muted) },
            leadingIcon = leadingIcon?.let { { Icon(it, contentDescription = null) } },
            prefix = prefix?.let { { Text(it, color = c.text, fontWeight = FontWeight.Medium) } },
            keyboardOptions = KeyboardOptions(keyboardType = if (password) KeyboardType.Password else keyboardType),
            visualTransformation = if (password) PasswordVisualTransformation() else VisualTransformation.None,
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = c.text, unfocusedTextColor = c.text, disabledTextColor = c.muted,
                focusedContainerColor = c.surface, unfocusedContainerColor = c.surface, disabledContainerColor = c.surface,
                focusedBorderColor = c.accentText, unfocusedBorderColor = c.line, disabledBorderColor = c.line,
                cursorColor = c.accentText,
                focusedLeadingIconColor = c.muted, unfocusedLeadingIconColor = c.muted, disabledLeadingIconColor = c.muted,
            ),
        )
    }
}

@Composable
fun OutlineButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, leading: (@Composable () -> Unit)? = null) {
    val c = NextTripTheme.colors
    val shape = RoundedCornerShape(28.dp)
    Row(
        modifier.height(56.dp).clip(shape).background(c.surface).border(1.dp, c.line, shape)
            .clickable(role = Role.Button, onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
    ) {
        leading?.invoke()
        Text(text, style = TextStyle(fontFamily = Sora, fontWeight = FontWeight.SemiBold, fontSize = 16.sp), color = c.text)
    }
}

@Composable
fun Avatar(initial: String, size: Dp, modifier: Modifier = Modifier) {
    val c = NextTripTheme.colors
    Box(modifier.size(size).background(c.accent, CircleShape), contentAlignment = Alignment.Center) {
        Text(
            initial.take(1).uppercase(),
            style = TextStyle(fontFamily = Sora, fontWeight = FontWeight.Bold, fontSize = (size.value * 0.4f).sp),
            color = c.onAccent,
        )
    }
}

/** Seats > Passengers > Payment. [current] is 0, 1 or 2. */
@Composable
fun StepIndicator(current: Int, modifier: Modifier = Modifier) {
    val c = NextTripTheme.colors
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf("Seats", "Passengers", "Payment").forEachIndexed { i, label ->
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp)).background(if (i <= current) c.accent else c.surface2))
                Text(label, fontSize = 12.sp, fontWeight = if (i == current) FontWeight.SemiBold else FontWeight.Normal, color = if (i <= current) c.text else c.muted)
            }
        }
    }
}

/** The NextTrip app mark, drawn in code (1024-unit grid). */
@Composable
fun NextTripLogo(logoSize: Dp, modifier: Modifier = Modifier) {
    Canvas(modifier.size(logoSize).semantics { contentDescription = "NextTrip logo" }) {
        val s = size.width / 1024f
        drawRoundRect(NextTripDark, Offset.Zero, Size(1024f * s, 1024f * s), CornerRadius(230f * s))
        val n = Path().apply {
            moveTo(268f * s, 740f * s); lineTo(268f * s, 268f * s); lineTo(755f * s, 755f * s); lineTo(755f * s, 268f * s)
        }
        drawPath(n, Color.White, style = Stroke(135f * s, cap = StrokeCap.Round, join = StrokeJoin.Round))
        val dashes = Path().apply {
            moveTo(268f * s, 330f * s); lineTo(268f * s, 700f * s)
            moveTo(300f * s, 295f * s); lineTo(755f * s, 750f * s)
            moveTo(755f * s, 330f * s); lineTo(755f * s, 700f * s)
        }
        drawPath(dashes, NextTripDark, style = Stroke(22f * s, pathEffect = PathEffect.dashPathEffect(floatArrayOf(58f * s, 46f * s))))
        drawCircle(NextTripYellow, 77f * s, Offset(269f * s, 761f * s))
        val chevron = Path().apply { moveTo(645f * s, 306f * s); lineTo(755f * s, 185f * s); lineTo(865f * s, 306f * s) }
        drawPath(chevron, NextTripYellow, style = Stroke(62f * s, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

enum class NavTab(val label: String, val icon: ImageVector) {
    Home("Home", Icons.Filled.Home),
    Bookings("Bookings", Icons.Filled.ConfirmationNumber),
    Profile("Profile", Icons.Filled.Person),
}

/** Floating pill bottom bar on a solid background. Put it in your main scaffold, overlaying the content. */
@Composable
fun NextTripBottomBar(selected: NavTab, onSelect: (NavTab) -> Unit, modifier: Modifier = Modifier) {
    val c = NextTripTheme.colors
    val shape = RoundedCornerShape(32.dp)
    Box(
        modifier.fillMaxWidth()
            .background(c.bg)                                   // solid, nothing shows through
            .pointerInput(Unit) { detectTapGestures { } }       // swallows taps, no misclicks
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Row(
            Modifier.fillMaxWidth().height(64.dp)
                .clip(shape).background(c.surface2).border(1.dp, c.line, shape).padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceAround,
        ) {
            NavTab.entries.forEach { tab ->
                val on = tab == selected
                Row(
                    Modifier.heightIn(min = 44.dp).clip(RoundedCornerShape(22.dp))
                        .background(if (on) c.accent else Color.Transparent)
                        .clickable(role = Role.Tab) { onSelect(tab) }
                        .padding(horizontal = if (on) 18.dp else 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(tab.icon, contentDescription = if (on) null else tab.label, tint = if (on) c.onAccent else c.muted)
                    if (on) Text(tab.label, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = c.onAccent)
                }
            }
        }
    }
}
