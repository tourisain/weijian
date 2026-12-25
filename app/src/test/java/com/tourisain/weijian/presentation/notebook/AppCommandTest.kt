package com.tourisain.weijian.presentation.notebook

import com.tourisain.weijian.presentation.icons.Lucide
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * 命令匹配规则守卫。
 *
 * 命令面板里「标题 + 关键词」都要能命中输入词，英文界面下输入英文也要能搜到命令。
 */
class AppCommandTest {

    private fun cmd(title: String, keywords: String = "") =
        AppCommand("id", title, keywords, Lucide.FilePlus)

    @Test
    fun `空查询命中所有命令`() {
        val c = cmd("新建笔记")
        assertTrue(c.matches(""))
        assertTrue(c.matches("   "))
    }

    @Test
    fun `标题包含查询词即命中_忽略大小写`() {
        val c = cmd("Recycle bin")
        assertTrue(c.matches("recycle"))
        assertTrue(c.matches("BIN"))
        assertTrue(c.matches("ecycl"))
    }

    @Test
    fun `关键词也能命中`() {
        val c = cmd("新建笔记", "create write blank")
        assertTrue(c.matches("create"))
        assertTrue(c.matches("write"))
        assertFalse(c.matches("delete"))
    }
}
