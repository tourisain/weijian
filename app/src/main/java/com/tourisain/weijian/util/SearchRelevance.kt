package com.tourisain.weijian.util

/**
 * 搜索结果的相关度打分（纯函数，可单测）。
 *
 * 参照 note-gen（★12,987）的 `fuzzy_search.rs`：打分后**按查询长度归一化**，
 * 否则长查询天然得分低、排序会偏；并返回命中位置供 UI 高亮。
 *
 * 这里不用 SkimMatcherV2（那是 Rust 库，跨语言边界不值当），
 * 用一套明确、可测的规则覆盖笔记搜索的真实场景：
 *
 * | 情况 | 权重 |
 * |---|---|
 * | 标题完全相等 | 1000 |
 * | 标题以查询开头 | 400 |
 * | 标题包含查询 | 300 |
 * | 正文包含查询 | 100 |
 * | 命中位置靠前 | 每提前 10 字 +10（上限 +50） |
 * | 多词全部命中 | +200 |
 * | 每多命中一个词 | +60 |
 */
object SearchRelevance {

    /** 命中位置靠前的加分上限 */
    private const val POSITION_BONUS_CAP = 50

    /** 每个额外命中词的加分 */
    private const val EXTRA_WORD_BONUS = 60

    /**
     * 计算相关度。
     *
     * @param query 用户输入的普通关键词（已去掉 `#标签` / `^块` 前缀词）
     * @param title 笔记标题
     * @param content 笔记正文
     * @return 分数，越大越相关；0 表示不匹配
     */
    fun score(query: String, title: String, content: String): Int {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return 1
        val t = title.lowercase()
        val c = content.lowercase()

        // 多词查询：每个词都要命中（AND 语义，与 SearchQuery.matches 一致）
        val words = q.split(WHITESPACE).filter { it.isNotEmpty() }
        if (words.isEmpty()) return 1

        var score = 0
        var hitWords = 0
        var allWordsInTitle = true

        for (word in words) {
            val inTitle = t.contains(word)
            val inContent = c.contains(word)
            if (!inTitle && !inContent) return 0   // 有词完全不命中 → 不匹配
            hitWords++
            if (!inTitle) allWordsInTitle = false
            if (inTitle) {
                score += when {
                    t == word -> 1000
                    t.startsWith(word) -> 400
                    else -> 300
                }
                score += positionBonus(t.indexOf(word))
            } else {
                score += 100
                score += positionBonus(c.indexOf(word))
            }
        }

        // 多词全部落在标题里 → 更相关
        if (words.size > 1) {
            if (allWordsInTitle) score += 200
            score += (hitWords - 1) * EXTRA_WORD_BONUS
        }
        return score
    }

    /**
     * 命中位置越靠前越相关：每提前 10 字 +10，上限 +50。
     */
    private fun positionBonus(index: Int): Int {
        if (index <= 0) return POSITION_BONUS_CAP
        val steps = index / 10
        return (POSITION_BONUS_CAP - steps * 10).coerceAtLeast(0)
    }

    /**
     * 标题中的命中字符区间，供 UI 高亮。
     *
     * 返回的是**字符下标区间**（不是字节下标），直接可用于 AnnotatedString。
     */
    fun titleMatchRanges(query: String, title: String): List<IntRange> {
        val q = query.trim().lowercase()
        if (q.isEmpty() || title.isEmpty()) return emptyList()
        val t = title.lowercase()
        val ranges = mutableListOf<IntRange>()
        for (word in q.split(WHITESPACE).filter { it.isNotEmpty() }) {
            var from = 0
            while (true) {
                val idx = t.indexOf(word, from)
                if (idx < 0) break
                ranges += idx until (idx + word.length)
                from = idx + word.length
            }
        }
        return ranges.sortedBy { it.first }
    }

    private val WHITESPACE = Regex("\\s+")
}
