package com.example.nexttrip.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nexttrip.data.repository.ThemeMode
import com.example.nexttrip.ui.components.Avatar
import com.example.nexttrip.ui.components.NextTripButton
import com.example.nexttrip.ui.components.NtChip
import com.example.nexttrip.ui.components.NtField
import com.example.nexttrip.ui.components.OutlineButton
import com.example.nexttrip.ui.theme.NextTripTheme
import com.example.nexttrip.ui.theme.Sora

/** The bottom bar lives in the main scaffold. */
@Composable
fun ProfileScreen(
    name: String,
    phone: String,
    email: String,
    themeMode: ThemeMode,
    saving: Boolean,
    onName: (String) -> Unit,
    onPhone: (String) -> Unit,
    onThemeMode: (ThemeMode) -> Unit,
    onSave: () -> Unit,
    onLogout: () -> Unit,
) {
    val c = NextTripTheme.colors
    Column(
        Modifier.fillMaxSize().background(c.bg).statusBarsPadding().imePadding().verticalScroll(rememberScrollState())
            .padding(start = 20.dp, end = 20.dp, top = 32.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Avatar(name.ifBlank { email }, 88.dp)
        Text(name.ifBlank { "Your profile" }, style = TextStyle(fontFamily = Sora, fontWeight = FontWeight.Bold, fontSize = 24.sp), color = c.text)
        Text(email, fontSize = 14.sp, color = c.muted)
        NtField("Name", name, onName, Modifier.padding(top = 8.dp))
        NtField("Phone", phone, onPhone, keyboardType = KeyboardType.Phone, placeholder = "+91 98765 43210")
        NtField("Email (cannot be changed)", email, {}, leadingIcon = Icons.Filled.Lock, enabled = false)
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Theme", style = TextStyle(fontFamily = Sora, fontWeight = FontWeight.SemiBold, fontSize = 16.sp), color = c.text)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ThemeMode.entries.forEach { m -> NtChip(m.name, m == themeMode, { onThemeMode(m) }) }
            }
        }
        NextTripButton(if (saving) "Saving…" else "Save changes", onSave, Modifier.fillMaxWidth(), enabled = !saving)
        OutlineButton(
            "Log out", onLogout, Modifier.fillMaxWidth(),
            leading = { Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = c.text) },
        )
    }
}

@Preview(showBackground = true, heightDp = 844, widthDp = 390)
@Composable
private fun ProfileDark() = NextTripTheme(true) { ProfileScreen("Aarav Mehta", "+91 98765 43210", "aarav@example.com", ThemeMode.Dark, false, {}, {}, {}, {}, {}) }

@Preview(showBackground = true, heightDp = 844, widthDp = 390)
@Composable
private fun ProfileLight() = NextTripTheme(false) { ProfileScreen("Aarav Mehta", "+91 98765 43210", "aarav@example.com", ThemeMode.Light, false, {}, {}, {}, {}, {}) }
