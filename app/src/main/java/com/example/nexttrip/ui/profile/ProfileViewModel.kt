package com.example.nexttrip.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nexttrip.data.repository.AuthRepository
import com.example.nexttrip.data.repository.SettingsRepository
import com.example.nexttrip.data.repository.ThemeMode
import com.example.nexttrip.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProfileUiState(
    val loading: Boolean = true,
    val loadFailed: Boolean = false,
    val name: String = "",
    val phone: String = "",
    val email: String = "",
    val saving: Boolean = false,
    val message: String? = null,
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val auth: AuthRepository,
    private val users: UserRepository,
    private val settings: SettingsRepository,
) : ViewModel() {
    private val _state = MutableStateFlow(ProfileUiState())
    val state: StateFlow<ProfileUiState> = _state

    val themeMode: StateFlow<ThemeMode> =
        settings.themeMode.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ThemeMode.System)

    init { load() }

    fun load() {
        _state.update { it.copy(loading = true, loadFailed = false) }
        viewModelScope.launch {
            users.getProfile().fold(
                onSuccess = { p -> _state.update { it.copy(loading = false, name = p.name, phone = p.phone, email = p.email) } },
                onFailure = { _state.update { it.copy(loading = false, loadFailed = true) } },
            )
        }
    }

    fun setName(v: String) = _state.update { it.copy(name = v, message = null) }
    fun setPhone(v: String) = _state.update { it.copy(phone = v.filter(Char::isDigit).take(10), message = null) }

    /** Name required; phone optional but must be a valid 10-digit number when given. */
    fun validationError(s: ProfileUiState): String? = when {
        s.name.isBlank() -> "Enter your name"
        s.phone.isNotEmpty() && !Regex("^[6-9][0-9]{9}$").matches(s.phone) -> "Enter 10 digits starting with 6-9"
        else -> null
    }

    fun save() {
        val s = _state.value
        if (s.saving || validationError(s) != null) return
        _state.update { it.copy(saving = true, message = null) }
        viewModelScope.launch {
            users.updateProfile(s.name.trim(), s.phone).fold(
                onSuccess = { _state.update { it.copy(saving = false, message = "Profile saved") } },
                onFailure = { _state.update { it.copy(saving = false, message = "Could not save. Try again") } },
            )
        }
    }

    fun messageShown() = _state.update { it.copy(message = null) }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { settings.setThemeMode(mode) }
    }

    // Auth is already signed out even if clearing the credential state failed, so always leave.
    fun signOut(onDone: () -> Unit) {
        viewModelScope.launch {
            auth.signOut()
            onDone()
        }
    }
}
