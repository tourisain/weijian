package com.tourisain.weijian.presentation.notebook

import android.content.Context
import android.net.Uri
import java.io.File

object ImageUtils {
    /** 将内容 URI 图片复制到应用私有目录，返回新 URI；失败返回 null */
    fun copyToInternal(context: Context, uri: Uri, fileName: String? = null): Uri? {
        return runCatching {
            val dir = File(context.filesDir, "images").apply { mkdirs() }
            val name = fileName ?: uri.lastPathSegment?.substringAfterLast('/') ?: "img_${System.currentTimeMillis()}.jpg"
            val dest = uniqueDest(dir, name)
            context.contentResolver.openInputStream(uri)?.use { input ->
                dest.outputStream().use { output -> input.copyTo(output) }
            }
            Uri.fromFile(dest)
        }.getOrNull()
    }
}

/**
 * 同名文件加 `_2`、`_3`… 序号后缀：两次选同一张图（文件名相同）时，
 * 后一次复制会把前一张的文件静默顶掉，两个附件指向同一份数据。
 */
internal fun uniqueDest(dir: File, name: String): File {
    val first = File(dir, name)
    if (!first.exists()) return first
    val dot = name.lastIndexOf('.')
    val base = if (dot > 0) name.substring(0, dot) else name
    val ext = if (dot > 0) name.substring(dot) else ""
    var i = 2
    while (true) {
        val candidate = File(dir, "${base}_$i$ext")
        if (!candidate.exists()) return candidate
        i++
    }
}
