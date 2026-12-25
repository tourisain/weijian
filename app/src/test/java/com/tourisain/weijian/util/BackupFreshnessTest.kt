package com.tourisain.weijian.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** 备份新鲜度判定测试。 */
class BackupFreshnessTest {

    private val day = 24L * 60 * 60 * 1000
    private val now = 1_700_000_000_000L

    @Test
    fun `从未备份时天数为负一`() {
        assertEquals(-1, BackupFreshness.daysSince(0L, now))
    }

    @Test
    fun `今天备份天数为零`() {
        assertEquals(0, BackupFreshness.daysSince(now - 1000, now))
    }

    @Test
    fun `昨天备份天数为一天`() {
        assertEquals(1, BackupFreshness.daysSince(now - day, now))
    }

    @Test
    fun `三天前备份天数为三`() {
        assertEquals(3, BackupFreshness.daysSince(now - 3 * day, now))
    }

    @Test
    fun `未来时间戳按今天算`() {
        // 设备改期导致时间戳在未来，不能算成负天数
        assertEquals(0, BackupFreshness.daysSince(now + 5000, now))
    }

    @Test
    fun `超过七天视为陈旧`() {
        assertFalse(BackupFreshness.isStale(now - 6 * day, now))
        assertTrue(BackupFreshness.isStale(now - 7 * day, now))
        assertTrue(BackupFreshness.isStale(now - 30 * day, now))
    }

    @Test
    fun `从未备份也算陈旧`() {
        assertTrue(BackupFreshness.isStale(0L, now))
    }

    @Test
    fun `刚备份过不陈旧`() {
        assertFalse(BackupFreshness.isStale(now - 1000, now))
        assertFalse(BackupFreshness.isStale(now - day, now))
    }

    @Test
    fun `状态判定覆盖四种情况`() {
        assertEquals(BackupFreshness.State.NEVER, BackupFreshness.state(0L, now))
        assertEquals(BackupFreshness.State.TODAY, BackupFreshness.state(now - 1000, now))
        assertEquals(BackupFreshness.State.YESTERDAY, BackupFreshness.state(now - day, now))
        assertEquals(BackupFreshness.State.DAYS_AGO, BackupFreshness.state(now - 5 * day, now))
    }
}
