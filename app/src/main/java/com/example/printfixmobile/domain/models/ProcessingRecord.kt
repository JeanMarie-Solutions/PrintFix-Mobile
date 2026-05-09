package com.example.printfixmobile.domain.models

data class ProcessingRecord(
    val id: Long = 0,
    val fileName: String,
    val timestamp: Long = System.currentTimeMillis(),
    val correctionMode: String,
    val profileName: String,
    val status: ProcessingStatus,
    val outputUri: String? = null
)

enum class ProcessingStatus {
    PENDING, PROCESSING, COMPLETED, FAILED, SHARED
}
