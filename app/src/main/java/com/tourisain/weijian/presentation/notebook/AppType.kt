package com.tourisain.weijian.presentation.notebook

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * 微简字阶 —— 「纸白 · 高可读」。
 *
 * 规则：**衬线只用在标题**（这是微简的辨识度），正文一律无衬线。
 * 正文 15sp（旧版 14sp，中文小字号可读性更好），元信息 12sp 且配新的 TertiaryText（对比度 ≥ 4.5:1）。
 * 颜色全部取自 [WeijianTheme] 令牌。
 */
object AppType {
    /** 页面大标题：衬线 Medium（唯一保留杂志感的地方） */
    val Display = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Medium,
        fontSize = 26.sp,
        lineHeight = 32.sp,
        color = WeijianTheme.PrimaryText
    )

    /** 笔记标题：衬线 Medium */
    val Title = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Medium,
        fontSize = 20.sp,
        lineHeight = 26.sp,
        color = WeijianTheme.PrimaryText
    )

    /** 斜体副标题（英文小字） */
    val Subtitle = TextStyle(
        fontFamily = FontFamily.Serif,
        fontStyle = FontStyle.Italic,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 19.sp,
        color = WeijianTheme.SecondaryText
    )

    /** 分组标题：无衬线 Medium */
    val Heading = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        color = WeijianTheme.PrimaryText
    )

    /** 编辑器正文：无衬线，行距 1.53 倍 */
    val BodyLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 17.sp,
        lineHeight = 26.sp,
        color = WeijianTheme.PrimaryText
    )

    /** 列表正文：无衬线 */
    val Body = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 23.sp,
        color = WeijianTheme.PrimaryText
    )

    /** 按钮 / 标签文字 */
    val Label = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        color = WeijianTheme.PrimaryText
    )

    /** 元信息（时间戳、计数、说明） */
    val Caption = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        color = WeijianTheme.TertiaryText
    )
}
