package com.tourisain.weijian.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** 搜索相关度打分的测试：标题权重、多词语义、位置加分、命中区间。 */
class SearchRelevanceTest {

    @Test
    fun `标题完全相等分数最高`() {
        val exact = SearchRelevance.score("会议纪要", "会议纪要", "正文")
        val contains = SearchRelevance.score("会议纪要", "本周会议纪要", "正文")
        val body = SearchRelevance.score("会议纪要", "别的标题", "正文里有会议纪要")
        assertTrue("完全相等应最高", exact > contains)
        assertTrue("标题包含应高于正文", contains > body)
    }

    @Test
    fun `标题开头比标题中间更相关`() {
        val prefix = SearchRelevance.score("会议", "会议纪要", "")
        val middle = SearchRelevance.score("会议", "本周会议纪要", "")
        assertTrue(prefix > middle)
    }

    @Test
    fun `正文命中也算匹配`() {
        assertTrue(SearchRelevance.score("关键词", "标题", "正文包含关键词") > 0)
    }

    @Test
    fun `不匹配返回零`() {
        assertEquals(0, SearchRelevance.score("不存在", "标题", "正文"))
    }

    @Test
    fun `多词查询要求每个词都命中`() {
        // 两词都在标题 → 高分
        val both = SearchRelevance.score("周报 会议", "周报与会议纪要", "")
        assertTrue(both > 0)
        // 只有一个词命中 → 不匹配
        assertEquals(0, SearchRelevance.score("周报 会议", "只有周报", ""))
    }

    @Test
    fun `多词全在标题比分散在标题正文更相关`() {
        val allInTitle = SearchRelevance.score("周报 会议", "周报 会议 记录", "")
        val split = SearchRelevance.score("周报 会议", "周报记录", "正文里有会议")
        assertTrue(allInTitle > split)
    }

    @Test
    fun `命中位置靠前加分更多`() {
        val early = SearchRelevance.score("关键词", "关键词在最前面", "")
        val late = SearchRelevance.score("关键词", "前面有很长一段话然后才是关键词", "")
        assertTrue(early > late)
    }

    @Test
    fun `空查询返回非零（视为全部匹配）`() {
        assertTrue(SearchRelevance.score("", "标题", "正文") > 0)
        assertTrue(SearchRelevance.score("   ", "标题", "正文") > 0)
    }

    @Test
    fun `大小写不敏感`() {
        assertEquals(
            SearchRelevance.score("meeting", "Meeting Notes", ""),
            SearchRelevance.score("meeting", "meeting notes", "")
        )
    }

    @Test
    fun `标题命中区间可定位`() {
        val ranges = SearchRelevance.titleMatchRanges("会议", "本周会议纪要")
        assertEquals(1, ranges.size)
        assertEquals(2, ranges[0].first)
        assertEquals(3, ranges[0].last)
    }

    @Test
    fun `多词命中返回多个区间`() {
        val ranges = SearchRelevance.titleMatchRanges("周报 会议", "周报和会议")
        assertEquals(2, ranges.size)
    }

    @Test
    fun `无命中时区间为空`() {
        assertTrue(SearchRelevance.titleMatchRanges("不存在", "标题").isEmpty())
        assertTrue(SearchRelevance.titleMatchRanges("", "标题").isEmpty())
    }
}
