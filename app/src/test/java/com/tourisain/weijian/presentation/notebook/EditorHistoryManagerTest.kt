package com.tourisain.weijian.presentation.notebook

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class EditorHistoryManagerTest {

    @Test
    fun `push deduplicates consecutive identical content`() {
        val h = EditorHistoryManager()
        h.push("a")
        h.push("a")
        h.push("a")
        h.push("b")
        // 撤销：b → a（重复入栈被忽略，不会出现"撤销没反应"的空步）
        assertEquals("a", h.undo())
        assertFalse(h.canUndo())
    }

    @Test
    fun `cap at maxSteps drops oldest`() {
        val h = EditorHistoryManager(maxSteps = 3)
        h.push("1")
        h.push("2")
        h.push("3")
        h.push("4")
        assertEquals("3", h.undo())
        assertEquals("2", h.undo())
        assertNull(h.undo())
    }

    @Test
    fun `undo then redo round trip`() {
        val h = EditorHistoryManager()
        h.push("a")
        h.push("b")
        h.push("c")
        assertEquals("b", h.undo())
        assertEquals("c", h.redo())
        assertNull(h.redo())
    }

    @Test
    fun `new push clears redo`() {
        val h = EditorHistoryManager()
        h.push("a")
        h.push("b")
        h.undo()
        h.push("x")
        assertFalse(h.canRedo())
    }

    @Test
    fun `initial single push cannot undo`() {
        val h = EditorHistoryManager()
        h.push("初始")
        assertFalse(h.canUndo())
        assertNull(h.undo())
    }

    @Test
    fun `empty stack undo and redo return null without throwing`() {
        val h = EditorHistoryManager()
        // 空栈必须安全返回 null，不得抛 NoSuchElementException（last() 的经典崩溃点）
        assertNull(h.undo())
        assertNull(h.redo())
        assertFalse(h.canUndo())
        assertFalse(h.canRedo())
    }

    @Test
    fun `clear resets both stacks`() {
        val h = EditorHistoryManager()
        h.push("a")
        h.push("b")
        h.undo()
        h.clear()
        assertNull(h.undo())
        assertNull(h.redo())
        assertFalse(h.canUndo())
        assertFalse(h.canRedo())
    }

    @Test
    fun `maxSteps of one keeps only latest and never allows undo`() {
        val h = EditorHistoryManager(maxSteps = 1)
        h.push("a")
        h.push("b")
        h.push("c")
        // 只保留最新一条 → 永远无法撤销，且不发生越界
        assertFalse(h.canUndo())
        assertNull(h.undo())
    }

    @Test
    fun `undo on single element stack does not throw`() {
        val h = EditorHistoryManager()
        h.push("only")
        assertNull(h.undo())
        assertNull(h.redo())
    }

    @Test
    fun `char budget drops oldest steps`() {
        val h = EditorHistoryManager(maxSteps = 100, maxChars = 10)
        h.push("aaaaa")
        h.push("bbbbb")
        h.push("ccccc") // 15 > 10 → 丢掉最旧的 aaaaa
        assertEquals("bbbbb", h.undo())
        assertFalse(h.canUndo()) // aaaaa 已被预算挤掉
    }

    @Test
    fun `char budget keeps at least the current state`() {
        val h = EditorHistoryManager(maxSteps = 100, maxChars = 3)
        h.push("aaaaa") // 单步即超预算：仍保留当前态，撤销直接不可用而不是崩
        assertFalse(h.canUndo())
        assertNull(h.undo())
    }

    @Test
    fun `undo and redo keep char accounting consistent`() {
        val h = EditorHistoryManager(maxSteps = 100, maxChars = 10)
        h.push("aaaaa")
        h.push("bbbbb")
        h.undo()
        h.redo()
        h.push("ccccc") // 15 > 10 → 丢掉 aaaaa
        assertEquals("bbbbb", h.undo())
        assertFalse(h.canUndo())
    }
}
