package com.tourisain.weijian.util

/**
 * 未链接提及：正文里出现了某篇笔记的标题，但没有用 `[[...]]` 建立链接。
 *
 * 参照 Logseq 的 Linked / Unlinked References 双栏（调研见方案文档 §2.11）：
 * 「提到了但没建链」是知识库里真实存在的连接，提醒用户可以补上链接。
 */
object UnlinkedMentions {

    /**
     * 找出正文里提到、但**没有**用 `[[...]]` 链接的笔记标题。
     *
     * @param content 正文
     * @param titles 候选笔记标题
     * @return 命中的标题（去重、保持候选顺序）
     */
    fun find(content: String, titles: List<String>): List<String> {
        if (content.isEmpty() || titles.isEmpty()) return emptyList()

        // 先把已建链接的标记整段挖掉：那些位置不算「未链接提及」
        val withoutLinks = NoteLinkParser.maskLinks(content)

        return titles
            .filter { it.isNotBlank() }
            .filter { withoutLinks.contains(it, ignoreCase = true) }
            .distinct()
    }
}
