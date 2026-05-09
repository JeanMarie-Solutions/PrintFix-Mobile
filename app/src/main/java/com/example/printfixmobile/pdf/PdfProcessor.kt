package com.example.printfixmobile.pdf

import android.content.Context
import android.net.Uri
import com.example.printfixmobile.domain.models.PrinterProfile
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.pdmodel.PDPage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

class PdfProcessor(private val context: Context) {

    init {
        // Initialize PDFBox for Android
        PDFBoxResourceLoader.init(context)
    }

    suspend fun processPdf(
        inputUri: Uri,
        profile: PrinterProfile,
        outputFileName: String
    ): File? = withContext(Dispatchers.IO) {
        var sourceDoc: PDDocument? = null
        var targetDoc: PDDocument? = null
        try {
            context.contentResolver.openInputStream(inputUri)?.use { inputStream ->
                sourceDoc = PDDocument.load(inputStream)
                targetDoc = PDDocument()
                
                val src = sourceDoc!!
                val dest = targetDoc!!

                if (profile.reversePages) {
                    val pageCount = src.numberOfPages
                    for (i in pageCount - 1 downTo 0) {
                        dest.importPage(src.getPage(i))
                    }
                } else if (profile.bookletMode) {
                    val pageCount = src.numberOfPages
                    val totalPages = if (pageCount % 4 == 0) pageCount else pageCount + (4 - pageCount % 4)
                    
                    for (i in 0 until totalPages / 2) {
                        val p1Index = totalPages - 1 - i
                        val p2Index = i
                        
                        if (i % 2 == 0) {
                            // Sheet Front: [Last, First]
                            if (p1Index < pageCount) dest.importPage(src.getPage(p1Index)) else dest.addPage(PDPage())
                            if (p2Index < pageCount) dest.importPage(src.getPage(p2Index)) else dest.addPage(PDPage())
                        } else {
                            // Sheet Back: [First+1, Last-1]
                            if (p2Index < pageCount) dest.importPage(src.getPage(p2Index)) else dest.addPage(PDPage())
                            if (p1Index < pageCount) dest.importPage(src.getPage(p1Index)) else dest.addPage(PDPage())
                        }
                    }
                } else {
                    for (i in 0 until src.numberOfPages) {
                        dest.importPage(src.getPage(i))
                    }
                }
                
                val outputFile = File(context.cacheDir, outputFileName)
                dest.save(outputFile)
                return@withContext outputFile
            }
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            sourceDoc?.close()
            targetDoc?.close()
        }
        null
    }
}
