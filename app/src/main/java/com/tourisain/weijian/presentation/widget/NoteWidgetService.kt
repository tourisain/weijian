package com.tourisain.weijian.presentation.widget

import android.content.Intent
import android.widget.RemoteViewsService

/**
 * 桌面小组件的数据服务：把最近笔记交给 RemoteViews 渲染。
 *
 * 为什么必须用 RemoteViewsService 而不是在 onUpdate 里全量铺：
 * RemoteViews 走 Binder 传输，**有事务大小上限**，铺多了会 TransactionTooLargeException。
 * 用 Service + RemoteViewsFactory 才能让桌面按需拉行（Lazy）。
 *
 * 参考实现：note-gen（★12,987）的模块划分思路 + Android 官方 views-widgets-samples（★5,151）。
 */
class NoteWidgetService : RemoteViewsService() {
    override fun onGetViewFactory(intent: Intent): RemoteViewsFactory {
        return NoteRemoteViewsFactory(applicationContext)
    }
}
