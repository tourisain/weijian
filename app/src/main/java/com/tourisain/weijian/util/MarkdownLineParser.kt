package com.tourisain.weijian.util

import org.intellij.markdown.MarkdownElementTypes
import org.intellij.markdown.MarkdownTokenTypes
import org.intellij.markdown.ast.ASTNode
import org.intellij.markdown.ast.getTextInNode
import org.intellij.markdown.flavours.gfm.GFMElementTypes
import org.intellij.markdown.flavours.gfm.GFMFlavourDescriptor
import org.intellij.markdown.parser.MarkdownParser

/**
 * 单行 Markdown 的分类（预览态与编辑态共用一套判定）。
 *
 * 为什么要有它：预览态原来直接对 `trim()` 后的行做前缀匹配，而 `trim()` 会去掉行尾空格，
 * 于是模板里常见的空列表项全部落空：
 * - `"- "`   → trim 后是 `"-"`   → 不匹配 `"- "` → 被当普通段落，**显示字面量减号**
 * - `"- [ ] "` → trim 后是 `"- [ ]"` → 不匹配 `"- [ ] "` → **显示字面量待办标记**
 * - `"> "`   → trim 后是 `">"`   → **显示字面量大于号**
 * - `"1. "`  → trim 后是 `"1."`  → **显示字面量序号**
 * 结果是同一份模板在预览里是一屏符号乱码，和编辑态对不上。
 *
 * 这里改成「先按前缀判定，再把剩余内容 trim 掉」，空项也能正确归类。
 */
enum class MarkdownLineKind {
    HEADING,
    DIVIDER,
    QUOTE,
    TASK_DONE,
    TASK_TODO,
    UNORDERED,
    ORDERED,
    TABLE,
    BLANK,
    PARAGRAPH
}

/**
 * 一行的分类结果。
 *
 * @property text 去掉行首标记后的内容
 * @property level 标题层级（1–3）
 * @property marker 行首标记的**原文**（如 `"1. "` / `"- "` / `"## "`）。
 *   编辑态按它的长度透明化 / 替换，预览态把其中的序号显示出来。
 */
data class MarkdownLine(
    val kind: MarkdownLineKind,
    val text: String = "",
    val level: Int = 0,
    val marker: String = ""
) {
    /** 行首标记的字符数（编辑态靠它保持输出与原文 1:1） */
    val markerLength: Int get() = marker.length
}

object MarkdownLineParser {

    private val ORDERED_ITEM = Regex("""^(\d+)\.\s*(.*)$""")

    /** 判定单行（传入原始行，内部自行 trim；缩进由调用方另行处理） */
    fun classify(line: String): MarkdownLine {
        val trimmed = line.trim()

        if (trimmed.isEmpty()) return MarkdownLine(MarkdownLineKind.BLANK)
        if (trimmed == "---") return MarkdownLine(MarkdownLineKind.DIVIDER, marker = "---")

        // 表格行：以 | 开头并以 | 结尾
        if (trimmed.startsWith("|") && trimmed.endsWith("|")) {
            return MarkdownLine(MarkdownLineKind.TABLE, trimmed)
        }

        // 标题：必须带空格，避免把 "###tag" 误判成标题
        headingLevel(trimmed)?.let { level ->
            return MarkdownLine(
                kind = MarkdownLineKind.HEADING,
                text = trimmed.drop(level + 1).trim(),
                level = level,
                marker = trimmed.substring(0, level + 1)
            )
        }

        // 引用（空引用也要认：">"）
        if (trimmed == ">") return MarkdownLine(MarkdownLineKind.QUOTE, "", marker = ">")
        if (trimmed.startsWith("> ")) {
            return MarkdownLine(
                MarkdownLineKind.QUOTE, trimmed.removePrefix("> ").trim(), marker = "> "
            )
        }

        // 待办（空待办也要认："-[ ]"）
        if (trimmed.startsWith("- [x]", ignoreCase = true)) {
            val text = trimmed.removePrefix("- [x]").removePrefix("- [X]").trim()
            val len = taskMarkerLength(trimmed)
            return MarkdownLine(
                MarkdownLineKind.TASK_DONE, text, marker = trimmed.substring(0, len)
            )
        }
        if (trimmed.startsWith("- [ ]")) {
            val text = trimmed.removePrefix("- [ ]").trim()
            val len = taskMarkerLength(trimmed)
            return MarkdownLine(
                MarkdownLineKind.TASK_TODO, text, marker = trimmed.substring(0, len)
            )
        }

        // 无序列表（空项也要认："-"）
        if (trimmed == "-" || trimmed == "*") {
            return MarkdownLine(MarkdownLineKind.UNORDERED, "", marker = trimmed)
        }
        if (trimmed.startsWith("- ")) {
            return MarkdownLine(
                MarkdownLineKind.UNORDERED, trimmed.removePrefix("- ").trim(), marker = "- "
            )
        }
        if (trimmed.startsWith("* ") && !trimmed.startsWith("**")) {
            return MarkdownLine(
                MarkdownLineKind.UNORDERED, trimmed.removePrefix("* ").trim(), marker = "* "
            )
        }

        // 有序列表（空项也要认："1."）—— 序号是内容的一部分，预览与编辑都要显示
        ORDERED_ITEM.matchEntire(trimmed)?.let { m ->
            val dot = trimmed.indexOf('.')
            val markerLength = if (trimmed.length > dot + 1 && trimmed[dot + 1].isWhitespace()) dot + 2 else dot + 1
            return MarkdownLine(
                MarkdownLineKind.ORDERED,
                m.groupValues[2].trim(),
                marker = trimmed.substring(0, markerLength)
            )
        }

        return MarkdownLine(MarkdownLineKind.PARAGRAPH, trimmed)
    }

    /** "- [ ]" 5 个字符；"- [ ] " 6 个字符 */
    private fun taskMarkerLength(trimmed: String): Int =
        if (trimmed.length > 5 && trimmed[5].isWhitespace()) 6 else 5

    /** "# " / "## " / "### " → 层级；不是标题返回 null */
    private fun headingLevel(trimmed: String): Int? {
        val hashes = trimmed.takeWhile { it == '#' }.length
        if (hashes == 0 || hashes > 3) return null
        if (!trimmed.startsWith("#".repeat(hashes) + " ")) return null
        return hashes
    }

    /** 微简的双链写法：[[笔记]] / [[笔记|显示名]] */
    private val WIKI_LINK = Regex("""\[\[([^\]|]+)(?:\|[^\]]+)?]]""")

    /** CommonMark 转义：反斜杠 + 可转义标点 → 标点本身（`\*` → `*`） */
    private val ESCAPED = Regex("""\\([!"#$%&'()*+,\-./:;<=>?@\[\]\\^_`{|}~])""")

    /**
     * 正文 → 纯文本摘要（列表页 / 搜索结果用）。
     *
     * 行内标记交给 CommonMark 解析器（org.jetbrains:markdown，GFM 方言）处理：
     * 转义（`\*`）、行内代码（`` `a * b` ``）、链接、图片 alt、表格单元格都按 CommonMark 语义走。
     * 之前是自己写正则，结果两处出错：
     *  - `这是 \*字面量\*` 被剥成 `这是 \字面量\`（反斜杠留着、星号没了）
     *  - 表格里的 `a \| b` 被当成两格（转义竖线没被认出来）
     *
     * 微简的两个扩展 CommonMark 不认，这里补回来：双链 `[[笔记]]` → 笔记、待办 `- [ ]` → 去掉勾选框。
     */
    fun plainText(content: String, maxChars: Int = 120): String {
        val flat = commonmarkPlainText(content.take(SUMMARY_INPUT_LIMIT))
            .replace(ESCAPED, "$1")
            .replace(WHITESPACE_RUN, " ")
            .trim()
        return if (flat.length <= maxChars) flat else flat.take(maxChars).trimEnd() + "…"
    }

    /** 摘要只看开头这么多字：够拼出 120 字摘要，又不至于让长笔记的解析拖慢列表 */
    private const val SUMMARY_INPUT_LIMIT = 800

    /** 连续空白压成一个空格（列表页每条笔记都要跑一次，别每次现编译正则） */
    private val WHITESPACE_RUN = Regex("""\s+""")

    private val GFM = GFMFlavourDescriptor()

    /**
     * CommonMark 解析器复用。
     *
     * MarkdownParser 本身不存跨文档状态（每次调用内部都会新建 InlineBuilder / TopLevelBuilder），
     * 所以一个实例可以反复用；但它不是线程安全的，只在主线程解析。
     */
    private val PARSER = MarkdownParser(GFM)

    /** CommonMark 解析 → 纯文本；解析失败退回原文（摘要而已，不能因此崩） */
    private fun commonmarkPlainText(markdown: String): String {
        if (markdown.isBlank()) return ""
        // 微简的双链 CommonMark 不认：它会当成「快捷引用链接」，把方括号吃掉、还留下别名。
        // 先按微简的写法换成纯文本，再交给解析器。
        val source = markdown.replace(WIKI_LINK, "$1")
        val root = try {
            PARSER.buildMarkdownTreeFromString(source)
        } catch (e: Exception) {
            return source
        }
        val sb = StringBuilder()
        appendPlainText(root, source, sb)
        return sb.toString()
    }

    private fun appendPlainText(node: ASTNode, source: String, sb: StringBuilder) {
        when (node.type) {
            // 正文文字 / 空白 / 代码内容（空白也要收，否则「**粗** 文字」会粘成「粗文字」）
            MarkdownTokenTypes.TEXT,
            MarkdownTokenTypes.WHITE_SPACE,
            MarkdownTokenTypes.CODE_LINE,
            MarkdownTokenTypes.CODE_FENCE_CONTENT -> sb.append(node.getTextInNode(source))
            // 换行 = 词与词之间的间隔
            MarkdownTokenTypes.EOL -> sb.append(' ')
            // 链接目标 / 链接标题不是正文
            MarkdownElementTypes.LINK_DESTINATION, MarkdownElementTypes.LINK_TITLE -> Unit
            // 表格：单元格之间补空格（与旧的「单元格用空格连接」一致）
            GFMElementTypes.HEADER, GFMElementTypes.ROW -> {
                node.children.forEach { cell ->
                    appendPlainText(cell, source, sb)
                    sb.append(' ')
                }
            }
            // 列表项：剥掉微简的待办勾选框 "- [ ] "
            MarkdownElementTypes.LIST_ITEM -> {
                val from = sb.length
                node.children.forEach { appendPlainText(it, source, sb) }
                stripTaskMarker(sb, from)
            }
            else -> node.children.forEach { appendPlainText(it, source, sb) }
        }
    }

    private val TASK_MARKER = Regex("""^\[[ xX]]\s*""")

    private fun stripTaskMarker(sb: StringBuilder, from: Int) {
        val marker = TASK_MARKER.find(sb.substring(from)) ?: return
        sb.delete(from, from + marker.value.length)
    }
}
