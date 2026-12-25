package com.tourisain.weijian.presentation.notebook

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tourisain.weijian.R
import com.tourisain.weijian.data.database.entity.NoteEntity
import com.tourisain.weijian.presentation.icons.AppBrushIcons
import com.tourisain.weijian.util.SearchQuery
import com.tourisain.weijian.util.ShortcutMap
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** 全局搜索 / 命令面板：输入框既能搜笔记也能跑命令（空输入时列出常用命令）。 */
@Composable
fun SearchScreen(
    query: String,
    results: List<Pair<NoteEntity, String>>,
    onQueryChange: (String) -> Unit,
    onBack: () -> Unit,
    onOpenNote: (NoteEntity) -> Unit,
    commands: List<AppCommand> = emptyList(),
    onRunCommand: (AppCommand) -> Unit = {},
    /** 已生效的过滤条件（`#标签` / `^块`），用于界面提示 */
    parsed: SearchQuery.Parsed = SearchQuery.Parsed("", emptyList(), emptyList())
) {
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) { focusRequester.requestFocus() }

    // 命令只按普通关键词匹配：`#标签` 是过滤条件，不该把命令也筛一遍
    // 有输入时按相关度排序（标题前缀最前）；空输入时保持原有顺序（常用命令列表）
    val matchedCommands = remember(parsed.text, commands) {
        if (parsed.text.isBlank()) {
            commands
        } else {
            commands
                .map { it to it.score(parsed.text) }
                .filter { it.second > 0 }
                .sortedByDescending { it.second }
                .map { it.first }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WeijianTheme.Background)
    ) {
        // 顶栏：返回 + 搜索输入框（前置搜索图标）+ 清除按钮
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(WeijianTheme.Background)
                .padding(horizontal = 4.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    AppBrushIcons.ArrowBackBrush,
                    contentDescription = stringResource(R.string.back),
                    tint = WeijianTheme.AccentBlack
                )
            }
            Surface(
                color = WeijianTheme.White,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(AppBrushIcons.SearchBrush, null, modifier = Modifier.size(18.dp))
                    BasicTextField(
                        value = query,
                        onValueChange = onQueryChange,
                        textStyle = MaterialTheme.typography.bodyMedium.copy(color = WeijianTheme.PrimaryText),
                        cursorBrush = SolidColor(WeijianTheme.PrimaryText),
                        modifier = Modifier
                            .weight(1f)
                            .padding(vertical = 10.dp)
                            .focusRequester(focusRequester),
                        singleLine = true,
                        decorationBox = { inner ->
                            Box {
                                if (query.isBlank()) {
                                    Text(
                                        stringResource(R.string.search_all_pages),
                                        color = WeijianTheme.TertiaryText,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                                inner()
                            }
                        }
                    )
                    if (query.isNotBlank()) {
                        IconButton(onClick = { onQueryChange("") }) {
                            Icon(
                                AppBrushIcons.CloseBrush,
                                contentDescription = stringResource(R.string.clear),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.width(4.dp))
        }
        HorizontalDivider(color = WeijianTheme.Outline, thickness = 0.5.dp)

        // 结果区：命令（永远在前面）+ 笔记结果
        if (query.isBlank() && matchedCommands.isEmpty()) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    stringResource(R.string.search_all_pages_hint),
                    color = WeijianTheme.TertiaryText,
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    stringResource(R.string.search_syntax_hint),
                    color = WeijianTheme.Outline,
                    style = MaterialTheme.typography.labelMedium
                )
            }
        } else if (results.isEmpty() && matchedCommands.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(stringResource(R.string.no_matching_pages), color = WeijianTheme.TertiaryText, style = MaterialTheme.typography.bodyMedium)
            }
        } else {
            Column(Modifier.fillMaxSize()) {
                // 已生效的过滤条件：让用户知道 `#标签` / `^块` 真的在起作用
                if (parsed.tags.isNotEmpty() || parsed.blockIds.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        parsed.tags.forEach { tag ->
                            FilterChip("#$tag")
                        }
                        parsed.blockIds.forEach { block ->
                            FilterChip("^$block")
                        }
                    }
                }
                LazyColumn(Modifier.fillMaxSize()) {
                    if (matchedCommands.isNotEmpty()) {
                        item {
                            Text(
                                stringResource(R.string.command_section),
                                style = MaterialTheme.typography.labelMedium,
                                color = WeijianTheme.SecondaryText,
                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                            )
                        }
                        items(matchedCommands, key = { "cmd-${it.id}" }) { cmd ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onRunCommand(cmd) }
                                    .padding(horizontal = 20.dp, vertical = 11.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = cmd.icon,
                                    contentDescription = null,
                                    tint = WeijianTheme.AccentBlack,
                                    modifier = Modifier.size(17.dp)
                                )
                                Spacer(Modifier.width(12.dp))
                                Text(
                                    text = cmd.title,
                                    fontSize = 14.5.sp,
                                    color = WeijianTheme.PrimaryText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                // 右侧显示当前快捷键（外接键盘用户能直接看到怎么触发）
                                cmd.shortcut?.let { action ->
                                    val label = ShortcutMap.label(action, mac = false)
                                    if (label.isNotEmpty()) {
                                        Text(
                                            text = label,
                                            fontSize = 11.sp,
                                            color = WeijianTheme.TertiaryText,
                                            modifier = Modifier.padding(start = 12.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                    if (results.isNotEmpty()) {
                        item {
                            Text(
                                stringResource(R.string.search_result_count, results.size),
                                style = MaterialTheme.typography.labelMedium,
                                color = WeijianTheme.SecondaryText,
                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                            )
                        }
                    }
                    items(results, key = { it.first.id }) { (note, nbName) ->
                        val hasAttachments = !note.attachments.isNullOrBlank()
                        val dotColor = when {
                            note.type == "voice" -> WeijianTheme.AccentBlack       // 语音
                            hasAttachments -> WeijianTheme.AccentBlack.copy(alpha = 0.55f)               // 图片/含附件
                            note.type == "handwriting" -> WeijianTheme.AccentBlack.copy(alpha = 0.55f)   // 手写
                            else -> WeijianTheme.AccentBlack                   // 文字 → Navy
                        }
                        val updatedText = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
                            .format(Date(note.updatedAt))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenNote(note) }
                                .padding(horizontal = 20.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(dotColor)
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    text = highlightMatches(note.title.ifBlank { stringResource(R.string.untitled_note) }, parsed.text),
                                    fontFamily = FontFamily.Serif,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 14.5.sp,
                                    color = WeijianTheme.SecondaryText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = buildSnippet(note.content, parsed.text),
                                    fontSize = 12.sp,
                                    color = WeijianTheme.TertiaryText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(5.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    if (nbName.isNotBlank()) {
                                        Surface(
                                            color = WeijianTheme.AccentSoft,
                                            shape = RoundedCornerShape(999.dp)
                                        ) {
                                            Text(
                                                nbName,
                                                color = WeijianTheme.AccentBlack,
                                                fontSize = 11.sp,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                            )
                                        }
                                    }
                                    Text(updatedText, fontSize = 11.sp, color = WeijianTheme.TertiaryText)
                                }
                            }
                        }
                        HorizontalDivider(
                            color = WeijianTheme.Outline,
                            thickness = 0.5.dp,
                            modifier = Modifier.padding(start = 40.dp, end = 20.dp)
                        )
                    }
                }
            }
        }
    }
}

/** 生效中的过滤条件小标签（`#标签` / `^块`） */
@Composable
private fun FilterChip(label: String) {
    Surface(
        color = WeijianTheme.AccentSoft,
        shape = RoundedCornerShape(999.dp)
    ) {
        Text(
            text = label,
            color = WeijianTheme.AccentBlack,
            fontSize = 11.sp,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
        )
    }
}

/** 把关键词在文本中的所有命中处标成高亮底色。 */
private fun highlightMatches(text: String, query: String): AnnotatedString = buildAnnotatedString {
    if (query.isBlank()) {
        append(text)
        return@buildAnnotatedString
    }
    var index = 0
    while (index < text.length) {
        val hit = text.indexOf(query, index, ignoreCase = true)
        if (hit < 0) {
            append(text.substring(index))
            break
        }
        append(text.substring(index, hit))
        withStyle(SpanStyle(background = WeijianTheme.Highlight, color = WeijianTheme.PrimaryText)) {
            append(text.substring(hit, hit + query.length))
        }
        index = hit + query.length
    }
}

/** 搜索结果摘要：截取首个命中位置附近的一段正文，并把关键词高亮。 */
private fun buildSnippet(content: String, query: String): AnnotatedString {
    val flat = content.replace("\n", " ").replace("\r", " ").trim()
    if (query.isBlank()) return highlightMatches(flat.take(120), query)
    val hit = flat.indexOf(query, ignoreCase = true)
    if (hit < 0) return highlightMatches(flat.take(120), query)
    var start = (hit - 24).coerceAtLeast(0)
    // 起点对齐到词边界，避免摘要从半个词开始
    if (start > 0) {
        val space = flat.indexOf(' ', start)
        if (space in 0 until hit) start = space + 1
    }
    val window = flat.substring(start, (start + 120).coerceAtMost(flat.length))
    return highlightMatches(window, query)
}
