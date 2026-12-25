package com.tourisain.weijian.util

import java.io.ByteArrayOutputStream
import java.io.File
import java.io.InputStream

/**
 * 备份文件 IO 的纯 JVM 逻辑（可单测）：
 * 原子写防半截文件，限量读防 OOM。
 */

/**
 * 先写同目录临时文件再改名，中途崩溃不会留下半截备份——
 * 半截的本地备份或恢复前安全备份，等于恢复时才发现数据没了。
 */
fun writeFileAtomically(target: File, bytes: ByteArray) {
    val tmp = File(target.parentFile, "${target.name}.tmp")
    try {
        tmp.writeBytes(bytes)
        if (!tmp.renameTo(target)) {
            // Windows 的 rename 不覆盖已有目标；Android/Linux 直接覆盖，这里兜底
            target.delete()
            if (!tmp.renameTo(target)) {
                throw IllegalStateException("Unable to replace ${target.name}")
            }
        }
    } finally {
        if (tmp.exists()) tmp.delete()
    }
}

/**
 * 限量读取，读满 maxBytes 仍有多余数据则返回 null（超限）。
 * 不能先 readBytes 再检查大小：那样检查执行时内存已经吃下去了。
 */
fun readStreamLimited(stream: InputStream, maxBytes: Long): ByteArray? {
    val out = ByteArrayOutputStream()
    val buffer = ByteArray(8 * 1024)
    var total = 0L
    while (true) {
        val read = stream.read(buffer)
        if (read < 0) break
        total += read
        if (total > maxBytes) return null
        out.write(buffer, 0, read)
    }
    return out.toByteArray()
}
