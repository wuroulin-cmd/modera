package com.example.modera.domain

import com.example.modera.data.User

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