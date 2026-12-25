package com.tourisain.weijian.presentation.notebook

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * 无障碍语义守卫（定点版）。
 *
 * 2026-11-06 B18：装饰性图形（纸纹、色条、纯展示图标）对 TalkBack 是噪声，
 * 但**可点击**的元素必须带语义标签，否则 TalkBack 用户只听到「按钮」不知道按了会发生什么。
 *
 * 早期版本用「扫描源码 + 启发式窗口」找漏标，误报太多（文本行、含 Text 子元素的行都被误判），
 * 守门人的维护成本高于收益 → 改成**定点断言**这四处已知的关键交互，
 * 新增可点击元素时由人顺带补标签即可。
 */
class AccessibilitySemanticsTest {

    private fun locateNotebookDir(): File {
        var dir: File? = File(".").absoluteFile
        while (dir != null) {
            for (candidate in listOf(
                "src/main/java/com/tourisain/weijian/presentation/notebook",
                "app/src/main/java/com/tourisain/weijian/presentation/notebook"
            )) {
                val pkg = File(dir, candidate)
                if (pkg.exists()) return pkg
            }
            dir = dir.parentFile
        }
        throw AssertionError("找不到 notebook 包目录")
    }

    private fun read(fileName: String): String =
        File(locateNotebookDir(), fileName).readText()

    @Test
    fun `图片预览的关闭按钮带语义标签`() {
        val src = read("ImagePreviewDialog.kt")
        assertTrue(
            "关闭按钮必须挂 contentDescription 语义",
            src.contains("contentDescription = closeLabel")
        )
    }

    @Test
    fun `录音按钮带语义标签与按钮角色`() {
        val src = read("VoiceRecorderDialog.kt")
        assertTrue("录音按钮必须按状态切换语义", src.contains("contentDescription = if (isRecording) stopLabel else startLabel"))
        assertTrue("录音按钮必须声明按钮角色", src.contains("role = Role.Button"))
    }

    @Test
    fun `附件列表的删除按钮带语义标签`() {
        // AttachmentSheet 已删（无入口的死代码），删除按钮现在在编辑页的附件卡片上
        val src = read("PageEditor.kt")
        assertTrue(
            "删除附件的图标不能没有标签",
            !Regex("""Icon\(\s*Lucide\.Trash2,\s*null""").containsMatchIn(src)
        )
    }

    @Test
    fun `纸纹不产生语义节点`() {
        // 纸纹用 drawBehind 绘制，不进入语义树 —— 对 TalkBack 无噪声
        var dir: File? = File(".").absoluteFile
        var common: File? = null
        while (dir != null && common == null) {
            for (candidate in listOf(
                "src/main/java/com/tourisain/weijian/presentation",
                "app/src/main/java/com/tourisain/weijian/presentation"
            )) {
                val pkg = File(dir, candidate)
                if (pkg.exists()) { common = File(pkg, "common/PaperGrain.kt"); break }
            }
            dir = dir.parentFile
        }
        val src = common?.readText() ?: throw AssertionError("找不到 PaperGrain.kt")
        assertTrue("纸纹必须是绘制而非语义节点", src.contains("drawBehind"))
        assertTrue("纸纹不应挂语义", !src.contains("semantics"))
    }
}
