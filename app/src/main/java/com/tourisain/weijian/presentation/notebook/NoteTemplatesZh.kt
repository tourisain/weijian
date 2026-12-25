package com.tourisain.weijian.presentation.notebook

/** 内置模板目录（简体中文）。 */
object NoteTemplatesZh {

    val templates: List<NoteTemplates.Template> = listOf(
        // ── 基础 ──
        NoteTemplates.Template(
            id = "blank",
            icon = "file",
            name = "空白笔记",
            title = "",
            content = "",
            description = "从空白页面开始自由书写",
            category = "基础"
        ),

        // ── 工作 ──
        NoteTemplates.Template(
            id = "meeting",
            icon = "users",
            name = "会议记录",
            title = "会议记录",
            content = "---\n日期: {{date}}\n时间: {{time}}\n---\n\n## 会议主题\n\n## 参会人员\n\n## 会议内容\n\n- \n\n## 待办事项\n\n- [ ] \n- [ ] \n\n## 下次会议\n\n",
            description = "记录会议内容与行动项",
            category = "工作"
        ),
        NoteTemplates.Template(
            id = "weekly",
            icon = "calendar",
            name = "周报",
            title = "周报",
            content = "## 本周完成\n\n- \n\n## 下周计划\n\n- \n\n## 遇到的问题\n\n- \n\n## 备注\n\n",
            description = "周度工作总结与计划",
            category = "工作"
        ),
        NoteTemplates.Template(
            id = "project",
            icon = "kanban",
            name = "项目计划",
            title = "项目计划",
            content = "---\n状态: 进行中\n开始日期: {{date}}\n---\n\n## 项目概述\n\n## 目标\n\n- \n\n## 关键里程碑\n\n- [ ] 阶段一：\n- [ ] 阶段二：\n- [ ] 阶段三：\n\n## 资源需求\n\n- \n\n## 风险与应对\n\n| 风险 | 影响 | 应对措施 |\n|------|------|----------|\n|      |      |          |\n",
            description = "里程碑与风险规划",
            category = "工作"
        ),
        NoteTemplates.Template(
            id = "yearly",
            icon = "star",
            name = "年度目标",
            title = "年度目标",
            content = "## 年度主题\n\n## 目标清单\n\n### 事业\n- [ ] \n\n### 学习\n- [ ] \n\n### 健康\n- [ ] \n\n### 财务\n- [ ] \n\n### 关系\n- [ ] \n\n## 季度回顾\n\n| 季度 | 进展 | 调整 |\n|------|------|------|\n| Q1   |      |      |\n| Q2   |      |      |\n| Q3   |      |      |\n| Q4   |      |      |\n",
            description = "全年目标与季度回顾",
            category = "工作"
        ),
        NoteTemplates.Template(
            id = "review",
            icon = "refresh",
            name = "复盘总结",
            title = "复盘总结",
            content = "## 目标回顾\n\n### 本期目标\n- \n\n## 结果盘点\n\n### 完成情况\n- \n\n## 原因分析\n\n- 做得好：\n- 待改进：\n\n## 改进计划\n\n- [ ] \n",
            description = "回顾目标，沉淀经验",
            category = "工作"
        ),
        NoteTemplates.Template(
            id = "okr",
            icon = "chart",
            name = "OKR 目标",
            title = "OKR 目标",
            content = "## O1：目标\n- \n\n### KR1\n- [ ] 关键结果 1\n\n### KR2\n- [ ] 关键结果 2\n\n### KR3\n- [ ] 关键结果 3\n\n## O2：目标\n- \n\n### KR1\n- [ ] 关键结果 1\n",
            description = "目标与关键结果对齐",
            category = "工作"
        ),

        // ── 学习 ──
        NoteTemplates.Template(
            id = "reading",
            icon = "book",
            name = "读书笔记",
            title = "读书笔记",
            content = "## 书籍信息\n\n- 书名：\n- 作者：\n\n## 核心内容\n\n## 摘录\n\n> \n\n## 读后感\n\n",
            description = "书摘与读后感",
            category = "学习"
        ),
        NoteTemplates.Template(
            id = "study",
            icon = "school",
            name = "学习笔记",
            title = "学习笔记",
            content = "## 学习主题\n\n## 关键概念\n\n- \n\n## 详细笔记\n\n### \n\n## 疑问\n\n- \n\n## 参考资料\n\n- \n",
            description = "主题学习与知识整理",
            category = "学习"
        ),

        // ── 生活 ──
        NoteTemplates.Template(
            id = "todo",
            icon = "check",
            name = "待办清单",
            title = "待办清单",
            content = "## 今日待办\n\n- [ ] \n- [ ] \n- [ ] \n\n## 本周目标\n\n- [ ] \n- [ ] \n",
            description = "每日任务与本周目标",
            category = "生活"
        ),
        NoteTemplates.Template(
            id = "diary",
            icon = "pen",
            name = "日记",
            title = "日记",
            content = "---\n日期: {{date}}\n---\n\n## 今日记录\n\n### 天气\n\n### 心情\n\n### 今天发生了什么\n\n\n### 今日感悟\n\n",
            description = "记录一天的心情与感悟",
            category = "生活"
        ),
        NoteTemplates.Template(
            id = "travel",
            icon = "map",
            name = "旅行计划",
            title = "旅行计划",
            content = "## 目的地\n\n## 行程安排\n\n| 日期 | 行程 | 备注 |\n|------|------|------|\n|      |      |      |\n\n## 预算\n\n- 交通：\n- 住宿：\n- 餐饮：\n- 门票：\n\n## 打包清单\n\n- [ ] 证件\n- [ ] 衣物\n- [ ] 药品\n- [ ] 电子设备\n",
            description = "行程、预算与打包清单",
            category = "生活"
        ),
        NoteTemplates.Template(
            id = "recipe",
            icon = "utensils",
            name = "食谱",
            title = "食谱",
            content = "## 菜名\n\n## 食材\n\n- \n\n## 调料\n\n- \n\n## 步骤\n\n1. \n2. \n3. \n\n## 小贴士\n\n> \n",
            description = "食材、步骤与小贴士",
            category = "生活"
        ),
        NoteTemplates.Template(
            id = "idea",
            icon = "pen",
            name = "灵感随笔",
            title = "灵感随笔",
            content = "## 灵感来源\n\n## 此刻的想法\n\n## 可能的展开方向\n- \n\n## 行动提示\n- [ ] \n",
            description = "随手记录闪现的灵感",
            category = "通用"
        ),

    )
}
