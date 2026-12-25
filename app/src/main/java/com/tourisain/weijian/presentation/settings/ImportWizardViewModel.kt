package com.tourisain.weijian.presentation.settings

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import com.tourisain.weijian.data.repository.ImportPreview
import com.tourisain.weijian.data.repository.ImportRepository
import com.tourisain.weijian.data.repository.UserRepository
import com.tourisain.weijian.presentation.widget.NoteWidgetUpdater
import com.tourisain.weijian.util.ErrorReporter
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import javax.inject.Inject

/**
 * 导入向导的 ViewModel：预览 → 确认导入。
 *
 * 导入默认**合并**（只新增，不动已有笔记）—— 见 ImportRepository 的说明。
 */
@HiltViewModel
class ImportWizardViewModel @Inject constructor(
    private val importRepository: ImportRepository,
    private val userRepository: UserRepository,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    suspend fun previewSingle(uri: Uri): Result<ImportPreview> =
        importRepository.previewSingleMarkdown(uri)

    suspend fun previewDirectory(uri: Uri): Result<ImportPreview> =
        importRepository.previewDirectory(uri)

    suspend fun import(uri: Uri, isDirectory: Boolean): Result<Int> {
        val userId = userRepository.currentUserId.first()
        return importRepository.importMarkdown(uri, isDirectory, userId, null)
            .map { outcome ->
                // 导入后让桌面小组件跟上
                runCatching { NoteWidgetUpdater.refresh(context) }
                outcome.importedCount
            }
    }

    fun reportError(e: Throwable) {
        ErrorReporter.reportException(context, e)
        _message.value = e.message ?: "import failed"
    }
}
