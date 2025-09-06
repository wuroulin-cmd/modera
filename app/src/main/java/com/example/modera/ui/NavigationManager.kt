package com.example.modera.ui

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import javax.inject.Inject
import dagger.hilt.android.components.SingletonComponent
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow

@Singleton
class NavigationManager @Inject constructor(){
    private val _navigationEvents = MutableSharedFlow<String>()
    val navigationEvents = _navigationEvents.asSharedFlow()

    suspend fun navigateTo(route: String) {
        _navigationEvents.emit(route)
    }
}

// Provide NavigationManager in DI
@Module
@InstallIn(SingletonComponent::class)
object NavigationModule {
    @Provides
    @Singleton
    fun provideNavigationManager(): NavigationManager {
        return NavigationManager()
    }
}