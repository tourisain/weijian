package com.tourisain.weijian.util

import org.junit.Assert.assertEquals
import org.junit.Test

class QuickCaptureTest {

    @Test
    fun `单行输入全部作为标题`() {
        val q = parseQuickCapture("今天下午的会议要点")
        assertEquals("今天下午的会议要点", q.title)
        assertEquals("", q.content)
    }

    @Test
    fun `多行输入第一行是标题其余是正文`() {
        val q = parseQuickCapture("会议记录\n参会：甲乙\n结论：下周上线")
        assertEquals("会议记录", q.title)
        assertEquals("参会：甲乙\n结论：下周上线", q.content)
    }

    @Test
    fun `标题超长截断到 40 字`() {
        val q = parseQuickCapture("一".repeat(60))
        assertEquals(40, q.title.length)
    }

    @Test
    fun `空白输入不产生标题`() {
        assertEquals("", parseQuickCapture("").title)
        assertEquals("", parseQuickCapture("   \n  \n ").title)
    }

    @Test
    fun `首尾空白被裁掉`() {
        val q = parseQuickCapture("   标题   \n  正文  ")
        assertEquals("标题", q.title)
        assertEquals("正文", q.content)
    }
}
