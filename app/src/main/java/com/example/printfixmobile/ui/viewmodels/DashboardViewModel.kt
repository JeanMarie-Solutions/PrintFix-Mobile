package com.example.printfixmobile.ui.viewmodels

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.printfixmobile.domain.models.PrinterProfile
import com.example.printfixmobile.domain.repository.PrinterProfileRepository
import com.example.printfixmobile.domain.usecases.ProcessPdfUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File

import androidx.work.*
import com.example.printfixmobile.workers.PdfProcessWorker

class DashboardViewModel(
    private val printerProfileRepository: PrinterProfileRepository,
    private val processPdfUseCase: ProcessPdfUseCase,
    private val workManager: WorkManager
) : ViewModel() {

    private val _uiState = MutableStateFlow<DashboardUiState>(DashboardUiState.Idle)
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    private val _profiles = MutableStateFlow<List<PrinterProfile>>(emptyList())
    val profiles: StateFlow<List<PrinterProfile>> = _profiles.asStateFlow()

    val workInfo = workManager.getWorkInfosByTagLiveData("PdfProcessing")

    init {
        loadProfiles()
    }

    private fun loadProfiles() {
        viewModelScope.launch {
            printerProfileRepository.getAllProfiles().collect {
                _profiles.value = it
            }
        }
    }

    fun processPdf(uri: Uri, fileName: String, profile: PrinterProfile) {
        val workRequest = OneTimeWorkRequestBuilder<PdfProcessWorker>()
            .setInputData(workDataOf(
                PdfProcessWorker.KEY_INPUT_URI to uri.toString(),
                PdfProcessWorker.KEY_FILE_NAME to fileName,
                PdfProcessWorker.KEY_PROFILE_ID to profile.id
            ))
            .addTag("PdfProcessing")
            .build()

        workManager.enqueueUniqueWork(
            "PdfProcessing_${System.currentTimeMillis()}",
            ExistingWorkPolicy.REPLACE,
            workRequest
        )
    }

    fun resetState() {
        _uiState.value = DashboardUiState.Idle
    }
}

sealed class DashboardUiState {
    object Idle : DashboardUiState()
    object Loading : DashboardUiState()
    data class Success(val outputFile: File) : DashboardUiState()
    data class Error(val message: String) : DashboardUiState()
}

class DashboardViewModelFactory(
    private val printerProfileRepository: PrinterProfileRepository,
    private val processPdfUseCase: ProcessPdfUseCase,
    private val workManager: WorkManager
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(DashboardViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return DashboardViewModel(printerProfileRepository, processPdfUseCase, workManager) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
