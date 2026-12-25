package com.tourisain.weijian.data.repository

import com.tourisain.weijian.data.database.dao.BlockDao
import com.tourisain.weijian.data.database.dao.NoteDao
import com.tourisain.weijian.data.database.dao.NoteLinkDao
import com.tourisain.weijian.data.database.entity.NoteEntity
import com.tourisain.weijian.data.database.entity.NoteLinkEntity
import com.tourisain.weijian.util.NoteLinkParser
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 双向链接仓储。
 *
 * 保存笔记时重建该笔记发出的链接，并把能匹配到目标笔记的链接解析成 targetNoteId。
 */
@Singleton
class NoteLinkRepository @Inject constructor(
    private val noteLinkDao: NoteLinkDao,
    private val noteDao: NoteDao,
    private val blockDao: BlockDao
) {
    /** 某篇笔记发出的链接 */
    fun getOutgoingLinks(sourceId: String): Flow<List<NoteLinkEntity>> = noteLinkDao.getOutgoingLinks(sourceId)

    /** 指向某篇笔记的链接（反链） */
    fun getIncomingLinks(targetId: String, targetTitle: String): Flow<List<NoteLinkEntity>> =
        noteLinkDao.getIncomingLinks(targetId, targetTitle)

    /** 引用了某篇笔记的其它笔记 id */
    fun getBacklinkSourceIds(targetId: String, targetTitle: String): Flow<List<String>> =
        noteLinkDao.getBacklinkSourceIds(targetId, targetTitle)

    /**
     * 重建某篇笔记的链接集合。
     * 正文里没有链接则清空；有链接则按目标标题解析到具体笔记（找不到就留空，等目标笔记被创建后再解析）。
     * 块级引用 `[[标题#^blk_xxx]]` 的目标笔记以块 id 所属笔记为准（比标题可靠，标题改名也不受影响）。
     */
    suspend fun rebuildLinksForNote(note: NoteEntity) {
        val parsed = NoteLinkParser.parse(note.content)
        noteLinkDao.deleteBySource(note.id)
        if (parsed.isEmpty()) return

        val byTitle = noteDao.getAllNotesSync(note.userId)
            .filter { it.id != note.id }
            .groupBy { it.title.trim().lowercase() }

        val links = parsed.map { p ->
            val blockId = p.blockId
            val targetNoteId = blockId?.let { blockDao.getById(it)?.noteId }
                ?: byTitle[p.title.trim().lowercase()]?.firstOrNull()?.id
            NoteLinkEntity(
                sourceId = note.id,
                targetTitle = p.title.trim(),
                targetNoteId = targetNoteId,
                targetBlockId = blockId
            )
        }
        noteLinkDao.insertAll(links)
    }

    /**
     * 标题改名后重新解析：把指向「新标题」的链接补上 targetNoteId，
     * 并把目标已不存在的出链置空，等目标重建时再解析。
     */
    suspend fun resolveLinksAfterRename(target: NoteEntity) {
        val incoming = noteLinkDao.getIncomingLinks(target.id, target.title).first()
        incoming.forEach { link ->
            if (link.targetNoteId == null) {
                noteLinkDao.insert(link.copy(targetNoteId = target.id))
            }
        }
        val outgoing = noteLinkDao.getOutgoingLinks(target.id).first()
        outgoing.forEach { link ->
            val resolvedId = link.targetNoteId ?: return@forEach
            if (noteDao.getNoteById(resolvedId, target.userId) == null) {
                noteLinkDao.insert(link.copy(targetNoteId = null))
            }
        }
    }
}
