package com.example.printfixmobile.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.printfixmobile.domain.models.DuplexMode
import com.example.printfixmobile.domain.models.PrinterProfile
import com.example.printfixmobile.ui.viewmodels.ProfileViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrinterProfilesScreen(viewModel: ProfileViewModel) {
    val profiles by viewModel.profiles.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Printer Profiles") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Add Profile")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding).fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(profiles) { profile ->
                ProfileItem(
                    profile = profile,
                    onDelete = { viewModel.deleteProfile(profile) }
                )
            }
        }

        if (showAddDialog) {
            AddProfileDialog(
                onDismiss = { showAddDialog = false },
                onConfirm = { profile ->
                    viewModel.saveProfile(profile)
                    showAddDialog = false
                }
            )
        }
    }
}

@Composable
fun ProfileItem(profile: PrinterProfile, onDelete: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(profile.name, style = MaterialTheme.typography.titleMedium)
                val modes = mutableListOf<String>()
                if (profile.reversePages) modes.add("Reverse")
                if (profile.bookletMode) modes.add("Booklet")
                if (profile.autoPrint) modes.add("Auto-Print")
                
                Text(
                    text = if (modes.isEmpty()) "Standard Mode" else modes.joinToString(", "),
                    style = MaterialTheme.typography.bodySmall
                )
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Delete")
            }
        }
    }
}

@Composable
fun AddProfileDialog(onDismiss: () -> Unit, onConfirm: (PrinterProfile) -> Unit) {
    var name by remember { mutableStateOf("") }
    var reversePages by remember { mutableStateOf(false) }
    var bookletMode by remember { mutableStateOf(false) }
    var autoPrint by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New Printer Profile") },
        text = {
            Column {
                TextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Profile Name") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(16.dp))
                
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = reversePages, onCheckedChange = { reversePages = it })
                    Text("Reverse Page Order")
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = bookletMode, onCheckedChange = { bookletMode = it })
                    Text("Booklet Mode (4-up)")
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = autoPrint, onCheckedChange = { autoPrint = it })
                    Text("Auto-Print on Desktop")
                }
            }
        },
        confirmButton = {
            Button(onClick = { 
                if (name.isNotBlank()) {
                    onConfirm(PrinterProfile(
                        name = name, 
                        reversePages = reversePages,
                        bookletMode = bookletMode,
                        autoPrint = autoPrint
                    ))
                }
            }) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
