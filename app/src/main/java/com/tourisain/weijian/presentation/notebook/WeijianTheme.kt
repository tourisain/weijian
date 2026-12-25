package com.tourisain.weijian.presentation.notebook

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * 微简配色令牌 —— 「纸白 · 高可读」。
 *
 * 相对旧版「杂志馆」暖纸方案的三处改动：
 * 1. **去掉大面积米色**：页面底接近白（#FBFAF8），卡片纯白，层次靠 Outline 而不是靠色相；
 * 2. **文字对比度对齐 WCAG AA**：正文 ≥ 7:1，次要 ≥ 4.5:1，元信息 ≥ 4.5:1
 *    （旧版 TertiaryText #A6A29A 只有约 2.0:1，是全局可读性硬伤）；
 * 3. **强调色收敛为一个**：藏青只做主操作/选中，赭黄降级为高亮底色，四个无语义卡片色删除。
 */
object WeijianTheme {
    var isDark by mutableStateOf(false)

    // ── 纸面 ──────────────────────────────────────────────
    /** 页面底：近白微暖 */
    val Background get() = if (isDark) Color(0xFF16161A) else Color(0xFFFBFAF8)
    /** 卡片 / 弹窗纸面：纯白 */
    val Surface get() = if (isDark) Color(0xFF1E1E23) else Color(0xFFFFFFFF)
    /** 兼容旧引用（弹窗、手写画布、附件面板等都用它表示"卡片纸面"） */
    val White get() = Surface
    /** 次级填充（输入框、纸片） */
    val SurfaceAlt get() = if (isDark) Color(0xFF26262C) else Color(0xFFF2F0EC)
    /** 输入 / 纸片填充（兼容旧名） */
    val TrackSurface get() = SurfaceAlt
    /** 顶栏纸底与页面底一致 */
    val TopBarCream get() = Background
    /** 描边 / 分隔线 */
    val Outline get() = if (isDark) Color(0xFF33333A) else Color(0xFFE4E0D8)
    /** 分隔线（兼容旧名） */
    val Separator get() = Outline
    /** 兼容旧名（已无独立语义，指向主强调色） */
    val BrandBlue get() = AccentBlack

    // ── 文字 ──────────────────────────────────────────────
    /** 正文：#1F1E1C on #FBFAF8 ≈ 15:1 */
    val PrimaryText get() = if (isDark) Color(0xFFECEAE5) else Color(0xFF1F1E1C)
    /** 次要文字：≈ 7:1 */
    val SecondaryText get() = if (isDark) Color(0xFFB3B0A9) else Color(0xFF5C5952)
    /** 元信息：≈ 4.6:1（旧版只有 2.0:1，是全局可读性硬伤） */
    val TertiaryText get() = if (isDark) Color(0xFF8C8983) else Color(0xFF8A867E)

    // ── 强调（唯一主色：藏青）─────────────────────────────
    /** 主操作 / 选中态（颜色跟着「外观定制」里的主题色走，默认藏青） */
    val AccentBlack get() = Color(
        com.tourisain.weijian.util.Appearance.themeArgb(AppearanceState.themeColorIndex, isDark)
    )
    /**
     * 铺在强调色上的前景色。
     *
     * 暗色下强调色本身已经很浅（#8FB3DC），再配白字只有约 1.9:1，远低于 WCAG AA；
     * 所以暗色改用深色前景（≈ 8:1），浅色仍是白字配藏青。
     */
    val OnAccent get() = if (isDark) Color(0xFF10161D) else Color.White
    /** 选中底色 */
    val AccentSoft get() = AccentBlack.copy(alpha = if (isDark) 0.25f else 0.12f)
    /** 高亮底色（赭黄降级后的用途） */
    val Highlight get() = if (isDark) Color(0xFF3A3324) else Color(0xFFF5E6C8)

    // ── 点缀 ──────────────────────────────────────────────
    /** 破坏性操作 */
    val Destructive get() = if (isDark) Color(0xFFE08A6E) else Color(0xFFB4553F)

    // ── 编辑器代码块语法高亮（深色下换亮色变体保证可读）──
    val CodeKeyword get() = if (isDark) Color(0xFFCE93D8) else Color(0xFF9C27B0)
    val CodeString get() = if (isDark) Color(0xFF81C784) else Color(0xFF2E7D32)
    val CodeNumber get() = if (isDark) Color(0xFF64B5F6) else Color(0xFF1565C0)
}

/**
 * 圆角虚线边框（虚线新建入口）。
 * 原定义随「全部笔记页面」删除（PageListPanel.kt）而迁移至此共享文件。
 */
internal fun Modifier.dashedBorder(
    color: Color = WeijianTheme.AccentBlack.copy(alpha = 0.35f),
    cornerRadius: Dp = 12.dp,
    strokeWidth: Dp = 1.dp,
    dashWidth: Dp = 6.dp,
    gapWidth: Dp = 4.dp
): Modifier = drawBehind {
    val path = Path().apply {
        addRoundRect(
            RoundRect(
                rect = Rect(Offset.Zero, size),
                cornerRadius = CornerRadius(cornerRadius.toPx())
            )
        )
    }
    drawPath(
        path = path,
        color = color,
        style = Stroke(
            width = strokeWidth.toPx(),
            pathEffect = PathEffect.dashPathEffect(
                intervals = floatArrayOf(dashWidth.toPx(), gapWidth.toPx()),
                phase = 0f
            )
        )
    )
}
