package com.tourisain.weijian.data.repository

import com.tourisain.weijian.data.database.dao.BlockDao
import com.tourisain.weijian.data.database.dao.NoteDao
import com.tourisain.weijian.data.database.dao.NoteLinkDao
import com.tourisain.weijian.util.GraphLayout
import javax.inject.Inject
import javax.inject.Singleton

/** 关系图数据：节点 / 边 / 标题索引 */
data class GraphData(
    val nodes: List<GraphLayout.Node>,
    val edges: List<GraphLayout.Edge>,
    /** 节点 id → 显示文本 */
    val labels: Map<String, String>,
    /** 节点 id → 笔记 id（块节点指向所属笔记） */
    val noteIdOf: Map<String, String>,
    /** 节点 id → 块 id（仅块节点有；双击时定位到正文的那一段） */
    val blockIdOf: Map<String, String> = emptyMap(),
    /** 节点过多时被隐藏的数量（页头要提示"已聚焦"） */
    val hiddenCount: Int = 0
)

/**
 * 关系图数据源。
 *
 * 节点：每篇笔记一个节点；**只给被引用过的块**建节点（否则块数量远大于笔记，图会糊成一团）。
 * 边：笔记→笔记（整篇引用），笔记→块（块级引用）。
 */
@Singleton
class GraphRepository @Inject constructor(
    private val noteDao: NoteDao,
    private val noteLinkDao: NoteLinkDao,
    private val blockDao: BlockDao
) {

    suspend fun buildGraph(userId: String): GraphData {
        val notes = noteDao.getAllNotesSync(userId)
        val links = noteLinkDao.getResolvedLinks()
        val blocks = blockDao.getAllBlocksForSync().associateBy { it.id }

        val nodes = mutableListOf<GraphLayout.Node>()
        val nodeIds = mutableSetOf<String>()
        val labels = mutableMapOf<String, String>()
        val noteIdOf = mutableMapOf<String, String>()
        val blockIdOf = mutableMapOf<String, String>()
        val edges = mutableListOf<GraphLayout.Edge>()

        for (note in notes) {
            val id = "note:${note.id}"
            nodes += GraphLayout.Node(id = id, label = note.title, isNote = true)
            nodeIds += id
            labels[id] = note.title
            noteIdOf[id] = note.id
        }

        for (link in links) {
            val sourceId = "note:${link.sourceId}"
            if (sourceId !in nodeIds) continue

            val blockId = link.targetBlockId
            if (blockId != null) {
                val block = blocks[blockId] ?: continue
                // 块所属笔记已删除时不画这个块
                if ("note:${block.noteId}" !in nodeIds) continue
                val targetId = "block:$blockId"
                if (targetId !in nodeIds) {
                    nodes += GraphLayout.Node(id = targetId, label = block.text, isNote = false)
                    nodeIds += targetId
                    labels[targetId] = block.text
                    noteIdOf[targetId] = block.noteId
                    blockIdOf[targetId] = block.id
                }
                edges += GraphLayout.Edge(sourceId, targetId)
            } else {
                val targetNoteId = link.targetNoteId ?: continue
                val targetId = "note:$targetNoteId"
                if (targetId !in nodeIds) continue
                edges += GraphLayout.Edge(sourceId, targetId)
            }
        }

        // 节点太多时聚焦：保留连接数最多的那些（信息量最高），其余隐藏并在页头提示。
        // 不聚焦的话，斥力计算是 O(n²)，几百个节点就会让画布糊成一团还拖慢渲染。
        val hiddenCount = (nodes.size - MAX_NODES).coerceAtLeast(0)
        val degree = mutableMapOf<String, Int>()
        edges.forEach { e ->
            degree[e.from] = (degree[e.from] ?: 0) + 1
            degree[e.to] = (degree[e.to] ?: 0) + 1
        }
        val keptIds: Set<String> = if (hiddenCount > 0) {
            nodes.sortedByDescending { degree[it.id] ?: 0 }
                .take(MAX_NODES)
                .map { it.id }
                .toSet()
        } else {
            nodes.map { it.id }.toSet()
        }
        val visibleNodes = nodes.filter { it.id in keptIds }
        val visibleEdges = edges.filter { it.from in keptIds && it.to in keptIds }

        return GraphData(
            nodes = visibleNodes,
            edges = visibleEdges,
            labels = labels,
            noteIdOf = noteIdOf,
            blockIdOf = blockIdOf,
            hiddenCount = hiddenCount
        )
    }

    companion object {
        /** 画布最多容纳的节点数；超过就聚焦（保留连接最多的那些） */
        const val MAX_NODES = 500
    }
}
