package com.tourisain.weijian.util

import org.junit.Assert.assertEquals
import org.junit.Test

class PdfPaginationTest {

    @Test
    fun emptyInputHasNoPages() {
        assertEquals(emptyList<IntRange>(), paginateLines(0, 10, 20))
        assertEquals(emptyList<IntRange>(), paginateLines(-3, 10, 20))
    }

    @Test
    fun fitsOnFirstPage() {
        assertEquals(listOf(0 until 5), paginateLines(5, 10, 20))
        assertEquals(listOf(0 until 10), paginateLines(10, 10, 20))
    }

    @Test
    fun spillsToLaterPages() {
        assertEquals(
            listOf(0 until 10, 10 until 25),
            paginateLines(25, 10, 15)
        )
        assertEquals(
            listOf(0 until 10, 10 until 25, 25 until 40, 40 until 42),
            paginateLines(42, 10, 15)
        )
    }

    @Test
    fun zeroCapacityCoercedToOneSoLoopTerminates() {
        assertEquals(listOf(0 until 1, 1 until 2, 2 until 3), paginateLines(3, 0, 0))
        assertEquals(listOf(0 until 1, 1 until 3), paginateLines(3, -5, 2))
    }

    @Test
    fun rangesCoverEveryLineExactlyOnce() {
        val total = 97
        val pages = paginateLines(total, 12, 30)
        assertEquals(0, pages.first().first)
        assertEquals(total - 1, pages.last().last)
        pages.zipWithNext().forEach { (a, b) -> assertEquals(a.last + 1, b.first) }
        assertEquals(total, pages.sumOf { it.last - it.first + 1 })
    }
}
