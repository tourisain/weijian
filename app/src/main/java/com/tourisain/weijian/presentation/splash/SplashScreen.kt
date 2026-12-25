package com.tourisain.weijian.presentation.splash

import android.graphics.Path as AndroidPath
import android.graphics.RectF
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.asComposePath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.tourisain.weijian.R
import com.tourisain.weijian.presentation.notebook.WeijianTheme
import kotlinx.coroutines.delay

/**
 * 开屏：笔尖自左而右把「微简」笔势写出来。
 *
 * 画面里**只有图标** —— 没有标题、没有副标题，纸上就这一笔签名。
 *
 * 图标是位图（艺术体笔势），拿不到笔画路径。2026-11-21 字形转横排后，
 * 自左而右显形正是横排的书写顺序 —— 所以遮罩是一条自左而右的扫描线加行进中的笔尖墨点，
 * 不再是按旧字形手工定位的 7 段折线（那套路径与新字形只有 6% 重合，留着会露出错位碎片）。
 * 遮罩用 BlendMode.DstIn：字形层先整张画上，再裁掉没扫到的部分。
 * 遮罩之外必须透明，所以字形层要单独离屏渲染（graphicsLayer 的 Offscreen 策略）。
 */
@Composable
fun SplashScreen(onSplashComplete: () -> Unit) {
    var startAnimation by remember { mutableStateOf(false) }
    var fadeOut by remember { mutableStateOf(false) }
    val fade by animateFloatAsState(
        targetValue = when {
            fadeOut -> 0f
            startAnimation -> 1f
            else -> 0f
        },
        animationSpec = tween(durationMillis = if (fadeOut) 350 else 500),
        label = "splash_fade"
    )
    val stroke by animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0f,
        animationSpec = tween(durationMillis = WRITE_MS, easing = LinearEasing),
        label = "splash_stroke"
    )

    LaunchedEffect(Unit) {
        startAnimation = true
        delay((WRITE_MS + HOLD_MS).toLong())  // 笔迹写完，停顿一下
        fadeOut = true
        delay(FADE_MS.toLong())
        onSplashComplete()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(WeijianTheme.White)
            .graphicsLayer { alpha = fade },
        contentAlignment = Alignment.Center
    ) {
        // 纸面（米白方块）+ 上面的墨迹动画。底色直接用 ic_launcher_background，
        // 与桌面图标同一个 drawable —— 改底色只需改那一处。
        Box(
            modifier = Modifier
                .size(160.dp)
                .clip(RoundedCornerShape(34.dp))
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_launcher_background),
                contentDescription = null,
                modifier = Modifier.fillMaxSize()
            )
            // 字形 + 遮罩必须待在**同一个离屏层**里：
            // DstIn 会作用于该层里已画的所有内容，若米白底也在这一层，底会被一起裁掉。
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_launcher_foreground),
                    contentDescription = "微简",
                    modifier = Modifier.fillMaxSize()
                )
                // 遮罩层：与上面的字形同层，用 DstIn 把没写到的部分擦掉。
                // 必须在独立的 Canvas 里画，不能写在 drawWithContent 里 ——
                // 那里的 blendMode 不作用于 drawContent() 画出的图，遮罩会失效（字整张显示）。
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val scale = size.width / CANVAS
                    // 扫描线遮罩：从字形左边界扫到右边界，扫过的部分保留
                    val mask = AndroidPath().apply {
                        val from = (GLYPH_LEFT - 16f) * scale
                        val to = (GLYPH_RIGHT + 16f) * scale
                        val x = from + (to - from) * stroke
                        addRect(RectF(0f, 0f, x, size.height), AndroidPath.Direction.CW)
                        // 行进笔尖的墨点：并进遮罩而不是直接画 —— 直接画会在纸上留一个黑点
                        addCircle(x, size.height / 2f, INK_TIP * size.width, AndroidPath.Direction.CW)
                    }
                    drawPath(path = mask.asComposePath(), color = Color.Black, blendMode = BlendMode.DstIn)
                }
            }
        }
    }
}

/** 笔势的基准画布尺寸（前景 PNG 是 432×432） */
private const val CANVAS = 432f

/** 字形在 432 画布中的左右边界（前景 PNG 的墨迹 bbox，换图标时同步） */
private const val GLYPH_LEFT = 93f
private const val GLYPH_RIGHT = 339f

/** 书写动画时长（毫秒）：墨线自左而右扫过字形 */
private const val WRITE_MS = 2600

/** 写完后的停顿（毫秒）：让最后一笔留一会儿（按需求较 500 减少三分之一） */
private const val HOLD_MS = 333

/** 淡出时长（毫秒） */
private const val FADE_MS = 400

/** 笔尖墨点半径（占画布宽的比例） */
private const val INK_TIP = 0.05f

