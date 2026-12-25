package com.tourisain.weijian.util

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * 备份与隐私密码的安全边界守卫。
 *
 * 两条规则一旦写错，后果都是「私密数据裸露」或「隐私锁形同虚设」，所以固定下来。
 */
class BackupPolicyTest {

    @Test
    fun `导出到沙箱外的备份必须加密，没有密码就不许导出`() {
        assertFalse(BackupPolicy.canExportEncryptedBackup(null))
        assertFalse(BackupPolicy.canExportEncryptedBackup(""))
        assertFalse(BackupPolicy.canExportEncryptedBackup("   "))
        assertTrue(BackupPolicy.canExportEncryptedBackup("1234"))
    }

    @Test
    fun `关闭隐私锁必须匹配已设密码`() {
        assertTrue(BackupPolicy.privacyPasswordMatches("1234", "1234"))
        assertFalse(BackupPolicy.privacyPasswordMatches("1234", "1235"))
        assertFalse(BackupPolicy.privacyPasswordMatches("1234", "1234 "))
        assertFalse(BackupPolicy.privacyPasswordMatches("1234", ""))
    }

    @Test
    fun `没设过密码时不能通过校验`() {
        assertFalse(BackupPolicy.privacyPasswordMatches(null, "1234"))
        assertFalse(BackupPolicy.privacyPasswordMatches("", ""))
        assertFalse(BackupPolicy.privacyPasswordMatches("", "1234"))
    }
}
