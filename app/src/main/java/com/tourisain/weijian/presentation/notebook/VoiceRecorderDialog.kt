package com.tourisain.weijian.presentation.notebook

import android.media.MediaRecorder
import android.os.Build
import android.os.SystemClock
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tourisain.weijian.R
import com.tourisain.weijian.presentation.icons.Lucide
import java.io.File
import java.util.Locale
import kotlinx.coroutines.delay

/**
 * 语音录音对话框（底部面板）：
 * 标题 + 计时 + 中央圆形开始/停止按钮 + 放弃/保存。
 * 录音先写入 cacheDir，保存时复制到内部持久目录 filesDir/attachments/ 作为最终附件文件。
 */
@Composable
fun VoiceRecorderDialog(
    onDismiss: () -> Unit,
    onSaved: (File) -> Unit
) {
    val context = LocalContext.current

    var recorder by remember { mutableStateOf<MediaRecorder?>(null) }
    var recordedFile by remember { mutableStateOf<File?>(null) }
    var isRecording by remember { mutableStateOf(false) }
    var hasRecording by remember { mutableStateOf(false) }
    var fileDelivered by remember { mutableStateOf(false) }
    var seconds by remember { mutableStateOf(0L) }

    fun formatTime(s: Long): String =
        String.format(Locale.getDefault(), "%02d:%02d", s / 60, s % 60)

    // 计时：基于 elapsedRealtime 差值，每秒刷新
    LaunchedEffect(isRecording) {
        if (isRecording) {
            val startElapsed = SystemClock.elapsedRealtime()
            while (true) {
                seconds = (SystemClock.elapsedRealtime() - startElapsed) / 1000
                delay(200)
            }
        }
    }

    fun startRecording() {
        if (recorder != null) return
        val dir = File(context.cacheDir, "voice").apply { mkdirs() }
        val file = File(dir, "voice_${System.currentTimeMillis()}.m4a")
        // API 31+ 使用带 Context 的构造器；更早版本使用已弃用的无参构造器
        val r = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            MediaRecorder(context)
        } else {
            @Suppress("DEPRECATION")
            MediaRecorder()
        }
        try {
            r.setAudioSource(MediaRecorder.AudioSource.MIC)
            r.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            r.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            r.setOutputFile(file.absolutePath)
            r.prepare()
            r.start()
            recorder = r
            recordedFile = file
            isRecording = true
            hasRecording = false
            seconds = 0
        } catch (e: Exception) {
            runCatching { r.release() }
            Toast.makeText(context, context.getString(R.string.recording_failed), Toast.LENGTH_SHORT).show()
        }
    }

    fun stopRecording() {
        val r = recorder
        recorder = null
        isRecording = false
        if (r == null) return
        try {
            r.stop()
            hasRecording = (recordedFile?.length() ?: 0L) > 0
        } catch (e: Exception) {
            // 录音过短等异常：删除文件并提示
            recordedFile?.delete()
            recordedFile = null
            hasRecording = false
            Toast.makeText(context, context.getString(R.string.voice_note_too_short), Toast.LENGTH_SHORT).show()
        } finally {
            runCatching { r.release() }
        }
    }

    fun saveRecording() {
        val src = recordedFile ?: return
        if (recorder != null) return
        // 复制到内部持久目录，避免缓存被系统清理；复制失败则兜底直接使用缓存文件（不丢数据）
        val dir = File(context.filesDir, "attachments").apply { mkdirs() }
        val dest = File(dir, src.name)
        var savedFile = src
        val copied = runCatching { src.copyTo(dest, overwrite = true) }.isSuccess
        if (copied) {
            // 复制成功：删除缓存原文件，附件指向 filesDir 副本
            src.delete()
            savedFile = dest
        } else {
            // 复制失败：清理可能残缺的副本目标，保留缓存原文件作为附件
            runCatching { dest.delete() }
        }
        // 文件已交付给调用方（成功→filesDir 副本；失败→缓存原文件），onDispose 不得再清理
        fileDelivered = true
        onSaved(savedFile)
    }

    // 离开组合时释放录音器；缓存文件仅在"用户放弃（未保存）"时清理，
    // 已通过 onSaved 交付的文件（含复制失败兜底）绝不在 onDispose 删除
    DisposableEffect(Unit) {
        onDispose {
            val r = recorder
            recorder = null
            if (r != null) {
                runCatching { r.stop() }
                runCatching { r.release() }
            }
            if (!fileDelivered) recordedFile?.delete()
        }
    }

    val stateLabel = if (isRecording) stringResource(R.string.recording) else stringResource(R.string.voice_note)
    val startLabel = stringResource(R.string.record_start)
    val stopLabel = stringResource(R.string.record_stop)

    Box(modifier = Modifier.fillMaxSize()) {
        // 遮罩：点击外部关闭
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.4f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) { onDismiss() }
        )
        // 内容：底部对齐面板（深色令牌化）
        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth(),
            shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
            color = WeijianTheme.White
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(R.string.voice_note),
                    fontFamily = FontFamily.Serif,
                    fontSize = 18.sp,
                    color = WeijianTheme.AccentBlack,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(16.dp))
                Text(
                    text = formatTime(seconds),
                    fontSize = 44.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = WeijianTheme.PrimaryText
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = stateLabel,
                    fontSize = 13.sp,
                    color = WeijianTheme.SecondaryText
                )
                Spacer(Modifier.height(24.dp))
                // 中央圆形录制按钮：未录制=红底麦克风；录制中=深底方块（停止）
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .background(
                            if (isRecording) WeijianTheme.AccentBlack else Color(0xFFE5484D),
                            CircleShape
                        )
                        .clickable { if (isRecording) stopRecording() else startRecording() }
                        .semantics {
                            contentDescription = if (isRecording) stopLabel else startLabel
                            role = Role.Button
                        },
                    contentAlignment = Alignment.Center
                ) {
                    if (isRecording) {
                        // 录音中底色是强调色（暗色下很浅），前景要跟着换深色才看得清
                        Icon(Lucide.Square, null, tint = WeijianTheme.OnAccent, modifier = Modifier.size(22.dp))
                    } else {
                        Icon(Lucide.Mic, null, tint = Color.White, modifier = Modifier.size(28.dp))
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = if (isRecording) stringResource(R.string.record_stop) else stringResource(R.string.record_start),
                    fontSize = 13.sp,
                    color = WeijianTheme.SecondaryText
                )
                Spacer(Modifier.height(20.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text(stringResource(R.string.record_cancel), color = WeijianTheme.SecondaryText)
                    }
                    TextButton(onClick = { saveRecording() }, enabled = hasRecording) {
                        Text(stringResource(R.string.record_save), color = WeijianTheme.PrimaryText)
                    }
                }
            }
        }
    }
}
