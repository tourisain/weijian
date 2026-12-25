package com.tourisain.weijian.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** 封面：正文里的图片能不能直接拿来当封面 */
class NoteCoverTest {

    @Test
    fun `正文里的图片按出现顺序取出`() {
        val content = "前面 ![甲](file:///a.jpg) 中间 ![乙](file:///b.png) 后面"
        assertEquals(listOf("file:///a.jpg", "file:///b.png"), NoteCover.imageUris(content))
    }

    @Test
    fun `同一张图只算一次`() {
        val content = "![甲](file:///a.jpg)\n\n![甲](file:///a.jpg)"
        assertEquals(listOf("file:///a.jpg"), NoteCover.imageUris(content))
    }

    @Test
    fun `没有图片时为空`() {
        assertTrue(NoteCover.imageUris("只有文字").isEmpty())
        assertTrue(NoteCover.imageUris("[链接](https://example.com) 不是图片").isEmpty())
    }

    @Test
    fun `图片说明里的括号不影响地址`() {
        assertEquals(
            listOf("file:///c.jpg"),
            NoteCover.imageUris("![带 (括号) 的说明](file:///c.jpg)")
        )
    }
}
