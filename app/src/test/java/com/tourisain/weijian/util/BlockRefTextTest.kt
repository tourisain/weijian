package com.tourisain.weijian.util

import org.junit.Assert.assertEquals
import org.junit.Test

class BlockRefTextTest {

    @Test
    fun `识别光标前的双左括号`() {
        assertEquals(0, BlockRefText.detectLinkTrigger("[[", 2))
        assertEquals(2, BlockRefText.detectLinkTrigger("前面[[", 4))
    }

    @Test
    fun `不是双左括号时不触发`() {
        assertEquals(-1, BlockRefText.detectLinkTrigger("普通正文", 4))
        assertEquals(-1, BlockRefText.detectLinkTrigger("单个[", 3))
        assertEquals(-1, BlockRefText.detectLinkTrigger("[[", 1))
    }

    @Test
    fun `连续三个左括号不触发`() {
        assertEquals(-1, BlockRefText.detectLinkTrigger("[[[", 3))
    }

    @Test
    fun `替换占位并把光标放到引用之后`() {
        val r = BlockRefText.insertBlockRef("前面[[后面", 2, 4, "[[目标#^blk_x]]")

        assertEquals("前面[[目标#^blk_x]]后面", r.text)
        assertEquals("[[目标#^blk_x]]".length + 2, r.cursor)
    }

    @Test
    fun `占位无效时退回光标位置插入`() {
        val r = BlockRefText.insertBlockRef("正文", -1, 2, "[[目标#^blk_x]]")

        assertEquals("正文[[目标#^blk_x]]", r.text)
        assertEquals(2 + "[[目标#^blk_x]]".length, r.cursor)
    }

    @Test
    fun `空正文也能插入`() {
        val r = BlockRefText.insertBlockRef("", -1, 0, "[[目标#^blk_x]]")

        assertEquals("[[目标#^blk_x]]", r.text)
        assertEquals("[[目标#^blk_x]]".length, r.cursor)
    }
}
