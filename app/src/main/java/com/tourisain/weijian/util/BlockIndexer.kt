package com.tourisain.weijian.util

import com.tourisain.weijian.data.database.entity.BlockEntity
import java.security.MessageDigest

/** 正文切出来的一段（行号 + 文本 + 指纹） */
data class BlockLine(
    val lineIndex: Int,
    val text: String,
    val contentHash: String
)

/** 重新索引的结果 */
data class ReindexResult(
    /** 新的块列表 */
    val blocks: List<BlockEntity>,
    /** 本轮没被复用、需要删掉的旧块 id */
    val removedIds: List<String>
)

/**
 * 块切分与 ID 对齐。
 *
 * 正文一改，行号就会漂移，块 ID 必须跟着内容走而不是跟着行号走，
 * 否则「引用了某一段」会在用户插入一行后指向错误的地方。
 * 做法是给每段算内容指纹（hash），重新索引时用指纹把旧 ID 认领回同一段内容；
 * 指纹相同但有多段时按行号就近配对，保证结果确定。
 *
 * 纯 Kotlin，无 Android 依赖，可直接单测。
 */
object BlockIndexer {

    /** 文本指纹：sha1 前 12 位十六进制 */
    fun hash(text: String): String {
        val md = MessageDigest.getInstance("SHA-1")
        val bytes = md.digest(text.toByteArray(Charsets.UTF_8))
        val sb = StringBuilder(12)
        for (i in 0 until 6) sb.append("%02x".format(bytes[i]))
        return sb.toString()
    }

    /** 把正文按行切分成块候选（空行也切，保留行号连续性） */
    fun split(content: String): List<BlockLine> =
        content.replace("\r\n", "\n").replace("\r", "\n").split("\n").mapIndexed { index, raw ->
            val text = raw.trim()
            BlockLine(lineIndex = index, text = text, contentHash = hash(text))
        }

    /** 新块 ID */
    fun newBlockId(): String =
        "blk_" + java.util.UUID.randomUUID().toString().replace("-", "").take(12)

    /**
     * 重新索引一篇笔记的块：尽量复用旧 ID，产出新块列表与要删掉的旧块。
     *
     * @param noteId 笔记 id
     * @param lines  新正文切出来的段
     * @param oldBlocks 该笔记原有的块
     */
    fun reindex(noteId: String, lines: List<BlockLine>, oldBlocks: List<BlockEntity>): ReindexResult {
        val used = HashSet<String>()
        val blocks = mutableListOf<BlockEntity>()

        for (line in lines) {
            // 同指纹的候选里取行号最接近的（还没被认领的）
            val candidate = oldBlocks
                .filter { it.contentHash == line.contentHash && !used.contains(it.id) }
                .minByOrNull { kotlin.math.abs(it.lineIndex - line.lineIndex) }

            val id = candidate?.id ?: newBlockId()
            candidate?.let { used.add(it.id) }
            blocks += BlockEntity(
                id = id,
                noteId = noteId,
                lineIndex = line.lineIndex,
                text = line.text,
                contentHash = line.contentHash
            )
        }

        val removed = oldBlocks.filter { !used.contains(it.id) }.map { it.id }
        return ReindexResult(blocks = blocks, removedIds = removed)
    }
}
