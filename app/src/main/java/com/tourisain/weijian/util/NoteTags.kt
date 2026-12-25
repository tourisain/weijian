package com.tourisain.weijian.util

/**
 * 笔记标签的纯逻辑。
 *
 * 标签存在 `NoteEntity.tags` 字段里，是逗号分隔的字符串。
 * 解析 / 拼接 / 清洗散落在视图模型、列表、编辑器各处，这里收成一处，避免各写各的。
 */
object NoteTags {

    /** 逗号分隔的 tags 字段 → 干净的标签列表（去空白、去空项、去重、保持原顺序） */
    fun parse(tags: String?): List<String> =
        tags?.split(",")
            ?.map { it.trim() }
            ?.filter { it.isNotBlank() }
            ?.distinct()
            .orEmpty()

    /** 标签列表 → 逗号分隔的 tags 字段 */
    fun join(tags: List<String>): String =
        parse(tags.joinToString(",")).joinToString(",")

    /** 单个标签名的清洗：逗号是分隔符，不能出现在标签名里 */
    fun sanitize(name: String): String =
        name.trim().replace(",", "").trim()

    /**
     * 从正文里提取 `#标签`。
     *
     * 规则（参照 Memos 的 `markdown/parser/tag.go`）：
     * - `#` 前面不能是 `#`（否则是 Markdown 标题标记）
     * - 标签字符 = 字母 / 数字 / 下划杠 / 连字符 / 斜杠（斜杠留给层级标签）
     * - 长度 1..32
     * - 纯数字不算标签（`#1` 多半是序号）
     *
     * 只做「提取」，不做「删除」——正文是用户原文，删标签会丢内容。
     */
    fun extractFromContent(content: String): List<String> {
        if (!content.contains('#')) return emptyList()
        val out = LinkedHashSet<String>()
        var i = 0
        while (i < content.length) {
            val ch = content[i]
            if (ch != '#') { i++; continue }
            // 前一个字符是 '#' → 是标题标记不是标签
            if (i > 0 && content[i - 1] == '#') { i++; continue }
            var j = i + 1
            while (j < content.length && isTagChar(content[j])) j++
            val name = content.substring(i + 1, j)
            if (name.length in 1..MAX_TAG_LENGTH && !name.all { it.isDigit() }) {
                out.add(name)
            }
            i = if (j > i + 1) j else i + 1
        }
        return out.toList()
    }

    /** 标签字符：Unicode 字母 / 数字 / 下划杠 / 连字符 / 斜杠 */
    private fun isTagChar(c: Char): Boolean =
        c.isLetterOrDigit() || c == '_' || c == '-' || c == '/'

    private const val MAX_TAG_LENGTH = 32
}
