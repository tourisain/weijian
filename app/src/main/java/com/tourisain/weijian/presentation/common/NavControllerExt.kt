package com.tourisain.weijian.presentation.common

import android.os.SystemClock
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import com.tourisain.weijian.util.ErrorReporter

fun NavController.navigateStable(route: String) {
    if (!NavigationClickGuard.accept(route)) return
    if (currentBackStackEntry?.destination?.route == route) return
    runCatching {
        navigate(route) {
            launchSingleTop = true
        }
    }.onFailure { error ->
        NavigationClickGuard.reset()
        ErrorReporter.reportException(context, error)
    }
}

fun NavController.navigateTopLevelStable(route: String) {
    if (!NavigationClickGuard.accept(route)) return
    if (currentBackStackEntry?.destination?.route == route) return
    runCatching {
        navigate(route) {
            popUpTo(graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }.onFailure { error ->
        NavigationClickGuard.reset()
        ErrorReporter.reportException(context, error)
    }
}

fun NavController.popBackStackStable(fallbackRoute: String? = null) {
    runCatching { popBackStack() }
        .getOrDefault(false)
        .takeIf { it }
        ?: fallbackRoute?.let { navigateStable(it) }
}

/**
 * 从二级页面返回：**统一先回到首页**。
 *
 * 光靠 `popBackStack()` 只会回到「栈里的上一页」，而那一页未必是首页
 * （深链直接进二级页时栈里就没有首页）；pop 失败时按返回更是毫无反应。
 * 这里统一 pop 到起始目的地（首页），首页不在栈里时补一条记录。
 */
fun NavController.popBackToHome() {
    val homeId = graph.findStartDestination().id
    val popped = runCatching { popBackStack(homeId, inclusive = false) }.getOrDefault(false)
    if (!popped) {
        // 首页不在栈里（深链直接进了二级页）：清栈后把首页放上去
        runCatching {
            navigate(HOME_ROUTE) {
                popUpTo(homeId) { inclusive = true }
                launchSingleTop = true
            }
        }.onFailure { NavigationClickGuard.reset() }
    }
}

/** 首页路由（不带参数；三个 query 参数都有默认值，可省略） */
const val HOME_ROUTE = "notebook_view"

private object NavigationClickGuard {
    private const val MIN_NAVIGATION_INTERVAL_MS = 450L
    private var lastRoute: String = ""
    private var lastAt: Long = 0L

    fun accept(route: String): Boolean {
        val now = SystemClock.elapsedRealtime()
        val accept = route != lastRoute || now - lastAt >= MIN_NAVIGATION_INTERVAL_MS
        if (accept) {
            lastRoute = route
            lastAt = now
        }
        return accept
    }

    fun reset() {
        lastRoute = ""
        lastAt = 0L
    }
}
