package com.tourisain.weijian.util

/**
 * 行级文本 diff：比较两个版本，输出可并排展示的行。
 *
 * 参照 vscode-trilium-extension 的 Compare 弹窗（调研见方案文档 §2.11）：
 * 左侧旧版只读、右侧现稿可编辑，能一眼看出「改了哪几行」。
 *
 * 算法：最长公共子序列（LCS）求行级增删，再把连续的「删除 + 新增」配成
 * **替换行**（左右并排），其余单边保留。
 *
 * 纯 Kotlin，无 Android 依赖，可单测。
 */
object TextDiff {

    /** 一行的差异类型 */
    enum class Kind {
        /** 两边都有且内容相同 */
        SAME,
        /** 只在旧版有（被删掉的行） */
        REMOVED,
        /** 只在现稿有（新增的行） */
        ADDED,
        /** 这一行被改写了：左边是旧内容，右边是新内容 */
        CHANGED
    }

    /** 一行差异 */
    data class Line(
        val kind: Kind,
        /** 旧版该行（SAME / REMOVED / CHANGED 时有值） */
        val oldText: String?,
        /** 现稿该行（SAME / ADDED / CHANGED 时有值） */
        val newText: String?
    )

    /**
     * 比较两段文本，返回按顺序排列的行差异。
     *
     * @param oldText 旧版本正文
     * @param newText 现稿正文
     */
    fun diff(oldText: String, newText: String): List<Line> {
        val oldLines = oldText.split('\n')
        val newLines = newText.split('\n')

        if (oldLines == newLines) {
            return oldLines.map { Line(Kind.SAME, it, it) }
        }

        val common = lcs(oldLines, newLines)
        val ops = buildOps(oldLines, newLines, common)

        // 剥离公共前后缀，让所有改动聚在中间，前后天然对齐
        var start = 0
        while (start < ops.size && ops[start].kind == Kind.SAME) start++
        var end = ops.size
        while (end > start && ops[end - 1].kind == Kind.SAME) end--

        val result = mutableListOf<Line>()
        for (i in 0 until start) {
            result += Line(Kind.SAME, ops[i].oldText, ops[i].newText)
        }
        result += pairUp(ops.subList(start, end))
        for (i in end until ops.size) {
            result += Line(Kind.SAME, ops[i].oldText, ops[i].newText)
        }
        return result
    }

    /**
     * 差异统计：新增行数 / 删除行数。
     *
     * CHANGED（改写）算作「删一行 + 加一行」。
     */
    fun countChanges(lines: List<Line>): Pair<Int, Int> {
        var added = 0
        var removed = 0
        lines.forEach {
            when (it.kind) {
                Kind.ADDED -> added++
                Kind.REMOVED -> removed++
                Kind.CHANGED -> { added++; removed++ }
                Kind.SAME -> {}
            }
        }
        return added to removed
    }

    // ---- 内部实现 ----

    /** 一条操作：删一行 / 加一行 / 两边相同 */
    private data class Op(val kind: Kind, val oldText: String?, val newText: String?)

    /**
     * 最长公共子序列：返回公共行的**配对下标**（old 下标 → new 下标）。
     */
    private fun lcs(oldLines: List<String>, newLines: List<String>): List<Pair<Int, Int>> {
        val m = oldLines.size
        val n = newLines.size
        if (m == 0 || n == 0) return emptyList()

        // dp[i][j] = oldLines[i..] 与 newLines[j..] 的 LCS 长度
        val dp = Array(m + 1) { IntArray(n + 1) }
        for (i in m - 1 downTo 0) {
            for (j in n - 1 downTo 0) {
                dp[i][j] = if (oldLines[i] == newLines[j]) {
                    dp[i + 1][j + 1] + 1
                } else {
                    maxOf(dp[i + 1][j], dp[i][j + 1])
                }
            }
        }

        val result = mutableListOf<Pair<Int, Int>>()
        var i = 0
        var j = 0
        while (i < m && j < n) {
            if (oldLines[i] == newLines[j]) {
                result += i to j
                i++
                j++
            } else if (dp[i + 1][j] >= dp[i][j + 1]) {
                i++
            } else {
                j++
            }
        }
        return result
    }

    /** 由 LCS 配对生成操作序列 */
    private fun buildOps(
        oldLines: List<String>,
        newLines: List<String>,
        common: List<Pair<Int, Int>>
    ): List<Op> {
        val ops = mutableListOf<Op>()
        var oldIdx = 0
        var newIdx = 0
        for ((oldCommon, newCommon) in common) {
            while (oldIdx < oldCommon) {
                ops += Op(Kind.REMOVED, oldLines[oldIdx], null)
                oldIdx++
            }
            while (newIdx < newCommon) {
                ops += Op(Kind.ADDED, null, newLines[newIdx])
                newIdx++
            }
            ops += Op(Kind.SAME, oldLines[oldCommon], newLines[newCommon])
            oldIdx = oldCommon + 1
            newIdx = newCommon + 1
        }
        while (oldIdx < oldLines.size) {
            ops += Op(Kind.REMOVED, oldLines[oldIdx], null)
            oldIdx++
        }
        while (newIdx < newLines.size) {
            ops += Op(Kind.ADDED, null, newLines[newIdx])
            newIdx++
        }
        return ops
    }

    /**
     * 把连续的「删除段」与紧随其后的「新增段」配成替换行（左右并排）。
     *
     * 数量不等时多出来的那几行单独成行。
     */
    private fun pairUp(middle: List<Op>): List<Line> {
        val result = mutableListOf<Line>()
        var i = 0
        while (i < middle.size) {
            val op = middle[i]
            if (op.kind == Kind.SAME) {
                result += Line(Kind.SAME, op.oldText, op.newText)
                i++
                continue
            }
            // 收集连续的同类型操作
            val removed = mutableListOf<String>()
            val added = mutableListOf<String>()
            while (i < middle.size && middle[i].kind == Kind.REMOVED) {
                removed += middle[i].oldText.orEmpty()
                i++
            }
            while (i < middle.size && middle[i].kind == Kind.ADDED) {
                added += middle[i].newText.orEmpty()
                i++
            }
            // 配对：两边都有 → CHANGED；只有一边 → 单边行
            // 空行不参与配对（空串没有内容意义，配对会造出假的「改写」）
            val pairs = maxOf(removed.size, added.size)
            for (p in 0 until pairs) {
                val oldLine = removed.getOrNull(p)?.takeIf { it.isNotEmpty() }
                val newLine = added.getOrNull(p)?.takeIf { it.isNotEmpty() }
                result += when {
                    oldLine != null && newLine != null -> Line(Kind.CHANGED, oldLine, newLine)
                    oldLine != null -> Line(Kind.REMOVED, oldLine, null)
                    newLine != null -> Line(Kind.ADDED, null, newLine)
                    // 两边都是空行：跳过，不产出无意义的行
                    else -> continue
                }
            }
        }
        return result
    }
}
