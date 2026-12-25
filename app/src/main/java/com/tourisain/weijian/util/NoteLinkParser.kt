package com.tourisain.weijian.util

/**
 * 解析出来的一条链接。
 *
 * 正文里形如 `[[目标标题]]` 的标记会被解析成链接。
 * - 目标允许暂不存在（先写链接，之后再建笔记）
 * - 支持 `[[标题|显示文本]]`，只取标题部分
 * - 支持 `[[标题#小节]]`，跳到目标笔记里的同名标题行
 * - 支持 `[[标题#^blk_xxxx]]`，**块级引用**：指向目标笔记里的某一段
 */
data class ParsedLink(
    /** 原始标记文本 */
    val raw: String,
    /** 目标标题 */
    val title: String,
    /** `#` 后面的锚点；null = 没有锚点 */
    val anchor: String? = null,
    /** `|` 后面的显示文本 */
    val display: String? = null
) {
    /** 块引用目标 id；非块引用为 null */
    val blockId: String?
        get() = anchor?.takeIf { it.startsWith("^") }?.substring(1)?.takeIf { it.isNotBlank() }
}

/** 一条块级引用：目标笔记标题 + 块 id */
data class BlockRef(val title: String, val blockId: String)

object NoteLinkParser {

    private val LINK_REGEX = Regex("""\[\[([^\[\]\n|#]+)(?:#([^\[\]\n|]*))?(?:\|([^\[\]\n]*))?]]""")

    /** 解析正文里的全部链接 */
    fun parse(content: String): List<ParsedLink> {
        if (content.isEmpty()) return emptyList()
        return LINK_REGEX.findAll(content).map { m ->
            ParsedLink(
                raw = m.value,
                title = m.groupValues[1].trim(),
                anchor = m.groupValues[2].takeIf { it.isNotEmpty() },
                display = m.groupValues[3].takeIf { it.isNotEmpty() }
            )
        }.toList()
    }

    /** 抽出正文里所有链接目标标题（去重、保持出现顺序、去掉首尾空白） */
    fun extractTargets(content: String): List<String> {
        val seen = LinkedHashSet<String>()
        for (p in parse(content)) {
            if (p.title.isNotEmpty()) seen.add(p.title)
        }
        return seen.toList()
    }

    /** 抽出正文里的块级引用（`[[标题#^blk_xxx]]`） */
    fun extractBlockRefs(content: String): List<BlockRef> =
        parse(content).mapNotNull { p -> p.blockId?.let { BlockRef(p.title, it) } }

    /** 正文里是否包含链接 */
    fun hasLinks(content: String): Boolean = LINK_REGEX.containsMatchIn(content)

    /**
     * 把正文里的链接标记整段挖空（用空格占位，**保持其余内容的下标不变**）。
     *
     * 用来判断「某段文字出现在链接之外」——未链接提及要靠它排除已建链接的位置。
     */
    fun maskLinks(content: String): String {
        if (content.isEmpty()) return content
        val chars = content.toCharArray()
        for (m in LINK_REGEX.findAll(content)) {
            for (i in m.range) {
                if (i in chars.indices) chars[i] = ' '
            }
        }
        return String(chars)
    }
}
