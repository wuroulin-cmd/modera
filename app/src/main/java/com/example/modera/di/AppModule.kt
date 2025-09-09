package com.example.modera.di

import com.example.modera.data.FitPreviewRepositoryImpl
import com.example.modera.data.UserRepositoryImpl
import com.example.modera.domain.AuthenticationUseCases
import com.example.modera.domain.AuthenticationUseCasesImpl
import com.example.modera.domain.FitPreviewRepository
import com.example.modera.domain.ProfileUseCases
import com.example.modera.domain.UserRepository
import com.example.modera.domain.ValidationUseCases
import com.example.modera.ui.NavigationManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

// Binding repositories
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindUserRepository(
        userRepositoryImpl: UserRepositoryImpl
    ): UserRepository

    @Binds
    @Singleton
    abstract fun bindFitPreviewRepository(
        fitPreviewRepositoryImpl: FitPreviewRepositoryImpl
    ): FitPreviewRepository
}

// Providing use cases
@Module
@InstallIn(SingletonComponent::class)
object UseCaseModule {

    @Provides
    @Singleton
    fun provideAuthenticationUseCases(
        userRepository: UserRepository
    ): AuthenticationUseCases {
        return AuthenticationUseCasesImpl(userRepository)
    }

    @Provides
    @Singleton
    fun provideProfileUseCases(
        userRepository: UserRepository,
        fitPreviewRepository: FitPreviewRepository
    ): ProfileUseCases = ProfileUseCases(userRepository, fitPreviewRepository)

    @Provides
    @Singleton
    fun provideValidationUseCases(): ValidationUseCases = ValidationUseCases()
}

// Firebase dependencies
@Module
@InstallIn(SingletonComponent::class)
object FirebaseModule {

    @Provides
    @Singleton
    fun provideFirebaseAuth(): FirebaseAuth = FirebaseAuth.getInstance()

    @Provides
    @Singleton
    fun provideFirebaseFirestore(): FirebaseFirestore = FirebaseFirestore.getInstance()
}

// Navigation manager
@Module
@InstallIn(SingletonComponent::class)
object NavigationModule {

    @Provides
    @Singleton
    fun provideNavigationManager(): NavigationManager = NavigationManager()
}
