package com.tourisain.weijian.data.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.tourisain.weijian.data.database.entity.NoteEntity
import kotlinx.coroutines.flow.Flow

data class CategoryCount(
    val category_id: String?,
    val count: Int
)

@Dao
interface NoteDao {
    // 公共列表一律排除隐私笔记（is_locked = 1）：隐私笔记仅通过 getLockedNotes 访问，
    // 打开时由 NotebookView 密码闸门校验（见 verifyPrivacyPassword）
    @Query("SELECT * FROM notes WHERE user_id = :userId AND is_deleted = 0 AND is_archived = 0 AND is_locked = 0 AND (type IS NULL OR type != 'diary') AND id NOT LIKE 'diary_%' ORDER BY is_pinned DESC, created_at DESC")
    fun getAllNotes(userId: String): Flow<List<NoteEntity>>

    @Query("SELECT * FROM notes WHERE user_id = :userId AND is_deleted = 0 AND is_locked = 0 ORDER BY is_pinned DESC, created_at DESC LIMIT :limit OFFSET :offset")
    fun getNotesPaged(userId: String, limit: Int, offset: Int): Flow<List<NoteEntity>>

    @Query("SELECT * FROM notes WHERE user_id = :userId AND is_deleted = 0 AND is_locked = 0 ORDER BY is_pinned DESC, created_at DESC")
    suspend fun getAllNotesSync(userId: String): List<NoteEntity>

    @Query("SELECT * FROM notes WHERE user_id = :userId AND is_deleted = 0 AND is_locked = 0 ORDER BY is_pinned DESC, created_at DESC LIMIT :limit OFFSET :offset")
    suspend fun getNotesPagedSync(userId: String, limit: Int, offset: Int): List<NoteEntity>

    @Query("SELECT * FROM notes WHERE id = :id AND user_id = :userId AND is_deleted = 0")
    suspend fun getNoteById(id: String, userId: String): NoteEntity?

    @Query("SELECT * FROM notes WHERE id = :id AND user_id = :userId AND is_deleted = 0")
    fun getNoteByIdFlow(userId: String, id: String): Flow<NoteEntity?>

    @Query("SELECT * FROM notes WHERE user_id = :userId AND is_deleted = 0 AND is_archived = 0 AND is_locked = 0 AND (type IS NULL OR type != 'diary') AND id NOT LIKE 'diary_%' AND (title LIKE '%' || :query || '%' ESCAPE '\\' OR content LIKE '%' || :query || '%' ESCAPE '\\') ORDER BY is_pinned DESC, created_at DESC")
    fun searchNotes(userId: String, query: String): Flow<List<NoteEntity>>

    @Query("SELECT * FROM notes WHERE user_id = :userId AND is_deleted = 0 AND is_archived = 0 AND is_locked = 0 AND (type IS NULL OR type != 'diary') AND id NOT LIKE 'diary_%' AND category_id = :categoryId AND (title LIKE '%' || :query || '%' ESCAPE '\\' OR content LIKE '%' || :query || '%' ESCAPE '\\') ORDER BY is_pinned DESC, created_at DESC")
    fun searchNotesByCategory(userId: String, categoryId: String, query: String): Flow<List<NoteEntity>>

    @Query("SELECT * FROM notes WHERE user_id = :userId AND is_deleted = 0 AND is_archived = 0 AND is_locked = 0 AND (type IS NULL OR type != 'diary') AND id NOT LIKE 'diary_%' AND (category_id IS NULL OR category_id = '') AND (title LIKE '%' || :query || '%' ESCAPE '\\' OR content LIKE '%' || :query || '%' ESCAPE '\\') ORDER BY is_pinned DESC, created_at DESC")
    fun searchUncategorizedNotes(userId: String, query: String): Flow<List<NoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: NoteEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotes(notes: List<NoteEntity>)

    @Update
    suspend fun updateNote(note: NoteEntity)

    @Delete
    suspend fun deleteNote(note: NoteEntity)

    @Query("DELETE FROM notes WHERE user_id = :userId")
    suspend fun deleteAll(userId: String)

    @Query("DELETE FROM notes")
    suspend fun deleteAll()

    @Query("SELECT COUNT(*) FROM notes WHERE user_id = :userId AND is_deleted = 0 AND is_archived = 0 AND is_locked = 0 AND (type IS NULL OR type != 'diary') AND id NOT LIKE 'diary_%'")
    fun getNoteCount(userId: String): Flow<Int>

    @Query("SELECT COUNT(*) FROM notes WHERE user_id = :userId AND is_deleted = 0 AND is_archived = 0 AND is_locked = 0 AND (type IS NULL OR type != 'diary') AND id NOT LIKE 'diary_%'")
    suspend fun getVisibleNoteCount(userId: String): Int

    @Query("SELECT * FROM notes WHERE user_id = :userId AND is_deleted = 0 AND is_archived = 0 AND is_locked = 0 AND (type IS NULL OR type != 'diary') AND id NOT LIKE 'diary_%' ORDER BY created_at DESC LIMIT :limit")
    fun getRecentNotes(userId: String, limit: Int): Flow<List<NoteEntity>>

    /** 桌面小组件用：同步读最近 N 条（RemoteViewsFactory 回调是同步的，不能挂协程） */
    @Query("SELECT * FROM notes WHERE user_id = :userId AND is_deleted = 0 AND is_archived = 0 AND is_locked = 0 AND (type IS NULL OR type != 'diary') AND id NOT LIKE 'diary_%' ORDER BY created_at DESC LIMIT :limit")
    suspend fun getRecentNotesSync(userId: String, limit: Int): List<NoteEntity>

    @Query("SELECT * FROM notes ORDER BY is_pinned DESC, created_at DESC")
    suspend fun getAllNotesForSync(): List<NoteEntity>

    @Query("SELECT * FROM notes WHERE user_id = :userId AND category_id = :categoryId AND is_deleted = 0 AND is_archived = 0 AND is_locked = 0 AND (type IS NULL OR type != 'diary') AND id NOT LIKE 'diary_%' ORDER BY is_pinned DESC, created_at DESC")
    fun getNotesByCategory(userId: String, categoryId: String): Flow<List<NoteEntity>>

    @Query("SELECT * FROM notes WHERE user_id = :userId AND category_id = :categoryId AND is_deleted = 0 AND is_locked = 0 ORDER BY is_pinned DESC, created_at DESC")
    suspend fun getNotesByCategorySync(userId: String, categoryId: String): List<NoteEntity>

    @Query("SELECT COUNT(*) FROM notes WHERE user_id = :userId AND category_id = :categoryId AND is_deleted = 0 AND is_locked = 0")
    fun getNoteCountByCategory(userId: String, categoryId: String): Flow<Int>

    @Query("SELECT category_id, COUNT(*) as count FROM notes WHERE user_id = :userId AND is_deleted = 0 AND is_locked = 0 GROUP BY category_id")
    suspend fun getNoteCountByCategories(userId: String): List<CategoryCount>

    @Query("SELECT * FROM notes WHERE user_id = :userId AND is_archived = 1 AND is_deleted = 0 AND is_locked = 0 ORDER BY created_at DESC")
    fun getArchivedNotes(userId: String): Flow<List<NoteEntity>>

    @Query("SELECT * FROM notes WHERE user_id = :userId AND is_deleted = 1 ORDER BY deleted_at DESC")
    fun getDeletedNotes(userId: String): Flow<List<NoteEntity>>

    /** 早于指定时间被删除的笔记（回收站过期清理时逐条清关联数据） */
    @Query("SELECT * FROM notes WHERE is_deleted = 1 AND deleted_at < :timestamp")
    suspend fun getDeletedNotesBefore(timestamp: Long): List<NoteEntity>

    /** 某笔记本下的全部笔记（分区已下线，笔记本即一级归属） */
    @Query("SELECT * FROM notes WHERE user_id = :userId AND category_id = :categoryId AND is_deleted = 0 AND is_archived = 0 AND is_locked = 0 AND (type IS NULL OR type != 'diary') AND id NOT LIKE 'diary_%' ORDER BY is_pinned DESC, created_at DESC")
    fun getNotesByNotebook(userId: String, categoryId: String): Flow<List<NoteEntity>>

    /** 隐私笔记列表：仅 is_locked = 1 的笔记（供"隐私笔记"页面使用，打开时另有密码闸门） */
    @Query("SELECT * FROM notes WHERE user_id = :userId AND is_locked = 1 AND is_deleted = 0 ORDER BY updated_at DESC")
    fun getLockedNotes(userId: String): Flow<List<NoteEntity>>
}
