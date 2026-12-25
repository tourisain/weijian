package com.tourisain.weijian.presentation.notebook

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.tourisain.weijian.R
import com.tourisain.weijian.data.repository.GraphData
import com.tourisain.weijian.presentation.icons.Lucide
import com.tourisain.weijian.util.GraphLayout
import kotlin.math.hypot
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * 关系图。
 *
 * 布局按调研结论**预计算**：进入页面时在后台线程算一次坐标并缓存，绘制阶段只画不迭代
 * （同 Black Myth 官方关系图的做法，也是移动端不掉帧的关键）。
 */
@Composable
fun GraphScreen(
    graph: GraphData?,
    isLoading: Boolean,
    onBack: () -> Unit,
    /** 打开笔记；块节点会带上块 id，用于定位到正文的那一段 */
    onOpenNote: (String, String?) -> Unit
) {
    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    var selectedNodeId by remember { mutableStateOf<String?>(null) }
    var layout by remember { mutableStateOf<List<GraphLayout.Node>>(emptyList()) }
    var canvasSize by remember { mutableStateOf(Offset(400f, 700f)) }
    // 坐标缓存（内部坐标）：重算时作为初值 → 加了新节点，老节点不会整体重排
    var positionCache by remember { mutableStateOf<Map<String, Pair<Float, Float>>>(emptyMap()) }

    // 手势里读最新的缩放/位移：pointerInput 的 key 只跟布局走，避免每帧重建手势识别器
    val scaleState = rememberUpdatedState(scale)
    val offsetState = rememberUpdatedState(offset)

    LaunchedEffect(graph, canvasSize.x, canvasSize.y) {
        val g = graph ?: return@LaunchedEffect
        if (g.nodes.isEmpty()) { layout = emptyList(); return@LaunchedEffect }
        val result = withContext(Dispatchers.Default) {
            GraphLayout.compute(
                nodes = g.nodes,
                edges = g.edges,
                width = canvasSize.x,
                height = canvasSize.y,
                initialPositions = positionCache
            )
        }
        layout = result.nodes
        positionCache = result.rawPositions.mapIndexed { i, p -> result.nodes[i].id to p }.toMap()
    }

    // 独立导航目的地：自己处理状态栏（顶栏）与导航栏（底部面板）内边距
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WeijianTheme.Background)
            .statusBarsPadding()
    ) {
        // 顶栏
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Lucide.ArrowLeft,
                    contentDescription = stringResource(R.string.back),
                    tint = WeijianTheme.AccentBlack,
                    modifier = Modifier.size(20.dp)
                )
            }
            Text(
                text = stringResource(R.string.graph_title),
                style = AppType.Heading,
                color = WeijianTheme.PrimaryText,
                modifier = Modifier.weight(1f)
            )
            if (graph != null) {
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = stringResource(R.string.graph_stat, graph.nodes.size, graph.edges.size),
                        style = AppType.Caption,
                        color = WeijianTheme.TertiaryText
                    )
                    // 节点过多时已聚焦：说明隐藏了多少，别让用户以为图就这么大
                    if (graph.hiddenCount > 0) {
                        Text(
                            text = stringResource(R.string.graph_focused, graph.hiddenCount),
                            style = AppType.Caption,
                            color = WeijianTheme.Destructive
                        )
                    }
                }
            }
        }
        HorizontalDivider(color = WeijianTheme.Outline, thickness = 0.5.dp)

        Box(
            modifier = Modifier
                .fillMaxSize()
                // 画布区避开导航栏：否则最下面的节点会被系统导航条压住
                .navigationBarsPadding()
                .onSizeChanged { canvasSize = Offset(it.width.toFloat(), it.height.toFloat()) }
        ) {
            if (isLoading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = WeijianTheme.AccentBlack)
                }
            } else if (layout.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = stringResource(R.string.graph_empty),
                        style = AppType.Body,
                        color = WeijianTheme.TertiaryText
                    )
                }
            } else {
                val byId = remember(layout) { layout.associateBy { it.id } }
                val textPaint = remember {
                    android.graphics.Paint().apply {
                        isAntiAlias = true
                        textSize = 26f
                        color = WeijianTheme.PrimaryText.toArgb()
                    }
                }
                val untitled = stringResource(R.string.graph_untitled)

                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(Unit) {
                            detectTransformGestures { _, pan, zoom, _ ->
                                scale = (scale * zoom).coerceIn(0.4f, 4f)
                                offset += pan
                            }
                        }
                        .pointerInput(layout) {
                            detectTapGestures(
                                onDoubleTap = { tap ->
                                    // 双击直接打开：笔记节点开笔记，块节点开它所属的笔记
                                    val s = scaleState.value
                                    val o = offsetState.value
                                    val radius = 28.dp.toPx()
                                    var best: GraphLayout.Node? = null
                                    var bestDist = radius
                                    layout.forEach { node ->
                                        val p = Offset(node.x * s + o.x, node.y * s + o.y)
                                        val d = hypot(p.x - tap.x, p.y - tap.y)
                                        if (d < bestDist) { bestDist = d; best = node }
                                    }
                                    val node = best ?: return@detectTapGestures
                                    val noteId = graph?.noteIdOf?.get(node.id) ?: return@detectTapGestures
                                    // 块节点带上块 id：打开笔记后定位到正文的那一段
                                    onOpenNote(noteId, graph.blockIdOf[node.id])
                                }
                            ) { tap ->
                                val s = scaleState.value
                                val o = offsetState.value
                                // 命中半径 28dp：点空白处不误选最近节点
                                val radius = 28.dp.toPx()
                                var best: GraphLayout.Node? = null
                                var bestDist = radius
                                layout.forEach { node ->
                                    val p = Offset(node.x * s + o.x, node.y * s + o.y)
                                    val d = hypot(p.x - tap.x, p.y - tap.y)
                                    if (d < bestDist) { bestDist = d; best = node }
                                }
                                selectedNodeId = best?.id
                            }
                        }
                ) {
                    // 边
                    val g = graph
                    if (g != null) {
                        g.edges.forEach { e ->
                            val a = byId[e.from] ?: return@forEach
                            val b = byId[e.to] ?: return@forEach
                            drawLine(
                                color = WeijianTheme.Outline,
                                start = Offset(a.x * scale + offset.x, a.y * scale + offset.y),
                                end = Offset(b.x * scale + offset.x, b.y * scale + offset.y),
                                strokeWidth = 2f
                            )
                        }
                    }
                    // 节点
                    layout.forEach { node ->
                        val cx = node.x * scale + offset.x
                        val cy = node.y * scale + offset.y
                        val r = (if (node.isNote) 11f else 6f) * scale
                        val selected = node.id == selectedNodeId
                        drawCircle(
                            color = if (node.isNote) WeijianTheme.AccentBlack else WeijianTheme.AccentBlack.copy(alpha = 0.45f),
                            radius = r,
                            center = Offset(cx, cy)
                        )
                        if (selected) {
                            drawCircle(
                                color = WeijianTheme.AccentBlack.copy(alpha = 0.25f),
                                radius = r + 8f * scale,
                                center = Offset(cx, cy)
                            )
                        }
                        if (node.isNote && scale > 0.7f) {
                            val label = (graph?.labels?.get(node.id) ?: node.label)
                                .ifBlank { untitled }
                                .take(14)
                            drawIntoCanvas { c ->
                                c.nativeCanvas.drawText(label, cx + r + 6f, cy + 9f * scale, textPaint)
                            }
                        }
                    }
                }
            }

            // 选中节点的连线列表
            val g = graph
            val sel = selectedNodeId
            if (g != null && sel != null && layout.any { it.id == sel }) {
                Surface(
                    color = WeijianTheme.Surface,
                    shape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp),
                    shadowElevation = 8.dp,
                    // 画布区已避开导航栏，面板直接贴底即可
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp)) {
                        Text(
                            text = g.labels[sel].orEmpty().ifBlank { stringResource(R.string.graph_untitled) },
                            style = AppType.Heading,
                            color = WeijianTheme.PrimaryText,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(8.dp))
                        val neighbours = g.edges
                            .filter { it.from == sel || it.to == sel }
                            .map { if (it.from == sel) it.to else it.from }
                            .distinct()
                        if (neighbours.isEmpty()) {
                            Text(
                                text = stringResource(R.string.graph_no_link),
                                style = AppType.Body,
                                color = WeijianTheme.TertiaryText
                            )
                        } else {
                            LazyColumn(modifier = Modifier.heightIn(max = 220.dp)) {
                                items(neighbours) { nid ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                g.noteIdOf[nid]?.let { id ->
                                                    onOpenNote(id, g.blockIdOf[nid])
                                                }
                                            }
                                            .padding(vertical = 9.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Lucide.ChevronRight,
                                            contentDescription = null,
                                            tint = WeijianTheme.TertiaryText,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = g.labels[nid].orEmpty().ifBlank { stringResource(R.string.graph_untitled) },
                                            style = AppType.Body,
                                            color = WeijianTheme.PrimaryText,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                    }
                }
            }
        }
    }
}
