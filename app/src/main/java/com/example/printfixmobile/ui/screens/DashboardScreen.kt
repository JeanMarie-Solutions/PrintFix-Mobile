package com.example.printfixmobile.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.printfixmobile.domain.models.PrinterProfile
import com.example.printfixmobile.ui.viewmodels.DashboardUiState
import com.example.printfixmobile.ui.viewmodels.DashboardViewModel
import com.example.printfixmobile.utils.FileHelper
import androidx.compose.runtime.livedata.observeAsState
import androidx.work.WorkInfo

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel,
    onNavigateToProfiles: () -> Unit,
    onPreviewPdf: (String) -> Unit
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    val profiles by viewModel.profiles.collectAsState()
    val workInfos by viewModel.workInfo.observeAsState(initial = emptyList<WorkInfo>())
    
    val latestWorkInfo = workInfos.maxByOrNull { it.id }

    var selectedProfile by remember { mutableStateOf<PrinterProfile?>(null) }
    var selectedPdfUri by remember { mutableStateOf<Uri?>(null) }
    var selectedPdfName by remember { mutableStateOf("") }

    val pdfPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            selectedPdfUri = it
            selectedPdfName = FileHelper.getFileName(context, it) ?: "document.pdf"
        }
    }

    val snackbarHostState = remember { SnackbarHostState() }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("PrintFix Dashboard") })
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(onClick = { pdfPickerLauncher.launch("application/pdf") }) {
                Icon(Icons.Default.Add, contentDescription = "Import PDF")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(16.dp)
        ) {
            if (selectedPdfUri != null) {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Selected: $selectedPdfName", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        Text("Choose Printer Profile:", style = MaterialTheme.typography.bodyMedium)
                        
                        if (profiles.isEmpty()) {
                            TextButton(onClick = onNavigateToProfiles) {
                                Text("No profiles found. Create one?")
                            }
                        } else {
                            profiles.forEach { profile ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    RadioButton(
                                        selected = selectedProfile?.id == profile.id,
                                        onClick = { selectedProfile = profile }
                                    )
                                    Text(profile.name)
                                }
                            }
                        }

                        Button(
                            onClick = {
                                selectedProfile?.let {
                                    viewModel.processPdf(selectedPdfUri!!, selectedPdfName, it)
                                }
                            },
                            enabled = selectedProfile != null && latestWorkInfo?.state != WorkInfo.State.RUNNING,
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            Text("Process & Correct")
                        }
                    }
                }
            }

            if (latestWorkInfo != null) {
                when (latestWorkInfo.state) {
                    WorkInfo.State.RUNNING, WorkInfo.State.ENQUEUED -> {
                        Box(modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                CircularProgressIndicator()
                                Text("Processing PDF...", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                    WorkInfo.State.SUCCEEDED -> {
                        val outputPath = latestWorkInfo.outputData.getString("output_path")
                        if (outputPath != null) {
                            val outputFile = java.io.File(outputPath)
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text("Correction Complete!", style = MaterialTheme.typography.titleLarge)
                                    Text("File: ${outputFile.name}")
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(
                                            onClick = { onPreviewPdf(Uri.fromFile(outputFile).toString()) },
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(Icons.Default.Print, contentDescription = null)
                                            Text("View", modifier = Modifier.padding(start = 4.dp))
                                        }
                                        OutlinedButton(
                                            onClick = { FileHelper.shareFile(context, outputFile) },
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(Icons.Default.Share, contentDescription = null)
                                            Text("Share", modifier = Modifier.padding(start = 4.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                    WorkInfo.State.FAILED -> {
                        Text("Processing failed", color = MaterialTheme.colorScheme.error)
                    }
                    else -> {}
                }
            }

            when (val state = uiState) {
                is DashboardUiState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                is DashboardUiState.Success -> {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Correction Complete!", style = MaterialTheme.typography.titleLarge)
                            Text("File: ${state.outputFile.name}")
                            Spacer(modifier = Modifier.height(16.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { onPreviewPdf(Uri.fromFile(state.outputFile).toString()) },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Default.Print, contentDescription = null)
                                    Text("View", modifier = Modifier.padding(start = 4.dp))
                                }
                                OutlinedButton(
                                    onClick = { FileHelper.shareFile(context, state.outputFile) },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Default.Share, contentDescription = null)
                                    Text("Share", modifier = Modifier.padding(start = 4.dp))
                                }
                            }
                        }
                    }
                }
                is DashboardUiState.Error -> {
                    Text("Error: ${state.message}", color = MaterialTheme.colorScheme.error)
                }
                else -> {
                    if (selectedPdfUri == null) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("Import a PDF to begin optimization", style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            }
        }
    }
}
