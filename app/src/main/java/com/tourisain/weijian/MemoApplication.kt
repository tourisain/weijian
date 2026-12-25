package com.tourisain.weijian

import android.app.Application
import android.os.Build
import android.os.Looper
import android.os.StrictMode
import android.util.Log
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.disk.DiskCache
import coil.memory.MemoryCache
import com.tourisain.weijian.util.AppLocaleManager
import com.tourisain.weijian.util.CrashHandler
import com.tourisain.weijian.util.ErrorReporter
import com.tourisain.weijian.util.HanEquiv
import com.tourisain.weijian.util.DatabaseHealth
import com.tourisain.weijian.util.PerformanceMonitor
import com.tourisain.weijian.util.SecurityUtil
import com.tourisain.weijian.util.TimeManager
import com.tourisain.weijian.util.WorkManagerUtil
import com.tourisain.weijian.data.database.AppDatabase
import com.tourisain.weijian.data.repository.UserRepository
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.first
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.concurrent.atomic.AtomicBoolean
import javax.inject.Inject

@HiltAndroidApp
class MemoApplication : Application(), ImageLoaderFactory {
    @Inject
    lateinit var userPreferences: com.tourisain.weijian.data.preferences.UserPreferences

    @Inject
    lateinit var userRepository: UserRepository

    @Inject
    lateinit var backupRepository: com.tourisain.weijian.data.repository.BackupRepository

    private var originalUncaughtExceptionHandler: Thread.UncaughtExceptionHandler? = null
    
    // Application-level scope for app lifetime background work.
    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val postConsentInitializationStarted = AtomicBoolean(false)

    override fun onCreate() {
        super.onCreate()

        // Initialize crash logging first so any subsequent crash is captured to the weijian folder.
        CrashHandler.init(this)
        // 数据库健康自愈：确保迁移校验通过、数据库可写（失败自动重建），否则笔记/模板创建都会失败
        try {
            runBlocking { withContext(Dispatchers.IO) { DatabaseHealth.ensureUsable(this@MemoApplication) } }
        } catch (e: Exception) {
            Log.e("MemoApplication", "Database health check error", e)
        }

        // Track startup without blocking the first UI frame.
        PerformanceMonitor.startOperation("AppStart")

        initLanguageSettings()

        // 简繁等价对照表（assets，Apache-2.0 数据）：后台载入，不阻塞首帧
        applicationScope.launch(Dispatchers.IO) {
            runCatching {
                assets.open("han_equivalents.txt").bufferedReader().use { it.readText() }
            }.onSuccess { content ->
                HanEquiv.load(content)
            }.onFailure {
                Log.w("MemoApplication", "简繁对照表载入失败，搜索退化为不含繁简等价", it)
            }
        }

        originalUncaughtExceptionHandler = Thread.getDefaultUncaughtExceptionHandler()

        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            handleGlobalException(thread, throwable)
        }

        PerformanceMonitor.endOperation("AppStart")
        Log.d("MemoApplication", "App UI startup completed; post-consent work is gated.")
        
        if (BuildConfig.DEBUG) {
            StrictMode.setThreadPolicy(
                StrictMode.ThreadPolicy.Builder()
                    .detectDiskReads()
                    .detectDiskWrites()
                    .detectNetwork()
                    .penaltyLog()
                    .build()
            )
            StrictMode.setVmPolicy(
                StrictMode.VmPolicy.Builder()
                    .detectLeakedSqlLiteObjects()
                    .detectLeakedClosableObjects()
                    .penaltyLog()
                    .build()
            )
        }

        android.util.Log.d("MemoApplication", "App started successfully.")
    }

    fun runPostConsentInitialization() {
        if (!postConsentInitializationStarted.compareAndSet(false, true)) return
        applicationScope.launch(Dispatchers.Default) {
            val accepted = try {
                hasAcceptedRequiredPolicies()
            } catch (e: Exception) {
                Log.e("MemoApplication", "读取隐私政策同意状态失败", e)
                false
            }
            if (!accepted) {
                postConsentInitializationStarted.set(false)
                return@launch
            }
            try {
                TimeManager.initialize()
                SecurityUtil.init(this@MemoApplication)
                userRepository.ensureLocalUserId()
                WorkManagerUtil.scheduleCleanupWork(this@MemoApplication)
            } catch (e: Exception) {
                Log.e("MemoApplication", "核心功能初始化失败", e)
                ErrorReporter.reportException(this@MemoApplication, e)
            }

            runAutoBackupIfDue()
        }
    }

    /** 用户设置了自动备份频次时，进入软件后按到期情况自动执行本地备份。 */
    private suspend fun runAutoBackupIfDue() {
        try {
            val frequencyDays = userPreferences.getAutoBackupFrequencyDays()
            if (frequencyDays <= 0) return
            val lastTime = userPreferences.getLastAutoBackupTime()
            val now = System.currentTimeMillis()
            if (lastTime != 0L && now - lastTime < frequencyDays * 86400000L) return
            backupRepository.createLocalBackup(userPreferences.privacyPassword.first())
                .onSuccess {
                    userPreferences.setLastAutoBackupTime(now)
                    Log.d("MemoApplication", "自动备份完成：${it.fileName}")
                }
                .onFailure { e ->
                    Log.e("MemoApplication", "自动备份失败", e)
                }
        } catch (e: Exception) {
            Log.e("MemoApplication", "自动备份检查失败", e)
        }
    }

    private suspend fun hasAcceptedRequiredPolicies(): Boolean {
        return userPreferences.isPrivacyPolicyAccepted.first() &&
            userPreferences.isUserAgreementAccepted.first()
    }

    private fun handleGlobalException(thread: Thread, throwable: Throwable) {
        val currentThread = thread
        when (throwable) {
            is IOException -> {
                when (throwable) {
                    is SocketTimeoutException -> {
                        ErrorReporter.reportError(this, "NetworkTimeout", throwable)
                        PerformanceMonitor.recordError("NetworkTimeout", throwable)
                    }
                    is UnknownHostException -> {
                        ErrorReporter.reportError(this, "UnknownHost", throwable)
                        PerformanceMonitor.recordError("UnknownHost", throwable)
                    }
                    else -> {
                        ErrorReporter.reportError(this, "IOException", throwable)
                        PerformanceMonitor.recordError("IOException", throwable)
                    }
                }
            }
            is OutOfMemoryError -> {
                ErrorReporter.reportError(this, "OutOfMemory", throwable)
                PerformanceMonitor.recordError("OutOfMemory", throwable)
                PerformanceMonitor.clearAll()
            }
            else -> {
                ErrorReporter.reportError(this, "GeneralException", throwable)
                PerformanceMonitor.recordError("GeneralException", throwable)
            }
        }
        if (currentThread == Looper.getMainLooper().thread) {
            originalUncaughtExceptionHandler?.uncaughtException(currentThread, throwable)
                ?: android.os.Process.killProcess(android.os.Process.myPid())
        }
    }

    private fun initLanguageSettings() {
        applicationScope.launch {
            try {
                val language = userPreferences.appLanguage.first()
                setAppLanguage(language)
            } catch (e: Exception) {
                Log.e("MemoApplication", "Language initialization failed", e)
            }
        }
    }

    private fun setAppLanguage(language: String?) {
        AppLocaleManager.applyToResources(this, language)
    }
    override fun newImageLoader(): ImageLoader {
        return ImageLoader.Builder(this)
            .memoryCache {
                MemoryCache.Builder(this)
                    .maxSizePercent(0.15)
                    .strongReferencesEnabled(false)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(cacheDir.resolve("image_cache"))
                    .maxSizePercent(0.02)
                    .build()
            }
            .crossfade(false)
            .build()
    }

    @Suppress("DEPRECATION")
    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        if (level >= android.content.ComponentCallbacks2.TRIM_MEMORY_RUNNING_LOW) {
            PerformanceMonitor.clearAll()
        }
    }

    override fun onLowMemory() {
        super.onLowMemory()
        PerformanceMonitor.clearAll()
    }
}
