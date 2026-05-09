package com.example.printfixmobile.domain.repository

import com.example.printfixmobile.domain.models.ProcessingRecord
import kotlinx.coroutines.flow.Flow

interface ProcessingHistoryRepository {
    fun getAllRecords(): Flow<List<ProcessingRecord>>
    suspend fun saveRecord(record: ProcessingRecord): Long
    suspend fun updateRecord(record: ProcessingRecord)
    suspend fun clearHistory()
    suspend fun deleteRecords(ids: List<Long>)
}
