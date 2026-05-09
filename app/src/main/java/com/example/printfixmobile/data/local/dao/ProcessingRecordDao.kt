package com.example.printfixmobile.data.local.dao

import androidx.room.*
import com.example.printfixmobile.data.local.entities.ProcessingRecordEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ProcessingRecordDao {
    @Query("SELECT * FROM processing_history ORDER BY timestamp DESC")
    fun getAllRecords(): Flow<List<ProcessingRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecord(record: ProcessingRecordEntity): Long

    @Update
    suspend fun updateRecord(record: ProcessingRecordEntity)

    @Query("DELETE FROM processing_history")
    suspend fun deleteAllRecords()

    @Query("DELETE FROM processing_history WHERE id IN (:ids)")
    suspend fun deleteRecords(ids: List<Long>)
}
