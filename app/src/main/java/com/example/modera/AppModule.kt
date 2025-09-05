package com.example.modera

import com.example.modera.data.UserRepositoryImpl
import com.example.modera.domain.AuthenticationUseCases
import com.example.modera.domain.ProfileUseCases
import com.example.modera.domain.UserRepository
import com.example.modera.domain.ValidationUseCases
import com.example.modera.ui.NavigationManager
import com.example.modera.ui.ReviewViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindUserRepository(
        userRepositoryImpl: UserRepositoryImpl
    ): UserRepository
}

@Module
@InstallIn(SingletonComponent::class)
object UseCaseModule {

    @Provides
    @Singleton
    fun provideAuthenticationUseCases(
        userRepository: UserRepository
    ): AuthenticationUseCases {
        return AuthenticationUseCases(userRepository)
    }

    @Provides
    @Singleton
    fun provideProfileUseCases(
        userRepository: UserRepository
    ): ProfileUseCases {
        return ProfileUseCases(userRepository)
    }

    @Provides
    @Singleton
    fun provideValidationUseCases(): ValidationUseCases {
        return ValidationUseCases()
    }
}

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

@Module
@InstallIn(SingletonComponent::class)
object NavigationModule {
    @Provides
    @Singleton
    fun provideNavigationManager(): NavigationManager {
        return NavigationManager()
    }
}