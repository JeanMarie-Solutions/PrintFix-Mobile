package com.example.printfixmobile.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.printfixmobile.data.local.DataStoreManager
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File

class SettingsViewModel(private val dataStoreManager: DataStoreManager) : ViewModel() {
    
    val isDarkMode: StateFlow<Boolean> = dataStoreManager.isDarkMode
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    fun toggleDarkMode(enabled: Boolean) {
        viewModelScope.launch {
            dataStoreManager.saveDarkMode(enabled)
        }
    }

    fun cleanupTempFiles(cacheDir: File) {
        viewModelScope.launch {
            try {
                cacheDir.listFiles()?.forEach { file ->
                    if (file.name.contains("_printfix_corrected.pdf")) {
                        file.delete()
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
