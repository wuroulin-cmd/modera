package com.example.modera.domain

import javax.inject.Inject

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