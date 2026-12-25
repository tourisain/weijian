package com.tourisain.weijian.util

/**
 * 搜索容错：拼错也能搜到。
 *
 * 参照 uFuzzy 的 `SingleError` 模式（调研见方案文档 §2.13）：每个词容忍**一个**错误
 * （替换 / 转置 / 插入 / 删除，即 Damerau-Levenshtein 距离 = 1）。
 *
 * 中文场景特别需要：拼音输入法选错字很常见，「会议纪要」搜不到「会意纪要」
 * 就等于搜不到。代价是每次搜索要多算一遍编辑距离，所以**只用于标题**
 * （标题短），正文仍走严格子串匹配。
 *
 * 纯 Kotlin，无 Android 依赖，可单测。
 */
object FuzzyMatch {

    /**
     * 单个词的容错匹配。
     *
     * @param query 查询词
     * @param target 被匹配的目标（标题）
     * @return 是否匹配
     */
    fun matchesWord(query: String, target: String): Boolean {
        if (query.isEmpty()) return true
        val q = query.lowercase()
        val t = target.lowercase()
        if (t.contains(q)) return true
        // 前缀匹配：搜「会议」命中「会议纪要」（MiniSearch 的 prefix 选项）
        if (t.startsWith(q)) return true
        // 太短的词容错会误报（「a」几乎能匹配任何东西）
        if (q.length < 2) return false
        return hasEditDistanceAtMostOne(q, t)
    }

    /**
     * 整句查询的容错匹配：**每个词**都要在目标里找到。
     *
     * @param query 查询串（可含空格分词）
     * @param target 被匹配的目标（标题）
     */
    fun matches(query: String, target: String): Boolean {
        if (query.isBlank()) return true
        val words = query.lowercase().split(WHITESPACE).filter { it.isNotEmpty() }
        if (words.isEmpty()) return true
        return words.all { matchesWord(it, target) }
    }

    /**
     * 两个串的编辑距离是否 ≤ 1（Damerau-Levenshtein：多算一步「相邻字符转置」）。
     *
     * 用两指针：第一次不同时，若两串等长，尝试「相邻转置」，否则算一次替换；
     * 若长度差 1，跳过较长串的一个字符。
     */
    fun hasEditDistanceAtMostOne(a: String, b: String): Boolean {
        val n = a.length
        val m = b.length
        if (kotlin.math.abs(n - m) > 1) return false
        if (a == b) return true

        var i = 0
        var j = 0
        var diffFound = false

        while (i < n && j < m) {
            if (a[i] == b[j]) {
                i++
                j++
                continue
            }
            // 第二处不同 → 超过 1 次编辑
            if (diffFound) return false
            diffFound = true

            if (n == m) {
                // 等长：可能是替换，也可能是相邻转置
                if (i + 1 < n && j + 1 < m &&
                    a[i] == b[j + 1] && a[i + 1] == b[j]
                ) {
                    // 相邻转置：跳过两个字符
                    i += 2
                    j += 2
                    continue
                }
                // 替换：跳过两个字符各一个
                i++
                j++
                continue
            }

            // 长度差 1：跳过较长串的一个字符（较短的那边不动）
            if (n > m) {
                i++
            } else {
                j++
            }
        }

        // 剩下的尾巴必须最多只有一个字符（否则说明还有一处不同）
        return (n - i) <= 1 && (m - j) <= 1
    }

    private val WHITESPACE = Regex("\\s+")
}
