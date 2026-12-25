package com.tourisain.weijian.util

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.ByteArrayInputStream
import java.io.File

class BackupIoTest {
    @get:Rule
    val folder = TemporaryFolder()

    @Test
    fun atomicWriteCreatesFileWithExactBytes() {
        val target = folder.newFile("weijian_backup_1.bin")
        val bytes = "backup-payload".toByteArray()

        writeFileAtomically(target, bytes)

        assertArrayEquals(bytes, target.readBytes())
        assertFalse(File(target.path + ".tmp").exists())
    }

    @Test
    fun atomicWriteReplacesExistingFileWithoutLeavingTmp() {
        val target = folder.newFile("weijian_backup_2.bin")
        target.writeBytes("old-truncated-partial".toByteArray())

        writeFileAtomically(target, "new-complete".toByteArray())

        assertArrayEquals("new-complete".toByteArray(), target.readBytes())
        assertFalse(File(target.path + ".tmp").exists())
    }

    @Test
    fun readStreamLimitedReturnsAllBytesWhenUnderLimit() {
        val bytes = ByteArray(100) { it.toByte() }

        val result = readStreamLimited(ByteArrayInputStream(bytes), maxBytes = 100)

        assertArrayEquals(bytes, result)
    }

    @Test
    fun readStreamLimitedReturnsNullWhenExceedingLimit() {
        val bytes = ByteArray(101) { it.toByte() }

        assertNull(readStreamLimited(ByteArrayInputStream(bytes), maxBytes = 100))
    }

    @Test
    fun readStreamLimitedHandlesEmptyStream() {
        val result = readStreamLimited(ByteArrayInputStream(ByteArray(0)), maxBytes = 10)

        assertTrue(result != null && result.isEmpty())
    }
}
