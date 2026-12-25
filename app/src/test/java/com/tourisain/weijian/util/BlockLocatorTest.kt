package com.tourisain.weijian.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** 块定位（行号 ↔ 字符偏移）的守卫 */
class BlockLocatorTest {

    private val content = "第一行\n第二行\n第三行"

    @Test
    fun `首行偏移是 0`() {
        assertEquals(0, BlockLocator.offsetOfLine(content, 0))
    }

    @Test
    fun `第二行偏移跳过首行`() {
        // "第一行" 3 个字 + 换行 = 4
        assertEquals(4, BlockLocator.offsetOfLine(content, 1))
    }

    @Test
    fun `第三行偏移`() {
        assertEquals(8, BlockLocator.offsetOfLine(content, 2))
    }

    @Test
    fun `行号超出范围时落到末尾`() {
        assertEquals(content.length, BlockLocator.offsetOfLine(content, 99))
    }

    @Test
    fun `负行号当作首行`() {
        assertEquals(0, BlockLocator.offsetOfLine(content, -1))
    }

    @Test
    fun `行的字符区间不含换行符`() {
        assertEquals(0..2, BlockLocator.rangeOfLine(content, 0))
        assertEquals(4..6, BlockLocator.rangeOfLine(content, 1))
    }

    @Test
    fun `区间的起点与 offsetOfLine 一致`() {
        for (line in 0..2) {
            assertEquals(
                BlockLocator.offsetOfLine(content, line),
                BlockLocator.rangeOfLine(content, line).first
            )
        }
    }

    @Test
    fun `空正文的偏移是 0`() {
        assertEquals(0, BlockLocator.offsetOfLine("", 3))
    }

    @Test
    fun `读出指定行的文本`() {
        assertEquals("第一行", BlockLocator.lineAt(content, 0))
        assertEquals("第二行", BlockLocator.lineAt(content, 1))
        assertEquals("第三行", BlockLocator.lineAt(content, 2))
    }

    @Test
    fun `越界、负数、空行都读不到文本`() {
        assertNull(BlockLocator.lineAt(content, 99))
        assertNull(BlockLocator.lineAt(content, -1))
        assertNull(BlockLocator.lineAt("a\n\nb", 1))
    }

    @Test
    fun `替换一行只动那一行`() {
        assertEquals(
            "第一行\n改过的第二行\n第三行",
            BlockLocator.replaceLine(content, 1, "改过的第二行")
        )
    }

    @Test
    fun `替换末行不吞掉换行符`() {
        assertEquals("a\nc", BlockLocator.replaceLine("a\nb", 1, "c"))
        assertEquals("a\nc\n", BlockLocator.replaceLine("a\nb\n", 1, "c"))
    }

    @Test
    fun `越界、负数、空行不替换`() {
        assertNull(BlockLocator.replaceLine(content, 99, "x"))
        assertNull(BlockLocator.replaceLine(content, -1, "x"))
        assertNull(BlockLocator.replaceLine("a\n\nb", 1, "x"))
    }
}
