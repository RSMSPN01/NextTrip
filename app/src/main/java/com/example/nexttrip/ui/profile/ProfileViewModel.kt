package com.example.nexttrip.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nexttrip.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(private val repo: AuthRepository) : ViewModel() {
    // Auth is already signed out even if clearing the credential state failed, so always leave.
    fun signOut(onDone: () -> Unit) {
        viewModelScope.launch {
            repo.signOut()
            onDone()
        }
    }
}
