package com.tourisain.weijian.data.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

/**
 * 笔记之间的双向链接。
 *
 * 来源：正文里形如 `[[目标标题]]` 的标记。目标允许暂不存在（先写链接再建笔记）。
 * - [sourceId]：发起链接的笔记 id
 * - [targetTitle]：链接里的原始标题（用于反查 + 未解析时展示）
 * - [targetNoteId]：已解析到的目标笔记 id（目标不存在或被重命名时为 null）
 * - [targetBlockId]：块级引用 `[[标题#^blk_xxx]]` 的目标块 id；整篇链接为 null
 */
@Entity(
    tableName = "note_links",
    indices = [
        Index(value = ["source_id"], name = "idx_note_links_source"),
        Index(value = ["target_title"], name = "idx_note_links_target_title"),
        Index(value = ["target_note_id"], name = "idx_note_links_target_id"),
        Index(value = ["target_block_id"], name = "idx_note_links_target_block")
    ]
)
data class NoteLinkEntity(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    @ColumnInfo(name = "source_id")
    val sourceId: String,
    @ColumnInfo(name = "target_title")
    val targetTitle: String,
    @ColumnInfo(name = "target_note_id")
    val targetNoteId: String? = null,
    @ColumnInfo(name = "target_block_id")
    val targetBlockId: String? = null,
    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis()
)
