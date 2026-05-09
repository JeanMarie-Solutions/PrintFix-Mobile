package com.example.printfixmobile.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.printfixmobile.ui.viewmodels.SettingsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(viewModel: SettingsViewModel = androidx.lifecycle.viewmodel.compose.viewModel()) {
    val isDarkMode by viewModel.isDarkMode.collectAsState()

    Scaffold(
        topBar = { TopAppBar(title = { Text("Settings") }) }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(16.dp)) {
            Text("General Settings", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(16.dp))
            
            ListItem(
                headlineContent = { Text("Dark Mode") },
                trailingContent = { 
                    Switch(
                        checked = isDarkMode, 
                        onCheckedChange = { viewModel.toggleDarkMode(it) }
                    ) 
                }
            )
            
            Divider(modifier = Modifier.padding(vertical = 16.dp))

            Text("Maintenance", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))
            val context = androidx.compose.ui.platform.LocalContext.current
            Button(
                onClick = { viewModel.cleanupTempFiles(context.cacheDir) },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
            ) {
                Text("Clear Temporary Processed Files")
            }

            Divider(modifier = Modifier.padding(vertical = 16.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text("PrintFix Mobile v1.0.0")
            Text("A production-ready PDF optimization tool.")
        }
    }
}

@Composable
@Preview(showBackground = true, showSystemUi = true)
fun SettingsScreenPreview() {
    SettingsScreen()
}