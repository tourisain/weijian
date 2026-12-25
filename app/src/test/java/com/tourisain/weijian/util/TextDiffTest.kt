package com.tourisain.weijian.util

import com.tourisain.weijian.util.TextDiff.Kind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** 行级 diff 的守卫 */
class TextDiffTest {

    @Test
    fun `内容相同则全是 SAME`() {
        val lines = TextDiff.diff("第一行\n第二行", "第一行\n第二行")
        assertEquals(2, lines.size)
        assertTrue(lines.all { it.kind == Kind.SAME })
    }

    @Test
    fun `新增一行被标成 ADDED`() {
        val lines = TextDiff.diff("A\nB", "A\nB\nC")
        assertEquals(3, lines.size)
        assertEquals(Kind.SAME, lines[0].kind)
        assertEquals(Kind.SAME, lines[1].kind)
        assertEquals(Kind.ADDED, lines[2].kind)
        assertEquals("C", lines[2].newText)
    }

    @Test
    fun `删除一行被标成 REMOVED`() {
        val lines = TextDiff.diff("A\nB\nC", "A\nC")
        assertEquals(3, lines.size)
        assertEquals(Kind.REMOVED, lines[1].kind)
        assertEquals("B", lines[1].oldText)
        assertEquals(Kind.SAME, lines[2].kind)
    }

    @Test
    fun `改写一行被标成 CHANGED 且左右都有内容`() {
        val lines = TextDiff.diff("A\n旧内容\nC", "A\n新内容\nC")
        val changed = lines.filter { it.kind == Kind.CHANGED }
        assertEquals(1, changed.size)
        assertEquals("旧内容", changed[0].oldText)
        assertEquals("新内容", changed[0].newText)
    }

    @Test
    fun `新增与删除数量不等时多出来的是单边行`() {
        val lines = TextDiff.diff("A\nX\nY", "A\nZ")
        // A 相同；X/Y 被 Z 替换 —— 两删一增 → 1 个 CHANGED + 1 个 REMOVED
        val changed = lines.count { it.kind == Kind.CHANGED }
        val removed = lines.count { it.kind == Kind.REMOVED }
        assertEquals(1, changed)
        assertEquals(1, removed)
    }

    @Test
    fun `统计新增与删除行数`() {
        val lines = TextDiff.diff("A\nB", "A\nC\nD")
        val (added, removed) = TextDiff.countChanges(lines)
        assertEquals(2, added)
        assertEquals(1, removed)
    }

    @Test
    fun `改写算作一增一删`() {
        val lines = TextDiff.diff("A\n旧", "A\n新")
        val (added, removed) = TextDiff.countChanges(lines)
        assertEquals(1, added)
        assertEquals(1, removed)
    }

    @Test
    fun `公共前后缀被剥离，改动聚在中间`() {
        val lines = TextDiff.diff("首\n旧\n尾", "首\n新\n尾")
        assertEquals(Kind.SAME, lines.first().kind)
        assertEquals(Kind.SAME, lines.last().kind)
        assertTrue(lines.any { it.kind == Kind.CHANGED })
    }

    @Test
    fun `空旧版对比新内容全是新增`() {
        val lines = TextDiff.diff("", "A\nB")
        assertTrue(lines.filter { it.kind == Kind.ADDED }.size >= 2)
    }

    @Test
    fun `完全不同的两段也能给出结果`() {
        val lines = TextDiff.diff("A\nB\nC", "X\nY\nZ")
        val (added, removed) = TextDiff.countChanges(lines)
        assertEquals(3, added)
        assertEquals(3, removed)
    }

    @Test
    fun `行序调换能看出移动`() {
        val lines = TextDiff.diff("A\nB", "B\nA")
        // 至少有一处不是 SAME
        assertTrue(lines.any { it.kind != Kind.SAME })
    }
}
