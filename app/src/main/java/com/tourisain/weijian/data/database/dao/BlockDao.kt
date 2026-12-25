package com.tourisain.weijian.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.tourisain.weijian.data.database.entity.BlockEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BlockDao {

    /** 某篇笔记的全部块（按行号排） */
    @Query("SELECT * FROM blocks WHERE note_id = :noteId ORDER BY line_index ASC")
    suspend fun getByNote(noteId: String): List<BlockEntity>

    /** 按块 ID 取块 */
    @Query("SELECT * FROM blocks WHERE id = :blockId")
    suspend fun getById(blockId: String): BlockEntity?

    /** 某篇笔记里内容指纹匹配的块（选择器按需分配 ID 时用） */
    @Query("SELECT * FROM blocks WHERE note_id = :noteId AND content_hash = :hash ORDER BY line_index ASC")
    suspend fun getByHash(noteId: String, hash: String): List<BlockEntity>

    @Query("DELETE FROM blocks WHERE note_id = :noteId")
    suspend fun deleteByNote(noteId: String)

    @Query("DELETE FROM blocks WHERE id = :blockId")
    suspend fun deleteById(blockId: String)

    @Query("DELETE FROM blocks")
    suspend fun deleteAll()

    /** 全部块（备份用） */
    @Query("SELECT * FROM blocks")
    suspend fun getAllBlocksForSync(): List<BlockEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(blocks: List<BlockEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(block: BlockEntity)
}
