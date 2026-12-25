package com.tourisain.weijian.util

/**
 * 封面的纯逻辑：从正文里找出可以当封面的图片。
 *
 * 微简的图片是插在正文里的 Markdown 图片语法（`![说明](file:///…)`），
 * 封面直接复用其中一张 —— 不再让用户把同一张图存两遍。
 */
object NoteCover {

    /** 正文里的图片地址（按出现顺序去重） */
    fun imageUris(content: String): List<String> =
        IMAGE_PATTERN.findAll(content)
            .map { it.groupValues[1].trim() }
            .filter { it.isNotEmpty() }
            .distinct()
            .toList()

    private val IMAGE_PATTERN = Regex("""!\[[^]]*]\(([^)]+)\)""")
}
