package com.example.modera.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.modera.domain.ProfileUseCases
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AccountDeletionViewModel @Inject constructor(
    private val profileUseCases: ProfileUseCases
) : ViewModel() {

    fun deleteAccount() {
        viewModelScope.launch {
            // TODO: Implement account deletion logic
        }
    }

    fun exportUserData() {
        viewModelScope.launch {
            // TODO: Implement data export
        }
    }
}