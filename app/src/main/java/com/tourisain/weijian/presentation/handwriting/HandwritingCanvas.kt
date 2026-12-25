package com.tourisain.weijian.presentation.handwriting

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke as DrawStroke
import androidx.compose.ui.input.pointer.pointerInput
import com.tourisain.weijian.presentation.notebook.WeijianTheme

/** 手写画布：收集手势笔迹，支持撤销/重做/清空/换色/换粗细 */
@Composable
fun HandwritingCanvas(
    strokes: List<Stroke>,
    currentColor: Long,
    currentWidth: Float,
    onStrokeAdded: (Stroke) -> Unit,
    modifier: Modifier = Modifier
) {
    var currentPoints by remember { mutableStateOf<List<Offset>>(emptyList()) }

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .background(WeijianTheme.White)
            .pointerInput(currentColor, currentWidth) {
                detectDragGestures(
                    onDragStart = { offset ->
                        currentPoints = listOf(offset)
                    },
                    onDrag = { change, _ ->
                        currentPoints = currentPoints + change.position
                    },
                    onDragEnd = {
                        if (currentPoints.isNotEmpty()) {
                            onStrokeAdded(Stroke(currentColor, currentWidth, currentPoints))
                        }
                        currentPoints = emptyList()
                    },
                    onDragCancel = { currentPoints = emptyList() }
                )
            }
    ) {
        // 已保存的笔迹
        strokes.forEach { stroke ->
            drawStrokePath(stroke)
        }
        // 当前绘制中的笔迹（首点兜底：firstOrNull 防空点集崩溃）
        if (currentPoints.size > 1) {
            val start = currentPoints.firstOrNull() ?: return@Canvas
            val path = Path()
            path.moveTo(start.x, start.y)
            currentPoints.drop(1).forEach { p -> path.lineTo(p.x, p.y) }
            drawPath(
                path,
                color = Color(currentColor),
                style = DrawStroke(width = currentWidth, cap = StrokeCap.Round)
            )
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawStrokePath(stroke: Stroke) {
    if (stroke.points.size < 2) return
    val start = stroke.points.firstOrNull() ?: return
    val path = Path()
    path.moveTo(start.x, start.y)
    stroke.points.drop(1).forEach { p -> path.lineTo(p.x, p.y) }
    drawPath(
        path,
        color = Color(stroke.color),
        style = DrawStroke(width = stroke.strokeWidth, cap = StrokeCap.Round)
    )
}
