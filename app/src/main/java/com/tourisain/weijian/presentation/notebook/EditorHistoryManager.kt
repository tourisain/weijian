package com.tourisain.weijian.presentation.notebook

class EditorHistoryManager(
    private val maxSteps: Int = 100,
    // 每一步都是全文快照：长笔记 × 100 步会把堆吃光，超预算就丢最旧的步骤（始终保留当前态）
    private val maxChars: Int = 2_000_000
) {
    private val undoStack = ArrayDeque<String>()
    private val redoStack = ArrayDeque<String>()
    private var undoChars = 0

    fun push(content: String) {
        // 去重：与栈顶相同（如防抖/动作双推）不入栈，避免"撤销没反应"
        if (undoStack.lastOrNull() == content) return
        undoStack.addLast(content)
        undoChars += content.length
        while (undoStack.size > maxSteps || (undoChars > maxChars && undoStack.size > 1)) {
            undoChars -= undoStack.removeFirst().length
        }
        redoStack.clear()
    }

    fun undo(): String? {
        if (undoStack.size <= 1) return null
        val current = undoStack.removeLast()
        undoChars -= current.length
        redoStack.addLast(current)
        return undoStack.last()
    }

    fun redo(): String? {
        if (redoStack.isEmpty()) return null
        val next = redoStack.removeLast()
        undoStack.addLast(next)
        undoChars += next.length
        return next
    }

    fun canUndo(): Boolean = undoStack.size > 1

    fun canRedo(): Boolean = redoStack.isNotEmpty()

    fun clear() {
        undoStack.clear()
        redoStack.clear()
        undoChars = 0
    }
}
