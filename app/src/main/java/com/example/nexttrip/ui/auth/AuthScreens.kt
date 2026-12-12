package com.example.nexttrip.ui.auth

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import com.example.nexttrip.ui.screens.AuthScreen as AuthContent

/** Log in and sign up share one screen; [isSignUp] picks the mode. */
@Composable
fun AuthScreen(
    isSignUp: Boolean,
    onSuccess: () -> Unit,
    onSwitchMode: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel(),
) {
    var name by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var formError by rememberSaveable { mutableStateOf<String?>(null) }
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    LaunchedEffect(state) { if (state is AuthUiState.Success) onSuccess() }

    AuthContent(
        isSignUp = isSignUp,
        name = name,
        email = email,
        password = password,
        onName = { name = it; formError = null },
        onEmail = { email = it; formError = null },
        onPassword = { password = it; formError = null },
        onSubmit = {
            formError = formError(isSignUp, name, email, password)
            if (formError == null) {
                if (isSignUp) viewModel.signUp(name, email, password) else viewModel.signIn(email, password)
            }
        },
        onGoogle = {
            scope.launch {
                try {
                    viewModel.signInWithGoogle(getGoogleIdToken(context))
                } catch (e: GetCredentialCancellationException) {
                    viewModel.reset()
                } catch (e: Exception) {
                    // GetCredentialException, or check() on a non-Google credential
                    viewModel.showError(if (e is GetCredentialException) "Google sign-in failed" else "Something went wrong. Try again")
                }
            }
        },
        onSwitchMode = onSwitchMode,
        loading = state is AuthUiState.Loading,
        error = formError ?: (state as? AuthUiState.Error)?.message,
    )
}

private fun formError(isSignUp: Boolean, name: String, email: String, password: String): String? = when {
    isSignUp && name.isBlank() -> "Enter your name"
    !android.util.Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() -> "Enter a valid email"
    isSignUp && password.length < 6 -> "Password must be at least 6 characters"
    password.isEmpty() -> "Enter your password"
    else -> null
}
