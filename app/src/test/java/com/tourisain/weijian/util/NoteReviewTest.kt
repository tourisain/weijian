package com.tourisain.weijian.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class NoteReviewTest {

    private fun dayMillisAgo(now: Long, days: Int): Long {
        val c = Calendar.getInstance().apply {
            timeInMillis = now
            add(Calendar.DAY_OF_YEAR, -days)
        }
        return c.timeInMillis
    }

    @Test
    fun `同一天判定走本地自然日`() {
        val now = System.currentTimeMillis()
        val sameDay = dayMillisAgo(now, 0)
        assertTrue(NoteReview.isSameDay(now, sameDay))
        assertFalse(NoteReview.isSameDay(now, dayMillisAgo(now, 1)))
    }

    @Test
    fun `今天与近七天近三十天的计数`() {
        val now = System.currentTimeMillis()
        val ts = listOf(
            now,                       // 今天
            dayMillisAgo(now, 3),      // 近 7 天
            dayMillisAgo(now, 20),     // 近 30 天
            dayMillisAgo(now, 90),     // 更早
            now - 1000                // 今天内、1 秒前
        )
        val s = NoteReview.summarize(ts, listOf(10, 20, 30, 40, 50), now)
        assertEquals(2, s.todayCount)
        assertEquals(3, s.weekCount)
        assertEquals(4, s.monthCount)
        assertEquals(60, s.todayWords)
        assertEquals(150, s.totalWords)
    }

    @Test
    fun `未来时间不计入任何窗口`() {
        val now = System.currentTimeMillis()
        val future = now + 60_000
        val s = NoteReview.summarize(listOf(future), listOf(10), now)
        assertEquals(0, s.todayCount)
        assertEquals(0, s.weekCount)
        assertEquals(0, s.monthCount)
    }

    @Test
    fun `字数缺失时按零算`() {
        val now = System.currentTimeMillis()
        val s = NoteReview.summarize(listOf(now), emptyList(), now)
        assertEquals(1, s.todayCount)
        assertEquals(0, s.todayWords)
        assertEquals(0, s.totalWords)
    }

    // ── 连续记录天数（打卡）────────────────────────────────────────

    @Test
    fun `连续记录天数：今天和昨天都写了算两天`() {
        val now = System.currentTimeMillis()
        val streak = NoteReview.streak(listOf(now, dayMillisAgo(now, 1)), now)
        assertEquals(2, streak)
    }

    @Test
    fun `今天还没写不算断：从昨天起算`() {
        val now = System.currentTimeMillis()
        // 只写了昨天 → 连续 1 天（今天还没写不算断）
        assertEquals(1, NoteReview.streak(listOf(dayMillisAgo(now, 1)), now))
    }

    @Test
    fun `中间断了一天就断开`() {
        val now = System.currentTimeMillis()
        // 今天、昨天、前天写了，但第 3 天没写 → 连续 3 天
        val streak = NoteReview.streak(
            listOf(now, dayMillisAgo(now, 1), dayMillisAgo(now, 2), dayMillisAgo(now, 4)),
            now
        )
        assertEquals(3, streak)
    }

    @Test
    fun `没有记录时连续天数为零`() {
        assertEquals(0, NoteReview.streak(emptyList(), System.currentTimeMillis()))
    }

    @Test
    fun `未来时间不计入连续天数`() {
        val now = System.currentTimeMillis()
        assertEquals(0, NoteReview.streak(listOf(now + 60_000), now))
    }

    // ── 那年今日 ─────────────────────────────────────────────────

    @Test
    fun `那年今日：往年同月同日才命中`() {
        val now = System.currentTimeMillis()
        val lastYear = sameMonthDayYearsAgo(now, 1)
        val twoYearsAgo = sameMonthDayYearsAgo(now, 2)
        val hit = NoteReview.onThisDay(listOf(lastYear, twoYearsAgo, now, dayMillisAgo(now, 3)), now)
        // 今年的今天不算「那年」；3 天前也不算
        assertEquals(2, hit.size)
        assertTrue(hit.contains(lastYear))
        assertTrue(hit.contains(twoYearsAgo))
    }

    @Test
    fun `那年今日：没有往年记录时为空`() {
        assertTrue(NoteReview.onThisDay(listOf(System.currentTimeMillis()), System.currentTimeMillis()).isEmpty())
    }

    // ── 阅读时长与体量 ────────────────────────────────────────────

    @Test
    fun `阅读时长按每分钟三百字向上取整`() {
        assertEquals(0, NoteReview.readingMinutes(0))
        assertEquals(1, NoteReview.readingMinutes(1))
        assertEquals(1, NoteReview.readingMinutes(300))
        assertEquals(2, NoteReview.readingMinutes(301))
        assertEquals(4, NoteReview.readingMinutes(1200))
        assertEquals(5, NoteReview.readingMinutes(1201))
    }

    @Test
    fun `段落数按空行分隔 图片数按 markdown 语法`() {
        assertEquals(2, NoteReview.paragraphCount("第一段\n\n第二段\n"))
        assertEquals(1, NoteReview.paragraphCount("只有一段"))
        assertEquals(0, NoteReview.paragraphCount("   \n\n"))
        assertEquals(2, NoteReview.imageCount("![甲](a.png) 正文 ![乙](b.png)"))
        assertEquals(0, NoteReview.imageCount("[不是图片](a.png)"))
    }

    /** 往前 n 年的同月同日（本地时区） */
    private fun sameMonthDayYearsAgo(now: Long, years: Int): Long {
        val c = Calendar.getInstance().apply {
            timeInMillis = now
            add(Calendar.YEAR, -years)
        }
        return c.timeInMillis
    }
}
