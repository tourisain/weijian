package com.tourisain.weijian.presentation.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.os.Bundle

/**
 * 列表型桌面小组件（「微简 · 最近」）。
 *
 * 与旧的 [NoteWidgetProvider]（静态「快速新建」卡片）并存：
 * 旧卡片只有一个新建按钮，新卡片能看到最近写的笔记 —— 两种用法各有场景，不互相替代。
 */
class NoteListWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        appWidgetIds.forEach { id ->
            NoteWidgetUpdater.updateListWidget(context, appWidgetManager, id)
        }
        // 首次铺视图后还要让系统立刻拉一次数据
        NoteWidgetUpdater.refresh(context)
    }

    /** 桌面刷新周期到了 */
    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle
    ) {
        NoteWidgetUpdater.updateListWidget(context, appWidgetManager, appWidgetId)
    }

    /** 数据变了：内部广播触发刷新 */
    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == NoteWidgetUpdater.ACTION_REFRESH) {
            NoteWidgetUpdater.refresh(context)
        }
    }
}
