package com.example.nexttrip.ui.profile

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.nexttrip.ui.StateView
import com.example.nexttrip.ui.components.NtMessageCard
import com.example.nexttrip.ui.theme.NextTripTheme
import com.example.nexttrip.ui.screens.ProfileScreen as ProfileContent

@Composable
fun ProfileScreen(onLogout: () -> Unit, viewModel: ProfileViewModel = hiltViewModel()) {
    val s by viewModel.state.collectAsStateWithLifecycle()
    val theme by viewModel.themeMode.collectAsStateWithLifecycle()
    var message by remember { mutableStateOf<String?>(null) }
    val error = viewModel.validationError(s)

    LaunchedEffect(s.message) { s.message?.let { message = it } }

    Box(Modifier.fillMaxSize().background(NextTripTheme.colors.bg)) {
        if (s.loading) {
            StateView()
        } else {
            ProfileContent(
                name = s.name,
                phone = s.phone,
                email = s.email,
                themeMode = theme,
                saving = s.saving,
                onName = viewModel::setName,
                onPhone = viewModel::setPhone,
                onThemeMode = viewModel::setThemeMode,
                onSave = { if (error != null) message = error else viewModel.save() },
                onLogout = { viewModel.signOut(onLogout) },
            )
        }
    }

    message?.let { NtMessageCard("Heads up", it, { message = null }) }
    // Fields stay empty after a failed load and Save is blocked by validation, so dismissing is safe.
    if (s.loadFailed) NtMessageCard("Heads up", "Could not load your profile.", viewModel::load, "Retry")
}
