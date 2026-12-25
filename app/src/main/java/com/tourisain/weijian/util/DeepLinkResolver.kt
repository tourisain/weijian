package com.tourisain.weijian.util

/**
 * 外部深链解析（纯函数，可单测）。
 *
 * 两类入口：
 * 1. `route_to` extra —— 明确的路由串，如 `notebook_view?openNote=xxx`
 * 2. 集合型小组件的 fill-in intent —— Launcher 合并进来的 `noteId`
 *
 * 桌面小组件点某条笔记走的是第 2 类：模板 PendingIntent 指向 MainActivity，
 * Launcher 把每行的 fill-in extras 合并进来。
 */
object DeepLinkResolver {

    /** 集合型小组件行携带的笔记 id extra 键 */
    const val EXTRA_NOTE_ID = "com.tourisain.weijian.extra.NOTE_ID"

    /**
     * 解析出目标路由；没有可用目标时返回 null。
     *
     * @param routeTo 直接给的路由串
     * @param fillInNoteId 集合型小组件行带过来的笔记 id
     */
    fun resolve(routeTo: String?, fillInNoteId: String?): String? {
        routeTo?.takeIf { it.isNotBlank() }?.let { return it }
        val noteId = fillInNoteId?.takeIf { it.isNotBlank() } ?: return null
        return "notebook_view?openNote=$noteId"
    }
}
