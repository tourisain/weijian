package com.tourisain.weijian.data.database

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ConvertersTest {

    private val converters = Converters()

    @Test
    fun `null and empty list serialize to empty json array`() {
        assertEquals("[]", converters.fromStringList(null))
        assertEquals("[]", converters.fromStringList(emptyList()))
    }

    @Test
    fun `list round trip preserves order and content`() {
        val original = listOf("a", "b", "c")
        val json = converters.fromStringList(original)
        assertEquals(original, converters.toStringList(json))
    }

    @Test
    fun `blank and literal null strings deserialize to empty list`() {
        assertTrue(converters.toStringList(null).isEmpty())
        assertTrue(converters.toStringList("").isEmpty())
        assertTrue(converters.toStringList("null").isEmpty())
    }

    @Test
    fun `malformed json degrades to empty list instead of throwing`() {
        // 解析失败必须静默降级为空列表（不抛异常），否则 Room 读取会整体失败
        val result = converters.toStringList("{not a json array")
        assertTrue(result.isEmpty())
    }

    @Test
    fun `json of wrong shape degrades to empty list`() {
        val result = converters.toStringList("{\"unexpected\":\"object\"}")
        assertTrue(result.isEmpty())
    }

    @Test
    fun `unicode content round trip`() {
        val original = listOf("中文", "emoji \uD83D\uDE00", "français")
        assertEquals(original, converters.toStringList(converters.fromStringList(original)))
    }
}