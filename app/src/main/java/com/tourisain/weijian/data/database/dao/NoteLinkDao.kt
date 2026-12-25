package com.tourisain.weijian.data.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.tourisain.weijian.data.database.entity.NoteLinkEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface NoteLinkDao {
    /** 某篇笔记发出的全部链接 */
    @Query("SELECT * FROM note_links WHERE source_id = :sourceId ORDER BY created_at ASC")
    fun getOutgoingLinks(sourceId: String): Flow<List<NoteLinkEntity>>

    /** 指向某篇笔记的全部链接（按标题反查，忽略大小写） */
    @Query("SELECT * FROM note_links WHERE target_note_id = :targetId OR LOWER(target_title) = LOWER(:targetTitle) ORDER BY created_at ASC")
    fun getIncomingLinks(targetId: String, targetTitle: String): Flow<List<NoteLinkEntity>>

    /** 找出引用了指定标题/笔记的来源笔记 id（反链面板用） */
    @Query("SELECT source_id FROM note_links WHERE target_note_id = :targetId OR LOWER(target_title) = LOWER(:targetTitle)")
    fun getBacklinkSourceIds(targetId: String, targetTitle: String): Flow<List<String>>

    /** 引用了指定块的链接（块级反链用） */
    @Query("SELECT * FROM note_links WHERE target_block_id = :blockId ORDER BY created_at ASC")
    fun getLinksToBlock(blockId: String): Flow<List<NoteLinkEntity>>

    /** 全部已解析出目标的链接（关系图用） */
    @Query("SELECT * FROM note_links WHERE target_note_id IS NOT NULL")
    suspend fun getResolvedLinks(): List<NoteLinkEntity>

    @Query("DELETE FROM note_links WHERE source_id = :sourceId")
    suspend fun deleteBySource(sourceId: String)

    /** 删除所有指向某篇笔记的链接（永久删除目标笔记时用，否则入链会悬挂） */
    @Query("DELETE FROM note_links WHERE target_note_id = :targetId")
    suspend fun deleteByTarget(targetId: String)

    @Query("DELETE FROM note_links")
    suspend fun deleteAll()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(links: List<NoteLinkEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(link: NoteLinkEntity)

    @Delete
    suspend fun delete(link: NoteLinkEntity)
}
