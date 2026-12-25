package com.tourisain.weijian.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** 编辑页内搜索的命中计算与偏移平移守卫 */
class TextSearchTest {

    @Test
    fun `找出全部命中位置`() {
        val matches = TextSearch.findAll("abc abc abc", "abc")
        assertEquals(3, matches.size)
        assertEquals(TextSearch.Match(0, 3), matches[0])
        assertEquals(TextSearch.Match(4, 7), matches[1])
        assertEquals(TextSearch.Match(8, 11), matches[2])
    }

    @Test
    fun `忽略大小写`() {
        assertEquals(1, TextSearch.findAll("Hello world", "hello").size)
        assertEquals(1, TextSearch.findAll("Hello world", "HELLO").size)
    }

    @Test
    fun `区分大小写模式`() {
        assertEquals(0, TextSearch.findAll("Hello", "hello", ignoreCase = false).size)
    }

    @Test
    fun `空查询与空文本没有命中`() {
        assertTrue(TextSearch.findAll("abc", "").isEmpty())
        assertTrue(TextSearch.findAll("", "abc").isEmpty())
    }

    @Test
    fun `相邻命中也能分别找到`() {
        val matches = TextSearch.findAll("aaaa", "aa")
        assertEquals(3, matches.size)
    }

    @Test
    fun `就近选择：光标在两个命中中间选更近的`() {
        val matches = TextSearch.findAll("aaaa", "aa")
        // 命中在 0-2 / 1-3 / 2-4；光标在 0 → 第一个
        assertEquals(0, TextSearch.findNearbyIndex(0, matches))
        // 光标在 4（末尾）→ 最后一个
        assertEquals(2, TextSearch.findNearbyIndex(4, matches))
    }

    @Test
    fun `就近选择：光标落在命中区间内`() {
        val matches = TextSearch.findAll("abc def", "abc")
        assertEquals(0, TextSearch.findNearbyIndex(1, matches))
    }

    @Test
    fun `没有命中时就近返回 -1`() {
        assertEquals(-1, TextSearch.findNearbyIndex(5, emptyList()))
    }

    @Test
    fun `命中长度正确`() {
        assertEquals(3, TextSearch.Match(2, 5).length)
    }

    @Test
    fun `变更在命中之前则整体后移`() {
        val matches = listOf(TextSearch.Match(10, 15))
        // 在位置 3 插入了 2 个字符
        val shifted = TextSearch.shiftMatches(matches, changeStart = 3, oldLength = 0, newLength = 2)
        assertEquals(listOf(TextSearch.Match(12, 17)), shifted)
    }

    @Test
    fun `变更在命中之后则不动`() {
        val matches = listOf(TextSearch.Match(10, 15))
        val shifted = TextSearch.shiftMatches(matches, changeStart = 20, oldLength = 0, newLength = 2)
        assertEquals(matches, shifted)
    }

    @Test
    fun `变更与命中重叠则该命中失效`() {
        val matches = listOf(TextSearch.Match(10, 15))
        val shifted = TextSearch.shiftMatches(matches, changeStart = 12, oldLength = 2, newLength = 4)
        assertTrue(shifted.isEmpty())
    }

    @Test
    fun `长度未变则位置不变`() {
        val matches = listOf(TextSearch.Match(10, 15))
        assertEquals(matches, TextSearch.shiftMatches(matches, changeStart = 3, oldLength = 1, newLength = 1))
    }
}
