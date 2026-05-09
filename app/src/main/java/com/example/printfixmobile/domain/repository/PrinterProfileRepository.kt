package com.example.printfixmobile.domain.repository

import com.example.printfixmobile.domain.models.PrinterProfile
import kotlinx.coroutines.flow.Flow

interface PrinterProfileRepository {
    fun getAllProfiles(): Flow<List<PrinterProfile>>
    suspend fun getProfileById(id: Long): PrinterProfile?
    suspend fun saveProfile(profile: PrinterProfile): Long
    suspend fun deleteProfile(profile: PrinterProfile)
}
