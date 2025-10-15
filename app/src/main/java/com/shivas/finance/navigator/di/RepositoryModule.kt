package com.shivas.finance.navigator.di

import com.shivas.finance.navigator.data.repository.NewsRepository
import com.shivas.finance.navigator.data.repository.PredictionRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {
    
    @Provides
    @Singleton
    fun provideNewsRepository(
        newsRepository: NewsRepository
    ): NewsRepository = newsRepository
    
    @Provides
    @Singleton
    fun providePredictionRepository(
        predictionRepository: PredictionRepository
    ): PredictionRepository = predictionRepository
}