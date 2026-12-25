package com.tourisain.weijian.presentation.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * 微简手绘图标集（原「杂志馆」手绘图标，2026-11-04 工作台重构后随页面骨架一并更名，图形本身未变）。
 * 风格：单一低饱和填充 / 极细圆头描边，圆润贝塞尔 path，
 * 顶点轻微错位、无直角、无几何感、无渐变高光。
 * 色值取自 WeijianTheme（Navy=AccentBlack / BlueGrey=SecondaryText /
 * Ochre / Mustard），此处用 Color 字面量，与主题对象解耦。
 */
private val Navy = Color(0xFF3A4657)
private val BlueGrey = Color(0xFF8A97A5)
private val Ochre = Color(0xFFB98B4E)
private val Mustard = Color(0xFFC9A64F)

/** 单 path 填充图标 */
private fun solidIcon(name: String, color: Color, block: PathBuilder.() -> Unit): ImageVector =
    ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        path(fill = SolidColor(color), pathBuilder = block)
    }.build()

/** 单 path 圆头描边图标（手绘线条） */
private fun strokeIcon(
    name: String,
    color: Color,
    width: Float = 2f,
    block: PathBuilder.() -> Unit
): ImageVector = ImageVector.Builder(
    name = name,
    defaultWidth = 24.dp,
    defaultHeight = 24.dp,
    viewportWidth = 24f,
    viewportHeight = 24f
).apply {
    path(
        fill = null,
        stroke = SolidColor(color),
        strokeLineWidth = width,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
        pathBuilder = block
    )
}.build()

object AppBrushIcons {

    /** 文字笔记：纸上两行手写墨线（起伏微错位）→ Navy */
    val PenText: ImageVector = strokeIcon("AppBrushPenText", Navy, 2.2f) {
        moveTo(5.5f, 9.2f)
        curveTo(8.5f, 8.7f, 13.5f, 9.6f, 18.5f, 9.0f)
        moveTo(5.5f, 14.6f)
        curveTo(9.5f, 15.2f, 14.5f, 14.2f, 18.5f, 14.8f)
    }

    /** 手写笔记：斜置笔尖（左上收尖、右下圆头）+ 两枚墨点 → Ochre */
    val PenBrush: ImageVector = solidIcon("AppBrushPenBrush", Ochre) {
        // 笔身
        moveTo(9.2f, 17.6f)
        curveTo(10.1f, 16.9f, 11.1f, 16.1f, 12.1f, 15.3f)
        curveTo(14.7f, 12.7f, 17.4f, 10.1f, 20.0f, 7.5f)
        curveTo(20.7f, 8.1f, 20.7f, 8.8f, 20.0f, 9.4f)
        curveTo(17.4f, 12.0f, 14.7f, 14.6f, 12.1f, 17.0f)
        curveTo(11.1f, 17.8f, 10.1f, 18.3f, 9.2f, 17.6f)
        close()
        // 墨点 1
        moveTo(6.4f, 19.6f)
        curveTo(7.1f, 19.4f, 7.7f, 19.5f, 7.9f, 20.0f)
        curveTo(8.0f, 20.5f, 7.5f, 21.0f, 6.9f, 20.9f)
        curveTo(6.3f, 20.8f, 5.9f, 20.2f, 6.1f, 19.8f)
        close()
        // 墨点 2
        moveTo(4.8f, 17.3f)
        curveTo(5.2f, 17.2f, 5.6f, 17.2f, 5.7f, 17.6f)
        curveTo(5.8f, 18.0f, 5.4f, 18.3f, 5.0f, 18.2f)
        curveTo(4.7f, 18.1f, 4.5f, 17.7f, 4.6f, 17.4f)
        close()
    }

    /** 图片：柔角相框描边 + 暖赭"太阳"色块 + 底部山弧 → Ochre */
    val ImageFrame: ImageVector = ImageVector.Builder(
        name = "AppBrushImageFrame",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        path(
            fill = null, stroke = SolidColor(Ochre), strokeLineWidth = 1.8f,
            strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round
        ) {
            moveTo(6.3f, 6.4f)
            curveTo(6.7f, 5.6f, 7.7f, 5.3f, 8.7f, 5.4f)
            curveTo(10.7f, 5.5f, 13.3f, 5.5f, 15.3f, 5.4f)
            curveTo(16.3f, 5.3f, 17.3f, 5.6f, 17.7f, 6.4f)
            curveTo(18.3f, 7.8f, 18.3f, 15.9f, 17.7f, 17.3f)
            curveTo(17.3f, 18.1f, 16.3f, 18.4f, 15.3f, 18.3f)
            curveTo(13.3f, 18.2f, 10.7f, 18.2f, 8.7f, 18.3f)
            curveTo(7.7f, 18.4f, 6.7f, 18.1f, 6.3f, 17.3f)
            curveTo(5.7f, 15.9f, 5.7f, 7.8f, 6.3f, 6.4f)
            close()
        }
        // 太阳色块
        path(fill = SolidColor(Ochre)) {
            moveTo(11.4f, 9.0f)
            curveTo(12.7f, 9.0f, 13.7f, 10.0f, 13.7f, 11.3f)
            curveTo(13.7f, 12.6f, 12.7f, 13.6f, 11.4f, 13.6f)
            curveTo(10.1f, 13.6f, 9.1f, 12.6f, 9.1f, 11.3f)
            curveTo(9.1f, 10.0f, 10.1f, 9.0f, 11.4f, 9.0f)
            close()
        }
        // 底部山弧
        path(
            fill = null, stroke = SolidColor(Ochre), strokeLineWidth = 1.6f,
            strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round
        ) {
            moveTo(8.6f, 15.6f)
            curveTo(9.9f, 13.9f, 11.6f, 14.5f, 12.6f, 15.5f)
            curveTo(13.6f, 16.5f, 15.3f, 16.4f, 16.4f, 15.2f)
        }
    }.build()

    /** 语音：三弧声波向右扩散（晕染感）→ Mustard */
    val VoiceWave: ImageVector = strokeIcon("AppBrushVoiceWave", Mustard, 2.0f) {
        moveTo(9.6f, 9.4f)
        curveTo(11.3f, 10.3f, 11.3f, 13.7f, 9.8f, 14.8f)
        moveTo(8.0f, 7.4f)
        curveTo(12.4f, 8.8f, 12.4f, 15.2f, 8.2f, 16.6f)
        moveTo(6.4f, 5.4f)
        curveTo(13.5f, 7.3f, 13.5f, 16.7f, 6.6f, 18.6f)
    }

    /** 搜索：略不规则放大镜（湿边）+ 斜弯手柄 → Navy */
    val SearchBrush: ImageVector = strokeIcon("AppBrushSearchBrush", Navy, 2.2f) {
        moveTo(10.4f, 5.8f)
        curveTo(13.0f, 5.8f, 15.1f, 7.9f, 15.1f, 10.5f)
        curveTo(15.1f, 13.1f, 13.0f, 15.2f, 10.4f, 15.2f)
        curveTo(7.8f, 15.2f, 5.7f, 13.1f, 5.7f, 10.5f)
        curveTo(5.7f, 7.9f, 7.8f, 5.8f, 10.4f, 5.8f)
        close()
        moveTo(14.0f, 14.0f)
        curveTo(15.4f, 15.4f, 16.9f, 16.9f, 18.4f, 18.4f)
    }

    /** 新建 ＋：圆润手绘十字（端点圆头）→ Navy */
    val PlusBrush: ImageVector = strokeIcon("AppBrushPlusBrush", Navy, 3.2f) {
        moveTo(12.0f, 5.4f)
        curveTo(12.5f, 9.7f, 12.0f, 14.0f, 11.8f, 18.6f)
        moveTo(5.4f, 12.0f)
        curveTo(9.8f, 11.6f, 14.2f, 12.4f, 18.6f, 12.0f)
    }

    /** 全部笔记：三张错落纸卡 + 前卡两行文字线 → BlueGrey */
    val PagesStack: ImageVector = ImageVector.Builder(
        name = "AppBrushPagesStack",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        val s = SolidColor(BlueGrey)
        // 背卡（右上）
        path(
            fill = null, stroke = s, strokeLineWidth = 1.6f,
            strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round
        ) {
            moveTo(15.6f, 4.0f)
            curveTo(16.2f, 3.6f, 17.2f, 3.6f, 17.9f, 3.8f)
            curveTo(19.5f, 4.2f, 20.3f, 4.9f, 20.4f, 6.4f)
            curveTo(20.5f, 7.9f, 20.2f, 8.7f, 19.6f, 9.0f)
            curveTo(18.2f, 9.5f, 16.4f, 9.4f, 15.6f, 9.1f)
            curveTo(14.9f, 8.9f, 14.9f, 5.0f, 15.6f, 4.0f)
            close()
        }
        // 中卡（中间）
        path(
            fill = null, stroke = s, strokeLineWidth = 1.6f,
            strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round
        ) {
            moveTo(12.6f, 7.4f)
            curveTo(13.2f, 7.0f, 14.3f, 7.0f, 15.0f, 7.2f)
            curveTo(16.7f, 7.6f, 17.5f, 8.4f, 17.6f, 9.9f)
            curveTo(17.7f, 11.5f, 17.4f, 12.3f, 16.8f, 12.6f)
            curveTo(15.4f, 13.1f, 13.5f, 13.0f, 12.7f, 12.7f)
            curveTo(12.0f, 12.5f, 12.0f, 8.5f, 12.6f, 7.4f)
            close()
        }
        // 前卡（左下）+ 两行文字线
        path(
            fill = null, stroke = s, strokeLineWidth = 1.6f,
            strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round
        ) {
            moveTo(6.1f, 11.4f)
            curveTo(7.0f, 10.9f, 8.3f, 11.0f, 9.4f, 11.1f)
            curveTo(11.1f, 11.3f, 11.5f, 12.1f, 11.4f, 13.6f)
            curveTo(11.3f, 16.6f, 11.3f, 18.4f, 11.1f, 19.6f)
            curveTo(10.9f, 20.4f, 9.9f, 20.4f, 8.9f, 20.3f)
            curveTo(7.0f, 20.1f, 5.9f, 20.0f, 5.4f, 19.5f)
            curveTo(5.2f, 17.8f, 5.3f, 15.4f, 5.4f, 13.2f)
            curveTo(5.5f, 12.4f, 5.6f, 11.7f, 6.1f, 11.4f)
            close()
            moveTo(7.2f, 14.4f)
            curveTo(8.6f, 14.2f, 10.0f, 14.4f, 10.6f, 14.3f)
            moveTo(7.2f, 16.7f)
            curveTo(9.0f, 16.5f, 10.6f, 16.7f, 11.0f, 16.6f)
        }
    }.build()

    /** 笔记本：合上的书（书脊留白、封面微弧）→ Navy */
    val BookClosed: ImageVector = solidIcon("AppBrushBookClosed", Navy) {
        // 左封面
        moveTo(4.3f, 5.4f)
        curveTo(5.6f, 5.1f, 8.4f, 5.2f, 10.6f, 5.1f)
        curveTo(11.2f, 5.1f, 11.4f, 5.6f, 11.3f, 6.2f)
        curveTo(11.3f, 10.6f, 11.3f, 14.4f, 11.3f, 17.8f)
        curveTo(11.3f, 18.5f, 11.0f, 18.9f, 10.4f, 18.8f)
        curveTo(8.0f, 18.8f, 5.4f, 18.8f, 4.4f, 18.6f)
        curveTo(4.0f, 18.5f, 4.0f, 17.9f, 4.1f, 17.3f)
        curveTo(4.2f, 13.4f, 4.2f, 9.2f, 4.3f, 5.4f)
        close()
        // 右封面
        moveTo(12.7f, 5.1f)
        curveTo(15.0f, 5.2f, 18.0f, 5.1f, 19.3f, 5.4f)
        curveTo(19.7f, 5.5f, 19.7f, 6.1f, 19.6f, 6.7f)
        curveTo(19.5f, 10.6f, 19.5f, 14.8f, 19.4f, 18.6f)
        curveTo(19.3f, 19.4f, 18.8f, 19.6f, 18.2f, 19.5f)
        curveTo(15.9f, 19.4f, 13.3f, 19.4f, 12.8f, 19.3f)
        curveTo(12.6f, 19.3f, 12.6f, 18.7f, 12.7f, 18.1f)
        curveTo(12.7f, 13.7f, 12.7f, 9.5f, 12.7f, 5.1f)
        close()
    }

    /** 设置：手绘齿轮（不规则外圈 + 8 枚圆头短齿 + 中心孔）→ Ochre */
    val GearBrush: ImageVector = ImageVector.Builder(
        name = "AppBrushGearBrush",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        val s = SolidColor(Ochre)
        // 外圈
        path(
            fill = null, stroke = s, strokeLineWidth = 2.0f,
            strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round
        ) {
            moveTo(12.0f, 4.8f)
            curveTo(16.0f, 4.8f, 19.2f, 8.0f, 19.2f, 12.0f)
            curveTo(19.2f, 16.0f, 16.0f, 19.2f, 12.0f, 19.2f)
            curveTo(8.0f, 19.2f, 4.8f, 16.0f, 4.8f, 12.0f)
            curveTo(4.8f, 8.0f, 8.0f, 4.8f, 12.0f, 4.8f)
            close()
        }
        // 8 枚短齿（长度略异）
        path(
            fill = null, stroke = s, strokeLineWidth = 2.2f,
            strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round
        ) {
            moveTo(12.0f, 4.8f); lineTo(12.0f, 2.4f)
            moveTo(17.1f, 6.9f); lineTo(18.7f, 5.3f)
            moveTo(19.2f, 12.0f); lineTo(21.4f, 12.0f)
            moveTo(17.1f, 17.1f); lineTo(18.7f, 18.7f)
            moveTo(12.0f, 19.2f); lineTo(12.0f, 21.6f)
            moveTo(6.9f, 17.1f); lineTo(5.3f, 18.7f)
            moveTo(4.8f, 12.0f); lineTo(2.6f, 12.0f)
            moveTo(6.9f, 6.9f); lineTo(5.3f, 5.3f)
        }
        // 中心孔
        path(
            fill = null, stroke = s, strokeLineWidth = 1.6f,
            strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round
        ) {
            moveTo(12.0f, 10.4f)
            curveTo(12.9f, 10.4f, 13.6f, 11.1f, 13.6f, 12.0f)
            curveTo(13.6f, 12.9f, 12.9f, 13.6f, 12.0f, 13.6f)
            curveTo(11.1f, 13.6f, 10.4f, 12.9f, 10.4f, 12.0f)
            curveTo(10.4f, 11.1f, 11.1f, 10.4f, 12.0f, 10.4f)
            close()
        }
    }.build()

    /** 收藏 ♥：手绘心形（左右弧不对称、底部尖略偏右）→ Mustard */
    val HeartBrush: ImageVector = solidIcon("AppBrushHeartBrush", Mustard) {
        moveTo(12.2f, 19.4f)
        curveTo(7.6f, 15.9f, 4.9f, 12.8f, 5.1f, 9.4f)
        curveTo(5.3f, 7.0f, 7.0f, 5.5f, 8.7f, 5.5f)
        curveTo(10.1f, 5.5f, 11.2f, 6.4f, 12.0f, 7.7f)
        curveTo(12.8f, 6.4f, 13.9f, 5.5f, 15.3f, 5.5f)
        curveTo(17.0f, 5.5f, 18.7f, 7.0f, 18.9f, 9.4f)
        curveTo(19.1f, 12.8f, 16.4f, 15.9f, 12.2f, 19.4f)
        close()
    }

    /** 标签：手绘书签（顶部系孔圆环 + 底部 V 尖）→ Navy */
    val TagBrush: ImageVector = ImageVector.Builder(
        name = "AppBrushTagBrush",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        val s = SolidColor(Navy)
        // 书签本体
        path(fill = s) {
            moveTo(5.8f, 4.6f)
            curveTo(5.9f, 3.9f, 6.9f, 3.7f, 7.7f, 3.8f)
            curveTo(9.6f, 4.0f, 12.4f, 4.0f, 14.6f, 3.8f)
            curveTo(15.4f, 3.7f, 16.4f, 3.9f, 16.5f, 4.6f)
            lineTo(16.4f, 16.2f)
            curveTo(16.3f, 17.2f, 15.5f, 17.4f, 14.8f, 17.1f)
            curveTo(13.6f, 16.7f, 12.6f, 16.8f, 11.6f, 17.2f)
            curveTo(10.8f, 17.5f, 10.2f, 17.9f, 9.6f, 18.1f)
            curveTo(9.0f, 18.0f, 8.5f, 17.6f, 7.8f, 17.2f)
            curveTo(6.8f, 16.7f, 5.9f, 16.9f, 5.4f, 17.0f)
            curveTo(5.1f, 17.0f, 5.2f, 16.5f, 5.3f, 15.9f)
            lineTo(5.8f, 4.6f)
            close()
        }
        // 顶部系孔（圆环）
        path(
            fill = null, stroke = s, strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round
        ) {
            moveTo(14.6f, 6.6f)
            curveTo(15.2f, 6.6f, 15.7f, 7.1f, 15.7f, 7.7f)
            curveTo(15.7f, 8.3f, 15.2f, 8.8f, 14.6f, 8.8f)
            curveTo(14.0f, 8.8f, 13.5f, 8.3f, 13.5f, 7.7f)
            curveTo(13.5f, 7.1f, 14.0f, 6.6f, 14.6f, 6.6f)
            close()
        }
    }.build()

    /** 链接：两节水彩链环（扁圆交错）→ BlueGrey */
    val LinkBrush: ImageVector = strokeIcon("AppBrushLinkBrush", BlueGrey, 2.0f) {
        // 环 A（左上）
        moveTo(10.0f, 7.0f)
        curveTo(11.6f, 7.0f, 12.8f, 8.2f, 12.8f, 9.8f)
        curveTo(12.8f, 11.4f, 11.6f, 12.6f, 10.0f, 12.6f)
        curveTo(8.4f, 12.6f, 7.2f, 11.4f, 7.2f, 9.8f)
        curveTo(7.2f, 8.2f, 8.4f, 7.0f, 10.0f, 7.0f)
        close()
        // 环 B（右下）
        moveTo(14.2f, 11.0f)
        curveTo(15.8f, 11.0f, 17.0f, 12.2f, 17.0f, 13.8f)
        curveTo(17.0f, 15.4f, 15.8f, 16.6f, 14.2f, 16.6f)
        curveTo(12.6f, 16.6f, 11.4f, 15.4f, 11.4f, 13.8f)
        curveTo(11.4f, 12.2f, 12.6f, 11.0f, 14.2f, 11.0f)
        close()
    }

    /** 返回 ←：手绘箭头（横线微弯 + 两支箭尖线）→ Navy */
    val ArrowBackBrush: ImageVector = strokeIcon("AppBrushArrowBackBrush", Navy, 2.2f) {
        moveTo(18.6f, 12.0f)
        curveTo(15.4f, 11.5f, 11.8f, 12.4f, 8.2f, 11.9f)
        moveTo(8.2f, 11.9f)
        lineTo(10.4f, 8.7f)
        moveTo(8.2f, 11.9f)
        lineTo(10.5f, 15.2f)
    }

    /** 关闭 ✕：两条弯曲斜线（交点略错位）→ BlueGrey */
    val CloseBrush: ImageVector = strokeIcon("AppBrushCloseBrush", BlueGrey, 2.4f) {
        moveTo(7.0f, 7.2f)
        curveTo(9.6f, 9.7f, 14.4f, 14.5f, 17.0f, 17.0f)
        moveTo(17.0f, 7.0f)
        curveTo(14.4f, 9.5f, 9.6f, 14.4f, 7.0f, 17.2f)
    }

    /** 更多 ⋯：三枚手绘圆点（位置/大小微错落）→ Navy */
    val DotsBrush: ImageVector = solidIcon("AppBrushDotsBrush", Navy) {
        // 点 1
        moveTo(8.1f, 12.0f)
        curveTo(8.1f, 11.2f, 8.8f, 10.5f, 9.6f, 10.5f)
        curveTo(10.4f, 10.5f, 11.1f, 11.2f, 11.1f, 12.0f)
        curveTo(11.1f, 12.8f, 10.4f, 13.5f, 9.6f, 13.5f)
        curveTo(8.8f, 13.5f, 8.1f, 12.8f, 8.1f, 12.0f)
        close()
        // 点 2（略低）
        moveTo(11.0f, 12.4f)
        curveTo(11.0f, 11.6f, 11.7f, 11.0f, 12.5f, 11.0f)
        curveTo(13.3f, 11.0f, 14.0f, 11.7f, 14.0f, 12.5f)
        curveTo(14.0f, 13.3f, 13.3f, 13.9f, 12.5f, 13.9f)
        curveTo(11.7f, 13.9f, 11.0f, 13.2f, 11.0f, 12.4f)
        close()
        // 点 3（略高）
        moveTo(14.2f, 11.7f)
        curveTo(14.2f, 10.9f, 14.9f, 10.3f, 15.7f, 10.3f)
        curveTo(16.5f, 10.3f, 17.2f, 11.0f, 17.2f, 11.8f)
        curveTo(17.2f, 12.6f, 16.5f, 13.2f, 15.7f, 13.2f)
        curveTo(14.9f, 13.2f, 14.2f, 12.5f, 14.2f, 11.7f)
        close()
    }

    /** 单页纸（logo 基础图形）：柔角纸形 + 右上折角 + 两行手写墨线 → Navy */
    val PageSingle: ImageVector = ImageVector.Builder(
        name = "AppBrushPageSingle",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        val s = SolidColor(Navy)
        // 纸张轮廓（右上折角）
        path(
            fill = null, stroke = s, strokeLineWidth = 1.8f,
            strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round
        ) {
            moveTo(6.1f, 4.2f)
            curveTo(6.5f, 3.6f, 7.4f, 3.6f, 8.2f, 3.7f)
            curveTo(9.8f, 3.8f, 11.4f, 3.8f, 13.0f, 3.7f)
            curveTo(13.8f, 3.6f, 14.7f, 3.8f, 15.3f, 4.4f)
            curveTo(16.8f, 5.8f, 18.0f, 7.0f, 18.8f, 8.3f)
            curveTo(19.2f, 8.9f, 19.2f, 9.8f, 19.0f, 10.5f)
            curveTo(18.8f, 13.8f, 18.9f, 17.1f, 18.9f, 19.7f)
            curveTo(18.9f, 20.4f, 18.1f, 20.5f, 17.3f, 20.4f)
            curveTo(14.8f, 20.3f, 12.3f, 20.3f, 9.8f, 20.4f)
            curveTo(9.0f, 20.5f, 8.2f, 20.4f, 8.2f, 19.7f)
            curveTo(8.3f, 16.5f, 8.3f, 13.2f, 8.3f, 10.0f)
            curveTo(8.3f, 8.9f, 7.6f, 8.1f, 6.9f, 7.4f)
            curveTo(6.1f, 6.6f, 6.2f, 5.0f, 6.1f, 4.2f)
            close()
        }
        // 折角斜线
        path(
            fill = null, stroke = s, strokeLineWidth = 1.8f,
            strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round
        ) {
            moveTo(15.2f, 4.5f)
            curveTo(16.5f, 5.7f, 17.7f, 6.9f, 18.7f, 8.2f)
        }
        // 两行手写墨线
        path(
            fill = null, stroke = s, strokeLineWidth = 1.6f,
            strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round
        ) {
            moveTo(10.2f, 9.2f)
            curveTo(12.2f, 9.0f, 14.6f, 9.2f, 16.4f, 9.1f)
            moveTo(10.2f, 12.1f)
            curveTo(12.8f, 11.9f, 15.3f, 12.2f, 16.6f, 12.0f)
        }
    }.build()

    /** 撤销 ↩：手绘回环弧线 + 左向箭尖 → Navy */
    val UndoBrush: ImageVector = strokeIcon("AppBrushUndoBrush", Navy, 2.2f) {
        moveTo(18.2f, 9.0f)
        curveTo(18.5f, 13.8f, 15.9f, 17.6f, 11.6f, 18.0f)
        moveTo(11.6f, 18.0f)
        lineTo(14.0f, 15.3f)
        moveTo(11.6f, 18.0f)
        lineTo(14.0f, 20.7f)
    }

    /** 粗体：手写衬线 B（竖笔 + 上下两弧 + 顶底衬线）→ Navy */
    val BoldBrush: ImageVector = strokeIcon("AppBrushBoldBrush", Navy, 2.6f) {
        // 竖笔（微斜）
        moveTo(7.2f, 5.4f)
        curveTo(7.1f, 8.2f, 7.2f, 11.9f, 7.3f, 18.6f)
        // 上弧（小）
        moveTo(7.2f, 6.3f)
        curveTo(9.6f, 6.0f, 12.4f, 6.2f, 13.7f, 7.4f)
        curveTo(14.9f, 8.5f, 14.6f, 10.5f, 13.4f, 11.5f)
        curveTo(12.2f, 12.4f, 9.7f, 12.4f, 7.2f, 12.2f)
        // 下弧（大）
        moveTo(7.3f, 12.8f)
        curveTo(10.4f, 12.6f, 13.8f, 12.9f, 15.3f, 14.4f)
        curveTo(16.8f, 15.9f, 16.3f, 18.5f, 14.3f, 19.3f)
        curveTo(12.3f, 20.0f, 9.5f, 19.9f, 7.3f, 19.6f)
        // 顶底衬线
        moveTo(5.5f, 5.3f)
        curveTo(6.6f, 5.1f, 7.9f, 5.1f, 8.6f, 5.3f)
        moveTo(5.7f, 18.7f)
        curveTo(6.8f, 18.4f, 8.0f, 18.5f, 8.7f, 18.7f)
    }

    /** 斜体：手写衬线 I（斜置竖笔 + 顶底斜衬线）→ BlueGrey */
    val ItalicBrush: ImageVector = strokeIcon("AppBrushItalicBrush", BlueGrey, 2.4f) {
        moveTo(8.6f, 5.6f)
        curveTo(10.2f, 9.4f, 13.8f, 14.6f, 16.0f, 18.4f)
        moveTo(6.4f, 5.4f)
        curveTo(8.6f, 5.0f, 10.6f, 5.2f, 11.4f, 5.4f)
        moveTo(13.6f, 18.7f)
        curveTo(15.2f, 18.3f, 17.0f, 18.5f, 18.2f, 18.7f)
    }

    /** 下划线：手绘 U 形底弧（圆头两端略扬）→ Ochre */
    val UnderlineBrush: ImageVector = strokeIcon("AppBrushUnderlineBrush", Ochre, 2.2f) {
        moveTo(6.0f, 7.2f)
        curveTo(6.1f, 10.0f, 6.0f, 14.4f, 8.2f, 16.4f)
        curveTo(10.4f, 18.4f, 13.6f, 18.4f, 15.8f, 16.4f)
        curveTo(18.0f, 14.4f, 17.9f, 10.0f, 18.0f, 7.2f)
    }

    /** 减号 −：短横线（圆头两端微弯）→ Navy */
    val MinusBrush: ImageVector = strokeIcon("AppBrushMinusBrush", Navy, 3.0f) {
        moveTo(5.8f, 12.2f)
        curveTo(10.2f, 11.4f, 13.8f, 11.5f, 18.2f, 12.1f)
    }
}
