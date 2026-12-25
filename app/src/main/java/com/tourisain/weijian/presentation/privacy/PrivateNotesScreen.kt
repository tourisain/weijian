package com.tourisain.weijian.presentation.privacy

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
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.tourisain.weijian.R
import com.tourisain.weijian.data.database.entity.NoteEntity
import com.tourisain.weijian.presentation.common.PageHeader
import com.tourisain.weijian.presentation.common.popBackStackStable
import com.tourisain.weijian.presentation.common.popBackToHome
import com.tourisain.weijian.presentation.icons.Lucide
import com.tourisain.weijian.presentation.notebook.AppType
import com.tourisain.weijian.presentation.notebook.NotebookViewModel
import com.tourisain.weijian.presentation.notebook.WeijianTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * 隐私笔记页：列出全部隐私笔记（is_locked = 1）。
 * 点击笔记跳回 notebook_view?openNote=xxx，由 NotebookView 既有密码闸门校验后打开。
 */
@Composable
fun PrivateNotesScreen(navController: NavController) {
    val viewModel: NotebookViewModel = hiltViewModel()
    val lockedNotes by viewModel.lockedNotes.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) { viewModel.loadLockedNotes() }

    Scaffold(
        containerColor = WeijianTheme.Background,
        topBar = {}
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(WeijianTheme.Background)
                .padding(padding)
                .padding(16.dp)
        ) {
            PageHeader(
                title = stringResource(R.string.private_notes),
                onBack = { navController.popBackToHome() }
            )
            Spacer(modifier = Modifier.height(12.dp))
            if (lockedNotes.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.private_notes_empty),
                        style = AppType.Body,
                        color = WeijianTheme.TertiaryText
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(lockedNotes, key = { it.id }) { note ->
                        PrivateNoteRow(
                            note = note,
                            onClick = {
                                navController.navigate("notebook_view?openNote=${note.id}")
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PrivateNoteRow(note: NoteEntity, onClick: () -> Unit) {
    Surface(
        color = WeijianTheme.White,
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 锁图标（隐私标识）
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .background(WeijianTheme.Background, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Lucide.Lock,
                    contentDescription = stringResource(R.string.private_notes),
                    tint = WeijianTheme.SecondaryText,
                    modifier = Modifier.size(16.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = note.title.ifBlank { stringResource(R.string.untitled_note) },
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Medium,
                    fontSize = 16.sp,
                    color = WeijianTheme.AccentBlack,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val preview = note.content.trim().lines().firstOrNull()?.take(50).orEmpty()
                if (preview.isNotBlank()) {
                    Text(
                        text = preview,
                        fontSize = 12.sp,
                        color = WeijianTheme.TertiaryText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                val time = SimpleDateFormat("yyyy.MM.dd HH:mm", Locale.getDefault()).format(Date(note.updatedAt))
                Text(
                    text = time,
                    fontFamily = FontFamily.Serif,
                    fontStyle = FontStyle.Italic,
                    fontSize = 11.sp,
                    color = WeijianTheme.TertiaryText
                )
            }
        }
    }
}
