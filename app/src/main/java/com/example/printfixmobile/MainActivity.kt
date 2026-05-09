package com.example.printfixmobile

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.work.WorkManager
import com.example.printfixmobile.domain.usecases.ProcessPdfUseCase
import com.example.printfixmobile.ui.navigation.Screen
import com.example.printfixmobile.ui.screens.DashboardScreen
import com.example.printfixmobile.ui.screens.HistoryScreen
import com.example.printfixmobile.ui.screens.PrinterProfilesScreen
import com.example.printfixmobile.ui.screens.SettingsScreen
import com.example.printfixmobile.ui.theme.PrintFixMobileTheme
import com.example.printfixmobile.ui.viewmodels.DashboardViewModel
import com.example.printfixmobile.ui.viewmodels.DashboardViewModelFactory
import com.example.printfixmobile.ui.viewmodels.HistoryViewModel
import com.example.printfixmobile.ui.viewmodels.HistoryViewModelFactory
import com.example.printfixmobile.ui.viewmodels.ProfileViewModel
import com.example.printfixmobile.ui.viewmodels.ProfileViewModelFactory
import com.example.printfixmobile.ui.viewmodels.SettingsViewModel
import com.example.printfixmobile.ui.viewmodels.SettingsViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        val app = application as PrintFixApplication
        val processPdfUseCase = ProcessPdfUseCase(app.pdfProcessor, app.processingHistoryRepository)
        val workManager = WorkManager.getInstance(applicationContext)

        setContent {
            val settingsViewModel: SettingsViewModel = viewModel(
                factory = SettingsViewModelFactory(app.dataStoreManager)
            )
            val isDarkMode by settingsViewModel.isDarkMode.collectAsState()

            PrintFixMobileTheme(darkTheme = isDarkMode) {
                val navController = rememberNavController()
                
                Scaffold(
                    bottomBar = {
                        val navBackStackEntry by navController.currentBackStackEntryAsState()
                        val currentDestination = navBackStackEntry?.destination
                        
                        NavigationBar {
                            val items = listOf(
                                Triple(Screen.Dashboard, "Home", Icons.Default.Home),
                                Triple(Screen.PrinterProfiles, "Profiles", Icons.Default.Print),
                                Triple(Screen.History, "History", Icons.Default.History),
                                Triple(Screen.Settings, "Settings", Icons.Default.Settings)
                            )
                            
                            items.forEach { (screen, label, icon) ->
                                NavigationBarItem(
                                    icon = { Icon(icon, contentDescription = label) },
                                    label = { Text(label) },
                                    selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
                                    onClick = {
                                        navController.navigate(screen.route) {
                                            popUpTo(navController.graph.findStartDestination().id) {
                                                saveState = true
                                            }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = Screen.Dashboard.route,
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable(Screen.Dashboard.route) {
                            val dashboardViewModel: DashboardViewModel = viewModel(
                                factory = DashboardViewModelFactory(
                                    app.printerProfileRepository,
                                    processPdfUseCase,
                                    workManager
                                )
                            )

                            DashboardScreen(
                                viewModel = dashboardViewModel,
                                onNavigateToProfiles = { navController.navigate(Screen.PrinterProfiles.route) },
                                onPreviewPdf = { uriString -> 
                                    try {
                                        val uri = Uri.parse(uriString)
                                        val contentUri = if (uri.scheme == "file") {
                                            androidx.core.content.FileProvider.getUriForFile(
                                                this@MainActivity,
                                                "${packageName}.fileprovider",
                                                java.io.File(uri.path!!)
                                            )
                                        } else {
                                            uri
                                        }
                                        
                                        val intent = Intent(Intent.ACTION_VIEW).apply {
                                            setDataAndType(contentUri, "application/pdf")
                                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                        }
                                        startActivity(intent)
                                    } catch (e: Exception) {
                                        android.widget.Toast.makeText(this@MainActivity, "Could not open PDF viewer", android.widget.Toast.LENGTH_SHORT).show()
                                    }
                                }
                            )
                        }
                        composable(Screen.PrinterProfiles.route) {
                            val profileViewModel: ProfileViewModel = viewModel(
                                factory = ProfileViewModelFactory(app.printerProfileRepository)
                            )
                            PrinterProfilesScreen(viewModel = profileViewModel)
                        }
                        composable(Screen.History.route) {
                            val historyViewModel: HistoryViewModel = viewModel(
                                factory = HistoryViewModelFactory(app.processingHistoryRepository)
                            )
                            HistoryScreen(viewModel = historyViewModel)
                        }
                        composable(Screen.Settings.route) {
                            val settingsViewModel: SettingsViewModel = viewModel(
                                factory = SettingsViewModelFactory(app.dataStoreManager)
                            )
                            SettingsScreen(viewModel = settingsViewModel)
                        }
                    }
                }
            }
        }
    }
}
