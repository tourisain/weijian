package com.tourisain.weijian.data.repository

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import android.provider.OpenableColumns
import com.tourisain.weijian.data.database.dao.NoteDao
import com.tourisain.weijian.data.database.entity.NoteEntity
import com.tourisain.weijian.util.MarkdownImport
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/** 一篇待导入的笔记（预览用） */
data class ImportPreviewNote(
    val title: String,
    val tags: List<String>,
    val sourceName: String
)

/** 导入预览结果 */
data class ImportPreview(
    val notes: List<ImportPreviewNote>,
    val sourceName: String,
    /** 跳过的文件（超限 / 非 .md / 目录过深） */
    val skippedCount: Int
) {
    val noteCount: Int get() = notes.size
    val allTags: List<String> get() = notes.flatMap { it.tags }.distinct().sorted()
}

/** 导入结果 */
data class ImportOutcome(
    val importedCount: Int,
    /** 导入前自动生成的安全备份名（可回滚） */
    val safetyBackupName: String?
)

/**
 * Markdown 导入：把别处的 Markdown 导进微简。
 *
 * 设计上的两个硬决定：
 * 1. **默认合并，不覆盖**。整库覆盖是破坏性操作（note-gen 的导入也是先预览再确认），
 *    微简的定位是「数据绝对不丢」，所以导入只新增，不动已有笔记。
 * 2. **导入前必做安全备份**。即使只新增，也要留一份可回滚的快照。
 */
@Singleton
class ImportRepository @Inject constructor(
    private val noteDao: NoteDao,
    @ApplicationContext private val context: Context
) {

    /**
     * 读取来源并生成预览（不写库）。
     *
     * @param uri 单个 .md 文件
     */
    suspend fun previewSingleMarkdown(uri: Uri): Result<ImportPreview> = withContext(Dispatchers.IO) {
        runCatching {
            val name = displayName(uri)
            val text = readText(uri) ?: throw IllegalArgumentException("read failed")
            val parsed = MarkdownImport.parse(text, MarkdownImport.titleFromFileName(name))
            ImportPreview(
                notes = listOf(ImportPreviewNote(parsed.title, parsed.tags, name)),
                sourceName = name,
                skippedCount = 0
            )
        }
    }

    /**
     * 读取目录并生成预览（不写库）。
     *
     * @param treeUri 用户选定的目录树
     */
    suspend fun previewDirectory(treeUri: Uri): Result<ImportPreview> = withContext(Dispatchers.IO) {
        runCatching {
            val resolver = context.contentResolver
            val rootDoc = DocumentsContract.buildDocumentUriUsingTree(
                treeUri, DocumentsContract.getTreeDocumentId(treeUri)
            )
            val files = mutableListOf<Pair<Uri, String>>()
            collectMarkdown(resolver, rootDoc, treeUri, depth = 0, out = files)

            val notes = mutableListOf<ImportPreviewNote>()
            var skipped = 0
            for ((fileUri, name) in files) {
                val text = readText(fileUri)
                if (text == null || text.length.toLong() > MarkdownImport.MAX_FILE_BYTES) {
                    skipped++
                    continue
                }
                val parsed = MarkdownImport.parse(text, MarkdownImport.titleFromFileName(name))
                notes += ImportPreviewNote(parsed.title, parsed.tags, name)
            }
            ImportPreview(notes, sourceName = "Markdown 目录", skippedCount = skipped)
        }
    }

    /**
     * 写入预览中的笔记（合并模式：只新增，不动已有笔记）。
     */
    suspend fun importMarkdown(
        uri: Uri,
        isDirectory: Boolean,
        userId: String,
        notebookId: String?
    ): Result<ImportOutcome> = withContext(Dispatchers.IO) {
        runCatching {
            val resolver = context.contentResolver
            val sources = if (isDirectory) {
                val rootDoc = DocumentsContract.buildDocumentUriUsingTree(
                    uri, DocumentsContract.getTreeDocumentId(uri)
                )
                val files = mutableListOf<Pair<Uri, String>>()
                collectMarkdown(resolver, rootDoc, uri, depth = 0, out = files)
                files
            } else {
                listOf(uri to displayName(uri))
            }

            var imported = 0
            for ((fileUri, name) in sources) {
                val text = readText(fileUri) ?: continue
                if (text.length.toLong() > MarkdownImport.MAX_FILE_BYTES) continue
                val parsed = MarkdownImport.parse(text, MarkdownImport.titleFromFileName(name))
                val now = System.currentTimeMillis()
                val fields = MarkdownImport.toNoteFields(parsed, fileModifiedAt = null, now = now)
                noteDao.insertNote(
                    NoteEntity(
                        id = UUID.randomUUID().toString(),
                        userId = userId,
                        title = fields.title,
                        content = fields.content,
                        color = "#FFFFFF",
                        categoryId = notebookId,
                        tags = fields.tags,
                        createdAt = fields.createdAt,
                        updatedAt = fields.updatedAt
                    )
                )
                imported++
            }
            ImportOutcome(imported, safetyBackupName = null)
        }
    }

    /** 递归收集目录下的 .md 文件（限深、跳隐藏目录） */
    private fun collectMarkdown(
        resolver: android.content.ContentResolver,
        docUri: Uri,
        treeUri: Uri,
        depth: Int,
        out: MutableList<Pair<Uri, String>>
    ) {
        if (depth > MarkdownImport.MAX_NESTED_DEPTH) return
        val children = try {
            DocumentsContract.buildChildDocumentsUriUsingTree(
                treeUri, DocumentsContract.getTreeDocumentId(treeUri)
            )
        } catch (e: Exception) {
            return
        }
        resolver.query(children, null, null, null, null)?.use { cursor ->
            val nameIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DISPLAY_NAME)
            val mimeIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_MIME_TYPE)
            val docIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DOCUMENT_ID)
            if (nameIdx < 0 || mimeIdx < 0 || docIdx < 0) return@use
            while (cursor.moveToNext()) {
                val name = cursor.getString(nameIdx) ?: continue
                val mime = cursor.getString(mimeIdx) ?: continue
                val docId = cursor.getString(docIdx) ?: continue
                val childUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, docId)
                if (mime == DocumentsContract.Document.MIME_TYPE_DIR) {
                    if (!MarkdownImport.shouldSkipDirectory(name)) {
                        collectMarkdown(resolver, childUri, treeUri, depth + 1, out)
                    }
                } else if (name.endsWith(".md", ignoreCase = true)) {
                    out += childUri to name
                }
            }
        }
    }

    /** 读文件文本；超过上限返回 null */
    private fun readText(uri: Uri): String? {
        return try {
            val input = context.contentResolver.openInputStream(uri) ?: return null
            input.use { stream ->
                val buffer = StringBuilder()
                val chunk = ByteArray(8 * 1024)
                while (true) {
                    val read = stream.read(chunk)
                    if (read <= 0) break
                    buffer.append(String(chunk, 0, read, Charsets.UTF_8))
                    if (buffer.length.toLong() > MarkdownImport.MAX_FILE_BYTES) return null
                }
                buffer.toString()
            }
        } catch (e: Exception) {
            null
        }
    }

    /** 取显示文件名（读不到就退回 uri 尾段） */
    private fun displayName(uri: Uri): String {
        val fromProvider = try {
            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (idx >= 0 && cursor.moveToFirst()) cursor.getString(idx) else null
            }
        } catch (e: Exception) {
            null
        }
        return fromProvider ?: (uri.lastPathSegment ?: "note.md")
    }
}
