package com.shivas.finance.navigator.di

import android.content.Context
import androidx.room.Room
import com.shivas.finance.navigator.data.database.AppDatabase
import com.shivas.finance.navigator.data.database.dao.StockPredictionDao
import com.shivas.finance.navigator.data.database.dao.WinLossRecordDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    
    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context.applicationContext,
            AppDatabase::class.java,
            "finance_navigator_database"
        )
        .fallbackToDestructiveMigration()
        .build()
    }
    
    @Provides
    fun provideStockPredictionDao(database: AppDatabase): StockPredictionDao {
        return database.stockPredictionDao()
    }
    
    @Provides
    fun provideWinLossRecordDao(database: AppDatabase): WinLossRecordDao {
        return database.winLossRecordDao()
    }
}