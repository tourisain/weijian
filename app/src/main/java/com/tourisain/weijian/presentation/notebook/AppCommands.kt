package com.tourisain.weijian.presentation.notebook

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import com.tourisain.weijian.R
import com.tourisain.weijian.presentation.icons.Lucide
import com.tourisain.weijian.util.CommandScore
import com.tourisain.weijian.util.ShortcutMap

/**
 * 命令面板的命令。
 *
 * 参照 Obsidian / Notion / Raycast 的做法：**一个输入框既能搜笔记也能跑命令**
 * （调研见方案文档 §2.7）。空输入时列出常用命令，有输入时命令与笔记一起匹配。
 */
data class AppCommand(
    val id: String,
    val title: String,
    /** 额外匹配关键词（本地化后与标题一起参与匹配） */
    val keywords: String = "",
    val icon: ImageVector,
    /** 绑定的快捷键（可选）；命令面板会把它显示在右侧 */
    val shortcut: ShortcutMap.Action? = null
) {
    /**
     * 命令与查询的相关度：0 = 不匹配，正数越大越相关。
     *
     * 原来是布尔 contains，命中后按命令在列表里的固定顺序排 —— 搜「图」时「关系图」未必排前面。
     */
    fun score(query: String): Int = CommandScore.score(title, keywords, query)

    /** 命令是否命中查询（保留布尔语义，供不需要排序的地方用） */
    fun matches(query: String): Boolean = query.isBlank() || score(query) > 0
}

/** 命令 id（执行侧靠它分派） */
object CommandIds {
    const val NEW_NOTE = "new_note"
    const val TODAY = "today"
    const val GRAPH = "graph"
    const val TRASH = "trash"
    const val FAVORITES = "favorites"
    const val PRIVATE = "private"
    const val TAGS = "tags"
    const val SETTINGS = "settings"
}

/** 常用命令清单（文案按当前界面语言） */
@Composable
fun rememberAppCommands(): List<AppCommand> {
    val newNote = stringResource(R.string.command_new_note)
    val today = stringResource(R.string.command_today_note)
    val graph = stringResource(R.string.command_graph)
    val trash = stringResource(R.string.command_trash)
    val favorites = stringResource(R.string.command_favorites)
    val private = stringResource(R.string.command_private)
    val tags = stringResource(R.string.command_tags)
    val settings = stringResource(R.string.command_settings)
    return remember(newNote, today, graph, trash, favorites, private, tags, settings) {
        listOf(
            AppCommand(CommandIds.NEW_NOTE, newNote, "create write blank new", Lucide.FilePlus, ShortcutMap.Action.NEW_NOTE),
            AppCommand(CommandIds.TODAY, today, "daily diary today", Lucide.CalendarClock),
            AppCommand(CommandIds.GRAPH, graph, "graph relation map", Lucide.Network),
            AppCommand(CommandIds.TRASH, trash, "trash bin deleted", Lucide.Trash),
            AppCommand(CommandIds.FAVORITES, favorites, "star favorite", Lucide.Favorite),
            AppCommand(CommandIds.PRIVATE, private, "private lock secret", Lucide.Lock),
            AppCommand(CommandIds.TAGS, tags, "tag label", Lucide.Tag),
            AppCommand(CommandIds.SETTINGS, settings, "settings preferences", Lucide.Settings)
        )
    }
}
