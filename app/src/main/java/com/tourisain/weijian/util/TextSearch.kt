package com.tourisain.weijian.util

/**
 * 编辑页内搜索：命中位置计算与偏移平移。
 *
 * 参照 Markor 的 `frontend/textsearch/TextSearchHandler.java` 与 `Match.java`
 * （调研见方案文档 §2.11）：正文被编辑后，所有命中的位置要随文本变更做 delta 平移，
 * 否则高亮会错位、光标会跳到错误的地方。
 *
 * 纯 Kotlin，好测。
 */
object TextSearch {

    /** 一个命中区间（相对原文的字符偏移，左闭右开） */
    data class Match(val start: Int, val end: Int) {
        val length: Int get() = end - start

        /** 命中区间整体平移（正文在前面插入了 delta 个字符时用） */
        fun shift(delta: Int): Match =
            if (delta == 0) this
            else Match(start + delta, end + delta)

        override fun toString(): String = "Match($start, $end)"
    }

    /**
     * 找出所有命中位置（不区分大小写）。
     *
     * 空查询返回空列表；查询为空白时返回空列表（不是「全部命中」）。
     */
    fun findAll(text: String, query: String, ignoreCase: Boolean = true): List<Match> {
        if (query.isEmpty() || text.isEmpty()) return emptyList()
        val haystack = if (ignoreCase) text.lowercase() else text
        val needle = if (ignoreCase) query.lowercase() else query
        val result = mutableListOf<Match>()
        var index = haystack.indexOf(needle)
        while (index >= 0) {
            result += Match(index, index + needle.length)
            // 从下一个字符继续找，允许命中区间重叠（用户输入 "aa" 时 "aaa" 有两处命中）
            index = haystack.indexOf(needle, index + 1)
        }
        return result
    }

    /**
     * 找出离给定位置最近的命中下标。
     *
     * 光标落在两个命中中间时选更近的那个（Markor 的 `findNearbyIndex`）。
     * 没有命中返回 -1。
     */
    fun findNearbyIndex(position: Int, matches: List<Match>): Int {
        if (matches.isEmpty()) return -1
        var bestIndex = 0
        var bestDistance = Int.MAX_VALUE
        matches.forEachIndexed { index, match ->
            // 距离按「命中区间的中点」算；光标在区间内距离为 0
            val mid = (match.start + match.end) / 2
            val distance = if (position in match.start..match.end) 0 else kotlin.math.abs(position - mid)
            if (distance < bestDistance) {
                bestDistance = distance
                bestIndex = index
            }
        }
        return bestIndex
    }

    /**
     * 正文被编辑后，把命中位置按变更平移。
     *
     * @param changeStart 变更起始位置
     * @param oldLength 变更前的长度
     * @param newLength 变更后的长度
     */
    fun shiftMatches(
        matches: List<Match>,
        changeStart: Int,
        oldLength: Int,
        newLength: Int
    ): List<Match> {
        val delta = newLength - oldLength
        if (delta == 0) return matches
        return matches.mapNotNull { match ->
            when {
                // 变更在命中之后 → 命中位置不受影响
                changeStart >= match.end -> match
                // 变更在命中之前 → 整体后移
                changeStart <= match.start -> match.shift(delta)
                // 变更与命中重叠 → 该命中已失效（内容变了），丢弃
                else -> null
            }
        }
    }
}
