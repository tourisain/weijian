package com.tourisain.weijian.presentation.widget

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.tourisain.weijian.MainActivity
import com.tourisain.weijian.util.DeepLinkResolver

/**
 * 桌面小组件的「点某条笔记」接收器。
 *
 * 集合型小组件的点击走「模板 + 填充」机制：Launcher 把每行的 fill-in intent
 * （带 noteId）合并进模板 Intent 后发出广播，这里读出来再拉起 Activity。
 *
 * 走广播而不是直接用 Activity 模板，是 Android 官方集合型小组件示例的做法 ——
 * 实测直接用 Activity 模板时点击不触发。
 */
class NoteWidgetClickReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != NoteWidgetUpdater.ACTION_OPEN_NOTE) return
        val noteId = intent.getStringExtra(DeepLinkResolver.EXTRA_NOTE_ID) ?: return
        val route = DeepLinkResolver.resolve(routeTo = null, fillInNoteId = noteId) ?: return

        context.startActivity(
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra("route_to", route)
            }
        )
    }
}
