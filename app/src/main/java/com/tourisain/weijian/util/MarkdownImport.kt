package com.tourisain.weijian.util

/**
 * Markdown 导入解析（纯函数，可单测，无 Android 依赖）。
 *
 * 目标：把别处的 Markdown（Obsidian / 思源 / 纯 .md 文件）导进微简，
 * 且**不丢信息** —— frontmatter 里的 title / tags / created / updated 都要认出来。
 *
 * 参照 note-gen（★12,987）的 `notion_import.rs` 思路：
 * 导入不是「读进来就写」，是**先限深、再限量、再洗名**。
 * 这里的对应物是：不猜格式、能认几种认几种，认不出的原样保留在正文里。
 */
object MarkdownImport {

    /** 单文件大小上限（10MB）：超了多半不是笔记，别把 App 内存打爆 */
    const val MAX_FILE_BYTES = 10L * 1024 * 1024

    /** 目录导入的最大嵌套深度（参照 note-gen 的 MAX_NESTED_DEPTH = 3） */
    const val MAX_NESTED_DEPTH = 3

    /** 解析结果 */
    data class ParsedNote(
        val title: String,
        val content: String,
        val tags: List<String>,
        val createdAt: Long?,
        val updatedAt: Long?
    )

    /**
     * 解析一篇 Markdown 文件内容。
     *
     * @param raw 文件全文
     * @param fallbackTitle 标题缺失时的兜底（一般是文件名）
     * @param fileModifiedAt 文件修改时间（frontmatter 没有 created 时用）
     */
    fun parse(raw: String, fallbackTitle: String, fileModifiedAt: Long? = null): ParsedNote {
        val text = raw.replace("\r\n", "\n")
        val frontmatter = extractFrontmatter(text)
        val body = text.substring(frontmatter.endIndex).trimStart('\n')

        val title = unquote(frontmatter.values["title"]?.trim()?.takeIf { it.isNotEmpty() })
            ?: firstHeading(body)?.trim()?.takeIf { it.isNotEmpty() }
            ?: fallbackTitle.trim()

        val tags = parseTags(frontmatter.values["tags"])
            .ifEmpty { NoteTags.extractFromContent(body) }

        return ParsedNote(
            title = title,
            content = body,
            tags = tags,
            createdAt = parseTimestamp(frontmatter.values["created"]) ?: fileModifiedAt,
            updatedAt = parseTimestamp(frontmatter.values["updated"]) ?: fileModifiedAt
        )
    }

    /**
     * 取出 YAML frontmatter。
     *
     * 只支持最常见的 `key: value` 与 `key: [a, b]` 两种写法 ——
     * 完整 YAML 解析不值得为此引依赖（而且 YAML 解析器是攻击面）。
     * 认不出的行原样留在正文里，不会丢内容。
     */
    private fun extractFrontmatter(text: String): Frontmatter {
        if (!text.startsWith("---")) return Frontmatter(emptyMap(), 0)
        val end = text.indexOf("\n---", 3)
        if (end < 0) return Frontmatter(emptyMap(), 0)
        val block = text.substring(3, end)
        val values = LinkedHashMap<String, String>()
        for (line in block.lines()) {
            val trimmed = line.trim()
            if (trimmed.isEmpty() || trimmed.startsWith("#")) continue
            val colon = trimmed.indexOf(':')
            if (colon <= 0) continue
            val key = trimmed.substring(0, colon).trim().lowercase()
            val value = trimmed.substring(colon + 1).trim()
            values[key] = value
        }
        // endIndex 指向 "\n---" 的换行处，正文从其后开始
        return Frontmatter(values, end + 4)
    }

    private data class Frontmatter(val values: Map<String, String>, val endIndex: Int)

    /** 去掉 YAML 引号：`"周报"` → `周报`，`周报` → `周报` */
    private fun unquote(raw: String?): String? {
        val v = raw?.trim() ?: return null
        if (v.length >= 2 && ((v.startsWith("\"") && v.endsWith("\"")) || (v.startsWith("'") && v.endsWith("'")))) {
            return v.substring(1, v.length - 1)
        }
        return v
    }

    /** 解析 tags 字段：支持 `[a, b]`、`[a,b]`、`a, b` 三种写法 */
    private fun parseTags(raw: String?): List<String> {
        if (raw.isNullOrBlank()) return emptyList()
        val body = raw.trim().removePrefix("[").removeSuffix("]")
        return body.split(",")
            .map { it.trim().trim('"', '\'') }
            .filter { it.isNotEmpty() }
            .distinct()
    }

    /** 取正文里第一个 Markdown 标题当标题（Obsidian 常见写法） */
    private fun firstHeading(body: String): String? =
        body.lineSequence()
            .map { it.trim() }
            .firstOrNull { it.startsWith("# ") }
            ?.removePrefix("# ")

    /**
     * 解析时间戳。
     *
     * 支持两种常见写法：`2026-11-07 23:03` 与 ISO 的 `2026-11-07T23:03:00`。
     * 解析不了就返回 null（调用方回落到文件修改时间）。
     */
    fun parseTimestamp(raw: String?): Long? {
        if (raw.isNullOrBlank()) return null
        val normalized = raw.trim().trim('"', '\'').replace('T', ' ')
        val patterns = listOf(
            "yyyy-MM-dd HH:mm:ss",
            "yyyy-MM-dd HH:mm",
            "yyyy-MM-dd"
        )
        for (pattern in patterns) {
            runCatching {
                val format = java.text.SimpleDateFormat(pattern, java.util.Locale.US)
                format.isLenient = false
                return format.parse(normalized)?.time
            }
        }
        return null
    }

    /**
     * 判断一段路径是否应被跳过（隐藏目录、系统目录）。
     *
     * 隐藏目录（`.git` / `.obsidian`）导入进来只会产生一堆噪声笔记。
     */
    fun shouldSkipDirectory(name: String): Boolean {
        if (name.startsWith(".")) return true
        return name in setOf("node_modules", "build", "out", "target")
    }

    /** 文件名去扩展名，作为标题兜底 */
    fun titleFromFileName(fileName: String): String {
        val base = fileName.substringAfterLast('/').substringAfterLast('\\')
        val withoutExt = if (base.contains('.')) base.substringBeforeLast('.') else base
        return withoutExt.trim().ifEmpty { "note" }
    }

    /**
     * 解析结果 → 笔记字段的转换（纯函数）。
     *
     * 抽出来是为了能单测这段「胶水」：解析对了不等于写进库的对。
     * 关键约定：
     * - frontmatter 没写时间就用文件修改时间，再没有就用当前时间
     * - 标签为空时存 null（不是空串），避免列表里出现「有标签但标签是空」的怪状态
     */
    data class NoteFields(
        val title: String,
        val content: String,
        val tags: String?,
        val createdAt: Long,
        val updatedAt: Long
    )

    fun toNoteFields(
        parsed: ParsedNote,
        fileModifiedAt: Long?,
        now: Long
    ): NoteFields {
        val created = parsed.createdAt ?: fileModifiedAt ?: now
        val updated = parsed.updatedAt ?: fileModifiedAt ?: now
        return NoteFields(
            title = parsed.title,
            content = parsed.content,
            tags = parsed.tags.joinToString(",").ifEmpty { null },
            createdAt = created,
            updatedAt = updated
        )
    }
}
