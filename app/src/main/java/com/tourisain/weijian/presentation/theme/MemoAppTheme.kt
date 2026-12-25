package com.tourisain.weijian.presentation.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.isSpecified

// 经典主题的 Material 组件配色对齐「纸白 · 高可读」（2026-11-05）。
//
// 此前这里用的是旧「杂志馆」亮蓝主色（Primary500 #0066FF），导致所有 Material 组件
// ——下拉菜单、开关、输入框、对话框——在纸白界面里是突兀的蓝，与页面强调色（藏青）打架。
// 现在与 WeijianTheme 逐项对齐：藏青是唯一强调色，赭黄只做点缀。
private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF8FB3DC),
    onPrimary = Color(0xFF16202B),
    secondary = Color(0xFF9AAE9B),
    onSecondary = Color(0xFF16202B),
    tertiary = Color(0xFFD8B37A),
    onTertiary = Color(0xFF16202B),
    background = Color(0xFF16161A),
    surface = Color(0xFF1E1E23),
    surfaceVariant = Color(0xFF26262C),
    onBackground = Color(0xFFECEAE5),
    onSurface = Color(0xFFECEAE5),
    onSurfaceVariant = Color(0xFFB3B0A9),
    outline = Color(0xFF33333A),
    outlineVariant = Color(0xFF2A2A30),
    error = Color(0xFFE08A6E),
    onError = Color(0xFF16202B)
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF2F4A6D),
    onPrimary = Color.White,
    secondary = Color(0xFF5C6B57),
    onSecondary = Color.White,
    tertiary = Color(0xFFB98B4E),
    onTertiary = Color.White,
    background = Color(0xFFFBFAF8),
    surface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFFF2F0EC),
    onBackground = Color(0xFF1F1E1C),
    onSurface = Color(0xFF1F1E1C),
    onSurfaceVariant = Color(0xFF5C5952),
    outline = Color(0xFFE4E0D8),
    outlineVariant = Color(0xFFEDE9E1),
    error = Color(0xFFB4553F),
    onError = Color.White
)

val IosLightColorScheme = lightColorScheme(
    primary = IosBlue,
    secondary = IosGreen,
    tertiary = IosPurple,
    background = IosBackground,
    surface = IosCard,
    surfaceVariant = IosCardSecondary,
    onPrimary = IosTextOnPrimary,
    onSecondary = IosTextOnSecondary,
    onTertiary = IosTextOnTertiary,
    onBackground = IosTextPrimary,
    onSurface = IosTextPrimary,
    onSurfaceVariant = IosTextSecondary,
    error = IosRed,
    onError = IosTextOnError
)

val IosDarkColorScheme = darkColorScheme(
    primary = IosBlueDark,
    secondary = IosGreenDark,
    tertiary = IosPurpleDark,
    background = IosBackgroundDark,
    surface = IosCardDark,
    surfaceVariant = IosCardSecondaryDark,
    onPrimary = IosTextOnPrimaryDark,
    onSecondary = IosTextOnSecondaryDark,
    onTertiary = IosTextOnTertiaryDark,
    onBackground = IosTextPrimaryDark,
    onSurface = IosTextPrimaryDark,
    onSurfaceVariant = IosTextSecondaryDark,
    error = IosRedDark,
    onError = IosTextOnErrorDark
)

private val PaperLightColorScheme = lightColorScheme(
    primary = Color(0xFFFFB800),
    secondary = Color(0xFF3A7D44),
    tertiary = Color(0xFF5A6F8F),
    background = Color(0xFFFAF8F2),
    surface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFFF0EDE5),
    onPrimary = Color(0xFF1D1D1F),
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = Color(0xFF1D1D1F),
    onSurface = Color(0xFF1D1D1F),
    onSurfaceVariant = Color(0xFF6E6E73),
    error = Error500,
    onError = Color.White
)

private val SageLightColorScheme = lightColorScheme(
    primary = Color(0xFF4B8F6A),
    secondary = Color(0xFFFFB800),
    tertiary = Color(0xFF5E7A9A),
    background = Color(0xFFF3F7F1),
    surface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFFE7EFE3),
    onPrimary = Color.White,
    onSecondary = Color(0xFF1D1D1F),
    onTertiary = Color.White,
    onBackground = Color(0xFF1D1D1F),
    onSurface = Color(0xFF1D1D1F),
    onSurfaceVariant = Color(0xFF5F6F62),
    error = Error500,
    onError = Color.White
)

private val GraphiteDarkColorScheme = darkColorScheme(
    primary = Color(0xFFFFC44D),
    secondary = Color(0xFF64D2A0),
    tertiary = Color(0xFF9BB7FF),
    background = Color(0xFF111113),
    surface = Color(0xFF1F1F22),
    surfaceVariant = Color(0xFF2D2D31),
    onPrimary = Color(0xFF1D1D1F),
    onSecondary = Color(0xFF111113),
    onTertiary = Color(0xFF111113),
    onBackground = Color.White,
    onSurface = Color.White,
    onSurfaceVariant = Color(0xFFC7C7CC),
    error = Color(0xFFFF5A5F),
    onError = Color.White
)

@Composable
fun MemoAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    themeMode: String = "classic",
    appFont: String = "system",
    textScale: String = "normal",
    content: @Composable () -> Unit
) {
    // 经典（杂志馆）主题固定暖纸配色：不使用壁纸动态取色，保证暗色下 Material 组件与纸面一致（D4）
    val colorScheme = when {
        themeMode == "classic" -> if (darkTheme) DarkColorScheme else LightColorScheme
        themeMode == "paper" && !darkTheme -> PaperLightColorScheme
        themeMode == "sage" && !darkTheme -> SageLightColorScheme
        themeMode == "graphite" -> GraphiteDarkColorScheme
        themeMode == "ios" && darkTheme -> IosDarkColorScheme
        themeMode == "ios" -> IosLightColorScheme
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = (if (themeMode == "ios") IosTypography else Typography).withAppearance(appFont, textScale),
        content = content
    )
}

private fun Typography.withAppearance(appFont: String, textScale: String): Typography {
    val family = when (appFont) {
        "serif" -> FontFamily.Serif
        "mono" -> FontFamily.Monospace
        else -> FontFamily.Default
    }
    val scale = when (textScale) {
        "compact" -> 0.92f
        "large" -> 1.12f
        else -> 1f
    }
    return copy(
        displayLarge = displayLarge.applyAppearance(family, scale),
        displayMedium = displayMedium.applyAppearance(family, scale),
        displaySmall = displaySmall.applyAppearance(family, scale),
        headlineLarge = headlineLarge.applyAppearance(family, scale),
        headlineMedium = headlineMedium.applyAppearance(family, scale),
        headlineSmall = headlineSmall.applyAppearance(family, scale),
        titleLarge = titleLarge.applyAppearance(family, scale),
        titleMedium = titleMedium.applyAppearance(family, scale),
        titleSmall = titleSmall.applyAppearance(family, scale),
        bodyLarge = bodyLarge.applyAppearance(family, scale),
        bodyMedium = bodyMedium.applyAppearance(family, scale),
        bodySmall = bodySmall.applyAppearance(family, scale),
        labelLarge = labelLarge.applyAppearance(family, scale),
        labelMedium = labelMedium.applyAppearance(family, scale),
        labelSmall = labelSmall.applyAppearance(family, scale)
    )
}

private fun TextStyle.applyAppearance(fontFamily: FontFamily, scale: Float): TextStyle {
    return copy(
        fontFamily = fontFamily,
        fontSize = fontSize.scaledBy(scale),
        lineHeight = lineHeight.scaledBy(scale)
    )
}

private fun TextUnit.scaledBy(scale: Float): TextUnit {
    return if (isSpecified) this * scale else this
}
