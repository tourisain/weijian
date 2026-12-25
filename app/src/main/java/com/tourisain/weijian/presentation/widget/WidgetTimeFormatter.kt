package com.tourisain.weijian.presentation.widget

/**
 * 桌面小组件用的相对时间（纯函数，可单测，不依赖 Android）。
 *
 * 小组件行只显示一行时间，宽度有限，绝对时间（「2026年11月7日」）放不下，
 * 所以按「今天 / 昨天 / N 天前 / 更早」分级。
 *
 * 参照应用宝同类产品的实际写法（朝暮计划、滴答清单的卡片都用相对时间），
 * 但只保留四个层级 —— 桌面卡片没有空间也没有必要做更细的分级。
 */
object WidgetTimeFormatter {

    private const val MILLIS_PER_DAY = 24L * 60 * 60 * 1000

    /**
     * @param timestamp 笔记创建时间（毫秒）
     * @param now 当前时间（毫秒），传入以便测试
     * @return 相对时间文案
     */
    fun format(timestamp: Long, now: Long): String {
        if (timestamp <= 0L) return ""
        val diff = now - timestamp
        // 未来时间戳（时钟回拨、设备改期）不显示负数
        if (diff < 0) return ""
        val days = diff / MILLIS_PER_DAY
        return when {
            days <= 0L -> "今天"
            days == 1L -> "昨天"
            days < 7L -> "${days}天前"
            else -> {
                val months = days / 30
                if (months >= 1) "${months}个月前" else "${days}天前"
            }
        }
    }
}
