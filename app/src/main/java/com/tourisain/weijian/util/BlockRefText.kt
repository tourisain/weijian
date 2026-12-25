package com.tourisain.weijian.util

/** 块引用插入的结果 */
data class BlockRefInsert(val text: String, val cursor: Int)

/**
 * 块引用的纯文本逻辑。
 *
 * 抽出来是为了能单测：这两个函数决定「用户敲下 [[ 后到底替换哪一段、光标落在哪」，
 * 是整个块引用交互里最容易出错的地方。
 */
object BlockRefText {

    /**
     * 检测光标前是不是刚敲下的 `[[`。
     *
     * @return `[[` 的起点；不是触发状态返回 -1
     */
    fun detectLinkTrigger(text: String, cursor: Int): Int {
        if (cursor < 2 || cursor > text.length) return -1
        if (!text.substring(cursor - 2, cursor).equals("[[")) return -1
        // 连着敲了三个 [ 时不触发（那是用户想写 [[[）
        if (cursor >= 3 && text[cursor - 3] == '[') return -1
        return cursor - 2
    }

    /**
     * 把正文里用户敲下的 `[[` 占位替换成完整的块引用标记。
     *
     * @param anchor `[[` 的起点；无效时退回 fallbackCursor
     * @param fallbackCursor anchor 无效时的插入点
     */
    fun insertBlockRef(
        text: String,
        anchor: Int,
        fallbackCursor: Int,
        ref: String
    ): BlockRefInsert {
        val valid = anchor in 0..(text.length - 2)
        val base = if (valid) text.removeRange(anchor, anchor + 2) else text
        val at = if (valid) anchor else fallbackCursor.coerceIn(0, base.length)
        val newText = base.substring(0, at) + ref + base.substring(at)
        return BlockRefInsert(newText, at + ref.length)
    }
}
