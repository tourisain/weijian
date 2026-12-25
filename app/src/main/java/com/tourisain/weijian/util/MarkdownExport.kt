package com.tourisain.weijian.util

/**
 * 导出单篇笔记为 Markdown（带 YAML frontmatter）。
 *
 * frontmatter 字段沿用 Obsidian / Joplin 生态的常见约定，保证导出文件在别的
 * Markdown 工具里也能被识别。
 */
fun buildMarkdownExport(
    title: String,
    content: String,
    tags: String?,
    createdAt: Long,
    updatedAt: Long
): String {
    val sb = StringBuilder()
    sb.append("---\n")
    sb.append("title: \"").append(yamlEscape(title)).append("\"\n")
    val tagList = normalizeTags(tags)
    if (tagList.isNotEmpty()) {
        sb.append("tags: [").append(tagList.joinToString(", ") { "\"${yamlEscape(it)}\"" }).append("]\n")
    }
    sb.append("created: ").append(formatTimestamp(createdAt)).append("\n")
    sb.append("updated: ").append(formatTimestamp(updatedAt)).append("\n")
    sb.append("---\n\n")
    sb.append(content)
    if (!content.endsWith("\n")) sb.append("\n")
    return sb.toString()
}

/**
 * 规范化标签：去重 + 按字典序排序。
 *
 * 导出文件在别的工具里要稳定有序（todo.txt 约定：行首字段可被 `sort` 直接排序，
 * 调研见方案文档 §2.12）—— 否则同一篇笔记两次导出的 diff 会平白多出一堆噪声。
 */
fun normalizeTags(tags: String?): List<String> =
    tags?.split(",")
        ?.map { it.trim() }
        ?.filter { it.isNotEmpty() }
        ?.distinct()
        ?.sorted()
        .orEmpty()

/** YAML 双引号字符串转义：反斜杠与双引号。 */
private fun yamlEscape(raw: String): String =
    raw.replace("\\", "\\\\").replace("\"", "\\\"")

/** 文件名里不能出现的字符 */
private val ILLEGAL_FILENAME_CHARS = Regex("""[\\/:*?"<>|\r\n]""")

/** 生成安全的导出文件名：替换文件系统不允许的字符，空标题回落到 fallback。 */
fun safeFileName(raw: String, fallback: String = "note"): String {
    val cleaned = raw.trim().replace(ILLEGAL_FILENAME_CHARS, "_").trim().take(80)
    return if (cleaned.isBlank()) fallback else cleaned
}

private fun formatTimestamp(millis: Long): String {
    val cal = java.util.Calendar.getInstance()
    cal.timeInMillis = millis
    return String.format(
        java.util.Locale.US,
        "%04d-%02d-%02d %02d:%02d",
        cal.get(java.util.Calendar.YEAR),
        cal.get(java.util.Calendar.MONTH) + 1,
        cal.get(java.util.Calendar.DAY_OF_MONTH),
        cal.get(java.util.Calendar.HOUR_OF_DAY),
        cal.get(java.util.Calendar.MINUTE)
    )
}
