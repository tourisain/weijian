package com.tourisain.weijian.util

/**
 * 备份与隐私密码的纯判定规则。
 *
 * 这两条都是安全边界上的分支（导出加密、关锁校验），抽成纯函数才能在 JVM 单测里覆盖。
 */
object BackupPolicy {
    /**
     * 导出到沙箱外的备份文件必须加密。
     * 没设隐私密码时导出 = 私密笔记明文落到用户可见目录，直接禁止。
     */
    fun canExportEncryptedBackup(privacyPassword: String?): Boolean =
        !privacyPassword.isNullOrBlank()

    /**
     * 关闭隐私锁必须校验密码；从未设置过密码时一律不通过。
     */
    fun privacyPasswordMatches(stored: String?, input: String): Boolean =
        !stored.isNullOrBlank() && stored == input
}
