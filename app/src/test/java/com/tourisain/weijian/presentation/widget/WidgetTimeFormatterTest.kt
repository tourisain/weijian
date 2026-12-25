package com.tourisain.weijian.presentation.widget

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * 小组件相对时间的边界测试。
 *
 * 重点覆盖：跨天边界（今天/昨天）、未来时间戳（时钟回拨）、7 天与 30 天分界。
 */
class WidgetTimeFormatterTest {

    private val day = 24L * 60 * 60 * 1000
    private val now = 1_700_000_000_000L

    @Test
    fun `今天内显示今天`() {
        assertEquals("今天", WidgetTimeFormatter.format(now - 1000, now))
        assertEquals("今天", WidgetTimeFormatter.format(now - day + 1, now))
    }

    @Test
    fun `昨天显示昨天`() {
        assertEquals("昨天", WidgetTimeFormatter.format(now - day, now))
    }

    @Test
    fun `两天到六天显示具体天数`() {
        assertEquals("2天前", WidgetTimeFormatter.format(now - 2 * day, now))
        assertEquals("6天前", WidgetTimeFormatter.format(now - 6 * day, now))
    }

    @Test
    fun `七天以上显示天数满三十显示月`() {
        assertEquals("7天前", WidgetTimeFormatter.format(now - 7 * day, now))
        assertEquals("29天前", WidgetTimeFormatter.format(now - 29 * day, now))
        assertEquals("1个月前", WidgetTimeFormatter.format(now - 30 * day, now))
        assertEquals("2个月前", WidgetTimeFormatter.format(now - 60 * day, now))
    }

    @Test
    fun `未来时间戳不显示负数内容`() {
        // 设备改期 / 时钟回拨导致笔记时间在未来，不能显示 "-1天前" 这种
        assertEquals("", WidgetTimeFormatter.format(now + 5000, now))
    }

    @Test
    fun `零与负时间戳返回空`() {
        assertEquals("", WidgetTimeFormatter.format(0L, now))
        assertEquals("", WidgetTimeFormatter.format(-1L, now))
    }
}
