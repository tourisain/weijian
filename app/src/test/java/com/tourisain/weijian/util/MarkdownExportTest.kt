package com.tourisain.weijian.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MarkdownExportTest {

    @Test
    fun `导出包含 frontmatter 与正文`() {
        val md = buildMarkdownExport("我的标题", "正文内容", "工作, 生活", 0L, 0L)

        assertTrue(md.startsWith("---\n"))
        assertTrue(md.contains("title: \"我的标题\""))
        assertTrue(md.contains("tags: [\"工作\", \"生活\"]"))
        assertTrue(md.contains("正文内容"))
        assertTrue(md.contains("\n---\n\n"))
    }

    @Test
    fun `无标签时不写 tags 行`() {
        val md = buildMarkdownExport("标题", "正文", null, 0L, 0L)

        assertTrue(!md.contains("tags:"))
        assertTrue(!md.contains("tags"))
    }

    @Test
    fun `空标签串也不写 tags 行`() {
        val md = buildMarkdownExport("标题", "正文", " , , ", 0L, 0L)

        assertTrue(!md.contains("tags:"))
    }

    @Test
    fun `标题中的引号与反斜杠被转义`() {
        val md = buildMarkdownExport("他说\"你好\"\\结束", "正文", null, 0L, 0L)

        assertTrue(md.contains("""title: "他说\"你好\"\\结束""""))
    }

    @Test
    fun `正文末尾补换行`() {
        val md = buildMarkdownExport("标题", "正文无换行", null, 0L, 0L)

        assertTrue(md.endsWith("正文无换行\n"))
    }

    @Test
    fun `时间戳格式为 yyyy-MM-dd HHmm`() {
        val md = buildMarkdownExport("标题", "正文", null, 0L, 0L)

        assertTrue(md.contains("created: "))
        assertTrue(md.contains("updated: "))
        // 正则校验：yyyy-MM-dd HH:mm
        val stamp = Regex("""created: \d{4}-\d{2}-\d{2} \d{2}:\d{2}""")
        assertTrue(stamp.containsMatchIn(md))
    }

    @Test
    fun `文件名替换非法字符`() {
        assertEquals("a_b_c", safeFileName("a/b:c"))
        assertEquals("note", safeFileName("   "))
        assertEquals("note", safeFileName(""))
        assertEquals("标题", safeFileName("标题"))
    }
}
