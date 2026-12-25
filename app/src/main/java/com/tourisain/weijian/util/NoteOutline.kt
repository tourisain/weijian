package com.tourisain.weijian.util

/** 大纲条目：一条 Markdown 标题。 */
data class OutlineEntry(
    val level: Int,      // 1..6
    val title: String,   // 去掉 # 与空格后的标题文本
    val offset: Int,     // 标题行在全文中的起始字符偏移
    val lineIndex: Int   // 标题行行号（0 起）
)

/**
 * 一次行扫描的产物：大纲 + 字数。
 *
 * 编辑页每敲一个字就要重算这两样，所以合成一遍扫描：
 * 少一趟全文字符遍历，也少一次 `split("\n")` 的列表分配。
 */
data class NoteScan(
    val outline: List<OutlineEntry>,
    val wordCount: Int
)

/**
 * 笔记大纲与字数统计。
 *
 * 只做纯文本解析，不依赖 Android/Compose，方便单测覆盖。
 */
object NoteOutline {

    private val HEADING = Regex("^(#{1,6})\\s+(.+)$")

    /**
     * 一次行扫描同时得出大纲与字数。
     *
     * 行不做 `split("\n")`：那会为每一行分配一个子串 + 一个列表，长文档下每次按键都是一轮垃圾。
     * 这里直接按 `\n` 定位行区间，只有真正像标题的行（首字符是 `#`）才切出子串去匹配正则。
     */
    fun scan(text: String): NoteScan {
        val outline = mutableListOf<OutlineEntry>()
        var wordCount = 0
        var inWord = false
        var lineIndex = 0
        var offset = 0
        var inCodeBlock = false
        var pos = 0
        val n = text.length
        while (pos <= n) {
            var lineEnd = text.indexOf('\n', pos)
            if (lineEnd < 0) lineEnd = n

            // ---- 字数：逐字符（CJK 按字，连续字母数字按一个词） ----
            for (i in pos until lineEnd) {
                val ch = text[i]
                val code = ch.code
                val isCjk = code in 0x4E00..0x9FFF ||   // 中日韩统一表意文字
                    code in 0x3400..0x4DBF ||             // 扩展 A
                    code in 0x3040..0x30FF ||             // 日文假名
                    code in 0xAC00..0xD7AF                // 韩文音节
                when {
                    isCjk -> { wordCount++; inWord = false }
                    ch.isLetterOrDigit() -> { if (!inWord) { wordCount++; inWord = true } }
                    else -> inWord = false
                }
            }
            inWord = false // 换行符把词断开

            // ---- 行首第一个非空白字符：这一行是标题还是代码围栏 ----
            var s = pos
            while (s < lineEnd && text[s].isWhitespace()) s++
            if (s < lineEnd) {
                when (text[s]) {
                    '`' -> if (text.startsWith("```", s)) inCodeBlock = !inCodeBlock
                    '#' -> if (!inCodeBlock) {
                        var e = lineEnd
                        while (e > s && text[e - 1].isWhitespace()) e--
                        val match = HEADING.find(text.substring(s, e))
                        if (match != null) {
                            outline += OutlineEntry(
                                level = match.groups[1]?.value?.length ?: 0,
                                title = match.groups[2]?.value?.trim() ?: "",
                                offset = offset,
                                lineIndex = lineIndex
                            )
                        }
                    }
                }
            }

            offset = lineEnd + 1
            lineIndex++
            pos = offset
        }
        return NoteScan(outline, wordCount)
    }

    /** 提取正文中的 Markdown 标题（# ~ ######）；代码块内的 # 行不算标题。 */
    fun parse(text: String): List<OutlineEntry> = scan(text).outline

    /**
     * 字数统计：中日韩字符按字计，其余连续的字母/数字按一个词计。
     * 形如「你好 world」= 2 + 1 = 3。
     */
    fun wordCount(text: String): Int = scan(text).wordCount
}
