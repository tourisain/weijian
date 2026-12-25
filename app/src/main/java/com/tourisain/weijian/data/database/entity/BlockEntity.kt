package com.tourisain.weijian.data.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * 块（block）—— 一篇笔记里的一个段落。
 *
 * 设计取舍（见方案 §6.1）：
 * - **块 ID 存这张表，不写进正文**。Logseq 用 `id:: uuid` 行标记每个 bullet，会污染纯文本文件；
 *   Obsidian 只在用户创建引用时才写 ID。微简走 Obsidian 这条路但更彻底——正文永远干净，
 *   导出的 .md 不带任何机器标记，别的 Markdown 工具 / AI 能直接读。
 * - 代价是需要一块「ID 对齐」逻辑：正文改了行会漂移，靠 [com.tourisain.weijian.util.BlockIndexer]
 *   的内容哈希 + 顺序配对把 ID 稳在原内容上。
 */
@Entity(
    tableName = "blocks",
    foreignKeys = [
        ForeignKey(
            entity = NoteEntity::class,
            parentColumns = ["id"],
            childColumns = ["note_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["note_id"], name = "idx_blocks_note"),
        Index(value = ["note_id", "content_hash"], name = "idx_blocks_hash")
    ]
)
data class BlockEntity(
    @PrimaryKey
    val id: String,
    @ColumnInfo(name = "note_id")
    val noteId: String,
    /** 在正文中的行号（0 起） */
    @ColumnInfo(name = "line_index")
    val lineIndex: Int,
    /** 块的纯文本（去首尾空白） */
    @ColumnInfo(name = "text")
    val text: String,
    /** 文本指纹，用于正文改动后把 ID 重新对齐到同一段内容 */
    @ColumnInfo(name = "content_hash")
    val contentHash: String
)
