package com.tourisain.weijian.presentation.common

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper

/**
 * 从 Context 向上解包查找宿主 Activity。
 *
 * Compose 中通过 LocalContext 拿到的 Context 可能被 ContextWrapper 包裹
 * （Preview、自定义 ThemeWrapper、Dialog 宿主等），直接 `as Activity` 会崩溃。
 * 此扩展逐层解包，找不到时返回 null，调用方可安全降级。
 */
fun Context.findActivity(): Activity? {
    var current: Context? = this
    while (current is ContextWrapper) {
        if (current is Activity) return current
        current = current.baseContext
    }
    return null
}