package com.tourisain.weijian.util

import android.content.Context
import android.os.Build
import android.util.Log
import com.tourisain.weijian.BuildConfig
import java.io.File
import java.io.PrintWriter
import java.io.StringWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object CrashHandler : Thread.UncaughtExceptionHandler {
    private const val TAG = "CrashHandler"
    private const val CRASH_DIR_NAME = "weijian"
    private const val CRASH_LOG_SUB_DIR = "crash_logs"

    private var appContext: Context? = null
    private var previousHandler: Thread.UncaughtExceptionHandler? = null

    fun init(context: Context) {
        if (appContext != null) return
        appContext = context.applicationContext
        previousHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler(this)
        Log.d(TAG, "CrashHandler initialized")
    }

    override fun uncaughtException(thread: Thread, throwable: Throwable) {
        Log.e(TAG, "Uncaught exception on thread ${thread.name}", throwable)
        saveCrashLog(thread, throwable)
        previousHandler?.uncaughtException(thread, throwable)
            ?: android.os.Process.killProcess(android.os.Process.myPid())
    }

    private fun saveCrashLog(thread: Thread, throwable: Throwable) {
        runCatching {
            val context = appContext ?: return@runCatching
            val baseDir = context.getExternalFilesDir(CRASH_DIR_NAME)
                ?: File(context.filesDir, CRASH_DIR_NAME)
            val logDir = File(baseDir, CRASH_LOG_SUB_DIR)
            if (!logDir.exists()) {
                logDir.mkdirs()
            }

            val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
            val fileName = "crash_${timeStamp}.txt"
            val logFile = File(logDir, fileName)

            val crashInfo = buildCrashInfo(thread, throwable, context)
            logFile.writeText(crashInfo)
            Log.d(TAG, "Crash log saved to ${logFile.absolutePath}")
        }.onFailure {
            Log.e(TAG, "Failed to save crash log", it)
        }
    }

    private fun buildCrashInfo(thread: Thread, throwable: Throwable, context: Context): String {
        val stringWriter = StringWriter()
        PrintWriter(stringWriter).use { writer ->
            writer.println("===== WeiJian Crash Log =====")
            writer.println("Time: ${SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())}")
            writer.println("App Version: ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})")
            writer.println("Build Type: ${if (BuildConfig.DEBUG) "debug" else "release"}")
            writer.println("Device: ${Build.MANUFACTURER} ${Build.MODEL}")
            writer.println("Android: ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})")
            writer.println("Thread: ${thread.name} (id=${thread.id})")
            writer.println("Package: ${context.packageName}")
            writer.println("==============================")
            writer.println()
            throwable.printStackTrace(writer)
            writer.println()
            writer.println("===== Cause Chain =====")
            var cause = throwable.cause
            var index = 1
            while (cause != null) {
                writer.println("Cause $index:")
                cause.printStackTrace(writer)
                writer.println()
                cause = cause.cause
                index++
            }
        }
        return stringWriter.toString()
    }

    fun getCrashLogDir(context: Context): File {
        val baseDir = context.getExternalFilesDir(CRASH_DIR_NAME)
            ?: File(context.filesDir, CRASH_DIR_NAME)
        return File(baseDir, CRASH_LOG_SUB_DIR)
    }

    fun getCrashLogFiles(context: Context): List<File> {
        return getCrashLogDir(context)
            .listFiles { file -> file.isFile && file.name.startsWith("crash_") && file.name.endsWith(".txt") }
            ?.sortedByDescending { it.name }
            ?.toList() ?: emptyList()
    }

    fun clearCrashLogs(context: Context) {
        runCatching {
            getCrashLogDir(context).listFiles()?.forEach { it.delete() }
        }
    }
}
