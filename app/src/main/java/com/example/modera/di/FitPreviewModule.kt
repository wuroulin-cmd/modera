package com.example.modera.di

import com.example.modera.data.FitPreviewRepositoryImpl
import com.example.modera.domain.FitPreviewRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class FitPreviewModule {

    @Binds
    @Singleton
    abstract fun bindFitPreviewRepository(
        fitPreviewRepositoryImpl: FitPreviewRepositoryImpl
    ): FitPreviewRepository
}