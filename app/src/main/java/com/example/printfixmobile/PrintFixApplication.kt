package com.example.printfixmobile

import android.app.Application
import androidx.room.Room
import com.example.printfixmobile.data.local.AppDatabase
import com.example.printfixmobile.data.local.DataStoreManager
import com.example.printfixmobile.data.repository.PrinterProfileRepositoryImpl
import com.example.printfixmobile.data.repository.ProcessingHistoryRepositoryImpl
import com.example.printfixmobile.domain.repository.PrinterProfileRepository
import com.example.printfixmobile.domain.repository.ProcessingHistoryRepository
import com.example.printfixmobile.pdf.PdfProcessor
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

class PrintFixApplication : Application() {

    lateinit var database: AppDatabase
    lateinit var printerProfileRepository: PrinterProfileRepository
    lateinit var processingHistoryRepository: ProcessingHistoryRepository
    lateinit var pdfProcessor: PdfProcessor
    lateinit var dataStoreManager: DataStoreManager

    override fun onCreate() {
        super.onCreate()
        
        database = Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            AppDatabase.DATABASE_NAME
        ).build()

        printerProfileRepository = PrinterProfileRepositoryImpl(database.printerProfileDao())
        processingHistoryRepository = ProcessingHistoryRepositoryImpl(database.processingRecordDao())
        pdfProcessor = PdfProcessor(this)
        dataStoreManager = DataStoreManager(this)
    }
}
