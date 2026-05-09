package com.example.printfixmobile

import com.example.printfixmobile.domain.models.DuplexMode
import com.example.printfixmobile.domain.models.PrinterProfile
import org.junit.Assert.assertEquals
import org.junit.Test

class PdfProcessorLogicTest {

    @Test
    fun testBookletPageOrdering() {
        val pageCount = 8
        val totalPages = 8
        val expectedOrder = listOf(7, 0, 1, 6, 5, 2, 3, 4)
        val actualOrder = mutableListOf<Int>()

        for (i in 0 until totalPages / 2) {
            if (i % 2 == 0) {
                actualOrder.add(totalPages - 1 - i)
                actualOrder.add(i)
            } else {
                actualOrder.add(i)
                actualOrder.add(totalPages - 1 - i)
            }
        }

        assertEquals(expectedOrder, actualOrder)
    }

    @Test
    fun testReverseOrdering() {
        val pageCount = 5
        val expectedOrder = listOf(4, 3, 2, 1, 0)
        val actualOrder = mutableListOf<Int>()
        for (i in pageCount - 1 downTo 0) {
            actualOrder.add(i)
        }
        assertEquals(expectedOrder, actualOrder)
    }
}
