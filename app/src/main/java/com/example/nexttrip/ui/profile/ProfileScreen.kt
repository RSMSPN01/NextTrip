package com.example.nexttrip.ui.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.nexttrip.data.repository.ThemeMode

@Composable
fun ProfileScreen(onLogout: () -> Unit, viewModel: ProfileViewModel = hiltViewModel()) {
    val s by viewModel.state.collectAsStateWithLifecycle()
    val theme by viewModel.themeMode.collectAsStateWithLifecycle()
    val error = viewModel.validationError(s)

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Profile", style = MaterialTheme.typography.headlineMedium)
        when {
            s.loading -> CircularProgressIndicator(Modifier.align(Alignment.CenterHorizontally))
            s.loadFailed -> {
                Text("Could not load your profile.")
                Button(onClick = viewModel::load) { Text("Retry") }
            }
            else -> {
                OutlinedTextField(s.name, viewModel::setName, label = { Text("Name") }, singleLine = true,
                    modifier = Modifier.fillMaxWidth())
                OutlinedTextField(s.email, {}, label = { Text("Email") }, singleLine = true, readOnly = true,
                    enabled = false, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(s.phone, viewModel::setPhone, label = { Text("Phone") }, singleLine = true,
                    isError = s.phone.isNotEmpty() && error != null && s.name.isNotBlank(),
                    supportingText = { if (s.phone.isNotEmpty() && s.name.isNotBlank()) error?.let { Text(it) } },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth())
                Button(onClick = viewModel::save, enabled = !s.saving && error == null, modifier = Modifier.fillMaxWidth()) {
                    Text(if (s.saving) "Saving…" else "Save")
                }
                s.message?.let { Text(it) }
            }
        }

        Text("Theme", style = MaterialTheme.typography.titleMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ThemeMode.entries.forEach {
                FilterChip(selected = theme == it, onClick = { viewModel.setThemeMode(it) }, label = { Text(it.name) })
            }
        }

        OutlinedButton(onClick = { viewModel.signOut(onLogout) }, modifier = Modifier.fillMaxWidth()) { Text("Log out") }
    }
}
