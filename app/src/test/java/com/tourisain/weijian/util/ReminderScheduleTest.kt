package com.tourisain.weijian.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

/** 稍后提醒时刻计算的守卫 */
class ReminderScheduleTest {

    /** 构造一个本地时区的某天某时刻 */
    private fun at(year: Int, month: Int, day: Int, hour: Int, minute: Int): Long {
        val cal = Calendar.getInstance().apply {
            clear()
            set(year, month - 1, day, hour, minute, 0)
        }
        return cal.timeInMillis
    }

    @Test
    fun `稍后十分钟是加十分钟`() {
        val now = 1_700_000_000_000L
        assertEquals(now + 10 * 60 * 1000L, ReminderSchedule.snoozeTarget(now, ReminderSchedule.Snooze.TEN_MINUTES))
    }

    @Test
    fun `明天早上九点落在次日的九点`() {
        val now = at(2026, 11, 6, 14, 30)
        val target = ReminderSchedule.snoozeTarget(now, ReminderSchedule.Snooze.TOMORROW_MORNING)
        val cal = Calendar.getInstance().apply { timeInMillis = target }
        assertEquals(7, cal.get(Calendar.DAY_OF_MONTH))
        assertEquals(9, cal.get(Calendar.HOUR_OF_DAY))
        assertEquals(0, cal.get(Calendar.MINUTE))
    }

    @Test
    fun `早上八点时下一个九点就是今天`() {
        val now = at(2026, 11, 6, 8, 0)
        val target = ReminderSchedule.nextMorning(now, 9)
        val cal = Calendar.getInstance().apply { timeInMillis = target }
        assertEquals(6, cal.get(Calendar.DAY_OF_MONTH))
        assertEquals(9, cal.get(Calendar.HOUR_OF_DAY))
    }

    @Test
    fun `已过该时刻则顺延到明天`() {
        val now = at(2026, 11, 6, 10, 0)
        val target = ReminderSchedule.nextMorning(now, 9)
        val cal = Calendar.getInstance().apply { timeInMillis = target }
        assertEquals(7, cal.get(Calendar.DAY_OF_MONTH))
        assertEquals(9, cal.get(Calendar.HOUR_OF_DAY))
    }

    @Test
    fun `目标时刻一定晚于现在`() {
        val now = at(2026, 11, 6, 9, 0)   // 正好在九点整
        assertTrue(ReminderSchedule.nextMorning(now, 9) > now)
    }

    @Test
    fun `预设 id 可解析`() {
        assertEquals(
            ReminderSchedule.Snooze.TEN_MINUTES,
            ReminderSchedule.Snooze.from("ten_minutes")
        )
        assertEquals(
            ReminderSchedule.Snooze.TOMORROW_MORNING,
            ReminderSchedule.Snooze.from("tomorrow_morning")
        )
        assertNull(ReminderSchedule.Snooze.from("乱写的"))
        assertNull(ReminderSchedule.Snooze.from(null))
    }

    @Test
    fun `设置提醒的一分钟与一小时`() {
        val now = 1_700_000_000_000L
        assertEquals(
            now + 60 * 1000L,
            ReminderSchedule.presetTarget(now, ReminderSchedule.Preset.IN_1_MINUTE)
        )
        assertEquals(
            now + 60 * 60 * 1000L,
            ReminderSchedule.presetTarget(now, ReminderSchedule.Preset.IN_1_HOUR)
        )
    }

    @Test
    fun `今晚八点若已过则顺延到明天`() {
        val now = at(2026, 11, 6, 21, 0)   // 已过八点
        val target = ReminderSchedule.presetTarget(now, ReminderSchedule.Preset.TONIGHT)
        val cal = Calendar.getInstance().apply { timeInMillis = target }
        assertEquals(7, cal.get(Calendar.DAY_OF_MONTH))
        assertEquals(20, cal.get(Calendar.HOUR_OF_DAY))
    }

    @Test
    fun `晚上七点选今晚八点就是当天`() {
        val now = at(2026, 11, 6, 19, 0)
        val target = ReminderSchedule.presetTarget(now, ReminderSchedule.Preset.TONIGHT)
        val cal = Calendar.getInstance().apply { timeInMillis = target }
        assertEquals(6, cal.get(Calendar.DAY_OF_MONTH))
        assertEquals(20, cal.get(Calendar.HOUR_OF_DAY))
    }

    @Test
    fun `提醒预设 id 可解析`() {
        assertEquals(
            ReminderSchedule.Preset.TONIGHT,
            ReminderSchedule.Preset.from("tonight")
        )
        assertNull(ReminderSchedule.Preset.from("不存在"))
    }

    @Test
    fun `自定义时刻在未来就原样返回`() {
        val now = at(2026, 11, 6, 10, 0)
        // month 是 0 起（与 Calendar 一致）：10 = 十一月
        val target = ReminderSchedule.customTarget(now, 2026, 10, 6, 20, 30)
        assertEquals(at(2026, 11, 6, 20, 30), target)
    }

    @Test
    fun `自定义时刻已过则顺延到明天同一钟点`() {
        val now = at(2026, 11, 6, 21, 0)   // 今天 20:00 已过
        val target = ReminderSchedule.customTarget(now, 2026, 10, 6, 20, 0)
        assertEquals(at(2026, 11, 7, 20, 0), target)
    }

    @Test
    fun `选了过去的日期则顺延到下一个未来的同一钟点`() {
        val now = at(2026, 11, 6, 12, 0)   // 11-04 08:00 已过
        val target = ReminderSchedule.customTarget(now, 2026, 10, 4, 8, 0)
        val cal = Calendar.getInstance().apply { timeInMillis = target }
        assertEquals(7, cal.get(Calendar.DAY_OF_MONTH))
        assertEquals(8, cal.get(Calendar.HOUR_OF_DAY))
    }

    @Test
    fun `自定义时刻一定晚于现在`() {
        val now = at(2026, 11, 6, 9, 0)   // 正好在九点整
        assertTrue(ReminderSchedule.customTarget(now, 2026, 10, 6, 9, 0) > now)
    }
}
