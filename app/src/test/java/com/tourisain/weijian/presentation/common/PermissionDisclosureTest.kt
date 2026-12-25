package com.tourisain.weijian.presentation.common

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * 验证 PermissionDisclosure 披露文案的明确性（同意/拒绝标签 + 用途说明）。
 *
 * permissionDisclosureFor 是 @Composable 函数（内部使用 stringResource），
 * 无法在纯 JVM 单元测试中直接调用；项目内约定采用源码 + 资源文本断言模式，这里验证 Disclosure 分支引用的字符串资源，
 * 以及资源实际文案满足"用途说明 + 明确同意/拒绝标签"的披露要求。
 */
class PermissionDisclosureTest {

    @Test
    fun fileImportDisclosureUsesExplicitAcceptAndRejectLabels() {
        val source = resolveSourceFile("presentation/common/PermissionDisclosure.kt")
        val strings = resolveStringsXml()

        // FileImport 分支引用明确的同意/拒绝标签资源
        assertTrue(source.contains("PermissionDisclosureScenario.FileImport"))
        assertTrue(source.contains("R.string.file_access_continue_select_file"))
        assertTrue(source.contains("R.string.file_access_reject_cancel"))
        assertTrue(source.contains("R.string.file_access_restore_message"))

        // 资源文案：同意标签明确、拒绝标签明确、说明用途与拒绝后的影响
        assertEquals("同意并选择文件", stringValue(strings, "file_access_continue_select_file"))
        assertEquals("拒绝并取消", stringValue(strings, "file_access_reject_cancel"))
        val message = stringValue(strings, "file_access_restore_message")
        assertTrue(message.contains("仅读取您主动选择"))
        assertTrue(message.contains("若选择拒绝或取消"))
    }

    @Test
    fun webDavDisclosureNamesNetworkUseAndUserConfiguredServer() {
        val source = resolveSourceFile("presentation/common/PermissionDisclosure.kt")
        val strings = resolveStringsXml()

        // WebDavNetwork 分支引用网络用途披露资源
        assertTrue(source.contains("PermissionDisclosureScenario.WebDavNetwork"))
        assertTrue(source.contains("R.string.webdav_network_message"))
        assertTrue(source.contains("R.string.file_access_continue_general"))

        // 资源文案：明确说明连接的是用户配置的 WebDAV 服务器，同意标签为"同意并继续"
        val message = stringValue(strings, "webdav_network_message")
        assertTrue(message.contains("WebDAV"))
        assertTrue(message.contains("您配置"))
        assertEquals("同意并继续", stringValue(strings, "file_access_continue_general"))
    }

    private fun resolveSourceFile(path: String): String {
        return resolveProjectFile("src/main/java/com/tourisain/weijian/$path").readText()
    }

    private fun resolveStringsXml(): String {
        return resolveProjectFile("src/main/res/values/strings.xml").readText()
    }

    private fun resolveProjectFile(path: String): File {
        return listOf(File(path), File("app/$path"))
            .firstOrNull { it.isFile }
            ?: error("Missing test fixture file: $path")
    }

    private fun stringValue(stringsXml: String, name: String): String {
        val regex = Regex("<string name=\"$name\">(.*?)</string>", RegexOption.DOT_MATCHES_ALL)
        val match = regex.find(stringsXml) ?: error("Missing string resource: $name")
        return match.groupValues[1]
            .replace("\\n", "\n")
            .replace("\\'", "'")
    }
}
