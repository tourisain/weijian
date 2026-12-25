package com.tourisain.weijian.util

import com.tourisain.weijian.data.database.entity.NoteEntity

/**
 * 笔记排序与分组。
 *
 * 参照 Now in Android 的做法（调研见方案文档 §2.12）：排序与分组**在内存里做**，
 * 不在 DAO 里拼动态 SQL —— 这样不动 Room 查询、不动 schema、零迁移风险，
 * 而且纯函数能用 JVM 单测守住。
 *
 * 微简原本有个 `note_sort_order` 偏好键但没有任何调用方（DAO 排序写死），
 * 本类把它真正接上。
 */
object NoteSorting {

    /** 排序方式 */
    enum class Order(val id: String) {
        /** 最近修改优先（默认） */
        MODIFIED_DESC("modified_desc"),

        /** 最近创建优先 */
        CREATED_DESC("created_desc"),

        /** 最早创建优先 */
        CREATED_ASC("created_asc"),

        /** 标题字典序 */
        TITLE_ASC("title_asc"),

        /** 标题倒序 */
        TITLE_DESC("title_desc");

        companion object {
            /** 由偏好里的字符串解析；认不出来时回落到默认 */
            fun from(id: String?): Order =
                entries.firstOrNull { it.id == id } ?: MODIFIED_DESC
        }
    }

    /**
     * 按指定方式排序。
     *
     * 置顶的笔记永远排在最前（与 DAO 现有的 `is_pinned DESC` 行为一致）。
     */
    fun sort(notes: List<NoteEntity>, order: Order): List<NoteEntity> =
        notes.sortedWith(
            compareByDescending<NoteEntity> { it.isPinned }.then(
                when (order) {
                    Order.MODIFIED_DESC -> compareByDescending { it.updatedAt }
                    Order.CREATED_DESC -> compareByDescending { it.createdAt }
                    Order.CREATED_ASC -> compareBy { it.createdAt }
                    Order.TITLE_ASC -> compareBy(String.CASE_INSENSITIVE_ORDER) { it.title }
                    Order.TITLE_DESC -> compareByDescending(String.CASE_INSENSITIVE_ORDER) { it.title }
                }
            )
        )

    /**
     * 分组：按「今天 / 昨天 / 更早」切分。
     *
     * 用**创建时间**分组（与首页现有分组一致），不是修改时间 —— 修改过的旧笔记
     * 不该因为今天改过就跳到「今天」组里。
     */
    fun groupByCreated(notes: List<NoteEntity>, now: Long): Map<Group, List<NoteEntity>> {
        val startOfToday = startOfDay(now)
        val startOfYesterday = startOfToday - DAY_MS
        val result = linkedMapOf<Group, MutableList<NoteEntity>>()
        notes.forEach { note ->
            val group = when {
                note.createdAt >= startOfToday -> Group.TODAY
                note.createdAt >= startOfYesterday -> Group.YESTERDAY
                else -> Group.EARLIER
            }
            result.getOrPut(group) { mutableListOf() } += note
        }
        return result
    }

    /**
     * 分组展示顺序。
     *
     * 分组本身按创建时间（新 → 旧），但用户选了「最早创建」时整体顺序就该反过来，
     * 否则「今天」组排在最前、组内却从早到晚，读起来是拧的。
     */
    fun groupOrder(order: Order): List<Group> =
        if (order == Order.CREATED_ASC) {
            listOf(Group.EARLIER, Group.YESTERDAY, Group.TODAY)
        } else {
            listOf(Group.TODAY, Group.YESTERDAY, Group.EARLIER)
        }

    /** 分组标识 */
    enum class Group { TODAY, YESTERDAY, EARLIER }

    /** 某天的起始时刻（本地时区） */
    fun startOfDay(timestamp: Long): Long {
        val cal = java.util.Calendar.getInstance()
        cal.timeInMillis = timestamp
        cal.set(java.util.Calendar.HOUR_OF_DAY, 0)
        cal.set(java.util.Calendar.MINUTE, 0)
        cal.set(java.util.Calendar.SECOND, 0)
        cal.set(java.util.Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    private const val DAY_MS = 24L * 60 * 60 * 1000
}
