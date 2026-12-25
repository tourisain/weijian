package com.tourisain.weijian.util

import com.tourisain.weijian.data.database.entity.NoteEntity

/**
 * 目录化导出：把一批笔记铺成「目录即笔记本、每篇一个 .md」的结构。
 *
 * 参照 Joplin 的 raw 备份形态（调研见方案文档 §2.12）：目录展开成文件后，
 * 用户能直接用任意编辑器翻看与继续写，跨工具互操作比单个压缩包好得多。
 *
 * 纯逻辑（不碰文件系统），路径与内容都能被 JVM 单测覆盖。
 */
object DirectoryExport {

    /** 一篇笔记的导出结果 */
    data class Entry(
        /** 相对路径，如「工作/周报.md」；用 / 分隔 */
        val path: String,
        /** 文件内容（带 frontmatter） */
        val content: String
    )

    /**
     * 生成导出条目。
     *
     * @param notes 要导出的笔记
     * @param notebookNames 笔记 id → 笔记本名（没有笔记本的笔记放在根目录）
     */
    fun buildEntries(
        notes: List<NoteEntity>,
        notebookNames: Map<String, String> = emptyMap()
    ): List<Entry> {
        // 同名文件会互相覆盖 → 记录已用路径，重名时加序号
        val used = mutableSetOf<String>()
        return notes.map { note ->
            val folder = note.categoryId?.let { notebookNames[it] }
                ?.takeIf { it.isNotBlank() }
                ?.let { safeFileName(it, "notebook") }
                .orEmpty()
            val base = safeFileName(note.title.ifBlank { "未命名笔记" }, "note")
            var path = if (folder.isEmpty()) "$base.md" else "$folder/$base.md"
            var index = 2
            while (!used.add(path)) {
                path = if (folder.isEmpty()) "$base ($index).md" else "$folder/$base ($index).md"
                index++
            }
            Entry(
                path = path,
                content = buildMarkdownExport(
                    title = note.title,
                    content = note.content,
                    tags = note.tags,
                    createdAt = note.createdAt,
                    updatedAt = note.updatedAt
                )
            )
        }
    }

    /**
     * 目录化导出的文件树（用于展示「将会导出哪些文件」）。
     *
     * @return 目录名 → 该目录下的文件名列表（根目录用空字符串表示）
     */
    fun tree(entries: List<Entry>): Map<String, List<String>> {
        val result = linkedMapOf<String, MutableList<String>>()
        entries.forEach { entry ->
            val slash = entry.path.lastIndexOf('/')
            val dir = if (slash < 0) "" else entry.path.substring(0, slash)
            val file = if (slash < 0) entry.path else entry.path.substring(slash + 1)
            result.getOrPut(dir) { mutableListOf() } += file
        }
        return result
    }
}
