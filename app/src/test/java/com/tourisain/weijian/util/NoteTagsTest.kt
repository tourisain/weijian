package com.tourisain.weijian.util

import org.junit.Assert.assertEquals
import org.junit.Test

class NoteTagsTest {

    @Test
    fun `解析逗号分隔的标签`() {
        assertEquals(listOf("work", "urgent"), NoteTags.parse("work,urgent"))
        assertEquals(listOf("work", "urgent"), NoteTags.parse(" work , urgent "))
    }

    @Test
    fun `空标签被丢掉且去重`() {
        assertEquals(emptyList<String>(), NoteTags.parse(null))
        assertEquals(emptyList<String>(), NoteTags.parse(""))
        assertEquals(emptyList<String>(), NoteTags.parse(" , ,"))
        assertEquals(listOf("work"), NoteTags.parse("work,work,,work"))
    }

    @Test
    fun `拼接后仍是干净的逗号分隔串`() {
        assertEquals("work,urgent", NoteTags.join(listOf("work", "urgent")))
        assertEquals("work", NoteTags.join(listOf(" work ", "", "work")))
        assertEquals("", NoteTags.join(emptyList()))
    }

    @Test
    fun `标签名不能含逗号`() {
        assertEquals("work", NoteTags.sanitize(" work "))
        assertEquals("ab", NoteTags.sanitize("a,b"))
        assertEquals("", NoteTags.sanitize(" , "))
    }
}
