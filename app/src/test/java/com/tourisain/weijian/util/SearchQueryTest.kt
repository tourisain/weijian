package com.tourisain.weijian.util

import com.tourisain.weijian.data.database.entity.NoteEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** 搜索查询语法（`#标签` / `^块`）的判定守卫 */
class SearchQueryTest {

    private fun note(
        id: String = "n1",
        title: String = "标题",
        content: String = "正文",
        tags: String? = null
    ) = NoteEntity(
        id = id,
        userId = "u1",
        title = title,
        content = content,
        color = "#FFFFFF",
        tags = tags
    )

    @Test
    fun `普通查询原样保留为关键词`() {
        val parsed = SearchQuery.parse("会议 纪要")
        assertEquals("会议 纪要", parsed.text)
        assertTrue(parsed.tags.isEmpty())
        assertTrue(parsed.blockIds.isEmpty())
    }

    @Test
    fun `标签与块前缀被拆出来`() {
        val parsed = SearchQuery.parse("#工作 ^blk_abc 会议")
        assertEquals("会议", parsed.text)
        assertEquals(listOf("工作"), parsed.tags)
        assertEquals(listOf("blk_abc"), parsed.blockIds)
    }

    @Test
    fun `标签大小写不敏感且可多个`() {
        val parsed = SearchQuery.parse("#Work #重要")
        assertEquals(listOf("work", "重要"), parsed.tags)
    }

    @Test
    fun `只有一个字符的前缀不算条件`() {
        val parsed = SearchQuery.parse("# ^ 会议")
        assertEquals("会议", parsed.text)
        assertTrue(parsed.tags.isEmpty())
        assertTrue(parsed.blockIds.isEmpty())
    }

    @Test
    fun `空查询是空条件`() {
        assertTrue(SearchQuery.parse("   ").isEmpty)
        assertFalse(SearchQuery.parse("#工作").isEmpty)
    }

    @Test
    fun `关键词按全部词命中`() {
        val n = note(title = "周会纪要", content = "讨论排期")
        assertTrue(SearchQuery.matchesText(n, "周会"))
        assertTrue(SearchQuery.matchesText(n, "周会 排期"))
        assertFalse(SearchQuery.matchesText(n, "周会 预算"))
    }

    @Test
    fun `标签条件看 notes 的 tags 字段`() {
        val n = note(tags = "工作, 重要")
        assertTrue(SearchQuery.matchesTags(n, listOf("工作")))
        assertTrue(SearchQuery.matchesTags(n, listOf("工作", "重要")))
        assertFalse(SearchQuery.matchesTags(n, listOf("工作", "紧急")))
        assertFalse(SearchQuery.matchesTags(note(), listOf("工作")))
    }

    @Test
    fun `块条件匹配正文里的块引用`() {
        val n = note(content = "见 [[另一篇#^blk_abc]] 的说明")
        assertTrue(SearchQuery.matchesBlocks(n, listOf("blk_abc")))
        assertFalse(SearchQuery.matchesBlocks(n, listOf("blk_xyz")))
        assertFalse(SearchQuery.matchesBlocks(note(content = "普通正文"), listOf("blk_abc")))
    }

    @Test
    fun `全部条件同时满足才命中`() {
        val n = note(title = "周会纪要", content = "见 [[另一篇#^blk_abc]]", tags = "工作")
        assertTrue(SearchQuery.matches(n, SearchQuery.parse("周会 #工作 ^blk_abc")))
        assertFalse(SearchQuery.matches(n, SearchQuery.parse("周会 #工作 ^blk_zzz")))
    }

    @Test
    fun `大小写折叠不受默认 locale 影响`() {
        val previous = java.util.Locale.getDefault()
        try {
            java.util.Locale.setDefault(java.util.Locale.forLanguageTag("tr-TR"))
            val n = note(title = "ISTANBUL", content = "city")
            assertTrue(SearchQuery.matchesText(n, "istanbul"))
        } finally {
            java.util.Locale.setDefault(previous)
        }
    }

    @Test
    fun `繁简等价：简体能命中繁体`() {
        HanEquiv.load("诗 詩\n经 經\n国 國")
        try {
            val n = note(title = "詩經", content = "风雅颂")
            assertTrue(SearchQuery.matchesText(n, "诗"))
            assertTrue(SearchQuery.matchesText(n, "诗经"))
        } finally {
            HanEquiv.clear()
        }
    }

    @Test
    fun `标题容错：拼错一个字也能命中`() {
        val n = note(title = "周会纪要", content = "")
        assertTrue(SearchQuery.matchesText(n, "周会记要"))
    }

    @Test
    fun `正文不做容错`() {
        // 正文长，容错的代价不划算 —— 只有标题享受容错
        val n = note(title = "标题", content = "周会纪要")
        assertFalse(SearchQuery.matchesText(n, "周会记要"))
    }
}
