package com.tourisain.weijian.presentation.settings

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.tourisain.weijian.R
import com.tourisain.weijian.data.repository.ImportPreview
import com.tourisain.weijian.presentation.common.PageHeader
import com.tourisain.weijian.presentation.icons.Lucide
import com.tourisain.weijian.presentation.notebook.WeijianTheme
import kotlinx.coroutines.launch

/**
 * 导入向导：选来源 → 预览 → 确认。
 *
 * 三步走的原因（参照 note-gen 的 `notion_import.rs` 三层防护）：
 * 导入是**唯一能一次改动大量用户数据**的操作，所以必须让用户先看到影响面。
 *
 * 关键决定：**默认合并，不覆盖**。已有的笔记一条不动，导入只新增。
 */
@Composable
fun ImportWizardScreen(navController: NavController) {
    val viewModel: ImportWizardViewModel = hiltViewModel()
    val scope = rememberCoroutineScope()

    var step by remember { mutableStateOf(ImportStep.Source) }
    var sourceUri by remember { mutableStateOf<Uri?>(null) }
    var isDirectory by remember { mutableStateOf(false) }
    var preview by remember { mutableStateOf<ImportPreview?>(null) }

    // 单个 .md 文件
    val fileLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        sourceUri = uri
        isDirectory = false
        scope.launch {
            viewModel.previewSingle(uri)
                .onSuccess {
                    preview = it
                    step = ImportStep.Preview
                }
                .onFailure { viewModel.reportError(it) }
        }
    }

    // Markdown 目录
    val dirLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocumentTree()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        sourceUri = uri
        isDirectory = true
        scope.launch {
            viewModel.previewDirectory(uri)
                .onSuccess {
                    preview = it
                    step = ImportStep.Preview
                }
                .onFailure { viewModel.reportError(it) }
        }
    }

    Scaffold(
        containerColor = WeijianTheme.Background,
        topBar = {}
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(WeijianTheme.Background)
                .padding(padding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            PageHeader(
                title = stringResource(R.string.import_wizard_title),
                onBack = { navController.popBackStack() }
            )

            when (step) {
                ImportStep.Source -> {
                    Text(
                        stringResource(R.string.import_wizard_source_desc),
                        style = MaterialTheme.typography.bodyMedium,
                        color = WeijianTheme.SecondaryText
                    )
                    SettingsGroup {
                        SettingItem(
                            icon = Lucide.FileText,
                            title = stringResource(R.string.import_wizard_pick_file),
                            onClick = { fileLauncher.launch(arrayOf("text/markdown", "text/plain", "*/*")) }
                        )
                        SettingsDivider()
                        SettingItem(
                            icon = Lucide.Folder,
                            title = stringResource(R.string.import_wizard_pick_folder),
                            onClick = { dirLauncher.launch(null) }
                        )
                    }
                }

                ImportStep.Preview -> {
                    val p = preview
                    if (p != null) {
                        ImportSummaryCard(preview = p)

                        if (p.noteCount == 0) {
                            Text(
                                stringResource(R.string.import_wizard_nothing),
                                style = MaterialTheme.typography.bodyMedium,
                                color = WeijianTheme.SecondaryText
                            )
                        } else {
                            ImportNoteList(preview = p)
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            TextButton(
                                onClick = {
                                    step = ImportStep.Source
                                    preview = null
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    stringResource(R.string.import_wizard_back),
                                    color = WeijianTheme.SecondaryText
                                )
                            }
                            TextButton(
                                onClick = {
                                    val uri = sourceUri ?: return@TextButton
                                    scope.launch {
                                        viewModel.import(uri, isDirectory)
                                            .onSuccess {
                                                navController.popBackStack()
                                            }
                                            .onFailure { e -> viewModel.reportError(e) }
                                    }
                                },
                                enabled = p.noteCount > 0,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    stringResource(R.string.import_wizard_confirm, p.noteCount),
                                    color = WeijianTheme.AccentBlack,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private enum class ImportStep { Source, Preview }

/** 预览卡片：篇数、标签数、跳过的文件数 */
@Composable
private fun ImportSummaryCard(preview: ImportPreview) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = WeijianTheme.White,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                stringResource(R.string.import_wizard_summary, preview.noteCount),
                style = MaterialTheme.typography.titleMedium,
                color = WeijianTheme.AccentBlack,
                fontWeight = FontWeight.Medium
            )
            Text(
                stringResource(R.string.import_wizard_tags, preview.allTags.size),
                style = MaterialTheme.typography.bodyMedium,
                color = WeijianTheme.SecondaryText
            )
            if (preview.skippedCount > 0) {
                Text(
                    stringResource(R.string.import_wizard_skipped, preview.skippedCount),
                    style = MaterialTheme.typography.bodySmall,
                    color = WeijianTheme.SecondaryText
                )
            }
            Text(
                stringResource(R.string.import_wizard_merge_notice),
                style = MaterialTheme.typography.bodySmall,
                color = WeijianTheme.SecondaryText
            )
        }
    }
}

/** 待导入笔记列表（最多显示前 50 条） */
@Composable
private fun ImportNoteList(preview: ImportPreview) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = WeijianTheme.White,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(vertical = 8.dp)) {
            preview.notes.take(50).forEach { note ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        note.title,
                        style = MaterialTheme.typography.bodyLarge,
                        color = WeijianTheme.PrimaryText,
                        modifier = Modifier.weight(1f),
                        maxLines = 1
                    )
                    if (note.tags.isNotEmpty()) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            note.tags.joinToString(" ") { "#$it" },
                            style = MaterialTheme.typography.bodySmall,
                            color = WeijianTheme.SecondaryText,
                            maxLines = 1
                        )
                    }
                }
            }
            if (preview.notes.size > 50) {
                Text(
                    stringResource(R.string.import_wizard_more, preview.notes.size - 50),
                    style = MaterialTheme.typography.bodySmall,
                    color = WeijianTheme.SecondaryText,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
        }
    }
}
