// File 1: domain/usecase/AuthenticationUseCases.kt
package com.example.modera.domain

import com.example.modera.data.User
import com.example.modera.data.UserPreferences
import com.example.modera.domain.Constants
import javax.inject.Inject

// All authentication-related use cases in ONE file
class AuthenticationUseCases @Inject constructor(
    private val userRepository: UserRepository
) {

    // Login with email
    suspend fun login(email: String, password: String): Result<User> {
        return userRepository.loginWithEmail(email.trim(), password)
    }

    // Register new user
    suspend fun register(
        email: String,
        password: String,
        name: String,
        age: Int,
        stylePreferences: List<String> = emptyList()
    ): Result<User> {
        val user = User(
            email = email.trim(),
            name = name.trim(),
            age = age,
            stylePreferences = stylePreferences
        )
        return userRepository.registerWithEmail(email.trim(), password, user)
    }

    // Google sign in
    suspend fun loginWithGoogle(idToken: String): Result<User> {
        return userRepository.loginWithGoogle(idToken)
    }

    // Logout
    suspend fun logout(): Result<Unit> {
        return userRepository.logout()
    }

    // Get current user
    suspend fun getCurrentUser(): User? {
        return userRepository.getCurrentUser()
    }

    fun isUserLoggedIn(): Flow<Boolean> {
        return userRepository.isUserLoggedIn()
    }
}

// File 2: domain/usecase/ProfileUseCases.kt
class ProfileUseCases @Inject constructor(
    private val userRepository: UserRepository
) {

    // Get user profile
    suspend fun getUserProfile(userId: String): Result<User> {
        return userRepository.getUserById(userId)
    }

    // Update user profile
    suspend fun updateUserProfile(user: User): Result<User> {
        return userRepository.updateUser(user)
    }

    // Delete user account
    suspend fun deleteUserAccount(userId: String): Result<Unit> {
        return userRepository.deleteUser(userId)
    }

    // Get user preferences
    suspend fun getUserPreferences(userId: String): Result<UserPreferences> {
        return userRepository.getUserPreferences(userId)
    }

    // Update user preferences
    suspend fun updateUserPreferences(userId: String, preferences: UserPreferences): Result<UserPreferences> {
        return userRepository.updateUserPreferences(userId, preferences)
    }
}

// File 3: domain/usecase/ValidationUseCases.kt
class ValidationUseCases {

    fun validateEmail(email: String): Boolean {
        return email.matches(Constants.EMAIL_PATTERN.toRegex())
    }

    fun validatePassword(password: String): Boolean {
        return password.length >= Constants.MIN_PASSWORD_LENGTH
    }

    fun validateName(name: String): Boolean {
        return name.trim().length >= 2
    }

    fun validateAge(age: String): Boolean {
        return try {
            val ageInt = age.toInt()
            ageInt in 13..120
        } catch (e: NumberFormatException) {
            false
        }
    }

    fun validateHeight(height: String): Boolean {
        return try {
            val heightInt = height.toInt()
            heightInt in 50..300 // cm
        } catch (e: NumberFormatException) {
            false
        }
    }

    fun validateWeight(weight: String): Boolean {
        return try {
            val weightInt = weight.toInt()
            weightInt in 20..500 // kg
        } catch (e: NumberFormatException) {
            false
        }
    }
}