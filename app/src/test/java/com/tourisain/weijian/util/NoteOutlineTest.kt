package com.tourisain.weijian.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NoteOutlineTest {

    @Test
    fun `解析多级标题并保留顺序`() {
        val text = """
            # 总览

            一些正文。

            ## 第一节

            内容

            ### 细节

            ## 第二节
        """.trimIndent()

        val outline = NoteOutline.parse(text)

        assertEquals(4, outline.size)
        assertEquals("总览", outline[0].title)
        assertEquals(1, outline[0].level)
        assertEquals("第一节", outline[1].title)
        assertEquals(2, outline[1].level)
        assertEquals("细节", outline[2].title)
        assertEquals(3, outline[2].level)
        assertEquals("第二节", outline[3].title)
    }

    @Test
    fun `offset 指向标题行首字符`() {
        val text = "第一行\n# 标题\n第三行"
        val outline = NoteOutline.parse(text)

        assertEquals(1, outline.size)
        assertEquals(4, outline[0].offset)
        assertEquals(text.indexOf("# 标题"), outline[0].offset)
        assertEquals(1, outline[0].lineIndex)
    }

    @Test
    fun `代码块内的井号行不算标题`() {
        val text = """
            # 真标题

            ```
            # 注释行
            ```
        """.trimIndent()

        val outline = NoteOutline.parse(text)

        assertEquals(1, outline.size)
        assertEquals("真标题", outline[0].title)
    }

    @Test
    fun `无标题时返回空列表`() {
        assertTrue(NoteOutline.parse("").isEmpty())
        assertTrue(NoteOutline.parse("只有正文，没有井号").isEmpty())
        assertTrue(NoteOutline.parse("#没有空格也不是标题").isEmpty())
    }

    @Test
    fun `六级以上井号不解析为标题`() {
        val outline = NoteOutline.parse("####### 七个井号")
        assertTrue(outline.isEmpty())
    }

    @Test
    fun `字数为中文字数加英文词数`() {
        assertEquals(2, NoteOutline.wordCount("你好"))
        assertEquals(1, NoteOutline.wordCount("hello"))
        assertEquals(3, NoteOutline.wordCount("你好 world"))
        assertEquals(2, NoteOutline.wordCount("hello world"))
    }

    @Test
    fun `标点不计入字数且会分隔词`() {
        assertEquals(0, NoteOutline.wordCount("，。！？"))
        assertEquals(2, NoteOutline.wordCount("hello, world"))
        assertEquals(1, NoteOutline.wordCount("2026"))
    }

    @Test
    fun `空文本字数为零`() {
        assertEquals(0, NoteOutline.wordCount(""))
    }

    // ---- 一次行扫描（scan）合并了大纲与字数，下面几条守住重写时最容易丢的细节 ----

    @Test
    fun `一次扫描同时给出大纲与字数`() {
        val text = "# 标题\n正文 here\n## 小节"
        val scan = NoteOutline.scan(text)
        assertEquals(2, scan.outline.size)
        assertEquals("标题", scan.outline[0].title)
        assertEquals("小节", scan.outline[1].title)
        assertEquals(NoteOutline.wordCount(text), scan.wordCount)
    }

    @Test
    fun `缩进与首尾空白的标题照样算标题`() {
        val outline = NoteOutline.parse("   # 缩进标题   \n正文")
        assertEquals(1, outline.size)
        assertEquals("缩进标题", outline[0].title)
        assertEquals(1, outline[0].level)
    }

    @Test
    fun `行中间的井号不是标题`() {
        assertTrue(NoteOutline.parse("文字 # 不是标题").isEmpty())
    }

    @Test
    fun `CRLF 结尾的标题照样解析`() {
        val outline = NoteOutline.parse("# 标题\r\n正文")
        assertEquals(1, outline.size)
        assertEquals("标题", outline[0].title)
        assertEquals(0, outline[0].offset)
    }

    @Test
    fun `四个反引号的围栏也算代码块`() {
        val outline = NoteOutline.parse("````\n# 不是标题\n````")
        assertTrue(outline.isEmpty())
    }

    @Test
    fun `扫描的标题偏移与逐行解析一致`() {
        val text = "第一行\n## 标题\n第三行\n### 另一个"
        val scan = NoteOutline.scan(text)
        assertEquals(listOf(4, 14), scan.outline.map { it.offset })
        assertEquals(listOf(1, 3), scan.outline.map { it.lineIndex })
    }
}
