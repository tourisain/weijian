package com.tourisain.weijian.presentation.note.detail

import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * 格式化动作的守卫：**toggle 语义**与待办大小写。
 *
 * 这些不是新需求，是和预览态对齐 —— 预览态点格式 span 能取消，
 * 编辑态连点两次却会留下 "# # 标题" / "****"。
 *
 * 连点测试用 [twice]：第一次动作返回的选区就是第二次动作的输入，
 * 这与真实交互一致（包裹后选区落在原文上，而不是把标记也框进选区）。
 */
class EditorActionsTest {

    /** 全选后执行动作，返回结果正文 */
    private fun all(text: String, action: EditorAction): String =
        applyEditorAction(TextFieldValue(text, TextRange(0, text.length)), action).text

    /** 在 [start, end) 选区上执行动作 */
    private fun sel(text: String, start: Int, end: Int, action: EditorAction): String =
        applyEditorAction(TextFieldValue(text, TextRange(start, end)), action).text

    /** 连续执行两次（选区沿用上一次返回值），返回最终正文 */
    private fun twice(text: String, start: Int, end: Int, action: EditorAction): String {
        val first = applyEditorAction(TextFieldValue(text, TextRange(start, end)), action)
        return applyEditorAction(first, action).text
    }

    @Test
    fun `加粗连点两次回到原文`() {
        assertEquals("**文字**", all("文字", EditorAction.Bold))
        assertEquals("文字", twice("文字", 0, 2, EditorAction.Bold))
    }

    @Test
    fun `斜体连点两次回到原文`() {
        assertEquals("*文字*", all("文字", EditorAction.Italic))
        assertEquals("文字", twice("文字", 0, 2, EditorAction.Italic))
    }

    @Test
    fun `删除线与下划线也是 toggle`() {
        assertEquals("文字", twice("文字", 0, 2, EditorAction.Strikethrough))
        assertEquals("文字", twice("文字", 0, 2, EditorAction.Underline))
    }

    @Test
    fun `标题连点两次回到原文`() {
        val once = all("标题", EditorAction.Heading)
        assertEquals("# 标题", once)
        assertEquals("标题", all(once, EditorAction.Heading))
    }

    @Test
    fun `标题认任意层级 - 点二级标题是取消而不是叠加`() {
        assertEquals("标题", all("## 标题", EditorAction.Heading))
        assertEquals("标题", all("###### 标题", EditorAction.Heading))
    }

    @Test
    fun `列表认星号与减号两种写法`() {
        assertEquals("条目", all("- 条目", EditorAction.List))
        assertEquals("条目", all("* 条目", EditorAction.List))
        assertEquals("- 条目", all("条目", EditorAction.List))
    }

    @Test
    fun `引用是 toggle`() {
        val once = all("引用内容", EditorAction.Quote)
        assertEquals("> 引用内容", once)
        assertEquals("引用内容", all(once, EditorAction.Quote))
        // 只有 ">" 的行：拆掉前缀后应为空行，而不是留下原文
        assertEquals("", all(">", EditorAction.Quote))
    }

    @Test
    fun `待办切换认大写 X`() {
        // 解析器本来就 ignoreCase，工具栏也得认 —— 否则会套成 "- [ ] - [X] 任务"
        assertEquals("- [ ] 任务", all("- [X] 任务", EditorAction.Checklist))
        assertEquals("- [x] 任务", all("- [ ] 任务", EditorAction.Checklist))
        assertEquals("- [ ] 新任务", all("新任务", EditorAction.Checklist))
    }

    @Test
    fun `斜体不会把粗体拆成斜体`() {
        // "**bold**" 里选中 bold，标记两侧紧挨着 *，说明那是粗体的一半
        assertEquals("***bold***", sel("**bold**", 2, 6, EditorAction.Italic))
        // 而纯斜体该拆就拆
        assertEquals("bold", sel("*bold*", 1, 5, EditorAction.Italic))
    }

    @Test
    fun `空行不加前缀`() {
        val out = all("第一行\n\n第二行", EditorAction.Heading)
        assertEquals("# 第一行\n\n# 第二行", out)
    }

    @Test
    fun `行级动作作用于选区覆盖的每一行 - 空行跳过`() {
        assertEquals("- a\n- b", all("a\nb", EditorAction.List))
        assertEquals("- a\n\n- b", all("a\n\nb", EditorAction.List))
    }

    @Test
    fun `包裹后选区落在原文上 - 便于再点一次直接取消`() {
        val out = applyEditorAction(TextFieldValue("文字", TextRange(0, 2)), EditorAction.Bold)
        assertEquals("**文字**", out.text)
        assertEquals(2, out.selection.start)
        assertEquals(4, out.selection.end)
    }

    @Test
    fun `插入类动作不 toggle - 分割线重复点会插入两条`() {
        val first = applyEditorAction(TextFieldValue("文字", TextRange(2, 2)), EditorAction.Divider)
        assertEquals("文字\n\n---\n\n", first.text)
        val second = applyEditorAction(first, EditorAction.Divider)
        assertEquals(2, Regex("---").findAll(second.text).count())
    }

    // ---- 光标态包裹：停在标记里点同格式 = 取消，而不是插入空标记对 ----

    @Test
    fun `光标在粗体内点粗体是取消而不是插入空标记对`() {
        val out = applyEditorAction(TextFieldValue("**粗**", TextRange(3, 3)), EditorAction.Bold)
        assertEquals("粗", out.text)
        // 整篇口径下光标收回原位（文本缩到 1 字，钳到 1）
        assertEquals(1, out.selection.start)
    }

    @Test
    fun `光标在正文点粗体作用于整篇正文 - 不再插入空标记对`() {
        // 旧实现插入 a****bc：空标记对渲染成字面星号，连点也回不去；新语义 = 整篇施加
        val out = applyEditorAction(TextFieldValue("abc", TextRange(1, 1)), EditorAction.Bold)
        assertEquals("**abc**", out.text)
        assertEquals(1, out.selection.start)
    }

    @Test
    fun `光标在斜体删除线下划线内也是取消`() {
        assertEquals("斜", applyEditorAction(TextFieldValue("*斜*", TextRange(2, 2)), EditorAction.Italic).text)
        assertEquals("删", applyEditorAction(TextFieldValue("~~删~~", TextRange(3, 3)), EditorAction.Strikethrough).text)
        assertEquals("x", applyEditorAction(TextFieldValue("<u>x</u>", TextRange(4, 4)), EditorAction.Underline).text)
    }

    // ---- 待办：行级口径与列表行转换 ----

    @Test
    fun `待办作用于选区覆盖的每一行`() {
        assertEquals("- [ ] a\n- [ ] b", sel("a\nb", 0, 3, EditorAction.Checklist))
    }

    @Test
    fun `列表行挂待办不叠双标记`() {
        assertEquals("- [ ] 条目", all("- 条目", EditorAction.Checklist))
        assertEquals("- [ ] 条目", all("* 条目", EditorAction.Checklist))
        // 已有待办的行再点是勾选切换
        assertEquals("- [x] 条目", all("- [ ] 条目", EditorAction.Checklist))
    }

    // ---- 分割线光标位置 ----

    @Test
    fun `分割线的光标落在分割线下方而不是分割线行上`() {
        val out = applyEditorAction(TextFieldValue("文字", TextRange(2, 2)), EditorAction.Divider)
        assertEquals("文字\n\n---\n\n", out.text)
        // 光标在插入块末尾：紧接着输入不会把 "---" 改成 "---字"（那样解析器不再认它是分割线）
        assertEquals(out.text.length, out.selection.start)
    }

    // ---- 链接：选区文字保留 + URL 直插 ----

    @Test
    fun `链接保留选区文字并直插 URL`() {
        val out = applyEditorAction(
            TextFieldValue("看百度", TextRange(1, 3)),
            EditorAction.Link,
            linkUrl = "https://baidu.com"
        )
        assertEquals("看[百度](https://baidu.com)", out.text)
    }

    @Test
    fun `链接无选区用占位符`() {
        val out = applyEditorAction(TextFieldValue("abc", TextRange(1, 1)), EditorAction.Link)
        assertEquals("a[链接文字](https://)bc", out.text)
    }

    // ---- 任意层叠加/取消：斜体后再粗体不再失败 ----

    @Test
    fun `斜体后再加粗体成功 - 每层各自开关`() {
        var t = applyEditorAction(TextFieldValue("文字", TextRange(1, 1)), EditorAction.Italic).text
        assertEquals("*文字*", t)
        t = applyEditorAction(TextFieldValue(t, TextRange(1, 1)), EditorAction.Bold).text
        assertEquals("***文字***", t)
        // 再点粗体只剥粗体，斜体保留
        t = applyEditorAction(TextFieldValue(t, TextRange(1, 1)), EditorAction.Bold).text
        assertEquals("*文字*", t)
        t = applyEditorAction(TextFieldValue(t, TextRange(1, 1)), EditorAction.Italic).text
        assertEquals("文字", t)
    }

    @Test
    fun `已部分加粗全选再点粗体是补齐 - 再点全取消`() {
        assertEquals("**前粗后**", all("前**粗**后", EditorAction.Bold))
        assertEquals("前粗后", all("**前粗后**", EditorAction.Bold))
    }

    @Test
    fun `斜体粗体下划线三层独立开关`() {
        var t = "文字"
        t = applyEditorAction(TextFieldValue(t, TextRange(1, 1)), EditorAction.Italic).text
        assertEquals("*文字*", t)
        t = applyEditorAction(TextFieldValue(t, TextRange(1, 1)), EditorAction.Bold).text
        assertEquals("***文字***", t)
        t = applyEditorAction(TextFieldValue(t, TextRange(1, 1)), EditorAction.Underline).text
        assertEquals("<u>***文字***</u>", t)
        // 逐层反向拆回原文
        t = applyEditorAction(TextFieldValue(t, TextRange(1, 1)), EditorAction.Underline).text
        assertEquals("***文字***", t)
        t = applyEditorAction(TextFieldValue(t, TextRange(1, 1)), EditorAction.Bold).text
        assertEquals("*文字*", t)
        t = applyEditorAction(TextFieldValue(t, TextRange(1, 1)), EditorAction.Italic).text
        assertEquals("文字", t)
    }

    // ---- 无选区 = 作用于整篇正文（用户确认的语义） ----

    @Test
    fun `无选区点格式按钮逐行只包内容 - 块级标记留在外面`() {
        val body = "# 标题\n- 条目\n正文"
        val out = applyEditorAction(TextFieldValue(body, TextRange(3, 3)), EditorAction.Italic)
        assertEquals("# *标题*\n- *条目*\n*正文*", out.text)
        // 光标收回原位（仍无选区）→ 再点整篇取消，收敛回原文
        assertEquals(body, applyEditorAction(out, EditorAction.Italic).text)
    }

    @Test
    fun `整篇施加收敛到统一状态 - 部分已加粗不来回震荡`() {
        val body = "**粗**\n正文"
        val out = applyEditorAction(TextFieldValue(body, TextRange(1, 1)), EditorAction.Bold)
        // 第一行已带粗体 → 跳过，只补正文行
        assertEquals("**粗**\n**正文**", out.text)
        // 全部已带 → 整篇取消
        assertEquals("粗\n正文", applyEditorAction(out, EditorAction.Bold).text)
    }

    @Test
    fun `整篇加格式跳过代码围栏与表格行`() {
        val body = "正文\n```kotlin\nval x = 1\n```\n| a |"
        val out = applyEditorAction(TextFieldValue(body, TextRange(0, 0)), EditorAction.Bold)
        assertEquals("**正文**\n```kotlin\nval x = 1\n```\n| a |", out.text)
    }

    @Test
    fun `无选区点标题按钮给每一行加标题`() {
        val out = applyEditorAction(TextFieldValue("第一行\n第二行", TextRange(1, 1)), EditorAction.Heading)
        assertEquals("# 第一行\n# 第二行", out.text)
    }

    @Test
    fun `格式类标记为整篇生效 - 插入类保持光标`() {
        listOf(
            EditorAction.Bold, EditorAction.Italic, EditorAction.Underline, EditorAction.Strikethrough,
            EditorAction.Heading, EditorAction.List, EditorAction.Quote, EditorAction.Checklist
        ).forEach { assertTrue("${it} 应整篇生效", it.affectsWholeBody) }
        listOf(
            EditorAction.Code, EditorAction.Divider, EditorAction.Table, EditorAction.Link
        ).forEach { assertFalse("${it} 应保持光标插入", it.affectsWholeBody) }
    }
}
