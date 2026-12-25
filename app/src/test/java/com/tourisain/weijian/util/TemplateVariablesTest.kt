package com.tourisain.weijian.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.Locale

/**
 * 模板变量 / frontmatter 守卫。
 *
 * 变量替换后正文不能残留 `{{...}}`；frontmatter 必须被摘掉并变成属性。
 */
class TemplateVariablesTest {

    // 用本地时区构造：SimpleDateFormat 也按本地时区格式化，否则日期会差一天
    private fun fixedNow(): Calendar = Calendar.getInstance().apply {
        set(2026, Calendar.NOVEMBER, 5, 19, 42, 0)
    }

    @Test
    fun `替换日期时间标题变量`() {
        val cal = fixedNow()
        val r = TemplateVariables.apply(
            templateTitle = "Meeting notes",
            templateContent = "## {{date}} {{time}}\n\n# {{title}}",
            now = cal.time,
            locale = Locale.US
        )
        assertTrue("残留变量：${r.content}", !r.content.contains("{{"))
        assertTrue(r.content.contains("2026-11-05"))
        assertTrue(r.content.contains("19:42"))
        assertTrue(r.content.contains("Meeting notes"))
    }

    @Test
    fun `未知变量原样保留`() {
        val r = TemplateVariables.apply("t", "keep {{unknown}}", fixedNow().time)
        assertTrue(r.content.contains("{{unknown}}"))
    }

    @Test
    fun `frontmatter 被摘掉并变成属性`() {
        val r = TemplateVariables.apply(
            templateTitle = "Project",
            templateContent = "---\nstatus: doing\nowner: me\n---\n\n## Overview\n",
            now = fixedNow().time
        )
        assertTrue("frontmatter 没被摘掉：${r.content}", !r.content.contains("---"))
        assertTrue(r.content.trimStart().startsWith("## Overview"))
        assertEquals(2, r.properties.size)
        assertEquals("status", r.properties[0].key)
        assertEquals("doing", r.properties[0].value)
        assertEquals("owner", r.properties[1].key)
        assertEquals("me", r.properties[1].value)
    }

    @Test
    fun `frontmatter 解析忽略注释与非法行`() {
        val props = TemplateVariables.parseFrontmatter(
            "# 注释\nstatus: done\n没有冒号的行\n: 空键\nname: \"引号包裹\""
        )
        assertEquals(2, props.size)
        assertEquals("status", props[0].key)
        assertEquals("done", props[0].value)
        assertEquals("name", props[1].key)
        assertEquals("引号包裹", props[1].value)
    }

    @Test
    fun `没有 frontmatter 时正文原样`() {
        val r = TemplateVariables.apply("t", "## 正文\n\n- 内容", fixedNow().time)
        assertEquals("## 正文\n\n- 内容", r.content)
        assertTrue(r.properties.isEmpty())
    }

    @Test
    fun `frontmatter 里也能用变量`() {
        val r = TemplateVariables.apply(
            templateTitle = "Diary",
            templateContent = "---\ndate: {{date}}\ntime: {{time}}\n---\n\n## Today\n",
            now = fixedNow().time,
            locale = Locale.US
        )
        assertEquals(2, r.properties.size)
        assertEquals("2026-11-05", r.properties[0].value)
        assertEquals("19:42", r.properties[1].value)
    }
}
