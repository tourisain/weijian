package com.tourisain.weijian.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Markdown 导入解析测试。
 *
 * 覆盖 frontmatter、标题回退、标签、时间戳与目录过滤。
 */
class MarkdownImportTest {

    @Test
    fun `解析 frontmatter 的标题标签与时间`() {
        val raw = """
            ---
            title: "周报"
            tags: [工作, 周报]
            created: 2026-11-01 09:30
            updated: 2026-11-05 18:00
            ---

            本周做了三件事。
        """.trimIndent()
        val parsed = MarkdownImport.parse(raw, "兜底")
        assertEquals("周报", parsed.title)
        assertEquals(listOf("工作", "周报"), parsed.tags)
        assertTrue(parsed.content.startsWith("本周做了三件事"))
        assertNotNull(parsed.createdAt)
        assertNotNull(parsed.updatedAt)
    }

    @Test
    fun `没有 frontmatter 时用一级标题当标题`() {
        val raw = "# 会议纪要\n\n张三说了什么"
        val parsed = MarkdownImport.parse(raw, "兜底")
        assertEquals("会议纪要", parsed.title)
        assertTrue(parsed.content.contains("张三说了什么"))
    }

    @Test
    fun `既无 frontmatter 也无标题时用文件名兜底`() {
        val parsed = MarkdownImport.parse("随便写点东西", "我的笔记")
        assertEquals("我的笔记", parsed.title)
    }

    @Test
    fun `frontmatter 缺 title 时回退到标题再回退到文件名`() {
        val raw = "---\ntags: [a]\n---\n\n# 正文里的标题\n"
        val parsed = MarkdownImport.parse(raw, "文件名兜底")
        assertEquals("正文里的标题", parsed.title)
    }

    @Test
    fun `没有 tags 字段时从正文提取井号标签`() {
        val raw = "随手记 #项目A 的进度 #复盘"
        val parsed = MarkdownImport.parse(raw, "x")
        assertTrue(parsed.tags.contains("项目A"))
        assertTrue(parsed.tags.contains("复盘"))
    }

    @Test
    fun `tags 支持逗号分隔与方括号两种写法`() {
        val a = MarkdownImport.parse("---\ntags: [甲, 乙]\n---\n正文", "x")
        assertEquals(listOf("甲", "乙"), a.tags)
        val b = MarkdownImport.parse("---\ntags: 丙, 丁\n---\n正文", "x")
        assertEquals(listOf("丙", "丁"), b.tags)
    }

    @Test
    fun `时间戳支持三种常见写法`() {
        assertNotNull(MarkdownImport.parseTimestamp("2026-11-07"))
        assertNotNull(MarkdownImport.parseTimestamp("2026-11-07 23:03"))
        assertNotNull(MarkdownImport.parseTimestamp("2026-11-07T23:03:00"))
        assertNull(MarkdownImport.parseTimestamp("不是时间"))
        assertNull(MarkdownImport.parseTimestamp(null))
    }

    @Test
    fun `Windows 换行不影响解析`() {
        val raw = "---\r\ntitle: \"标题\"\r\n---\r\n\r\n正文"
        val parsed = MarkdownImport.parse(raw, "x")
        assertEquals("标题", parsed.title)
        assertTrue(parsed.content.startsWith("正文"))
    }

    @Test
    fun `隐藏目录与构建目录应跳过`() {
        assertTrue(MarkdownImport.shouldSkipDirectory(".git"))
        assertTrue(MarkdownImport.shouldSkipDirectory(".obsidian"))
        assertTrue(MarkdownImport.shouldSkipDirectory("node_modules"))
        assertTrue(!MarkdownImport.shouldSkipDirectory("工作"))
    }

    @Test
    fun `文件名去扩展名作为标题兜底`() {
        assertEquals("周报", MarkdownImport.titleFromFileName("周报.md"))
        assertEquals("a.b", MarkdownImport.titleFromFileName("a.b.md"))
        assertEquals("note", MarkdownImport.titleFromFileName(".md"))
    }

    @Test
    fun `解析结果转笔记字段：无标签时标签为 null`() {
        val parsed = MarkdownImport.parse("正文", "标题")
        val fields = MarkdownImport.toNoteFields(parsed, fileModifiedAt = null, now = 1000L)
        assertEquals("标题", fields.title)
        assertEquals(null, fields.tags)
        assertEquals(1000L, fields.createdAt)
        assertEquals(1000L, fields.updatedAt)
    }

    @Test
    fun `解析结果转笔记字段：frontmatter 时间优先于文件修改时间`() {
        val parsed = MarkdownImport.parse(
            "---\ncreated: 2026-11-01 09:30\nupdated: 2026-11-05 18:00\n---\n正文",
            "标题"
        )
        val fields = MarkdownImport.toNoteFields(parsed, fileModifiedAt = 999L, now = 1000L)
        assertNotNull(fields.createdAt)
        assertNotNull(fields.updatedAt)
        assertTrue("created 应取 frontmatter", fields.createdAt != 999L)
        assertTrue("updated 应取 frontmatter", fields.updatedAt != 999L)
    }

    @Test
    fun `解析结果转笔记字段：没有 frontmatter 时间时用文件修改时间`() {
        val parsed = MarkdownImport.parse("正文", "标题")
        val fields = MarkdownImport.toNoteFields(parsed, fileModifiedAt = 555L, now = 1000L)
        assertEquals(555L, fields.createdAt)
        assertEquals(555L, fields.updatedAt)
    }

    @Test
    fun `解析结果转笔记字段：标签以逗号连接`() {
        val parsed = MarkdownImport.parse("---\ntags: [甲, 乙]\n---\n正文", "标题")
        val fields = MarkdownImport.toNoteFields(parsed, fileModifiedAt = null, now = 1000L)
        assertEquals("甲,乙", fields.tags)
    }
}
