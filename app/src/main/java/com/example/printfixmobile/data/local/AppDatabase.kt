package com.example.printfixmobile.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.printfixmobile.data.local.dao.PrinterProfileDao
import com.example.printfixmobile.data.local.dao.ProcessingRecordDao
import com.example.printfixmobile.data.local.entities.PrinterProfileEntity
import com.example.printfixmobile.data.local.entities.ProcessingRecordEntity

@Database(
    entities = [PrinterProfileEntity::class, ProcessingRecordEntity::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun printerProfileDao(): PrinterProfileDao
    abstract fun processingRecordDao(): ProcessingRecordDao

    companion object {
        const val DATABASE_NAME = "printfix_db"
    }
}
