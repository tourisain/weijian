package com.tourisain.weijian.presentation.common

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * 宽屏时把页面内容收在中间一栏（≤ 720dp）并居中。
 *
 * MD3 的列表宽度指引：平板上文字横跨整块屏会很难读，一行字跑 1400dp 是灾难。
 * 只包内容宽度，不动页面内部结构 —— 各页自己的滚动照旧。
 */
@Composable
fun ReadableWidth(content: @Composable () -> Unit) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Box(modifier = Modifier.widthIn(max = 720.dp).fillMaxSize()) {
            content()
        }
    }
}
