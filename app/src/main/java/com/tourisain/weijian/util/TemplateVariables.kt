package com.tourisain.weijian.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * 模板变量与 frontmatter。
 *
 * - **变量**：`{{date}}` / `{{time}}` / `{{title}}`（沿用 Obsidian 的模板变量范式，
 *   见方案文档 §2.5）
 * - **frontmatter**：正文开头的 `---` 块里 `键: 值` 会在插入时并入笔记属性，
 *   并从正文里去掉 —— 属性存库、正文保持干净（与块 ID 同一决策）
 *
 * 纯函数，好测。
 */
object TemplateVariables {

    /** 模板里可用的变量 */
    const val VAR_DATE = "date"
    const val VAR_TIME = "time"
    const val VAR_TITLE = "title"

    private val VAR_REGEX = Regex("""\{\{(date|time|title)\}\}""")
    private val FRONTMATTER_REGEX = Regex("""^\s*---\s*\n(.*?)\n---\s*\n?""", RegexOption.DOT_MATCHES_ALL)

    /** 模板插值结果：替换后的标题 / 正文 + 要并入笔记的属性 */
    data class Result(
        val title: String,
        val content: String,
        val properties: List<Property>
    )

    /** 一条属性（来自 frontmatter） */
    data class Property(val key: String, val value: String)

    /**
     * 应用变量与 frontmatter。
     *
     * @param templateTitle 模板标题（`{{title}}` 取它）
     * @param templateContent 模板正文（可含 frontmatter 与变量）
     */
    fun apply(
        templateTitle: String,
        templateContent: String,
        now: Date = Date(),
        locale: Locale = Locale.getDefault()
    ): Result {
        val (body, frontmatter) = splitFrontmatter(templateContent)
        val date = SimpleDateFormat("yyyy-MM-dd", locale).format(now)
        val time = SimpleDateFormat("HH:mm", locale).format(now)
        val title = templateTitle

        fun substitute(text: String): String = VAR_REGEX.replace(text) { m ->
            when (m.groupValues[1]) {
                VAR_DATE -> date
                VAR_TIME -> time
                VAR_TITLE -> title
                else -> m.value
            }
        }

        return Result(
            title = title,
            content = substitute(body).trimStart('\n'),
            // frontmatter 里也可以用变量（如「日期: {{date}}」）
            properties = parseFrontmatter(substitute(frontmatter))
        )
    }

    /** 拆出 frontmatter 块；没有则原样返回 */
    private fun splitFrontmatter(content: String): Pair<String, String> {
        val m = FRONTMATTER_REGEX.find(content) ?: return content to ""
        return content.removeRange(m.range).trimStart('\n') to (m.groupValues[1] ?: "")
    }

    /**
     * 解析 flat frontmatter：`键: 值` 每行一条。
     *
     * 只支持平铺的键值对（不引 YAML 依赖）；`#` 开头是注释，忽略；
     * 没有冒号的行忽略。
     */
    fun parseFrontmatter(block: String): List<Property> {
        if (block.isBlank()) return emptyList()
        return block.lines().mapNotNull { line ->
            val trimmed = line.trim()
            if (trimmed.isEmpty() || trimmed.startsWith("#")) return@mapNotNull null
            val idx = trimmed.indexOf(':')
            if (idx <= 0) return@mapNotNull null
            val key = trimmed.substring(0, idx).trim()
            val value = trimmed.substring(idx + 1).trim().trim('"', '\'')
            if (key.isEmpty()) null else Property(key, value)
        }
    }
}
