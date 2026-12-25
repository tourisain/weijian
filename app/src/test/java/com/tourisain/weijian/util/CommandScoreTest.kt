package com.tourisain.weijian.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CommandScoreTest {

    @Test
    fun `空查询不匹配（常用命令列表另走一条路）`() {
        assertEquals(0, CommandScore.score("新建笔记", "", ""))
        assertEquals(0, CommandScore.score("新建笔记", "", "   "))
    }

    @Test
    fun `标题前缀命中得分最高`() {
        val prefix = CommandScore.score("关系图", "", "关系")
        val contains = CommandScore.score("打开关系图", "", "关系")
        assertTrue(prefix > contains)
    }

    @Test
    fun `标题包含高于关键词包含`() {
        val inTitle = CommandScore.score("关系图", "", "图")
        val inKeyword = CommandScore.score("收藏", "图 star favorite", "图")
        assertTrue(inTitle > inKeyword)
    }

    @Test
    fun `完全不含时不匹配`() {
        assertEquals(0, CommandScore.score("新建笔记", "", "回收站"))
    }

    @Test
    fun `子序列匹配能命中（关图能命中关系图）`() {
        assertTrue(CommandScore.score("关系图", "", "关图") > 0)
    }

    @Test
    fun `忽略大小写`() {
        assertTrue(CommandScore.score("Settings", "", "settings") > 0)
    }
}
