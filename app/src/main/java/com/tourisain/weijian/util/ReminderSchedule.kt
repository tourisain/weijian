package com.tourisain.weijian.util

import java.util.Calendar

/**
 * 提醒的「稍后提醒」时刻计算。
 *
 * 参照 Tasks.org 把 snooze 当作提醒产品的一等公民（调研见方案文档 §2.12）：
 * 通知上直接给「稍后 10 分钟 / 明天 9:00」，点一下就重新排期，不用进 App。
 *
 * 纯函数（不碰 Android），时间算完由 [ReminderManager] 负责排期。
 */
object ReminderSchedule {

    /** 稍后提醒的预设档位 */
    enum class Snooze(val id: String) {
        /** 10 分钟后 */
        TEN_MINUTES("ten_minutes"),

        /** 明天早上 9:00 */
        TOMORROW_MORNING("tomorrow_morning");

        companion object {
            /** 由 id 解析；认不出来返回 null（不排期，避免排到错误的时间） */
            fun from(id: String?): Snooze? = entries.firstOrNull { it.id == id }
        }
    }

    /** 明天早上的时刻（本地时区） */
    const val MORNING_HOUR = 9

    /** 今晚的时刻（本地时区） */
    const val EVENING_HOUR = 20

    /**
     * 设置提醒时的可选预设。
     *
     * 只给几个常用档位，不做完整的日期时间选择器 —— 那是另一个量级的交互。
     */
    enum class Preset(val id: String) {
        /** 1 分钟后（测试与「马上提醒」用） */
        IN_1_MINUTE("in_1_minute"),

        /** 1 小时后 */
        IN_1_HOUR("in_1_hour"),

        /** 今晚 20:00 */
        TONIGHT("tonight"),

        /** 明天 9:00 */
        TOMORROW_MORNING("tomorrow_morning");

        companion object {
            fun from(id: String?): Preset? = entries.firstOrNull { it.id == id }
        }
    }

    /**
     * 设置提醒的目标时刻。
     *
     * 「今晚 20:00」若今天已过该时刻，则顺延到明天 —— 用户点这个档位时
     * 想要的是「今天晚上」，但如果已经是晚上九点，他要的是明天晚上。
     */
    fun presetTarget(now: Long, preset: Preset): Long = when (preset) {
        Preset.IN_1_MINUTE -> now + 60 * 1000L
        Preset.IN_1_HOUR -> now + 60 * 60 * 1000L
        Preset.TONIGHT -> nextAt(now, EVENING_HOUR)
        Preset.TOMORROW_MORNING -> nextAt(now, MORNING_HOUR)
    }

    /**
     * 下一个「本地时区的某 hour:00」。
     *
     * 今天该时刻还没到就用今天的，否则用明天的。
     */
    fun nextAt(now: Long, hourOfDay: Int): Long {
        val cal = Calendar.getInstance().apply {
            timeInMillis = now
            set(Calendar.HOUR_OF_DAY, hourOfDay)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (cal.timeInMillis <= now) {
            cal.add(Calendar.DAY_OF_YEAR, 1)
        }
        return cal.timeInMillis
    }

    /**
     * 自定义提醒时刻。
     *
     * 用户选定的时刻若已经过去，顺延到该钟点的下一个未来时刻 ——
     * 不顺延的话闹钟管理器会直接忽略过去的时刻（`scheduleReminder` 里 `time <= now` 就返回），
     * 用户设了提醒却永远不响。
     *
     * @param now 当前时刻
     * @param month 月份，0 起（与 Calendar 一致）
     */
    fun customTarget(
        now: Long,
        year: Int,
        month: Int,
        day: Int,
        hour: Int,
        minute: Int
    ): Long {
        val cal = Calendar.getInstance().apply {
            clear()
            set(year, month, day, hour, minute, 0)
        }
        while (cal.timeInMillis <= now) cal.add(Calendar.DAY_OF_YEAR, 1)
        return cal.timeInMillis
    }

    /**
     * 稍后提醒的目标时刻。
     *
     * @param now 当前时刻
     * @param snooze 预设档位
     * @return 目标时刻（毫秒）
     */
    fun snoozeTarget(now: Long, snooze: Snooze): Long = when (snooze) {
        Snooze.TEN_MINUTES -> now + 10 * 60 * 1000L
        Snooze.TOMORROW_MORNING -> nextMorning(now, MORNING_HOUR)
    }

    /**
     * 下一个「本地时区的某 hour:00」。
     *
     * 今天该时刻还没到就用今天的，否则用明天的 —— 这样「明天 9:00」在早上 8 点
     * 和晚上 10 点算出来都是「下一个 9:00」，符合直觉。
     */
    fun nextMorning(now: Long, hourOfDay: Int): Long = nextAt(now, hourOfDay)
}
