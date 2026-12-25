package com.tourisain.weijian.presentation.notebook

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.tourisain.weijian.R
import com.tourisain.weijian.data.database.entity.NoteCategoryEntity
import com.tourisain.weijian.data.database.entity.NoteEntity
import com.tourisain.weijian.presentation.common.AppleAlertDialog
import com.tourisain.weijian.presentation.icons.Lucide
import com.tourisain.weijian.util.MarkdownLineParser
import com.tourisain.weijian.util.NoteTags
import com.tourisain.weijian.presentation.components.EmptyState
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * 「笔记」Tab —— 全部笔记的统一入口。
 *
 * 旧版缺这个页面：笔记只能从「今日流」按时间翻，或者从「书架」进笔记本，
 * 想按笔记本 / 标签 / 收藏浏览同一批笔记没有任何入口。
 */
@Composable
fun AllNotesScreen(
    allNotes: List<NoteEntity>,
    notebooks: List<NoteCategoryEntity>,
    shelfStats: Map<String, ShelfStats>,
    favoritePages: List<Pair<NoteEntity, String>>,
    lockedNotes: List<NoteEntity>,
    allTags: Map<String, Int>,
    segment: NotesSegment,
    onOpenNote: (NoteEntity) -> Unit,
    onOpenNotebook: (NoteCategoryEntity) -> Unit,
    onCreateNote: () -> Unit,
    onCreateNotebook: () -> Unit,
    onDeleteNote: (NoteEntity) -> Unit,
    /** 删除标签（会从所有笔记上移除该标签） */
    onDeleteTag: (String) -> Unit = {},
    /** 重命名标签（改的是所有笔记上的这个标签） */
    onRenameTag: (String, String) -> Unit = { _, _ -> },
    deletedNotes: List<NoteEntity>,
    onRestoreNote: (NoteEntity) -> Unit,
    onPermanentDelete: (NoteEntity) -> Unit,
    onClearTrash: () -> Unit,
    drilledNotebook: NoteCategoryEntity?,
    onDrillChange: (NoteCategoryEntity?) -> Unit,
    onNotebookOptions: (NoteCategoryEntity) -> Unit,
    onDeleteNotebook: (NoteCategoryEntity) -> Unit,
    /** 当前排序方式 */
    sortOrder: com.tourisain.weijian.util.NoteSorting.Order = com.tourisain.weijian.util.NoteSorting.Order.MODIFIED_DESC,
    /** 切换分段（顶部的笔记本 / 回收站快捷按钮） */
    onSwitchSegment: (NotesSegment) -> Unit = {},
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(WeijianTheme.Background)
    ) {
        // 顶栏取消了：品牌、搜索、设置、排序都进了空间抽屉。
        // 这里只留两枚常用跳转（笔记本 / 回收站），竖排，不占横向空间。
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            QuickSegmentButton(
                icon = Lucide.Folder,
                label = stringResource(R.string.notes_segment_notebooks),
                onClick = { onSwitchSegment(NotesSegment.Notebooks) }
            )
            QuickSegmentButton(
                icon = Lucide.Trash,
                label = stringResource(R.string.notes_segment_trash),
                onClick = { onSwitchSegment(NotesSegment.Trash) }
            )
        }
        // 空间切换（全部/笔记本/标签/收藏/私密）统一收在空间抽屉里，
        // 列表页不再重复放一组分段控件——重复入口是「看着能用但不知道该点哪个」的来源
        when (segment) {
            NotesSegment.All -> AllNotesList(
                notes = allNotes,
                notebooks = notebooks,
                sortOrder = sortOrder,
                onOpenNote = onOpenNote,
                onDeleteNote = onDeleteNote,
                onCreateNote = onCreateNote
            )
            NotesSegment.Notebooks -> {
                val nb = drilledNotebook
                if (nb == null) {
                    NotebookList(
                        notebooks = notebooks,
                        shelfStats = shelfStats,
                        onOpenNotebook = { target ->
                            onDrillChange(target)
                            onOpenNotebook(target)
                        },
                        onCreateNotebook = onCreateNotebook,
                        onNotebookOptions = onNotebookOptions,
                        onDeleteNotebook = onDeleteNotebook
                    )
                } else {
                    NotebookNotesList(
                        notebook = nb,
                        notebooks = notebooks,
                        notes = allNotes.filter { it.categoryId == nb.id },
                        onBack = { onDrillChange(null) },
                        onOpenNote = onOpenNote,
                        onDeleteNote = onDeleteNote,
                        onCreateNote = onCreateNote
                    )
                }
            }
            NotesSegment.Tags -> TagList(
                allTags = allTags,
                allNotes = allNotes,
                onOpenNote = onOpenNote,
                onDeleteNote = onDeleteNote,
                onDeleteTag = onDeleteTag,
                onRenameTag = onRenameTag
            )
            NotesSegment.Review -> ReviewPanel(
                notes = allNotes,
                onOpenNote = onOpenNote
            )
            NotesSegment.Favorites -> SimpleNoteList(
                notes = favoritePages.map { it.first },
                emptyTitle = stringResource(R.string.notes_empty_favorites_title),
                emptySubtitle = stringResource(R.string.notes_empty_favorites_subtitle),
                onOpenNote = onOpenNote,
                onDeleteNote = onDeleteNote
            )
            NotesSegment.Private -> SimpleNoteList(
                notes = lockedNotes,
                emptyTitle = stringResource(R.string.notes_empty_private_title),
                emptySubtitle = stringResource(R.string.notes_empty_private_subtitle),
                onOpenNote = onOpenNote,
                onDeleteNote = onDeleteNote
            )
            NotesSegment.Trash -> TrashList(
                notes = deletedNotes,
                onRestore = onRestoreNote,
                onPermanentDelete = onPermanentDelete,
                onClearAll = onClearTrash
            )
        }
    }
}

/** 顶部的一枚分段快捷按钮：图标 + 文字（一行一个，竖排） */
@Composable
private fun QuickSegmentButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = WeijianTheme.AccentBlack,
            modifier = Modifier.size(18.dp)
        )
        Spacer(Modifier.width(10.dp))
        Text(
            text = label,
            style = AppType.Body,
            color = WeijianTheme.PrimaryText
        )
    }
}

/** 顶部分段控件 */
@Composable
private fun NotesSegmentBar(segment: NotesSegment, onSegmentChange: (NotesSegment) -> Unit) {
    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(NotesSegment.entries.toList()) { s ->
            val selected = s == segment
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (selected) WeijianTheme.AccentSoft else WeijianTheme.Surface,
                modifier = Modifier.clickable { onSegmentChange(s) }
            ) {
                Text(
                    text = stringResource(s.labelRes),
                    style = AppType.Label,
                    color = if (selected) WeijianTheme.AccentBlack else WeijianTheme.SecondaryText,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                )
            }
        }
    }
}

/**
 * 排序菜单：按修改时间 / 创建时间 / 标题排序。
 *
 * 偏好键 `note_sort_order` 此前一直没有调用方（DAO 排序写死），
 * 这里把它真正接上 —— 排序在内存里做，不动 DAO、不动 schema。
 */
@Composable
internal fun SortMenuButton(
    sortOrder: com.tourisain.weijian.util.NoteSorting.Order,
    onSortOrderChange: (com.tourisain.weijian.util.NoteSorting.Order) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        IconButton(onClick = { expanded = true }) {
            Icon(
                imageVector = Lucide.ArrowUpDown,
                contentDescription = stringResource(R.string.sort_by),
                tint = WeijianTheme.SecondaryText,
                modifier = Modifier.size(19.dp)
            )
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            com.tourisain.weijian.util.NoteSorting.Order.entries.forEach { order ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = stringResource(order.labelRes()),
                            color = if (order == sortOrder) WeijianTheme.AccentBlack else WeijianTheme.PrimaryText,
                            fontWeight = if (order == sortOrder) FontWeight.Medium else FontWeight.Normal
                        )
                    },
                    onClick = {
                        expanded = false
                        onSortOrderChange(order)
                    }
                )
            }
        }
    }
}

/** 排序方式的显示文案（文案归界面层，util 层不碰资源） */
@Composable
private fun com.tourisain.weijian.util.NoteSorting.Order.labelRes(): Int = when (this) {
    com.tourisain.weijian.util.NoteSorting.Order.MODIFIED_DESC -> R.string.sort_modified_desc
    com.tourisain.weijian.util.NoteSorting.Order.CREATED_DESC -> R.string.sort_created_desc
    com.tourisain.weijian.util.NoteSorting.Order.CREATED_ASC -> R.string.sort_created_asc
    com.tourisain.weijian.util.NoteSorting.Order.TITLE_ASC -> R.string.sort_title_asc
    com.tourisain.weijian.util.NoteSorting.Order.TITLE_DESC -> R.string.sort_title_desc
}

/**
 * 久未备份提醒条。
 *
 * 刻意做成**藏青描边**而不是红色警告：这个位置在首页最上面，
 * 红底会让人以为出了错、以为记笔记要付代价 —— 违背「打开就写」的产品意图。
 */

/** 全部笔记：按「今天 / 昨天 / 更早」分组 */
@Composable
private fun AllNotesList(
    notes: List<NoteEntity>,
    notebooks: List<NoteCategoryEntity>,
    sortOrder: com.tourisain.weijian.util.NoteSorting.Order,
    onOpenNote: (NoteEntity) -> Unit,
    onDeleteNote: (NoteEntity) -> Unit,
    onCreateNote: () -> Unit
) {
    if (notes.isEmpty()) {
        EmptyState(
            icon = Lucide.StickyNote,
            title = stringResource(R.string.notes_empty_title)
        )
        return
    }
    // 分组按创建时间，组内按用户选的排序；分组顺序跟随排序（选「最早创建」时整列反过来）
    val groups = remember(notes, sortOrder) {
        com.tourisain.weijian.util.NoteSorting.groupByCreated(notes, System.currentTimeMillis())
    }
    val groupOrder = remember(sortOrder) {
        com.tourisain.weijian.util.NoteSorting.groupOrder(sortOrder)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        groupOrder.forEach { group ->
            val groupNotes = groups[group].orEmpty()
            if (groupNotes.isEmpty()) return@forEach
            item {
                SectionHeader(
                    title = stringResource(
                        when (group) {
                            com.tourisain.weijian.util.NoteSorting.Group.TODAY -> R.string.today
                            com.tourisain.weijian.util.NoteSorting.Group.YESTERDAY -> R.string.yesterday
                            com.tourisain.weijian.util.NoteSorting.Group.EARLIER -> R.string.earlier
                        }
                    ),
                    count = groupNotes.size
                )
            }
            items(groupNotes, key = { it.id }) { NoteRow(it, notebooks, onOpenNote, onDeleteNote) }
        }
        item {
            NewNoteButton(onClick = onCreateNote)
        }
    }
}

@Composable
private fun SectionHeader(title: String, count: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 14.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = title, style = AppType.Heading, color = WeijianTheme.PrimaryText)
        Spacer(Modifier.width(8.dp))
        Text(text = "$count", style = AppType.Caption, color = WeijianTheme.TertiaryText)
    }
}

/** 列表里正文预览的行数；超过就出现「展开」 */
private const val PREVIEW_LINES = 6

/**
 * 单行笔记：左侧 3dp 色条 + 无衬线标题 + 摘要 + 合并后的元信息。
 * 长按删除（替代原「今天」页的删除入口）。
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun NoteRow(
    note: NoteEntity,
    notebooks: List<NoteCategoryEntity>,
    onOpenNote: (NoteEntity) -> Unit,
    onDeleteNote: (NoteEntity) -> Unit
) {
    val notebook = note.categoryId?.let { id -> notebooks.firstOrNull { it.id == id } }
    val notebookName = notebook?.name ?: ""
    var confirmDelete by remember { mutableStateOf(false) }
    // 展开态按笔记 id 记忆：滚出视口再回来仍保持展开
    var expanded by rememberSaveable(note.id) { mutableStateOf(false) }
    // 卡片风格（全局外观定制里选）
    val style = AppearanceState.cardStyle

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = { onOpenNote(note) },
                onLongClick = { confirmDelete = true }
            )
            .then(
                if (style.paperSurface)
                    Modifier.background(WeijianTheme.Surface, RoundedCornerShape(14.dp))
                        .padding(horizontal = 14.dp, vertical = 4.dp)
                else Modifier
            )
            .padding(vertical = style.rowPaddingDp.dp),
        verticalAlignment = Alignment.Top
    ) {
        // 左侧色条：取笔记本的颜色，一眼看出归属哪个笔记本
        // （笔记自身 color 默认是纯白 #FFFFFF，用它等于隐形）
        if (style.accentBar) {
            Box(
                modifier = Modifier
                    .padding(top = 3.dp)
                    .width(3.dp)
                    .height(30.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(
                        notebook?.let { parseColor(it.color) } ?: WeijianTheme.AccentBlack
                    )
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = note.title.ifBlank { stringResource(R.string.untitled_note) },
                style = AppType.Body.copy(
                    fontWeight = if (style.titleBold) FontWeight.SemiBold else FontWeight.Normal,
                    fontSize = if (style.titleSizeSp > 0) style.titleSizeSp.sp else AppType.Body.fontSize
                ),
                color = WeijianTheme.PrimaryText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            // 摘要用纯文本：模板笔记的正文全是 Markdown 标记，直接当摘要会显示成一屏 "## …"
            // 摘要要走 CommonMark 解析（比正则慢），记住结果，别在每次重组时重算
            val snippet = remember(note.content) { MarkdownLineParser.plainText(note.content) }
            if (style.showSnippet && snippet.isNotEmpty()) {
                Text(
                    text = snippet,
                    style = AppType.Caption,
                    color = WeijianTheme.SecondaryText,
                    maxLines = style.snippetLines,
                    overflow = TextOverflow.Ellipsis
                )
            }
            // 元信息合并成一行
            if (style.showMeta) Text(
                text = buildString {
                    if (notebookName.isNotBlank()) {
                        append(notebookName)
                        append(" · ")
                    }
                    append(formatTime(note.updatedAt))
                },
                style = AppType.Caption,
                color = WeijianTheme.TertiaryText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            // 长笔记就地展开，不用点进编辑器（随手记用户靠「扫一眼」回看）
            val plainLines = snippet.lines()
            if (plainLines.size > PREVIEW_LINES) {
                Text(
                    text = stringResource(if (expanded) R.string.note_collapse else R.string.note_expand),
                    style = AppType.Caption,
                    color = WeijianTheme.AccentBlack,
                    modifier = Modifier
                        .clickable { expanded = !expanded }
                        .padding(vertical = 2.dp)
                )
                if (expanded) {
                    Text(
                        text = plainLines.joinToString("\n"),
                        style = AppType.Caption,
                        color = WeijianTheme.SecondaryText,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                }
            }
        }
        // 封面缩略图：配了封面的笔记在右侧露一张小图，列表里一眼认出来
        if (style.coverSizeDp > 0 && AppearanceState.showCoverInList) {
            note.coverUri?.let { uri ->
                AsyncImage(
                    model = uri,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .padding(start = 10.dp)
                        .size(style.coverSizeDp.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(WeijianTheme.Background)
                )
            }
        }
        if (note.isFavorite) {
            Icon(
                imageVector = Lucide.Favorite,
                contentDescription = null,
                tint = WeijianTheme.AccentBlack,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(8.dp))
        }
        if (note.isLocked) {
            Icon(
                imageVector = Lucide.Lock,
                contentDescription = null,
                tint = WeijianTheme.TertiaryText,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(8.dp))
        }
        Icon(
            imageVector = Lucide.ChevronRight,
            contentDescription = null,
            tint = WeijianTheme.TertiaryText,
            modifier = Modifier.size(16.dp)
        )
    }

    if (confirmDelete) {
        AppleAlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = {
                Text(
                    text = stringResource(R.string.delete_note),
                    style = AppType.Title,
                    color = WeijianTheme.AccentBlack
                )
            },
            text = { Text(stringResource(R.string.delete_note_message)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmDelete = false
                        onDeleteNote(note)
                    }
                ) {
                    Text(stringResource(R.string.delete), color = WeijianTheme.Destructive)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) {
                    Text(stringResource(R.string.cancel), color = WeijianTheme.SecondaryText)
                }
            }
        )
    }
}

/** 快速记录输入框：首行作标题，其余行作正文，右侧 ↑ 保存。 */

/** 笔记本下的笔记：带返回头的紧凑列表 */
@Composable
private fun NotebookNotesList(
    notebook: NoteCategoryEntity,
    notebooks: List<NoteCategoryEntity>,
    notes: List<NoteEntity>,
    onBack: () -> Unit,
    onOpenNote: (NoteEntity) -> Unit,
    onDeleteNote: (NoteEntity) -> Unit,
    onCreateNote: () -> Unit
) {
    Column(Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onBack() }
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Lucide.ChevronLeft,
                contentDescription = stringResource(R.string.back),
                tint = WeijianTheme.AccentBlack,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = notebook.name,
                style = AppType.Heading,
                color = WeijianTheme.AccentBlack
            )
        }
        if (notes.isEmpty()) {
            EmptyState(
                icon = Lucide.StickyNote,
                title = stringResource(R.string.notes_empty_title)
            )
            NewNoteButton(onClick = onCreateNote)
        } else {
            LazyColumn(Modifier.fillMaxSize()) {
                items(notes, key = { it.id }) { note ->
                    NoteRow(
                        note = note,
                        notebooks = notebooks,
                        onOpenNote = onOpenNote,
                        onDeleteNote = onDeleteNote
                    )
                }
                item { NewNoteButton(onClick = onCreateNote) }
            }
        }
    }
}

/** 笔记本列表 */
@Composable
private fun NotebookList(
    notebooks: List<NoteCategoryEntity>,
    shelfStats: Map<String, ShelfStats>,
    onOpenNotebook: (NoteCategoryEntity) -> Unit,
    onCreateNotebook: () -> Unit,
    onNotebookOptions: (NoteCategoryEntity) -> Unit,
    onDeleteNotebook: (NoteCategoryEntity) -> Unit
) {
    if (notebooks.isEmpty()) {
        Column(modifier = Modifier.fillMaxSize()) {
            EmptyState(
                icon = Lucide.FolderOpen,
                title = stringResource(R.string.notes_empty_notebooks_title),
                subtitle = stringResource(R.string.notes_empty_notebooks_subtitle)
            )
            NewNotebookButton(onClick = onCreateNotebook)
        }
        return
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        items(notebooks, key = { it.id }) { nb ->
            val style = AppearanceState.cardStyle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(
                        if (style.paperSurface)
                            Modifier.background(WeijianTheme.Surface, RoundedCornerShape(14.dp))
                                .padding(horizontal = 14.dp, vertical = 4.dp)
                        else Modifier
                    )
                    .clickable { onOpenNotebook(nb) }
                    .padding(vertical = style.rowPaddingDp.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(shape = CircleShape, color = parseColor(nb.color)) {
                    Box(modifier = Modifier.size(32.dp))
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = nb.name,
                        style = AppType.Body.copy(
                            fontWeight = if (style.titleBold) FontWeight.SemiBold else FontWeight.Normal,
                            fontSize = if (style.titleSizeSp > 0) style.titleSizeSp.sp else AppType.Body.fontSize
                        ),
                        color = WeijianTheme.PrimaryText,
                        maxLines = 1
                    )
                    if (style.showMeta) {
                        Text(
                            text = stringResource(R.string.notebook_note_count, shelfStats[nb.id]?.count ?: 0),
                            style = AppType.Caption,
                            color = WeijianTheme.TertiaryText
                        )
                    }
                }
                Text(
                    text = "⋯",
                    style = AppType.Body,
                    color = WeijianTheme.SecondaryText,
                    modifier = Modifier
                        .clickable { onNotebookOptions(nb) }
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                )
                Icon(
                    imageVector = Lucide.Trash,
                    contentDescription = stringResource(R.string.delete_notebook),
                    tint = WeijianTheme.TertiaryText,
                    modifier = Modifier
                        .clickable { onDeleteNotebook(nb) }
                        .size(18.dp)
                )
            }
        }
        item { NewNotebookButton(onClick = onCreateNotebook) }
    }
}

/**
 * 标签列表：点标签看它的全部笔记，点垃圾桶删掉这个标签（会从所有笔记上移除）。
 */
@Composable
private fun TagList(
    allTags: Map<String, Int>,
    allNotes: List<NoteEntity>,
    onOpenNote: (NoteEntity) -> Unit,
    onDeleteNote: (NoteEntity) -> Unit,
    onDeleteTag: (String) -> Unit,
    onRenameTag: (String, String) -> Unit
) {
    if (allTags.isEmpty()) {
        EmptyState(
            icon = Lucide.Tag,
            title = stringResource(R.string.notes_empty_tags_title),
            subtitle = stringResource(R.string.notes_empty_tags_subtitle)
        )
        return
    }
    // 选中的标签：非空时展示该标签下的全部笔记
    var selectedTag by remember { mutableStateOf<String?>(null) }
    // 标签详情是页内状态，系统返回要先退回标签列表；否则会直接触发「确认退出」
    BackHandler(enabled = selectedTag != null) { selectedTag = null }
    val tagNotes = selectedTag?.let { tag ->
        allNotes.filter { note ->
            NoteTags.parse(note.tags).any { it.equals(tag, ignoreCase = true) }
        }
    }.orEmpty()

    if (selectedTag != null) {
        // 标签详情：标题 + 返回 + 笔记列表
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { selectedTag = null }
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Lucide.ChevronLeft,
                    contentDescription = stringResource(R.string.back),
                    tint = WeijianTheme.AccentBlack,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "#$selectedTag",
                    style = AppType.Heading,
                    color = WeijianTheme.PrimaryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "${tagNotes.size}",
                    style = AppType.Caption,
                    color = WeijianTheme.TertiaryText
                )
            }
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                items(tagNotes, key = { it.id }) { note ->
                    NoteRow(note, emptyList(), onOpenNote, onDeleteNote)
                }
            }
        }
        return
    }

    var pendingDeleteTag by remember { mutableStateOf<String?>(null) }
    var pendingRenameTag by remember { mutableStateOf<String?>(null) }
    var renameInput by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        items(allTags.entries.sortedByDescending { it.value }.toList()) { (tag, count) ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { selectedTag = tag }
                    .padding(vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "#$tag", style = AppType.Body, color = WeijianTheme.PrimaryText, modifier = Modifier.weight(1f))
                Text(text = "$count", style = AppType.Caption, color = WeijianTheme.TertiaryText)
                Icon(
                    imageVector = Lucide.Pencil,
                    contentDescription = stringResource(R.string.rename_tag),
                    tint = WeijianTheme.TertiaryText,
                    modifier = Modifier
                        .clickable {
                            pendingRenameTag = tag
                            renameInput = tag
                        }
                        .padding(start = 12.dp)
                        .size(18.dp)
                )
                Icon(
                    imageVector = Lucide.Trash,
                    contentDescription = stringResource(R.string.delete_tag),
                    tint = WeijianTheme.TertiaryText,
                    modifier = Modifier
                        .clickable { pendingDeleteTag = tag }
                        .padding(start = 12.dp)
                        .size(18.dp)
                )
            }
        }
    }

    // 重命名标签：改的是所有笔记上的这个标签
    pendingRenameTag?.let { from ->
        AppleAlertDialog(
            onDismissRequest = { pendingRenameTag = null },
            title = { Text(stringResource(R.string.rename_tag)) },
            text = {
                OutlinedTextField(
                    value = renameInput,
                    onValueChange = { renameInput = it },
                    label = { Text(stringResource(R.string.rename_tag)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = WeijianTheme.AccentBlack,
                        unfocusedBorderColor = WeijianTheme.Separator,
                        cursorColor = WeijianTheme.AccentBlack,
                        focusedLabelColor = WeijianTheme.AccentBlack
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onRenameTag(from, renameInput)
                        pendingRenameTag = null
                    }
                ) { Text(stringResource(R.string.ok)) }
            },
            dismissButton = {
                TextButton(onClick = { pendingRenameTag = null }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }

    // 删除标签要二次确认：它会从所有笔记上移除该标签
    val toDelete = pendingDeleteTag
    if (toDelete != null) {
        AppleAlertDialog(
            onDismissRequest = { pendingDeleteTag = null },
            title = { Text(stringResource(R.string.delete_tag)) },
            text = { Text(stringResource(R.string.delete_tag_confirm, toDelete)) },
            confirmButton = {
                TextButton(onClick = {
                    onDeleteTag(toDelete)
                    pendingDeleteTag = null
                }) {
                    Text(stringResource(R.string.delete), color = WeijianTheme.Destructive)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteTag = null }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }
}

/** 收藏 / 私密这类简单列表 */
@Composable
private fun SimpleNoteList(
    notes: List<NoteEntity>,
    emptyTitle: String,
    emptySubtitle: String,
    onOpenNote: (NoteEntity) -> Unit,
    onDeleteNote: (NoteEntity) -> Unit
) {
    if (notes.isEmpty()) {
        EmptyState(icon = Lucide.StickyNote, title = emptyTitle, subtitle = emptySubtitle)
        return
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        items(notes, key = { it.id }) { note ->
            NoteRow(note, emptyList(), onOpenNote, onDeleteNote)
        }
    }
}

/**
 * 回收站：删除后的笔记留在这里，可恢复或永久删除。
 *
 * 之前删除就是软删除，数据层 API 齐全但界面没有入口 —— 删掉的笔记再也找不回来。
 */
@Composable
private fun TrashList(
    notes: List<NoteEntity>,
    onRestore: (NoteEntity) -> Unit,
    onPermanentDelete: (NoteEntity) -> Unit,
    onClearAll: () -> Unit
) {
    if (notes.isEmpty()) {
        EmptyState(
            icon = Lucide.Trash,
            title = stringResource(R.string.trash_empty_title),
            subtitle = stringResource(R.string.trash_empty_subtitle)
        )
        return
    }
    var confirmClear by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 12.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.trash_hint),
                style = AppType.Caption,
                color = WeijianTheme.TertiaryText,
                modifier = Modifier.weight(1f)
            )
            TextButton(onClick = { confirmClear = true }) {
                Text(stringResource(R.string.trash_clear_all), color = WeijianTheme.Destructive)
            }
        }
        HorizontalDivider(color = WeijianTheme.Outline, thickness = 0.5.dp)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp)
        ) {
            items(notes, key = { it.id }) { note ->
                TrashRow(
                    note = note,
                    onRestore = { onRestore(note) },
                    onPermanentDelete = { onPermanentDelete(note) }
                )
                HorizontalDivider(color = WeijianTheme.Outline, thickness = 0.5.dp)
            }
        }
    }

    if (confirmClear) {
        AppleAlertDialog(
            onDismissRequest = { confirmClear = false },
            title = {
                Text(
                    text = stringResource(R.string.trash_clear_all),
                    style = AppType.Title,
                    color = WeijianTheme.AccentBlack
                )
            },
            text = { Text(stringResource(R.string.trash_clear_message)) },
            confirmButton = {
                TextButton(onClick = {
                    confirmClear = false
                    onClearAll()
                }) {
                    Text(stringResource(R.string.trash_clear_all), color = WeijianTheme.Destructive)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmClear = false }) {
                    Text(stringResource(R.string.cancel), color = WeijianTheme.SecondaryText)
                }
            }
        )
    }
}

/** 回收站里的一行：标题 + 删除时间 + 恢复 / 永久删除 */
@Composable
private fun TrashRow(
    note: NoteEntity,
    onRestore: () -> Unit,
    onPermanentDelete: () -> Unit
) {
    var confirm by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Lucide.Trash,
            contentDescription = null,
            tint = WeijianTheme.TertiaryText,
            modifier = Modifier.size(16.dp)
        )
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = note.title.ifBlank { stringResource(R.string.untitled_note) },
                style = AppType.Body.copy(fontWeight = FontWeight.SemiBold),
                color = WeijianTheme.SecondaryText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = stringResource(
                    R.string.trash_deleted_at,
                    formatTime(note.deletedAt ?: note.updatedAt)
                ),
                style = AppType.Caption,
                color = WeijianTheme.TertiaryText,
                maxLines = 1
            )
        }
        TextButton(onClick = onRestore) {
            Text(stringResource(R.string.trash_restore), color = WeijianTheme.AccentBlack)
        }
        IconButton(onClick = { confirm = true }) {
            Icon(
                imageVector = Lucide.Trash2,
                contentDescription = stringResource(R.string.trash_delete_forever),
                tint = WeijianTheme.Destructive,
                modifier = Modifier.size(16.dp)
            )
        }
    }

    if (confirm) {
        AppleAlertDialog(
            onDismissRequest = { confirm = false },
            title = {
                Text(
                    text = stringResource(R.string.trash_delete_forever),
                    style = AppType.Title,
                    color = WeijianTheme.AccentBlack
                )
            },
            text = { Text(stringResource(R.string.trash_delete_message)) },
            confirmButton = {
                TextButton(onClick = {
                    confirm = false
                    onPermanentDelete()
                }) {
                    Text(stringResource(R.string.trash_delete_forever), color = WeijianTheme.Destructive)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirm = false }) {
                    Text(stringResource(R.string.cancel), color = WeijianTheme.SecondaryText)
                }
            }
        )
    }
}

@Composable
private fun NewNoteButton(onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Lucide.Plus,
            contentDescription = null,
            tint = WeijianTheme.AccentBlack,
            modifier = Modifier.size(18.dp)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = stringResource(R.string.new_note),
            style = AppType.Body,
            color = WeijianTheme.AccentBlack
        )
    }
}

@Composable
private fun NewNotebookButton(onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Lucide.Plus,
            contentDescription = null,
            tint = WeijianTheme.AccentBlack,
            modifier = Modifier.size(18.dp)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = stringResource(R.string.new_notebook),
            style = AppType.Body,
            color = WeijianTheme.AccentBlack
        )
    }
}

private fun parseColor(hex: String): androidx.compose.ui.graphics.Color = runCatching {
    androidx.compose.ui.graphics.Color(android.graphics.Color.parseColor(hex))
}.getOrDefault(WeijianTheme.AccentBlack)

private val timeFormat = SimpleDateFormat("MM-dd HH:mm", Locale.getDefault())

private fun formatTime(ts: Long): String = runCatching { timeFormat.format(Date(ts)) }.getOrDefault("")
