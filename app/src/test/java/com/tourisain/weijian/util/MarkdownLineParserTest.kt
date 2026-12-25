package com.tourisain.weijian.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * 单行 Markdown 分类守卫。
 *
 * 重点是**空列表项**：模板里的 "- " / "- [ ] " / "> " / "1. " trim 之后没有尾随空格，
 * 旧的前缀匹配会全部落空并渲染成字面量符号。
 */
class MarkdownLineParserTest {

    @Test
    fun `空列表项不会被当普通段落`() {
        assertEquals(MarkdownLineKind.UNORDERED, MarkdownLineParser.classify("- ").kind)
        assertEquals(MarkdownLineKind.UNORDERED, MarkdownLineParser.classify("-").kind)
        assertEquals(MarkdownLineKind.UNORDERED, MarkdownLineParser.classify("* ").kind)
        assertEquals(MarkdownLineKind.UNORDERED, MarkdownLineParser.classify("*").kind)
    }

    @Test
    fun `空待办不会被当普通段落`() {
        assertEquals(MarkdownLineKind.TASK_TODO, MarkdownLineParser.classify("- [ ] ").kind)
        assertEquals(MarkdownLineKind.TASK_TODO, MarkdownLineParser.classify("- [ ]").kind)
        assertEquals(MarkdownLineKind.TASK_DONE, MarkdownLineParser.classify("- [x] ").kind)
        assertEquals(MarkdownLineKind.TASK_DONE, MarkdownLineParser.classify("- [X] done").kind)
    }

    @Test
    fun `空引用与空有序列表不会被当普通段落`() {
        assertEquals(MarkdownLineKind.QUOTE, MarkdownLineParser.classify("> ").kind)
        assertEquals(MarkdownLineKind.QUOTE, MarkdownLineParser.classify(">").kind)
        assertEquals(MarkdownLineKind.ORDERED, MarkdownLineParser.classify("1. ").kind)
        assertEquals(MarkdownLineKind.ORDERED, MarkdownLineParser.classify("1.").kind)
    }

    @Test
    fun `去掉标记后的内容`() {
        assertEquals("计划", MarkdownLineParser.classify("- 计划").text)
        assertEquals("待办", MarkdownLineParser.classify("- [ ] 待办").text)
        assertEquals("完成", MarkdownLineParser.classify("- [x] 完成").text)
        assertEquals("引用", MarkdownLineParser.classify("> 引用").text)
        assertEquals("第一步", MarkdownLineParser.classify("1. 第一步").text)
    }

    @Test
    fun `标题层级与内容`() {
        val h2 = MarkdownLineParser.classify("## 会议主题")
        assertEquals(MarkdownLineKind.HEADING, h2.kind)
        assertEquals(2, h2.level)
        assertEquals("会议主题", h2.text)

        val h3 = MarkdownLineParser.classify("### 子节")
        assertEquals(3, h3.level)
        assertEquals("子节", h3.text)
    }

    @Test
    fun `不是标题的行不进标题分支`() {
        assertEquals(MarkdownLineKind.PARAGRAPH, MarkdownLineParser.classify("#tag").kind)
        assertEquals(MarkdownLineKind.PARAGRAPH, MarkdownLineParser.classify("#### 太深").kind)
    }

    @Test
    fun `分割线与空行`() {
        assertEquals(MarkdownLineKind.DIVIDER, MarkdownLineParser.classify("---").kind)
        assertEquals(MarkdownLineKind.BLANK, MarkdownLineParser.classify("   ").kind)
    }

    @Test
    fun `模板里的所有空项都被正确归类`() {
        // 三个模板里出现过的空骨架
        listOf("- ", "- [ ] ", "> ", "1. ").forEach { line ->
            val kind = MarkdownLineParser.classify(line).kind
            assertTrue("「$line」被当成了 $kind", kind != MarkdownLineKind.PARAGRAPH)
        }
    }

    @Test
    fun `摘要去掉 Markdown 标记`() {
        val content = "## Done this week\n\n- \n\n## Plan for next week\n"
        val plain = MarkdownLineParser.plainText(content)
        assertTrue("还有 ## ：$plain", !plain.contains("##"))
        assertTrue("还有 - ：$plain", !plain.contains("- "))
        assertTrue(plain.contains("Done this week"))
        assertTrue(plain.contains("Plan for next week"))
    }

    @Test
    fun `摘要去掉行内标记与链接`() {
        assertEquals("bold text", MarkdownLineParser.plainText("**bold** text"))
        assertEquals("link", MarkdownLineParser.plainText("[link](https://example.com)"))
        assertEquals("note", MarkdownLineParser.plainText("[[note]]"))
        assertEquals("code", MarkdownLineParser.plainText("`code`"))
    }

    @Test
    fun `表格按单元格拼接`() {
        val plain = MarkdownLineParser.plainText("| 日期 | 事项 |\n|------|------|\n| 11-05 | 复盘 |")
        assertTrue(plain.contains("日期"))
        assertTrue(plain.contains("复盘"))
        assertTrue("分隔行漏进来了：$plain", !plain.contains("---"))
    }

    @Test
    fun `有序列表每一行都能识别并给出标记长度`() {
        listOf("1. 第一" to 3, "2. 第二" to 3, "10. 第十" to 4).forEach { (line, len) ->
            val r = MarkdownLineParser.classify(line)
            assertEquals("「$line」没被认成有序列表", MarkdownLineKind.ORDERED, r.kind)
            assertEquals("「$line」标记长度不对", len, r.markerLength)
            // 序号原文要留着：编号是内容的一部分，编辑态与预览态都要显示
            assertTrue("「$line」序号丢了：${r.marker}", r.marker.endsWith(". "))
        }
        // 空序号 "1." 只有 2 个字符
        assertEquals(2, MarkdownLineParser.classify("1.").markerLength)
    }

    @Test
    fun `标记长度与原文长度一致 - 编辑态要靠它保持 1 对 1`() {
        listOf(
            "# 标题" to 2,
            "## 标题" to 3,
            "### 标题" to 4,
            "> 引用" to 2,
            ">" to 1,
            "- [ ] 待办" to 6,
            "- [ ]" to 5,
            "- [x] 完成" to 6,
            "- 项目" to 2,
            "-" to 1,
            "1. 序号" to 3,
            "1." to 2
        ).forEach { (line, marker) ->
            val r = MarkdownLineParser.classify(line)
            assertEquals("「$line」标记长度不对", marker, r.markerLength)
        }
    }

    @Test
    fun `缩进子列表与顶级列表同类`() {
        // 缩进是视觉结构，分类时要去掉；编辑态再把缩进补回去
        val r = MarkdownLineParser.classify("  - 子项")
        assertEquals(MarkdownLineKind.UNORDERED, r.kind)
        assertEquals("子项", r.text)
        assertEquals(2, r.markerLength)
    }

    @Test
    fun `表格行单独归类`() {
        val r = MarkdownLineParser.classify("| 日期 | 事项 |")
        assertEquals(MarkdownLineKind.TABLE, r.kind)
        assertEquals(0, r.markerLength)
    }
}
