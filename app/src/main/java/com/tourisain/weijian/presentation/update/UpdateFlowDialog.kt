package com.tourisain.weijian.presentation.update

import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tourisain.weijian.R
import com.tourisain.weijian.presentation.common.AppleAlertDialog
import com.tourisain.weijian.presentation.notebook.AppType
import com.tourisain.weijian.presentation.notebook.WeijianTheme
import com.tourisain.weijian.util.ApkDownloader
import com.tourisain.weijian.util.ApkInstaller
import com.tourisain.weijian.util.RemoteUpdateChecker
import kotlinx.coroutines.launch

private enum class UpdateStage { PROMPT, DOWNLOADING }

/**
 * 发现新版本 → 下载 → SHA-256 校验 → 调起系统安装器。
 *
 * App 自身**不执行**任何安装逻辑，也不加载任何远程代码：
 * 下载包校验通过后交给系统安装界面，由用户确认、由系统校验签名。
 */
@Composable
fun UpdateFlowDialog(
    info: RemoteUpdateChecker.UpdateInfo,
    currentVersionName: String,
    onLater: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var stage by remember { mutableStateOf(UpdateStage.PROMPT) }
    var downloaded by remember { mutableStateOf(0L) }
    var total by remember { mutableStateOf(info.fileSize ?: -1L) }

    fun startDownload() {
        stage = UpdateStage.DOWNLOADING
        downloaded = 0L
        scope.launch {
            val result = ApkDownloader.download(
                context = context,
                url = info.downloadUrl,
                expectedSha256 = info.sha256,
                onProgress = { done, size ->
                    downloaded = done
                    if (size > 0) total = size
                }
            )
            val file = result.getOrNull()
            if (file == null) {
                stage = UpdateStage.PROMPT
                Toast.makeText(
                    context,
                    context.getString(
                        if (result.exceptionOrNull() is SecurityException ||
                            result.exceptionOrNull()?.message?.contains("sha256") == true
                        ) R.string.update_verify_failed else R.string.update_download_failed
                    ),
                    Toast.LENGTH_LONG
                ).show()
                return@launch
            }
            if (!ApkInstaller.canRequestInstall(context)) {
                ApkInstaller.openInstallPermissionSettings(context)
                stage = UpdateStage.PROMPT
                Toast.makeText(
                    context,
                    context.getString(R.string.update_install_permission_required),
                    Toast.LENGTH_LONG
                ).show()
                return@launch
            }
            if (!ApkInstaller.install(context, file)) {
                Toast.makeText(
                    context,
                    context.getString(R.string.update_install_failed),
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    AppleAlertDialog(
        onDismissRequest = { if (stage == UpdateStage.PROMPT) onLater() },
        title = {
            Text(
                text = stringResource(
                    if (stage == UpdateStage.DOWNLOADING) R.string.update_downloading_title else R.string.update_available_title
                ),
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Medium,
                fontSize = 18.sp,
                color = WeijianTheme.AccentBlack
            )
        },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                if (stage == UpdateStage.DOWNLOADING) {
                    val percent = if (total > 0) ((downloaded * 100) / total).toInt() else -1
                    Text(
                        text = if (percent >= 0) {
                            stringResource(R.string.update_downloading_progress, percent)
                        } else {
                            stringResource(R.string.update_downloading_progress_unknown)
                        },
                        style = AppType.Body,
                        color = WeijianTheme.SecondaryText
                    )
                    return@Column
                }

                val summary = if (info.message.isNotBlank()) {
                    info.message
                } else {
                    stringResource(R.string.update_available_message, info.versionName)
                }
                Text(summary, style = AppType.Body, color = WeijianTheme.SecondaryText)
                Spacer(Modifier.height(10.dp))
                Text(
                    text = stringResource(
                        R.string.update_version_summary,
                        currentVersionName,
                        info.versionName
                    ),
                    style = AppType.Caption,
                    color = WeijianTheme.TertiaryText
                )
                if (info.releaseNotes.isNotEmpty()) {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = stringResource(R.string.update_release_notes),
                        style = AppType.Caption,
                        color = WeijianTheme.SecondaryText
                    )
                    Spacer(Modifier.height(4.dp))
                    info.releaseNotes.forEach { note ->
                        Text(
                            text = "· $note",
                            style = AppType.Caption,
                            color = WeijianTheme.TertiaryText
                        )
                    }
                }
                if (info.publishedAt.isNotBlank()) {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = stringResource(R.string.update_published_at, info.publishedAt),
                        style = AppType.Caption,
                        color = WeijianTheme.TertiaryText
                    )
                }
            }
        },
        confirmButton = {
            if (stage == UpdateStage.PROMPT) {
                TextButton(onClick = { startDownload() }) {
                    Text(
                        text = stringResource(R.string.update_now),
                        color = WeijianTheme.AccentBlack,
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        },
        dismissButton = {
            if (stage == UpdateStage.PROMPT) {
                TextButton(onClick = onLater) {
                    Text(
                        text = stringResource(R.string.update_later),
                        color = WeijianTheme.SecondaryText,
                        fontFamily = FontFamily.Serif
                    )
                }
            }
        }
    )
}
