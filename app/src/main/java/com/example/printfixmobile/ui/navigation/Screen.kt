package com.example.printfixmobile.ui.navigation

sealed class Screen(val route: String) {
    object Dashboard : Screen("dashboard")
    object PrinterProfiles : Screen("printer_profiles")
    object History : Screen("history")
    object Settings : Screen("settings")
    object PdfPreview : Screen("pdf_preview/{pdfUri}") {
        fun createRoute(pdfUri: String) = "pdf_preview/$pdfUri"
    }
}
