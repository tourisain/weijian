package com.tourisain.weijian.util

import com.tourisain.weijian.data.database.entity.BlockEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BlockIndexerTest {

    private fun block(id: String, line: Int, text: String) =
        BlockEntity(
            id = id,
            noteId = "n1",
            lineIndex = line,
            text = text,
            contentHash = BlockIndexer.hash(text)
        )

    @Test
    fun `按行切分并保持行号连续`() {
        val lines = BlockIndexer.split("第一行\n第二行\n第三行")

        assertEquals(3, lines.size)
        assertEquals(0, lines[0].lineIndex)
        assertEquals(2, lines[2].lineIndex)
        assertEquals("第二行", lines[1].text)
    }

    @Test
    fun `纯新增行时旧块 ID 全部保留`() {
        val old = listOf(block("b1", 0, "A"), block("b2", 1, "B"))
        val lines = BlockIndexer.split("A\nB\nC")

        val r = BlockIndexer.reindex("n1", lines, old)

        assertEquals("b1", r.blocks[0].id)
        assertEquals("b2", r.blocks[1].id)
        assertTrue(r.removedIds.isEmpty())
    }

    @Test
    fun `中间插入一行后后续块 ID 仍对应原内容`() {
        val old = listOf(block("b1", 0, "A"), block("b2", 1, "B"))
        val lines = BlockIndexer.split("A\n插入\nB")

        val r = BlockIndexer.reindex("n1", lines, old)

        assertEquals("b1", r.blocks[0].id)
        assertEquals("b2", r.blocks[2].id)
        assertNotEquals("b1", r.blocks[1].id)
        assertTrue(r.removedIds.isEmpty())
    }

    @Test
    fun `删除一行后被删块的 ID 消失其余保留`() {
        val old = listOf(block("b1", 0, "A"), block("b2", 1, "B"), block("b3", 2, "C"))
        val lines = BlockIndexer.split("A\nC")

        val r = BlockIndexer.reindex("n1", lines, old)

        assertEquals(listOf("b1", "b3"), r.blocks.map { it.id })
        assertEquals(listOf("b2"), r.removedIds)
    }

    @Test
    fun `重复文本按顺序配对不串位`() {
        val old = listOf(block("b1", 0, "X"), block("b2", 1, "X"))
        val lines = BlockIndexer.split("X\nX")

        val r = BlockIndexer.reindex("n1", lines, old)

        assertEquals(listOf("b1", "b2"), r.blocks.map { it.id })
        assertEquals(listOf(0, 1), r.blocks.map { it.lineIndex })
    }

    @Test
    fun `空正文不产生块`() {
        val r = BlockIndexer.reindex("n1", BlockIndexer.split(""), emptyList())

        assertEquals(1, r.blocks.size)
        assertEquals("", r.blocks[0].text)
    }

    @Test
    fun `内容改动后旧块被移除新块获得新 ID`() {
        val old = listOf(block("b1", 0, "旧内容"))
        val lines = BlockIndexer.split("新内容")

        val r = BlockIndexer.reindex("n1", lines, old)

        assertNotEquals("b1", r.blocks[0].id)
        assertEquals(listOf("b1"), r.removedIds)
    }

    @Test
    fun `相同文本得到相同指纹不同文本指纹不同`() {
        assertEquals(BlockIndexer.hash("一样"), BlockIndexer.hash("一样"))
        assertNotEquals(BlockIndexer.hash("一样"), BlockIndexer.hash("不同"))
    }

    @Test
    fun `新块 ID 带 blk_ 前缀且不重复`() {
        val a = BlockIndexer.newBlockId()
        val b = BlockIndexer.newBlockId()

        assertTrue(a.startsWith("blk_"))
        assertNotEquals(a, b)
    }
}
