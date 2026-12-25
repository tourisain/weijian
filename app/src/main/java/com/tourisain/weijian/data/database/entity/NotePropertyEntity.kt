package com.tourisain.weijian.data.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

/**
 * 笔记属性（类型化字段）。
 *
 * 一条笔记可以有任意多个属性，每个属性是「键 + 类型 + 值」。
 * 属性存在库里而不写进正文 —— 与块 ID 同一决策：正文保持干净可导出。
 *
 * @property valueType text / date / select（多选用逗号分隔的多个值）
 * @property options 单选/多选的候选项，逗号分隔
 */
@Entity(
    tableName = "note_properties",
    foreignKeys = [
        ForeignKey(
            entity = NoteEntity::class,
            parentColumns = ["id"],
            childColumns = ["note_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["note_id"], name = "idx_note_properties_note")]
)
data class NotePropertyEntity(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    @ColumnInfo(name = "note_id")
    val noteId: String,
    /** 属性名（如「状态」「截止」「负责人」） */
    @ColumnInfo(name = "key")
    val key: String,
    @ColumnInfo(name = "value")
    val value: String,
    /** text / date / select */
    @ColumnInfo(name = "value_type")
    val valueType: String = VALUE_TYPE_TEXT,
    /** 单选/多选的候选项，逗号分隔 */
    @ColumnInfo(name = "options")
    val options: String = "",
    @ColumnInfo(name = "sort_order")
    val sortOrder: Int = 0,
    @ColumnInfo(name = "updated_at")
    val updatedAt: Long = System.currentTimeMillis()
) {
    companion object {
        const val VALUE_TYPE_TEXT = "text"
        const val VALUE_TYPE_DATE = "date"
        const val VALUE_TYPE_SELECT = "select"
    }
}
