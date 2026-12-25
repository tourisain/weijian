package com.tourisain.weijian.util

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** 简繁等价匹配的守卫 */
class HanEquivTest {

    private val sampleTable = """
        # 注释行
        诗 詩
        国 國
        学 學
        东 東
    """.trimIndent()

    @After
    fun tearDown() {
        HanEquiv.clear()
    }

    @Test
    fun `载入后表可用`() {
        HanEquiv.load(sampleTable)
        assertTrue(HanEquiv.isLoaded)
    }

    @Test
    fun `注释与空行被忽略`() {
        HanEquiv.load(sampleTable)
        // 每组 2 个字，注释行与空行不产生条目
        assertEquals(2, HanEquiv.equivalentsOf("诗").size)
        assertEquals(2, HanEquiv.equivalentsOf("國").size)
    }

    @Test
    fun `简体能命中繁体`() {
        HanEquiv.load(sampleTable)
        assertTrue(HanEquiv.matches("诗", "詩經"))
        assertTrue(HanEquiv.matches("诗", "读诗一首"))
    }

    @Test
    fun `繁体能命中简体`() {
        HanEquiv.load(sampleTable)
        assertTrue(HanEquiv.matches("詩", "诗经"))
    }

    @Test
    fun `多字查询逐字都要命中`() {
        HanEquiv.load(sampleTable)
        assertTrue(HanEquiv.matches("国学", "中國學術"))
        assertFalse(HanEquiv.matches("国学", "中国经济"))
    }

    @Test
    fun `不在表里的字只匹配自己`() {
        HanEquiv.load(sampleTable)
        assertEquals(listOf("微"), HanEquiv.equivalentsOf("微"))
        assertTrue(HanEquiv.matches("微", "微简"))
        // 「微」不在表里，繁体「微」也没有对应关系，匹配不上
        assertFalse(HanEquiv.matches("微", "簡體字"))
    }

    @Test
    fun `表未载入时退化为普通匹配`() {
        // 没 load 时等价字只有自己，行为等同于子串包含
        assertFalse(HanEquiv.isLoaded)
        assertTrue(HanEquiv.matches("诗", "诗经"))
        assertFalse(HanEquiv.matches("诗", "詩經"))
    }

    @Test
    fun `空查询命中一切`() {
        HanEquiv.load(sampleTable)
        assertTrue(HanEquiv.matches("", "任意文本"))
    }

    @Test
    fun `展开查询得到逐字候选`() {
        HanEquiv.load(sampleTable)
        val expanded = HanEquiv.expand("诗国")
        assertEquals(listOf("诗", "詩"), expanded["诗"])
        assertEquals(listOf("国", "國"), expanded["国"])
    }
}
