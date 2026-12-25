package com.tourisain.weijian.util

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** 搜索容错的守卫 */
class FuzzyMatchTest {

    @Test
    fun `完全相同的词匹配`() {
        assertTrue(FuzzyMatch.matchesWord("会议", "会议"))
        assertTrue(FuzzyMatch.matchesWord("会议", "今天的会议纪要"))
    }

    @Test
    fun `替换一个字仍能匹配`() {
        assertTrue(FuzzyMatch.matchesWord("会意", "会议"))   // 意 ↔ 议
    }

    @Test
    fun `相邻字转置仍能匹配`() {
        assertTrue(FuzzyMatch.matchesWord("会议", "会义"))     // 议义 ↔ 会议（转置）
    }

    @Test
    fun `少一个字仍能匹配`() {
        assertTrue(FuzzyMatch.matchesWord("会议", "会记"))
    }

    @Test
    fun `多一个字仍能匹配`() {
        assertTrue(FuzzyMatch.matchesWord("会议记", "会议"))
    }

    @Test
    fun `差两个错误就不匹配`() {
        assertFalse(FuzzyMatch.matchesWord("会意", "周报"))
    }

    @Test
    fun `查询比目标长太多不匹配`() {
        assertFalse(FuzzyMatch.matchesWord("会议纪要总结", "会议"))
    }

    @Test
    fun `单字符查询不容错`() {
        // 一个字母容错会误报成什么都像
        assertFalse(FuzzyMatch.matchesWord("a", "b"))
        assertTrue(FuzzyMatch.matchesWord("a", "a"))
    }

    @Test
    fun `多词查询每个词都要命中`() {
        assertTrue(FuzzyMatch.matches("会议 纪要", "会议纪要"))
        assertFalse(FuzzyMatch.matches("会议 预算", "会议纪要"))
    }

    @Test
    fun `前缀匹配：搜「会议」命中「会议纪要」`() {
        assertTrue(FuzzyMatch.matchesWord("会议", "会议纪要"))
    }

    @Test
    fun `空查询匹配一切`() {
        assertTrue(FuzzyMatch.matches("", "任意"))
        assertTrue(FuzzyMatch.matches("   ", "任意"))
    }

    @Test
    fun `编辑距离判定`() {
        assertTrue(FuzzyMatch.hasEditDistanceAtMostOne("abc", "abc"))
        assertTrue(FuzzyMatch.hasEditDistanceAtMostOne("abc", "abd"))    // 替换一处
        assertTrue(FuzzyMatch.hasEditDistanceAtMostOne("abc", "ab"))     // 少一个
        assertTrue(FuzzyMatch.hasEditDistanceAtMostOne("abc", "abcd"))   // 多一个
        assertTrue(FuzzyMatch.hasEditDistanceAtMostOne("abc", "acb"))    // 转置
        assertTrue(FuzzyMatch.hasEditDistanceAtMostOne("abc", "axc"))    // 替换一处
        assertFalse(FuzzyMatch.hasEditDistanceAtMostOne("abc", "xyc"))   // 两处不同
        assertFalse(FuzzyMatch.hasEditDistanceAtMostOne("abc", "abxy"))  // 长度差 2
        assertFalse(FuzzyMatch.hasEditDistanceAtMostOne("abc", "a"))
        assertFalse(FuzzyMatch.hasEditDistanceAtMostOne("abc", ""))
    }
}
