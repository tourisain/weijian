package com.tourisain.weijian.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.tourisain.weijian.data.database.entity.NotePropertyEntity

@Dao
interface NotePropertyDao {

    @Query("SELECT * FROM note_properties WHERE note_id = :noteId ORDER BY sort_order ASC, updated_at ASC")
    suspend fun getForNoteSync(noteId: String): List<NotePropertyEntity>

    /** 全部属性（备份用） */
    @Query("SELECT * FROM note_properties")
    suspend fun getAllForSync(): List<NotePropertyEntity>

    @Query("DELETE FROM note_properties WHERE note_id = :noteId")
    suspend fun deleteByNote(noteId: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(property: NotePropertyEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(properties: List<NotePropertyEntity>)

    @Query("DELETE FROM note_properties")
    suspend fun deleteAll()
}
