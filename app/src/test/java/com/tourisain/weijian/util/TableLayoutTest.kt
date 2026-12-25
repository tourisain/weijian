package com.tourisain.weijian.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** 表格列宽估算的守卫 */
class TableLayoutTest {

    @Test
    fun `表头决定最窄列`() {
        val widths = TableLayout.columnWidths(listOf("名称", "备注"), emptyList())
        assertEquals(2, widths.size)
        assertTrue(widths.all { it >= TableLayout.MIN_COLUMN_DP })
    }

    @Test
    fun `内容更长的列更宽`() {
        val widths = TableLayout.columnWidths(
            listOf("a", "b"),
            listOf(listOf("短", "这一列内容非常长很长很长很长"))
        )
        assertTrue("第二列应更宽：${widths[1]} vs ${widths[0]}", widths[1] > widths[0])
    }

    @Test
    fun `列宽有上下限`() {
        val widths = TableLayout.columnWidths(
            listOf("x"),
            listOf(listOf("非常非常非常非常非常非常非常非常非常长的内容超出了上限")))
        assertEquals(TableLayout.MAX_COLUMN_DP, widths[0], 0.01f)
    }

    @Test
    fun `全角字符比半角占更宽`() {
        assertTrue(TableLayout.textUnits("中文") > TableLayout.textUnits("ab"))
        assertEquals(2f, TableLayout.textUnits("中文"), 0.01f)
        assertEquals(1.1f, TableLayout.textUnits("ab"), 0.01f)
    }

    @Test
    fun `没有表头就没有列宽`() {
        assertTrue(TableLayout.columnWidths(emptyList(), listOf(listOf("x"))).isEmpty())
    }
}
