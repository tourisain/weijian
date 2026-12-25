package com.tourisain.weijian.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NoteLinkParserTest {

    @Test
    fun extractsSimpleLink() {
        assertEquals(listOf("目标笔记"), NoteLinkParser.extractTargets("前面 [[目标笔记]] 后面"))
    }

    @Test
    fun extractsMultipleLinksInOrderWithoutDuplicates() {
        val content = "看 [[A]] 和 [[B]] 还有 [[A]]"
        assertEquals(listOf("A", "B"), NoteLinkParser.extractTargets(content))
    }

    @Test
    fun ignoresDisplayTextAfterPipe() {
        assertEquals(listOf("标题"), NoteLinkParser.extractTargets("[[标题|显示文字]]"))
    }

    @Test
    fun ignoresAnchorAfterHash() {
        assertEquals(listOf("标题"), NoteLinkParser.extractTargets("[[标题#小节]]"))
    }

    @Test
    fun handlesBothPipeAndHash() {
        assertEquals(listOf("标题"), NoteLinkParser.extractTargets("[[标题#小节|显示]]"))
    }

    @Test
    fun trimsWhitespaceAroundTarget() {
        assertEquals(listOf("标题"), NoteLinkParser.extractTargets("[[  标题  ]]"))
    }

    @Test
    fun keepsChineseTitles() {
        assertEquals(listOf("周报 2026"), NoteLinkParser.extractTargets("[[周报 2026]]"))
    }

    @Test
    fun returnsEmptyForContentWithoutLinks() {
        assertEquals(emptyList<String>(), NoteLinkParser.extractTargets("普通正文，没有链接"))
        assertEquals(emptyList<String>(), NoteLinkParser.extractTargets(""))
        assertFalse(NoteLinkParser.hasLinks("普通正文"))
    }

    @Test
    fun ignoresUnclosedOrEmptyBrackets() {
        assertEquals(emptyList<String>(), NoteLinkParser.extractTargets("[[未闭合"))
        assertEquals(emptyList<String>(), NoteLinkParser.extractTargets("[[]]"))
        assertEquals(emptyList<String>(), NoteLinkParser.extractTargets("[[   ]]"))
        assertEquals(emptyList<String>(), NoteLinkParser.extractTargets("[[\n换行]]"))
    }

    @Test
    fun detectsLinkPresence() {
        assertTrue(NoteLinkParser.hasLinks("含 [[链接]] 的正文"))
    }

    @Test
    fun parsesBlockReference() {
        val p = NoteLinkParser.parse("[[目标笔记#^blk_ab12cd34]]").single()

        assertEquals("目标笔记", p.title)
        assertEquals("^blk_ab12cd34", p.anchor)
        assertEquals("blk_ab12cd34", p.blockId)
    }

    @Test
    fun extractsBlockRefs() {
        val refs = NoteLinkParser.extractBlockRefs(
            "引用 [[甲#^blk_1]] 和 [[乙#^blk_2]] 还有整篇 [[丙]] 和小节 [[丁#第一节]]"
        )

        assertEquals(listOf("甲", "乙"), refs.map { it.title })
        assertEquals(listOf("blk_1", "blk_2"), refs.map { it.blockId })
    }

    @Test
    fun blockRefAlsoCountsAsNoteLink() {
        assertEquals(listOf("目标笔记"), NoteLinkParser.extractTargets("[[目标笔记#^blk_x]]"))
    }

    @Test
    fun plainAnchorIsNotBlockRef() {
        val p = NoteLinkParser.parse("[[目标#小节]]").single()

        assertEquals("小节", p.anchor)
        assertEquals(null, p.blockId)
    }
}
