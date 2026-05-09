package com.example.printfixmobile.data.repository

import com.example.printfixmobile.data.local.dao.ProcessingRecordDao
import com.example.printfixmobile.data.local.entities.toDomain
import com.example.printfixmobile.data.local.entities.toEntity
import com.example.printfixmobile.domain.models.ProcessingRecord
import com.example.printfixmobile.domain.repository.ProcessingHistoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ProcessingHistoryRepositoryImpl(
    private val dao: ProcessingRecordDao
) : ProcessingHistoryRepository {
    override fun getAllRecords(): Flow<List<ProcessingRecord>> {
        return dao.getAllRecords().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun saveRecord(record: ProcessingRecord): Long {
        return dao.insertRecord(record.toEntity())
    }

    override suspend fun updateRecord(record: ProcessingRecord) {
        dao.updateRecord(record.toEntity())
    }

    override suspend fun clearHistory() {
        dao.deleteAllRecords()
    }

    override suspend fun deleteRecords(ids: List<Long>) {
        dao.deleteRecords(ids)
    }
}
