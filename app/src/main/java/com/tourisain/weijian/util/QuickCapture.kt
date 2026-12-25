package com.tourisain.weijian.util

/** 快速记录的解析结果：第一行当标题，其余当正文。 */
data class QuickCapture(val title: String, val content: String)

/** 标题最大长度，超出截断。 */
private const val MAX_TITLE = 40

/**
 * 解析快速记录输入框的内容。
 *
 * 第一行作为笔记标题（最多 40 字），其余行作为正文。纯空白输入返回空标题，
 * 调用方据此放弃创建（不产生空笔记）。
 */
fun parseQuickCapture(input: String): QuickCapture {
    val lines = input.replace("\r\n", "\n").replace("\r", "\n").split("\n")
    val title = lines.firstOrNull()?.trim().orEmpty().take(MAX_TITLE)
    val content = lines.drop(1).joinToString("\n").trim()
    return QuickCapture(title = title, content = content)
}
