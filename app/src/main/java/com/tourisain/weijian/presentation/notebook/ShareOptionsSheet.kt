package com.tourisain.weijian.presentation.notebook

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.tourisain.weijian.R
import com.tourisain.weijian.presentation.icons.Lucide

/**
 * 分享方式选择（底部弹层）。
 *
 * 编辑器「⋯」菜单里的分享、导出 Markdown 分散在两处，这里收成一个入口，
 * 顺带补上此前缺失的「分享为文本」。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShareOptionsSheet(
    onDismiss: () -> Unit,
    onShareImage: () -> Unit,
    onShareMarkdown: () -> Unit,
    onSharePlainText: () -> Unit,
    /** 导出成 .md 文件（从「⋯」菜单挪到这里） */
    onExportMarkdown: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = WeijianTheme.Surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.share_note),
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

            ShareOptionRow(
                icon = Lucide.FileText,
                label = stringResource(R.string.share_format_image),
                onClick = onShareImage
            )
            ShareOptionRow(
                icon = Lucide.Download,
                label = stringResource(R.string.share_format_markdown),
                onClick = onShareMarkdown
            )
            ShareOptionRow(
                icon = Lucide.Copy,
                label = stringResource(R.string.share_format_plain),
                onClick = onSharePlainText
            )
            // 导出 Markdown 文件：系统文件选择器保存，数据归用户所有（从「⋯」菜单挪过来）
            ShareOptionRow(
                icon = Lucide.Download,
                label = stringResource(R.string.note_export_markdown),
                onClick = onExportMarkdown
            )
        }
    }
}

/** 分享弹层里的一行 */
@Composable
private fun ShareOptionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            color = WeijianTheme.AccentSoft,
            shape = RoundedCornerShape(10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = WeijianTheme.AccentBlack,
                modifier = Modifier
                    .padding(8.dp)
                    .size(18.dp)
            )
        }
        Spacer(Modifier.width(12.dp))
        Text(text = label, style = AppType.Body, color = WeijianTheme.PrimaryText)
    }
}
