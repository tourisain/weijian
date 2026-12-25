package com.tourisain.weijian.util

import com.tourisain.weijian.data.database.entity.NoteEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** 目录化导出的守卫 */
class DirectoryExportTest {

    private fun note(
        id: String,
        title: String,
        content: String = "正文",
        categoryId: String? = null,
        tags: String? = null
    ) = NoteEntity(
        id = id,
        userId = "u1",
        title = title,
        content = content,
        color = "#FFFFFF",
        categoryId = categoryId,
        tags = tags
    )

    @Test
    fun `每篇笔记一个 md 文件`() {
        val entries = DirectoryExport.buildEntries(listOf(note("n1", "周报")))
        assertEquals(1, entries.size)
        assertEquals("周报.md", entries[0].path)
    }

    @Test
    fun `笔记本变成目录层级`() {
        val entries = DirectoryExport.buildEntries(
            listOf(note("n1", "周报", categoryId = "nb1")),
            notebookNames = mapOf("nb1" to "工作")
        )
        assertEquals("工作/周报.md", entries[0].path)
    }

    @Test
    fun `没有笔记本的笔记放在根目录`() {
        val entries = DirectoryExport.buildEntries(listOf(note("n1", "随手记")))
        assertEquals("随手记.md", entries[0].path)
    }

    @Test
    fun `同名笔记不会互相覆盖`() {
        val entries = DirectoryExport.buildEntries(
            listOf(note("n1", "周报"), note("n2", "周报"), note("n3", "周报"))
        )
        assertEquals(3, entries.size)
        assertEquals("周报.md", entries[0].path)
        assertEquals("周报 (2).md", entries[1].path)
        assertEquals("周报 (3).md", entries[2].path)
    }

    @Test
    fun `同一笔记本里的同名笔记也加序号`() {
        val entries = DirectoryExport.buildEntries(
            listOf(note("n1", "周报", categoryId = "nb1"), note("n2", "周报", categoryId = "nb1")),
            notebookNames = mapOf("nb1" to "工作")
        )
        assertEquals("工作/周报.md", entries[0].path)
        assertEquals("工作/周报 (2).md", entries[1].path)
    }

    @Test
    fun `文件名里的非法字符被替换`() {
        val entries = DirectoryExport.buildEntries(listOf(note("n1", "a/b:c")))
        assertEquals("a_b_c.md", entries[0].path)
    }

    @Test
    fun `空标题有兜底名`() {
        val entries = DirectoryExport.buildEntries(listOf(note("n1", "   ")))
        assertEquals("未命名笔记.md", entries[0].path)
    }

    @Test
    fun `内容带 frontmatter`() {
        val entries = DirectoryExport.buildEntries(
            listOf(note("n1", "周报", content = "正文内容", tags = "工作,重要"))
        )
        assertTrue(entries[0].content.startsWith("---\n"))
        assertTrue(entries[0].content.contains("title: \"周报\""))
        assertTrue(entries[0].content.contains("tags: [\"工作\", \"重要\"]"))
        assertTrue(entries[0].content.endsWith("正文内容\n"))
    }

    @Test
    fun `文件树按目录归拢`() {
        val entries = DirectoryExport.buildEntries(
            listOf(
                note("n1", "周报", categoryId = "nb1"),
                note("n2", "随记", categoryId = "nb1"),
                note("n3", "随手记")
            ),
            notebookNames = mapOf("nb1" to "工作")
        )
        val tree = DirectoryExport.tree(entries)
        assertEquals(listOf("周报.md", "随记.md"), tree["工作"])
        assertEquals(listOf("随手记.md"), tree[""])
    }

    @Test
    fun `标签规范化后稳定有序`() {
        assertEquals(listOf("a", "b"), normalizeTags("b, a"))
        assertEquals(listOf("a"), normalizeTags("a, a"))
        assertEquals(listOf("a"), normalizeTags(" a , a "))
        assertEquals(emptyList<String>(), normalizeTags(null))
        assertEquals(emptyList<String>(), normalizeTags(" , , "))
    }
}
