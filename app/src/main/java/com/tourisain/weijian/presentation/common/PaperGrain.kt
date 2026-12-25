package com.tourisain.weijian.presentation.common

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import kotlin.random.Random

/** 纸纹噪点 tile 边长（64x64） */
private const val GRAIN_TILE = 64

/** 纸纹整体叠加不透明度（约 1.5%）——列表页已不再使用纸纹，只在编辑器正文区保留极淡质感 */
private const val GRAIN_ALPHA = 0.015f

/**
 * 运行期生成一张 64x64 低对比中性灰噪点 tile，remember 缓存一次。
 * 像素 alpha 极低、灰度集中在纸面色附近，深浅模式均可读。
 */
@Composable
fun paperGrainBitmap(): ImageBitmap {
    return remember {
        val rng = Random(System.nanoTime())
        val pixels = IntArray(GRAIN_TILE * GRAIN_TILE)
        for (i in pixels.indices) {
            val grey = 150 + rng.nextInt(80)   // 中性灰 150..229
            val alpha = rng.nextInt(26)        // alpha 0..25（低对比）
            pixels[i] = android.graphics.Color.argb(alpha, grey, grey, grey)
        }
        val bitmap = android.graphics.Bitmap.createBitmap(
            GRAIN_TILE, GRAIN_TILE, android.graphics.Bitmap.Config.ARGB_8888
        )
        bitmap.setPixels(pixels, 0, GRAIN_TILE, 0, 0, GRAIN_TILE, GRAIN_TILE)
        bitmap.asImageBitmap()
    }
}

/**
 * 在元素上叠加纸纹：drawBehind 平铺 [paperGrainBitmap]，
 * BlendMode.Multiply + 约 1.5% 整体不透明度。
 */
@Composable
fun Modifier.paperGrain(): Modifier {
    val tile = paperGrainBitmap()
    return drawBehind {
        drawIntoCanvas { canvas ->
            val paint = Paint().apply {
                alpha = GRAIN_ALPHA
                isAntiAlias = true
                blendMode = BlendMode.Multiply
            }
            paint.asFrameworkPaint().shader = android.graphics.BitmapShader(
                tile.asAndroidBitmap(),
                android.graphics.Shader.TileMode.REPEAT,
                android.graphics.Shader.TileMode.REPEAT
            )
            canvas.nativeCanvas.drawRect(0f, 0f, size.width, size.height, paint.asFrameworkPaint())
        }
    }
}
