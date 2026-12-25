package com.tourisain.weijian.util

/**
 * PDF 分页：把 totalLines 行正文按每页容量切成页区间 [start, end)。
 * 首页容量与后续页不同（首页有标题与分隔线占位）。
 * 容量恒 coerceAtLeast(1)，保证循环必然终止。
 */
fun paginateLines(totalLines: Int, firstPageLines: Int, laterPageLines: Int): List<IntRange> {
    if (totalLines <= 0) return emptyList()
    val first = firstPageLines.coerceAtLeast(1)
    val later = laterPageLines.coerceAtLeast(1)
    if (totalLines <= first) return listOf(0 until totalLines)
    val pages = mutableListOf(0 until first)
    var start = first
    while (start < totalLines) {
        val end = (start + later).coerceAtMost(totalLines)
        pages += start until end
        start = end
    }
    return pages
}
