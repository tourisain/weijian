package com.tourisain.weijian.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** 外部深链解析测试。 */
class DeepLinkResolverTest {

    @Test
    fun `显式路由优先`() {
        assertEquals(
            "notebook_view?openNote=abc",
            DeepLinkResolver.resolve("notebook_view?openNote=abc", "xyz")
        )
    }

    @Test
    fun `只有小组件笔记 id 时拼出路由`() {
        assertEquals(
            "notebook_view?openNote=note-1",
            DeepLinkResolver.resolve(null, "note-1")
        )
    }

    @Test
    fun `两者都为空时返回 null`() {
        assertNull(DeepLinkResolver.resolve(null, null))
        assertNull(DeepLinkResolver.resolve("", ""))
        assertNull(DeepLinkResolver.resolve("  ", null))
    }

    @Test
    fun `空路由时回退到小组件笔记 id`() {
        assertEquals(
            "notebook_view?openNote=note-2",
            DeepLinkResolver.resolve("", "note-2")
        )
    }
}
