package com.tourisain.weijian.util

/**
 * 块定位：把「块所在的行号」换算成「正文里的字符偏移」。
 *
 * 关系图双击块节点后要跳到正文的那一段；块表存的是行号，
 * 而编辑器滚动与光标定位用的是字符偏移 —— 两者要换算。
 *
 * 纯 Kotlin，无 Android 依赖，可单测。
 */
object BlockLocator {

    /**
     * 行号 → 字符偏移（该行第一个字符在正文里的位置）。
     *
     * 行号超出正文行数时返回正文长度（= 末尾）。
     */
    fun offsetOfLine(content: String, lineIndex: Int): Int {
        if (lineIndex <= 0) return 0
        var line = 0
        var index = 0
        while (line < lineIndex && index < content.length) {
            if (content[index] == '\n') line++
            index++
        }
        // 行号超过实际行数：落到末尾
        return if (line < lineIndex) content.length else index
    }

    /**
     * 块在正文里的字符区间（start, end）。
     *
     * end 是该行末尾（不含换行符）。
     */
    fun rangeOfLine(content: String, lineIndex: Int): IntRange {
        val start = offsetOfLine(content, lineIndex)
        var end = start
        while (end < content.length && content[end] != '\n') end++
        return start until end
    }

    /**
     * 某一行的文本（不含换行符）。
     *
     * 行号越界或该行为空时返回 null。
     */
    fun lineAt(content: String, lineIndex: Int): String? {
        if (lineIndex < 0) return null
        val range = rangeOfLine(content, lineIndex)
        if (range.isEmpty()) return null
        return content.substring(range)
    }

    /**
     * 替换正文里的某一行，返回新的正文。
     *
     * 之前预览态改一行要把整篇 `split("\n")` 成列表再 `joinToString` 拼回去 ——
     * 长文档下每次点勾选框都要重建全文。这里只重拼被改的那一行。
     *
     * 行号越界、该行为空、或内容没变时返回 null（不改内容）。
     */
    fun replaceLine(content: String, lineIndex: Int, newLine: String): String? {
        if (lineIndex < 0) return null
        var start = 0
        var line = 0
        while (line < lineIndex) {
            val nl = content.indexOf('\n', start)
            if (nl < 0) return null // 行号越界
            start = nl + 1
            line++
        }
        val nl = content.indexOf('\n', start)
        val end = if (nl < 0) content.length else nl
        if (start >= end) return null // 空行：没有可替换的内容
        return content.substring(0, start) + newLine + content.substring(end)
    }
}
