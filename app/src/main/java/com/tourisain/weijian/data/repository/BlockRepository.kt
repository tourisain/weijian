package com.tourisain.weijian.data.repository

import com.tourisain.weijian.data.database.dao.BlockDao
import com.tourisain.weijian.data.database.entity.BlockEntity
import com.tourisain.weijian.util.BlockIndexer
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 块仓储。
 *
 * 块 = 笔记里的一个段落。块 id 存在库里而不是正文里，正文因此保持干净
 * （导出的 .md 不带任何机器标记）。正文改动后靠内容指纹把 id 重新对齐到同一段内容。
 */
@Singleton
class BlockRepository @Inject constructor(
    private val blockDao: BlockDao
) {

    /** 某篇笔记的全部块 */
    suspend fun getBlocks(noteId: String): List<BlockEntity> = blockDao.getByNote(noteId)

    /** 按块 id 取块 */
    suspend fun getBlock(blockId: String): BlockEntity? = blockDao.getById(blockId)

    /**
     * 重建某篇笔记的块：内容没变的段落沿用旧 id，新增的拿新 id，消失的删掉。
     * 保存笔记时调用。
     */
    suspend fun rebuildBlocks(noteId: String, content: String) {
        val old = blockDao.getByNote(noteId)
        val result = BlockIndexer.reindex(noteId, BlockIndexer.split(content), old)
        result.removedIds.forEach { blockDao.deleteById(it) }
        if (result.blocks.isNotEmpty()) blockDao.insertAll(result.blocks)
    }

    /**
     * 给某一段文字拿一个块 id：已有同内容的块就复用，没有就分配一个新的。
     * 选择器里选中一段时用。
     */
    suspend fun ensureBlock(noteId: String, lineIndex: Int, text: String): String {
        val hash = BlockIndexer.hash(text)
        val existing = blockDao.getByHash(noteId, hash).firstOrNull { it.text == text }
        if (existing != null) return existing.id
        val id = BlockIndexer.newBlockId()
        blockDao.insert(
            BlockEntity(
                id = id,
                noteId = noteId,
                lineIndex = lineIndex,
                text = text,
                contentHash = hash
            )
        )
        return id
    }

    /** 在某篇笔记里按文字找块（选择器里定位已存在的块） */
    suspend fun findBlock(noteId: String, text: String): BlockEntity? {
        val hash = BlockIndexer.hash(text)
        return blockDao.getByHash(noteId, hash).firstOrNull { it.text == text }
    }
}
