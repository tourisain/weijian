package com.tourisain.weijian.presentation.widget

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import android.widget.RemoteViewsService
import com.tourisain.weijian.MainActivity
import com.tourisain.weijian.R
import com.tourisain.weijian.data.repository.NoteRepository
import com.tourisain.weijian.data.repository.UserRepository
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

/**
 * 列表型小组件的 RemoteViews 工厂。
 *
 * 关键约束（都是踩过才知道的）：
 * - **onDataSetChanged 是同步回调**，不能挂协程，要用 runBlocking 读库
 * - **不放 EditText**：RemoteViews 里的输入框在多数桌面不可用（平台限制，不是偷懒）
 * - **限条数**：RemoteViews 走 Binder 有事务大小上限，铺多了会 TransactionTooSizeException
 * - **排除私密笔记**：DAO 查询已带 is_locked = 0，隐私笔记不会出现在桌面
 *
 * 参考：note-gen（★12,987）模块划分 + Android 官方 views-widgets-samples（★5,151）。
 */
class NoteRemoteViewsFactory(
    private val context: Context
) : RemoteViewsService.RemoteViewsFactory {

    private var notes: List<com.tourisain.weijian.data.database.entity.NoteEntity> = emptyList()

    override fun onCreate() = Unit

    override fun onDataSetChanged() {
        notes = runCatching { loadNotes() }.getOrElse { emptyList() }
    }

    override fun onDestroy() {
        notes = emptyList()
    }

    override fun getCount(): Int = notes.size

    override fun getViewAt(position: Int): RemoteViews {
        val note = notes.getOrNull(position) ?: return buildLoadingView()
        val views = RemoteViews(context.packageName, R.layout.widget_note_list_item)

        // 标题：空标题回退到正文首行，否则显示"无标题"
        val title = note.title.trim().ifEmpty {
            note.content.lineSequence()
                .map { it.trim() }
                .firstOrNull { it.isNotEmpty() && !it.startsWith("#") }
                ?.take(40)
                ?.ifEmpty { null }
                ?: context.getString(R.string.widget_note_untitled)
        }
        views.setTextViewText(R.id.widget_item_title, title)
        views.setTextViewText(
            R.id.widget_item_time,
            WidgetTimeFormatter.format(note.createdAt, System.currentTimeMillis())
        )

        // 点条目 → 直接打开那篇笔记。
        //
        // 集合型小组件的点击必须走「模板 + 填充」机制：
        // 模板 PendingIntent 挂在 ListView 上（NoteWidgetUpdater 里设置），
        // 每行用 setOnClickFillInIntent 塞进自己的 noteId，Launcher 合并后发出。
        // 直接给行挂 setOnClickPendingIntent 不会被 ListView 转发（点了没反应）。
        // 官方示例（views-widgets-samples）也是挂在具体子 View 上，这里挂标题 TextView。
        views.setOnClickFillInIntent(R.id.widget_item_title, fillInIntent(note.id))
        return views
    }

    override fun getLoadingView(): RemoteViews = buildLoadingView()

    private fun buildLoadingView(): RemoteViews {
        val views = RemoteViews(context.packageName, R.layout.widget_note_list_item)
        views.setTextViewText(R.id.widget_item_title, context.getString(R.string.widget_note_loading))
        views.setTextViewText(R.id.widget_item_time, "")
        return views
    }

    override fun getViewTypeCount(): Int = 1

    override fun getItemId(position: Int): Long = position.toLong()

    override fun hasStableIds(): Boolean = false

    /**
     * 行的填充 Intent：带上目标笔记 id。
     *
     * 模板 PendingIntent（指向 MainActivity）在 NoteWidgetUpdater 里挂在 ListView 上，
     * Launcher 会把这里的 extras 合并进模板 Intent 一起发出。
     */
    private fun fillInIntent(noteId: String): Intent {
        return Intent().putExtra(NoteWidgetUpdater.EXTRA_NOTE_ID, noteId)
    }

    private fun loadNotes(): List<com.tourisain.weijian.data.database.entity.NoteEntity> {
        val entryPoint = EntryPointAccessors.fromApplication(
            context.applicationContext,
            NoteWidgetEntryPoint::class.java
        )
        val userId = runBlocking { entryPoint.userRepository().currentUserId.first() }
        return runBlocking {
            entryPoint.noteRepository().getRecentNotesSync(userId, NoteWidgetUpdater.MAX_VISIBLE_NOTES)
        }
    }
}

/** 小组件进程拿 Hilt 依赖（与 BackupWorker 同一套模式）。 */
@EntryPoint
@InstallIn(SingletonComponent::class)
interface NoteWidgetEntryPoint {
    fun noteRepository(): NoteRepository
    fun userRepository(): UserRepository
}
