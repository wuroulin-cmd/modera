package com.example.modera.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.modera.data.User
import com.example.modera.domain.AuthenticationUseCases
import com.example.modera.domain.ValidationUseCases
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

// Combined Login/Register State
data class AuthUiState(
    val isLoading: Boolean = false,
    val isLoggedIn: Boolean = false,
    val error: String? = null,
    val user: User? = null,
    val isLoginMode: Boolean = true, // true = Login, false = Register

    // Form fields
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val name: String = "",
    val age: String = "",

    // Style preferences
    val stylePreferences: List<String> = emptyList(),

    // Validation
    val isEmailValid: Boolean = true,
    val isPasswordValid: Boolean = true,
    val isConfirmPasswordValid: Boolean = true,
    val isNameValid: Boolean = true,
    val isAgeValid: Boolean = true,
    val passwordsMatch: Boolean = true,

    // UI states
    val showPassword: Boolean = false,
    val showConfirmPassword: Boolean = false
)

// Profile Screen State with all features
data class ProfileUiState(
    val user: User = User(),
    val isLoading: Boolean = false,
    val error: String? = null,

    // Order Status Counts
    val orderCounts: OrderCounts = OrderCounts(),

    // Profile sections
    val showDeleteConfirmation: Boolean = false,
    val isEditingProfile: Boolean = false
)

data class OrderCounts(
    val toPay: Int = 0,
    val toShip: Int = 0,
    val toReceive: Int = 0,
    val toRate: Int = 0
)

// Edit Profile State
data class EditProfileUiState(
    val name: String = "",
    val age: String = "",
    val height: String = "",
    val weight: String = "",
    val bodyShape: String = "",
    val stylePreferences: List<String> = emptyList(),
    val country: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val successMessage: String? = null,
    val isNameValid: Boolean = true,
    val isAgeValid: Boolean = true,
    val isHeightValid: Boolean = true,
    val isWeightValid: Boolean = true
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authUseCases: AuthenticationUseCases,
    private val validationUseCases: ValidationUseCases
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun updateEmail(email: String) {
        _uiState.update {
            it.copy(
                email = email,
                isEmailValid = validationUseCases.validateEmail(email)
            )
        }
    }

    fun updatePassword(password: String) {
        _uiState.update {
            it.copy(
                password = password,
                isPasswordValid = validationUseCases.validatePassword(password),
                passwordsMatch = if (it.isLoginMode) true else password == it.confirmPassword
            )
        }
    }

    fun updateConfirmPassword(confirmPassword: String) {
        _uiState.update {
            it.copy(
                confirmPassword = confirmPassword,
                passwordsMatch = it.password == confirmPassword,
                isConfirmPasswordValid = confirmPassword.isNotEmpty()
            )
        }
    }

    fun updateName(name: String) {
        _uiState.update {
            it.copy(
                name = name,
                isNameValid = validationUseCases.validateName(name)
            )
        }
    }

    fun updateAge(age: String) {
        _uiState.update {
            it.copy(
                age = age,
                isAgeValid = validationUseCases.validateAge(age)
            )
        }
    }

    fun updateStylePreferences(styles: List<String>) {
        _uiState.update {
            it.copy(stylePreferences = styles)
        }
    }

    fun toggleMode() {
        _uiState.update {
            it.copy(
                isLoginMode = !it.isLoginMode,
                error = null // Clear errors when switching modes
            )
        }
    }

    fun togglePasswordVisibility() {
        _uiState.update { it.copy(showPassword = !it.showPassword) }
    }

    fun toggleConfirmPasswordVisibility() {
        _uiState.update { it.copy(showConfirmPassword = !it.showConfirmPassword) }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }

    fun login() {
        if (!validateLoginForm()) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            authUseCases.login(_uiState.value.email, _uiState.value.password)
                .onSuccess { user ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isLoggedIn = true,
                            user = user
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = error.message ?: "Login failed"
                        )
                    }
                }
        }
    }

    fun register() {
        if (!validateRegisterForm()) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            val state = _uiState.value

            // Create User object for registration
            val newUser = User(
                name = state.name,
                email = state.email,
                age = state.age.toIntOrNull() ?: 0,
                stylePreferences = state.stylePreferences,
                height = 0, // Default values - can be updated later in profile
                weight = 0,
                bodyShape = "",
                country = "",
                profileImageUrl = ""
            )

            authUseCases.register(
                email = state.email,
                password = state.password,
                user = newUser
            ).onSuccess { user ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isLoggedIn = true,
                        user = user
                    )
                }
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = error.message ?: "Registration failed"
                    )
                }
            }
        }
    }

    private fun validateLoginForm(): Boolean {
        val state = _uiState.value
        val isEmailValid = validationUseCases.validateEmail(state.email)
        val isPasswordValid = validationUseCases.validatePassword(state.password)

        _uiState.update {
            it.copy(
                isEmailValid = isEmailValid,
                isPasswordValid = isPasswordValid
            )
        }

        return isEmailValid && isPasswordValid
    }

    private fun validateRegisterForm(): Boolean {
        val state = _uiState.value
        val isEmailValid = validationUseCases.validateEmail(state.email)
        val isPasswordValid = validationUseCases.validatePassword(state.password)
        val isNameValid = validationUseCases.validateName(state.name)
        val isAgeValid = validationUseCases.validateAge(state.age)
        val passwordsMatch = state.password == state.confirmPassword

        _uiState.update {
            it.copy(
                isEmailValid = isEmailValid,
                isPasswordValid = isPasswordValid,
                isNameValid = isNameValid,
                isAgeValid = isAgeValid,
                passwordsMatch = passwordsMatch
            )
        }

        return isEmailValid && isPasswordValid && isNameValid && isAgeValid && passwordsMatch
    }
}