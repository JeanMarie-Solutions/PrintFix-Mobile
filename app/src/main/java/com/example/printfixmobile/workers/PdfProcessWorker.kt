package com.example.printfixmobile.workers

import android.content.Context
import android.net.Uri
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.example.printfixmobile.PrintFixApplication
import com.example.printfixmobile.domain.models.ProcessingRecord
import com.example.printfixmobile.domain.models.ProcessingStatus
import java.io.File

class PdfProcessWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val inputUriString = inputData.getString(KEY_INPUT_URI) ?: return Result.failure()
        val fileName = inputData.getString(KEY_FILE_NAME) ?: return Result.failure()
        val profileId = inputData.getLong(KEY_PROFILE_ID, -1L)
        
        val app = applicationContext as PrintFixApplication
        val profile = if (profileId != -1L) {
            app.printerProfileRepository.getProfileById(profileId)
        } else null ?: return Result.failure()

        if (profile == null) return Result.failure()

        val historyRepository = app.processingHistoryRepository
        val pdfProcessor = app.pdfProcessor

        val recordId = historyRepository.saveRecord(
            ProcessingRecord(
                fileName = fileName,
                correctionMode = if (profile.reversePages) "Reverse" else "Normal",
                profileName = profile.name,
                status = ProcessingStatus.PROCESSING
            )
        )

        return try {
            val inputUri = Uri.parse(inputUriString)
            val outputFileName = "${fileName.removeSuffix(".pdf")}_printfix_corrected.pdf"
            val resultFile = pdfProcessor.processPdf(inputUri, profile, outputFileName)

            if (resultFile != null) {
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
                Result.success(workDataOf(KEY_OUTPUT_PATH to resultFile.absolutePath))
            } else {
                updateFailedRecord(recordId, fileName, profile.name, historyRepository)
                Result.failure()
            }
        } catch (e: Exception) {
            updateFailedRecord(recordId, fileName, profile.name, historyRepository)
            Result.failure()
        }
    }

    private suspend fun updateFailedRecord(
        recordId: Long,
        fileName: String,
        profileName: String,
        historyRepository: com.example.printfixmobile.domain.repository.ProcessingHistoryRepository
    ) {
        historyRepository.updateRecord(
            ProcessingRecord(
                id = recordId,
                fileName = fileName,
                correctionMode = "Unknown",
                profileName = profileName,
                status = ProcessingStatus.FAILED
            )
        )
    }

    companion object {
        const val KEY_INPUT_URI = "input_uri"
        const val KEY_FILE_NAME = "file_name"
        const val KEY_PROFILE_ID = "profile_id"
        const val KEY_OUTPUT_PATH = "output_path"
    }
}
