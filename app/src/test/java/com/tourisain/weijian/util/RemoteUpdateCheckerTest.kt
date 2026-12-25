package com.tourisain.weijian.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

/**
 * 远程更新检查的安全边界与解析逻辑。
 * 域名锁定是信任边界，必须有测试兜住。
 */
class RemoteUpdateCheckerTest {

    @Test
    fun allowsOnlyHttpsOnOfficialDomain() {
        assertTrue(RemoteUpdateChecker.isAllowedUrl("https://tourisain.cn/weijian/update.json"))
        assertTrue(RemoteUpdateChecker.isAllowedUrl("https://www.tourisain.cn/weijian/update.json"))
        assertTrue(RemoteUpdateChecker.isAllowedUrl("https://a.b.tourisain.cn/update.json"))
        assertTrue(RemoteUpdateChecker.isAllowedUrl("https://TOURISAIN.CN/update.json"))
    }

    @Test
    fun rejectsNonHttpsSchemes() {
        assertFalse(RemoteUpdateChecker.isAllowedUrl("http://tourisain.cn/update.json"))
        assertFalse(RemoteUpdateChecker.isAllowedUrl("ftp://tourisain.cn/update.json"))
        assertFalse(RemoteUpdateChecker.isAllowedUrl("javascript:alert(1)"))
        assertFalse(RemoteUpdateChecker.isAllowedUrl("content://tourisain.cn/x"))
    }

    @Test
    fun rejectsLookalikeAndForeignHosts() {
        // 前缀伪造
        assertFalse(RemoteUpdateChecker.isAllowedUrl("https://tourisain.cn.evil.com/update.json"))
        // 后缀伪装
        assertFalse(RemoteUpdateChecker.isAllowedUrl("https://nottourisain.cn/update.json"))
        assertFalse(RemoteUpdateChecker.isAllowedUrl("https://xtourisain.cn/update.json"))
        // 无关域名
        assertFalse(RemoteUpdateChecker.isAllowedUrl("https://evil.com/update.json"))
        // 查询串里带域名不算
        assertFalse(RemoteUpdateChecker.isAllowedUrl("https://evil.com/?x=tourisain.cn"))
        // 用户信息段伪装
        assertFalse(RemoteUpdateChecker.isAllowedUrl("https://tourisain.cn@evil.com/update.json"))
        // 非法输入
        assertFalse(RemoteUpdateChecker.isAllowedUrl(""))
        assertFalse(RemoteUpdateChecker.isAllowedUrl("   "))
        assertFalse(RemoteUpdateChecker.isAllowedUrl("not a url"))
    }

    @Test
    fun parsesValidConfig() {
        val json = """
            {
              "enabled": true,
              "latestVersionCode": 20546,
              "latestVersionName": "2.0.546",
              "downloadUrl": "https://tourisain.cn/weijian/download",
              "message": "发现新版本",
              "releaseNotes": ["第一条", "", "第二条"],
              "publishedAt": "2026-11-03"
            }
        """.trimIndent()
        val info = RemoteUpdateChecker.parseUpdateInfo(json)
        assertEquals(20546, info?.versionCode)
        assertEquals("2.0.546", info?.versionName)
        assertEquals("https://tourisain.cn/weijian/download", info?.downloadUrl)
        assertEquals("发现新版本", info?.message)
        assertEquals(listOf("第一条", "第二条"), info?.releaseNotes)
        assertEquals("2026-11-03", info?.publishedAt)
    }

    @Test
    fun rejectsConfigWithOffDomainDownloadUrl() {
        val json = """
            {"enabled": true, "latestVersionCode": 20546, "downloadUrl": "https://evil.com/app.apk"}
        """.trimIndent()
        assertNull(RemoteUpdateChecker.parseUpdateInfo(json))
    }

    @Test
    fun rejectsDisabledOrMalformedConfig() {
        assertNull(RemoteUpdateChecker.parseUpdateInfo("""{"enabled": false, "latestVersionCode": 20546, "downloadUrl": "https://tourisain.cn/d"}"""))
        assertNull(RemoteUpdateChecker.parseUpdateInfo("""{"latestVersionCode": 0, "downloadUrl": "https://tourisain.cn/d"}"""))
        assertNull(RemoteUpdateChecker.parseUpdateInfo("""{"downloadUrl": "https://tourisain.cn/d"}"""))
        assertNull(RemoteUpdateChecker.parseUpdateInfo("not json at all"))
        assertNull(RemoteUpdateChecker.parseUpdateInfo("[]"))
        assertNull(RemoteUpdateChecker.parseUpdateInfo(""))
    }

    @Test
    fun onlyNewerVersionCountsAsUpdate() {
        val info = RemoteUpdateChecker.UpdateInfo(
            versionCode = 20546,
            versionName = "2.0.546",
            downloadUrl = "https://tourisain.cn/weijian/download",
            message = "",
            releaseNotes = emptyList(),
            publishedAt = ""
        )
        assertTrue(RemoteUpdateChecker.isNewer(info, 20545))
        assertFalse(RemoteUpdateChecker.isNewer(info, 20546))
        assertFalse(RemoteUpdateChecker.isNewer(info, 20600))
    }

    /**
     * 线上真实配置（2026-09-18 抓取自 https://tourisain.cn/weijian/update.json）。
     * 官网多带了 minSupportedVersionCode / fileName / fileSize / sha256 / releasePageUrl /
     * statusPageUrl 等字段，解析器必须能容忍未知字段，不能因为多字段而整份作废。
     */
    @Test
    fun parsesRealProductionConfigShape() {
        val json = """
            {
                "enabled":  true,
                "latestVersionCode":  20388,
                "latestVersionName":  "2.0.388",
                "minSupportedVersionCode":  0,
                "downloadUrl":  "https://tourisain.cn/downloads/weijian-2.0.388-release.apk",
                "fileName":  "weijian-2.0.388-release.apk",
                "fileSize":  3693713,
                "fileSizeLabel":  "3.52 MB",
                "sha256":  "24baaa705f1a143442d89d3f7e53d4bb58473f670800a3a791802a90e318eb5c",
                "releasePageUrl":  "https://tourisain.cn/release/",
                "statusPageUrl":  "https://tourisain.cn/status/",
                "message":  "发现微简新版本，可前往官网下载最新安装包。",
                "releaseNotes":  [
                                     "新增官网远程更新检查与更新提示",
                                     "优化隐私合规说明和网络权限说明",
                                     "继续提升页面稳定性和使用体验"
                                 ],
                "publishedAt":  "2026-09-18"
            }
        """.trimIndent()
        val info = RemoteUpdateChecker.parseUpdateInfo(json)
        assertEquals(20388, info?.versionCode)
        assertEquals("2.0.388", info?.versionName)
        assertEquals("https://tourisain.cn/downloads/weijian-2.0.388-release.apk", info?.downloadUrl)
        assertEquals(3, info?.releaseNotes?.size)
        assertEquals("2026-09-18", info?.publishedAt)
    }

    /** 线上配置里的下载地址必须仍落在允许域名内（防止官网配置被篡改指向第三方）。 */
    @Test
    fun productionDownloadUrlPassesDomainLock() {
        assertTrue(
            RemoteUpdateChecker.isAllowedUrl("https://tourisain.cn/downloads/weijian-2.0.388-release.apk")
        )
    }

    /** 构造一个本地时区的某天某时刻 */
    private fun at(year: Int, month: Int, day: Int, hour: Int, minute: Int): Long {
        val cal = Calendar.getInstance().apply {
            clear()
            set(year, month - 1, day, hour, minute, 0)
        }
        return cal.timeInMillis
    }

    /** 同一天里多次进入 App，只算「今日第一次」——标记必须相同。 */
    @Test
    fun sameDaySharesOneMarker() {
        assertEquals(
            RemoteUpdateChecker.todayMarker(at(2026, 11, 9, 0, 10)),
            RemoteUpdateChecker.todayMarker(at(2026, 11, 9, 23, 50))
        )
    }

    /** 跨过零点就是新的一天 —— 昨晚查过，今早仍该再查一次（不是滚动 24 小时）。 */
    @Test
    fun nextDayGetsNewMarker() {
        assertTrue(
            RemoteUpdateChecker.todayMarker(at(2026, 11, 10, 0, 10)) !=
                RemoteUpdateChecker.todayMarker(at(2026, 11, 9, 23, 50))
        )
    }

    /** 换年后标记也不能撞车。 */
    @Test
    fun markerIsUniqueAcrossYears() {
        assertTrue(
            RemoteUpdateChecker.todayMarker(at(2027, 1, 1, 8, 0)) !=
                RemoteUpdateChecker.todayMarker(at(2026, 12, 31, 23, 0))
        )
    }
}
