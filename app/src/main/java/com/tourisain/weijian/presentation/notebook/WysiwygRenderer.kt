package com.tourisain.weijian.presentation.notebook

import android.util.Log
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.sp
import com.tourisain.weijian.util.MarkdownLineKind
import com.tourisain.weijian.util.MarkdownLineParser

/**
 * 单一 WYSIWYG 编辑器渲染变换（透明标记方案）。
 *
 * 把带 markdown 标记的原文逐字渲染成「标记着透明色、内容带样式」的 AnnotatedString：
 *  - **粗体** / *斜体* / ~~删除线~~ / <u>下划线</u> / ++下划线++ / `行内代码` / [链接](url) / [[双链]] 的标记字符保留在原位、仅着透明色；
 *  - 标题(#/##/###)、引用(>)、有序列表(1. )、无序列表(- / *)、待办(- [ ]/- [x]) 前缀同样保留原位并透明化；
 *  - 任务前缀「- [ ]」「- [x]」与项目符号「- 」分别替换为等长字符 ☐/☑ 与 •（长度严格不变）；
 *  - 勾选任务整行着删除线 + 次要色；代码围栏整段透明、代码内容等宽字体。
 *
 * 关键约束：输出与原文长度严格 1:1，因此光标偏移天然对齐、编辑期间不会漂移，
 * IME 组合输入（拼音等）也不会因长度变化被打断。原始 content 始终以 markdown 原文落库，
 * 与预览、分享图、PDF 导出即时同步。
 */
/** 超长文本阈值：超过则降级为纯文本渲染，保证每键解析不卡顿 */
private const val WYSIWYG_MAX_LENGTH = 128_000

/**
 * 缓存上限：超过这个长度就不进缓存。
 *
 * AnnotatedString 会连同 span 列表一起常驻内存，长文档渲染出来的那份能到几 MB；
 * 缓存是为了「文本没变时别重算」，不是为了让大文档长期占着内存。
 */
private const val WYSIWYG_CACHE_MAX_LENGTH = 64_000

private const val TAG = "WysiwygRenderer"

// 最近一次渲染缓存：(文本, 主题深浅) 未变化时不重算（主题色变化需重算）
private var cacheKey: String? = null
private var cacheDark = false
private var cacheResult: AnnotatedString? = null

object WysiwygTransformation : VisualTransformation {

    /**
     * 清空渲染缓存。
     *
     * 缓存是进程级静态的：离开编辑页后它还攥着上一篇的正文与渲染结果不放。
     * 编辑页销毁时调一次，内存立刻还给系统。
     */
    fun clearCache() {
        cacheKey = null
        cacheResult = null
    }

    override fun filter(text: AnnotatedString): TransformedText {
        val raw = text.text
        // 超长文本降级：纯文本渲染，避免逐键全量解析卡顿
        if (raw.length > WYSIWYG_MAX_LENGTH) {
            return TransformedText(text, OffsetMapping.Identity)
        }
        val dark = WeijianTheme.isDark
        val hit = cacheResult
        val rendered = if (raw == cacheKey && dark == cacheDark && hit != null) {
            hit
        } else {
            val parsed = runCatching { render(raw) }
                .onFailure { error ->
                    // 解析异常时降级为纯文本，但必须留痕：否则渲染器缺陷会长期无声无息
                    Log.e(
                        TAG,
                        "Markdown 渲染失败，已降级为纯文本（长度=${raw.length}, dark=$dark）: ${error.message}",
                        error
                    )
                }
                .getOrNull()
            if (raw.length <= WYSIWYG_CACHE_MAX_LENGTH) {
                cacheKey = raw
                cacheDark = dark
                cacheResult = parsed
            } else {
                // 超长正文不进缓存，顺手把上一篇的正文从内存里放掉
                clearCache()
            }
            parsed
        }
        // 稳定性兜底：解析异常或输出长度与原文不一致（会导致光标偏移错位）时，
        // 一律回退为纯文本渲染，绝不让编辑器崩溃或破坏输入光标对齐。
        val safe = if (rendered != null && rendered.length == raw.length) {
            rendered
        } else {
            AnnotatedString(raw)
        }
        return TransformedText(safe, OffsetMapping.Identity)
    }
}

/** 表格分隔行的单元格：`:---` / `---` / `---:` */
private val TABLE_SEPARATOR_CELL = Regex("""^:?-+:?$""")

// -------------------- 星号 run 配对（编辑态与预览态共用） --------------------

/** 一对已配对的星号标记：开 run 全段 + 闭 run 已用段 + 使用长度（1=斜体 2=粗体 3=粗+斜） */
internal class StarPair(
    val openStart: Int,
    val openEnd: Int,
    val closeStart: Int,
    val closeEnd: Int,
    val used: Int
) {
    val bold: Boolean get() = used >= 2
    val italic: Boolean get() = used % 2 == 1
}

internal class StarRuns(
    /** 配对结果（含内容区间 [openEnd, closeStart)） */
    val pairs: List<StarPair>,
    /** 需要透明化的星号区间（已按起点排序） */
    val delimiters: List<IntRange>
)

/**
 * 星号 run 的 CommonMark 简化配对。
 *
 * 右侧 run（前一字符非空白）可闭合、左侧 run（后一字符非空白）可打开；
 * 等长直接配对，不等长按短者拆分、余数转为新的开 run —— 这是「同一段文本叠加
 * 斜体+粗体得到 ***」以及不对称 run（如 *i***b**）都能正确渲染的基础。
 * 代码区（围栏与行内反引号）内的星号按字面处理，不参与配对。
 */
internal fun matchStarRuns(raw: String): StarRuns {
    val n = raw.length
    val protectedMark = BooleanArray(n)
    // 围栏代码块
    run {
        var inFence = false
        var i = 0
        while (i < n) {
            val lineEnd = raw.indexOf('\n', i).let { if (it == -1) n else it }
            if (raw.startsWith("```", i)) {
                for (p in i until lineEnd) protectedMark[p] = true
                inFence = !inFence
            } else if (inFence) {
                for (p in i until lineEnd) protectedMark[p] = true
            }
            i = lineEnd + 1
        }
    }
    // 行内代码
    run {
        var j = 0
        while (j < n) {
            if (raw[j] == '`' && !protectedMark[j]) {
                val end = raw.indexOf('`', j + 1)
                if (end < 0) break
                for (p in j..end) protectedMark[p] = true
                j = end + 1
            } else j++
        }
    }
    val pairs = mutableListOf<StarPair>()
    val delims = mutableListOf<IntRange>()
    data class Open(val start: Int, val end: Int, var remaining: Int, var marked: Boolean)
    val stack = ArrayDeque<Open>()
    var i = 0
    while (i < n) {
        if (raw[i] != '*' || protectedMark[i]) { i++; continue }
        var j = i
        while (j < n && raw[j] == '*' && !protectedMark[j]) j++
        val runStart = i
        val runLen = j - i
        val canClose = runStart > 0 && !raw[runStart - 1].isWhitespace()
        var closeAt = runStart
        var left = runLen
        while (left > 0 && canClose && stack.isNotEmpty()) {
            val top = stack.last()
            val u = minOf(left, top.remaining)
            if (!top.marked) { delims += top.start until top.end; top.marked = true }
            delims += closeAt until closeAt + u
            pairs += StarPair(top.start, top.end, closeAt, closeAt + u, u)
            top.remaining -= u
            if (top.remaining == 0) stack.removeLast()
            closeAt += u
            left -= u
        }
        if (left > 0) {
            val canOpen = j < n && !raw[j].isWhitespace()
            if (canOpen) stack.addLast(Open(closeAt, closeAt + left, left, marked = false))
        }
        i = j
    }
    delims.sortBy { it.first }
    return StarRuns(pairs, delims)
}

private fun render(raw: String): AnnotatedString {
    if (raw.isEmpty()) return AnnotatedString("")
    val stars = matchStarRuns(raw)
    return buildAnnotatedString {
        var i = 0
        val n = raw.length
        var lineStart = 0
        var inCodeBlock = false
        var codeContentStart = -1
        // 递归深度：>0 时在行内格式内容里，跳过行首块级识别（与旧版「整段跳过」行为一致）
        var depth = 0
        // 星号透明区间游标（区间已排序，跳过代码区等被整段消费的位置时向前推进）
        var si = 0

        fun fallback() {
            append(raw[i])
            i++
            if (raw[i - 1] == '\n') lineStart = i
        }

        /** 追加 len 个透明字符（标记本身，保持 1:1 长度） */
        fun transparent(len: Int) {
            if (len <= 0) return
            withStyle(SpanStyle(color = Color.Transparent)) { append(raw, i, i + len) }
            i += len
        }

        /** 为「当前行剩余部分」追加统一样式（范围长度 = 将追加的字符数） */
        fun styleRestOfLine(style: SpanStyle) {
            val lineEnd = raw.indexOf('\n', i).let { if (it == -1) n else it }
            if (lineEnd > i) {
                addStyle(style, length, length + (lineEnd - i))
            }
        }

        fun scan(until: Int) {
            while (i < until && i < n) {
                // ---- 行首块级前缀 ----
                if (i == lineStart && depth == 0) {
                    if (raw.startsWith("```", i)) {
                        val lineEnd = raw.indexOf('\n', i).let { if (it == -1) n else it }
                        transparent(lineEnd - i)
                        if (inCodeBlock) {
                            if (codeContentStart >= 0 && codeContentStart < length) {
                                addStyle(
                                    SpanStyle(fontFamily = FontFamily.Monospace, color = WeijianTheme.PrimaryText),
                                    codeContentStart, length
                                )
                            }
                            inCodeBlock = false
                            codeContentStart = -1
                        } else {
                            inCodeBlock = true
                            codeContentStart = length
                        }
                        continue
                    }
                    if (inCodeBlock) {
                        val lineEnd = raw.indexOf('\n', i).let { if (it == -1) n else it }
                        append(raw, i, lineEnd)
                        i = lineEnd
                        continue
                    }
                    // 行分类与预览态共用同一套规则（util/MarkdownLineParser）。
                    // 之前编辑态自己一套 startsWith 判断，有两个硬伤：
                    // ① 有序列表用 `^` 锚点的 find（Kotlin 默认无 MULTILINE）→ 只有第一行生效，
                    //    其余行直接打印字面量 "2. "；
                    // ② 缩进子列表不识别 → 编辑态显示 "- "、预览态显示圆点，两边对不上。
                    val lineEnd = raw.indexOf('\n', i).let { if (it == -1) n else it }
                    val line = raw.substring(i, lineEnd)
                    val indent = line.length - line.trimStart().length
                    val parsed = MarkdownLineParser.classify(line)
                    // 标记之前的缩进原样输出（缩进是视觉结构，不能吞掉）
                    val pad = " ".repeat(indent)

                    when (parsed.kind) {
                        MarkdownLineKind.TABLE -> {
                            // 表格行：等宽字体 + 淡底，分隔行压成一条虚线（只改样式，不动字符）
                            val isSeparator = parsed.text.trim('|').split('|')
                                .all { it.trim().matches(TABLE_SEPARATOR_CELL) }
                            withStyle(
                                SpanStyle(
                                    fontFamily = FontFamily.Monospace,
                                    color = if (isSeparator) WeijianTheme.TertiaryText else WeijianTheme.SecondaryText,
                                    background = WeijianTheme.Background
                                )
                            ) { append(raw, i, lineEnd) }
                            i = lineEnd
                            continue
                        }
                        MarkdownLineKind.HEADING -> {
                            append(pad)
                            transparent(parsed.markerLength)
                            val size = when (parsed.level) {
                                1 -> 24.sp
                                2 -> 20.sp
                                else -> 18.sp
                            }
                            styleRestOfLine(
                                SpanStyle(fontWeight = FontWeight.Bold, fontSize = size, color = WeijianTheme.PrimaryText)
                            )
                            continue
                        }
                        MarkdownLineKind.QUOTE -> {
                            append(pad)
                            transparent(parsed.markerLength)
                            styleRestOfLine(
                                SpanStyle(fontStyle = FontStyle.Italic, color = WeijianTheme.SecondaryText)
                            )
                            continue
                        }
                        MarkdownLineKind.TASK_DONE,
                        MarkdownLineKind.TASK_TODO -> {
                            val done = parsed.kind == MarkdownLineKind.TASK_DONE
                            append(pad)
                            append(if (done) "☑" else "☐")
                            append(" ".repeat(parsed.markerLength - 1))
                            i += indent + parsed.markerLength
                            if (done) {
                                styleRestOfLine(
                                    SpanStyle(color = WeijianTheme.TertiaryText, textDecoration = TextDecoration.LineThrough)
                                )
                            }
                            continue
                        }
                        MarkdownLineKind.UNORDERED -> {
                            append(pad)
                            append("• ")
                            i += indent + parsed.markerLength
                            continue
                        }
                        MarkdownLineKind.ORDERED -> {
                            // 序号是内容的一部分，必须显示（与预览态一致）。
                            // 之前这里把 "1. " 透明掉了 → 用户写有序列表完全看不到编号。
                            append(pad)
                            append(raw, i, i + parsed.markerLength)
                            i += indent + parsed.markerLength
                            continue
                        }
                        MarkdownLineKind.DIVIDER -> {
                            append("———")
                            i += parsed.markerLength
                            continue
                        }
                        else -> Unit
                    }
                }

                // ---- 行内格式 ----
                // 星号标记：预计算配对（*** / ** / * 与不对称 run 一并处理）。
                // 标记透明化在这里完成，粗体/斜体样式在 render 末尾按内容区间统一施加。
                while (si < stars.delimiters.size && stars.delimiters[si].last < i) si++
                if (si < stars.delimiters.size && i == stars.delimiters[si].first) {
                    transparent(stars.delimiters[si].last + 1 - i)
                    si++
                    continue
                }
                when {
                    // 删除线 ~~...~~（内容递归解析：内嵌 ** / <u> / * 等各自生效）
                    raw.startsWith("~~", i) -> {
                        val end = raw.indexOf("~~", i + 2).takeIf { it > i + 2 && it + 2 <= until }
                        if (end == null) fallback()
                        else {
                            transparent(2)
                            withStyle(SpanStyle(textDecoration = TextDecoration.LineThrough)) {
                                depth++; scan(end); depth--
                            }
                            i = end
                            transparent(2)
                        }
                    }
                    // 下划线 <u>...</u>（编辑器工具栏插入的标记）
                    raw.startsWith("<u>", i) -> {
                        val end = raw.indexOf("</u>", i + 3).takeIf { it > i + 3 && it + 4 <= until }
                        if (end == null) fallback()
                        else {
                            transparent(3)
                            withStyle(SpanStyle(textDecoration = TextDecoration.Underline)) {
                                depth++; scan(end); depth--
                            }
                            i = end
                            transparent(4)
                        }
                    }
                    // 下划线 ++...++（历史遗留标记）
                    raw.startsWith("++", i) -> {
                        val end = raw.indexOf("++", i + 2).takeIf { it > i + 2 && it + 2 <= until }
                        if (end == null) fallback()
                        else {
                            transparent(2)
                            withStyle(SpanStyle(textDecoration = TextDecoration.Underline)) {
                                depth++; scan(end); depth--
                            }
                            i = end
                            transparent(2)
                        }
                    }
                    // 行内代码 `...`（代码内星号按字面显示，不递归）
                    raw.startsWith("`", i) -> {
                        val end = raw.indexOf("`", i + 1).takeIf { it > i + 1 && it + 1 <= until }
                        if (end == null) fallback()
                        else {
                            transparent(1)
                            withStyle(
                                SpanStyle(
                                    background = WeijianTheme.Background,
                                    color = WeijianTheme.PrimaryText,
                                    fontFamily = FontFamily.Monospace
                                )
                            ) { append(raw, i, end) }
                            i = end
                            transparent(1)
                        }
                    }
                    // 双链 [[...]]（标题按字面显示；锚点是机器标记，只显示标题部分）
                    raw.startsWith("[[", i) -> {
                        val end = raw.indexOf("]]", i + 2).takeIf { it > i + 2 && it + 2 <= until }
                        if (end == null) fallback()
                        else {
                            transparent(2)
                            // 注意：追加长度必须与原文严格 1:1，否则光标与排版会错位。
                            val innerStart = i
                            val inner = raw.substring(innerStart, end)
                            val anchorAt = inner.indexOf('#')
                            val showEnd = if (anchorAt >= 0 && inner.startsWith("#^", anchorAt)) {
                                innerStart + anchorAt
                            } else {
                                end
                            }
                            withStyle(SpanStyle(color = WeijianTheme.PrimaryText, textDecoration = TextDecoration.Underline)) {
                                append(raw, innerStart, showEnd)
                            }
                            if (showEnd < end) transparent(end - showEnd)
                            i = end
                            transparent(2)
                        }
                    }
                    // 链接 [text](url)：文字递归解析（内嵌格式生效），](url) 隐藏
                    raw.startsWith("[", i) -> {
                        val cb = raw.indexOf("](", i + 1).takeIf { it > i && it + 1 < until }
                        val cp = cb?.let { b -> raw.indexOf(")", b + 2).takeIf { p -> p + 1 <= until } }
                        if (cb == null || cp == null || cp <= cb) fallback()
                        else {
                            transparent(1)
                            withStyle(SpanStyle(color = WeijianTheme.PrimaryText, textDecoration = TextDecoration.Underline)) {
                                depth++; scan(cb); depth--
                            }
                            i = cb
                            transparent(cp - cb + 1)
                        }
                    }
                    else -> fallback()
                }
            }
        }

        scan(n)
        // 星号内容样式：输出与原文 1:1，内容区间就是原文坐标，末尾统一施加即可。
        // 嵌套（如 *** = 粗+斜、**<u>x</u>**）时各格式各自成段、互不覆盖。
        stars.pairs.forEach { p ->
            if (p.bold) addStyle(SpanStyle(fontWeight = FontWeight.Bold), p.openEnd, p.closeStart)
            if (p.italic) addStyle(SpanStyle(fontStyle = FontStyle.Italic), p.openEnd, p.closeStart)
        }
    }
}
