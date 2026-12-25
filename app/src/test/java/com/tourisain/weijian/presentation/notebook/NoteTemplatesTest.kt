package com.tourisain.weijian.presentation.notebook

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import com.tourisain.weijian.util.TemplateVariables

/**
 * 内置模板目录守卫。
 *
 * 三语各一份目录，靠 id 对齐；这里守住「结构必须同构」和「正文骨架必须是合法 Markdown」。
 */
class NoteTemplatesTest {

    private val catalogs = mapOf(
        "zh" to NoteTemplatesZh.templates,
        "en" to NoteTemplatesEn.templates,
        "fr" to NoteTemplatesFr.templates
    )

    @Test
    fun `三语模板 id 一一对应且不重复`() {
        val zhIds = catalogs.getValue("zh").map { it.id }
        assertEquals("模板 id 重复", zhIds.size, zhIds.distinct().size)
        catalogs.forEach { (lang, list) ->
            assertEquals("$lang 的模板 id 与中文不一致", zhIds, list.map { it.id })
        }
    }

    @Test
    fun `三语模板图标一致`() {
        val zhIcons = catalogs.getValue("zh").map { it.id to it.icon }.toMap()
        catalogs.forEach { (lang, list) ->
            list.forEach { t ->
                assertEquals("$lang 的 ${t.id} 图标不一致", zhIcons[t.id], t.icon)
            }
        }
    }

    @Test
    fun `每个模板都有名字与描述`() {
        catalogs.forEach { (lang, list) ->
            list.forEach { t ->
                assertTrue("$lang 的 ${t.id} 缺名字", t.name.isNotBlank())
                assertTrue("$lang 的 ${t.id} 缺描述", t.description.isNotBlank())
                assertTrue("$lang 的 ${t.id} 缺分类", t.category.isNotBlank())
            }
        }
    }

    @Test
    fun `按语言取模板 - 未知语言回落中文`() {
        assertEquals(catalogs.getValue("zh"), NoteTemplates.forLanguage(null))
        assertEquals(catalogs.getValue("zh"), NoteTemplates.forLanguage("ja"))
        assertEquals(catalogs.getValue("en"), NoteTemplates.forLanguage("en"))
        assertEquals(catalogs.getValue("fr"), NoteTemplates.forLanguage("FR"))
    }

    @Test
    fun `模板正文骨架的标题层级合法`() {
        catalogs.forEach { (lang, list) ->
            list.forEach { t ->
                t.content.lines().forEach { line ->
                    val hashes = line.takeWhile { it == '#' }.length
                    if (hashes > 0) {
                        assertTrue("$lang 的 ${t.id} 标题层级过深：$line", hashes <= 3)
                        assertTrue("$lang 的 ${t.id} 标题缺空格：$line", line.startsWith("#".repeat(hashes) + " "))
                    }
                }
            }
        }
    }

    @Test
    fun `模板里的表格分隔行格式合法`() {
        catalogs.forEach { (lang, list) ->
            list.forEach { t ->
                t.content.lines()
                    .filter { it.trim().startsWith("|") && it.trim().endsWith("|") }
                    .filter { it.contains("-") }
                    .forEach { line ->
                        val cells = line.trim().trim('|').split('|').map { it.trim() }
                        assertTrue(
                            "$lang 的 ${t.id} 表格分隔行不合法：$line",
                            cells.all { it.matches(Regex("^:?-+:?$")) }
                        )
                    }
            }
        }
    }

    @Test
    fun `空白模板没有标题也没有正文`() {
        val blank = NoteTemplatesZh.templates.first { it.id == "blank" }
        assertEquals("", blank.title)
        assertEquals("", blank.content)
        assertFalse(blank.name.isBlank())
    }

    @Test
    fun `分类去重且保持顺序`() {
        val categories = NoteTemplates.categoriesOf(NoteTemplatesZh.templates)
        assertEquals(categories.size, categories.distinct().size)
        assertTrue(categories.isNotEmpty())
    }

    @Test
    fun `模板插值后不留变量与 frontmatter`() {
        catalogs.forEach { (lang, list) ->
            list.forEach { t ->
                val r = TemplateVariables.apply(t.title, t.content)
                assertTrue("$lang 的 ${t.id} 残留变量：${r.content}", !r.content.contains("{{"))
                assertTrue("$lang 的 ${t.id} frontmatter 没摘掉", !r.content.trimStart().startsWith("---"))
                r.properties.forEach { p ->
                    assertTrue("$lang 的 ${t.id} 属性名为空", p.key.isNotBlank())
                }
            }
        }
    }

    @Test
    fun `带 frontmatter 的模板能产出属性`() {
        val zh = NoteTemplatesZh.templates.first { it.id == "meeting" }
        val r = TemplateVariables.apply(zh.title, zh.content)
        assertEquals(2, r.properties.size)
        assertTrue(r.properties.any { it.value.contains("-") && it.value.count { c -> c == '-' } == 2 })
    }
}
