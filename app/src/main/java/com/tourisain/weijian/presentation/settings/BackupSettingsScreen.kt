package com.tourisain.weijian.presentation.settings

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.tourisain.weijian.R
import com.tourisain.weijian.data.di.UserPreferencesEntryPoint
import com.tourisain.weijian.data.repository.LocalBackupFile
import com.tourisain.weijian.presentation.common.AppleAlertDialog
import com.tourisain.weijian.presentation.common.PageHeader
import com.tourisain.weijian.presentation.common.findActivity
import com.tourisain.weijian.presentation.common.popBackStackStable
import com.tourisain.weijian.presentation.icons.Lucide
import com.tourisain.weijian.presentation.navigation.Screen
import com.tourisain.weijian.presentation.notebook.AppType
import com.tourisain.weijian.presentation.notebook.WeijianTheme
import com.tourisain.weijian.util.BackupPolicy
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** 备份设置页：手动/自动备份、备份文件管理（列表·恢复·删除·导出·导入）、目录化导出。 */
@Composable
fun BackupSettingsScreen(navController: NavController) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val entry = remember {
        // ContextWrapper/宿主包裹场景下软转型，找不到 Activity 时安全降级
        context.findActivity()?.let {
            EntryPointAccessors.fromActivity(it, UserPreferencesEntryPoint::class.java)
        }
    }
    if (entry == null) return
    val preferences = entry.userPreferences()
    val backupRepository = entry.backupRepository()
    val directoryExportRepository = entry.directoryExportRepository()
    val userRepository = entry.userRepository()

    var localBackups by remember { mutableStateOf<List<LocalBackupFile>>(emptyList()) }
    // 恢复前自动留的安全备份份数：让「数据不丢」这个承诺看得见
    var safetyBackupCount by remember { mutableStateOf(0) }
    // 上次备份时间：比「有几份备份」更能唤起行动（应用宝评论里最痛的是「丢了」）
    var lastBackupAt by remember { mutableStateOf(0L) }
    var pendingImportUri by remember { mutableStateOf<Uri?>(null) }
    var pendingDeleteName by remember { mutableStateOf<String?>(null) }

    fun refreshBackups() {
        scope.launch {
            backupRepository.listLocalBackups().onSuccess { localBackups = it }
            backupRepository.listSafetyBackups().onSuccess { safetyBackupCount = it.size }
            lastBackupAt = preferences.getLastAutoBackupTime()
        }
    }

    /** 恢复本地备份：用当前隐私密码解密（本地备份就是用它加密的） */
    fun restoreLocal(fileName: String) {
        scope.launch {
            val password = preferences.privacyPassword.first()
            backupRepository.restoreLocalBackup(fileName, password)
                .onSuccess { outcome ->
                    Toast.makeText(
                        context,
                        context.getString(R.string.backup_restore_ok, outcome.safetyBackupName),
                        Toast.LENGTH_LONG
                    ).show()
                    refreshBackups()
                }
                .onFailure { e ->
                    Toast.makeText(
                        context,
                        context.getString(R.string.backup_restore_failed, e.message ?: ""),
                        Toast.LENGTH_LONG
                    ).show()
                }
        }
    }

    /** 从外部文件恢复：密码由用户在对话框里输入（导出时用的密码） */
    fun restoreFromFile(uri: Uri, password: String) {
        scope.launch {
            backupRepository.restoreBackup(uri, password.ifBlank { null })
                .onSuccess { outcome ->
                    Toast.makeText(
                        context,
                        context.getString(R.string.backup_restore_ok, outcome.safetyBackupName),
                        Toast.LENGTH_LONG
                    ).show()
                    refreshBackups()
                }
                .onFailure { e ->
                    Toast.makeText(
                        context,
                        context.getString(R.string.backup_restore_failed, e.message ?: ""),
                        Toast.LENGTH_LONG
                    ).show()
                }
        }
    }

    // 导出备份文件：写到用户选的位置（换设备/云盘都能带走）
    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/octet-stream")
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val password = preferences.privacyPassword.first()
            if (!BackupPolicy.canExportEncryptedBackup(password)) {
                Toast.makeText(
                    context,
                    context.getString(R.string.backup_export_need_password),
                    Toast.LENGTH_LONG
                ).show()
                return@launch
            }
            val bytes = backupRepository.createBackup(password)
            val ok = runCatching {
                context.contentResolver.openOutputStream(uri)?.use { it.write(bytes) } ?: error("open failed")
            }.isSuccess
            Toast.makeText(
                context,
                context.getString(if (ok) R.string.backup_export_ok else R.string.backup_export_failed),
                Toast.LENGTH_LONG
            ).show()
        }
    }

    // 导入备份文件：先选文件，再问密码
    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        pendingImportUri = uri
    }

    // 目录化导出：先让用户选一个目录，再把笔记铺成「目录即笔记本」的 .md 文件树
    val exportTreeLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocumentTree()
    ) { treeUri ->
        if (treeUri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val userId = userRepository.currentUserId.first()
            directoryExportRepository.exportToTree(treeUri, userId)
                .onSuccess { count ->
                    Toast.makeText(
                        context,
                        context.getString(R.string.export_directory_done, count),
                        Toast.LENGTH_LONG
                    ).show()
                }
                .onFailure { e ->
                    Toast.makeText(
                        context,
                        context.getString(R.string.export_directory_failed) + ": " + (e.message ?: ""),
                        Toast.LENGTH_LONG
                    ).show()
                }
        }
    }

    val currentDays by preferences.autoBackupFrequencyDays.collectAsStateWithLifecycle(initialValue = 0)

    // 频次选项：(天数, 文案)
    val options = listOf(
        0 to stringResource(R.string.backup_freq_off),
        1 to stringResource(R.string.backup_freq_daily),
        3 to stringResource(R.string.backup_freq_3days),
        7 to stringResource(R.string.backup_freq_weekly),
        30 to stringResource(R.string.backup_freq_monthly)
    )

    LaunchedEffect(Unit) { refreshBackups() }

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
                title = stringResource(R.string.backup_settings),
                onBack = { navController.popBackStackStable(Screen.Settings.route) }
            )

            // 手动备份（所有人可用）
            SettingsGroup {
                SettingItem(
                    icon = Lucide.Save,
                    title = stringResource(R.string.backup_manual),
                    onClick = {
                        scope.launch {
                            val password = preferences.privacyPassword.first()
                            backupRepository.createLocalBackup(password)
                                .onSuccess { file ->
                                    // 手动备份也算「上次备份」：不写的话「N 天前」永远停在自动备份那次
                                    preferences.setLastAutoBackupTime(System.currentTimeMillis())
                                    Toast.makeText(
                                        context,
                                        context.getString(R.string.backup_created_ok, file.fileName),
                                        Toast.LENGTH_LONG
                                    ).show()
                                    refreshBackups()
                                }
                                .onFailure { e ->
                                    Toast.makeText(
                                        context,
                                        context.getString(R.string.backup_create_failed) + ": " + (e.message ?: ""),
                                        Toast.LENGTH_LONG
                                    ).show()
                                }
                        }
                    }
                )
            }
            Text(
                text = stringResource(R.string.backup_manual_desc),
                style = AppType.Caption,
                color = WeijianTheme.TertiaryText,
                modifier = Modifier.padding(horizontal = 8.dp)
            )

            // 数据不丢的承诺：每次恢复前都会先自动留一份，用户看得见才踏实
            SettingsGroup {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Text(
                        text = stringResource(R.string.backup_safety_promise),
                        style = AppType.Caption,
                        color = WeijianTheme.SecondaryText
                    )
                    if (safetyBackupCount > 0) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = stringResource(R.string.backup_safety_count, safetyBackupCount),
                            style = AppType.Caption,
                            color = WeijianTheme.TertiaryText
                        )
                    }
                    // 上次备份：比「有几份」更能唤起行动
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = stringResource(
                            R.string.backup_last_at,
                            backupFreshnessText(lastBackupAt)
                        ),
                        style = AppType.Caption,
                        color = WeijianTheme.TertiaryText
                    )
                }
            }

            // 本地备份：看得见才能恢复
            SettingsGroup {
                Column {
                    SettingItem(
                        icon = Lucide.FileText,
                        title = stringResource(R.string.backup_local_list),
                        onClick = null
                    )
                    if (localBackups.isEmpty()) {
                        Text(
                            text = stringResource(R.string.backup_local_empty),
                            style = AppType.Caption,
                            color = WeijianTheme.TertiaryText,
                            modifier = Modifier.padding(start = 68.dp, end = 16.dp, bottom = 14.dp)
                        )
                    } else {
                        localBackups.forEachIndexed { index, backup ->
                            if (index > 0) SettingsDivider()
                            BackupRow(
                                backup = backup,
                                onRestore = { restoreLocal(backup.fileName) },
                                onDelete = { pendingDeleteName = backup.fileName }
                            )
                        }
                    }
                }
            }
            Text(
                text = stringResource(R.string.backup_local_list_desc),
                style = AppType.Caption,
                color = WeijianTheme.TertiaryText,
                modifier = Modifier.padding(horizontal = 8.dp)
            )

            // 导出 / 导入备份文件
            SettingsGroup {
                Column {
                    SettingItem(
                        icon = Lucide.Upload,
                        title = stringResource(R.string.backup_export),
                        onClick = { exportLauncher.launch("weijian_backup_${System.currentTimeMillis()}.bin") }
                    )
                    SettingsDivider()
                    SettingItem(
                        icon = Lucide.Download,
                        title = stringResource(R.string.backup_import),
                        onClick = { importLauncher.launch(arrayOf("*/*")) }
                    )
                }
            }
            Text(
                text = stringResource(R.string.backup_export_desc),
                style = AppType.Caption,
                color = WeijianTheme.TertiaryText,
                modifier = Modifier.padding(horizontal = 8.dp)
            )

            // Markdown 导入向导：从别处迁过来（Obsidian / 思源 / 纯 .md 文件）
            SettingsGroup {
                SettingItem(
                    icon = Lucide.FilePlus,
                    title = stringResource(R.string.import_wizard_entry),
                    onClick = { navController.navigate(Screen.ImportWizard.route) }
                )
            }
            Text(
                text = stringResource(R.string.import_wizard_entry_desc),
                style = AppType.Caption,
                color = WeijianTheme.TertiaryText,
                modifier = Modifier.padding(horizontal = 8.dp)
            )

            // 目录化导出：每篇一个 .md，目录层级即笔记本层级（数据归用户所有）
            SettingsGroup {
                SettingItem(
                    icon = Lucide.FolderOpen,
                    title = stringResource(R.string.export_directory),
                    onClick = {
                        // 选目录：系统文件选择器的「使用此文件夹」
                        exportTreeLauncher.launch(null)
                    }
                )
            }
            Text(
                text = stringResource(R.string.export_directory_desc),
                style = AppType.Caption,
                color = WeijianTheme.TertiaryText,
                modifier = Modifier.padding(horizontal = 8.dp)
            )

            // 自动备份频次
            SettingsGroup {
                Column {
                    SettingItem(
                        icon = Lucide.CalendarClock,
                        title = stringResource(R.string.backup_auto_frequency),
                        onClick = null
                    )
                    SettingsDivider()
                    options.forEachIndexed { index, (days, label) ->
                        if (index > 0) SettingsDivider()
                        SettingItem(
                            title = label,
                            onClick = {
                                scope.launch {
                                    preferences.setAutoBackupFrequencyDays(days)
                                    Toast.makeText(
                                        context,
                                        if (days > 0) context.getString(R.string.backup_auto_enabled)
                                        else context.getString(R.string.backup_auto_disabled),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            },
                            trailingContent = {
                                if (currentDays == days) {
                                    Text(
                                        text = "✓",
                                        style = AppType.Caption,
                                        color = WeijianTheme.AccentBlack
                                    )
                                }
                            }
                        )
                    }
                }
            }
            Text(
                text = stringResource(R.string.backup_auto_frequency_desc),
                style = AppType.Caption,
                color = WeijianTheme.TertiaryText,
                modifier = Modifier.padding(horizontal = 8.dp)
            )
        }
    }

    // 导入密码对话框
    pendingImportUri?.let { uri ->
        BackupPasswordDialog(
            onDismiss = { pendingImportUri = null },
            onConfirm = { password ->
                pendingImportUri = null
                restoreFromFile(uri, password)
            }
        )
    }

    // 删除确认
    pendingDeleteName?.let { name ->
        AppleAlertDialog(
            onDismissRequest = { pendingDeleteName = null },
            title = { Text(stringResource(R.string.backup_local_delete_confirm, name)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        pendingDeleteName = null
                        scope.launch {
                            backupRepository.deleteLocalBackup(name)
                                .onSuccess {
                                    Toast.makeText(
                                        context,
                                        context.getString(R.string.backup_local_delete_ok),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                    refreshBackups()
                                }
                                .onFailure { e ->
                                    Toast.makeText(
                                        context,
                                        context.getString(R.string.backup_local_delete_failed) + ": " + (e.message ?: ""),
                                        Toast.LENGTH_LONG
                                    ).show()
                                }
                        }
                    }
                ) { Text(stringResource(R.string.delete)) }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteName = null }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }
}

/** 备份列表里的一行：文件名 + 时间 + 大小，右侧恢复/删除 */
@Composable
private fun BackupRow(
    backup: LocalBackupFile,
    onRestore: () -> Unit,
    onDelete: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 68.dp, end = 8.dp, top = 4.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = backup.fileName,
                style = AppType.Caption,
                color = WeijianTheme.PrimaryText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${formatBackupTime(backup.lastModified)} · ${formatBackupSize(backup.sizeBytes)}",
                style = AppType.Caption,
                color = WeijianTheme.TertiaryText
            )
        }
        IconButton(onClick = onRestore) {
            Icon(
                Lucide.RotateCcw,
                contentDescription = stringResource(R.string.backup_local_restore),
                tint = WeijianTheme.PrimaryText,
                modifier = Modifier.size(20.dp)
            )
        }
        IconButton(onClick = onDelete) {
            Icon(
                Lucide.Trash,
                contentDescription = stringResource(R.string.backup_local_delete),
                tint = WeijianTheme.TertiaryText,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

/** 导入备份时的密码输入框（导出时用的密码） */
@Composable
private fun BackupPasswordDialog(
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var password by remember { mutableStateOf("") }
    AppleAlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.backup_password_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.backup_password_hint),
                    style = AppType.Caption,
                    color = WeijianTheme.SecondaryText
                )
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text(stringResource(R.string.backup_password_label)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = WeijianTheme.AccentBlack,
                        unfocusedBorderColor = WeijianTheme.Separator,
                        cursorColor = WeijianTheme.AccentBlack,
                        focusedLabelColor = WeijianTheme.AccentBlack
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(password) }) {
                Text(stringResource(R.string.backup_restore_action))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
        }
    )
}

private fun formatBackupTime(millis: Long): String =
    SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date(millis))

/** 「上次备份」的三种状态文案（从未 / 今天 / N 天前） */
@Composable
private fun backupFreshnessText(lastBackupAt: Long): String {
    val now = System.currentTimeMillis()
    return when (com.tourisain.weijian.util.BackupFreshness.state(lastBackupAt, now)) {
        com.tourisain.weijian.util.BackupFreshness.State.NEVER ->
            stringResource(R.string.backup_never)
        com.tourisain.weijian.util.BackupFreshness.State.TODAY ->
            stringResource(R.string.backup_today)
        com.tourisain.weijian.util.BackupFreshness.State.YESTERDAY ->
            stringResource(R.string.backup_yesterday)
        com.tourisain.weijian.util.BackupFreshness.State.DAYS_AGO ->
            stringResource(
                R.string.backup_days_ago,
                com.tourisain.weijian.util.BackupFreshness.daysForDisplay(lastBackupAt, now)
            )
    }
}

private fun formatBackupSize(bytes: Long): String = when {
    bytes >= 1024L * 1024L -> String.format(Locale.getDefault(), "%.1f MB", bytes / 1024.0 / 1024.0)
    bytes >= 1024L -> String.format(Locale.getDefault(), "%d KB", bytes / 1024L)
    else -> String.format(Locale.getDefault(), "%d B", bytes)
}
