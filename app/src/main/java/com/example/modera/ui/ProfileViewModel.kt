package com.example.modera.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.modera.domain.Constants
import com.example.modera.domain.AuthenticationUseCases
import com.example.modera.domain.ProfileUseCases
import com.example.modera.domain.ValidationUseCases
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val profileUseCases: ProfileUseCases,
    private val authUseCases: AuthenticationUseCases
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        loadUserProfile()
        loadOrderCounts()
    }

    private fun loadUserProfile() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            authUseCases.getCurrentUser()?.let { user ->
                profileUseCases.getUserProfile(user.id)
                    .onSuccess { userData ->
                        _uiState.update {
                            it.copy(
                                user = userData,
                                isLoading = false,
                                error = null
                            )
                        }
                    }
                    .onFailure { error ->
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                error = error.message ?: Constants.Errors.NETWORK_ERROR
                            )
                        }
                    }
            } ?: run {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = Constants.Errors.AUTH_FAILED
                    )
                }
            }
        }
    }

    private fun loadOrderCounts() {
        viewModelScope.launch {
            // This would come from an OrdersUseCase in a real implementation
            val mockOrderCounts = OrderCounts(
                toPay = 2,
                toShip = 1,
                toReceive = 3,
                toRate = 1
            )
            _uiState.update { it.copy(orderCounts = mockOrderCounts) }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}