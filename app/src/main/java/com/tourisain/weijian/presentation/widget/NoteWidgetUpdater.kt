package com.tourisain.weijian.presentation.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.RemoteViews
import com.tourisain.weijian.MainActivity
import com.tourisain.weijian.R

/**
 * 列表型小组件的刷新工具。
 *
 * 数据变了要通知桌面重拉：notifyAppWidgetViewDataChanged 告诉系统
 * 「这个 widget 的 collection 数据变了」，系统随后回调工厂的 onDataSetChanged。
 */
object NoteWidgetUpdater {

    /** 桌面小组件最多显示几条（RemoteViews 有 Binder 事务大小上限，不能铺太多） */
    const val MAX_VISIBLE_NOTES = 5

    /** 小组件点击条目时携带的笔记 id（fill-in intent） */
    const val EXTRA_NOTE_ID = com.tourisain.weijian.util.DeepLinkResolver.EXTRA_NOTE_ID

    /** 内部广播：数据变了，请求刷新 */
    const val ACTION_REFRESH = "com.tourisain.weijian.action.WIDGET_REFRESH"

    /** 内部广播：点了某条笔记，打开它 */
    const val ACTION_OPEN_NOTE = "com.tourisain.weijian.action.WIDGET_OPEN_NOTE"

    /** 通知所有列表型小组件重拉数据 */
    fun refresh(context: Context) {
        val manager = AppWidgetManager.getInstance(context) ?: return
        val ids = manager.getAppWidgetIds(ComponentName(context, NoteListWidgetProvider::class.java))
        if (ids.isEmpty()) return
        manager.notifyAppWidgetViewDataChanged(ids, R.id.widget_list)
    }

    /** 重建所有列表型小组件的视图（挂上 service intent + 底部新建按钮） */
    fun updateAll(context: Context) {
        val manager = AppWidgetManager.getInstance(context) ?: return
        val ids = manager.getAppWidgetIds(ComponentName(context, NoteListWidgetProvider::class.java))
        ids.forEach { id -> updateListWidget(context, manager, id) }
    }

    /** 重建某个列表型小组件的视图（挂上 service intent + 底部新建按钮） */
    fun updateListWidget(context: Context, manager: AppWidgetManager, appWidgetId: Int) {
        val views = RemoteViews(context.packageName, R.layout.widget_note_list)

        // ListView 的数据源指向 RemoteViewsService
        val serviceIntent = Intent(context, NoteWidgetService::class.java).apply {
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
            // 数据必须可信：系统会校验 widget 的 data 与 service 是否同属一个应用
            data = Uri.parse("content://${context.packageName}/widget/$appWidgetId")
        }
        views.setRemoteAdapter(R.id.widget_list, serviceIntent)
        views.setEmptyView(R.id.widget_list, R.id.widget_list_empty)

        // 集合型小组件的点击模板：挂在 ListView 上，每行用 fill-in intent 带上自己的 noteId，
        // Launcher 合并后发出（不给行挂 setOnClickPendingIntent 不会被转发）。
        views.setPendingIntentTemplate(R.id.widget_list, openNoteTemplate(context, appWidgetId))

        // 底部「新建笔记」按钮：走现有 create_type=text 入口
        views.setOnClickPendingIntent(R.id.widget_add, createNoteIntent(context, appWidgetId))

        manager.updateAppWidget(appWidgetId, views)
    }

    private fun createNoteIntent(context: Context, requestCode: Int): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("create_type", "text")
        }
        return PendingIntent.getActivity(
            context, requestCode, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    /**
     * 列表项点击的模板 PendingIntent（广播）。
     *
     * 走广播而不是直接启动 Activity —— 这是 Android 官方集合型小组件示例的做法：
     * Launcher 把每行的 fill-in intent（noteId）合并进模板 Intent 后发出广播，
     * 由 [NoteWidgetClickReceiver] 自己读 extras 再拉起 Activity。
     * 直接用 Activity 模板在部分 Launcher 上不触发（实测点了没反应）。
     *
     * 两个硬要求（缺一个就收不到 extras）：
     * - 必须 FLAG_MUTABLE：不可变的 PendingIntent 收不到填充内容
     * - 必须带 data URI：Intent 比较时 extras 被忽略，靠 data 区分实例
     */
    private fun openNoteTemplate(context: Context, requestCode: Int): PendingIntent {
        val intent = Intent(context, NoteWidgetClickReceiver::class.java).apply {
            action = ACTION_OPEN_NOTE
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, requestCode)
            data = Uri.parse("${Intent.URI_INTENT_SCHEME}#widget/note/$requestCode")
        }
        return PendingIntent.getBroadcast(
            context, requestCode, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
        )
    }
}
