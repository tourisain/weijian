package com.tourisain.weijian.data.repository

import com.tourisain.weijian.data.database.dao.NotePropertyDao
import com.tourisain.weijian.data.database.entity.NotePropertyEntity
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 笔记属性仓储。
 *
 * 属性是「键 + 类型 + 值」的集合，存在库里而不是写进正文（正文保持干净可导出）。
 */
@Singleton
class NotePropertyRepository @Inject constructor(
    private val notePropertyDao: NotePropertyDao
) {

    /** 新增或覆盖一个属性（同键覆盖，避免出现两个同名属性） */
    suspend fun saveProperty(property: NotePropertyEntity) {
        val existing = notePropertyDao.getForNoteSync(property.noteId)
            .firstOrNull { it.key == property.key && it.id != property.id }
        notePropertyDao.insert(property.copy(id = existing?.id ?: property.id))
    }

    /** 永久删除笔记时清掉它的属性 */
    suspend fun deleteByNote(noteId: String) {
        notePropertyDao.deleteByNote(noteId)
    }
}
