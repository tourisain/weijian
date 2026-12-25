package com.tourisain.weijian.util

import com.google.gson.JsonParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.net.URI
import java.util.Calendar
import java.util.concurrent.TimeUnit

/**
 * 远程更新检查。
 *
 * 合规红线：
 * - 只允许 https，且域名必须是 tourisain.cn 或其子域（防止被劫持的跳转地址外泄）；
 * - 只读取版本号与更新说明，不下载、不执行任何代码，**不做热更新**；
 * - 跳转只打开官网下载页，由用户自行安装。
 */
object RemoteUpdateChecker {

    const val UPDATE_URL = "https://tourisain.cn/weijian/update.json"

    private const val ALLOWED_HOST = "tourisain.cn"
    private const val TIMEOUT_MS = 8000L

    /**
     * 「今天」的标记：本地时区下的 年 × 1000 + 年积日。
     *
     * 用自然日而不是滚动 24 小时 —— 「每日首次进入」按日历日算：
     * 昨晚 23:50 查过，今早 00:10 再进 App 仍算今天第一次进入，该再查一次。
     */
    fun todayMarker(now: Long): Int {
        val cal = Calendar.getInstance().apply { timeInMillis = now }
        return cal.get(Calendar.YEAR) * 1000 + cal.get(Calendar.DAY_OF_YEAR)
    }

    data class UpdateInfo(
        val versionCode: Int,
        val versionName: String,
        val downloadUrl: String,
        val message: String,
        val releaseNotes: List<String>,
        val publishedAt: String,
        /** 官网提供的更新包 SHA-256；App 下载后必须与之一致才允许安装。 */
        val sha256: String? = null,
        val fileSize: Long? = null
    )

    /** 只接受 https + tourisain.cn 及其子域。 */
    fun isAllowedUrl(url: String): Boolean {
        val uri = runCatching { URI(url.trim()) }.getOrNull() ?: return false
        if (!uri.scheme.equals("https", ignoreCase = true)) return false
        val host = uri.host?.lowercase() ?: return false
        return host == ALLOWED_HOST || host.endsWith(".$ALLOWED_HOST")
    }

    /**
     * 解析官网配置。返回 null 表示：配置未开启 / 字段缺失 / 字段非法 / 下载地址不在允许域名内。
     */
    fun parseUpdateInfo(json: String): UpdateInfo? {
        return runCatching {
            val root = JsonParser.parseString(json)
            if (!root.isJsonObject) return null
            val obj = root.asJsonObject

            val enabled = obj.get("enabled")?.takeIf { !it.isJsonNull }?.asBoolean ?: true
            if (!enabled) return null

            val versionCode = obj.get("latestVersionCode")?.takeIf { !it.isJsonNull }?.asInt ?: return null
            if (versionCode <= 0) return null

            val versionName = obj.get("latestVersionName")?.takeIf { !it.isJsonNull }?.asString.orEmpty()
            val downloadUrl = obj.get("downloadUrl")?.takeIf { !it.isJsonNull }?.asString.orEmpty()
            // 下载地址必须也在允许域名内，否则拒绝整个配置（不部分信任）
            if (!isAllowedUrl(downloadUrl)) return null

            val message = obj.get("message")?.takeIf { !it.isJsonNull }?.asString.orEmpty()
            val publishedAt = obj.get("publishedAt")?.takeIf { !it.isJsonNull }?.asString.orEmpty()
            val releaseNotes = obj.get("releaseNotes")?.takeIf { it.isJsonArray }?.asJsonArray
                ?.mapNotNull { it.takeIf { e -> !e.isJsonNull }?.asString }
                ?.filter { it.isNotBlank() }
                ?: emptyList()

            UpdateInfo(
                versionCode = versionCode,
                versionName = versionName,
                downloadUrl = downloadUrl,
                message = message,
                releaseNotes = releaseNotes,
                publishedAt = publishedAt,
                sha256 = obj.get("sha256")?.takeIf { !it.isJsonNull }?.asString?.trim()?.lowercase()
                    ?.takeIf { it.isNotEmpty() },
                fileSize = obj.get("fileSize")?.takeIf { !it.isJsonNull }?.asLong
            )
        }.getOrNull()
    }

    /** 是否比当前版本新。 */
    fun isNewer(info: UpdateInfo, currentVersionCode: Int): Boolean =
        info.versionCode > currentVersionCode

    /**
     * 拉取官网配置。返回 Result：成功时 value 为 UpdateInfo 或 null（已是最新/配置关闭），
     * 失败时为网络或解析异常。
     */
    suspend fun fetch(): Result<UpdateInfo?> = withContext(Dispatchers.IO) {
        runCatching {
            if (!isAllowedUrl(UPDATE_URL)) error("update url is not allowed")
            val client = OkHttpClient.Builder()
                .connectTimeout(TIMEOUT_MS, TimeUnit.MILLISECONDS)
                .readTimeout(TIMEOUT_MS, TimeUnit.MILLISECONDS)
                .callTimeout(TIMEOUT_MS * 2, TimeUnit.MILLISECONDS)
                .build()
            val request = Request.Builder().url(UPDATE_URL).get().build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) error("http ${response.code}")
                // 跟随重定向后仍必须落在允许域名内
                if (!isAllowedUrl(response.request.url.toString())) error("redirected off allowed host")
                val body = response.body?.string() ?: error("empty body")
                parseUpdateInfo(body)
            }
        }
    }
}
