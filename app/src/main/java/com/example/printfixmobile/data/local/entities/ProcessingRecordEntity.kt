package com.example.printfixmobile.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.printfixmobile.domain.models.ProcessingRecord
import com.example.printfixmobile.domain.models.ProcessingStatus

@Entity(tableName = "processing_history")
data class ProcessingRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fileName: String,
    val timestamp: Long,
    val correctionMode: String,
    val profileName: String,
    val status: ProcessingStatus,
    val outputUri: String?
)

fun ProcessingRecordEntity.toDomain() = ProcessingRecord(
    id = id,
    fileName = fileName,
    timestamp = timestamp,
    correctionMode = correctionMode,
    profileName = profileName,
    status = status,
    outputUri = outputUri
)

fun ProcessingRecord.toEntity() = ProcessingRecordEntity(
    id = id,
    fileName = fileName,
    timestamp = timestamp,
    correctionMode = correctionMode,
    profileName = profileName,
    status = status,
    outputUri = outputUri
)
