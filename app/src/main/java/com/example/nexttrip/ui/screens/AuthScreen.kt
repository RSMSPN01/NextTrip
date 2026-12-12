package com.example.nexttrip.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nexttrip.ui.components.NextTripButton
import com.example.nexttrip.ui.components.NextTripLogo
import com.example.nexttrip.ui.components.NtField
import com.example.nexttrip.ui.components.OutlineButton
import com.example.nexttrip.ui.theme.NextTripTheme
import com.example.nexttrip.ui.theme.Sora

/** One screen for both log in and sign up ([isSignUp] adds the name field and changes the copy). */
@Composable
fun AuthScreen(
    isSignUp: Boolean,
    name: String,
    email: String,
    password: String,
    onName: (String) -> Unit,
    onEmail: (String) -> Unit,
    onPassword: (String) -> Unit,
    onSubmit: () -> Unit,
    onGoogle: () -> Unit,
    onSwitchMode: () -> Unit,
    loading: Boolean = false,
    error: String? = null,
) {
    val c = NextTripTheme.colors
    Column(
        Modifier.fillMaxSize().background(c.bg).statusBarsPadding().imePadding()
            .verticalScroll(rememberScrollState()).padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        NextTripLogo(64.dp)
        Text(
            if (isSignUp) "Create account" else "Welcome back", Modifier.padding(top = 20.dp),
            style = TextStyle(fontFamily = Sora, fontWeight = FontWeight.Bold, fontSize = 28.sp), color = c.text,
        )
        Text(
            if (isSignUp) "Join NextTrip to book your first trip." else "Sign in to book your next trip.",
            Modifier.padding(top = 6.dp), fontSize = 14.sp, color = c.muted,
        )
        Column(Modifier.padding(top = 28.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            if (isSignUp) NtField("Full name", name, onName, leadingIcon = Icons.Filled.Person, placeholder = "Your name")
            NtField("Email", email, onEmail, leadingIcon = Icons.Filled.Email, placeholder = "you@example.com", keyboardType = KeyboardType.Email)
            NtField("Password", password, onPassword, leadingIcon = Icons.Filled.Lock, placeholder = "At least 6 characters", password = true)
        }
        if (error != null) {
            Text(error, Modifier.fillMaxWidth().padding(top = 12.dp), fontSize = 13.sp, color = c.text, fontWeight = FontWeight.Medium)
        }
        NextTripButton(
            if (loading) "Please wait…" else if (isSignUp) "Sign up" else "Log in",
            onSubmit, Modifier.fillMaxWidth().padding(top = 24.dp), enabled = !loading,
        )
        Row(Modifier.fillMaxWidth().padding(vertical = 20.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(Modifier.weight(1f).height(1.dp).background(c.line))
            Text("or", fontSize = 13.sp, color = c.muted)
            Box(Modifier.weight(1f).height(1.dp).background(c.line))
        }
        OutlineButton(
            "Continue with Google", onGoogle, Modifier.fillMaxWidth(),
            leading = {
                Box(Modifier.size(24.dp).background(c.surface2, CircleShape), contentAlignment = Alignment.Center) {
                    Text("G", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = c.text)
                }
            },
        )
        Spacer(Modifier.height(24.dp))
        Row {
            Text(if (isSignUp) "Already have an account? " else "New to NextTrip? ", fontSize = 14.sp, color = c.muted)
            Text(
                if (isSignUp) "Log in" else "Sign up",
                Modifier.clickable(onClick = onSwitchMode),
                fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = c.accentText,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Preview(showBackground = true, heightDp = 844, widthDp = 390)
@Composable
private fun LoginDark() = NextTripTheme(true) { AuthScreen(false, "", "aarav@example.com", "password", {}, {}, {}, {}, {}, {}) }

@Preview(showBackground = true, heightDp = 844, widthDp = 390)
@Composable
private fun SignUpLight() = NextTripTheme(false) { AuthScreen(true, "Aarav", "aarav@example.com", "password", {}, {}, {}, {}, {}, {}) }
