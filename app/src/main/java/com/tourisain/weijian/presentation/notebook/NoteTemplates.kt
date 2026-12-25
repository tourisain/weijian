package com.tourisain.weijian.presentation.notebook

/**
 * 内置模板目录。
 *
 * 三语各一份（zh / en / fr），按当前界面语言取；语言不在支持范围时回落中文。
 *
 * 之前模板名、描述、分类、正文骨架全是硬编码中文 —— 英文/法文界面下，
 * 模板选择器是一排中文卡片，新建出来的笔记也是中文骨架，与界面语言对不上。
 * 拆成三份目录后，文案跟着界面语言走。
 *
 * 三份目录的模板 id 必须一一对应，由 `NoteTemplatesTest` 守住。
 */
object NoteTemplates {

    data class Template(
        /** 三语共用的稳定 id（结构守卫用） */
        val id: String,
        /** 图标名 → Lucide 图标（见 TemplatePickerDialog.templateIcon） */
        val icon: String,
        /** 选择器上显示的名字 */
        val name: String,
        /** 新建笔记时用的标题（空白模板为空） */
        val title: String,
        /** 新建笔记时用的正文骨架 */
        val content: String,
        val description: String = "",
        val category: String = "通用"
    )

    /** 按界面语言取模板目录。language 取资源里的语言码（zh / en / fr）。 */
    fun forLanguage(language: String?): List<Template> = when (language?.lowercase()) {
        "en" -> NoteTemplatesEn.templates
        "fr" -> NoteTemplatesFr.templates
        else -> NoteTemplatesZh.templates
    }

    /** 分类（保持首次出现顺序） */
    fun categoriesOf(templates: List<Template>): List<String> =
        templates.map { it.category }.distinct()
}
