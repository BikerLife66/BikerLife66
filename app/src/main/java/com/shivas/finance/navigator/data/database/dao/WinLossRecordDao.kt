package com.shivas.finance.navigator.data.database.dao

import androidx.room.*
import com.shivas.finance.navigator.data.model.WinLossRecord
import kotlinx.coroutines.flow.Flow

@Dao
interface WinLossRecordDao {
    
    @Query("SELECT * FROM win_loss_records ORDER BY lastUpdated DESC LIMIT 1")
    fun getLatestRecord(): Flow<WinLossRecord?>
    
    @Query("SELECT * FROM win_loss_records ORDER BY lastUpdated DESC")
    fun getAllRecords(): Flow<List<WinLossRecord>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecord(record: WinLossRecord)
    
    @Update
    suspend fun updateRecord(record: WinLossRecord)
    
    @Delete
    suspend fun deleteRecord(record: WinLossRecord)
    
    @Query("DELETE FROM win_loss_records")
    suspend fun deleteAllRecords()
}