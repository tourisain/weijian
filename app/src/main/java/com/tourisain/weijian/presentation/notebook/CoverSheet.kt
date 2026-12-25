package com.tourisain.weijian.presentation.notebook

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.tourisain.weijian.R
import com.tourisain.weijian.presentation.icons.Lucide

/**
 * 封面选择面板（借鉴 jotsy 的「设为封面」）。
 *
 * 三件事：从相册选一张、用正文里已有的图片、或者撤掉封面。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CoverSheet(
    currentCover: String?,
    noteImages: List<String>,
    onPickFromGallery: () -> Unit,
    onPickImage: (String) -> Unit,
    onRemove: () -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = WeijianTheme.White) {
        Column(Modifier.fillMaxWidth().padding(bottom = 24.dp)) {
            Text(
                stringResource(R.string.note_cover),
                style = MaterialTheme.typography.titleMedium,
                color = WeijianTheme.PrimaryText,
                modifier = Modifier.padding(16.dp)
            )
            TextButton(onClick = onPickFromGallery, modifier = Modifier.padding(horizontal = 16.dp)) {
                Icon(Lucide.Image, null, tint = WeijianTheme.PrimaryText)
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.cover_from_gallery), color = WeijianTheme.PrimaryText)
            }
            if (noteImages.isNotEmpty()) {
                HorizontalDivider(color = WeijianTheme.Separator, thickness = 0.5.dp)
                Text(
                    stringResource(R.string.cover_from_note),
                    style = AppType.Caption,
                    color = WeijianTheme.TertiaryText,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(noteImages) { uri ->
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(WeijianTheme.Background)
                                .clickable {
                                    onPickImage(uri)
                                    onDismiss()
                                }
                        ) {
                            AsyncImage(
                                model = uri,
                                contentDescription = stringResource(R.string.note_cover),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxWidth().height(72.dp)
                            )
                            if (uri == currentCover) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(72.dp)
                                        .background(WeijianTheme.AccentSoft.copy(alpha = 0.6f))
                                )
                            }
                        }
                    }
                }
            }
            if (currentCover != null) {
                HorizontalDivider(color = WeijianTheme.Separator, thickness = 0.5.dp)
                TextButton(onClick = onRemove, modifier = Modifier.padding(horizontal = 16.dp)) {
                    Icon(Lucide.Trash2, null, tint = WeijianTheme.Destructive)
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.cover_remove), color = WeijianTheme.Destructive)
                }
            }
        }
    }
}
