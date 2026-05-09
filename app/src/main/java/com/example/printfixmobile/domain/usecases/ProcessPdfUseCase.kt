package com.example.printfixmobile.domain.usecases

import android.net.Uri
import com.example.printfixmobile.domain.models.PrinterProfile
import com.example.printfixmobile.domain.models.ProcessingRecord
import com.example.printfixmobile.domain.models.ProcessingStatus
import com.example.printfixmobile.domain.repository.ProcessingHistoryRepository
import com.example.printfixmobile.pdf.PdfProcessor
import java.io.File

class ProcessPdfUseCase(
    private val pdfProcessor: PdfProcessor,
    private val historyRepository: ProcessingHistoryRepository
) {
    suspend operator fun invoke(
        inputUri: Uri,
        fileName: String,
        profile: PrinterProfile
    ): Result<File> {
        val recordId = historyRepository.saveRecord(
            ProcessingRecord(
                fileName = fileName,
                correctionMode = if (profile.reversePages) "Reverse" else "Normal",
                profileName = profile.name,
                status = ProcessingStatus.PROCESSING
            )
        )

        val outputFileName = "${fileName.removeSuffix(".pdf")}_printfix_corrected.pdf"
        val resultFile = pdfProcessor.processPdf(inputUri, profile, outputFileName)

        return if (resultFile != null) {
            historyRepository.updateRecord(
                ProcessingRecord(
                    id = recordId,
                    fileName = fileName,
                    correctionMode = if (profile.reversePages) "Reverse" else "Normal",
                    profileName = profile.name,
                    status = ProcessingStatus.COMPLETED,
                    outputUri = resultFile.absolutePath
                )
            )
            Result.success(resultFile)
        } else {
            historyRepository.updateRecord(
                ProcessingRecord(
                    id = recordId,
                    fileName = fileName,
                    correctionMode = if (profile.reversePages) "Reverse" else "Normal",
                    profileName = profile.name,
                    status = ProcessingStatus.FAILED
                )
            )
            Result.failure(Exception("PDF processing failed"))
        }
    }
}
