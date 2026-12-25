package com.tourisain.weijian.presentation.notebook

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tourisain.weijian.R
import com.tourisain.weijian.data.database.entity.NoteEntity
import com.tourisain.weijian.presentation.icons.Lucide
import com.tourisain.weijian.util.MarkdownLineParser
import com.tourisain.weijian.util.NoteOutline
import com.tourisain.weijian.util.NoteReview
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * 回顾面板：今天 / 近 7 天 / 近 30 天写了多少、下面是最新的记录。
 *
 * 目的很单一：让旧记录重新产生价值（flomo 的「每日回顾」、Day One 的时间视图
 * 都是这个思路）。不做复杂的图表，先把「我最近写了什么」摆出来。
 */
@Composable
internal fun ReviewPanel(
    notes: List<NoteEntity>,
    onOpenNote: (NoteEntity) -> Unit
) {
    val now = System.currentTimeMillis()
    // 摘要要走 CommonMark 解析（比正则慢），整段记住，别在每次重组时重算
    val summary = remember(notes) {
        NoteReview.summarize(
            updatedAt = notes.map { it.updatedAt },
            // 字数必须用逐字统计：plainText 是列表页的 120 字摘要，拿它当字数会把长笔记全截成 120 字
            words = notes.map { NoteOutline.wordCount(it.content) },
            now = now
        )
    }
    // 连续记录天数（按最后修改时间打卡 —— 和上面三张卡片的口径一致：当天动过笔就算）
    val streak = remember(notes) { NoteReview.streak(notes.map { it.updatedAt }, now) }
    // 那年今日：往年同月同日的笔记（按创建时间，新的在前）
    val onThisDay = remember(notes) {
        val hits = NoteReview.onThisDay(notes.map { it.createdAt }, now).toSet()
        notes.filter { it.createdAt in hits }.sortedByDescending { it.createdAt }
    }
    // 正文体量：段落 / 图片 / 预计阅读时长
    val detail = remember(notes) {
        val paragraphs = notes.sumOf { NoteReview.paragraphCount(it.content) }
        val images = notes.sumOf { NoteReview.imageCount(it.content) }
        Triple(paragraphs, images, NoteReview.readingMinutes(summary.totalWords))
    }
    val recent = notes.sortedByDescending { it.updatedAt }.take(30)

    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(
            start = 16.dp, end = 16.dp, bottom = 24.dp
        ),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ReviewStat(
                    value = summary.todayCount.toString(),
                    label = stringResource(R.string.review_today),
                    modifier = Modifier.weight(1f)
                )
                ReviewStat(
                    value = summary.weekCount.toString(),
                    label = stringResource(R.string.review_week),
                    modifier = Modifier.weight(1f)
                )
                ReviewStat(
                    value = summary.monthCount.toString(),
                    label = stringResource(R.string.review_month),
                    modifier = Modifier.weight(1f)
                )
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ReviewStat(
                    value = stringResource(R.string.review_streak_value, streak),
                    label = stringResource(R.string.review_streak_label),
                    modifier = Modifier.weight(1f)
                )
                ReviewStat(
                    value = stringResource(R.string.review_reading_value, detail.third),
                    label = stringResource(R.string.review_reading_label),
                    modifier = Modifier.weight(1f)
                )
            }
        }
        item {
            Surface(
                color = WeijianTheme.AccentSoft,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                    Text(
                        text = stringResource(
                            R.string.review_words,
                            summary.todayWords,
                            summary.totalWords
                        ),
                        style = AppType.Caption,
                        color = WeijianTheme.SecondaryText
                    )
                    Text(
                        text = stringResource(R.string.review_detail, detail.first, detail.second),
                        style = AppType.Caption,
                        color = WeijianTheme.TertiaryText
                    )
                }
            }
        }
        if (onThisDay.isNotEmpty()) {
            item {
                Text(
                    text = stringResource(R.string.review_on_this_day),
                    style = AppType.Caption,
                    color = WeijianTheme.TertiaryText,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
            items(onThisDay.take(5), key = { it.id }) { note ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenNote(note) }
                        .padding(vertical = 6.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Lucide.CalendarClock,
                        contentDescription = null,
                        tint = WeijianTheme.TertiaryText,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = note.title.ifBlank { stringResource(R.string.untitled_note) },
                            style = AppType.Body.copy(fontWeight = FontWeight.Medium),
                            color = WeijianTheme.PrimaryText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val snippet = remember(note.content) { MarkdownLineParser.plainText(note.content) }
                        if (snippet.isNotEmpty()) {
                            Text(
                                text = snippet,
                                style = AppType.Caption,
                                color = WeijianTheme.TertiaryText,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                fontSize = 11.sp
                            )
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = formatReviewYear(note.createdAt),
                        style = AppType.Caption,
                        color = WeijianTheme.TertiaryText
                    )
                }
            }
        }
        if (recent.isEmpty()) {
            item {
                Text(
                    text = stringResource(R.string.review_empty),
                    style = AppType.Body,
                    color = WeijianTheme.TertiaryText,
                    modifier = Modifier.padding(top = 20.dp)
                )
            }
        } else {
            item {
                Text(
                    text = stringResource(R.string.review_recent),
                    style = AppType.Caption,
                    color = WeijianTheme.TertiaryText,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
            items(recent, key = { it.id }) { note ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenNote(note) }
                        .padding(vertical = 6.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Lucide.StickyNote,
                        contentDescription = null,
                        tint = WeijianTheme.TertiaryText,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = note.title.ifBlank { stringResource(R.string.untitled_note) },
                            style = AppType.Body.copy(fontWeight = FontWeight.Medium),
                            color = WeijianTheme.PrimaryText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val snippet = remember(note.content) { MarkdownLineParser.plainText(note.content) }
                        if (snippet.isNotEmpty()) {
                            Text(
                                text = snippet,
                                style = AppType.Caption,
                                color = WeijianTheme.TertiaryText,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                fontSize = 11.sp
                            )
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = formatReviewTime(note.updatedAt),
                        style = AppType.Caption,
                        color = WeijianTheme.TertiaryText
                    )
                }
            }
        }
    }
}

/** 回顾列表里的时间：月-日 时:分 */
private fun formatReviewTime(millis: Long): String =
    SimpleDateFormat("MM-dd HH:mm", Locale.getDefault()).format(Date(millis))

/** 「那年今日」条目右侧的年份 */
private fun formatReviewYear(millis: Long): String =
    SimpleDateFormat("yyyy", Locale.getDefault()).format(Date(millis))

/** 回顾里的一个统计块 */
@Composable
private fun ReviewStat(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        color = WeijianTheme.Surface,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = AppType.Heading,
                color = WeijianTheme.AccentBlack,
                fontSize = 22.sp
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = label,
                style = AppType.Caption,
                color = WeijianTheme.TertiaryText
            )
        }
    }
}
