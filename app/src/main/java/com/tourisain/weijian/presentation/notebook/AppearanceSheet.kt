package com.tourisain.weijian.presentation.notebook

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.tourisain.weijian.R
import com.tourisain.weijian.util.Appearance

/**
 * 外观定制面板（借鉴 jotsy 的卡片风格 / 阅读页预设 / 主题色 / 封面位置）。
 *
 * 入口在「笔记本」页面底部 —— 卡片与详情页怎么长，是全局的事，放在这里一次说清。
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AppearanceSheet(
    cardStyle: String,
    detailPreset: String,
    coverSlot: String,
    themeColor: Int,
    onCardStyle: (String) -> Unit,
    onDetailPreset: (String) -> Unit,
    onCoverSlot: (String) -> Unit,
    onThemeColor: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = WeijianTheme.White) {
        Column(
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 28.dp)
        ) {
            Text(
                stringResource(R.string.appearance_title),
                style = MaterialTheme.typography.titleMedium,
                color = WeijianTheme.PrimaryText,
                modifier = Modifier.padding(16.dp)
            )

            SectionLabel(R.string.appearance_card_style)
            FlowRow(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Appearance.CARD_STYLES.forEach { style ->
                    FilterChip(
                        selected = style.id == cardStyle,
                        onClick = { onCardStyle(style.id) },
                        label = { Text(stringResource(styleLabel(style.id))) }
                    )
                }
            }

            SectionLabel(R.string.appearance_detail_preset)
            FlowRow(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Appearance.DETAIL_PRESETS.forEach { preset ->
                    FilterChip(
                        selected = preset.id == detailPreset,
                        onClick = { onDetailPreset(preset.id) },
                        label = { Text(stringResource(styleLabel(preset.id))) }
                    )
                }
            }

            SectionLabel(R.string.appearance_cover_position)
            FlowRow(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Appearance.COVER_SLOTS.forEach { slot ->
                    FilterChip(
                        selected = slot.name == coverSlot,
                        onClick = { onCoverSlot(slot.name) },
                        label = { Text(stringResource(coverSlotLabel(slot))) }
                    )
                }
            }

            SectionLabel(R.string.appearance_theme_color)
            // 48 个色块（12 色系 × 4 档）：按 8 列排，选中的那个描一圈
            Column(Modifier.padding(horizontal = 16.dp)) {
                (0 until Appearance.THEME_COUNT).chunked(8).forEach { row ->
                    Row(
                        Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        row.forEach { index ->
                            val argb = Appearance.themeArgb(index, WeijianTheme.isDark)
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(Color(argb))
                                    .border(
                                        width = if (index == themeColor) 2.dp else 0.dp,
                                        color = WeijianTheme.PrimaryText,
                                        shape = CircleShape
                                    )
                                    .clickable { onThemeColor(index) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionLabel(res: Int) {
    Spacer(Modifier.height(6.dp))
    Text(
        stringResource(res),
        style = AppType.Caption,
        color = WeijianTheme.TertiaryText,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
    )
}

/** 卡片风格与详情页预设共用的名字（jotsy 里两套有重叠） */
private fun styleLabel(id: String): Int = when (id) {
    "classic" -> R.string.style_classic
    "compact" -> R.string.style_compact
    "magazine" -> R.string.style_magazine
    "minimal" -> R.string.style_minimal
    "gallery" -> R.string.style_gallery
    "sticky" -> R.string.style_sticky
    "paper" -> R.string.style_paper
    "night" -> R.string.style_night
    "journal" -> R.string.style_journal
    "mood" -> R.string.style_mood
    "immersive" -> R.string.style_immersive
    else -> R.string.style_classic
}

private fun coverSlotLabel(slot: Appearance.CoverSlot): Int = when (slot) {
    Appearance.CoverSlot.DETAIL_TOP -> R.string.cover_detail_top
    Appearance.CoverSlot.LIST_THUMB -> R.string.cover_list_thumb
    Appearance.CoverSlot.BOTH -> R.string.cover_both
    Appearance.CoverSlot.NONE -> R.string.cover_none
}
