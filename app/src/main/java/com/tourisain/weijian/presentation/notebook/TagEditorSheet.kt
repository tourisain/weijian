package com.tourisain.weijian.presentation.notebook

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import com.tourisain.weijian.R
import com.tourisain.weijian.presentation.icons.Lucide
import com.tourisain.weijian.util.NoteTags

/**
 * 标签抽屉：给一篇笔记打标签 / 摘标签。
 *
 * 标签只存在 `NoteEntity.tags` 字段里，不写进正文 —— 正文保持干净的 Markdown。
 * 交互照「属性抽屉」的既有样式：底部抽屉 + 已选项 chips + 一个输入框。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TagEditorSheet(
    currentTags: List<String>,
    /** 库里已有的其它标签，用来做一键补全 */
    suggestions: List<String>,
    onSave: (List<String>) -> Unit,
    onDismiss: () -> Unit
) {
    var tags by remember { mutableStateOf(currentTags) }
    var input by remember { mutableStateOf("") }

    // 逗号是分隔符，所以一次输入可以写多个：work, urgent
    fun add(raw: String) {
        val added = raw.split(",").map { NoteTags.sanitize(it) }.filter { it.isNotBlank() }
        val fresh = added.filter { name -> tags.none { it.equals(name, ignoreCase = true) } }
        if (fresh.isEmpty()) return
        tags = tags + fresh
        input = ""
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = WeijianTheme.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                // 键盘弹出会盖住底部的「保存」按钮，内容要跟着上移
                .imePadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.tag_editor_title),
                    style = AppType.Heading,
                    color = WeijianTheme.AccentBlack,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Lucide.X,
                        contentDescription = stringResource(R.string.close),
                        tint = WeijianTheme.TertiaryText,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(Modifier.height(10.dp))
            // 输入时实时查重：已存在的标签直接说出来，别让用户以为加上了（AnkiDroid 同款做法）
            val pendingNames = input.split(",").map { NoteTags.sanitize(it) }.filter { it.isNotBlank() }
            val duplicates = pendingNames.filter { name -> tags.any { it.equals(name, ignoreCase = true) } }
            val isDuplicate = duplicates.isNotEmpty()
            // 一串里既有重复也有新的，照样能加（只加没加过的），别把整条输入都拦住
            val hasNew = pendingNames.any { name -> tags.none { it.equals(name, ignoreCase = true) } }
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                label = { Text(stringResource(R.string.tag_editor_hint)) },
                singleLine = true,
                isError = isDuplicate,
                supportingText = if (isDuplicate) {
                    { Text(stringResource(R.string.tag_editor_exists, duplicates.joinToString(", "))) }
                } else null,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { add(input) }),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = WeijianTheme.AccentBlack,
                    unfocusedBorderColor = WeijianTheme.Separator,
                    cursorColor = WeijianTheme.AccentBlack,
                    focusedLabelColor = WeijianTheme.AccentBlack
                ),
                trailingIcon = {
                    TextButton(
                        onClick = { add(input) },
                        enabled = hasNew
                    ) {
                        Text(stringResource(R.string.tag_editor_add), color = WeijianTheme.AccentBlack)
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )

            if (tags.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                Text(
                    text = stringResource(R.string.tag_editor_current),
                    style = AppType.Caption,
                    color = WeijianTheme.TertiaryText
                )
                Spacer(Modifier.height(6.dp))
                tags.forEach { tag ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = WeijianTheme.AccentSoft,
                            shape = RoundedCornerShape(999.dp)
                        ) {
                            Text(
                                text = "#$tag",
                                color = WeijianTheme.AccentBlack,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        IconButton(
                            onClick = { tags = tags.filterNot { it == tag } },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = Lucide.X,
                                contentDescription = stringResource(R.string.tag_editor_remove),
                                tint = WeijianTheme.TertiaryText,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }

            val rest = suggestions.filter { s -> tags.none { it.equals(s, ignoreCase = true) } }
            if (rest.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                Text(
                    text = stringResource(R.string.tag_editor_suggestions),
                    style = AppType.Caption,
                    color = WeijianTheme.TertiaryText
                )
                Spacer(Modifier.height(4.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(rest) { tag ->
                        Surface(
                            color = WeijianTheme.White,
                            shape = RoundedCornerShape(999.dp),
                            modifier = Modifier.clickable { add(tag) }
                        ) {
                            Text(
                                text = "#$tag",
                                color = WeijianTheme.PrimaryText,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            TextButton(
                onClick = {
                    onSave(tags)
                    onDismiss()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.tag_editor_save), color = WeijianTheme.AccentBlack)
            }
        }
    }
}
