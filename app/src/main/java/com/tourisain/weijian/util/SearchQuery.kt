package com.tourisain.weijian.util

import com.tourisain.weijian.data.database.entity.NoteEntity
import java.util.Locale

/**
 * 搜索查询解析：`#标签` / `^块` 前缀语法 + 普通关键词。
 *
 * 参照 Joplin 的标签查询与 Obsidian 的 `#标签` 习惯（调研见方案文档 §13.4 B11）。
 * 只做最轻的一层：前缀过滤，不引入查询语言（§11 明确不做查询语言）。
 *
 * 大小写折叠一律用 `Locale.ROOT`：默认 locale 在土耳其语环境下会把 `I` 折成 `ı`，
 * 那样搜「istanbul」就找不到「ISTANBUL」（KnowNote 的 `FtsText.kt` 记了这个坑）。
 *
 * 纯函数，好测；搜索界面与 ViewModel 共用一份判定，避免两处逻辑不一致。
 */
object SearchQuery {

    /** 解析结果：普通文本词、标签条件、块条件 */
    data class Parsed(
        /** 普通关键词（已去掉 `#`/`^` 前缀词） */
        val text: String,
        /** `#标签` 条件（不含 `#`，小写） */
        val tags: List<String>,
        /** `^块` 条件（不含 `^`）：块 id 前缀 */
        val blockIds: List<String>
    ) {
        /** 没有任何条件：等价于「匹配全部」 */
        val isEmpty: Boolean get() = text.isBlank() && tags.isEmpty() && blockIds.isEmpty()
    }

    /**
     * 解析查询串。
     *
     * 规则：空白分隔；`#xxx` 是标签条件，`^xxx` 是块条件，其余拼成普通关键词。
     * 同一前缀可出现多次（AND 关系），例如 `#工作 #重要 会议`。
     */
    fun parse(query: String): Parsed {
        val textParts = mutableListOf<String>()
        val tags = mutableListOf<String>()
        val blockIds = mutableListOf<String>()
        for (token in query.trim().split(whitespaceRegex)) {
            when {
                token.startsWith("#") -> {
                    // 单独一个 "#" 不是有效条件，也不是有意义的关键词，直接丢掉
                    val tag = token.substring(1).trim().lowercase(Locale.ROOT)
                    if (tag.isNotEmpty()) tags += tag
                }
                token.startsWith("^") -> {
                    val block = token.substring(1).trim().lowercase(Locale.ROOT)
                    if (block.isNotEmpty()) blockIds += block
                }
                else -> if (token.isNotEmpty()) textParts += token
            }
        }
        return Parsed(text = textParts.joinToString(" "), tags = tags, blockIds = blockIds)
    }

    /** 标签词：笔记的 tags 字段（逗号分隔）里命中任一条件即可 */
    fun matchesTags(note: NoteEntity, tags: List<String>): Boolean {
        if (tags.isEmpty()) return true
        val noteTags = note.tags?.split(",")?.map { it.trim().lowercase(Locale.ROOT) }?.filter { it.isNotEmpty() }
            ?: return false
        return tags.all { wanted -> noteTags.any { it == wanted } }
    }

    /**
     * 块条件：正文里出现 `[[某标题#^块id]]` 形式的块引用即命中。
     *
     * 只按正文里的引用字面量判定，不查库——搜索时正文是唯一可靠的来源，
     * 而块引用本身就是要让用户「按引用反查」。
     */
    fun matchesBlocks(note: NoteEntity, blockIds: List<String>): Boolean {
        if (blockIds.isEmpty()) return true
        val content = note.content.lowercase(Locale.ROOT)
        return blockIds.all { wanted -> content.contains("#^$wanted") }
    }

    /**
     * 普通关键词：标题或正文包含全部词。
     *
     * 标题额外允许**容错一个错误**（拼音输入法选错字很常见）—— 正文不做，
     * 因为正文长、每次搜索多算一遍编辑距离不划算（调研见方案文档 §2.13）。
     */
    fun matchesText(note: NoteEntity, text: String): Boolean {
        if (text.isBlank()) return true
        val words = text.lowercase(Locale.ROOT).split(whitespaceRegex).filter { it.isNotEmpty() }
        val title = note.title.lowercase(Locale.ROOT)
        val content = note.content.lowercase(Locale.ROOT)
        return words.all { word ->
            title.contains(word) || content.contains(word) ||
                // 繁简等价：搜「诗」也能命中「詩」（对照表未载入时自动退化为普通匹配）
                HanEquiv.matches(word, title) || HanEquiv.matches(word, content) ||
                // 标题容错：拼错一个字也能找到
                FuzzyMatch.matchesWord(word, title)
        }
    }

    /** 全部条件都满足才算命中 */
    fun matches(note: NoteEntity, parsed: Parsed): Boolean =
        matchesText(note, parsed.text) &&
            matchesTags(note, parsed.tags) &&
            matchesBlocks(note, parsed.blockIds)

    private val whitespaceRegex = Regex("\\s+")
}
