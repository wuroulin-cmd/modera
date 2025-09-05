package com.example.modera.domain

import com.example.modera.data.User
import com.example.modera.data.UserPreferences
import kotlinx.coroutines.flow.Flow

interface UserRepository {
    // Authentication
    suspend fun loginWithEmail(email: String, password: String): Result<User>
    suspend fun registerWithEmail(email: String, password: String, user: User): Result<User>
    suspend fun loginWithGoogle(idToken: String): Result<User>
    suspend fun logout(): Result<Unit>
    suspend fun getCurrentUser(): User?
    fun isUserLoggedIn(): Flow<Boolean>

    // User CRUD Operations
    suspend fun createUser(user: User): Result<User>
    suspend fun getUserById(userId: String): Result<User>
    suspend fun updateUser(user: User): Result<User>
    suspend fun deleteUser(userId: String): Result<Unit>

    // User Preferences
    suspend fun getUserPreferences(userId: String): Result<UserPreferences>
    suspend fun updateUserPreferences(userId: String, preferences: UserPreferences): Result<UserPreferences>

    // Local Preferences
    suspend fun saveUserSession(user: User)
    suspend fun clearUserSession()
    suspend fun getUserSession(): User?
}