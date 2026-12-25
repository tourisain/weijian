package com.tourisain.weijian.presentation.notebook

import androidx.annotation.StringRes
import androidx.compose.ui.graphics.vector.ImageVector
import com.tourisain.weijian.R
import com.tourisain.weijian.presentation.icons.Lucide

/**
 * 一级导航（不再有底部导航栏）。
 *
 * 2026-11-04 工作台重构 + MD3 规范修正：NavigationBar 的红线是「至少 3 个目的地」，
 * 而微简只有「笔记 / 搜索」两个 —— FAB 也不属于导航栏。于是底栏整个撤掉：
 * - 列表 / 搜索由**顶栏动作**切换（顶栏：空间 / 品牌 / 搜索 / 设置）
 * - 新建笔记由**浮在内容区右下角的 FAB**承担
 * - 空间（笔记本树）是层级式导航，按 MD3 决策树走**导航抽屉**
 *
 * `AppTab` 仍保留：它是内容区当前显示哪一块的状态，不是导航栏。
 */
enum class AppTab(val icon: ImageVector, @StringRes val labelRes: Int) {
    /** 笔记：全部 / 笔记本 / 标签 / 收藏 / 私密 */
    Notes(Lucide.Book, R.string.tab_notes),

    /** 搜索：查找入口 */
    Search(Lucide.Search, R.string.tab_search)
}

/** 「笔记」Tab 内的分段 */
enum class NotesSegment(@StringRes val labelRes: Int) {
    All(R.string.notes_segment_all),
    Notebooks(R.string.notes_segment_notebooks),
    Tags(R.string.notes_segment_tags),
    Favorites(R.string.notes_segment_favorites),
    Private(R.string.notes_segment_private),

    /** 回顾：今天 / 近 7 天 / 近 30 天的记录与统计 */
    Review(R.string.notes_segment_review),

    /** 回收站：删除后的笔记在这里，可以恢复 */
    Trash(R.string.notes_segment_trash)
}
