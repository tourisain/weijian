package com.tourisain.weijian.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Markdown 解析的 CommonMark 边界（对照 `org.jetbrains:markdown` 的行为）。
 *
 * 为什么要这组测试：
 * 编辑器已经换成富文本（compose-rich-editor），但**大纲、导出、导入、搜索、块索引**
 * 仍然靠 `MarkdownLineParser` 逐行分类 —— 它解析不准，这些功能就都不准。
 * 这组测试把 CommonMark 的边界钉死，将来换解析器（有富文本带来的 intellij-markdown
 * 已在 classpath）时有明确的对照标准。
 *
 * 零依赖：不引解析器，只用「期望行为」当断言。
 */
class MarkdownBoundaryTest {

    // ── 边界 1：嵌套无序列表 ────────────────────────────────────
    @Test
    fun `嵌套无序列表：子项应归入列表且保留缩进信息`() {
        val parent = MarkdownLineParser.classify("- 父项")
        val child = MarkdownLineParser.classify("  - 子项")
        assertEquals(MarkdownLineKind.UNORDERED, parent.kind)
        assertEquals("父项", parent.text)
        // 子项同样要认成列表项（缩进由调用方另行处理，见 WysiwygRenderer）
        assertEquals(MarkdownLineKind.UNORDERED, child.kind)
        assertEquals("子项", child.text)
    }

    @Test
    fun `嵌套有序列表：子项序号要保留`() {
        val child = MarkdownLineParser.classify("  2. 子项")
        assertEquals(MarkdownLineKind.ORDERED, child.kind)
        assertEquals("子项", child.text)
        assertEquals("2. ", child.marker)
    }

    // ── 边界 2：引用里套代码块 ────────────────────────────────
    @Test
    fun `引用行归为引用`() {
        val q = MarkdownLineParser.classify("> 引用内容")
        assertEquals(MarkdownLineKind.QUOTE, q.kind)
        assertEquals("引用内容", q.text)
        assertEquals("> ", q.marker)
    }

    @Test
    fun `引用里的空引用也要认`() {
        val q = MarkdownLineParser.classify(">")
        assertEquals(MarkdownLineKind.QUOTE, q.kind)
        assertEquals(">", q.marker)
    }

    // ── 边界 3：行内代码里的 * _ 不该被当强调 ────────────────────
    @Test
    fun `行内代码里的星号不被当强调标记剥掉`() {
        val plain = MarkdownLineParser.plainText("用 `a * b` 计算")
        assertTrue("行内代码内容应保留：$plain", plain.contains("a * b"))
    }

    @Test
    fun `行内代码里的下划线不被当强调标记剥掉`() {
        val plain = MarkdownLineParser.plainText("用 `a _ b` 计算")
        assertTrue("行内代码内容应保留：$plain", plain.contains("a _ b"))
    }

    // ── 边界 4：转义字符 ───────────────────────────────────────
    @Test
    fun `转义星号按字面量显示`() {
        val plain = MarkdownLineParser.plainText("这是 \\*字面量\\*")
        // 期望：反斜杠被去掉，星号保留（CommonMark：\* → *）
        assertTrue("转义星号应保留为字面量：$plain", plain.contains("*字面量*"))
    }

    @Test
    fun `成对星号被当作强调剥掉`() {
        val plain = MarkdownLineParser.plainText("这是 **粗体** 文字")
        assertEquals("这是 粗体 文字", plain)
    }

    @Test
    fun `成对下划线被当作强调剥掉`() {
        val plain = MarkdownLineParser.plainText("这是 _斜体_ 文字")
        assertEquals("这是 斜体 文字", plain)
    }

    // ── 边界 5：表格里的转义竖线 ──────────────────────────────
    @Test
    fun `表格单元格里的转义竖线不当列分隔`() {
        val plain = MarkdownLineParser.plainText("| 列A | 列B |\n| --- | --- |\n| a \\| b | c |")
        // 期望：转义竖线不被当列分隔 → "a | b" 仍在一个单元格里
        assertTrue("转义竖线应保留在单元格内容里：$plain", plain.contains("a | b"))
    }

    @Test
    fun `普通表格行按空格连接单元格`() {
        val plain = MarkdownLineParser.plainText("| 列A | 列B |\n| --- | --- |\n| 值1 | 值2 |")
        assertTrue("应含两个单元格：$plain", plain.contains("值1") && plain.contains("值2"))
        // 分隔行不能漏进摘要
        assertTrue("分隔行不应出现：$plain", !plain.contains("---"))
    }

    // ── 附带：标题层级上限（CommonMark 支持 6 级，微简只到 3 级）──
    @Test
    fun `三级以上的标题不算标题（微简只支持 1-3 级）`() {
        assertEquals(MarkdownLineKind.PARAGRAPH, MarkdownLineParser.classify("#### 四级").kind)
        assertEquals(MarkdownLineKind.HEADING, MarkdownLineParser.classify("### 三级").kind)
    }

    @Test
    fun `标题必须带空格：井号标签不是标题`() {
        assertEquals(MarkdownLineKind.PARAGRAPH, MarkdownLineParser.classify("#标签").kind)
    }
}
