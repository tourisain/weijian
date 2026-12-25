package com.tourisain.weijian.data.repository

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import android.util.Log
import com.tourisain.weijian.data.database.dao.NoteCategoryDao
import com.tourisain.weijian.data.database.dao.NoteDao
import com.tourisain.weijian.data.database.entity.NoteEntity
import com.tourisain.weijian.util.DirectoryExport
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 目录化导出：把笔记铺成「目录即笔记本、每篇一个 .md」写到用户选定的目录。
 *
 * 参照 Joplin 的 raw 备份形态（调研见方案文档 §2.12）：展开成文件后用户能直接用
 * 任意编辑器继续写，跨工具互操作比单个压缩包好。
 *
 * 隐私：只导出 `is_locked = 0` 的笔记（私密笔记永远不进导出），DAO 已保证。
 */
@Singleton
class DirectoryExportRepository @Inject constructor(
    private val noteDao: NoteDao,
    private val noteCategoryDao: NoteCategoryDao,
    @ApplicationContext private val context: Context
) {

    /** 导出到用户选定���目录树；返回写入的文件数 */
    suspend fun exportToTree(treeUri: Uri, userId: String): Result<Int> {
        return try {
            val notes = noteDao.getAllNotesSync(userId)
            val categories = noteCategoryDao.getAllCategoriesSync(userId)
            val notebookNames = categories.associate { it.id to it.name }
            val entries = DirectoryExport.buildEntries(notes, notebookNames)

            val resolver = context.contentResolver
            val treeDoc = DocumentsContract.buildDocumentUriUsingTree(treeUri, DocumentsContract.getTreeDocumentId(treeUri))
            val dirCache = mutableMapOf<String, Uri>()

            var written = 0
            entries.forEach { entry ->
                val slash = entry.path.lastIndexOf('/')
                val dirPath = if (slash < 0) "" else entry.path.substring(0, slash)
                val fileName = if (slash < 0) entry.path else entry.path.substring(slash + 1)
                val dirUri = resolveDirectory(resolver, treeUri, treeDoc, dirPath, dirCache)
                    ?: return@forEach
                val created = createFile(resolver, dirUri, fileName, entry.content)
                if (created != null) written++
            }
            Result.success(written)
        } catch (e: Exception) {
            Log.e("DirectoryExportRepository", "导出目录失败", e)
            Result.failure(e)
        }
    }

    /** 逐级创建/查找子目录，返回目录的 Uri */
    private fun resolveDirectory(
        resolver: android.content.ContentResolver,
        treeUri: Uri,
        treeDoc: Uri,
        dirPath: String,
        cache: MutableMap<String, Uri>
    ): Uri? {
        if (dirPath.isEmpty()) return treeDoc
        cache[dirPath]?.let { return it }
        val parent = resolveDirectory(resolver, treeUri, treeDoc, dirPath.substringBeforeLast('/', ""), cache)
            ?: return null
        val name = dirPath.substringAfterLast('/')
        // 同名目录已存在就复用，否则新建
        findChild(resolver, parent, name)?.let {
            cache[dirPath] = it
            return it
        }
        val created = createDirectory(resolver, parent, name)
        if (created == null) return null
        cache[dirPath] = created
        return created
    }

    /** 在父目录下按名字找已存在的子文档 */
    private fun findChild(resolver: android.content.ContentResolver, parent: Uri, name: String): Uri? {
        val children = DocumentsContract.buildChildDocumentsUriUsingTree(parent, DocumentsContract.getDocumentId(parent))
        return resolver.query(children, arrayOf(DocumentsContract.Document.COLUMN_DOCUMENT_ID, DocumentsContract.Document.COLUMN_DISPLAY_NAME), null, null, null)
            ?.use { cursor ->
                while (cursor.moveToNext()) {
                    val displayName = cursor.getString(1)
                    if (displayName == name) {
                        return DocumentsContract.buildDocumentUriUsingTree(parent, cursor.getString(0))
                    }
                }
                null
            }
    }

    /** 新建目录 */
    private fun createDirectory(resolver: android.content.ContentResolver, parent: Uri, name: String): Uri? =
        DocumentsContract.createDocument(resolver, parent, DocumentsContract.Document.MIME_TYPE_DIR, name)

    /** 新建文件并写入内容 */
    private fun createFile(
        resolver: android.content.ContentResolver,
        parent: Uri,
        fileName: String,
        content: String
    ): Uri? {
        val created = DocumentsContract.createDocument(
            resolver, parent, "text/markdown", fileName
        ) ?: return null
        resolver.openOutputStream(created)?.use { it.write(content.toByteArray(Charsets.UTF_8)) }
        return created
    }
}
