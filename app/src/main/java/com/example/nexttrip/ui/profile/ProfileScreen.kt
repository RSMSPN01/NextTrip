package com.example.nexttrip.ui.profile

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.nexttrip.ui.PlaceholderScreen

@Composable
fun ProfileScreen(onLogout: () -> Unit, viewModel: ProfileViewModel = hiltViewModel()) {
    PlaceholderScreen("Profile", "Log out" to { viewModel.signOut(onLogout) })
}
