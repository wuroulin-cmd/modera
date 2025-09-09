package com.example.modera.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.modera.data.User
import com.example.modera.domain.Constants
import com.example.modera.domain.AuthenticationUseCases
import com.example.modera.domain.ProfileUseCases
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Profile Screen State
data class ProfileUiState(
    val user: User = User(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val orderCounts: OrderCounts = OrderCounts(),
    val showDeleteConfirmation: Boolean = false,
    val isEditingProfile: Boolean = false
)

// Order Status Counts
data class OrderCounts(
    val toPay: Int = 0,
    val toShip: Int = 0,
    val toReceive: Int = 0,
    val toRate: Int = 0
)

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

    fun toggleDeleteConfirmation() {
        _uiState.update { it.copy(showDeleteConfirmation = !it.showDeleteConfirmation) }
    }

    fun toggleEditProfile() {
        _uiState.update { it.copy(isEditingProfile = !it.isEditingProfile) }
    }

    fun deleteAccount() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            authUseCases.getCurrentUser()?.let { user ->
                profileUseCases.deleteUserAccount(user.id)
                    .onSuccess {
                        // Account deleted successfully
                        // Navigation should be handled in the UI
                    }
                    .onFailure { error ->
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                error = error.message ?: "Failed to delete account",
                                showDeleteConfirmation = false
                            )
                        }
                    }
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            authUseCases.logout()
                .onSuccess {
                    // Logout successful - navigation should be handled in UI
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(error = error.message ?: "Logout failed")
                    }
                }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }

    fun refreshProfile() {
        loadUserProfile()
        loadOrderCounts()
    }
}