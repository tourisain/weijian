package com.tourisain.weijian.util

import java.util.Calendar
import kotlin.math.ceil
import kotlin.math.max

/**
 * 笔记回顾的统计口径。
 *
 * 分桶按「最后修改时间」：今天（同一天）/ 近 7 天 / 近 30 天。
 * 单独抽成纯函数是为了把跨天、跨月的边界固定住 —— 这类口径最容易悄悄算错。
 */
object NoteReview {

    const val WEEK_DAYS = 7
    const val MONTH_DAYS = 30

    data class Summary(
        val todayCount: Int,
        val weekCount: Int,
        val monthCount: Int,
        val todayWords: Int,
        val totalWords: Int
    )

    /**
     * @param updatedAt 每篇笔记的最后修改时间戳
     * @param words 每篇笔记的字数（与 updatedAt 一一对应）
     * @param now 参照时刻
     */
    fun summarize(updatedAt: List<Long>, words: List<Int>, now: Long): Summary {
        var todayCount = 0
        var weekCount = 0
        var monthCount = 0
        var todayWords = 0
        var totalWords = 0
        updatedAt.forEachIndexed { i, ts ->
            val w = words.getOrElse(i) { 0 }
            totalWords += w
            // 未来时间戳（时钟回拨 / 导入数据时间异常）不算今天
            if (ts <= now && isSameDay(ts, now)) {
                todayCount++
                todayWords += w
            }
            val age = now - ts
            if (age in 0..WEEK_DAYS * DAY_MS) weekCount++
            if (age in 0..MONTH_DAYS * DAY_MS) monthCount++
        }
        return Summary(todayCount, weekCount, monthCount, todayWords, totalWords)
    }

    /** 两个时间戳是否落在同一个自然日（按本地时区） */
    fun isSameDay(a: Long, b: Long): Boolean {
        val ca = Calendar.getInstance().apply { timeInMillis = a }
        val cb = Calendar.getInstance().apply { timeInMillis = b }
        return ca.get(Calendar.YEAR) == cb.get(Calendar.YEAR) &&
            ca.get(Calendar.DAY_OF_YEAR) == cb.get(Calendar.DAY_OF_YEAR)
    }

    /**
     * 连续记录天数（打卡）。
     *
     * 口径：以「有笔记的自然日」为单位往前数连续的天数。
     * **今天还没写不算断** —— 从昨天起算，写了今天就接上（免得早上还没写就显示断签）。
     */
    fun streak(createdAt: List<Long>, now: Long): Int {
        val days = createdAt.asSequence()
            .filter { it <= now }
            .map { localDayIndex(it) }
            .toSet()
        if (days.isEmpty()) return 0
        var cursor = localDayIndex(now)
        if (cursor !in days) cursor--
        var count = 0
        while (cursor in days) {
            count++
            cursor--
        }
        return count
    }

    /**
     * 那年今日：往年**同月同日**写下的笔记（按本地时区），新的在前。
     *
     * 只收往年（今年今天的笔记不算「那年」），未来时间戳不算。
     * 2 月 29 日只会命中闰年 —— 那正是「那年今日」该有的结果。
     */
    fun onThisDay(createdAt: List<Long>, now: Long): List<Long> {
        val c = Calendar.getInstance().apply { timeInMillis = now }
        val month = c.get(Calendar.MONTH)
        val day = c.get(Calendar.DAY_OF_MONTH)
        val year = c.get(Calendar.YEAR)
        return createdAt.asSequence()
            .filter { ts ->
                if (ts >= now) return@filter false
                val d = Calendar.getInstance().apply { timeInMillis = ts }
                d.get(Calendar.MONTH) == month &&
                    d.get(Calendar.DAY_OF_MONTH) == day &&
                    d.get(Calendar.YEAR) < year
            }
            .sortedDescending()
            .toList()
    }

    /** 阅读时长：按字数折算成分钟（中文阅读速度约 300–500 字/分，取 300）。 */
    fun readingMinutes(words: Int): Int =
        if (words <= 0) 0 else max(1, ceil(words / 300.0).toInt())

    /** 正文段落数：空行分隔的非空段落。 */
    fun paragraphCount(text: String): Int {
        var count = 0
        var inParagraph = false
        text.split("\n").forEach { line ->
            if (line.isBlank()) {
                inParagraph = false
            } else if (!inParagraph) {
                count++
                inParagraph = true
            }
        }
        return count
    }

    /** 正文里的图片数（Markdown 图片语法 `![说明](地址)`）。 */
    fun imageCount(text: String): Int = IMAGE_PATTERN.findAll(text).count()

    private val IMAGE_PATTERN = Regex("""!\[[^]]*]\([^)]*\)""")

    /** 本地自然日的序号（连续两天正好差 1，跨月跨年也对得上） */
    private fun localDayIndex(ts: Long): Int {
        val offset = java.util.TimeZone.getDefault().getOffset(ts)
        return Math.floorDiv(ts + offset, DAY_MS).toInt()
    }

    private const val DAY_MS = 24L * 60 * 60 * 1000
}
