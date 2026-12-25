package com.tourisain.weijian.presentation.notebook

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * 「杂志馆」残留守卫。
 *
 * 2026-11-04 工作台重构：旧的杂志内页（150dp 水彩头图、英文衬线诗题、
 * 手绘纸片按钮）整体下线；共享图标集也从 MagazineIcons 改名为 AppBrushIcons。
 * presentation 包内不该再出现 Magazine 字样，否则说明还有没删干净的分支。
 */
class MagazineResidueTest {

    private fun locatePresentationDir(): File {
        var dir: File? = File(".").absoluteFile
        while (dir != null) {
            for (candidate in listOf(
                "src/main/java/com/tourisain/weijian/presentation",
                "app/src/main/java/com/tourisain/weijian/presentation"
            )) {
                val pkg = File(dir, candidate)
                if (pkg.exists()) return pkg
            }
            dir = dir.parentFile
        }
        throw AssertionError("找不到 presentation 包目录")
    }

    @Test
    fun `presentation 包内不再有 Magazine 字样`() {
        val pkgDir = locatePresentationDir()
        val offenders = pkgDir.walkTopDown()
            .filter { it.isFile && it.extension == "kt" }
            .filter { it.readText().contains("Magazine") }
            .map { it.name }
            .sorted()
            .toList()

        assertTrue("仍有杂志残留：$offenders", offenders.isEmpty())
    }

    @Test
    fun `杂志插画与今日流文件已删除`() {
        val pkgDir = locatePresentationDir()
        val notebookDir = File(pkgDir, "notebook")
        assertTrue("MagazineArt.kt 未删除", !File(notebookDir, "MagazineArt.kt").exists())
        assertTrue("TodayFlowScreen.kt 未删除", !File(notebookDir, "TodayFlowScreen.kt").exists())
        assertTrue("MagazineIcons.kt 未改名", !File(pkgDir, "icons/MagazineIcons.kt").exists())
    }
}
