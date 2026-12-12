package com.example.nexttrip.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nexttrip.data.repository.AuthRepository
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface AuthUiState {
    data object Idle : AuthUiState
    data object Loading : AuthUiState
    data object Success : AuthUiState
    data class Error(val message: String) : AuthUiState
}

@HiltViewModel
class AuthViewModel @Inject constructor(private val repo: AuthRepository) : ViewModel() {
    private val _state = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val state: StateFlow<AuthUiState> = _state.asStateFlow()

    fun signIn(email: String, password: String) = run { repo.signIn(email.trim(), password) }
    fun signUp(name: String, email: String, password: String) =
        run { repo.signUp(name.trim(), email.trim(), password) }
    fun signInWithGoogle(idToken: String) = run { repo.signInWithGoogle(idToken) }

    fun showError(message: String) { _state.value = AuthUiState.Error(message) }
    fun reset() { _state.value = AuthUiState.Idle }

    private fun run(call: suspend () -> Result<Unit>) {
        if (_state.value == AuthUiState.Loading) return
        _state.value = AuthUiState.Loading
        viewModelScope.launch {
            _state.value = call().fold(
                onSuccess = { AuthUiState.Success },
                onFailure = { AuthUiState.Error(it.toMessage()) },
            )
        }
    }
}

private fun Throwable.toMessage() = when (this) {
    is FirebaseNetworkException -> "No internet connection"
    is FirebaseAuthWeakPasswordException -> "Password is too weak"
    is FirebaseAuthUserCollisionException -> "Email already in use"
    is FirebaseAuthInvalidUserException,
    is FirebaseAuthInvalidCredentialsException -> "Wrong email or password"
    else -> "Something went wrong. Try again"
}
