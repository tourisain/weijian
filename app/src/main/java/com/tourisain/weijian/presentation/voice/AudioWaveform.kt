package com.tourisain.weijian.presentation.voice

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.tourisain.weijian.presentation.note.components.AppleNotesStyle

@Composable
fun AudioWaveform(
    amplitudes: List<Float>,
    progress: Float,
    modifier: Modifier = Modifier,
    playedColor: Color = AppleNotesStyle.PrimaryText,
    unplayedColor: Color = AppleNotesStyle.SearchSurface,
    barWidthDp: Float = 4f,
    gapDp: Float = 2f
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(96.dp)
    ) {
        if (amplitudes.isEmpty()) return@Canvas
        val barWidth = barWidthDp.dp.toPx()
        val gap = gapDp.dp.toPx()
        val totalBarWidth = barWidth + gap
        val availableWidth = size.width
        val maxBars = (availableWidth / totalBarWidth).toInt().coerceAtLeast(1)
        val step = (amplitudes.size / maxBars.toFloat()).coerceAtLeast(1f)
        val barHeights = (0 until maxBars).map { index ->
            val sourceIndex = (index * step).toInt().coerceIn(0, amplitudes.lastIndex)
            amplitudes[sourceIndex].coerceIn(0f, 1f)
        }
        val totalContentWidth = barHeights.size * totalBarWidth - gap
        val startX = (availableWidth - totalContentWidth) / 2f
        val centerY = size.height / 2f
        val progressIndex = (barHeights.size * progress).toInt()

        barHeights.forEachIndexed { index, amplitude ->
            val barHeight = (size.height * amplitude).coerceAtLeast(barWidth)
            val x = startX + index * totalBarWidth
            val color = if (index < progressIndex) playedColor else unplayedColor
            drawRoundRect(
                color = color,
                topLeft = Offset(x, centerY - barHeight / 2f),
                size = Size(barWidth, barHeight),
                cornerRadius = CornerRadius(barWidth / 2f)
            )
        }
    }
}
