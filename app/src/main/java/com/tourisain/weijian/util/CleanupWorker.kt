package com.tourisain.weijian.util

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.tourisain.weijian.data.repository.NoteRepository
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent

/**
 * 回收站过期清理（每天一次，由 [WorkManagerUtil.scheduleCleanupWork] 排期）。
 *
 * 之前这里是空壳（`doWork()` 直接 success），软删除的笔记永远留在库里。
 * 现在清理保留期外的已删除笔记，并连带清掉它们的块与双向链接
 * （走 NoteRepository.permanentDeleteNote，保证不会留下悬挂引用）。
 */
class CleanupWorker(appContext: Context, workerParams: WorkerParameters) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        return try {
            val entryPoint = EntryPointAccessors.fromApplication(
                applicationContext,
                CleanupWorkerEntryPoint::class.java
            )
            entryPoint.noteRepository()
                .clearExpiredRecycleBin(System.currentTimeMillis() - RECYCLE_BIN_RETENTION_MS)
            Result.success()
        } catch (e: Exception) {
            // 清理失败不影响使用，下次调度再试
            Result.success()
        }
    }

    @EntryPoint
    @InstallIn(SingletonComponent::class)
    interface CleanupWorkerEntryPoint {
        fun noteRepository(): NoteRepository
    }

    companion object {
        /** 回收站保留 30 天 */
        const val RECYCLE_BIN_RETENTION_MS = 30L * 24 * 60 * 60 * 1000
    }
}
