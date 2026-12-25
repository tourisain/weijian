package com.tourisain.weijian.presentation.notebook

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tourisain.weijian.R
import com.tourisain.weijian.presentation.icons.Lucide
import com.tourisain.weijian.presentation.icons.AppBrushIcons

@Composable
fun TemplatePickerDialog(
    onDismiss: () -> Unit,
    onSelect: (NoteTemplates.Template) -> Unit,
    onHandwriting: () -> Unit,
    onImage: () -> Unit = {},
    onVoice: () -> Unit = {}
) {
    // 模板目录跟着界面语言走：英文/法文界面下不该是一排中文卡片
    val language = LocalConfiguration.current.locales[0]?.language
    val templates = remember(language) { NoteTemplates.forLanguage(language) }
    val categories = remember(templates) { NoteTemplates.categoriesOf(templates) }
    var selectedCategory by remember { mutableStateOf<String?>(null) }
    // 搜索：模板名 / 描述 / 分类都能搜（14 个模板仍不算多，但「找日记」比翻分类快）
    var query by remember { mutableStateOf("") }

    val displayedTemplates = remember(templates, selectedCategory, query) {
        val q = query.trim().lowercase()
        val base = if (selectedCategory != null) {
            templates.filter { it.category == selectedCategory }
        } else {
            templates
        }
        if (q.isEmpty()) {
            base
        } else {
            base.filter {
                it.name.lowercase().contains(q) ||
                    it.description.lowercase().contains(q) ||
                    it.category.lowercase().contains(q)
            }
        }
    }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
        color = WeijianTheme.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp, bottom = 24.dp)
        ) {
            // Drag handle
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .width(36.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(WeijianTheme.Separator)
            )

            Spacer(Modifier.height(12.dp))

            // Title row：标题 + 关闭
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.choose_template),
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Medium,
                    fontSize = 18.sp,
                    color = WeijianTheme.AccentBlack,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
                    Icon(AppBrushIcons.CloseBrush, stringResource(R.string.close), modifier = Modifier.size(20.dp))
                }
            }

            Spacer(Modifier.height(14.dp))

            // 新建类型行：空白 / 手写 / 图片 / 语音
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                NewTypeButton(
                    icon = AppBrushIcons.PenText,
                    label = stringResource(R.string.quick_capture_text),
                    onClick = { onSelect(templates.first()) },
                    modifier = Modifier.weight(1f)
                )
                NewTypeButton(
                    icon = AppBrushIcons.PenBrush,
                    label = stringResource(R.string.quick_capture_handwriting),
                    onClick = onHandwriting,
                    modifier = Modifier.weight(1f)
                )
                NewTypeButton(
                    icon = AppBrushIcons.ImageFrame,
                    label = stringResource(R.string.quick_capture_image),
                    onClick = onImage,
                    modifier = Modifier.weight(1f)
                )
                NewTypeButton(
                    icon = AppBrushIcons.VoiceWave,
                    label = stringResource(R.string.quick_capture_voice),
                    onClick = onVoice,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(12.dp))
            HorizontalDivider(color = WeijianTheme.Separator, thickness = 0.5.dp)
            Spacer(Modifier.height(12.dp))

            // 搜索框：按名字 / 描述 / 分类找模板
            TemplateSearchField(query = query, onQueryChange = { query = it })

            // Category tabs
            if (categories.size > 1) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // All category
                    CategoryTab(
                        text = stringResource(R.string.all),
                        selected = selectedCategory == null,
                        onClick = { selectedCategory = null }
                    )
                    categories.forEach { cat ->
                        CategoryTab(
                            text = cat,
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat }
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
            }

            // Template grid：固定 2 列等宽
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                displayedTemplates.chunked(2).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowItems.forEach { template ->
                            TemplateCard(
                                template = template,
                                onClick = { onSelect(template) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (rowItems.size == 1) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                }
                Spacer(Modifier.height(6.dp))
            }
        }
    }
}

@Composable
private fun TemplateSearchField(query: String, onQueryChange: (String) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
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
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                decorationBox = { inner ->
                    Box {
                        if (query.isEmpty()) {
                            Text(
                                text = stringResource(R.string.template_search_hint),
                                style = AppType.Body,
                                color = WeijianTheme.TertiaryText
                            )
                        }
                        inner()
                    }
                }
            )
        }
        if (query.isNotEmpty()) {
            IconButton(onClick = { onQueryChange("") }, modifier = Modifier.size(36.dp)) {
                Icon(
                    imageVector = Lucide.X,
                    contentDescription = stringResource(R.string.clear),
                    tint = WeijianTheme.TertiaryText,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun NewTypeButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.clickable { onClick() },
        shape = RoundedCornerShape(14.dp),
        color = WeijianTheme.TrackSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                icon,
                contentDescription = null,
                // 手写/图片/语音与文字统一为藏青，与「文字」入口配色一致
                tint = WeijianTheme.AccentBlack,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = WeijianTheme.PrimaryText
            )
        }
    }
}

@Composable
private fun CategoryTab(
    text: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        color = if (selected) WeijianTheme.AccentBlack else WeijianTheme.TrackSurface,
        shape = RoundedCornerShape(999.dp),
        modifier = Modifier.clickable { onClick() }
    ) {
        Text(
            text = text,
            color = if (selected) WeijianTheme.White else WeijianTheme.PrimaryText,
            fontSize = 13.sp,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
        )
    }
}

@Composable
private fun TemplateCard(
    template: NoteTemplates.Template,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.clickable { onClick() },
        shape = RoundedCornerShape(18.dp),
        color = WeijianTheme.Background,
        tonalElevation = 0.dp
    ) {
        Column(
            modifier = Modifier.padding(14.dp)
        ) {
            // Icon
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(WeijianTheme.TrackSurface),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    templateIcon(template.icon),
                    contentDescription = null,
                    tint = WeijianTheme.PrimaryText,
                    modifier = Modifier.size(18.dp)
                )
            }

            Spacer(Modifier.height(8.dp))

            // Name
            Text(
                text = template.name,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                color = WeijianTheme.PrimaryText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            // Description
            if (template.description.isNotBlank()) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = template.description,
                    fontSize = 11.sp,
                    color = WeijianTheme.TertiaryText,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 15.sp
                )
            }
        }
    }
}

/** 模板 icon 字段 → Lucide 图标（缺失图标用近似） */
private fun templateIcon(icon: String): ImageVector {
    return when (icon) {
        "file" -> Lucide.FileText
        "users" -> Lucide.Users
        "check" -> Lucide.Check
        "calendar" -> Lucide.Calendar
        "book" -> Lucide.Book
        "kanban" -> Lucide.Kanban
        "pen" -> Lucide.PenLine
        "school" -> Lucide.School
        "map" -> Lucide.Map
        "utensils" -> Lucide.Utensils
        "target" -> Lucide.Target
        "star" -> Lucide.Star
        "refresh" -> Lucide.RefreshCw
        "chart" -> Lucide.ChartBar
        "heart" -> Lucide.Favorite
        "currency" -> Lucide.PiggyBank
        "dumbbell" -> Lucide.Dumbbell
        "film" -> Lucide.Film
        else -> Lucide.FileText
    }
}
