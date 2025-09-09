package com.example.modera.domain

import com.example.modera.data.User
import com.example.modera.data.UserPreferences
import javax.inject.Inject
import com.example.modera.data.Product

class ProfileUseCases @Inject constructor(
    private val userRepository: UserRepository,
    private val fitPreviewRepository: FitPreviewRepository
) {
    suspend fun getProductDetails(productId: String): Result<Product> {
        return fitPreviewRepository.getProductDetails(productId)
    }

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