package com.tourisain.weijian.data.repository

import com.tourisain.weijian.data.database.dao.BlockDao
import com.tourisain.weijian.data.database.dao.CategoryCount
import com.tourisain.weijian.data.database.dao.NoteDao
import com.tourisain.weijian.data.database.dao.NoteLinkDao
import com.tourisain.weijian.data.database.dao.NotePropertyDao
import com.tourisain.weijian.data.database.dao.NoteRevisionDao
import com.tourisain.weijian.data.database.entity.NoteEntity
import com.tourisain.weijian.data.database.entity.NoteRevisionEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NoteRepository @Inject constructor(
    private val noteDao: NoteDao,
    private val noteRevisionDao: NoteRevisionDao,
    private val noteLinkDao: NoteLinkDao,
    private val blockDao: BlockDao,
    private val notePropertyDao: NotePropertyDao
) {
    fun getAllNotes(userId: String): Flow<List<NoteEntity>> {
        return noteDao.getAllNotes(userId)
    }

    fun getNotesPaged(userId: String, limit: Int, offset: Int): Flow<List<NoteEntity>> {
        return noteDao.getNotesPaged(userId, limit, offset)
    }

    suspend fun getNotesPagedSync(userId: String, limit: Int, offset: Int): List<NoteEntity> {
        return noteDao.getNotesPagedSync(userId, limit, offset)
    }

    /** 桌面小组件用：同步读最近 N 条（RemoteViewsFactory 回调是同步的，不能挂协程） */
    suspend fun getRecentNotesSync(userId: String, limit: Int): List<NoteEntity> {
        return noteDao.getRecentNotesSync(userId, limit)
    }

    suspend fun getNoteById(id: String, userId: String): Result<NoteEntity?> {
        return try {
            Result.success(noteDao.getNoteById(id, userId))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun searchNotes(userId: String, query: String): Flow<List<NoteEntity>> {
        return noteDao.searchNotes(userId, escapeLikeQuery(query))
    }

    fun searchNotesByCategory(userId: String, categoryId: String, query: String): Flow<List<NoteEntity>> {
        return noteDao.searchNotesByCategory(userId, categoryId, escapeLikeQuery(query))
    }

    fun searchUncategorizedNotes(userId: String, query: String): Flow<List<NoteEntity>> {
        return noteDao.searchUncategorizedNotes(userId, escapeLikeQuery(query))
    }

    private fun escapeLikeQuery(query: String): String {
        return query
            .replace("\\", "\\\\")
            .replace("%", "\\%")
            .replace("_", "\\_")
    }

    suspend fun insertNote(note: NoteEntity): Result<Unit> {
        return try {
            noteDao.insertNote(note)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateNote(note: NoteEntity): Result<Unit> {
        return try {
            val current = noteDao.getNoteById(note.id, note.userId)
            if (current != null && current.hasRevisionChange(note)) {
                noteRevisionDao.insertRevision(current.toRevision())
                noteRevisionDao.trimRevisions(current.id, current.userId, MAX_NOTE_REVISIONS)
            }
            noteDao.updateNote(note)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getNoteRevisions(noteId: String, userId: String): Flow<List<NoteRevisionEntity>> {
        return noteRevisionDao.getRevisions(noteId, userId)
    }

    suspend fun restoreRevision(revisionId: String, noteId: String, userId: String): Result<Unit> {
        return try {
            val revision = noteRevisionDao.getRevision(revisionId, noteId, userId)
                ?: return Result.failure(IllegalArgumentException("Revision not found"))
            val current = noteDao.getNoteById(noteId, userId)
                ?: return Result.failure(IllegalArgumentException("Note not found"))
            if (current.hasRevisionChange(revision)) {
                noteRevisionDao.insertRevision(current.toRevision())
            }
            noteDao.updateNote(
                current.copy(
                    title = revision.title,
                    content = revision.content,
                    color = revision.color,
                    isPinned = revision.isPinned,
                    skinId = revision.skinId,
                    createdAt = revision.createdAt,
                    updatedAt = System.currentTimeMillis(),
                    format = revision.format,
                    tags = revision.tags,
                    type = revision.type,
                    attachments = revision.attachments,
                    categoryId = revision.categoryId,
                    isFavorite = revision.isFavorite,
                    isArchived = revision.isArchived,
                    isLocked = revision.isLocked,
                    coverUri = revision.coverUri
                )
            )
            noteRevisionDao.trimRevisions(noteId, userId, MAX_NOTE_REVISIONS)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteNote(note: NoteEntity): Result<Unit> {
        return try {
            noteDao.updateNote(
                note.copy(
                    isDeleted = true,
                    deletedAt = System.currentTimeMillis(),
                    isArchived = false
                )
            )
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getDeletedNotes(userId: String): Flow<List<NoteEntity>> {
        return noteDao.getDeletedNotes(userId)
    }

    suspend fun restoreNote(note: NoteEntity): Result<Unit> {
        return try {
            noteDao.updateNote(
                note.copy(
                    isDeleted = false,
                    deletedAt = null
                )
            )
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * 永久删除一篇笔记：连带清掉它的历史版本、块、出链与入链。
     * 只删 notes 行会留下悬挂的 note_links / blocks（关系图与块引用会指向不存在的笔记）。
     */
    suspend fun permanentDeleteNote(note: NoteEntity): Result<Unit> {
        return try {
            noteRevisionDao.deleteRevisionsForNote(note.id, note.userId)
            noteLinkDao.deleteBySource(note.id)
            noteLinkDao.deleteByTarget(note.id)
            blockDao.deleteByNote(note.id)
            notePropertyDao.deleteByNote(note.id)
            noteDao.deleteNote(note)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /** 清空回收站：逐条永久删除，保证关联数据一起清掉 */
    suspend fun clearRecycleBin(userId: String): Result<Unit> {
        return try {
            noteDao.getDeletedNotes(userId).first().forEach { permanentDeleteNote(it) }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /** 清理过期回收站（保留期外的已删除笔记），同样逐条清关联数据 */
    suspend fun clearExpiredRecycleBin(timestamp: Long): Result<Unit> {
        return try {
            noteDao.getDeletedNotesBefore(timestamp).forEach { permanentDeleteNote(it) }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun clearAllNotes(userId: String): Result<Unit> {
        return try {
            noteDao.deleteAll(userId)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getNoteCount(userId: String): Flow<Int> {
        return noteDao.getNoteCount(userId)
    }

    suspend fun getVisibleNoteCount(userId: String): Int {
        return noteDao.getVisibleNoteCount(userId)
    }

    fun getRecentNotes(userId: String, limit: Int): Flow<List<NoteEntity>> {
        return noteDao.getRecentNotes(userId, limit)
    }

    fun getNotesByCategory(userId: String, categoryId: String): Flow<List<NoteEntity>> {
        return noteDao.getNotesByCategory(userId, categoryId)
    }

    suspend fun getNotesByCategorySync(userId: String, categoryId: String): List<NoteEntity> {
        return noteDao.getNotesByCategorySync(userId, categoryId)
    }

    fun getNoteCountByCategory(userId: String, categoryId: String): Flow<Int> {
        return noteDao.getNoteCountByCategory(userId, categoryId)
    }

    suspend fun getNoteCountByCategories(userId: String): List<CategoryCount> {
        return noteDao.getNoteCountByCategories(userId)
    }

    fun getArchivedNotes(userId: String): Flow<List<NoteEntity>> {
        return noteDao.getArchivedNotes(userId)
    }

    fun getLockedNotes(userId: String): Flow<List<NoteEntity>> {
        return noteDao.getLockedNotes(userId)
    }

    // --- Section / Notebook methods (defined below near companion) ---


    private fun NoteEntity.toRevision(): NoteRevisionEntity {
        return NoteRevisionEntity(
            noteId = id,
            userId = userId,
            title = title,
            content = content,
            color = color,
            isPinned = isPinned,
            skinId = skinId,
            createdAt = createdAt,
            savedAt = System.currentTimeMillis(),
            format = format,
            tags = tags,
            type = type,
            attachments = attachments,
            categoryId = categoryId,
            isFavorite = isFavorite,
            isArchived = isArchived,
            isLocked = isLocked,
            coverUri = coverUri
        )
    }

    private fun NoteEntity.hasRevisionChange(other: NoteEntity): Boolean {
        return title != other.title ||
            content != other.content ||
            color != other.color ||
            isPinned != other.isPinned ||
            skinId != other.skinId ||
            format != other.format ||
            tags != other.tags ||
            type != other.type ||
            attachments != other.attachments ||
            categoryId != other.categoryId ||
            isFavorite != other.isFavorite ||
            isArchived != other.isArchived ||
            isLocked != other.isLocked ||
            coverUri != other.coverUri
    }

    private fun NoteEntity.hasRevisionChange(revision: NoteRevisionEntity): Boolean {
        return title != revision.title ||
            content != revision.content ||
            color != revision.color ||
            isPinned != revision.isPinned ||
            skinId != revision.skinId ||
            format != revision.format ||
            tags != revision.tags ||
            type != revision.type ||
            attachments != revision.attachments ||
            categoryId != revision.categoryId ||
            isFavorite != revision.isFavorite ||
            isArchived != revision.isArchived ||
            isLocked != revision.isLocked ||
            coverUri != revision.coverUri
    }

    fun getNotesByNotebook(userId: String, categoryId: String): Flow<List<NoteEntity>> = noteDao.getNotesByNotebook(userId, categoryId)

    fun getNoteByIdFlow(userId: String, noteId: String): Flow<NoteEntity?> = noteDao.getNoteByIdFlow(userId, noteId)

    private companion object {
        const val MAX_NOTE_REVISIONS = 20
    }
}
