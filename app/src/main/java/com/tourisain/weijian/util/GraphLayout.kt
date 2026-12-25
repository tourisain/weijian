package com.tourisain.weijian.util

import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * 关系图布局（Fruchterman–Reingold 力导向的精简实现）。
 *
 * 做法与调研到的两种主流一致：
 * - **D3 系**（browsegraph）：`forceManyBody(-300)` 斥力 + `forceLink(150)` 引力 + 手动 tick 若干次；
 * - **Black Myth 关系图**：布局在**后台/构建期算好**，渲染时只画，不再实时迭代 —— 这是移动端不掉帧的关键。
 *
 * 所以本函数是纯函数：输入节点与边，输出坐标。调用方在后台线程算一次并缓存，绘制时零计算。
 */
object GraphLayout {

    /** 速度阻尼（ForceAtlas2 的 damping） */
    private const val DAMPING = 0.7f

    /** gravity：把节点拉向画布中心的强度 */
    private const val GRAVITY = 0.05f

    data class Node(
        val id: String,
        val label: String,
        /** 笔记节点大、块节点小 */
        val isNote: Boolean,
        val x: Float = 0f,
        val y: Float = 0f
    )

    data class Edge(val from: String, val to: String)

    /** 布局结果：坐标 + 画布尺寸 */
    data class Result(
        val nodes: List<Node>,
        val width: Float,
        val height: Float,
        /**
         * 归一化**之前**的内部坐标。
         * 跨次布局续算时要用它当初值：归一化后的坐标会被重新缩放居中，
         * 拿来当初值会让老节点整体漂移（等于每次重排）。
         */
        val rawPositions: List<Pair<Float, Float>> = emptyList()
    )

    /**
     * 计算布局。
     *
     * @param width 画布宽（像素）
     * @param height 画布高（像素）
     * @param iterations 迭代次数（越多越稳定也越慢；150 足够）
     */
    fun compute(
        nodes: List<Node>,
        edges: List<Edge>,
        width: Float,
        height: Float,
        iterations: Int = 150,
        /** 上一次的坐标（节点 id → 坐标）。给了就以它为初值 → 新增节点不会让老节点整体重排。 */
        initialPositions: Map<String, Pair<Float, Float>> = emptyMap()
    ): Result {
        if (nodes.isEmpty()) return Result(emptyList(), width, height)
        if (nodes.size == 1) {
            return Result(
                nodes.map { it.copy(x = width / 2f, y = height / 2f) },
                width, height
            )
        }

        val n = nodes.size
        val minSide = min(width, height)
        // 理想距离：按面积均分，但压在短边的 1/2.5 以内。
        // 纯面积公式在竖屏下会算出很大的 k（1080×2280 三节点 → k≈906），
        // 斥力与引力失衡，布局退化成贴着画布边缘的一条线。
        val k = sqrt(width.toDouble() * height.toDouble() / n).toFloat()
            .coerceAtMost(minSide / 2.5f)
            .coerceAtLeast(1f)

        // 初值：笔记排在圆周上（整体转 0.35 弧度，避免收敛成一条正直线），块散在中心附近
        val radius = (minSide / 2f - k).coerceAtLeast(minSide * 0.12f)
        val noteCount = nodes.count { it.isNote }.coerceAtLeast(1)
        var noteIndex = 0
        val posX = FloatArray(n)
        val posY = FloatArray(n)
        for (i in 0 until n) {
            if (nodes[i].isNote) {
                val angle = 2.0 * Math.PI * noteIndex / noteCount + 0.35
                posX[i] = (width / 2f + radius * cos(angle)).toFloat()
                posY[i] = (height / 2f + radius * sin(angle)).toFloat()
                noteIndex++
            } else {
                posX[i] = width / 2f + (k * 0.3f) * ((i % 7) - 3)
                posY[i] = height / 2f + (k * 0.3f) * ((i % 5) - 2)
            }
        }

        val indexOf = nodes.withIndex().associate { (i, node) -> node.id to i }
        val edgeIndex = edges.mapNotNull { e ->
            val a = indexOf[e.from] ?: return@mapNotNull null
            val b = indexOf[e.to] ?: return@mapNotNull null
            a to b
        }

        // 有缓存坐标的节点直接沿用；新节点放在它邻居的平均位置上，
        // 这样加一个节点不会把整张图推倒重来（ForceAtlas2 的思路：位置连续、速度连续）
        if (initialPositions.isNotEmpty()) {
            for (i in 0 until n) {
                val cached = initialPositions[nodes[i].id] ?: continue
                posX[i] = cached.first
                posY[i] = cached.second
            }
            for (i in 0 until n) {
                if (initialPositions.containsKey(nodes[i].id)) continue
                val neighbours = edgeIndex.filter { it.first == i || it.second == i }
                    .map { if (it.first == i) it.second else it.first }
                if (neighbours.isEmpty()) continue
                posX[i] = neighbours.map { posX[it] }.average().toFloat()
                posY[i] = neighbours.map { posY[it] }.average().toFloat()
            }
        }

        val fx = FloatArray(n)
        val fy = FloatArray(n)
        val vx = FloatArray(n)
        val vy = FloatArray(n)

        // 速度更新（ForceAtlas2 式）而不是直接改位置：
        // 位置更新在节点多时容易来回抖动，速度更新带惯性，收敛更稳。
        var maxSpeed = width / 8f
        repeat(iterations) {
            java.util.Arrays.fill(fx, 0f)
            java.util.Arrays.fill(fy, 0f)

            // 斥力：任意两节点互相推开，力 ∝ k²/d
            for (i in 0 until n) {
                for (j in i + 1 until n) {
                    var dx = posX[i] - posX[j]
                    var dy = posY[i] - posY[j]
                    var d = hypot(dx, dy)
                    if (d < 0.01f) { dx = (i - j).toFloat() * 0.5f + 0.1f; dy = 0.1f; d = hypot(dx, dy) }
                    val force = (k * k / d).coerceAtMost(width * width)
                    val ux = dx / d
                    val uy = dy / d
                    fx[i] += ux * force; fy[i] += uy * force
                    fx[j] -= ux * force; fy[j] -= uy * force
                }
            }

            // 引力：有边的节点互相拉近，力 ∝ d²/k
            for ((a, b) in edgeIndex) {
                val dx = posX[a] - posX[b]
                val dy = posY[a] - posY[b]
                val d = hypot(dx, dy).coerceAtLeast(0.01f)
                val force = (d * d / k).coerceAtMost(width * width)
                val ux = dx / d
                val uy = dy / d
                fx[a] -= ux * force; fy[a] -= uy * force
                fx[b] += ux * force; fy[b] += uy * force
            }

            // gravity：把节点拉向画布中心（FA2 的 gravity，替掉原来固定的向心系数）
            for (i in 0 until n) {
                fx[i] += (width / 2f - posX[i]) * GRAVITY
                fy[i] += (height / 2f - posY[i]) * GRAVITY
            }

            // 速度更新 + 限速（温度随迭代衰减，后期收敛）
            for (i in 0 until n) {
                vx[i] = (vx[i] + fx[i]) * DAMPING
                vy[i] = (vy[i] + fy[i]) * DAMPING
                val sp = hypot(vx[i], vy[i])
                if (sp > maxSpeed && sp > 0.0001f) {
                    vx[i] = vx[i] / sp * maxSpeed
                    vy[i] = vy[i] / sp * maxSpeed
                }
                posX[i] += vx[i]
                posY[i] += vy[i]
            }
            maxSpeed = (maxSpeed * 0.96f).coerceAtLeast(0.5f)
        }

        // 归一化到画布内（留 8% 边距），并把整体居中。
        // 只做「缩放到左上角对齐」会让点云贴着画布左边，看着像渲染坏了。
        val margin = min(width, height) * 0.08f
        val minX = posX.min()
        val maxX = posX.max()
        val minY = posY.min()
        val maxY = posY.max()
        val spanX = (maxX - minX).coerceAtLeast(1f)
        val spanY = (maxY - minY).coerceAtLeast(1f)
        val scale = min((width - margin * 2) / spanX, (height - margin * 2) / spanY)
        val centerX = (minX + maxX) / 2f
        val centerY = (minY + maxY) / 2f

        val placed = nodes.mapIndexed { i, node ->
            node.copy(
                x = width / 2f + (posX[i] - centerX) * scale,
                y = height / 2f + (posY[i] - centerY) * scale
            )
        }
        return Result(placed, width, height, posX.mapIndexed { i, x -> x to posY[i] })
    }
}
