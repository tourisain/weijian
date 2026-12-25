package com.tourisain.weijian.presentation.notebook

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tourisain.weijian.R

/**
 * PDF 导出参数的一组选项（纸型 / 内容密度）。
 *
 * 用文字而不是图标：选项本身是名词（「A4」「紧凑」），文字比图形更直白。
 */
@Composable
internal fun <T> PdfOptionChips(
    label: String,
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit
) {
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Text(
            text = label,
            style = AppType.Caption,
            color = WeijianTheme.TertiaryText
        )
        Row(
            modifier = Modifier.padding(top = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            options.forEach { (value, name) ->
                val isSelected = value == selected
                Text(
                    text = stringResource(pdfOptionLabel(name)),
                    fontSize = 12.sp,
                    fontWeight = if (isSelected) FontWeight.Medium else FontWeight.Normal,
                    color = if (isSelected) WeijianTheme.AccentBlack else WeijianTheme.SecondaryText,
                    modifier = Modifier
                        .background(
                            if (isSelected) WeijianTheme.AccentSoft else WeijianTheme.Background,
                            RoundedCornerShape(8.dp)
                        )
                        .clickable { onSelect(value) }
                        .padding(horizontal = 8.dp, vertical = 5.dp)
                )
            }
        }
    }
}

/** 纸型与密度的显示名 */
private fun pdfOptionLabel(name: String): Int = when (name) {
    "A4" -> R.string.pdf_paper_a4
    "LETTER" -> R.string.pdf_paper_letter
    "COMPACT" -> R.string.pdf_density_compact
    "COMFORTABLE" -> R.string.pdf_density_comfortable
    else -> R.string.pdf_density_normal
}
