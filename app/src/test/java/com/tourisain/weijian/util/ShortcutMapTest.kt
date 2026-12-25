package com.tourisain.weijian.util

import com.tourisain.weijian.util.ShortcutMap.Action
import com.tourisain.weijian.util.ShortcutMap.Modifier
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** 快捷键映射表的守卫 */
class ShortcutMapTest {

    @Test
    fun `每个动作都有默认绑定`() {
        for (action in Action.entries) {
            assertTrue("动作 ${action.name} 缺少绑定", ShortcutMap.defaults.containsKey(action))
        }
    }

    @Test
    fun `绑定键位不重复`() {
        val keys = ShortcutMap.defaults.values.map { it.key.uppercase() }
        assertEquals("键位重复：$keys", keys.size, keys.toSet().size)
    }

    @Test
    fun `Ctrl 在非 mac 上命中`() {
        assertTrue(
            ShortcutMap.matches(Action.BOLD, "B", setOf(Modifier.CTRL), mac = false)
        )
        assertFalse(
            ShortcutMap.matches(Action.BOLD, "B", setOf(Modifier.CTRL), mac = true)
        )
    }

    @Test
    fun `Meta 在 mac 上命中`() {
        assertTrue(
            ShortcutMap.matches(Action.BOLD, "B", setOf(Modifier.META), mac = true)
        )
        assertFalse(
            ShortcutMap.matches(Action.BOLD, "B", setOf(Modifier.META), mac = false)
        )
    }

    @Test
    fun `没有主修饰键不命中`() {
        assertFalse(ShortcutMap.matches(Action.BOLD, "B", emptySet(), mac = false))
    }

    @Test
    fun `键位不对不命中`() {
        assertFalse(
            ShortcutMap.matches(Action.BOLD, "I", setOf(Modifier.CTRL), mac = false)
        )
    }

    @Test
    fun `键位大小写不敏感`() {
        assertTrue(
            ShortcutMap.matches(Action.BOLD, "b", setOf(Modifier.CTRL), mac = false)
        )
    }

    @Test
    fun `额外按下 Shift 不影响命中`() {
        assertTrue(
            ShortcutMap.matches(Action.BOLD, "B", setOf(Modifier.CTRL, Modifier.SHIFT), mac = false)
        )
    }

    @Test
    fun `显示文本按平台区分`() {
        assertEquals("⌘B", ShortcutMap.label(Action.BOLD, mac = true))
        assertEquals("Ctrl+B", ShortcutMap.label(Action.BOLD, mac = false))
    }

    @Test
    fun `撤销与重做键位不同`() {
        assertFalse(
            ShortcutMap.defaults[Action.UNDO]?.key == ShortcutMap.defaults[Action.REDO]?.key
        )
    }

    @Test
    fun `Android 判定下 Ctrl 或 Meta 任一即可命中`() {
        assertTrue(
            ShortcutMap.matchesAndroid(Action.BOLD, "B", setOf(Modifier.CTRL))
        )
        assertTrue(
            ShortcutMap.matchesAndroid(Action.BOLD, "B", setOf(Modifier.META))
        )
        assertFalse(
            ShortcutMap.matchesAndroid(Action.BOLD, "B", setOf(Modifier.SHIFT))
        )
        assertFalse(
            ShortcutMap.matchesAndroid(Action.BOLD, "B", emptySet())
        )
    }

    @Test
    fun `keyCode 映射到字母`() {
        assertEquals("B", ShortcutMap.keyNameFromCode(30L))
        assertEquals("Z", ShortcutMap.keyNameFromCode(54L))
        assertEquals("A", ShortcutMap.keyNameFromCode(29L))
        // 非字母键返回 null
        assertEquals(null, ShortcutMap.keyNameFromCode(4L))
    }
}
