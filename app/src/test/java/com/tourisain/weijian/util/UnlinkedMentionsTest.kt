package com.tourisain.weijian.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** 未链接提及的守卫 */
class UnlinkedMentionsTest {

    @Test
    fun `正文里提到标题且没建链算命中`() {
        val hits = UnlinkedMentions.find("今天读了微简的文档", listOf("微简"))
        assertEquals(listOf("微简"), hits)
    }

    @Test
    fun `已建链接的位置不算未链接提及`() {
        val hits = UnlinkedMentions.find("见 [[微简]] 的说明", listOf("微简"))
        assertTrue(hits.isEmpty())
    }

    @Test
    fun `同一篇笔记既有链接又有纯文本时算命中`() {
        val hits = UnlinkedMentions.find("先看 [[微简]]，再说微简这事儿", listOf("微简"))
        assertEquals(listOf("微简"), hits)
    }

    @Test
    fun `块引用也算已建链`() {
        // 「微简」只出现在块引用内部 → 属已建链，不算未链接提及
        val hits = UnlinkedMentions.find("引用 [[微简#^blk_abc]]", listOf("微简"))
        assertTrue(hits.isEmpty())
    }

    @Test
    fun `带显示文本的链接同样排除`() {
        val hits = UnlinkedMentions.find("见 [[微简|那篇笔记]]", listOf("微简"))
        assertTrue(hits.isEmpty())
    }

    @Test
    fun `大小写不敏感`() {
        val hits = UnlinkedMentions.find("今天读 Weijian", listOf("weijian"))
        assertEquals(listOf("weijian"), hits)
    }

    @Test
    fun `结果去重并保持候选顺序`() {
        val hits = UnlinkedMentions.find("微简 和 微简，还有 Weijian", listOf("微简", "Weijian", "另一篇"))
        assertEquals(listOf("微简", "Weijian"), hits)
    }

    @Test
    fun `空正文或空候选没有命中`() {
        assertTrue(UnlinkedMentions.find("", listOf("微简")).isEmpty())
        assertTrue(UnlinkedMentions.find("正文", emptyList()).isEmpty())
    }

    @Test
    fun `正文里没有的标题不命中`() {
        val hits = UnlinkedMentions.find("一段无关的文字", listOf("微简"))
        assertTrue(hits.isEmpty())
    }

    @Test
    fun `挖空链接后其余内容的位置不变`() {
        val content = "前缀 [[链接]] 后缀"
        val masked = NoteLinkParser.maskLinks(content)
        assertEquals(content.length, masked.length)
        assertTrue(masked.startsWith("前缀 "))
        assertTrue(masked.endsWith(" 后缀"))
    }
}
