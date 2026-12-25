package com.tourisain.weijian.presentation.note.detail

import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import com.tourisain.weijian.presentation.notebook.StarPair
import com.tourisain.weijian.presentation.notebook.matchStarRuns
import com.tourisain.weijian.util.MarkdownLineKind
import com.tourisain.weijian.util.MarkdownLineParser

/**
 * 编辑器格式化动作。
 * 原定义于旧笔记详情编辑器部件（NoteDetailEditorParts.kt），
 * 因行舟 PageEditor 仍依赖，随 P3 迁移保留于此。
 */
enum class EditorAction {
    Bold, Italic, Underline, Strikethrough, Heading, Checklist, List, Quote, Code, Divider, Table, Link
}

/**
 * 无选区时应作用于**整篇正文**的格式类动作（用户确认的语义：等效先全选）；
 * 插入类（代码块 / 分割线 / 表格 / 链接）仍按光标位置插入。
 */
val EditorAction.affectsWholeBody: Boolean
    get() = when (this) {
        EditorAction.Bold, EditorAction.Italic, EditorAction.Underline, EditorAction.Strikethrough,
        EditorAction.Heading, EditorAction.List, EditorAction.Quote, EditorAction.Checklist -> true
        EditorAction.Code, EditorAction.Divider, EditorAction.Table, EditorAction.Link -> false
    }

/**
 * 对编辑器内容应用格式化动作，返回新的 TextFieldValue。
 * 行级动作（List/Quote/Heading/Checklist）作用于选区覆盖的行；其余动作为选区包裹或光标处插入。
 *
 * 行级前缀与选区包裹都是 **toggle**：已经带着同类标记就拆掉。
 * 这不是新需求，是和预览态对齐 —— 预览态点格式 span 本来就能取消，
 * 编辑态连点两次却会得到 "# # 标题"，包裹类会得到 "****"（在 WYSIWYG 下渲染成字面星号）。
 */
fun applyEditorAction(
    value: TextFieldValue,
    action: EditorAction,
    linkTextPlaceholder: String = "链接文字",
    /** 对话框确认后的目标 URL；null 时插入 https:// 占位（不经对话框的路径） */
    linkUrl: String? = null
): TextFieldValue {
    val text = value.text
    val rawStart = value.selection.start.coerceIn(0, text.length)
    val rawEnd = value.selection.end.coerceIn(0, text.length)
    // 无选区 + 格式类 = 作用于整篇正文（用户确认的语义：等效先全选）。
    // 包裹类逐行只包「块级标记之后的内容」：整篇一把包会把 # / - 顶出行首，
    // 块级识别失效，标题列表在编辑态全变字面量。全部行都已带这层 → 整篇取消；
    // 否则整篇施加（已带的行跳过），两三次内收敛到统一状态，不会来回震荡。
    val wholeBody = rawStart == rawEnd && action.affectsWholeBody && text.isNotEmpty()
    val wrapAction = action == EditorAction.Bold || action == EditorAction.Italic ||
        action == EditorAction.Strikethrough || action == EditorAction.Underline
    if (wholeBody && wrapAction) {
        val open = when (action) {
            EditorAction.Bold, EditorAction.Italic -> "*"
            EditorAction.Strikethrough -> "~~"
            else -> "<u>"
        }
        val close = when (action) {
            EditorAction.Bold, EditorAction.Italic -> "*"
            EditorAction.Strikethrough -> "~~"
            else -> "</u>"
        }
        // 1) 收集可施加的行（原文坐标）：跳过代码围栏与表格行；内容需非空且首尾非空白
        //    （首尾非空白是星号成对的前提，否则包裹后标记落单显示成字面量）
        val targets = mutableListOf<Pair<Int, Int>>()
        var inFence = false
        var pos = 0
        while (pos < text.length) {
            val lineEnd = text.indexOf('\n', pos).let { if (it == -1) text.length else it }
            val line = text.substring(pos, lineEnd)
            val trimmed = line.trimStart()
            if (trimmed.startsWith("```")) {
                inFence = !inFence
            } else if (!inFence) {
                val parsed = MarkdownLineParser.classify(line)
                if (parsed.kind != MarkdownLineKind.TABLE) {
                    val cs = (pos + (line.length - trimmed.length) + parsed.marker.length).coerceAtMost(lineEnd)
                    val content = text.substring(cs, lineEnd)
                    if (content.isNotEmpty() && !content.first().isWhitespace() && !content.last().isWhitespace()) {
                        targets.add(cs to lineEnd)
                    }
                }
            }
            pos = lineEnd + 1
        }
        if (targets.isNotEmpty()) {
            // 2) 该行内容是否已带这一层（星号按 run 配对判定；标记类看内容首尾）
            fun present(cs: Int, ce: Int): Boolean {
                val content = text.substring(cs, ce)
                return if (action == EditorAction.Bold || action == EditorAction.Italic) {
                    val count = if (action == EditorAction.Bold) 2 else 1
                    matchStarRuns(content).pairs.any {
                        it.openStart == 0 && it.closeEnd == content.length &&
                            (if (count == 2) it.used >= 2 else it.used % 2 == 1)
                    }
                } else {
                    content.startsWith(open) && content.endsWith(close) &&
                        content.length >= open.length + close.length
                }
            }
            val off = targets.all { (cs, ce) -> present(cs, ce) }
            var out = text
            var delta = 0
            targets.forEach { (cs, ce) ->
                val p = present(cs, ce)
                if (p != off) return@forEach
                val content = text.substring(cs, ce)
                // 标记类的部分包裹行（如 a ~~b~~ c）：整行再包会标记错配显示字面量 → 跳过
                if (action != EditorAction.Bold && action != EditorAction.Italic &&
                    !p && (content.contains(open) || content.contains(close))
                ) return@forEach
                val r = applyEditorAction(TextFieldValue(out, TextRange(cs + delta, ce + delta)), action)
                delta += r.text.length - out.length
                out = r.text
            }
            // 光标收回原位（仍是无选区）：下一次点按上面的规则整篇反向执行
            return TextFieldValue(out, TextRange(rawStart.coerceAtMost(out.length)))
        }
        // 没有可施加的行（全空行 / 全围栏 / 全表格）：保持原样，不落回全选包裹
        return value
    }
    // 行级动作在整篇口径下等效全选；包裹类走上面的逐行分支后不会到这里
    val selStart = if (wholeBody) 0 else rawStart
    val selEnd = if (wholeBody) text.length else rawEnd

    // 行级前缀动作：对选区覆盖的每一行加 / 去前缀（空行保持空行）
    fun lineAction(prefix: String): TextFieldValue {
        val lineStart = text.lastIndexOf('\n', (selStart - 1).coerceAtLeast(0)) + 1
        val lineEnd = text.indexOf('\n', selEnd).let { if (it == -1) text.length else it }
        val chunk = text.substring(lineStart, lineEnd)
        val newChunk = chunk.split('\n').joinToString("\n") { line ->
            if (line.isBlank()) line else togglePrefix(line, prefix)
        }
        val newText = text.replaceRange(lineStart, lineEnd, newChunk)
        val delta = newChunk.length - chunk.length
        return TextFieldValue(newText, TextRange(selStart, (selEnd + delta).coerceAtMost(newText.length)))
    }

    // 选区包裹动作：光标/选区保持在原文本上
    fun wrap(open: String, close: String): TextFieldValue {
        val selected = text.substring(selStart, selEnd)
        // 光标态（无选区）：停在标记里再点同格式 = 取消标记，而不是插一对空标记
        // （空标记对在 WYSIWYG 下渲染成字面星号，连点两下也回不到原状）
        if (selStart == selEnd) {
            val region = enclosingRegion(text, selStart, open, close)
                ?: return TextFieldValue(
                    text.replaceRange(selStart, selEnd, open + close),
                    TextRange(selStart + open.length)
                )
            val closeEnd = region.last + 1
            val newText = text.removeRange(closeEnd - close.length, closeEnd)
                .removeRange(region.first, region.first + open.length)
            return TextFieldValue(newText, TextRange(region.first))
        }
        // 选区正好罩住整对标记（整篇逐行取消时按内容整行传入）→ 拆掉这对标记
        if (text.startsWith(open, selStart) && selStart + open.length <= selEnd - close.length &&
            text.startsWith(close, selEnd - close.length)
        ) {
            val inner = selEnd - selStart - open.length - close.length
            val newText = text.removeRange(selEnd - close.length, selEnd)
                .removeRange(selStart, selStart + open.length)
            return TextFieldValue(newText, TextRange(selStart, selStart + inner))
        }
        val openAt = selStart - open.length
        val closeEnd = selEnd + close.length
        val alreadyWrapped = selStart < selEnd &&
            openAt >= 0 && closeEnd <= text.length &&
            text.startsWith(open, openAt) && text.startsWith(close, selEnd)
        if (alreadyWrapped) {
            val newText = text.removeRange(selEnd, closeEnd).removeRange(openAt, selStart)
            return TextFieldValue(newText, TextRange(openAt, openAt + selected.length))
        }
        val newText = text.replaceRange(selStart, selEnd, open + selected + close)
        return TextFieldValue(newText, TextRange(selStart + open.length, selEnd + open.length))
    }

    // 星号类（*斜体* / **粗体**）走 run 配对模型：*** = 粗+斜，
    // 同一段文本可无限层叠加，每次点击只增减自己这一层（斜体后再粗体不再失败）
    fun starWrap(count: Int): TextFieldValue {
        val star = "*".repeat(count)
        fun present(used: Int) = if (count == 2) used >= 2 else used % 2 == 1
        fun unwrap(p: StarPair, s: Int, e: Int, cursor: Boolean): TextFieldValue {
            val newText = text.removeRange(p.closeStart, p.closeStart + count)
                .removeRange(p.openEnd - count, p.openEnd)
            if (cursor) return TextFieldValue(newText, TextRange(p.openEnd - count))
            val ns = if (s >= p.openEnd) s - count else s
            val ne = if (e > p.closeStart) e - 2 * count else e - count
            return TextFieldValue(newText, TextRange(ns, ne))
        }
        val cursor = selStart == selEnd
        var s = selStart
        var e = selEnd
        val runs = matchStarRuns(text)
        if (cursor) {
            val inner = runs.pairs.filter { it.openEnd <= s && s <= it.closeStart }
                .minByOrNull { it.closeStart - it.openEnd }
                // 光标在任何标记外：插入空标记对（保持原行为）
                ?: return TextFieldValue(text.replaceRange(s, e, star + star), TextRange(s + count))
            if (present(inner.used)) return unwrap(inner, s, e, cursor = true)
            // 光标停在其他格式里：把该格式的内容扩成选区，走选区路径
            s = inner.openEnd
            e = inner.closeStart
        } else {
            // 选区完全落在某对标记的内容内 → 扩到内容边界，避免半截拆出乱标记
            runs.pairs.filter { it.openEnd <= s && e <= it.closeStart }
                .minByOrNull { it.closeStart - it.openEnd }
                ?.let { s = it.openEnd; e = it.closeStart }
        }
        // ① 选区紧贴一对标记的内容 → 增减这一层
        runs.pairs.firstOrNull { it.openEnd == s && it.closeStart == e && present(it.used) }
            ?.let { return unwrap(it, s, e, cursor) }
        // ② 选区正好罩住一对标记（含标记本身）→ 同上
        runs.pairs.firstOrNull { it.openStart == s && it.closeEnd == e && present(it.used) }
            ?.let { return unwrap(it, s, e, cursor) }
        // ③ 其余：先剥掉选区内已有的这一层，再整体包裹（全选后一键全加 / 再点全取消）
        var newText = text
        var end = e
        runs.pairs.filter { it.openStart >= s && it.closeEnd <= e && present(it.used) }
            .sortedByDescending { it.openStart }
            .forEach { p ->
                newText = newText.removeRange(p.closeStart, p.closeStart + count)
                    .removeRange(p.openEnd - count, p.openEnd)
                end -= 2 * count
            }
        val content = newText.substring(s, end)
        val wrapped = newText.replaceRange(s, end, star + content + star)
        return TextFieldValue(wrapped, TextRange(s + count, end + count))
    }

    return when (action) {
        EditorAction.Bold -> starWrap(2)
        EditorAction.Italic -> starWrap(1)
        EditorAction.Strikethrough -> wrap("~~", "~~")
        EditorAction.Underline -> wrap("<u>", "</u>")
        EditorAction.Heading -> lineAction("# ")
        EditorAction.List -> lineAction("- ")
        EditorAction.Quote -> lineAction("> ")
        EditorAction.Code ->
            if (selStart == selEnd) {
                // 无选区：插入空代码块
                val newText = text.replaceRange(selStart, selEnd, FENCE + "\n\n" + FENCE)
                TextFieldValue(newText, TextRange((selStart + 4).coerceAtMost(newText.length)))
            } else {
                val selected = text.substring(selStart, selEnd)
                val newText = text.replaceRange(selStart, selEnd, FENCE + "\n" + selected + "\n" + FENCE)
                TextFieldValue(newText, TextRange(selStart + 4, selEnd + 4))
            }
        EditorAction.Checklist -> {
            // 与 lineAction 同口径：行级动作作用于选区覆盖的每一行（KDoc 本来就承诺了这条）
            val lineStart = text.lastIndexOf('\n', (selStart - 1).coerceAtLeast(0)) + 1
            val lineEnd = text.indexOf('\n', selEnd).let { if (it == -1) text.length else it }
            val chunk = text.substring(lineStart, lineEnd)
            val newChunk = chunk.split('\n').joinToString("\n") { line ->
                if (line.isBlank()) line else toggleChecklist(line)
            }
            val newText = text.replaceRange(lineStart, lineEnd, newChunk)
            val delta = newChunk.length - chunk.length
            TextFieldValue(newText, TextRange(selStart, (selEnd + delta).coerceAtMost(newText.length)))
        }
        EditorAction.Divider -> {
            val insertion = "\n\n---\n\n"
            val newText = text.replaceRange(selStart, selEnd, insertion)
            // 光标落在插入块末尾（分割线下方的新空行）——原实现停在 "---" 行尾，
            // 紧接着输入会把分割线改成 "---字"，解析器不再认它是分割线
            TextFieldValue(newText, TextRange((selStart + insertion.length).coerceAtMost(newText.length)))
        }
        EditorAction.Link -> {
            // 选中的文字就是链接文字：原实现无条件替换成占位符，选中 "百度" 插链后只剩 "链接文字"
            val selected = text.substring(selStart, selEnd)
            val insertion = "[${selected.ifBlank { linkTextPlaceholder }}](${linkUrl ?: "https://"})"
            val newText = text.replaceRange(selStart, selEnd, insertion)
            TextFieldValue(newText, TextRange((selStart + insertion.length).coerceAtMost(newText.length)))
        }
        EditorAction.Table -> {
            // 插入表格骨架（含表头、分隔行、数据行）
            val insertion = "\n|  |  |\n| --- | --- |\n|  |  |\n"
            val newText = text.replaceRange(selStart, selEnd, insertion)
            TextFieldValue(newText, TextRange((selStart + insertion.length).coerceAtMost(newText.length)))
        }
    }
}

/** 代码块围栏（三反引号） */
private const val FENCE = "```"

/**
 * 单行待办的 toggle：勾 ⇄ 未勾；列表行直接挂勾（剥掉原标记，避免 "- [ ] - 条目" 双标记）。
 * "- [x]" 与 "- [X]" 都算已勾选（解析器本来就 ignoreCase，工具栏也得认）。
 */
private fun toggleChecklist(line: String): String = when {
    line.startsWith("- [ ]") -> "- [x]" + line.substring(5)
    line.startsWith("- [x]", ignoreCase = true) -> "- [ ]" + line.substring(5)
    line.startsWith("- ") || line.startsWith("* ") -> "- [ ] " + line.substring(2)
    else -> "- [ ] $line"
}

/**
 * 光标是否包在一对标记里；是则返回 [open 起点, close 终点) 的半开区间。
 * 从头做状态机扫描：open == close（*、**、~~）也能正确配对；
 * 光标落在标记 token 上（还没进 / 刚出去）不算「在内」。
 */
internal fun enclosingRegion(text: String, cursor: Int, open: String, close: String): IntRange? {
    val at = cursor.coerceIn(0, text.length)
    var openAt = -1
    var i = 0
    while (i < at) {
        when {
            openAt < 0 && text.startsWith(open, i) && i + open.length <= at -> {
                openAt = i; i += open.length
            }
            openAt >= 0 && text.startsWith(close, i) && i + close.length <= at -> {
                openAt = -1; i += close.length
            }
            else -> i++
        }
    }
    if (openAt < 0) return null
    // close 可能横跨光标（光标在隐藏的标记 token 中间）：向前兜一次
    var closeAt = text.indexOf(close, at)
    if (closeAt < 0) {
        closeAt = text.lastIndexOf(close, (at - 1).coerceAtLeast(0))
            .takeIf { it + close.length > at } ?: return null
    }
    return openAt until closeAt + close.length
}

/**
 * 行首前缀的 toggle。
 *
 * 标题认任意层级：`## 文字` 点「标题」是**取消标题**，而不是加成 `# ## 文字`。
 * 列表认 `- ` 与 `* ` 两种写法（解析器两种都收）。
 */
private fun togglePrefix(line: String, prefix: String): String = when (prefix) {
    "# " -> {
        val hashes = line.takeWhile { it == '#' }.length
        if (hashes in 1..6 && hashes < line.length && line[hashes] == ' ') {
            line.substring(hashes + 1)
        } else {
            prefix + line
        }
    }
    "- " -> when {
        line.startsWith("- ") || line.startsWith("* ") -> line.substring(2)
        line == "-" || line == "*" -> ""
        else -> prefix + line
    }
    "> " -> when {
        line.startsWith("> ") -> line.substring(2)
        line == ">" -> ""
        else -> prefix + line
    }
    else -> if (line.startsWith(prefix)) line.removePrefix(prefix) else prefix + line
}
