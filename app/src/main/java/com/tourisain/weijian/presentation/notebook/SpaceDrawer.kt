package com.tourisain.weijian.presentation.notebook

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.tourisain.weijian.R
import com.tourisain.weijian.data.database.entity.NoteCategoryEntity
import com.tourisain.weijian.presentation.icons.Lucide

/**
 * 「空间」抽屉 —— 层级式导航（笔记本树）。
 *
 * MD3 导航决策树：层级式（带嵌套分区）的目的地用**导航抽屉**，而不是底部导航栏。
 * 手机上是模态抽屉（覆盖内容 + 遮罩），平板上是常驻第一栏。
 *
 * 抽屉里的条目直接切换笔记列表的筛选分段（全部 / 笔记本 / 标签 / 收藏 / 私密），
 * 因此不与列表页顶部的 chips 重复——chips 管内容维度，抽屉管空间维度。
 */
@Composable
fun SpaceDrawerContent(
    notebooks: List<NoteCategoryEntity>,
    shelfStats: Map<String, ShelfStats>,
    currentSegment: NotesSegment,
    drilledInto: NoteCategoryEntity?,
    onSegmentSelect: (NotesSegment) -> Unit,
    onOpenNotebook: (NoteCategoryEntity) -> Unit,
    onOpenToday: () -> Unit,
    /** 打开设置页 */
    onOpenSettings: () -> Unit,
    /** 列表排序（从顶栏挪进来） */
    sortOrder: com.tourisain.weijian.util.NoteSorting.Order = com.tourisain.weijian.util.NoteSorting.Order.MODIFIED_DESC,
    onSortOrderChange: (com.tourisain.weijian.util.NoteSorting.Order) -> Unit = {},
    /** 搜索（原顶栏的搜索按钮挪到这里） */
    onOpenSearch: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxHeight()
            .background(WeijianTheme.Surface)
            .verticalScroll(rememberScrollState())
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 8.dp, top = 14.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.space_drawer_title),
                style = AppType.Heading,
                color = WeijianTheme.PrimaryText,
                modifier = Modifier.weight(1f)
            )
            // 排序：从顶栏挪进抽屉（顶栏取消了）
            SortMenuButton(sortOrder = sortOrder, onSortOrderChange = onSortOrderChange)
            IconButton(onClick = onOpenSearch) {
                Icon(
                    imageVector = Lucide.Search,
                    contentDescription = stringResource(R.string.space_drawer_search),
                    tint = WeijianTheme.SecondaryText,
                    modifier = Modifier.size(18.dp)
                )
            }
            // 设置：从顶栏挪进抽屉
            IconButton(onClick = onOpenSettings) {
                Icon(
                    imageVector = Lucide.Settings,
                    contentDescription = stringResource(R.string.settings),
                    tint = WeijianTheme.SecondaryText,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        HorizontalDivider(color = WeijianTheme.Outline, thickness = 0.5.dp)

        SpaceDrawerItem(
            label = stringResource(R.string.notes_segment_all),
            icon = Lucide.Book,
            selected = currentSegment == NotesSegment.All,
            onClick = { onSegmentSelect(NotesSegment.All) }
        )

        // 每日笔记：打开或创建今天的笔记（Obsidian Daily notes 语义）
        SpaceDrawerItem(
            label = stringResource(R.string.today_note),
            icon = Lucide.CalendarClock,
            selected = false,
            onClick = { onOpenToday() }
        )

        HorizontalDivider(color = WeijianTheme.Outline, thickness = 0.5.dp)

        // 笔记本：点它进「笔记本管理」（新建 / 重命名 / 删除），下面的树是直达入口
        SpaceDrawerItem(
            label = stringResource(R.string.notes_segment_notebooks),
            icon = Lucide.Folder,
            selected = currentSegment == NotesSegment.Notebooks && drilledInto == null,
            onClick = { onSegmentSelect(NotesSegment.Notebooks) }
        )
        notebooks.forEach { nb ->
            val count = shelfStats[nb.id]?.count ?: 0
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenNotebook(nb) }
                    .padding(start = 20.dp, end = 20.dp, top = 9.dp, bottom = 9.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(parseNotebookColor(nb.color))
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = nb.name,
                    style = AppType.Body,
                    color = WeijianTheme.PrimaryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = count.toString(),
                    style = AppType.Caption,
                    color = WeijianTheme.TertiaryText
                )
            }
        }

        HorizontalDivider(
            color = WeijianTheme.Outline,
            thickness = 0.5.dp,
            modifier = Modifier.padding(top = 12.dp)
        )

        SpaceDrawerItem(
            label = stringResource(R.string.notes_segment_tags),
            icon = Lucide.Tag,
            selected = currentSegment == NotesSegment.Tags,
            onClick = { onSegmentSelect(NotesSegment.Tags) }
        )
        // 回顾：让旧记录重新产生价值（flomo / Day One 的做法）
        SpaceDrawerItem(
            label = stringResource(R.string.notes_segment_review),
            icon = Lucide.ChartBar,
            selected = currentSegment == NotesSegment.Review,
            onClick = { onSegmentSelect(NotesSegment.Review) }
        )
        SpaceDrawerItem(
            label = stringResource(R.string.notes_segment_favorites),
            icon = Lucide.Favorite,
            selected = currentSegment == NotesSegment.Favorites,
            onClick = { onSegmentSelect(NotesSegment.Favorites) }
        )
        SpaceDrawerItem(
            label = stringResource(R.string.notes_segment_private),
            icon = Lucide.Lock,
            selected = currentSegment == NotesSegment.Private,
            onClick = { onSegmentSelect(NotesSegment.Private) }
        )
        SpaceDrawerItem(
            label = stringResource(R.string.notes_segment_trash),
            icon = Lucide.Trash,
            selected = currentSegment == NotesSegment.Trash,
            onClick = { onSegmentSelect(NotesSegment.Trash) }
        )

        Spacer(Modifier.height(24.dp))
    }
}

/** 抽屉里的一条导航项（图标 + 文案 + 选中底色） */
@Composable
private fun SpaceDrawerItem(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            color = if (selected) WeijianTheme.AccentSoft else Color.Transparent,
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (selected) WeijianTheme.AccentBlack else WeijianTheme.SecondaryText,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(12.dp))
                Text(
                    text = label,
                    style = AppType.Body,
                    color = if (selected) WeijianTheme.AccentBlack else WeijianTheme.PrimaryText,
                    fontWeight = if (selected) androidx.compose.ui.text.font.FontWeight.SemiBold
                                 else androidx.compose.ui.text.font.FontWeight.Normal
                )
            }
        }
    }
}

/** 笔记本颜色（容错解析，失败回落到强调色） */
internal fun parseNotebookColor(hex: String): Color = runCatching {
    Color(android.graphics.Color.parseColor(hex))
}.getOrDefault(WeijianTheme.AccentBlack)
