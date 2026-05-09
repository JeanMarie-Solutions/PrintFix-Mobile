package com.example.printfixmobile.domain.models

data class PrinterProfile(
    val id: Long = 0,
    val name: String,
    val reversePages: Boolean = false,
    val duplexMode: DuplexMode = DuplexMode.NONE,
    val bookletMode: Boolean = false,
    val autoPrint: Boolean = false
)

enum class DuplexMode {
    NONE, LONG_EDGE, SHORT_EDGE
}
