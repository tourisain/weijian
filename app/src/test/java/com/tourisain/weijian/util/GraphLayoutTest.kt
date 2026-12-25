package com.tourisain.weijian.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs
import kotlin.math.hypot

class GraphLayoutTest {

    private fun node(id: String, isNote: Boolean = true) = GraphLayout.Node(id, id, isNote)

    @Test
    fun `空图返回空结果`() {
        val r = GraphLayout.compute(emptyList(), emptyList(), 800f, 600f)
        assertTrue(r.nodes.isEmpty())
    }

    @Test
    fun `单节点居中`() {
        val r = GraphLayout.compute(listOf(node("a")), emptyList(), 800f, 600f)

        assertEquals(1, r.nodes.size)
        assertEquals(400f, r.nodes[0].x, 1f)
        assertEquals(300f, r.nodes[0].y, 1f)
    }

    @Test
    fun `所有节点都落在画布内`() {
        val nodes = (1..12).map { node("n$it") }
        val edges = (1 until 12).map { GraphLayout.Edge("n$it", "n${it + 1}") }
        val r = GraphLayout.compute(nodes, edges, 800f, 600f)

        r.nodes.forEach {
            assertTrue("x 越界: ${it.x}", it.x >= -1f && it.x <= 801f)
            assertTrue("y 越界: ${it.y}", it.y >= -1f && it.y <= 601f)
        }
    }

    @Test
    fun `节点不会全部挤在一起`() {
        val nodes = (1..10).map { node("n$it") }
        val r = GraphLayout.compute(nodes, emptyList(), 800f, 600f)

        val minDist = r.nodes.mapIndexed { i, a ->
            r.nodes.drop(i + 1).map { b -> hypot(a.x - b.x, a.y - b.y) }.minOrNull() ?: Float.MAX_VALUE
        }.min()
        assertTrue("节点重叠了，最小间距 $minDist", minDist > 1f)
    }

    @Test
    fun `有边的节点被拉近`() {
        val nodes = listOf(node("a"), node("b"), node("c"), node("d"))
        val edges = listOf(GraphLayout.Edge("a", "b"), GraphLayout.Edge("c", "d"))
        val r = GraphLayout.compute(nodes, edges, 800f, 600f)

        fun dist(x: String, y: String): Float {
            val p = r.nodes.first { it.id == x }
            val q = r.nodes.first { it.id == y }
            return hypot(p.x - q.x, p.y - q.y)
        }
        // 有边的两组各自应比整体平均更近
        val linked = (dist("a", "b") + dist("c", "d")) / 2f
        val unlinked = (dist("a", "c") + dist("b", "d")) / 2f
        assertTrue("有边 $linked 应小于无边 $unlinked", linked < unlinked)
    }

    @Test
    fun `忽略指向不存在节点的边`() {
        val r = GraphLayout.compute(
            listOf(node("a"), node("b")),
            listOf(GraphLayout.Edge("a", "不存在")),
            800f, 600f
        )
        assertEquals(2, r.nodes.size)
    }

    @Test
    fun `块节点与笔记节点都能参与布局`() {
        val r = GraphLayout.compute(
            listOf(node("n1"), node("b1", isNote = false)),
            listOf(GraphLayout.Edge("n1", "b1")),
            800f, 600f
        )
        assertEquals(2, r.nodes.size)
        assertTrue(r.nodes.any { !it.isNote })
    }

    @Test
    fun `同样的输入得到同样的布局 - 速度更新也是确定性的`() {
        val nodes = (1..6).map { node("n$it") }
        val edges = (1 until 6).map { GraphLayout.Edge("n$it", "n${it + 1}") }
        val a = GraphLayout.compute(nodes, edges, 800f, 600f)
        val b = GraphLayout.compute(nodes, edges, 800f, 600f)
        a.nodes.zip(b.nodes).forEach { (x, y) ->
            assertEquals(x.x, y.x, 0.001f)
            assertEquals(x.y, y.y, 0.001f)
        }
    }

    @Test
    fun `给了初值缓存时老节点基本不动 - 加节点不重排`() {
        val nodes = (1..5).map { node("n$it") }
        val edges = (1 until 5).map { GraphLayout.Edge("n$it", "n${it + 1}") }
        val first = GraphLayout.compute(nodes, edges, 800f, 600f)
        val cache = first.rawPositions.mapIndexed { i, p -> nodes[i].id to p }.toMap()

        // 加一个新节点，位置缓存里没有它
        val more = nodes + node("n6")
        val moreEdges = edges + GraphLayout.Edge("n5", "n6")
        val second = GraphLayout.compute(more, moreEdges, 800f, 600f, initialPositions = cache)

        fun dist(r: GraphLayout.Result, a: String, b: String): Float {
            val pa = r.nodes.first { it.id == a }
            val pb = r.nodes.first { it.id == b }
            return hypot(pa.x - pb.x, pa.y - pb.y)
        }
        val d1 = dist(first, nodes[0].id, nodes[4].id)
        val d2 = dist(second, nodes[0].id, nodes[4].id)
        assertTrue("老节点被重排了：$d1 → $d2", abs(d1 - d2) < d1 * 0.5f)
    }

    @Test
    fun `节点云在画布内居中`() {
        val nodes = (1..6).map { node("n$it") }
        val edges = (1 until 6).map { GraphLayout.Edge("n$it", "n${it + 1}") }
        val r = GraphLayout.compute(nodes, edges, 800f, 600f)

        // 缩放是绕点云中心做的线性变换，所以质心必须落在画布正中
        assertTrue("质心 x=${r.nodes.map { it.x }.average()}", abs(r.nodes.map { it.x }.average() - 400f) < 1f)
        assertTrue("质心 y=${r.nodes.map { it.y }.average()}", abs(r.nodes.map { it.y }.average() - 300f) < 1f)
    }

    @Test
    fun `竖屏窄链不会贴在画布边缘`() {
        // 手机竖屏 + 三节点链：曾经退化成贴着左边的一条线
        val nodes = listOf(node("a"), node("b"), node("c"))
        val edges = listOf(GraphLayout.Edge("b", "a"), GraphLayout.Edge("b", "c"))
        val r = GraphLayout.compute(nodes, edges, 1080f, 2280f)

        assertTrue("竖屏下点云没有居中：${r.nodes.map { it.x }}", abs(r.nodes.map { it.x }.average() - 540f) < 2f)
        assertTrue("竖屏下点云没有居中：${r.nodes.map { it.y }}", abs(r.nodes.map { it.y }.average() - 1140f) < 2f)
        r.nodes.forEach {
            assertTrue("节点越界：${it.x},${it.y}", it.x in 0f..1080f && it.y in 0f..2280f)
        }
    }
}
