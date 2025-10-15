package com.shivas.finance.navigator.data.database

import androidx.room.Database
import androidx.room.Room
import androidx.room.TypeConverters
import android.content.Context
import com.shivas.finance.navigator.data.database.dao.StockPredictionDao
import com.shivas.finance.navigator.data.database.dao.WinLossRecordDao
import com.shivas.finance.navigator.data.model.StockPrediction
import com.shivas.finance.navigator.data.model.WinLossRecord

@Database(
    entities = [StockPrediction::class, WinLossRecord::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    
    abstract fun stockPredictionDao(): StockPredictionDao
    abstract fun winLossRecordDao(): WinLossRecordDao
    
    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null
        
        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "finance_navigator_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}