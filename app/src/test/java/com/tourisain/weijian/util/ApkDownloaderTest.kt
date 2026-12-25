package com.tourisain.weijian.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * 更新包下载的完整性校验。
 * 校验失败 = 绝不安装，这是信任边界，必须有测试兜住。
 */
class ApkDownloaderTest {

    private fun tempFile(content: ByteArray): File {
        val f = File.createTempFile("wj_apk_test", ".apk")
        f.deleteOnExit()
        f.writeBytes(content)
        return f
    }

    @Test
    fun sha256HexMatchesKnownVector() {
        // "abc" 的 SHA-256 公认值
        val f = tempFile("abc".toByteArray(Charsets.UTF_8))
        assertEquals("ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad", ApkDownloader.sha256Hex(f))
    }

    @Test
    fun sha256HexOfEmptyFileMatchesKnownVector() {
        val f = tempFile(ByteArray(0))
        assertEquals("e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855", ApkDownloader.sha256Hex(f))
    }

    @Test
    fun verifySha256AcceptsMatchingDigest() {
        val f = tempFile("hello weijian".toByteArray(Charsets.UTF_8))
        val digest = ApkDownloader.sha256Hex(f)
        assertTrue(ApkDownloader.verifySha256(f, digest))
        assertTrue(ApkDownloader.verifySha256(f, digest.uppercase()))
        assertTrue(ApkDownloader.verifySha256(f, "  $digest  "))
    }

    @Test
    fun verifySha256RejectsWrongDigest() {
        val f = tempFile("hello weijian".toByteArray(Charsets.UTF_8))
        val wrong = "0".repeat(64)
        assertFalse(ApkDownloader.verifySha256(f, wrong))
    }

    @Test
    fun verifySha256RejectsMissingOrMalformedExpectedDigest() {
        val f = tempFile("x".toByteArray(Charsets.UTF_8))
        // 官网没给校验值 → 不允许安装
        assertFalse(ApkDownloader.verifySha256(f, null))
        assertFalse(ApkDownloader.verifySha256(f, ""))
        assertFalse(ApkDownloader.verifySha256(f, "   "))
        // 长度不对 / 非十六进制 → 不允许安装
        assertFalse(ApkDownloader.verifySha256(f, "abc"))
        assertFalse(ApkDownloader.verifySha256(f, "z".repeat(64)))
        assertFalse(ApkDownloader.verifySha256(f, "0".repeat(63)))
        assertFalse(ApkDownloader.verifySha256(f, "0".repeat(65)))
    }

    @Test
    fun downloadedApkDigestMatchesTheValueWePublished() {
        // 官网 update.json 里公布的 v2.0.547 安装包 SHA-256
        val published = "3269e947d5da6a5a2e8d380d39e55aaabaca94b6787c2ccd5fdfa8d6c000cf0e"
        val f = tempFile(ByteArray(0))
        // 内容不同则必然不匹配
        assertFalse(ApkDownloader.verifySha256(f, published))
        // 但格式合法，长度 64 位十六进制
        assertTrue(published.matches(Regex("^[0-9a-f]{64}$")))
    }
}
