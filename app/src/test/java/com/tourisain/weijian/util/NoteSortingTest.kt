package com.tourisain.weijian.util

import com.tourisain.weijian.data.database.entity.NoteEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** 笔记排序与分组的守卫 */
class NoteSortingTest {

    private fun note(
        id: String,
        title: String = "标题",
        createdAt: Long = 0L,
        updatedAt: Long = 0L,
        pinned: Boolean = false
    ) = NoteEntity(
        id = id,
        userId = "u1",
        title = title,
        content = "",
        color = "#FFFFFF",
        createdAt = createdAt,
        updatedAt = updatedAt,
        isPinned = pinned
    )

    private val notes = listOf(
        note("a", title = "B", createdAt = 100, updatedAt = 300),
        note("b", title = "A", createdAt = 200, updatedAt = 100),
        note("c", title = "C", createdAt = 300, updatedAt = 200)
    )

    @Test
    fun `按修改时间倒序`() {
        val sorted = NoteSorting.sort(notes, NoteSorting.Order.MODIFIED_DESC)
        assertEquals(listOf("a", "c", "b"), sorted.map { it.id })
    }

    @Test
    fun `按创建时间倒序与正序`() {
        assertEquals(
            listOf("c", "b", "a"),
            NoteSorting.sort(notes, NoteSorting.Order.CREATED_DESC).map { it.id }
        )
        assertEquals(
            listOf("a", "b", "c"),
            NoteSorting.sort(notes, NoteSorting.Order.CREATED_ASC).map { it.id }
        )
    }

    @Test
    fun `按标题排序不区分大小写`() {
        assertEquals(
            listOf("b", "a", "c"),
            NoteSorting.sort(notes, NoteSorting.Order.TITLE_ASC).map { it.id }
        )
        assertEquals(
            listOf("c", "a", "b"),
            NoteSorting.sort(notes, NoteSorting.Order.TITLE_DESC).map { it.id }
        )
    }

    @Test
    fun `置顶的笔记永远在最前`() {
        val withPinned = notes + note("p", title = "Z", pinned = true)
        val sorted = NoteSorting.sort(withPinned, NoteSorting.Order.TITLE_ASC)
        assertEquals("p", sorted.first().id)
    }

    @Test
    fun `偏好字符串解析`() {
        assertEquals(NoteSorting.Order.CREATED_ASC, NoteSorting.Order.from("created_asc"))
        assertEquals(NoteSorting.Order.MODIFIED_DESC, NoteSorting.Order.from("modified_desc"))
        // 认不出来的值回落到默认
        assertEquals(NoteSorting.Order.MODIFIED_DESC, NoteSorting.Order.from("乱写的"))
        assertEquals(NoteSorting.Order.MODIFIED_DESC, NoteSorting.Order.from(null))
    }

    @Test
    fun `按创建时间分组为今天昨天更早`() {
        val now = 1_700_000_000_000L
        val todayStart = NoteSorting.startOfDay(now)
        val yesterdayStart = todayStart - 24L * 60 * 60 * 1000
        val list = listOf(
            note("t", createdAt = todayStart + 1000),
            note("y", createdAt = yesterdayStart + 1000),
            note("e", createdAt = yesterdayStart - 1000)
        )
        val groups = NoteSorting.groupByCreated(list, now)
        assertEquals(listOf("t"), groups[NoteSorting.Group.TODAY]?.map { it.id })
        assertEquals(listOf("y"), groups[NoteSorting.Group.YESTERDAY]?.map { it.id })
        assertEquals(listOf("e"), groups[NoteSorting.Group.EARLIER]?.map { it.id })
    }

    @Test
    fun `分组用创建时间而不是修改时间`() {
        val now = 1_700_000_000_000L
        val todayStart = NoteSorting.startOfDay(now)
        // 创建于很久之前、但今天改过 —— 不该落进「今天」组
        val old = note("old", createdAt = todayStart - 10 * 24L * 60 * 60 * 1000, updatedAt = todayStart + 500)
        val groups = NoteSorting.groupByCreated(listOf(old), now)
        assertTrue(groups[NoteSorting.Group.EARLIER]?.isNotEmpty() == true)
        assertTrue(groups[NoteSorting.Group.TODAY] == null)
    }

    @Test
    fun `空列表分组为空`() {
        assertTrue(NoteSorting.groupByCreated(emptyList(), 0L).isEmpty())
    }

    @Test
    fun `默认分组顺序是新到旧`() {
        assertEquals(
            listOf(
                NoteSorting.Group.TODAY,
                NoteSorting.Group.YESTERDAY,
                NoteSorting.Group.EARLIER
            ),
            NoteSorting.groupOrder(NoteSorting.Order.MODIFIED_DESC)
        )
    }

    @Test
    fun `选最早创建时分组顺序反过来`() {
        // 否则「今天」组排在最前、组内却从早到晚，读起来是拧的
        assertEquals(
            listOf(
                NoteSorting.Group.EARLIER,
                NoteSorting.Group.YESTERDAY,
                NoteSorting.Group.TODAY
            ),
            NoteSorting.groupOrder(NoteSorting.Order.CREATED_ASC)
        )
    }
}
