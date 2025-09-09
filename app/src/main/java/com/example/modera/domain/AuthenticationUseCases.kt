package com.example.modera.domain

import com.example.modera.data.User
import javax.inject.Inject

interface AuthenticationUseCases {
    suspend fun login(email: String, password: String): Result<User>
    suspend fun register(email: String, password: String, user: User): Result<User>
    suspend fun loginWithGoogle(idToken: String): Result<User>
    suspend fun logout(): Result<Unit>
    suspend fun getCurrentUser(): User?
}

class AuthenticationUseCasesImpl @Inject constructor(
    private val userRepository: UserRepository
) : AuthenticationUseCases {

    override suspend fun login(email: String, password: String): Result<User> {
        return userRepository.loginWithEmail(email, password)
    }

    override suspend fun register(email: String, password: String, user: User): Result<User> {
        return userRepository.registerWithEmail(email, password, user)
    }

    override suspend fun loginWithGoogle(idToken: String): Result<User> {
        return userRepository.loginWithGoogle(idToken)
    }

    override suspend fun logout(): Result<Unit> {
        return userRepository.logout()
    }

    override suspend fun getCurrentUser(): User? {
        return userRepository.getCurrentUser()
    }
}
