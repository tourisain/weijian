package com.tourisain.weijian.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NoteTagsExtractTest {

    @Test
    fun `提取正文里的标签`() {
        assertEquals(listOf("项目"), NoteTags.extractFromContent("今天在做 #项目 的事"))
        assertEquals(listOf("工作", "重要"), NoteTags.extractFromContent("#工作 和 #重要 两件事"))
    }

    @Test
    fun `支持中文标签`() {
        assertEquals(listOf("读书"), NoteTags.extractFromContent("记录一下 #读书 的感受"))
    }

    @Test
    fun `支持层级标签`() {
        assertEquals(listOf("工作/汇报"), NoteTags.extractFromContent("#工作/汇报 写完了"))
    }

    @Test
    fun `Markdown标题不算标签`() {
        assertTrue(NoteTags.extractFromContent("## 这是标题").isEmpty())
        assertTrue(NoteTags.extractFromContent("### 三级标题").isEmpty())
    }

    @Test
    fun `纯数字不算标签`() {
        assertTrue(NoteTags.extractFromContent("第 #1 条").isEmpty())
    }

    @Test
    fun `重复标签只留一个且保持顺序`() {
        assertEquals(listOf("a", "b"), NoteTags.extractFromContent("#a #b #a"))
    }

    @Test
    fun `标签后跟空格就结束`() {
        assertEquals(listOf("abc"), NoteTags.extractFromContent("#abc def"))
    }

    @Test
    fun `超长标签不收`() {
        val long = "#" + "a".repeat(40)
        assertTrue(NoteTags.extractFromContent(long).isEmpty())
    }

    @Test
    fun `没有井号就没有标签`() {
        assertTrue(NoteTags.extractFromContent("普通的一段话").isEmpty())
    }
}
