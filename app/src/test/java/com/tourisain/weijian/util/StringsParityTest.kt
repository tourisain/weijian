package com.tourisain.weijian.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * 三语字符串一致性守卫。
 *
 * values / values-en / values-fr 三个 strings.xml 必须包含完全相同的 key 集合，
 * 否则某个语言下会显示另一种语言的文案（用户可见的中英混排）。
 *
 * 模块目录定位：从工作目录向上找 src/main/res 或 app/src/main/res，
 * 兼容 Gradle 把 workingDir 设为模块目录或仓库根两种情况。
 */
class StringsParityTest {

    private fun locateResDir(): File {
        var dir: File? = File(".").absoluteFile
        while (dir != null) {
            for (candidate in listOf("src/main/res", "app/src/main/res")) {
                val res = File(dir, candidate)
                if (File(res, "values/strings.xml").exists()) return res
            }
            dir = dir.parentFile
        }
        throw AssertionError("找不到 res/values/strings.xml（从 ${File(".").absolutePath} 向上未命中）")
    }

    private fun keysOf(resDir: File, variant: String): Set<String> {
        val file = File(resDir, "$variant/strings.xml")
        assertTrue("找不到 ${file.absolutePath}", file.exists())
        return Regex("""<string name="([^"]+)"""")
            .findAll(file.readText())
            .map { it.groupValues[1] }
            .toSet()
    }

    @Test
    fun `三语字符串 key 集合完全一致`() {
        val resDir = locateResDir()
        val zh = keysOf(resDir, "values")
        val en = keysOf(resDir, "values-en")
        val fr = keysOf(resDir, "values-fr")

        assertEquals("values-en 缺少这些 key：${en - zh}", zh, en)
        assertEquals("values-fr 缺少这些 key：${fr - zh}", zh, fr)
    }

    @Test
    fun `默认语言字符串数量不少于 250`() {
        val zh = keysOf(locateResDir(), "values")
        assertTrue("默认语言只有 ${zh.size} 个 key，疑似被误删", zh.size >= 250)
    }
}
