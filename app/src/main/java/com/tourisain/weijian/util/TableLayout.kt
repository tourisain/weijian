package com.tourisain.weijian.util

/**
 * 预览态表格的列宽估算。
 *
 * 表格要能横向滚动，就得知道每列要多宽；Compose 里用 `weight` 均分会把长内容挤成多行，
 * 所以这里按**内容实际占位**估算列宽（中日韩字符按全角算，ASCII 按半角算）。
 *
 * 纯函数，好测；渲染侧只负责把算出的宽度套上去。
 */
object TableLayout {

    /** 单列最小宽度（dp）：太窄会一个字一行 */
    const val MIN_COLUMN_DP = 72f

    /** 单列最大宽度（dp）：再宽就没必要了 */
    const val MAX_COLUMN_DP = 240f

    /** 一个全角字符的宽度（dp），对应 13sp 正文字号 */
    private const val UNIT_DP = 13f

    /**
     * 估算每列宽度（dp）。
     *
     * 列数按表头取；数据行里多出来的列忽略（渲染侧也是按表头对齐的）。
     */
    fun columnWidths(headers: List<String>, rows: List<List<String>>): List<Float> {
        if (headers.isEmpty()) return emptyList()
        val widths = FloatArray(headers.size)
        headers.forEachIndexed { i, header ->
            widths[i] = textUnits(header)
        }
        rows.forEach { row ->
            row.forEachIndexed { i, cell ->
                if (i < widths.size) {
                    val units = textUnits(cell)
                    if (units > widths[i]) widths[i] = units
                }
            }
        }
        return widths.map { (it + 1.2f) * UNIT_DP }.map { it.coerceIn(MIN_COLUMN_DP, MAX_COLUMN_DP) }
    }

    /** 文本占位宽度：全角字符算 1，半角算 0.55 */
    fun textUnits(text: String): Float {
        var units = 0f
        for (ch in text) {
            units += if (ch.code in 0x1100..0x11FF ||
                ch.code in 0x2E80..0xA4CF ||
                ch.code in 0xAC00..0xD7A3 ||
                ch.code in 0xF900..0xFAFF ||
                ch.code in 0xFE30..0xFE6F ||
                ch.code in 0xFF00..0xFF60 ||
                ch.code in 0xFFE0..0xFFE6
            ) 1f else 0.55f
        }
        return units
    }
}
