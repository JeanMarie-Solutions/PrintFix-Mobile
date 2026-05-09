package com.example.printfixmobile.data.repository

import com.example.printfixmobile.data.local.dao.PrinterProfileDao
import com.example.printfixmobile.data.local.entities.toDomain
import com.example.printfixmobile.data.local.entities.toEntity
import com.example.printfixmobile.domain.models.PrinterProfile
import com.example.printfixmobile.domain.repository.PrinterProfileRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class PrinterProfileRepositoryImpl(
    private val dao: PrinterProfileDao
) : PrinterProfileRepository {
    override fun getAllProfiles(): Flow<List<PrinterProfile>> {
        return dao.getAllProfiles().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun getProfileById(id: Long): PrinterProfile? {
        return dao.getProfileById(id)?.toDomain()
    }

    override suspend fun saveProfile(profile: PrinterProfile): Long {
        return dao.insertProfile(profile.toEntity())
    }

    override suspend fun deleteProfile(profile: PrinterProfile) {
        dao.deleteProfile(profile.toEntity())
    }
}
