package com.example.printfixmobile.domain.models

import android.net.Uri

data class PdfDocument(
    val uri: Uri,
    val fileName: String,
    val pageCount: Int,
    val fileSize: Long,
    val lastModified: Long
)
