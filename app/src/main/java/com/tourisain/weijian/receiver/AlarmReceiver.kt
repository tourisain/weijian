package com.tourisain.weijian.receiver

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.tourisain.weijian.MainActivity
import com.tourisain.weijian.R
import com.tourisain.weijian.util.ReminderManager
import com.tourisain.weijian.util.ReminderSchedule

/**
 * 提醒通知与「稍后提醒」。
 *
 * 通知上有两条动作按钮（稍后 10 分钟 / 明天 9:00）：点一下直接重新排期，
 * 不用进 App —— 参照 Tasks.org 把 snooze 当作提醒产品的一等公民（调研见方案文档 §2.12）。
 */
class AlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        // 分支一：稍后提醒 → 重新排期，不弹通知
        if (intent.action == ACTION_SNOOZE) {
            handleSnooze(context, intent)
            return
        }

        val id = intent.getStringExtra(EXTRA_ID).orEmpty()
        val title = intent.getStringExtra(EXTRA_TITLE) ?: context.getString(R.string.app_name)
        val message = intent.getStringExtra(EXTRA_MESSAGE).orEmpty()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            Log.d("AlarmReceiver", "Notification skipped because POST_NOTIFICATIONS is not granted: $id")
            return
        }

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            notificationManager.createNotificationChannel(
                NotificationChannel(
                    CHANNEL_ID,
                    context.getString(R.string.reminder_notifications),
                    NotificationManager.IMPORTANCE_HIGH
                )
            )
        }

        val openIntent = Intent(context, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            context,
            id.hashCode(),
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .apply {
                // 稍后 10 分钟
                addAction(
                    android.R.drawable.ic_popup_sync,
                    context.getString(R.string.reminder_snooze_ten_minutes),
                    snoozePendingIntent(context, id, title, message, ReminderSchedule.Snooze.TEN_MINUTES, 1)
                )
                // 明天 9:00
                addAction(
                    android.R.drawable.ic_popup_sync,
                    context.getString(R.string.reminder_snooze_tomorrow),
                    snoozePendingIntent(context, id, title, message, ReminderSchedule.Snooze.TOMORROW_MORNING, 2)
                )
            }
            .build()

        notificationManager.notify(id.hashCode(), notification)
        Log.d("AlarmReceiver", "Reminder notification shown: $id")
    }

    /** 稍后提醒：算出新时刻并重新排期 */
    private fun handleSnooze(context: Context, intent: Intent) {
        val id = intent.getStringExtra(EXTRA_ID).orEmpty()
        if (id.isEmpty()) return
        val snooze = ReminderSchedule.Snooze.from(intent.getStringExtra(EXTRA_SNOOZE)) ?: return
        val title = intent.getStringExtra(EXTRA_TITLE) ?: context.getString(R.string.app_name)
        val message = intent.getStringExtra(EXTRA_MESSAGE).orEmpty()
        val target = ReminderSchedule.snoozeTarget(System.currentTimeMillis(), snooze)
        ReminderManager(context).scheduleReminder(id, target, title, message)
        Log.d("AlarmReceiver", "Reminder snoozed: $id -> $target")
    }

    /** 构造「稍后提醒」按钮的 PendingIntent（offset 区分不同按钮，避免互相覆盖） */
    private fun snoozePendingIntent(
        context: Context,
        id: String,
        title: String,
        message: String,
        snooze: ReminderSchedule.Snooze,
        offset: Int
    ): PendingIntent {
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            action = ACTION_SNOOZE
            putExtra(EXTRA_ID, id)
            putExtra(EXTRA_TITLE, title)
            putExtra(EXTRA_MESSAGE, message)
            putExtra(EXTRA_SNOOZE, snooze.id)
        }
        return PendingIntent.getBroadcast(
            context,
            id.hashCode() + offset,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    companion object {
        private const val CHANNEL_ID = "weijian_reminders"
        private const val ACTION_SNOOZE = "com.tourisain.weijian.action.SNOOZE"
        private const val EXTRA_SNOOZE = "EXTRA_SNOOZE"
        const val EXTRA_ID = "EXTRA_ID"
        const val EXTRA_TITLE = "EXTRA_TITLE"
        const val EXTRA_MESSAGE = "EXTRA_MESSAGE"
    }
}
