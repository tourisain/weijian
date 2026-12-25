package com.tourisain.weijian.presentation.notebook

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * WYSIWYG 透明标记渲染的核心不变量测试：
 * 输出与原文长度严格 1:1（光标偏移对齐、IME 不漂移的基础），
 * 以及任务/项目符号/分割线等替代表达。
 */
class WysiwygTransformationTest {

    private fun transformed(raw: String): String =
        WysiwygTransformation.filter(AnnotatedString(raw)).text.text

    private fun assertLength1to1(raw: String) {
        assertEquals("输出长度必须与原文长度严格一致", raw.length, transformed(raw).length)
    }

    @Test
    fun `output length equals input length for all markdown constructs`() {
        listOf(
            "纯文本",
            "**加粗** 和 *斜体* 和 ~~删除线~~",
            "++下划线++ 与 <u>下划线</u>",
            "- [ ] 待办\n- [x] 已完成",
            "# 一级标题\n## 二级标题\n### 三级标题",
            "> 引用内容\n\n1. 有序列表\n- 无序列表",
            "`行内代码` 与 [链接文字](https://example.com)",
            "```kotlin\nval x = 1\n```",
            "---\n\n| 表头 | 表头 |\n| --- | --- |\n| 单元格 | 单元格 |"
        ).forEach { assertLength1to1(it) }
    }

    @Test
    fun `task markers become checkbox glyphs`() {
        val out = transformed("- [ ] 任务\n- [x] 完成")
        assertTrue(out.contains("☐"))
        assertTrue(out.contains("☑"))
    }

    @Test
    fun `divider renders as em dashes`() {
        val out = transformed("文字\n---\n文字")
        assertTrue(out.contains("———"))
    }

    @Test
    fun `bullet replaced with glyph`() {
        val out = transformed("- 项目\n- 项目二")
        assertTrue(out.contains("• "))
    }

    @Test
    fun `overlong text degrades to plain text`() {
        val long = "x".repeat(128_001)
        val out = transformed(long)
        assertEquals(long.length, out.length)
        assertEquals(long, out)
    }

    @Test
    fun `theme switch recomputes but keeps 1 to 1 length`() {
        WeijianTheme.isDark = false
        assertLength1to1("**加粗** 与 <u>下划线</u>")
        WeijianTheme.isDark = true
        assertLength1to1("**加粗** 与 <u>下划线</u>")
        WeijianTheme.isDark = false
    }

    @Test
    fun `表格行渲染为等宽字体 - 编辑态能看出是表格`() {
        val raw = "| 表头 | 表头 |\n| --- | --- |\n| 单元格 | 单元格 |"
        val annotated = WysiwygTransformation.filter(AnnotatedString(raw)).text
        val monoSpans = annotated.spanStyles.filter { it.item.fontFamily == FontFamily.Monospace }
        assertTrue("表格行没有等宽样式", monoSpans.isNotEmpty())
        // 表格三行都要盖住（表头 / 分隔行 / 数据行）
        assertTrue("表格行没有全部盖住：${monoSpans.size}", monoSpans.size >= 3)
    }

    @Test
    fun `有序列表每一行都显示序号`() {
        val out = transformed("1. 第一\n2. 第二\n3. 第三")
        // 序号是内容的一部分：此前只有第一行被识别（正则带 ^ 锚点），其余行打印字面量
        assertTrue("没有 1. ：$out", out.contains("1."))
        assertTrue("没有 2. ：$out", out.contains("2."))
        assertTrue("没有 3. ：$out", out.contains("3."))
    }

    @Test
    fun `缩进子列表渲染成圆点而不是字面量减号`() {
        val out = transformed("  - 子项")
        assertTrue("没有圆点：$out", out.contains("•"))
        assertFalse("缩进子项变成了字面量：$out", out.contains("- 子项"))
    }

    @Test
    fun `待办每一行都渲染成方框`() {
        val out = transformed("- [ ] 第一\n- [x] 第二")
        assertTrue("没有 ☐ ：$out", out.contains("☐"))
        assertTrue("没有 ☑ ：$out", out.contains("☑"))
        assertFalse("待办变成了字面量：$out", out.contains("[ ]"))
    }

    @Test
    fun `清空缓存后渲染结果不变`() {
        val raw = "**加粗** 与 <u>下划线</u>"
        val before = transformed(raw)
        WysiwygTransformation.clearCache()
        val after = transformed(raw)
        assertEquals(before, after)
        assertLength1to1(raw)
    }

    @Test
    fun `超出缓存上限但未到降级阈值的文本仍等长渲染`() {
        // 64k~128k：不再进缓存（内存），但也不能降级成纯文本
        val raw = "# 标题\n" + "字".repeat(70_000)
        assertLength1to1(raw)
    }

    // ---- 星号 run 配对：任意层叠加/取消的渲染基础 ----

    private fun rendered(raw: String): AnnotatedString =
        WysiwygTransformation.filter(AnnotatedString(raw)).text

    /** 被透明化的字符下标（标记字符必须全在这里，内容不能在） */
    private fun transparentAt(a: AnnotatedString): Set<Int> =
        a.spanStyles.filter { it.item.color == Color.Transparent }
            .flatMap { it.start until it.end }.toSet()

    private fun starAt(raw: String): Set<Int> =
        raw.mapIndexedNotNull { i, c -> if (c == '*') i else null }.toSet()

    @Test
    fun `三星号渲染为粗体加斜体且标记全部透明`() {
        val raw = "***文字***"
        val a = rendered(raw)
        assertEquals(raw, a.text)
        assertTrue("缺粗体 span", a.spanStyles.any { it.item.fontWeight == FontWeight.Bold && it.start == 3 && it.end == 5 })
        assertTrue("缺斜体 span", a.spanStyles.any { it.item.fontStyle == FontStyle.Italic && it.start == 3 && it.end == 5 })
        val t = transparentAt(a)
        assertTrue("星号未全部透明", starAt(raw).all { it in t })
        assertTrue("内容被误透明", (3..4).none { it in t })
    }

    @Test
    fun `下划线里叠粗体各自生效 - 标记透明`() {
        val raw = "**<u>x</u>**"
        val a = rendered(raw)
        assertEquals(raw, a.text)
        assertTrue("缺粗体", a.spanStyles.any { it.item.fontWeight == FontWeight.Bold && it.start == 2 && it.end == 10 })
        assertTrue("缺下划线", a.spanStyles.any { it.item.textDecoration == TextDecoration.Underline && it.start == 5 && it.end == 6 })
        val t = transparentAt(a)
        assertTrue("u 标记未透明", (2..4).all { it in t } && (6..9).all { it in t })
    }

    @Test
    fun `跨行粗体各自成对 - 星号全透明无字面量`() {
        val raw = "**第一行**\n**第二行**"
        val a = rendered(raw)
        assertEquals(raw, a.text)
        val bolds = a.spanStyles.filter { it.item.fontWeight == FontWeight.Bold }
        assertEquals("应有两段粗体，实际 ${bolds.size} 段", 2, bolds.size)
        assertTrue("星号未全部透明", starAt(raw).all { it in transparentAt(a) })
    }

    @Test
    fun `matchStarRuns - 代码里的星号不参与配对`() {
        assertTrue(matchStarRuns("`*a*`").pairs.isEmpty())
        assertTrue(matchStarRuns("```kotlin\n*a*\n```").pairs.isEmpty())
    }

    @Test
    fun `matchStarRuns - 不对称 run 拆分配对且透明区间覆盖全部星位`() {
        val raw = "*i***b**"
        val runs = matchStarRuns(raw)
        assertEquals(2, runs.pairs.size)
        assertEquals(1, runs.pairs[0].used)
        assertEquals(2, runs.pairs[1].used)
        val covered = runs.delimiters.flatMap { it.toList() }.toSet()
        assertEquals(starAt(raw), covered)
    }

    @Test
    fun `matchStarRuns - 三层星号是一对粗斜`() {
        val p = matchStarRuns("***文字***").pairs.single()
        assertEquals(0, p.openStart)
        assertEquals(3, p.openEnd)
        assertEquals(5, p.closeStart)
        assertEquals(8, p.closeEnd)
        assertTrue(p.bold)
        assertTrue(p.italic)
    }
}
