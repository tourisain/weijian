package com.tourisain.weijian.util

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.security.MessageDigest
import java.util.concurrent.TimeUnit

/**
 * 更新包下载器：下载新 APK 到本机缓存目录，并按官网配置的 SHA-256 校验完整性。
 *
 * 安全边界：
 * - 只允许 https + tourisain.cn 及其子域（复用 [RemoteUpdateChecker.isAllowedUrl]）；
 * - 下载地址来自官网配置，**校验失败一律不安装**；
 * - 文件落在 app 私有缓存目录（`cacheDir/updates`），不写入公共目录、不需要存储权限。
 */
object ApkDownloader {

    private const val CONNECT_TIMEOUT_MS = 15_000L
    private const val READ_TIMEOUT_MS = 30_000L
    private const val UPDATE_DIR = "updates"

    /** SHA-256 的十六进制形态：64 位小写十六进制 */
    private val SHA256_HEX = Regex("^[0-9a-f]{64}$")

    /** 计算文件的 SHA-256（小写十六进制）。 */
    fun sha256Hex(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().use { input ->
            val buffer = ByteArray(16 * 1024)
            while (true) {
                val read = input.read(buffer)
                if (read <= 0) break
                digest.update(buffer, 0, read)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }

    /**
     * 校验下载文件的 SHA-256。
     * 官网没提供 sha256 时返回 false —— **没有校验值就不安装**。
     */
    fun verifySha256(file: File, expectedSha256: String?): Boolean {
        val expected = expectedSha256?.trim()?.lowercase()?.takeIf { it.isNotEmpty() } ?: return false
        // 只接受 64 位十六进制
        if (!expected.matches(SHA256_HEX)) return false
        return runCatching { sha256Hex(file) }.getOrNull() == expected
    }

    /**
     * 下载更新包。
     * @param onProgress 已下载字节 / 总字节（总字节未知时为 -1）
     * @return 校验通过的文件；下载失败或哈希不匹配都会返回失败
     */
    suspend fun download(
        context: Context,
        url: String,
        expectedSha256: String?,
        onProgress: (downloaded: Long, total: Long) -> Unit = { _, _ -> }
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            if (!RemoteUpdateChecker.isAllowedUrl(url)) error("download url is not allowed")
            val dir = File(context.cacheDir, UPDATE_DIR).apply { mkdirs() }
            val target = File(dir, "update.apk")

            val client = OkHttpClient.Builder()
                .connectTimeout(CONNECT_TIMEOUT_MS, TimeUnit.MILLISECONDS)
                .readTimeout(READ_TIMEOUT_MS, TimeUnit.MILLISECONDS)
                .callTimeout(READ_TIMEOUT_MS * 3, TimeUnit.MILLISECONDS)
                .build()
            val request = Request.Builder().url(url).get().build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) error("http ${response.code}")
                if (!RemoteUpdateChecker.isAllowedUrl(response.request.url.toString())) error("redirected off allowed host")
                val body = response.body ?: error("empty body")
                val total = body.contentLength()
                body.byteStream().use { input ->
                    target.outputStream().use { output ->
                        val buffer = ByteArray(16 * 1024)
                        var downloaded = 0L
                        while (true) {
                            val read = input.read(buffer)
                            if (read <= 0) break
                            output.write(buffer, 0, read)
                            downloaded += read
                            onProgress(downloaded, total)
                        }
                    }
                }
            }

            if (!verifySha256(target, expectedSha256)) {
                target.delete()
                error("sha256 mismatch")
            }
            target
        }
    }
}
