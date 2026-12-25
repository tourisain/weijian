package com.tourisain.weijian.util

/**
 * 「多久没备份」的判定与文案（纯函数，可单测）。
 *
 * 为什么要做这个：应用宝上有道云笔记 2194.8 万下载，评论区排第一的却是
 * 「丢失了8篇笔记…要不是今天复盘最近这8天的笔记，会丢失更多」。
 * 「有几份备份」是功能，「多久没备份」才是**能唤起行动的信息**。
 */
object BackupFreshness {

    /** 超过这个天数没备份就该提醒了 */
    const val STALE_DAYS = 7

    private const val MILLIS_PER_DAY = 24L * 60 * 60 * 1000

    /**
     * 距上次备份多少天。
     *
     * @param lastBackupAt 上次备份时间（毫秒）；0 表示从未备份
     * @param now 当前时间（毫秒）
     * @return 天数；从未备份返回 -1
     */
    fun daysSince(lastBackupAt: Long, now: Long): Int {
        if (lastBackupAt <= 0L) return -1
        val diff = now - lastBackupAt
        if (diff <= 0L) return 0
        return (diff / MILLIS_PER_DAY).toInt()
    }

    /** 是否该提醒用户去备份 */
    fun isStale(lastBackupAt: Long, now: Long): Boolean {
        val days = daysSince(lastBackupAt, now)
        // 从未备份（-1）也要提醒；超过阈值也要
        return days < 0 || days >= STALE_DAYS
    }

    /**
     * 上次备份的状态（UI 层据此选文案，避免在纯函数里塞多语言字符串）。
     */
    enum class State { NEVER, TODAY, YESTERDAY, DAYS_AGO }

    /** 上次备份的状态 */
    fun state(lastBackupAt: Long, now: Long): State {
        val days = daysSince(lastBackupAt, now)
        return when {
            days < 0 -> State.NEVER
            days == 0 -> State.TODAY
            days == 1 -> State.YESTERDAY
            else -> State.DAYS_AGO
        }
    }

    /** 距上次备份的天数（供 UI 显示「N 天前」）；从未备份返回 -1 */
    fun daysForDisplay(lastBackupAt: Long, now: Long): Int = daysSince(lastBackupAt, now)
}
