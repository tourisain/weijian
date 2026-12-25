package com.tourisain.weijian.presentation.notebook

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.tourisain.weijian.R
import com.tourisain.weijian.data.database.entity.NoteEntity
import com.tourisain.weijian.presentation.icons.Lucide
import kotlinx.coroutines.launch

/**
 * 块引用选择器。
 *
 * 两步：先选笔记，再选该笔记里的段落。选中的段落会分配 / 复用一个块 id，
 * 插入正文的是 `[[笔记标题#^blk_xxxx]]`。
 *
 * 块 id 存在库里而不是正文里（见 BlockIndexer），所以正文导出的 .md 始终干净。
 */
@Composable
fun BlockLinkPickerDialog(
    notes: List<NoteEntity>,
    onResolveBlockId: suspend (noteId: String, lineIndex: Int, text: String) -> String?,
    onInsert: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    var selectedNote by remember { mutableStateOf<NoteEntity?>(null) }
    val scope = rememberCoroutineScope()

    val filtered = remember(notes, query) {
        if (query.isBlank()) notes
        else notes.filter { it.title.contains(query.trim(), ignoreCase = true) }
    }

    // 同名标题的笔记：链接按标题解析，同名会让用户分不清指的是哪一篇
    // （Joplin 官方文档也承认按标题猜链接在同名时必失败）。
    // 有重名时补一行正文首行作为区分线索。
    val duplicatedTitles = remember(filtered) {
        filtered.groupingBy { it.title.trim().lowercase() }
            .eachCount()
            .filter { it.value > 1 }
            .keys
            .toSet()
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = WeijianTheme.White,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 520.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(top = 14.dp, bottom = 8.dp)
                    .heightIn(max = 520.dp)
            ) {
                // 顶栏：返回 / 标题 / 关闭
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (selectedNote != null) {
                        IconButton(onClick = { selectedNote = null }) {
                            Icon(
                                imageVector = Lucide.ChevronLeft,
                                contentDescription = stringResource(R.string.back),
                                tint = WeijianTheme.AccentBlack,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    } else {
                        Spacer(Modifier.width(12.dp))
                    }
                    Text(
                        text = selectedNote?.title?.ifBlank { stringResource(R.string.untitled_note) }
                            ?: stringResource(R.string.link_pick_note),
                        style = AppType.Heading,
                        color = WeijianTheme.PrimaryText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Lucide.ChevronDown,
                            contentDescription = stringResource(R.string.cancel),
                            tint = WeijianTheme.SecondaryText,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                HorizontalDivider(color = WeijianTheme.Outline, thickness = 0.5.dp)

                val note = selectedNote
                if (note == null) {
                    // 第一步：搜笔记
                    SearchField(query = query, onQueryChange = { query = it })
                    // weight(1f, fill=false)：列表只占剩余空间，不能用 fillMaxHeight ——
                    // 那会把列表撑满 520dp，把下面的条目顶出对话框可点击区，点到的是遮罩
                    LazyColumn(modifier = Modifier.weight(1f, fill = false)) {
                        items(filtered, key = { it.id }) { n ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { selectedNote = n }
                                    .padding(horizontal = 20.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = n.title.ifBlank { stringResource(R.string.untitled_note) },
                                        style = AppType.Body,
                                        color = WeijianTheme.PrimaryText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    // 重名时补一行正文首行，让用户分得清是哪一篇
                                    if (n.title.trim().lowercase() in duplicatedTitles) {
                                        val hint = n.content
                                            .replace("\r\n", "\n").replace("\r", "\n")
                                            .split("\n").firstOrNull { it.isNotBlank() }
                                            ?.trim()
                                            ?.take(40)
                                        if (!hint.isNullOrBlank()) {
                                            Text(
                                                text = hint,
                                                style = AppType.Caption,
                                                color = WeijianTheme.TertiaryText,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                                Icon(
                                    imageVector = Lucide.ChevronRight,
                                    contentDescription = null,
                                    tint = WeijianTheme.TertiaryText,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            HorizontalDivider(color = WeijianTheme.Outline, thickness = 0.5.dp)
                        }
                    }
                } else {
                    // 第二步：选段落
                    val lines = remember(note) {
                        note.content.replace("\r\n", "\n").replace("\r", "\n").split("\n")
                    }
                    val paragraphs = remember(lines) {
                        lines.mapIndexedNotNull { i, raw ->
                            val t = raw.trim()
                            if (t.isEmpty()) null else i to t
                        }
                    }
                    if (paragraphs.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxWidth().height(160.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = stringResource(R.string.link_pick_no_block),
                                style = AppType.Body,
                                color = WeijianTheme.TertiaryText
                            )
                        }
                    } else {
                        LazyColumn(modifier = Modifier.weight(1f, fill = false)) {
                            items(paragraphs) { (lineIndex, text) ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            scope.launch {
                                                val blockId = onResolveBlockId(note.id, lineIndex, text)
                                                if (blockId != null) {
                                                    onInsert("[[${note.title}#^$blockId]]")
                                                    onDismiss()
                                                }
                                            }
                                        }
                                        .padding(horizontal = 20.dp, vertical = 11.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Text(
                                        text = text,
                                        style = AppType.Body,
                                        color = WeijianTheme.PrimaryText,
                                        maxLines = 3,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                HorizontalDivider(color = WeijianTheme.Outline, thickness = 0.5.dp)
                            }
                        }
                    }
                }
            }
        }
    }
}

/** 选择器里的搜索框 */
@Composable
private fun SearchField(query: String, onQueryChange: (String) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            color = WeijianTheme.SurfaceAlt,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.weight(1f)
        ) {
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                textStyle = AppType.Body.copy(color = WeijianTheme.PrimaryText),
                cursorBrush = SolidColor(WeijianTheme.PrimaryText),
                singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 9.dp),
                decorationBox = { inner ->
                    Box {
                        if (query.isBlank()) {
                            Text(
                                text = stringResource(R.string.link_pick_search),
                                style = AppType.Body,
                                color = WeijianTheme.TertiaryText
                            )
                        }
                        inner()
                    }
                }
            )
        }
    }
}
