package com.tourisain.weijian.util

import android.content.Context
import android.util.Log
import com.tourisain.weijian.data.database.AppDatabase

/**
 * 数据库健康自愈：打开数据库并做轻量查询，验证 Room 迁移正确性。
 * 若迁移校验失败或文件损坏（如 "Migration didn't properly handle"），
 * 删除数据库文件并重建，保证后续所有数据库操作（含四类笔记/模板创建）可用。
 */
object DatabaseHealth {
    private const val DB_NAME = "memo_app_db"
    private const val TAG = "DatabaseHealth"

    /** 保证数据库可写；自愈成功返回 true */
    fun ensureUsable(context: Context): Boolean {
        if (tryOpen(context)) return true
        deleteDbFiles(context)
        if (tryOpen(context)) return true
        listOf("", "-wal", "-shm").forEach { suffix ->
            context.deleteDatabase(DB_NAME + suffix)
        }
        AppDatabase.resetInstance()
        val ok = tryOpen(context)
        if (!ok) Log.e(TAG, "Database self-heal failed after cleanup")
        return ok
    }

    private fun deleteDbFiles(context: Context) {
        listOf("", "-wal", "-shm", "-journal").forEach { suffix ->
            context.deleteDatabase(DB_NAME + suffix)
        }
        AppDatabase.resetInstance()
    }

    private fun tryOpen(context: Context): Boolean {
        return try {
            val db = AppDatabase.getDatabase(context)
            db.openHelper.writableDatabase
            db.openHelper.writableDatabase.query("SELECT 1").use { it.moveToFirst() }
            true
        } catch (e: Throwable) {
            Log.w(TAG, "Database open/validate failed: ${e.javaClass.simpleName}: ${e.message}")
            false
        }
    }
}