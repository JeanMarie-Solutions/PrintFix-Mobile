package com.example.printfixmobile.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.printfixmobile.domain.models.DuplexMode
import com.example.printfixmobile.domain.models.PrinterProfile

@Entity(tableName = "printer_profiles")
data class PrinterProfileEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val reversePages: Boolean,
    val duplexMode: DuplexMode,
    val bookletMode: Boolean,
    val autoPrint: Boolean
)

fun PrinterProfileEntity.toDomain() = PrinterProfile(
    id = id,
    name = name,
    reversePages = reversePages,
    duplexMode = duplexMode,
    bookletMode = bookletMode,
    autoPrint = autoPrint
)

fun PrinterProfile.toEntity() = PrinterProfileEntity(
    id = id,
    name = name,
    reversePages = reversePages,
    duplexMode = duplexMode,
    bookletMode = bookletMode,
    autoPrint = autoPrint
)
