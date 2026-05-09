package com.example.printfixmobile.data.local.dao

import androidx.room.*
import com.example.printfixmobile.data.local.entities.PrinterProfileEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PrinterProfileDao {
    @Query("SELECT * FROM printer_profiles")
    fun getAllProfiles(): Flow<List<PrinterProfileEntity>>

    @Query("SELECT * FROM printer_profiles WHERE id = :id")
    suspend fun getProfileById(id: Long): PrinterProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: PrinterProfileEntity): Long

    @Delete
    suspend fun deleteProfile(profile: PrinterProfileEntity)

    @Update
    suspend fun updateProfile(profile: PrinterProfileEntity)
}
