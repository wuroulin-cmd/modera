package com.example.modera.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.modera.domain.AuthenticationUseCases
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val authUseCases: AuthenticationUseCases
) : ViewModel() {

    fun logout() {
        viewModelScope.launch {
            authUseCases.logout()
        }
    }

    fun deleteAccount() {
        viewModelScope.launch {
            // TODO: Implement account deletion
            authUseCases.logout()
        }
    }
}