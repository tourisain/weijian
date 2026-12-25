package com.tourisain.weijian.util

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * 快捷键让位规则。
 *
 * 核心是两条：
 * - 拼音候选没上屏时一律让位（否则候选区被抹掉）
 * - 焦点在输入框时，撤销/重做让位给输入框自己的撤销（否则 Ctrl+Z 撤的是整篇笔记）
 */
class ShortcutMapGuardTest {

    @Test
    fun `输入法组合中一律让位`() {
        for (action in ShortcutMap.Action.entries) {
            assertTrue(
                "组合输入时 $action 应让位",
                ShortcutMap.shouldYield(action, isComposing = true, hasFocusedTextField = false)
            )
        }
    }

    @Test
    fun `焦点在输入框时撤销重做让位`() {
        assertTrue(ShortcutMap.shouldYield(ShortcutMap.Action.UNDO, isComposing = false, hasFocusedTextField = true))
        assertTrue(ShortcutMap.shouldYield(ShortcutMap.Action.REDO, isComposing = false, hasFocusedTextField = true))
    }

    @Test
    fun `焦点在输入框时格式化与保存照常`() {
        assertFalse(ShortcutMap.shouldYield(ShortcutMap.Action.BOLD, isComposing = false, hasFocusedTextField = true))
        assertFalse(ShortcutMap.shouldYield(ShortcutMap.Action.ITALIC, isComposing = false, hasFocusedTextField = true))
        assertFalse(ShortcutMap.shouldYield(ShortcutMap.Action.SAVE, isComposing = false, hasFocusedTextField = true))
        assertFalse(ShortcutMap.shouldYield(ShortcutMap.Action.COMMAND_PALETTE, isComposing = false, hasFocusedTextField = true))
    }

    @Test
    fun `焦点不在输入框时一切照常`() {
        for (action in ShortcutMap.Action.entries) {
            assertFalse(
                "无输入焦点时 $action 不该让位",
                ShortcutMap.shouldYield(action, isComposing = false, hasFocusedTextField = false)
            )
        }
    }
}
