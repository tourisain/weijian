package com.tourisain.weijian.util

/**
 * 命令面板的相关度打分（纯函数，可 JVM 单测）。
 *
 * 原来是布尔 contains，命中后按命令在列表里的固定顺序排 —— 搜「图」时「关系图」未必排前面。
 * 现在按 前缀 > 标题包含 > 关键词包含 > 子序列 打分。
 */
object CommandScore {

    /** 0 = 不匹配；正数越大越相关 */
    fun score(title: String, keywords: String, query: String): Int {
        val q = query.trim().lowercase()
        if (q.isBlank()) return 0
        val t = title.lowercase()
        val k = keywords.lowercase()
        return when {
            t.startsWith(q) -> 100
            t.contains(q) -> 80
            k.contains(q) -> 60
            else -> if (isSubsequence(q, t) || isSubsequence(q, k)) 30 else 0
        }
    }

    /** q 的字符是否按顺序出现在 s 里（子序列匹配，如「关系」能命中「关系图」） */
    fun isSubsequence(q: String, s: String): Boolean {
        var i = 0
        for (ch in s) {
            if (i < q.length && q[i] == ch) i++
        }
        return i == q.length
    }
}
