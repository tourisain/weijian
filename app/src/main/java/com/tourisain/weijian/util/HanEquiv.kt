package com.tourisain.weijian.util

/**
 * 简繁等价：搜「诗」也能命中「詩」。
 *
 * 参照思源笔记的 `kernel/search/hanconv.go`（调研见方案文档 §2.10）：
 * 把查询关键字逐字展开成「等价字符类」，于是繁简两种写法互查得到。
 *
 * 对照表来自 OpenCC 的 `TSCharacters.txt`（Apache-2.0），已随包放在 `assets/han_equivalents.txt`。
 *
 * **表是注入进来的**：Android 侧用 assets 读，JVM 单测直接塞字符串，
 * 于是匹配逻辑本身是纯 Kotlin、可单测的（不依赖 Android，也不依赖文件 IO）。
 */
object HanEquiv {

    /** 字 → 它的等价字（含自己） */
    @Volatile
    private var table: Map<String, List<String>> = emptyMap()

    /** 载入对照表文本：每行一组等价字，空格分隔（`#` 开头是注释） */
    fun load(content: String) {
        val map = HashMap<String, List<String>>()
        content.lineSequence().forEach { line ->
            if (line.isBlank() || line.startsWith("#")) return@forEach
            val parts = line.split(' ').filter { it.isNotEmpty() }
            if (parts.size < 2) return@forEach
            parts.forEach { ch -> map[ch] = parts }
        }
        table = map
    }

    /** 清空（测试用） */
    fun clear() {
        table = emptyMap()
    }

    /** 表是否已载入 */
    val isLoaded: Boolean get() = table.isNotEmpty()

    /** 某字的等价字（含自己）；不在表里就只返回自己 */
    fun equivalentsOf(ch: String): List<String> = table[ch] ?: listOf(ch)

    /**
     * 把查询展开成「字 → 候选字」的映射。
     *
     * 调用方按位判断即可，不必构造正则。
     */
    fun expand(query: String): Map<String, List<String>> =
        query.map { ch -> ch.toString() to equivalentsOf(ch.toString()) }.toMap()

    /**
     * 查询是否命中文本：每个查询字都要在文本里找到**任一等价字**。
     *
     * 空查询命中一切（与其它判定一致）。
     */
    fun matches(query: String, text: String): Boolean {
        if (query.isEmpty()) return true
        val haystack = text.lowercase()
        return query.all { ch ->
            val chLower = ch.toString().lowercase()
            equivalentsOf(chLower).any { haystack.contains(it) }
        }
    }
}
