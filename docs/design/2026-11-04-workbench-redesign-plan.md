# 微简 3.0 — 工作台重构方案（Workbench Redesign）

> 日期：2026-11-04
> 上一版：`2026-11-03-ui-redesign-plan.md`（纸白·高可读）
> 本版方向：**B 工作台（列表优先 + 目录抽屉 + 平板三栏）+ 全面重构（块级引用 + 关系图）**
> 状态：待用户审阅

---

## 0. 一页结论

上一轮只换了色板和字阶，**没有换骨架**——`Magazine*` 前缀还剩 35 处，首页仍是 150dp 水彩插画 + 全英文诗题。所以"界面不好看"是准确的。

本轮做三件事：

1. **拆掉杂志骨架**：删净头图 / 英文标题 / 纸片按钮 / 衬线大标题，首页让位给内容与写作动作。
2. **换成工作台结构**：列表为主屏，手机 = 单栏 + 抽屉，平板 = 真三栏；底部导航收敛为「笔记 · ➕ · 搜索」。
3. **动数据模型**：新增块（block）层，支持块级引用与关系图，Room 升到 v94。

品牌识别保留：纸白底 + 藏青强调色 + 衬线只用于笔记标题。

---

## 1. 现状诊断（每条都带代码位置）

| # | 问题 | 位置 | 证据 |
|---|------|------|------|
| 1 | 只换皮没换骨架 | 全项目 | `Magazine` 标识 54 处命中（含注释）：TodayFlowScreen / PageEditor / TemplatePickerDialog / SearchScreen / NotebookView / MagazineArt / WysiwygRenderer |
| 2 | 首页 1/3 屏是水彩插画 | `TodayFlowScreen.kt:161-179` | `MagazineArtHeader` 固定 150dp 高，内嵌 Canvas 手绘山/海/城/街角/纸页 |
| 3 | 中文 App 首屏给英文诗 | `MagazineArt.kt:13-15` | 三组全英文主副标题，如 `ArtGroup("A Walk Above the Valley", "the hills keep their own hours")` |
| 4 | 首屏看不到一条笔记 | `TodayFlowScreen.kt:95-100` | 头图 150dp + 标题块 + 4 纸片按钮 + 新建行 ≈ 400dp 才开始有内容 |
| 5 | 三个 Tab 里没有一个是"写" | `AppTabs.kt:23-32` | Today / Notes / Search；写笔记藏在"新建"按钮后 |
| 6 | 中英混排 | `TemplatePickerDialog.kt`（6 处）、`NoteTemplates.kt` | 19 个模板名硬编码中文，界面跟随系统语言 → 英文系统下出现中文模板卡片 |
| 7 | 编辑器一屏三套工具 | `PageEditor.kt`（1892 行） | 顶部 Edit\|Preview 分段 + ⋯ 菜单 + 浮在键盘上的 8 键浮层 |
| 8 | 列表行五碎片抢注意力 | `SearchScreen.kt` / `AllNotesScreen.kt` | 圆点 + 衬线标题 + 摘要 + 笔记本标签 + 时间 |
| 9 | 元信息行笔记本名显示反了 | `PageEditor.kt`（本轮前） | `if (notebookName.isNullOrBlank()) "$date · $time" else "$date · $time · $notebookName"` —— 条件写反 |

---

## 2. GitHub 调研与借鉴结论

### 2.1 本轮新增调研

| 项目 | Star | 借鉴点 |
|------|------|--------|
| [AFFiNE](https://github.com/toeverything/AFFiNE) | 67–72k | 文档 / 白板 / 数据库合一，"everything is a block"；本地优先 + 离线可用 |
| [Zettlr](https://github.com/Zettlr/Zettlr) | 13k | **三栏布局**（文件树 / 编辑器 / 自动目录）；**专注模式**（非当前段落淡出）；工具栏可自定义；**状态栏**放字数与番茄钟；`[[` 链接带自动补全 |
| [Notesnook](https://github.com/simulot/notesnook) | 14k | 现代 UI + 端到端加密；Evernote 替代品里最像"正经软件"的 |
| [Anytype](https://github.com/anyproto/anytype-ts) | — | 对象化数据模型 + 类型化属性 + 关系 |
| [Open-source Notion 替代品横评](https://toolindex.net/blog/open-source-notion-alternatives-2026) | — | 用户离开 Notion 的真实原因：**数据锁定、离线差、加载慢、AI 偷传数据** |

### 2.2 结论

把两轮调研加总，同行能力收敛成四类，本轮只做其中"感知最强 + 能落地"的部分：

| 类别 | 同行做法 | 微简决定 |
|------|---------|---------|
| 数据是你自己的 | Joplin 纯 Markdown、Trilium Markdown 导出、Logseq 纯文本 | 保留上轮的 Markdown 导出；**块 ID 存在独立表**，正文保持干净可导出 |
| 链接把笔记连成网络 | SiYuan 块级引用、Logseq 块引用、Obsidian `[[note#^block]]` | **本轮做**：`[[标题#^blk_xxx]]` |
| 打开即写不被引导 | Zettlr 专注模式、多数 App 的 inline 快速记录 | **本轮做**：快速记录框 + 专注模式 |
| 界面是工具不是作品 | Zettlr / Notesnook / Joplin：无装饰、高密度、写作优先 | **本轮做**：工作台结构 |

**明确不抄**：白板/画布（AFFiNE）、Kanban/数据库视图（AppFlowy）、查询语言（Logseq Dataview）、闪卡、PDF 标注——它们要么是另一个产品，要么要重写数据模型。

---

### 2.3 第三轮补充：Material 3 自适应规范（直接改写 B2/B3 的做法）

> 数据为 2026-11-05 通过 Google 官方自适应导航文档与 MD3 规范摘录实查，非记忆。

**窗口尺寸类（唯一断点来源，不自己拍脑袋）**

| 尺寸类 | 宽度 | 典型设备 | 导航组件 |
|--------|------|----------|----------|
| Compact | < 600dp | 手机竖屏 | NavigationBar / 模态抽屉 |
| Medium | 600–839dp | 平板竖屏、折叠屏 | NavigationRail |
| Expanded | 840–1199dp | 平板横屏、小桌面 | NavigationDrawer（常驻） |
| Large | 1200–1599dp | 桌面 | 常驻抽屉 |
| Extra-large | ≥ 1600dp | 超宽屏 | 多栏 |

**导航选型决策树（官方口径）**

- **2 个目的地 → Tabs**（放在顶栏下方）
- **3–5 个目的地** → Compact 用 NavigationBar、Medium 用 NavigationRail、Expanded 用 NavigationDrawer
- **6+ 个目的地，或层级式（带嵌套分区）→ 导航抽屉**，用「标题 + 分割线」分组
- NavigationBar 的红线：**少于 3 项或多于 5 项都不要用**；标签必须常显；选中用填充图标、未选中用线性图标

**三种标准自适应布局（canonical layouts）**

| 布局 | 结构 | 紧凑屏行为 | 展开屏行为 |
|------|------|-----------|-----------|
| **list-detail** | 一组条目 + 一个详情 | 详情是 push 出去的目的地，返回键回列表 | 两栏并排，返回键退出整屏 |
| **supporting-pane** | 主内容 + 辅助面板（如文档 + 目录） | 辅助面板是 bottom sheet | 辅助面板停靠在主内容旁边 |
| feed | 一组平等条目，无详情面板 | 一到两列 | 更多列（GridCells.Adaptive，不需要尺寸类分支） |

**空面板陷阱**：展开屏下详情面板在未选中时若为空，会被用户读成「渲染坏了」→ 应自动选中第一项，或显示明确占位。

**本项目的对应结论**

| 我们的界面 | 对应 MD3 布局 | 做法 |
|---|---|---|
| 笔记列表 + 编辑器 | **list-detail** | 手机：编辑器全屏 push，返回键回列表；平板：两栏并排 |
| 编辑器 + 大纲目录 | **supporting-pane** | 手机：目录是底部 sheet；平板：目录停靠为第四栏 |
| 笔记本树（空间） | **层级式导航 → 抽屉** | 手机：模态抽屉；平板：常驻第一栏 |
| 列表的分组筛选 | feed 变体 | 筛选 chips，不是导航 |

**⚠️ 对 B1 的修正**：B1 交付的底栏是「笔记 · ➕ · 搜索」——真目的地只有 **2 个**，且 FAB 混在导航栏里，**正落在 MD3 点名的红线**上（NavigationBar 至少 3 项；FAB 不属于导航栏）。B2 必须修正，详见 `4.1。

**编辑器规范（来自 2026 年笔记 App 模式矩阵，与 `5.3 互相印证）**

> "Editor — Support writing and adding media. Pattern: **clean canvas with contextual toolbar**. Risk to avoid: **permanent clutter from every feature**."
> "A note editor should **feel quiet by default**, then reveal formatting, sharing, export and AI actions **only when relevant**. Editor screens should **separate primary writing from secondary controls**."
> 常见移动端编辑器构成：标题字段 → 正文画布 → 附件行 → **上下文格式工具栏** → 溢出菜单 → **元信息页脚**。富文本、清单、绘图、扫描、语音、链接**不应争抢第一次点击**。
> "Customizable Toolbar lets you choose which tools you want to see on your toolbar, hiding the rest."（Noteshelf 3, 2026）
> "Focus mode lets you completely…"（同上）

→ `5.3 的「顶栏 / 状态栏 / 上下文工具栏」三段式与「格式抽屉」正是这条规范的具体落地，**B3 不改方向，但工具栏改成"上下文相关时才露出来"**。

---

### 2.4 第四轮补充：关系图 / 属性面板的 GitHub 实现范式

> 2026-11-05 实查 GitHub 项目 README 与源码结构，非记忆。

**关系图（graph view）**

| 项目 | 做法 | 对微简的取舍 |
|------|------|-------------|
| [mvrozanti/vault-graph](https://github.com/mvrozanti/vault-graph) | Markdown 库上的 2D canvas 力导向查看器 | **与微简选型一致**：2D + Canvas + 自写力导向，不引图框架 |
| [nverkhachoyan/obsigraph](https://github.com/nverkhachoyan/obsigraph) | 轻量可定制力导向图渲染库 | 结论一致：力导向不需要重框架，几十行数学就够 |
| [Apoo711/obsidian-3d-graph](https://github.com/Apoo711/obsidian-3d-graph) | Rust + WASM 物理引擎跑在 Web Worker；changelog 专门修"加节点时布局抖动" | **两条硬结论**：① 物理计算必须离开 UI 线程；② 布局要稳定（加节点不重排）。微简取其第 ① 条（后台线程预计算），② 留到 B7 |
| Black Myth: Wukong 官方关系图 | 布局在构建期算好，渲染时只画 | 直接采纳为微简的渲染模型：**预计算 + 缓存，绘制零计算** |

**属性面板 / 元数据（properties）**

| 项目 | 做法 | 对微简的取舍 |
|------|------|-------------|
| [mdelobelle/metadatamenu](https://github.com/mdelobelle/metadatamenu) | 给笔记加**类型化字段**（类型、状态、标签、日期），可视图化筛选 | B7 属性面板的直接参照：字段 = 键 + 类型 + 值 |
| [chhoumann/MetaEdit](https://github.com/chhoumann/MetaEdit) | 把元数据解析成结构化类型（`metaType.ts` / `parser.ts` / `metaController.ts` 三件套） | 架构参照：**解析 / 模型 / 控制三层分开**，别把属性逻辑塞进编辑器 |
| [ycastorium/bionic-castor](https://github.com/ycastorium/bionic-castor) Obsidian 语法参考 | `[[note#^block]]` 块引用 + `key:: value` 行内字段 | 印证：块引用与行内属性是同一套 Markdown 扩展语言的两面 |

**这一轮对方案的实质影响**（都已落到 B6 代码里）

1. 关系图**不做 3D、不做 WebGL、不引第三方图库**——2D Canvas + 自写力导向，够用且零依赖
2. 布局**预计算并缓存**、物理计算**离开 UI 线程**（`withContext(Dispatchers.Default)`）
3. 关系图入口**收进空间抽屉**，不占导航位（与 `12 决策 3 一致）
4. B7 属性面板按「解析 / 模型 / 控制」三层设计，**属性不写进正文**（沿用块 ID 的同一决策）

### 2.5 第五轮补充：回收站（trash）与模板体系的 GitHub 范式

> 2026-11-05 实查 Joplin / Obsidian 官方文档与 GitHub 仓库，非记忆。

**回收站 / 删除**

| 项目 | 做法 | 对微简的取舍 |
|------|------|-------------|
| [Joplin Trash PR #2632](https://github.com/laurent22/joplin/pull/2632) | 删除的笔记进「回收站」笔记本（系统标签实现）；可恢复 / 永久删除 / **Empty trash 清空**；**永久删除要二次确认**；删笔记本时里面所有笔记一起进回收站；回收站里的笔记**不参与搜索**、**禁止编辑**；历史版本保留到笔记被永久删除 | 逐条采纳：恢复 / 永久删除 / 清空 / 永久删除二次确认 / 搜索天然排除（DAO 已过滤 `is_deleted`）/ 回收站条目只读 |
| [Joplin Note History](https://github.com/husain3012/joplin/blob/dev/readme/note_history.md) | 「每当笔记被删除，最后一个版本仍作为历史版本保留；缺的只是一个回收站界面」 | **微简此前正是这个状态**：数据层 API 齐全（`getDeletedNotes` / `restoreNote` / `permanentDeleteNote`），界面一个入口都没有 → 删掉的笔记再也找不回来。本轮补上界面 |
| Obsidian File recovery（官方帮助） | 删除的文件进 `.trash`（可配置：系统回收站 / 自有回收站 / 永久删除）；快照默认每 5 分钟一次、**保留 7 天**，保留期可配 | 微简取「**保留期可配 + 后台定期清理**」：回收站保留 **30 天**，`CleanupWorker` 每天清一次过期内容 |
| [obsidian-auto-delete](https://github.com/CodyBontecou/obsidian-auto-delete) | 默认 30 天过期，可选「进回收站」或「永久删除」 | 30 天与微简一致（Obsidian 快照 7 天偏短，对「误删」不够保险） |
| [obsidian-mcp](https://github.com/StevenStavrakis/obsidian-mcp) | 「Trash is the default」；**永久删除必须用 `confirm_path` 精确匹配路径**，等于二次确认 | 采纳「永久删除二次确认」这条 |

**模板体系**

| 项目 | 做法 | 对微简的取舍 |
|------|------|-------------|
| [Obsidian Templates 核心插件](https://obsidian.md/zh/help/plugins/templates) | 模板是一个文件夹里的笔记，插入到光标处；支持变量 `{{title}}` `{{date}}` `{{time}}`（可带格式 `{{date:YYYY-MM-DD}}`）；**模板里的属性（YAML frontmatter）会合并进目标笔记** | B7 要补两件事：**① 模板变量**（日期/时间/标题自动填）；**② 模板属性合并进笔记属性** |
| [Obsidian Daily notes 核心插件](https://obsidian.md/zh/help/plugins/daily-notes) | 「打开今天（或指定日期）的笔记，不存在就创建」，可绑定模板与独立文件夹 | B7 的「每日笔记」直接照这个语义做 |
| [BaumSebastian/Obisidan-Templates](https://github.com/BaumSebastian/Obisidan-Templates)、[OB_Templates](https://gitcode.com/gh_mirrors/ob/OB_Template) | 模板库按用途分类（日志 / 项目 / 课程 / 书籍 / 决策 / 会议 / 追踪），每个模板带 YAML frontmatter（type / tags / date / status） | 微简现有 22 个模板的分类结构（基础 / 工作 / 学习 / 生活 / 健康 / 通用）方向一致；缺的是 **frontmatter 化**（→ 属性面板）与 **日期变量** |

**这一轮对方案的实质影响**

1. **回收站从「数据层早就做好、界面没入口」补成完整闭环**：恢复 / 永久删除 / 清空 / 30 天保留 / 每天后台清理；永久删除连带清 `blocks` 与双向链接（不留悬挂引用）
2. **模板补两块**：日期时间变量（Obsidian `{{date}}` 范式）+ 属性合并（frontmatter 范式）——这两件事都指向 B7 的属性面板
3. **模板三语化**：此前模板名/描述/分类/正文骨架全是硬编码中文，英文/法文界面下是一排中文卡片、新建笔记是中文骨架 → 拆成 zh/en/fr 三份目录，按界面语言取

### 2.6 第六轮补充：Markdown 编辑器的两套渲染与工具栏收敛

> 2026-11-05 实查 GitHub 项目 README 与源码结构，非记忆。

| 项目 | 做法 | 对微简的取舍 |
|------|------|-------------|
| [diffplug/overtype](https://github.com/diffplug/overtype) | 「轻量 Markdown 编辑器库，用**不可见 textarea 覆盖层**实现完美 WYSIWYG 对齐」，工具栏可选 | **印证微简 WYSIWYG 的 1:1 长度约束是对的**（光标映射依赖它）。也印证「常驻工具栏 + 可选扩展」的分工 |
| [xianjerry/vditor](https://github.com/xianjerry/vditor) | 三种编辑模式：所见即所得 / **即时渲染（Typora 式）** / 分屏预览；带大纲 | 微简的编辑态 = **即时渲染（IR）**：标记隐藏但结构保留；大纲是独立入口 |
| [overtype](https://github.com/panphora/overtype) | 「就只是一个 textarea」的极简派 | 提醒：编辑器能力要克制，别把工具栏越堆越满 |

**这一轮对方案的实质影响（都落进了代码）**

1. **编辑态与预览态必须共用同一套行判定**，否则来回切换时内容跳变。微简此前是两套独立实现（编辑态 `startsWith`、预览态 `trim` 后前缀匹配）→ 有序列表因 `^` 锚点只在第一行生效、缩进子列表两边不一致。现在统一到 `util/MarkdownLineParser`（纯函数，单测守住）
2. **WYSIWYG 的 1:1 约束靠「标记实际长度」保证**：解析结果额外给出 `marker`，编辑态按它的长度透明化/替换，长度错位会立刻被单测发现
3. **工具栏收敛**：顶栏只留「返回 / 大纲」，低频的专注模式与笔记级动作（收藏/历史/分享/导出/隐私/删除）统一进「⋯」菜单；格式抽屉只放块级格式与排版，**收藏从格式抽屉移出**（它是笔记级操作，不是格式）

### 2.7 第七轮补充：入口层（命令面板 / 分享接收 / 应用快捷方式）

> 2026-11-05 实查 GitHub 项目 README 与 Android 官方文档，非记忆。

**命令面板（Command Palette）**

| 项目 | 做法 | 对微简的取舍 |
|------|------|-------------|
| [137Foundry 的命令面板设计文](https://137foundry.com/articles/command-palette-interface-users-actually-reach-for) | 「过去五年里任何正经生产力工具都有同一个快捷键：**Cmd+K / Ctrl+K**，一个浮动输入框」 | 微简取 **⌘K / Ctrl+K**（外接键盘 / 平板可用） |
| [Prowl Command Palette](https://github.com/abhi21git/Prowl/blob/refs/heads/main/docs/components/command-palette.md) | 「⌘P 可搜索的启动器，几乎覆盖每个动作：输入名字，回车」 | **命令与搜索合一**：一个输入框既能搜笔记也能跑命令 |
| [lazy-claude 命令面板设计](https://github.com/brunos3d/lazy-claude/blob/main/docs/superpowers/specs/2026-08-03-command-palette-design.md) | 「global search and navigation overlay，ctrl+k 打开，输入几个字符，选一个项目」 | 空输入时列出常用命令（不留空白页），有输入时命令与笔记一起匹配 |
| [waypoint](https://github.com/alexsilver8/waypoint) | 键盘优先的命令面板与启动器 | 快捷键优先于触屏位置 |

**分享接收（Share Sheet）**

| 项目 | 做法 | 对微简的取舍 |
|------|------|-------------|
| [Capacities Quick Note Pro](https://github.com/dep/capacities-quick-note-pro) | 「Share Target Integration：从任意 App 分享文本，直接进每日笔记」；只分享 URL 时自动存成 weblink | 采纳**分享文本 → 直接建笔记**；URL 特殊处理留到 B15 |
| [QuickNote](https://github.com/endedech/QuickNote) | 「Share Integration：用系统分享菜单把别的 App 的文字存成笔记」+ App Widget（Jetpack Glance）+ 回收站 + 生物识别锁 | 采纳分享接收；微简已有小组件与回收站 |
| [QuickNoteApp](https://github.com/symph0nic/QuickNoteApp) | 计划中的「Share to QuickNote」intent | 同上 |
| Android 官方快捷键文档 | 「分享目标是**动态快捷键的子集**，会显示在 Android 分享菜单的直接分享列」 | 分享接收要同时出现在分享菜单与快捷方式体系里 |

**应用快捷方式（App Shortcuts）**

| 项目 | 做法 | 对微简的取舍 |
|------|------|-------------|
| [NoteApp](https://github.com/amiteshsinghk/NoteApp) | 「长按应用图标 → 笔记列表 / 新建笔记（Android 7.1+）」 | 微简已有 4 个静态快捷方式（新建文本/手写/图片/语音）——**本轮不挤占**，今日笔记等入口放命令面板 |
| Android 官方文档 | 静态快捷键 + 动态快捷键 + **rank 排名**；`reportShortcutUsed` 追踪使用率；启动器最多显示 4 个（2 静态 + 2 动态） | 后续可做**动态快捷键**：把「最近笔记」「今日笔记」按使用频率推到长按菜单 |

**这一轮对方案的实质影响**

1. **命令面板落地**：顶栏 🔍 升级为「命令面板」—— 空输入列 8 个常用命令（新建笔记 / 今日笔记 / 关系图 / 回收站 / 收藏 / 私密 / 标签 / 设置），有输入时命令与笔记一起匹配；⌘K / Ctrl+K 唤起
2. **分享接收落地**：manifest 加 `ACTION_SEND` + `text/plain`，分享进来的文字按「首行标题 / 其余正文」建笔记（复用 `parseQuickCapture`）—— 移动端最高频的捕获入口，此前完全缺失
3. **快捷方式不动**：已有 4 个静态快捷方式覆盖了新建的各种形态，再加会互相挤掉（官方限制 4 个），新增入口统一放命令面板

### 2.8 第八轮补充：关系图的大规模布局 + 属性筛选视图

> 2026-11-05 实查 GitHub 项目 README 与 Obsidian 官方文档，非记忆。

**关系图布局**

| 项目 | 做法 | 对微简的取舍 |
|------|------|-------------|
| [ForceAtlas2](https://github.com/bhargavchippada/forceatlas2) | Gephi 的 FA2，被列为「fastest」实现，能处理 large / weighted graphs；核心是**用速度更新位置**（而非直接改位置）+ **gravity** 把节点拉向中心 | 微简的布局改成 **FA2 式**：速度更新（带阻尼与限速）+ gravity 替掉原来固定的向心系数；位置更新在节点多时来回抖动，速度更新带惯性、收敛更稳 |
| [d3-force](https://blog.gitcode.com/6a9386bab090797d1b4fd20c655a8cff.html) | `forceX/forceY`（拉向画布中心）、`forceRadial`（按半径分层） | 同上，gravity ≈ forceX |
| [AntV Layout](https://github.com/antvis/layout) | 一整套图布局算法集合，按图规模选算法 | 微简维持自写（零依赖），但**节点数超阈值就聚焦**，不做算法堆叠 |

**属性筛选（Obsidian Bases 范式）**

| 项目 | 做法 | 对微简的取舍 |
|------|------|-------------|
| [Obsidian Bases 参考](https://github.com/aliasunder/agent-skills/blob/main/skills/obsidian-vault/references/bases.md) | 「**Filters pick the notes, formulas compute extra columns, and views lay them out**」—— 三层：筛选 → 列 → 视图 | 微简的属性面板此前只有「存」，没有「用」；本轮补第一层：**按属性值筛出笔记** |
| [Obsidian Bases 指南（2026）](https://got.md/obsidian-bases) | 「基于属性的数据库式视图，无需编程」 | 筛选器做成**选属性 → 选取值**两步，不引入查询语言 |
| [Wiki Dashboard](https://github.com/Ar9av/obsidian-wiki/blob/main/.skills/wiki-dashboard/SKILL.md) | 多条件筛选（folder AND tag） | 后续可加多条件；本轮单条件先跑通 |

**这一轮对方案的实质影响**

1. **B10 关系图补齐**
   - 布局改 FA2 式（速度更新 + gravity）→ 大图更稳
   - **初值缓存**：跨次布局沿用上次的内部坐标，新增节点放在其邻居的平均位置上 → **加节点不重排**（`Result.rawPositions` 专门带回归一化前的坐标，用归一化后的坐标当初值会让老节点整体漂移）
   - **>500 节点聚焦**：保留连接数最多的那些，其余隐藏，页头提示「已聚焦，N 个节点未显示」
2. **B12 按属性筛选**：空间抽屉加「按属性筛选」→ 选属性名 → 选取值 → 首页列表只留命中的笔记；判定抽成纯函数 `util/PropertyFilter`（界面与 ViewModel 共用一份，避免两处逻辑不一致）

---

### 2.9 第九轮补充：同步 / 大屏 / 无障碍 / 快捷键 / 脚本（换方向，不重复前八轮）

> 2026-11-06 实查各仓库 README 原文（`raw.githubusercontent.com` 抓取），GitHub API 触发限流故未取星数；未核实项逐条标注。

#### 同步：CRDT 全部不做，走「Markdown 即真相源」

| 项目 | 做法 | 对微简的取舍 |
|------|------|-------------|
| [Yjs](https://github.com/yjs/yjs) | `Y.Text/Y.Map` 共享类型；**state vector** 只交换差异；**UndoManager 按 origin 隔离**撤销 | JS 实现，Android 需 wasm/Rust FFI，与纯 Kotlin/Room 架构冲突 → **不引入**；但「撤销按来源分级（本地输入 / 远端合并 / 程序化改写）」的概念值得抄 |
| [y-crdt/yrs](https://github.com/y-crdt/y-crdt) | Rust 实现 Yjs 协议；README 附各语言绑定功能对等矩阵 | 其 Kotlin 绑定 [ykt](https://github.com/y-crdt/ykt) README 自述 **"not active"** → **Kotlin/原生 Android 目前没有活跃的 Yjs 绑定**，走 CRDT 等于自维护 JNI |
| [Automerge](https://github.com/automerge/automerge) | 自述「**the PostgreSQL of your local-first app**」；Rust 核心 + 二进制格式规范 + **C API**（走 JNI 的形态） | 需 Rust 工具链 + NDK 交叉编译，CI 复杂度远超当前 Gradle-only 工程 → **不引入**；但「**序列化格式先定死再谈同步**」这条要先抄 |
| [obsidian-git](https://github.com/denolehov/obsidian-git) | **Git 当同步通道**：定时 commit/pull/push；Source Control / History / Diff 三视图；**冲突块内联解决**（保留其一 / 都保留 / 共同祖先） | 不引 CRDT 也能多端同步的成熟范式 → 微简借「**三方 diff + 冲突内联选择**」：纯 Kotlin 可写，且不破坏架构 |
| [Nextcloud Notes](https://github.com/nextcloud/notes) | **笔记即文件**，App 只是渲染器 + 索引；另提供 REST API | 绕开 CRDT 的第二条路 → 微简可把 `MarkdownExport` 从「导出功能」升级为「存储格式」，Room 降级为索引；但属**架构级改动**，本轮不做 |

#### 大屏 / 无障碍 / 快捷键 / 脚本

| 项目 | 做法 | 对微简的取舍 |
|------|------|-------------|
| [Compose Samples](https://github.com/android/compose-samples) | 官方样例含 **Reply**（手机/平板/折叠屏自适应）与 **JetNews**（`currentWindowAdaptiveInfo()` / `isWidthAtLeastBreakpoint`） | 依赖清单是 `material3-adaptive-navigationSuite` + `androidx.window`，但微简 Compose BOM 停在 **2024.06.00**，**需先查证最低版本要求**才能动 → 双栏改造留到 BOM 升级那一轮 |
| [android/skills](https://github.com/android/skills) | Google 技能库；`jetpack-compose/adaptive/references/keyboard_shortcuts.md` 是一份**「先盘点动作再写处理器」**的清单式工作流 | 直接变成微简快捷键映射表的**设计骨架**：先列动作，再写处理器 |
| [large-screen-codelabs](https://github.com/android/large-screen-codelabs) | 官方大屏 codelab 配套工程，含 **hinge 处的焦点管理** | 双栏布局在折叠/展开瞬间焦点不能丢在不可见那栏 → 与双栏改造同轮做 |
| [Compose Codelabs](https://github.com/android/codelab-android-compose) | 目录含 **Accessibility codelab** 与 Adaptive codelab | Compose 无障碍标准动作清单：语义合并、contentDescription 策略、对比度、点击目标、焦点顺序 → 微简的纸纹/装饰图形对 TalkBack 是纯噪声，需剔除 |
| [Obsidian API](https://github.com/obsidianmd/obsidian-api) | `obsidian.d.ts` 即规范：**`Keymap` 按 Scope 分层**、**`Hotkey{modifiers,key}`**、命令自带可选 `hotkeys` 字段 | 三点可落地：① **`Mod` 语义修饰键**（mac 是 ⌘、其它平台是 Ctrl，微简现写死 `isCtrlPressed`）；② 命令加可选 hotkey 字段，命令面板能显示绑定；③ Scope 分层避免全局快捷键与输入框冲突 |
| [Obsidian Sample Plugin](https://github.com/obsidianmd/obsidian-sample-plugin) | `manifest.json` + `main.js` + `styles.css` 三产物；**`versions.json` 维护「插件版本 ↔ 最低宿主版本」兼容矩阵** | 做插件能力时最容易踩的一层：版本兼容矩阵。真正的插件运行时成本高 → 通用脚本引擎本轮不做 |
| [Rhino](https://github.com/mozilla/rhino) | Java 里的 JS 引擎，MPL-2.0；有 **"Testing on Android"** 集成测试模块；**官方把「能读写文件/加载脚本」视为危险面** | Android 上确有成熟 JS 引擎，但需 Java 17 desugar、体积 MB 级 → **通用脚本引擎不做**；若做，先做「受限动作 DSL」（对标 `util/TemplateVariables.kt` 变量体系），纯 JVM 可测 |
| [Paparazzi](https://github.com/cashapp/paparazzi) | 「render your application screens **without a physical device or emulator**」，JVM 里出截图 | 纸白底 + 藏青强调色是强视觉契约，大字号/双栏/主题色改动「肉眼看不出、用户一眼看出」→ 可把排版固化成回归断言（**仅 test 依赖**，不增运行时体积） |

#### 这一轮对方案的实质影响

1. **CRDT 同步明确不做**（Yjs 无活跃 Kotlin 绑定、Automerge 需 Rust+NDK）→ 同步议题走「Markdown 即真相源」或「三方 diff 冲突内联解决」，且**不是本轮**
2. **新增 B17：快捷键映射表** —— 把 `PageEditor.kt` 里散落的 `isCtrlPressed && key == Key.X` 改成可查询的 `Map<Action, Shortcut>`，引入平台相关的 `Mod` 判定（⌘/Ctrl），Scope 分层（全局 / 编辑器）；**零依赖、纯 Kotlin、可 JVM 单测**，是本轮之后最划算的一步
3. **新增 B18：无障碍语义加固** —— 纸纹与装饰图形对 TalkBack 剔除语义、图标 contentDescription 去重、正文行高改 sp 自适应
4. **双栏（列表-详情）暂缓** —— 卡点是 Compose BOM 版本下限未核实，须先查证 `material3-adaptive` 的最低版本，且要带上 hinge 焦点保持，不能单独开一轮

---

### 2.10 第十轮补充：中文检索 / IME / 跳转 / 启动性能（换方向）

> 2026-11-06 实查各仓库 README 原文与关键源文件（GitHub API 限流处改用 `raw.githubusercontent.com`），未核实项逐条标注。

#### 中文检索（本轮落地的那条线）

| 项目 | 做法 | 对微简的取舍 |
|------|------|-------------|
| [思源笔记 SiYuan](https://github.com/siyuan-note/siyuan) | `kernel/search/hanconv.go` 维护繁→简折叠映射与反向索引，把搜索关键字**逐字展开成繁简等价字符类**——搜「诗」也能命中「詩」；`mark_context.go` 用 64KB 滑动窗口扫长文本并对齐 UTF-8 rune 边界 | 直接落到「搜索结果高亮」这一层：一张对照表 + 一个纯函数即可，不碰编辑器架构。**AGPL-3.0：只抄算法思路，不复制代码**；数据改用 OpenCC（Apache-2.0） |
| [KnowNote](https://github.com/Xinjigalaxy/KnowNote) | `FtsText.kt` 三个纯函数（`index` / `buildMatch` / `highlightTerms`）无 Android 依赖；三条硬约束写在注释里：**Android 不保证编译 FTS5**、**不能用 `sqlite_master` 判断虚拟表存在**（要按行为探测）、**大小写折叠必须用 `Locale.ROOT`**（土耳其语环境会把 `I` 折成 `ı`） | 「把分词/查询编译从 Room 里抽出来做成纯 Kotlin」这个形状微简该有；**`Locale.ROOT` 这一条本轮直接落地**（微简原用默认 `lowercase()`）。FTS5 降级链需要真机/Robolectric 验证 → **本轮不做** |
| [Markor](https://github.com/gsantner/markor) | `TextSearchHandler.java` 的 `Match(start,end)` 带 `shiftStart/shiftEnd`：**正文被编辑后，所有后续命中位置随 delta 平移**；`findNearbyIndex` 在光标落于两个命中中间时选更近的 | 「跳转到字词」的完整实现范式。**但高亮 span 的字符基准必须与现有 Markdown 双渲染一致**，否则会高亮错位 —— 这是本条唯一的落地坑 |

#### 其余方向（本轮只记，不动）

| 项目 | 做法 | 对微简的取舍 |
|------|------|-------------|
| [语燕输入法 YuyanIme](https://github.com/gurecn/YuyanIme) | 内置**简拼 / 全拼**双通道，支持繁简与中英混输 | 「简拼」可脱离输入法引擎变成**搜索通道**：打 `wj` 命中「微简」。需要一张「汉字→拼音首字母」表（~2 万字）+ 笔记表加一列 `initials`。**多音字会误召回**（「行」→ h/x），且表是外部数据资产，须标注来源与许可 → 留作后续 |
| [Termux](https://github.com/termux/termux-app) | 整个编辑器绕开 EditText，自绘字符网格 + 自管光标；`view/textselection/` 独立成模块 | 这是「IME 组合输入最难的一条路被走通的样子」。微简要真正的纸面排版（自定义行距/字距/手写感）只能自绘 View + `AndroidView` 嵌入 → **等于重写编辑器**，与 Compose 架构冲突，定位为架构参照 |
| [Now in Android](https://github.com/android/nowinandroid) | `:benchmarks` 是**独立的 android-test 模块**，与 App 构成 `baselineProfile` 闭环 | 冷启动优化的**正确形状**（不是把测量代码塞进主模块），但需要真机/模拟器跑，**微简现有 JVM 单测守不住** → 只作模板记下 |
| [Simplenote for Android](https://github.com/Automattic/simplenote-android) | `NoteListWidgetLight/Dark` 是**两套独立实现 + 两套独立 Configure 界面**——深色不是浅色加个 filter | 微简的「纸白底 + 藏青」应成对定义「浅色纸面 / 深色纸面」两套语义色。**GPL-2.0：只借鉴设计** |
| [fcitx5-android](https://github.com/fcitx5-android/fcitx5-android) | Fcitx5 输入引擎 + 各类中文方案移植 | 概念参考：「输入方案是数据、界面是渲染」→ 微简做拼音表时，表是数据资产，逻辑不写进 UI。引擎体积巨大，**不可引入** |

#### 这一轮对方案的实质影响

1. **新增 B21：繁简等价搜索** —— 对照表（OpenCC `TSCharacters.txt`，Apache-2.0，34KB / 3967 组）随包进 `assets/`，`util/HanEquiv` 做逐字等价匹配，`SearchQuery` 接入 → **搜「诗」能命中「詩」**；表未载入时自动退化为普通匹配（不崩、不影响既有行为）
   - 实现取舍：对照表**以 assets 文本随包发**而不是编译进代码 —— 数据可审计、可替换，且不增加方法数；`HanEquiv` 的表由外部注入（`load(content)`），于是匹配逻辑是纯 Kotlin、可 JVM 单测
   - 装载时机：`MemoApplication.onCreate` 里后台读 assets，**不阻塞首帧**
2. **顺带修掉一个真 bug**：搜索的大小写折叠原用默认 `lowercase()`，土耳其语环境下会把 `I` 折成 `ı` → 改为 `Locale.ROOT`
3. **新增 B22：编辑页内搜索跳转**（下一轮做）—— 借 Markor 的 `Match(start,end)` + 偏移平移，让「找到词」变成「跳到词」；**前置条件是先确认高亮 span 的字符基准与现有双渲染一致**
4. **拼音首字母搜索（B23）留到后续**：价值真实但覆盖面窄一档，且多音字误召回与数据资产许可需要先解决
5. **明确不做**：FTS5/FTS4 降级链（要真机验证）、Baseline Profile（现有单测守不住）、PDF 导出（要 WebView 渲染管线）、自绘编辑器（等于重写）

---

## 3. 产品定义

**微简是一个写作工具，不是内容杂志。**

- 打开就看到自己的笔记和输入框，不看插画
- 三秒内能开始写
- 笔记之间可以精确到"段"地互相引用
- 数据随时能整段带走

---

### 2.11 第十一轮补充：标签层级 / 双向链接 / 版本 diff / 沉浸式编辑（换方向）

> 2026-11-06 实查各仓库 README 与特性文档原文（GitHub API 限流处改用 `raw.githubusercontent.com`），未核实项逐条标注。

#### 链接与引用

| 项目 | 做法 | 对微简的取舍 |
|------|------|-------------|
| [Logseq](https://github.com/logseq/logseq) | 节点自带 **Linked References** 与 **Unlinked References** 两栏；标签用 `Extends` 属性指向多个父标签形成层级并继承属性；多选后浮出批量操作条 | 微简反向链接区（`PageEditor.kt` 的 backlinks）只取「已建立链接」的来源 → 补「**提到但没建立链接**」一栏（纯文本里出现标题但不在 `[[...]]` 内）。`Extends` 继承涉及数据模型，留到后续 |
| [思源笔记 SiYuan](https://github.com/siyuan-note/siyuan) | CLI 把能力拆成 `ref`（反链与提及）/ `history`（版本）/ `asset`（资源）/ `import`（多格式）四组 | 提示微简的「链接 / 版本 / 附件」三个入口应**并列**而不是散落各处 |
| [Dendron](https://github.com/dendronhq/dendron) ⚠️ README 写明「maintenance only, active development has ceased」 | schema 保证结构一致；**Refactor 用正则批量重命名/移动且不破坏链接**；Lookup 统一查找与创建 | 链接消歧：块引用选择器在标题同名/近名时列出候选让用户选。**Joplin 官方文档也承认按标题猜链接、同名笔记必失败** —— 这是行业通病，微简用块 id 已经比它强，但选择器仍要给候选 |
| [SilverBullet](https://github.com/silverbulletmd/silverbullet) | Page Picker = 统一的「查找 / 创建」入口；**列表页同时就是筛选器** | 微简的 `BlockLinkPickerDialog` 已是 Picker 形态；SLIQ 那部分要引脚本引擎，**不抄** |
| [Joplin](https://github.com/laurent22/joplin) | ENEX 导入可带走 notebooks / notes / tags / **resources（附件）** / 元数据；Markdown 目录导入保留目录结构；JEX 无损导出 | 微简目前只有备份/恢复，**没有跨应用导入向导**。最小可行：先做「Markdown 目录导入 → 按目录生成分类」，字段映射照 Joplin 文档「哪些会丢、哪些不丢」逐条列 |

#### 版本与沉浸式编辑

| 项目 | 做法 | 对微简的取舍 |
|------|------|-------------|
| [vscode-trilium-extension](https://github.com/NemesisRE/vscode-trilium-extension) | 版本历史弹窗可「只读打开」或「**与当前笔记 diff**」；冲突对话框 Compare 打开**并排 diff**（左 Theirs 只读 / 右 Ours 可编辑），另有 **Keep Ours / Use Theirs** | 微简的版本历史（`VersionHistoryDialog`）目前只列条目 + 整篇恢复，**缺 diff** → 这是最直接的补丁来源：新增 `util/TextDiff.kt`（行级 LCS）+ diff 视图 |
| [Zettlr](https://github.com/Zettlr/Zettlr) | 「一个功能一个窗口」：`win-tag-manager` / `win-assets` / `win-stats`（写作统计 + 图）/ `win-onboarding` / `win-error`；另有 `targets`（写作目标）、`long-running-tasks`（长任务指示） | Electron/Vue，**代码不可抄**，只抄信息架构：标签管理做成独立子页；「写作目标 / 打卡统计」的字数累计是纯函数可单测 |
| [MarkText](https://github.com/marktext/marktext) | Source Code / **Typewriter**（当前行居中）/ Focus 三种编辑模式；粘贴图片直接入稿 | 微简已有专注模式（收起 chrome）；**打字机模式**的可测内核是纯函数：光标偏移 + 行高 → 目标滚动偏移 |
| [Trilium Notes](https://github.com/TriliumNext/Trilium) | 属性分 **label（组织）** 与 **relation（关系）** 两类；克隆让一篇笔记出现在树中多处；导入对话框覆盖 Evernote/Markdown，入口还列 OneNote / Google Keep / Notion / Obsidian | 微简已有 typed property（文本/日期/单选）与分类（扁平无父级）两套入口 → Trilium 的 label/relation 二分能把二者**合并为一个「标签 + 属性」面板**，减少心智负担，**且不动 schema** |
| [TriliumDroid](https://github.com/FliegendeWurst/TriliumDroid) | Android 原生 Kotlin 客户端；属性 + 关系面板、图标选择对话框、jump-to-note 对话框、可折叠子树、自动版本历史；`app/test/screenshots` 有截图基线 | 与微简最贴近的「Android 原生 + 属性面板」参照。其截图基线提醒：**视觉回归需设备环境，不算普通 JVM 单测** |
| [Material for MkDocs](https://github.com/squidfunk/mkdocs-material) | 内置 tags 插件：标签按层级分隔符（默认 `/`）**自动成树**；`tags_allowed` 白名单；自动生成标签索引页 | 微简 tags 是逗号分隔字符串，用 `/` 作层级分隔符可**零 schema 改动**获得层级；风险是与用户已有含 `/` 的标签语义冲突，需先定兼容约定 |
| [Fossify Notes](https://github.com/FossifyOrg/Notes) | Android/Kotlin、不申请网络权限的纯本地记事本；编辑自动保存；桌面小组件；导入/导出 | 对照它的「从不丢内容」承诺，微简的自动保存链路还能再收紧一档（去抖/去重是纯函数可测） |

#### 这一轮对方案的实质影响

1. **新增 B24：版本历史 diff 视图**（下一轮首选）—— 数据层已齐（`NoteRevisionEntity` / `getNoteRevisions` / `restoreRevision`），缺的只是「看得见差异」。做法：`util/TextDiff.kt`（行级 LCS）+ 版本历史弹窗加并排 diff（左只读旧版 / 右现稿可回填）+ Keep Ours / Use Theirs。**0 依赖、3 个文件、不动 schema，diff 算法可用普通 JVM 单测完全守住**
2. **新增 B25：未链接提及 + 链接消歧** —— 反向链接区旁加「提到但未建立链接」一栏（纯函数：正文里出现标题但不在 `[[...]]` 内）；块引用选择器在同名标题时列候选。**0 依赖，匹配逻辑可单测**
3. **新增 B26：标签层级** —— 用 `/` 作层级分隔符（与 MkDocs Material 同构），`util/TagHierarchy.kt` 解析成树，标签分段改树形展示，重命名/删除升级为按层级节点批量操作。**0 schema 迁移、解析与合并语义可单测**；但**必须先定含 `/` 的旧标签怎么兼容**，否则用户数据的含义会漂移
4. **新增 B27：写作目标 / 打卡统计**（借鉴 Zettlr 的 `targets` / `stats`）—— 字数累计是纯函数，可单测；UI 放独立子页
5. **明确不做**：SLIQ 查询引擎（要脚本引擎）、桌面端、导入 OneNote/Notion/Anytype 全格式（成本远超收益）、Automerge 式属性继承（涉及数据模型，留到更后面）

---

### 2.12 第十二轮补充：列表排序 / 提醒调度 / 导出形状 / 输入辅助 / 语义色（换方向）

> 2026-11-06 实查各仓库 README 与源码原文（GitHub API 限流处改用 `raw.githubusercontent.com`），未核实项逐条标注。

#### 列表与排序

| 项目 | 做法 | 对微简的取舍 |
|------|------|-------------|
| [Now in Android](https://github.com/android/nowinandroid) | 列表数据全走 Room，但**排序/分组在 SQL 层**；测试不用 mock 库，Repository 提供 Test 实现跑真实代码路径 | 微简 `NoteDao` 里 10+ 条查询各自硬编码 `ORDER BY is_pinned DESC, created_at DESC`，与 `UserPreferences` 的 `note_sort_order` 键**完全脱节**（该键存在但零调用方）→ 改成**在内存里排序**（`util/NoteSorting.kt`），不动 DAO、不动 schema、零迁移，纯函数可单测 |
| [Android Platform Samples](https://github.com/android/platform-samples) | 按 API 主题拆目录。已核实三处：Sharesheet 定制（加/重排目标、排除候选、API 34+ 自定义 action）；AppWidget 提供 **Glance canonical layouts**（ImageTextList / CheckList…）与 Widget Pinning；`DragAndDropUsingCompose.kt` 演示 Compose 内拖拽排序，并指出 `RichContentReceiver` 统一拖拽/键盘/剪贴板三种来源 | 微简的 `NoteWidgetProvider` 是传统 RemoteViews、只有「新建速记」一个点击态 → 可升级成**列表型小组件**。但 Glance 是**新增依赖**，与「不为几行代码新增依赖」冲突 → **先只借布局形状，用现有 RemoteViews 手写**，不引 Glance |

#### 提醒与调度

| 项目 | 做法 | 对微简的取舍 |
|------|------|-------------|
| [Tasks.org](https://github.com/tasks/tasks) | 提醒独立成模块（`reminders/` `notifications/` `repeats/` `scheduling/`）。**Snooze 是一等公民**：从 Intent 取单个或**批量**任务 id，既能「直接带 snooze 时间跳过界面」，也能弹快捷时段选择 | 微简 `AlarmReceiver` 的通知**无任何 action 按钮** → 补「稍后 10 分钟 / 明天 9:00」两条 `NotificationCompat.Action`。关键：**时间计算别写进 Receiver**，抽成 `util/ReminderSchedule.kt` 纯函数，`ReminderManager` 只负责排期（它现用 `id.hashCode()` 作 requestCode，已支持多笔记批量） |
| [AnkiDroid](https://github.com/ankidroid/Anki-Android) | 间隔重复 + 每日复习流；README 明列 **Progress widget**（进度小组件）、从其它 App 通过 Intent 添加卡片 | 微简提醒缺「今日待回顾」这一层 → 可加一个**待回顾计数小组件**；`MainActivity` 已有 ACTION_SEND，可再暴露「把内容直接变成提醒」的 action |

#### 导出与可携带性

| 项目 | 做法 | 对微简的取舍 |
|------|------|-------------|
| [Joplin](https://github.com/laurent22/joplin) | 两种备份格式：**JEX**（tar 包，元数据无损）与 **raw**（每项一个文件、目录即层级，便于人直接翻看和 diff）；导入支持整个 Markdown 目录并保留层级 | 微简 `MarkdownExport` 只导出**单篇** → 可加「**导出为目录**」（每篇一个带 frontmatter 的 .md，复用现成的 `safeFileName()`），目录层级即笔记本层级，与「本地优先」定位一致。**注意**：单篇导出的文件名行为不能变，否则破坏用户已有的自动化脚本 |
| [todo.txt 规范](https://github.com/todotxt/todo.txt) | 「行即任务 + 行首字段可被 `sort` 直接排序」的约定，元数据固定在行首 | 微简导出到 frontmatter 的 `tags` 现在顺序依赖输入字符串 → 规范化为**去重 + 字典序**，导出结果在外部工具里稳定有序（一次 `sorted()` 的事） |

#### 输入辅助与视觉令牌

| 项目 | 做法 | 对微简的取舍 |
|------|------|-------------|
| [AnySoftKeyboard](https://github.com/AnySoftKeyboard/AnySoftKeyboard) | 第三方 IME：语音输入、手势输入、**Incognito Mode（不学习新词、不保留输入历史）**、Quick-Text 扩展 | ① **语音转文字**（不是录音）：系统 `RecognizerIntent` 零依赖，但要能降级（设备无语音服务时隐藏入口）；② **Incognito Mode 的产品形态**可移植为微简的「**不记录搜索历史**」开关（`SEARCH_HISTORY_KEY` 已存在），比「清空历史」按钮更彻底 |
| [FlorisBoard](https://github.com/florisboard/florisboard) | 现代 Android 键盘：集成剪贴板管理器/历史、扩展机制、emoji 建议；诚实标注**不含词建议/拼写检查** | 微简不该做键盘。剪贴板历史在隐私上极难做好（Android 10+ 起后台读剪贴板被限制）→ **不做**；只做「**粘贴为纯文本**」（HTML 去标签写成纯函数才可 JVM 测） |
| [ML Kit Digital Ink](https://github.com/googlesamples/mlkit/tree/master/android/digitalink) | 官方 quickstart：屏幕手写 → 识别成文本 | 微简手写画布只产笔迹、无识别层；接入后手写笔记可被全文检索。但**引入 Play 服务依赖 + 模型下载，与「本地优先 / 隐私」定位冲突** → **本轮不做** |
| [Material Design Icons](https://github.com/google/material-design-icons) | 官方区分两套：**Material Symbols**（现行，可变字体，Optical Size 20–48 / Weight 100–700 / Grade / Fill 四轴）与 **Material Icons**（经典集，**2022 年已停更**）；关键约束：**只有 20 与 24 px 做到像素网格对齐** | 微简 `IconMapper` 把 Lucide 语义映射到 `Icons.Outlined.*`（**已停更**的经典集）→ 不引字体（体积炸弹），而是把映射表改成「**语义 → 稳定图标槽位**」白名单，并统一 24dp 尺寸约束 |
| [Material Color Utilities](https://github.com/material-foundation/material-color-utilities) | 以 **HCT 色空间**为核心，把调色板 / 核心色板 / 配色方案 / 对比度 / 反感色修正 / 动态色拆成互相独立、各自带测试的组件；README 明确列出 Kotlin 有官方实现 | 微简 `Color.kt` 是**手工 50~900 阶**且主色是亮蓝/绿/紫 —— **与「纸白底 + 藏青」的产品定位已经不一致**（既有偏差，非本轮引入）→ 照它的「语义角色」思路重构令牌（surface / onSurface / primary / onPrimary / outline / error…），但**属破坏性改动**，须单独一轮做，并同时验算暗色下的藏青对比度 |

#### 这一轮对方案的实质影响

1. **新增 B28：笔记排序**（本轮已做）—— 把悬空的 `note_sort_order` 偏好真正接上：新增 `util/NoteSorting.kt`（纯函数：排序 + 按创建时间分组），列表顶栏加排序菜单（最近修改 / 最近创建 / 最早创建 / 标题正序 / 标题倒序）。**不动 DAO、不动 schema、零迁移，排序与偏好解析可用 JVM 单测守住**
2. **新增 B29：提醒的「稍后提醒」** —— 补两条通知 action（稍后 10 分钟 / 明天 9:00），时间计算抽成 `util/ReminderSchedule.kt` 纯函数；可顺带支持**批量 snooze**（现有 `PendingIntent` 已用 `id.hashCode()`，天然支持多笔记）
3. **新增 B30：目录化导出** —— 「导出为目录」：每篇一个带 frontmatter 的 .md，目录层级即笔记本层级；顺带把 frontmatter 的 `tags` 规范化为去重 + 字典序。**单篇导出的文件名行为保持不变**，不破坏用户已有脚本
4. **新增 B31：语义色令牌重构** —— 把 `Color.kt` 从手工色阶改为 M3 语义角色，让代码与「纸白 + 藏青」定位一致；**属破坏性改动，单独一轮做，且要验算暗色下的藏青对比度**
5. **新增 B32：粘贴为纯文本 + 语音转文字** —— 前者是纯函数（HTML 去标签，可单测）；后者用系统 `RecognizerIntent`，零依赖但需能降级
6. **修一个真 bug**：正文改动后**跨笔记本缓存不刷新**（`saveNoteContent` 漏了 `refreshAllNotesCache()`）→ 任何「基于其它笔记正文」的判定（如 B25 未链接提及）都会拿到旧内容。本轮在真机验证时才发现
7. **明确不做**：剪贴板历史（隐私上极难做好）、ML Kit 手写识别（与本地优先定位冲突）、Glance 小组件（新增依赖，只借布局形状）、拖拽排序（需新依赖，收益不如排序方式）

---

### 2.13 第十三轮补充：搜索质量 / 标签输入 / 导入迁移（换方向）

> 2026-11-07 实查各仓库 README 原文（`raw.githubusercontent.com` 抓取）。本轮调研子代理两次因网络中断，
> 下表只收录**已抓到原文核实**的项目；未核实的候选不列入。

#### 搜索质量（本轮最重要的结论）

| 项目 | 做法 | 对微简的取舍 |
|------|------|-------------|
| [MiniSearch](https://github.com/lucaong/minisearch) | 内存全文索引，**exact / prefix / fuzzy / field boosting** 四件套；`boost: { title: 2 }` 给标题加权；`prefix: true` 让「moto」命中「motorcycle」；`fuzzy: 0.2` 按**词长的 20%** 作为容错编辑距离；`autoSuggest` 做自动补全 | 微简现在的排序是自写启发式（标题完全相等 > 标题开头 > 标题包含 > 正文包含），本质就是**字段加权的雏形** → 可借鉴的是 **`prefix`（前缀匹配）与 `fuzzy`（按词长比例容错）**：中文搜「会议」应能命中「会议纪要」，搜错一个字也应能命中。两者都是**纯函数**（前缀匹配 + 编辑距离），可 JVM 单测 |
| [uFuzzy](https://github.com/leeoniya/uFuzzy) | 定位是「**更宽容的 String.includes()**」。两种模式：`MultiInsert`（needle 的字母按序出现即可，搜「cat」能命中「scratch」）与 `SingleError`（每词容忍**一个**错误：替换/转置/插入/删除，Damerau-Levenshtein=1）。**无需建索引**：启动 <1ms、零内存占用；排序「可推理」——优先完整词匹配与字符密度，不搞黑盒分数 | `SingleError` 正好对应中文痛点：**拼音输入法选错字很常见**，「会议纪要」搜不到「会意纪要」就等于搜不到。**零依赖**（纯编辑距离函数即可，无需引库）→ 微简可只给「标题」加容错，正文保持严格匹配，性能可控 |
| [Orama](https://github.com/oramasearch/orama) | 特性清单里有 **BM25**、**Typo Tolerance**、**Fields Boosting**、**Exact Match**、**Facets**、**Pinning Rules**、30+ 语言的分词与词干还原 | 微简的排序可以升级为 **BM25**（词频-逆文档频率）而非自写启发式；但本地小语料上 IDF 意义有限，**优先级低于「能搜到」**（prefix/fuzzy）→ 先做「能搜到」，再谈「排得准」 |
| [match-sorter](https://github.com/kentcdodds/match-sorter) | 极小的模糊排序库，7.3KB | 与 uFuzzy 同类，参照即可 |

#### 导入与迁移

| 项目 | 做法 | 对微简的取舍 |
|------|------|-------------|
| [Obsidian Importer](https://github.com/obsidianmd/obsidian-importer) | 从 Evernote / Apple Notes / Google Keep / Bear / Craft 等导入，转成带 frontmatter 的 Markdown | 微简目前只有备份/恢复，**没有跨应用导入**。本轮先做了「目录化导出」（B30），正是导入的另一半 |
| [PouchDB](https://github.com/pouchdb/pouchdb) | 同步层与存储层分离：本地库 + 复制协议 + 冲突保留 | 与第 9 轮否掉的 CRDT 是同一类问题，**不重复** |

#### 其余方向

| 项目 | 做法 | 对微简的取舍 |
|------|------|-------------|
| [SilverBullet](https://github.com/silverbulletmd/silverbullet) | wiki 式双向链接 + **Page Picker**（统一的查找/创建入口）+ Objects and Queries | Page Picker 微简已有（块引用选择器）；SLIQ 要脚本引擎，**不抄** |
| [Tasks.org](https://github.com/tasks/tasks) | Kotlin + Compose Multiplatform；提醒独立成模块 | 第 12 轮已用于 snooze 借鉴 |
| [Simplenote](https://github.com/simplenote/simplenote) | 标签 + 笔记的经典模型，属性面板与编辑器的极简分层 | 标签层级已在 B26 里规划 |

#### 这一轮对方案的实质影响

1. **新增 B33：搜索容错**（下一轮首选）—— 标题加**前缀匹配**（搜「会议」命中「会议纪要」）+ **单字容错**（Damerau-Levenshtein=1，对付拼音选错字）。**纯函数、零依赖、可单测**，且直接解决「明明记得却搜不到」
2. **搜索排序升级（BM25 / 字段加权）往后放** —— 本地小语料上 IDF 意义有限，「能搜到」比「排得准」优先级高
3. **B26 标签层级与 B33 搜索容错有共同前提**：都需要一个稳定的**中文分词/切字**策略（微简现按字匹配，恰好适合中文）
4. **明确不做**：引入任何 JS 搜索库到 Android（体积与运行时都不划算，机制直接用 Kotlin 纯函数重写即可）；BM25 索引层（要建索引、要持久化，对本地小语料收益低）

### 2.14 第十三轮补充（子代理两次网络中断，以下为自行补核实的部分）

> 子代理连续两次因 `net::ERR_CONNECTION_CLOSED` 失败；下表只收录**已抓到 README 原文**的项目。

| 项目 | 做法 | 对微简的取舍 |
|------|------|-------------|
| [Markor](https://github.com/gsantner/markor) | 纯文件编辑器（Apache-2.0）。README 核实到的机制：**Notebook 就是一个根文件夹**（文件即真相源）；**QuickNote 与 To-Do 都是单个文件**、位置可自选；**`markor://` 深链**（外部应用可直接打开文件或执行动作）+ **完整快捷键系统**（v2026.10 新增，且有「快捷键设置界面」）；**文件名默认自然排序**；**AES256 加密但只加密文本**（图片附件不加密）；完全离线、不申请多余权限 | ① **QuickNote 是单个文件**这个形态很值得抄：微简的「快速记录」现在进的是**数据库**，若改成「进一个固定的 Markdown 文件」，就同时获得「可被任何编辑器打开」「可被 grep」「可被 Syncthing 同步」三个好处 —— 与 B30 目录化导出是同一件事的两面；② **深链 `weijian://` + 快捷键设置界面**比 B17 更进一步（B17 只做了映射表，还没做设置界面）；③ 自然排序（`file10` 排在 `file9` 后面）比字典序更符合直觉，笔记排序可加一档 |
| [MiniSearch](https://github.com/lucaong/minisearch) | 见 `2.13 | — |
| [uFuzzy](https://github.com/leeoniya/uFuzzy) | 见 `2.13 | — |

#### 这一轮对方案的实质影响

1. **新增 B34：快速记录落到「一个固定文件」**（下一轮候选）—— 把「快速记录」从数据库改为写入一个固定 Markdown 文件（默认在导出目录里），这样它天然可被 grep / 可被任何编辑器打开 / 随目录一起同步。**这是 B30 目录化导出的镜像**：导出时把这一篇也写出去
2. **新增 B35：深链 `weijian://`** —— 让外部应用（分享目标、快捷方式、书签）能直接打开某篇笔记或执行某个命令（新建笔记 / 搜索）。微简目前只注册了 `ACTION_SEND`
3. **B17 的后续：快捷键设置界面** —— 映射表已经建好（`util/ShortcutMap`），下一步是让用户能改键并在命令面板里看到当前绑定
4. **自然排序**可作为笔记排序的一个选项（`file10` 排在 `file9` 后）
5. **明确不做**：AES 加密正文 —— 微简的隐私模型是「私密笔记 + 应用级密码闸门」，逐篇加密会让备份/导出/分享三条链路都复杂化

### 2.15 第十四轮补充：标签管理 / 收藏一等公民 / 两级返回 / 备份与密码闸门（换方向）

> 本轮用户诉求：侧边栏标签删除、收藏可用、私密可用、模板精简、返回先回首页、备份与隐私密码可用。
> 下面 8 个项目**逐个用源码核实**（不是 README 转述），另有两个被源码否掉的伪命题。

| 项目 | 做法（源码级） | 对微简的取舍 |
|------|----------------|-------------|
| [markleaf-android](https://github.com/jeiel85/markleaf-android) | `TagDao.observeTagsWithCounts()` 一条 SQL 同时出「标签 + 笔记数」；`getTagUseCount()` 是**删除前的引用计数**；`TagParser` 是纯函数；`BiometricLockGate` 是 fail-open 的生物识别闸门 | ① 删除标签前先算**引用面**（几篇笔记在用），确认框里说清代价，而不是只说「从所有笔记移除」；② 标签计数一条 SQL 出，别在内存里 groupBy |
| [nextcloud/notes-android](https://github.com/nextcloud/notes-android) | `favorite = 1` 是**一等布尔列**，列表 `ORDER BY favorite DESC` 让收藏自动置顶；导航分类 `ENavigationCategoryType { RECENT, FAVORITES, UNCATEGORIZED, DEFAULT_CATEGORY }` —— 收藏与标签是**同一级**的入口 | 收藏应是与标签并列的一级筛选项，而不是只在编辑器里藏一个星标 |
| [pjeby/tag-wrangler](https://github.com/pjeby/tag-wrangler) | 标签重命名 / 合并三段式：先显示**影响面** → 会合并时二次确认 → 进度可中止；重命名父标签级联子标签 | 本轮只做删除，但**确认框必须带影响面**；重命名/合并留下一轮，三段式可直接抄 |
| [siyuan-note/siyuan](https://github.com/siyuan-note/siyuan) | `Bookmark { Name, Blocks, Type, Depth, Count }` 把收藏做成**命名分组**而非一个布尔；`countTag` 统计标签笔记数；`RemoveTag` 先软删引用再删标签行（`beforeCommit` 事务钩子）；`holdEncryptedExportRequest` 是**导出闸门** | ① 删除标签必须「先删引用、再删标签行」，否则留下孤儿标签；② 导出闸门：备份文件要出沙箱，必须带加密闸门（**本轮已落地**：没隐私密码不许导出） |
| [android/nowinandroid](https://github.com/android/nowinandroid) | `goBack()` 三分支：**子栈 → 顶层栈 → 退出**；`isAtTopLevel` 判定 | 微简本轮把返回键统一成「二级页先回首页、首页再退出」，正是这条三分支的精简版 |
| [androidx/androidx](https://github.com/androidx/androidx) | `PredictiveBackHandler(enabled, onBack: Flow<BackEventCompat>)` 是真实 API；manifest 加 `android:enableOnBackInvokedCallback="true"` 即生效 | 预测性返回（返回动画跟手）可后续一轮接；**必须**先开 manifest 开关，否则系统返回手势不回调到 Compose |
| [seedvault-app/seedvault](https://github.com/seedvault-app/seedvault) | 备份 = snapshot + run；chunk 哈希/MAC → 压缩 → 认证加密；**恢复前检查 chunk 完整性** | 备份文件应带完整性校验（SHA-256 清单），恢复前先验；本轮先落地「加密闸门 + 恢复前自动安全备份」，校验留后续一轮 |
| [SilentVoid13/Templater](https://github.com/SilentVoid13/Templater) | `{{...}}` 变量占位符 + JS 求值 | 微简只取最小子集 `{{title}}/{{date}}/{{time}}/{{cursor}}`，**不引入 JS 引擎** |

**被源码否掉的两个伪命题**：

- [Joplin](https://github.com/laurent22/joplin) —— 源码里**没有收藏字段**（只有 notebook + tag，标签用软删除）。「Joplin 的收藏」是二手文章杜撰的伪命题，不能当依据。
- [Beaver-pocket](https://github.com/Beaver-Notes/Beaver-pocket) —— Capacitor Web 栈（笔记本体是 Web 应用），对 Compose 界面没有可借鉴的实现。

#### 这一轮对方案的实质影响

1. **B37：标签删除带影响面** —— 删除前算引用计数，确认框写清「会从 N 篇笔记移除」；删除顺序沿用思源的「先删引用、再删标签行」。
2. **B38：备份与隐私密码成为一等入口** —— 备份从「只写」变成「看得见、能恢复、能删除、能导出、能导入」。微简原本 `listLocalBackups` / `restoreLocalBackup` / `deleteLocalBackup` / `previewLocalBackup` / `createBackup` **全是零调用方的死代码** —— 功能写了，用户根本点不到；关隐私锁也不校验密码（任何人进设置就能关掉）。
3. **B39：返回键两级** —— 二级页返回先回首页，首页再按才触发退出确认；栈里只剩当前页且非首页时，系统返回导向首页而不是退出应用。
4. **收藏定位确认** —— 源码核实 `toggleFavorite` 有真实调用方、编辑器 ⋯ 菜单有入口、列表有星标，链路是通的；本轮把它提到与标签同级的一级入口（B40 候选）。
5. **模板只精简不重写** —— 22 个模板砍到 14 个高频场景并加搜索框；`{{变量}}` 取 Templater 的最小子集。
6. **明确不做**：备份文件的 SHA-256 校验清单（先做加密闸门，校验留一轮）；JS 模板引擎；收藏的命名分组结构（先做一级入口）。

---

## 4. 信息架构与导航

### 4.1 手机竖屏（单栏 + 抽屉）

```
┌──────────────────────────────┐
│ [☰]  我的笔记            [🔍] │  顶栏：抽屉=笔记本树 / 标题 / 搜索
├──────────────────────────────┤
│ ┌──────────────────────────┐ │
│ │ 记点什么…            [↑] │ │  快速记录（sticky，输完即存）
│ └──────────────────────────┘ │
│  全部 · 今天 · 本周 · 收藏     │  筛选 chips（可横向滚）
├──────────────────────────────┤
│  笔记列表（紧凑行）            │
│   标题                       │
│   摘要（一行）                 │
│   09:42 · 工作                │
├──────────────────────────────┤
│   笔记      ( ➕ )      搜索   │  底部 3 格，中间是 FAB
└──────────────────────────────┘
```

**抽屉（左滑 / 点 ☰）**：笔记本树
```
全部笔记
├ 工作
│  ├ 整理调研笔记
│  └ 给团队的周报
├ 生活
└ 读书
```

**点笔记** → 全屏编辑器。编辑器内：
- 顶栏：`←` +（抽屉 ☰）+（目录）+（专注）+（⋯）
- 状态栏（底部）：`142 字 · 行 12` + `目录` + `专注`
- 工具栏：常驻 `B I U 🔗` + `格式 ▾`

### 4.2 平板横屏（三栏）

```
┌──────────┬──────────────┬───────────────────────────────┐
│ 空间      │ 列表          │ 编辑器                          │
│ 168dp    │ 340dp        │ flex                            │
│          │              │  ┌──────────────┐              │
│ 全部      │ 整理调研笔记   │  │ 目录（展开时   │              │
│ 工作 ▸   │ 昨天写了一半…  │  │ 200dp 第四栏） │              │
│ 生活     │ 09:42 · 工作   │  │ 一、为什么     │              │
│ 读书     │ ...          │  │ 二、怎么定     │              │
└──────────┴──────────────┴───────────────────────────────┘
```

- 第 1 栏：空间（笔记本树）
- 第 2 栏：当前空间的笔记列表
- 第 3 栏：编辑器
- 第 4 栏：目录，**可折叠**，默认收起（点目录按钮展开为覆盖层，平板宽度 ≥ 840dp 时作为常驻第四栏）

宽度断点用 `WindowSizeClass` 或直接 `LocalConfiguration.current.screenWidthDp`：`>= 840dp` 三栏，`600–840dp` 两栏（列表 + 编辑器），`< 600dp` 单栏。

### 4.3 导航路由调整

现有 `Screen.NotebookView` 单路由承载 3 个 Tab + 编辑器，改造为（**`Screen.NotebookView` 随之删除**）：

```kotlin
object Workbench : Screen("workbench?space={spaceId}&filter={filter}")   // 列表（手机主屏 / 平板中栏）
object Editor : Screen("editor/{noteId}")                               // 全屏编辑器
object Graph : Screen("graph")                                          // 关系图
```

- 手机：Workbench → Editor（全屏 push）
- 平板：Workbench 常驻，Editor 在第 3 栏内联显示（用同一路由 + 宽度判断切换布局）
- `initialCreateType`（手写 / 语音新建）与 `initialNoteId`（小组件/通知跳转）两个入口参数迁到 `Editor` 路由上，行为不变

---

## 5. 界面设计

### 5.1 视觉系统（Workbench 令牌）

保留纸白品牌，但把装饰性令牌全删：

| 令牌 | 值 | 用途 |
|------|-----|------|
| `Background` | `#FBFAF8` | 页面底 |
| `Surface` | `#FFFFFF` | 卡片 / 栏 |
| `SurfaceAlt` | `#F2F0EC` | 输入框 / 芯片底 |
| `Outline` | `#E4E0D8` | 分隔线 |
| `PrimaryText` | `#1F1E1C` | 正文（≈15:1） |
| `SecondaryText` | `#5C5952` | 次要（≈7:1） |
| `TertiaryText` | `#8A867E` | 元信息（≈4.6:1） |
| `Accent` | `#2F4A6D` | 唯一强调色：选中 / 主操作 / 链接 |
| `Highlight` | `#F5E6C8` | 搜索命中高亮底 |

**删除**：`Ochre` / `Mustard` / `CardSage` / `CardWarmGray` 这四个无语义色（纸白版已降级了两个），以及全部 `Magazine*` 命名。类型圆点改成 **左侧 3dp 色条**，色值取自 `Accent` 的透明度变体（不再引入新色相）。

> 四个旧色目前还有 17 处引用，分布在 `SearchScreen`(7) / `TodayFlowScreen`(8) / `AllNotesScreen`(2) / `PageEditor`(1) / `PrivateNotesScreen`(1) / `PrivacyPasswordScreen`(1)。替换为 `SurfaceAlt` / `Highlight` / `Accent.copy(alpha=…)` 后再删令牌定义——属机械替换，随 B1 批次一起做，不单独排期。

### 5.2 字阶（调整）

| 角色 | 规格 | 变化 |
|------|------|------|
| 笔记标题（编辑器） | Serif 22sp / 700 | 26→22，从 Display 降级 |
| 列表标题 | Sans 15sp / 600 | **去掉衬线**，列表要扫读效率 |
| 正文 | Sans 15sp / 行高 23 | 不变 |
| 元信息 | Sans 12sp | 不变 |
| 分组标题 | Sans 13sp / 600 / 字距 +1 | 不变 |

衬线**只保留在编辑器标题**一处——这是"微简"唯一的品牌痕迹。

### 5.3 编辑器重做

`PageEditor.kt`（1892 行）拆成 6 个文件：

| 新文件 | 内容 |
|--------|------|
| `PageEditor.kt` | 壳：状态协调、布局、存档逻辑 |
| `EditorTopBar.kt` | 返回 / 抽屉 / 目录 / 专注 / ⋯ |
| `EditorStatusBar.kt` | 字数 · 行号 · 目录 · 专注 |
| `EditorToolbar.kt` | 常驻 `B I U 🔗` + `格式 ▾` |
| `EditorFormatSheet.kt` | 格式抽屉：标题 1-3 / 有序 / 无序 / 待办 / 引用 / 代码 / 分割线 / 表格 |
| `BlockLinkPicker.kt` | `[[` 选择器：选笔记 → 选块 |
| `MarkdownRenderer.kt` | 预览渲染（从 `MarkdownContent` 抽出） |

**专注模式**：隐藏顶栏、状态栏、工具栏，只留正文 + 一个半透明退出按钮。再次点击退出。状态存 `rememberSaveable`，旋转/切后台不丢。

**格式抽屉**取代现在的浮层：点「格式 ▾」从底部升起一页九宫格，选项按 `EditorAction` 现有能力扩展（标题 1-3 / 有序列表 / 无序列表 / 待办 / 引用 / 代码块 / 分割线 / 表格 / 高亮）。

---

## 6. 数据模型重构（Room v93 → v94）

### 6.1 块（block）模型

一篇笔记按**行**切分成块。块 ID 存在独立表，正文不含 ID 标记——这样：
- 导出的 `.md` 干净无噪声
- 用户手删标记不会损坏引用
- 块 ID 可在正文重排后保持稳定（靠内容哈希对齐）

```kotlin
@Entity(
    tableName = "blocks",
    foreignKeys = [ForeignKey(
        entity = NoteEntity::class,
        parentColumns = ["id"],
        childColumns = ["note_id"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [
        Index(value = ["note_id"], name = "idx_blocks_note"),
        Index(value = ["note_id", "content_hash"], name = "idx_blocks_hash")
    ]
)
data class BlockEntity(
    @PrimaryKey val id: String,                 // "blk_" + 12 位
    @ColumnInfo(name = "note_id") val noteId: String,
    @ColumnInfo(name = "line_index") val lineIndex: Int,
    @ColumnInfo(name = "text") val text: String,
    @ColumnInfo(name = "content_hash") val contentHash: String
)
```

块引用：

```kotlin
@Entity(
    tableName = "block_links",
    indices = [
        Index(value = ["source_note_id"], name = "idx_block_links_source"),
        Index(value = ["target_note_id"], name = "idx_block_links_target_note"),
        Index(value = ["target_block_id"], name = "idx_block_links_target_block")
    ]
)
data class BlockLinkEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "source_note_id") val sourceNoteId: String,
    @ColumnInfo(name = "source_block_id") val sourceBlockId: String?,
    @ColumnInfo(name = "target_note_id") val targetNoteId: String?,
    @ColumnInfo(name = "target_block_id") val targetBlockId: String?,
    @ColumnInfo(name = "target_title") val targetTitle: String,
    @ColumnInfo(name = "created_at") val createdAt: Long
)
```

### 6.2 块 ID 对齐算法（核心难点）

保存笔记时重新切块，并尽量复用旧 ID：

```
输入：noteId, 新正文 lines[]
1. oldBlocks = 该笔记的旧块（按 line_index 排）
2. 对每行 i：
     hash = sha1(lines[i]).hex().take(12)      // 只对该行文本取哈希，块在笔记内唯一即可
     候选 = oldBlocks 中 hash 相同、且尚未被本轮占用的块
           （多个候选时取 line_index 最接近 i 的）
     命中 → 复用该块 id，更新 line_index
     未命中 → 生成新 id
3. 本轮未被复用的旧块 → 删除（其引用降级为 note 级引用）
```

哈希只用于**同一篇笔记内**的匹配，所以不需要跨笔记去重。

**边界**：同一段文字在文中出现两次时，按顺序配对（先到先得），保证结果确定。块 ID 生成用 `blk_` + 12 位随机十六进制，冲突概率可忽略但仍需在写入前检查唯一性。

**必须配测试**（ponytail：非平凡逻辑无测试等于没写）：
- 纯新增行 → 旧块 ID 全部保留
- 中间插入一行 → 后续块 ID 仍对应原内容
- 删除一行 → 被删块的 ID 消失，其余保留
- 重复文本 → 配对确定且不串位
- 空笔记 / 全空行

### 6.3 块引用语法

```
[[目标标题]]                整篇链接（现状保留）
[[目标标题|显示文本]]        别名（现状保留）
[[目标标题#小节名]]          跳到目标笔记里的同名标题行（现状占位，本轮真正实现）
[[目标标题#^blk_xxxx]]      块级引用（新增）
```

判定规则：`#` 后内容以 `^` 开头 → 块引用；否则 → 小节跳转。

现有 `NoteLinkParser.LINK_REGEX` 已经会把 `#` 后面整段丢掉，需要扩展成能同时取到 title 与 anchor：

```kotlin
data class ParsedLink(
    val raw: String,
    val title: String,
    val anchor: String?,      // null / "小节名" / "^blk_xxxx"
    val display: String?
)
fun parse(content: String): List<ParsedLink>
fun extractTargets(content: String): List<String>   // 保留旧签名，内部改用 parse
```

编辑器里的 `[[` 选择器：先列笔记（标题 + 时间），选中后列该笔记的块（前 40 字预览），回车插入 `[[标题#^blk_xxx]]`。

### 6.4 关系图（B6 已落地，按实现回填）

**数据来源**：`GraphRepository.buildGraph(userId)`，一张图 = 一次快照。

- **节点**：每篇笔记一个节点（大）；**只给被引用过的块**建节点（小）——块总数远大于笔记，全建会把图糊成一团
- **边**：笔记→笔记（整篇引用）、笔记→块（块级引用），**复用 `note_links` 表**，不另建 `block_links`
- 块的父笔记已删除时该块节点不入图

**布局**（`util/GraphLayout.kt`，纯函数，自写，不引第三方依赖）：

```
1. 初值：笔记按圆周均分，块散落在中心附近
2. 迭代 150 步：
     斥力：任意两节点互推，力 ∝ k²/d（k = 理想间距 = √(画布面积/节点数)）
     引力：有边的节点互拉，力 ∝ d²/k
     向心力：整体拉回中心（系数 0.02）
   每步位移受温度上限约束，温度按 0.94 衰减
3. 结束后归一化到画布内（留 8% 边距）
```

**关键决定：预计算 + 缓存，绘制阶段零计算。**

- 依据：Black Myth 官方关系图把布局算在构建期；`obsidian-3d-graph`（Rust + WASM）把物理引擎放进 Web Worker，且专门修过"加节点时布局抖动"——**布局要稳定且不要占用 UI 线程**
- 实现：`LaunchedEffect` 里 `withContext(Dispatchers.Default)` 算一次，结果存进 state；`Canvas` 只画不算
- 绘制阶段手性：缩放/平移只改两个标量，画布重绘是纯 `drawLine/drawCircle`

**交互**：

- 单指拖动平移、双指缩放（0.4×–4×）
- 单击节点 → 底部弹出该节点的连线列表（28dp 命中半径，点空白不误选）
- 点列表项 → 打开目标笔记（块节点打开其所属笔记）
- 画布区避开系统导航栏（`navigationBarsPadding`），否则最下面的节点会被导航条压住
- 入口：**空间抽屉**末项「关系图」（`12 决策 3）

**竖屏布局的两个坑（真机发现，已修）**

1. **k 不能按纯面积算**：1080×2280 画布放 3 个节点时 `√(面积/n) ≈ 906`，比画布半宽还大，斥力/引力失衡，布局退化成一条线。改为 `k = √(面积/n)` 但**压在短边 1/2.5 以内**。
2. **归一化后必须居中**：只做「缩放 + 左上角对齐」会让点云贴着画布左边，看着像渲染坏了。改为绕点云中心缩放后**居中**；初值圆周再整体转 0.35 弧度，避免收敛成一条正直线。

两条都有单测守着（`GraphLayoutTest`：质心必须在画布正中 / 竖屏链不贴边）。

**尚未做**（B7+）：节点数 > 500 时的聚焦降级、双击定位到块、布局增量稳定性（加节点后不重排）。

### 6.5 迁移链 v93 → v94

```kotlin
val MIGRATION_93_94 = object : Migration(93, 94) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("""CREATE TABLE IF NOT EXISTS blocks (
            id TEXT NOT NULL PRIMARY KEY,
            note_id TEXT NOT NULL,
            line_index INTEGER NOT NULL,
            text TEXT NOT NULL,
            content_hash TEXT NOT NULL
        )""")
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_blocks_note ON blocks(note_id)")
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_blocks_hash ON blocks(note_id, content_hash)")
        db.execSQL("""CREATE TABLE IF NOT EXISTS block_links (...)""")
        // ...索引
    }
}
```

**关键决策：迁移只建表，不做数据回填。**

理由：回填要把每篇笔记按行切分并插入，几万块的插入在 Room 迁移事务里会拖慢启动（Room 的 `onUpgrade` 在打开库的调用线程执行）。

改为：
- 迁移只建表建索引（毫秒级）
- 回填放到 `RoomDatabase.Callback.onOpen` 触发的后台任务（`WorkManager` 一次性任务），**幂等**：按 `content_hash` 跳过已处理的内容，重复运行不产生重复块
- 回填完成后写一个 `UserPreferences` 标记 `blocks_backfilled_v1 = true`
- 回填期间块引用功能降级（`[[标题#^blk]]` 暂不可选块），但不影响其它功能

**降级保护**：v94 → v93 需要写一个降级迁移（删两张表）而不是落到 `fallbackToDestructiveMigrationOnDowngrade`——但删表会丢块引用，这是可接受的降级（用户主动降级）。

### 6.6 备份格式

`BackupData` 从 v12 → v13：新增 `blocks` 与 `blockLinks` 两个数组。恢复时先恢复 notes，再恢复 blocks（外键依赖顺序）。

---

## 7. 功能清单

### P0 — 骨架重做（不碰数据模型）

| # | 功能 | 改动文件 | 验收 |
|---|------|---------|------|
| T1 | **删净杂志元素** | 删 `MagazineArt.kt`；`TodayFlowScreen.kt` 重写为 `WorkbenchScreen.kt` | 全项目 `Magazine` 关键字 0 命中；首页无插画、无英文大标题 |
| T2 | **首页=列表+快速记录** | 新 `WorkbenchScreen.kt` | 首屏可见 ≥3 条笔记标题；快速记录输完即存并出现在列表顶 |
| T3 | **底部 3 格（笔记/➕/搜索）** | `AppTabs.kt` 重写、`AppNavigation.kt` 拆路由 | 底栏中间是 FAB；点 FAB 新建笔记 |
| T4 | **笔记本树抽屉** | 新 `SpaceDrawer.kt` | 手机左滑出树，选中即过滤列表；平板为常驻第 1 栏 |
| T5 | **平板三栏** | 新 `WorkbenchLayout.kt` | ≥840dp 三栏并排；600–840dp 两栏 |
| T6 | **编辑器 chrome 重做** | 拆 7 个文件（见 5.3） | 顶栏/状态栏/工具栏三段清晰；无浮层压键盘 |
| T7 | **专注模式** | `PageEditor.kt` | 一键隐藏全部 chrome，只留正文 |
| T8 | **目录抽屉常驻** | 复用已有 `NoteOutline` + `TextLayoutResult` 定位 | 手机为右侧覆盖抽屉，平板可作第四栏 |
| T9 | **模板全量三语化** | `NoteTemplates.kt` + `strings.xml`×3 | name / desc / category / **content 骨架** 四项全做（约 340 条三语字符串）。只做名称会造成「英文名 + 中文正文骨架」的新不一致，比现状更糟 → **推迟到 B7** |
| T10 | **列表行重做** | `AllNotesScreen.kt` | 左侧 3dp 色条替代圆点；去衬线；元信息合并为一行 |
| T11 | **删 `Today` Tab** | `AppTabs.kt`、`NotebookView.kt` | "今天"降级为筛选 chip + 每日笔记入口 |

### P1 — 数据模型重构

| # | 功能 | 改动文件 | 验收 |
|---|------|---------|------|
| T12 | **blocks 表 + 切块算法** | 新 `BlockEntity` / `BlockDao` / `BlockIndexer` | 6 条对齐测试全绿（见 6.2） |
| T13 | **v93→v94 迁移 + 幂等回填** | `AppDatabase.kt`、`BackupWorker` | 老库升级后块数 = 笔记总行数；重复回填不产生重复 |
| T14 | **块引用语法 + 解析** | `NoteLinkParser.kt` 扩展 | `[[标题#^blk_x]]` 正确解析；与 `[[标题#小节]]` 不冲突 |
| T15 | **`[[` 选择器支持选块** | 新 `BlockLinkPicker.kt` | 可搜到块并插入 `[[标题#^blk_x]]` |
| T16 | **块引用存储与反链** | `BlockLinkRepository`、`BlockLinkDao` | 笔记底部"引用了本篇的块"列出源笔记与块预览 |
| T17 | **关系图** | 新 `GraphScreen.kt` + `GraphLayout.kt` | 200 节点渲染流畅；>500 节点自动聚焦 |
| T18 | **属性面板** | 新 `EditorProperties.kt` | 标题下可折叠：标签 / 提醒 / 私密 / 收藏 / 笔记本 |
| T19 | **每日笔记** | `WorkbenchViewModel` | "今天"chip 旁一键新建当天的笔记（幂等，同日不重复） |
| T20 | **备份格式 v13** | `BackupData.kt`、`BackupRepository.kt` | 备份含 blocks/blockLinks；恢复后块引用仍可用 |

### P2 — 后续

块级嵌入 `![[标题#^blk]]`、块级反链聚合、关系图导出、笔记排序自定义、平板目录常驻第四栏、MCP server。

---

## 8. 实施批次

每个批次 = 一次完整 build + 单测 + 模拟器实机截图 + 独立可回滚。**每个批次单独走一轮 writing-plans → 实施**，不合并成一个大计划。

| 批次 | 内容 | 依赖 | 风险 |
|------|------|------|------|
| **B1 骨架** ✅ 已完成（2.0.554） | T1–T3、T10、T11（删杂志元素 + 新导航 + 列表重做 + 快速记录 + 旧色令牌清理） | — | 低 || **B2 布局** ✅ 已完成（2.0.555） | 空间抽屉 + 平板三栏 + **撤掉底部导航栏**（MD3 红线：NavigationBar 至少 3 项）+ 列表页重复 chips 下线 | B1 | 中（布局状态） |
| **B3 编辑器** ✅ 已完成（2.0.555） | 顶栏 / 状态栏页脚 / 上下文工具栏三段式 + 格式抽屉 + 专注模式 + 大纲抽屉（文件拆分留到后续纯搬运轮） | B1 | 中（1892 行拆分） |
| **B4 地基** ✅ 已完成（2.0.556） | T12 blocks 表 + 切块与 ID 对齐算法（9 例测试）+ T13 迁移（Room v94）；**回填改为保存时按需进行**，不在迁移事务里切全文 | — | 中（迁移链） |
| **B5 块引用** ✅ 已完成（2.0.556） | T14 语法（`[[标题#^blk_x]]`）+ T15 `[[` 触发选择器 + T16 存储与反查 + T20 备份格式 v13；**块 ID 存库不进正文**（正文保持干净可导出） | B4 | 中 |
| **B6 关系图** | T17 | B5 | 中（性能） |
| **B7 增强** | T18、T19（属性面板 + 每日笔记） | B1 | 低 |

**为什么 UI 先行、迁移殿后**：

1. **B1–B3 直接回应"界面不喜欢"**，且完全不碰数据层，可随时回退（每批次一个 zip 快照）。
2. **迁移是唯一不可逆的动作**。晚做的好处是：UI 彻底稳定后再动，届时没有并行的 UI 变更在同时进行，故障归因干净。
3. **迁移风险靠测试而非顺序来控**。验收标准里已强制"老库升级测试：把 v93 库文件喂给新包，确认数据无损"，这条独立成立，不依赖批次顺序。
4. B4 与 B1–B3 无依赖关系，可并行推进；B5 必须等 B4（块引用依赖块表）。

---

## 9. 验收命令与标准

```powershell
# 临时 aliyun 镜像 init 脚本（用完即删）
.\gradlew.bat -I D:\bianchen\xiangmu\_tmp_mirror.init.gradle --no-daemon --max-workers=2 `
  "-Dorg.gradle.internal.http.socketTimeout=180000" assembleDebug testDebugUnitTest assembleRelease
```

**每批次必须满足**：
1. `BUILD SUCCESSFUL`，单测 0 失败（当前基线 71 例）
2. Room schema JSON 提交（`app/schemas/…/94.json` 等）
3. 模拟器实机截图 ≥3 张（列表 / 编辑器 / 新功能）
4. 老库升级测试：把 v93 库文件喂给新包，确认数据无损
5. `git status` 不新增提交（沿用现有约定：**只改工作区，不提交**）

---

### 9.2 实施后的方案偏差（B4–B5 落地后回填）

| 原方案 | 实际落地 | 原因 |
|---|---|---|
| 迁移后跑一次全量回填，把所有笔记切成块 | **不做全量回填**，改为保存笔记时按需重建（`BlockRepository.rebuildBlocks`） | 迁移事务里逐行切几万条正文会拖慢启动；保存时重建同样能得到正确的块，还省掉一个后台任务与幂等标记 |
| `note_links` 与 `block_links` 两张表 | **复用 `note_links`**，加一列 `target_block_id` | 块引用本来就是链接的一种，独立表会重复一半逻辑 |
| 块 id 写在正文里（Logseq 风格） | **块 id 存在库里**，正文干净 | Logseq 的 `id::` 行会污染纯文本文件，AI 和其它 Markdown 工具读不了；Obsidian 只在被引用时才写 ID，微简直接不写进正文 |
| 块级引用只做解析 | 追加 **`[[` 触发选择器**（先选笔记再选段落） | 没有入口的块引用等于半成品；`[[` 是 Logseq / Obsidian 的既有肌肉记忆 |

### 9.3 实施后的方案偏差（B6 落地 + 不合理项修复后回填）

| 原方案 / 原状态 | 实际落地 | 原因 |
|-----------------|-----------|------|
| 关系图边表用 `block_links` | 复用 `note_links` 的 `target_block_id` 列 | 同 `9.2；关系图只读已解析链接 |
| 关系图给所有块建节点 | **只给被引用过的块**建节点 | 块数量远大于笔记，全建会把图糊成一团 |
| 关系图 500+ 节点聚焦降级 | **本轮不做**（留 B8） | 先把主路径做通；力导向在 500 节点（后台线程）仍在百毫秒级 |
| 关系图双击定位到块 | 只做单击出连线列表 → 点列表项打开笔记 | 双击手势在手机上与缩放冲突，等有定位需求再加 |
| 关系图实时迭代布局 | **预计算 + 缓存**，物理计算放后台线程 | Black Myth 官方做法；`obsidian-3d-graph` 把物理引擎放 Web Worker 也是同一结论 |
| 经典主题用杂志馆亮蓝 `#0066FF` | **改为纸白 + 藏青**（`primary #2F4A6D` / 暗色 `#8FB3DC`） | 根因修复：Material 组件（菜单/开关/输入框/对话框）全部跟随 `colorScheme`，不再各画各的 |
| 块引用在正文里显示完整 `[[标题#^blk_xxx]]` | **只显示标题部分**，锚点用透明字符占位 | 锚点对读者无意义又占宽度；透明字符保持输出长度 1:1，不破坏光标映射 |
| 快速记录框只能输入一行 | 改为**最多 3 行**，首行标题、其余正文 | 原先 `parseQuickCapture` 的多行分支是死代码，能力与界面不匹配 |
| 列表页保留 `onSegmentChange` 回调 | 删除（chips 已删，没人用） | 死参数留着会误导后来人以为还能从列表页切分段 |
| 新建笔记不建链接索引 | `createNoteNow` 里补 `rebuildLinksForNote` + `resolveLinksAfterRename` + `rebuildBlocks` | 真机冒烟时发现：快速记录 / 模板建的笔记若正文含 `[[标题]]`，此前**永远不成链**（没反链、关系图 0 连线），因为只有编辑器保存路径才重建索引。创建路径与保存路径必须对齐 |
| 关系图按「缩放 + 左上对齐」归一化 | **绕点云中心缩放后居中**；`k` 压在短边 1/2.5 内；初值圆周转 0.35 弧度 | 真机看到 3 个节点排成贴着屏幕左边的一条线，最下面那个还被导航栏压住；根因是竖屏下纯面积公式的 `k` 过大导致布局退化 |
| 关系图画布全屏铺满 | 画布区加 `navigationBarsPadding()` | 最下面的节点会被系统导航条盖住，点不到 |
| 编辑器内容区用 `Box` 装正文 + 反链 | 改成 **Column**：正文先排、「相关笔记」跟在正文后 | 真机看到正文第一行与「相关笔记」标题叠在一起。根因：滚动容器里高度无界，正文的 `fillMaxSize` 被压成 0 高、文字溢出绘制，而反链块贴在 Box 左上角 → 两块字重叠。改正文为 `fillMaxWidth + heightIn(min=240dp)`，并在末尾留 96dp 空白把内容顶出浮动工具栏 |
| 首页删除后笔记还留着 | 删除 / 恢复 / 永久删除后都刷新 `allNotesCache` | 首页「全部」列表读的是 `allNotesCache`（一次性快照），软删除只改了 notes 表 → 缓存里还在，笔记删完仍显示 |
| 预览态把空列表项渲染成字面量符号 | 行分类抽成纯函数 `util/MarkdownLineParser`（先判前缀、再 trim 内容） | 预览对 `trim()` 后的行做前缀匹配，而 `trim()` 会去掉行尾空格：`"- "` → `"-"`、`"- [ ] "` → `"- [ ]"`、`"> "` → `">"`、`"1. "` → `"1."` → 前缀全落空，掉进段落分支**打印字面量符号**。模板正文全是这种空骨架，所以「所有模板」的预览都不对 |
| 列表摘要显示原始 Markdown | 摘要改走 `MarkdownLineParser.plainText` | 模板正文全是 `##`，摘要直接截原文 → 首页显示成「## Done this week - ## Plan for next week」 |
| 开屏只画了图标前景层 | 背景层 + 前景层叠加（圆角裁剪） | 自适应图标分两层：`ic_launcher_foreground` 只是奶白便签，渐变底在 `ic_launcher_background`。只画前景 → 白底上几乎看不见，与桌面上的应用图标对不上 |
| FAB 直接建空白笔记 | FAB 打开模板选择器（第一个按钮就是空白） | 模板入口只在列表底部「+ 新建笔记」行，空列表时那行不存在 → 第一次使用根本选不到模板 |
| 编辑态与预览态两套 Markdown 解析 | 统一到 `util/MarkdownLineParser`（行分类纯函数） | 编辑态用 `startsWith`、预览态用 `trim` 后前缀匹配，两边规则不同：有序列表因正则带 `^` 锚点**只有第一行生效**（其余行直接打印字面量 `2. `）、缩进子列表编辑态不识别（显示字面量 `- `）而预览态识别 → 同一份内容两个模式长得不一样，来回切换跳变 |
| 有序列表看不到编号 | 序号作为**内容**显示：编辑态不再透明化，预览态补上序号渲染 | 序号是列表语义的一部分，隐藏它等于把「1. 2. 3.」抹掉；此前编辑态隐藏、预览态压根不渲染 |
| 顶栏 4 个按钮 + 格式抽屉含「收藏」 | 顶栏只留「返回 / 大纲 / ⋯」；**专注模式与收藏移入 ⋯ 菜单**；格式抽屉只留块级格式与排版 | 同一个动作出现在两个地方，用户不知道该点哪个；「收藏」是笔记级操作不是格式，和删除/历史/分享/导出放一起才对 |

### 9.1 实施后的方案偏差（B1–B3 落地后回填）

| 原方案 | 实际落地 | 原因 |
|---|---|---|
| 底部导航「笔记 · ➕ · 搜索」三格 | **撤掉整个底栏**，改为顶栏「空间 / 搜索 / 设置」+ 内容区悬浮 FAB | MD3 导航决策树：NavigationBar 至少 3 个目的地，FAB 不属于导航栏；只有 2 个目的地时用顶栏动作 + 抽屉更合规，也更像 Bear / Notion |
| 列表页保留分段控件 | **删除**，切换入口全部收进空间抽屉 | 抽屉与 chips 是同一组切换项，两处并列是「不知道该点哪个」的来源 |
| 编辑器 1892 行拆成 7 个文件 | **本轮只做行为改造，未拆文件** | 拆分是纯搬运、不改行为，与行为改造混在一起会让回归定位变难；拆文件单独一轮做 |
| 顶栏含编辑 / 预览分段控件 | 分段控件**下沉到状态栏**，变成一个字按钮 | 一屏三套工具是旧编辑器最大的问题；编辑 / 预览是次级切换，不该占顶栏 |
| 工具栏常驻 8 个按钮 | 只常驻 B / I / U / 链接 + 「格式」入口，其余进格式抽屉 | 2026 笔记 App 模式矩阵点名的头号反模式：每个功能都常驻工具栏 |
| 元信息行在标题下方 | **下沉为底部状态栏页脚** | 同上：正文画布上方被元信息挤掉，「安静的画布」是编辑器该有的样子 |
## 10. 风险与回滚

| 风险 | 概率 | 影响 | 缓解 |
|------|------|------|------|
| v93→v94 迁移写错 → 用户库损坏 | 中 | **极高** | 迁移只建表不回填；建表后立刻用旧库样本跑一遍；保留 `fallbackToDestructiveMigration` **只用于降级**，不用于升级 |
| 回填任务在用户前台卡顿 | 中 | 中 | 回填走 WorkManager 分批（每批 200 块），可中断可续跑 |
| 块 ID 对齐在重复文本上串位 | 中 | 中 | 顺序配对 + 6 条单测覆盖；出现错位时块引用降级为整篇引用而非断链 |
| 1892 行编辑器拆分引入回归 | 高 | 中 | 拆文件不改逻辑（纯搬运），先拆后改；每步跑实机截图对比 |
| 关系图在 500+ 节点卡顿 | 中 | 中 | 节点上限 + 后台计算 + 自动聚焦降级 |
| 三栏布局在折叠屏/分屏下错乱 | 中 | 低 | 用 `screenWidthDp` 断点而非物理尺寸；折叠态统一走两栏 |
| 改数据模型后旧版本 APK 读不了新库 | **高** | 高 | 用户降级安装旧包 → v94→v93 降级迁移删两张表（块引用丢失但笔记完好），并在发布说明里写明 |

**回滚手段**：
- 每批次一个 zip 快照（源码 + schema + release 配置）
- 已有 `BackupRepository` 自动备份 + WebDAV
- 已归档的 release APK（`release/` 保留最近 5 组）

---

## 11. 明确不做

- 账号体系 / 协作 / 多人编辑（永久单人）
- 会员 / 试用 / 付费（永久免费）
- 云同步服务（只保留已有的 WebDAV）
- AI 功能（不引第三方模型，不上传用户数据）
- 白板 / 画布（AFFiNE 路线）
- 看板 / 数据库视图（AppFlowy 路线）
- 查询语言 / 插件系统（Logseq / Obsidian 路线）
- 运行时 dex 热补丁（安全与合规风险），只做"下载 APK → SHA-256 校验 → 系统安装器"

---

## 12. 已定默认值（如与你的预期不符，改动都局限在单点）

| # | 事项 | 采用的默认值 | 改起来有多贵 |
|---|------|------------|-------------|
| 1 | 底部导航 | **已撤掉整个底栏**（B2）：顶栏「☰ 空间 / 品牌 / 🔍 搜索 / ⚙ 设置」+ 内容区悬浮 FAB | 若要恢复底栏，得先凑够 **3 个真目的地**（MD3 红线），改 `AppTabs.kt` + `NotebookView` 两处 |
| 2 | 平板三栏 | **做**。≥840dp 三栏、600–840dp 两栏、<600dp 单栏 | 若只做手机，删掉 `WorkbenchLayout` 的宽屏分支，UI 稿与文档同步改 |
| 3 | 关系图入口 | 从**空间抽屉**进入，不占底栏 | 若要进底栏，底栏从 3 格变 4 格，与决策 1 联动 |

---

## 附：现状关键数据（2026-11-07 / v2.0.576 回填）

- Kotlin 源文件：主源 144 个 + 测试 38 个 = 182 个
- Room **v95**，7 表：`notes` / `users` / `note_categories` / `note_revisions` / `note_links` / `blocks` / `note_properties`
- 三语字符串 **379 key**（`values` / `values-en` / `values-fr` key 集合完全一致，`StringsParityTest` 守住）
- 内置模板 **22 个 × 3 语**（`NoteTemplatesZh/En/Fr`，按 id 对齐，`NoteTemplatesTest` 守住）
- 随包数据：`assets/han_equivalents.txt`（简繁等价对照表，3967 组 / 34KB，数据源 OpenCC Apache-2.0）
- 单测 **38 类 / 283 例**，0 失败（其中 81 条直接守着 Markdown 行分类、渲染、命令匹配、搜索语法、繁简等价、属性筛选、表格列宽、快捷键映射、无障碍语义、页内搜索、块定位、版本 diff、未链接提及、笔记排序、提醒时刻、目录化导出与搜索容错）
- `presentation` 包内 `Magazine` 标识 **0 命中**；四个无语义色 0 引用
- 本版版本 **2.0.587**（versionCode 20587），`version.properties` 构建后自动 +1 到 2.0.588
  - 提醒：`version.properties` 每次 release 构建成功后自动 +1。一轮里若构建两次（如修 bug 后重打），
    归档里会出现两份同内容、不同名的包 —— **以 `aapt2 dump badging` 读出的 versionName 为准**
- 产物：`release/weijian-2.0.576-release.apk`（2,783,837 字节，sha256 `cea4121423b503e25e1320a13f87767b32aed965ad15578e7d3991e25978dcf6`，签名证书 `69bc6982…` 与历版一致）
- 验证方式说明：2.0.564 的「删除 / 预览 / 摘要 / 开屏 / FAB」已在 API 30 模拟器逐项跑通；2.0.565–2.0.571 的改动靠 JVM 单测守住。**2.0.572 起模拟器重新可用**，此后逐项在模拟器上验证了：排序菜单、页内查找、版本 diff、未链接提及、同名消歧、设置提醒入口、通知上的稍后提醒按钮（并确认闹钟确实被重排）

---

# 13. 完整界面与功能方案（第四轮定稿）

> 本节是给"照着做"用的总表：B1–B6 已落地，B7–B10 是剩余批次。
> 每条都标了落地状态与代码位置，避免方案与实现分叉。

## 13.1 界面清单（11 个画面）

| # | 画面 | 入口 | 结构 | 关键交互 | 状态 |
|---|------|------|------|---------|------|
| 1 | **工作台列表** | 启动 / 底栏（已无底栏） | 顶栏「☰ 空间 · 品牌 · 🔍 搜索 · ⚙ 设置」→ 快速记录框 → 笔记行列表 → 右下悬浮 FAB | 快速记录输入即存（首行标题、其余正文）；笔记行长按删除；点击进编辑器 | ✅ B1–B3 |
| 2 | **空间抽屉** | 顶栏 ☰ / 平板常驻第一栏 | 标题行 → 全部 → **今日** → 笔记本树 → 标签 / 收藏 / 私密 / **回收站** → **关系图** | 切分段即筛选；点笔记本名进管理，点颜色条进该笔记本 | ✅ B1，B6 加关系图，B7 加回收站，B9 加今日 |
| 3 | **编辑器** | 点笔记行 | 三段式：顶栏（← / 大纲 / ⋯）+ 正文画布 + 底部状态栏（元信息 + 属性 + 编辑/预览）；上下文工具栏 B/I/U/链接 + 「格式 ▾」 | `[[` 唤起块引用选择器；顶栏「⋯」收纳专注模式与收藏/历史/分享/导出/隐私/删除；格式抽屉只放块级格式 | ✅ B2–B3，B8 加属性，2.0.565 收敛顶栏 |
| 4 | **格式抽屉** | 编辑器「格式 ▾」 | 11 格：标题 / 列表 / 待办 / 引用 / 代码 / 分割线 / 表格 / 删除线 / 撤销 / 字号± | 点格即作用于选区；**收藏已移出**（笔记级操作归 ⋯ 菜单） | ✅ B3 |
| 5 | **属性抽屉** | 编辑器状态栏 ⚙ | 属性行：键 + 类型（文本/日期/单选）+ 值 + 删除；底部「添加属性」 | 改键/值/类型即时保存；单选点候选切换 | ✅ B8 |
| 6 | **大纲（目录）** | 编辑器顶栏 | 当前笔记的标题层级列表 | 点条目跳到对应段落 | ✅ 2.0.550 |
| 7 | **块引用选择器** | 编辑器输入 `[[` | 两级：先选笔记 → 再选该笔记的段落（前 40 字预览） | 回车插入 `[[标题#^blk_xxx]]` | ✅ B5 |
| 8 | **关系图** | 空间抽屉末项 | 顶栏（← · 标题 · 节点/连线计数）+ Canvas 图 + 底部连线列表 | 拖动平移 / 双指缩放 / 单击节点出连线列表 / 点列表项打开笔记 | ✅ B6 |
| 9 | **回收站** | 空间抽屉「回收站」 | 提示行（保留 30 天）+「清空回收站」+ 已删除笔记列表 | 恢复 / 永久删除（二次确认）/ 清空 | ✅ B7 |
| 10 | **命令面板 / 搜索** | 顶栏 🔍 / ⌘K / Ctrl+K | 一个输入框：空输入列常用命令，有输入时命令与笔记一起匹配；支持 `#标签` / `^块` 过滤语法（生效条件以小标签显示在结果上方）；**繁简等价**（搜「诗」命中「詩」）；命令右侧显示当前键位 | 跑命令（新建笔记 / 今日笔记 / 关系图 / 回收站 / 收藏 / 私密 / 标签 / 设置）或跳到笔记 | ✅ 2.0.567，2.0.569 加过滤语法，2.0.570 加繁简等价与键位显示 |
| 11 | **设置** | 顶栏 ⚙ | 主题 / 备份 / 语言 / 隐私 / 合规 | — | ✅ |

**信息架构（文字版）**

```
NotebookView（工作台）
├── 空间抽屉 ── 全部 / 今日 / 笔记本 / 标签 / 收藏 / 私密 / 回收站 / 关系图 → Graph 路由
├── 编辑器（覆盖列表）── 大纲 sheet / 格式抽屉 / 属性抽屉 / 块引用选择器
├── 命令面板（顶栏 🔍 或 ⌘K）── 笔记搜索 + 8 条常用命令
└── 外部入口 ── 分享文本（ACTION_SEND）→ 直接建笔记
```

## 13.2 五条硬规则（以后每个新功能都要过这五条）

1. **不新建导航位**：层级内容进抽屉，次级动作进顶栏或 `⋯`；底部导航栏红线是 3–5 个真目的地
2. **每个功能不都常驻工具栏**：常用留 4 个，其余进抽屉；编辑器常驻只有 B/I/U/链接
3. **元信息沉底**：状态栏放最后修改时间、字数、编辑/预览，不占正文上方
4. **正文保持纯文本**：块 ID、属性都存库，不写进正文；导出仍是干净 Markdown
5. **三语同步**：任何新文案必须同时进 `values` / `values-en` / `values-fr`，`StringsParityTest` 守住；模板目录同理（zh/en/fr 三份，按 id 对齐，`NoteTemplatesTest` 守住）

## 13.3 功能清单（已做）

| 功能 | 落点 | 版本 |
|------|------|------|
| 撤底栏、顶栏化 + 抽屉导航 | `NotebookView` / `SpaceDrawer` | 2.0.555 |
| 快速记录框（首行标题 + 其余正文） | `util/QuickCapture.kt` | 2.0.554 / 2.0.558 多行 |
| 编辑器三段式 + 格式抽屉 + 专注模式 | `PageEditor.kt` | 2.0.555 |
| 块引用（`[[标题#^blk]]`）+ 选择器 + 块级反链 | `BlockIndexer` / `BlockRefText` / `blocks` 表 | 2.0.556–557 |
| 关系图（预计算力导向 + 缓存） | `util/GraphLayout.kt` / `GraphScreen.kt` | 2.0.558 |
| 主题色归位（纸白 + 藏青唯一强调色） | `MemoAppTheme.kt` | 2.0.558 |
| 回收站（恢复 / 永久删除 / 清空 / 30 天自动清理） | `NoteRepository` / `CleanupWorker` / `AllNotesScreen` | 2.0.562 |
| 属性面板（键 + 文本/日期/单选 + 值） | `note_properties` 表 / `PropertySheet.kt` | 2.0.563 |
| 每日笔记（空间抽屉「今日」） | `NotebookViewModel.openTodayNote` | 2.0.563 |
| 模板变量（`{{date}}/{{time}}/{{title}}`）+ frontmatter 并入属性 | `util/TemplateVariables.kt` | 2.0.563 |
| 编辑/预览共用一套 Markdown 解析 + 顶栏收敛 | `util/MarkdownLineParser.kt` / `PageEditor.kt` | 2.0.566 |
| 命令面板（⌘K，笔记 + 命令合一） | `AppCommands.kt` / `SearchScreen.kt` | 2.0.567 |
| 分享接收（ACTION_SEND → 直接建笔记） | `AndroidManifest.xml` / `MainActivity.kt` | 2.0.567 |
| 模板三语化 + 编辑态表格渲染 + 语义图标 | `NoteTemplates*.kt` / `WysiwygRenderer.kt` | 2.0.562 |
| Markdown 导出 / 大纲 / 字数 / 搜索高亮 | `util/MarkdownExport.kt` 等 | 2.0.550 |
| 关系图布局升级（FA2 速度更新 + gravity + 初值缓存 + >500 节点聚焦） | `util/GraphLayout.kt` / `GraphRepository.kt` | 2.0.568 |
| 按属性筛选笔记（多条件 AND） | `util/PropertyFilter.kt` / `PropertyFilterSheet.kt` | 2.0.568 / 2.0.569 |
| 搜索过滤语法（`#标签` / `^块`） | `util/SearchQuery.kt` / `SearchScreen.kt` | 2.0.569 |
| 预览态表格列宽自适应 + 横向滚动 | `util/TableLayout.kt` / `PageEditor.kt` | 2.0.569 |
| 快捷键映射表（可查询 + 面板显示绑定） | `util/ShortcutMap.kt` / `AppCommands.kt` | 2.0.570 |
| 无障碍语义加固（可点击元素必带标签） | `AccessibilitySemanticsTest.kt` 等 | 2.0.570 |
| 繁简等价搜索（搜「诗」命中「詩」） | `util/HanEquiv.kt` / `assets/han_equivalents.txt` | 2.0.570 |
| 编辑页内查找（命中计数 + 上一个/下一个 + 跳转选中） | `util/TextSearch.kt` / `PageEditor.kt` | 2.0.571 |
| 关系图双击打开笔记 + 定位到被引用的块 | `util/BlockLocator.kt` / `GraphScreen.kt` / `AppNavigation.kt` | 2.0.571 |
| 版本历史并排 diff（左旧版 / 右现稿） | `util/TextDiff.kt` / `VersionHistoryDialog` | 2.0.573 |
| 未链接提及（提到但没建链的笔记） | `util/UnlinkedMentions.kt` / `PageEditor.kt` | 2.0.573 |
| 同名笔记消歧（选择器补正文首行线索） | `BlockLinkPickerDialog.kt` | 2.0.573 |
| 笔记排序（接上悬空的 `note_sort_order` 偏好 + 顶栏排序菜单） | `util/NoteSorting.kt` / `AllNotesScreen.kt` | 2.0.573 |
| 提醒的「稍后提醒」（通知上两条 action + 纯函数算时刻） | `util/ReminderSchedule.kt` / `AlarmReceiver.kt` | 2.0.574 |
| 设置提醒的入口（⋯ 菜单 + 预设选择器） | `ReminderPickerSheet.kt` / `PageEditor.kt` | 2.0.575 |
| 目录化导出（每篇一个 .md，目录层级即笔记本层级） | `util/DirectoryExport.kt` / `DirectoryExportRepository.kt` | 2.0.574 |
| 搜索容错（标题单字容错 + 前缀匹配，拼音选错字也能搜到） | `util/FuzzyMatch.kt` | 2.0.576 |
| 侧边栏标签删除（点标签看全部笔记 + 行尾垃圾桶 + 二次确认） | `AllNotesScreen.kt` / `NotebookView.kt` | 2.0.578 |
| 模板精简（22 → 14）+ 模板搜索框 | `NoteTemplates*.kt` / `TemplatePickerDialog.kt` | 2.0.578 |
| 返回键统一回首页（二级页先回首页，首页再按才退出） | `NavControllerExt.kt` / `AppNavigation.kt` | 2.0.578 |
| 备份管理（备份列表 / 恢复 / 删除 / 导出到设备 / 从文件导入） | `BackupSettingsScreen.kt` | 2.0.578 |
| 导出加密闸门 + 关隐私锁校验密码 + 自动备份改用隐私密码加密 | `util/BackupPolicy.kt` / `PrivacyViewModel.kt` / `BackupRepository.kt` | 2.0.578 |
| 收藏 / 私密分段的数据刷新（此前收藏列表从不加载，收藏完切过去是空的） | `NotebookViewModel.kt` / `NotebookView.kt` | 2.0.578 |
| 标签新建入口（编辑器 ⋯ → 标签抽屉：输入 / 建议 / 批量逗号 / 重名提示） | `presentation/notebook/TagEditorSheet.kt` | 2.0.587 |
| 标签重命名入口（`renameTag` 此前零 UI 调用方） | `AllNotesScreen.kt` / `NotebookViewModel.kt` | 2.0.587 |
| 标签解析统一到纯函数（散在 5 处的 split/trim 收成一处） | `util/NoteTags.kt` | 2.0.587 |
| 备份版本闸门（高版本备份导入低版本 App 会静默丢字段，现在明确拒绝） | `BackupRepository.kt` | 2.0.587 |
| 暗色模式对比度修复（强调色上的前景色统一走 `OnAccent` 令牌） | `WeijianTheme.kt` / `NotebookView.kt` / `VoiceRecorderDialog.kt` | 2.0.587 |
| 平板三栏 / 中屏双栏实测通过（1440dp + 暗色 + 1.3 倍字号） | `NotebookView.kt` | 2.0.587 |
| 旋转不丢编辑器（`remember` → `rememberSaveable`） | `NotebookView.kt` | 2.0.587 |
| 平板第三栏占位改成「图标 + 引导 + 新建笔记」 | `NotebookView.kt` | 2.0.587 |
| 分享方式收进底部弹层（图片便签 / Markdown / 纯文本），新增 `shareText` | `ShareOptionsSheet.kt` / `NoteShareImage.kt` / `PageEditor.kt` | 2.0.587 |
| IME 组合区守卫（拼音候选未上屏时不程序化改写正文） | `PageEditor.kt` | 2.0.587 |
| 对外新建笔记入口（manifest 补 CREATE_NOTE intent-filter） | `AndroidManifest.xml` | 2.0.587 |
| 编辑页底部工具栏与状态栏合成一块面板（同宽、同表面、分隔线隔开） | `PageEditor.kt` | 2.0.587 |
| 格式抽屉精简为 3×3 九格 + 右上角显式关闭按钮；撤销移到顶栏 | `PageEditor.kt` | 2.0.587 |
| Markdown 分享用 `text/markdown` 类型（此前与纯文本同类型，收件方分不出） | `NoteShareImage.kt` | 2.0.587 |
| 命令面板按相关度排序（`util/CommandScore` 纯函数 + 6 条单测） | `AppCommands.kt` / `SearchScreen.kt` | 2.0.587 |
| 手写页色板：触摸目标 36→44dp、颜色/工具分组加分隔、调色盘 20→12 色、精确取色折叠 | `HandwritingEditorScreen.kt` | 2.0.587 |
| **产品需求文档 + 改进文档 + 竞品对标报告**（`docs/product/` 三份） | `docs/product/` | 2.0.587 |

## 13.4 剩余批次（B10 起）

| 批次 | 内容 | 依据 | 风险 |
|------|------|------|------|
| **B10** | 关系图补齐：**已做** —— FA2 式布局（速度更新 + gravity）、加节点不重排（初值缓存）、>500 节点聚焦降级、**双击节点打开笔记并定位到被引用的块** | obsidian-3d-graph 的「布局稳定」结论；ForceAtlas2 | 低（纯算法） |
| **B11** | 列表与搜索：**已做** 搜索过滤语法（`#标签` / `^块` 与普通关键词混用，AND 关系）、繁简等价搜索；列表已虚拟化 + 按时间分组；**剩下**：粘顶、归档区 | Joplin 的标签查询；2026 模式矩阵的 list 模式 | 低（纯函数） |
| **B12** | 属性增强：**已做** 按属性值筛选（可多条件 AND，同属性多值 OR）；**剩下**：属性模板一键套用、自定义变量 `{{作者}}` | metadatamenu 的筛选视图；Obsidian Bases 的三层 | 中 |
| **B13** | 编辑器瘦身：拆 `PageEditor.kt`（约 1990 行）为标题 / 正文 / 工具栏 / 状态栏 / 弹层五个文件 | 纯搬运，回归可控 | 低（不改行为） |
| **B14** | 表格体验：**已做** 预览态表格按内容估算列宽 + 横向滚动；**剩下**：编辑态表格行加「行/列提示」 | Vditor IR 模式；Typora 源码模式表格 | 中 |
| **B15** | 分享接收扩展：分享**图片 / 文件 / 网页链接**进微简（现在只收纯文本）；纯 URL 分享时自动存为链接型笔记 | Capacities Quick Note Pro 的 URL 自动识别；QuickNote 的 Share Integration | 中 |
| **B16** | **动态快捷方式**：把「最近笔记」「今日笔记」按使用频率推到长按图标菜单 | Android 官方：静态 2 + 动态 2，rank 机制与 `reportShortcutUsed` | 低 |
| **B17** | **快捷键映射表**：把散落的 `isCtrlPressed && key == Key.X` 收敛成可查询的 `Map<Action, Shortcut>`；引入平台相关的 `Mod` 判定（mac ⌘ / 其它 Ctrl）；按 Scope 分层（全局 / 编辑器），输入框聚焦时不劫持 | Obsidian API 的 `Keymap` + `Hotkey{modifiers,key}`；android/skills 的「先盘点动作再写处理器」清单 | 低（零依赖，可单测） |
| **B18** | **无障碍语义加固**：可点击元素必须带语义标签（TalkBack 用户才听得懂按钮）；装饰图形剔除语义 | Compose Accessibility codelab | 低-中 || **B19** | **视觉回归测试**（可选）：用 Paparazzi 在 JVM 里把列表页/编辑页排版固化成截图断言，守住纸白底 + 藏青强调色与大字号 | Paparazzi（无需设备） | 低-中（仅 test 依赖） |
| **B20** | 同步（**暂缓**）：CRDT 路线已被否（Yjs 无活跃 Kotlin 绑定、Automerge 需 Rust+NDK）；可行路线是「Markdown 即真相源 + 用户自有云盘」或「三方 diff + 冲突内联解决」 | obsidian-git / Nextcloud Notes | 高（语义重定义） |
| **B33** | **搜索容错**：**已做** —— 标题加**前缀匹配**（搜「会议」命中「会议纪要」）+ **单字容错**（Damerau-Levenshtein=1，替换/转置/插入/删除）；正文仍走严格匹配（正文长，容错代价不划算） | uFuzzy 的 SingleError 模式；MiniSearch 的 prefix/fuzzy 选项 | 低（纯函数、零依赖） |
| **B34** | **快速记录落到「一个固定文件」**：把快速记录从数据库改为写一个固定 Markdown 文件（默认在导出目录里），天然可 grep / 可被任何编辑器打开 / 随目录一起同步 | Markor 的 QuickNote 单文件形态 | 中（与 B30 是同一件事的两面） |
| **B35** | **深链 `weijian://`**：让外部应用（分享目标、桌面快捷方式、书签）能直接打开某篇笔记或执行命令（新建笔记 / 搜索） | Markor 的 `markor://` 深链 | 中 |
| **B36** | **快捷键设置界面**：B17 的映射表已建好，下一步让用户能改键、并在命令面板看到当前绑定 | Markor 的快捷键设置界面 | 中 |
| **B21** | **繁简等价搜索**：对照表（OpenCC，Apache-2.0）随包进 assets，搜「诗」命中「詩」；表未载入自动退化为普通匹配 | 思源笔记 `hanconv.go`；KnowNote `FtsText.kt` | 低（34KB 数据 + 纯函数） |
| **B22** | **编辑页内搜索跳转**：**已做** —— 搜索条（命中计数 + 上一个/下一个）、跳到命中即选中并滚动；命中位置随正文变化重算 | Markor `TextSearchHandler.java` | 中（**已做**） |
| **B23** | **拼音首字母搜索**（后续）：打 `wj` 命中「微简」；需「汉字→拼音首字母」表 + 笔记表加 `initials` 列 | 语燕输入法简拼/全拼双通道 | 中（多音字误召回；数据资产须标注许可） |
| **B24** | **版本历史 diff 视图**：**已做** —— 行级 LCS → 并排 diff（左只读旧版 / 右现稿），Keep Ours / Use Theirs | vscode-trilium-extension 的 Compare 弹窗 | 中（0 依赖，diff 可单测） |
| **B25** | **未链接提及 + 链接消歧**：**已做** —— 反向链接区旁加「提到但未建立链接」一栏；块引用选择器同名标题时列候选（补正文首行） | Logseq 的 Linked/Unlinked 双栏；Joplin 承认的同名猜链接缺陷 | 中（0 依赖，匹配可单测） |
| **B26** | **标签层级**：`/` 作层级分隔符（零 schema 改动），标签分段改树形展示，重命名/删除按层级节点批量操作 | MkDocs Material 的 tags 插件层级 | 中（**须先定含 `/` 的旧标签兼容约定**） |
| **B27** | **写作目标 / 打卡统计**：独立子页，字数累计与目标进度 | Zettlr 的 `targets` / `stats` | 低-中（累计是纯函数，可单测） |
| **B28** | **笔记排序**：**已做** —— `note_sort_order` 偏好真正接上（此前悬空、DAO 排序写死）；顶栏排序菜单 | Now in Android 的排序分组做法 | 低（内存里排序，0 迁移） |
| **B29** | **提醒的「稍后提醒」**：**已做** —— 通知加「稍后 10 分钟 / 明天 9:00」两条 action，时间计算抽成 `util/ReminderSchedule` 纯函数；**顺带补上设置提醒的入口**（此前 `setPageReminder` 零调用方，提醒功能整个是死的 —— 用户根本没法设提醒，snooze 也就无从触发） | Tasks.org 的 Snooze 一等公民 | 低-中 |
| **B30** | **目录化导出**：**已做** —— 一次导出一个目录，每篇一个带 frontmatter 的 .md，目录层级即笔记本层级；同名加序号；frontmatter 的 tags 去重 + 字典序 | Joplin 的 raw 备份形态 | 低-中 |
| **B31** | **语义色令牌重构**：`Color.kt` 从手工色阶改为 M3 语义角色，让代码与「纸白 + 藏青」定位一致 | Material Color Utilities 的角色拆分 | 中（**破坏性，单独一轮，须验算暗色对比度**） |
| **B32** | **粘贴为纯文本 + 语音转文字**：HTML 去标签写成纯函数；语音走系统 `RecognizerIntent`（零依赖，需能降级） | FlorisBoard / AnySoftKeyboard 的形态 | 中 |
| **B37** | **标签删除带影响面**：**已做** —— 侧边栏标签可点开看该标签下的全部笔记，行尾垃圾桶二次确认后从所有笔记移除 | markleaf 的 `getTagUseCount()` 引用计数；tag-wrangler 的影响面确认 | 低 |
| **B38** | **备份与隐私密码成为一等入口**：**已做** —— 备份列表（恢复 / 删除 / 二次确认）、备份文件导出到设备与从文件导入、导出加密闸门（无隐私密码不许导出）、**关隐私锁必须校验密码**、自动备份改用隐私密码加密 | seedvault 的 chunk 校验 + 认证加密；siyuan 的导出闸门 | 中 |
| **B39** | **返回键两级**：**已做** —— 二级页返回先回首页，首页再按才弹退出确认；栈里只剩当前页且非首页时系统返回导向首页 | nowinandroid 的 `goBack()` 三分支 | 低 |
| **B40** | 收藏升为一级入口：分段已存在且本轮修好了刷新，**剩下**：收藏在列表里自动置顶（`ORDER BY favorite DESC`，须动 DAO 排序） | nextcloud notes 的 `ENavigationCategoryType.FAVORITES` + `ORDER BY favorite DESC` | 低-中（须改 DAO 排序） |
| **B41** | 标签体系补全：**已做** —— 标签抽屉（新建 / 建议 / 批量 / 重名提示）+ 标签重命名 + 标签解析收成 `util/NoteTags` 纯函数 | AnkiDroid `TagsDialog`（重名实时提示、搜索即新建）；Gitee my-note 的标签管理三件套 | 低 |
| **B42** | Markdown 符号条：光标偏移 + 对称包围（选中文本加 `**` 后选区落在被包围部分），纯函数放 `util/` 可单测 | Gitee for-ai-markdown 的 `MarkdownSymbolBar.insertSymbol()` | 低（符号集合要按中文标题识别重算） |
| **B43** | 平板三栏：先用 `BoxWithConstraints` 做「列表 + 详情同屏」轻量版，再谈窗格模型；**断点判定留在 Compose UI，不进 ViewModel** | Gitee siyuan 的窗格模型 + AndroidProject-Compose 的 `bp()` 断点回退 | 中（先轻量版，别一上来改 NavHost） |
| **B44** | **编辑页工具栏规范化**（MD3）：**已做** —— 底部工具栏与状态栏合成同一块面板（同宽、同表面、分隔线隔开）；格式抽屉 11 格 4 行 → **9 格 3×3** + 右上角 × 关闭按钮；撤销从抽屉挪到顶栏；字号改「A−/A+」（朗读仍读完整文案） | Material 3 bottom bar / bottom sheet 规范 | 低 |
| **B45** | **手写页色板规范化**（MD3）：**已做** —— 触摸目标 36dp → **44dp**；颜色组 / 工具组分组并加竖分隔；调色盘 20 色 → **12 色**，HSV 精确取色折叠为「更多颜色」 | Material 3 最小触摸目标 48dp / 分组工具栏 | 低 |
| **B46** | **产品需求文档 + 改进文档 + 竞品对标**：**已做** —— `docs/product/` 下三份（PRD / 改进计划 / 竞品报告），含真实评分下载量、10 个行业空位、已删除不恢复清单 | 应用商店实测 + Memos 等 5 个新仓库源码核实 | 低（纯文档） |
| **B47** | 列表项正文可展开（默认 6 行截断）：**下一批** | 高分同类的「快速捕获 + 回顾」闭环；flomo 每日回顾 | 低-中 |
| **B48** | 快捷键「可编辑目标守卫」+ IME 守卫：**升为 P0** | Gitee nobt-todo 的 `isEditableTarget` + `event.isComposing`；有道云「吞字/删字延迟」投诉 | 中 |
| **B49** | 列表型桌面小组件（RemoteViewsService） | 极简待办/记事本/番茄ToDo 都把小组件当留存核心 | 大（新增子系统） |
| **B50** | 导入向导（备份文件 / Markdown 目录 / 单 .md → 预览 → 确认） | 换机/迁移路径不清晰是换机流失主因 | 中 |
| **B51** | 正文 `#tag` 与标签字段联动（**只增不删**） | Memos `markdown/parser/tag.go` 可抄（Unicode XID_Continue 判定，天然支持中文） | 中（风险：误删用户标签） |
| **B52** | 宽屏独立页限宽居中（≤720dp） | MD3 列表宽度指引 | 低 |
| **B53** | PDF 导出参数（纸型/密度，一屏） | TauriNote `PdfExportOptions` | 低 |
| **B54** | **「数据绝对不丢」升级为对外可见的产品承诺**（自动本地快照 + N 天可回滚 + 一键导出可自持） | Notability 文件夹全丢、Goodnotes 备份仍丢、自由笔记卸载不保存、印象笔记收费后无法导出 | 中（产品化，非纯技术） |
| **B55** | 每日回顾 / 时间线入口 | 思源/Anytype/Day One/flomo/吾记/Memos 都有；Memos topics 直接含 `timeline` | 低-中 |
| **B56** | **列表型桌面小组件**：最近 5 条笔记 + 相对时间 + 点条目直达 + 底部新建；小组件进程用 Hilt EntryPoint 拿依赖（与 `BackupWorker` 同一套模式），私密笔记由 DAO 排除 | note-gen + views-widgets-samples |
| **B57** | **导入向导**：单 .md / Markdown 目录 → 预览（篇数/标签数/跳过数）→ 确认；**默认合并不覆盖**，导入前留安全备份 | note-gen `notion_import.rs` |
| **B58** | **搜索相关度排序**：`util/SearchRelevance` 纯函数接管排序，修掉多词查询全落底；命中高亮沿用既有 `highlightMatches` | note-gen `fuzzy_search.rs` |
| **B59** | **「多久没备份」**：备份页显示上次自动备份（从未/今天/昨天/N 天前）+ 首页藏青描边提示条（可点进备份页） | 应用宝评论「丢失了8篇笔记」 |
| **B60** | **「永久免费」承诺**写在设置页版本号下方（三语言） | 印象笔记 3.639 / WorkBuddy 3.356 |
| **C61** | **编辑页顶栏搜索就地展开**：搜索框占顶栏区域，不再另起一行 | 用户第 20 轮反馈 |
| **C62** | **顶栏「⋯」菜单保留**（搜索态也在搜索框右侧）；撤销 / 大纲在搜索态临时让位 | 用户第 20 轮确认 |
| **C63** | **搜索后按 ↓ 跳下一个命中**（↑ 跳上一个），Compose `onKeyEvent` + `Key.DirectionDown` | 用户第 20 轮要求 |
| **C64** | **首次搜索的一次性提示**（DataStore 记 `editor_find_hint_shown`，三语言） | 用户第 20 轮要求 |
| **C65** | **底部工具栏面板：四角同圆角 + 左右完全贴边**（原来只圆上两角 + 留 8dp 边距） | 用户第 20 轮要求 |
| **C66** | **两级返回**：侧边栏分段 / 二级页返回 → 复位到「全部笔记」；再按返回才退出 | 用户第 20 轮要求 |
| **C67** | **首页 FAB 图标改简单十字**（`Lucide.Plus`，原 `Lucide.FilePlus`） | 用户第 20 轮要求 |

| **B56** | 列表型桌面小组件（「微简 · 最近」）：`RemoteViewsService` + 行工厂 + 刷新广播；点条目直达该笔记；保留「快速新建」卡片并存。**必须用 Service**（RemoteViews 有 Binder 事务上限） | 朝暮计划 309.9 万下载把小组件当卖点；note-gen 的模块划分 + Android 官方 views-widgets-samples（★5,151） | 大（新增子系统，约 300 行） |
| **B57** | 导入向导：备份文件 / Markdown 目录 / 单 .md → 预览（篇数+标签数）→ 确认。**默认合并不覆盖**，目录导入限深 3 层、单文件限 10MB | note-gen `notion_import.rs` 的三层防护（`MAX_NESTED_DEPTH` / `MAX_EXTRACTED_BYTES` / 洗名 + 重写链接） | 中（约 250 行） |
| **B58** | 搜索相关度排序：抽出 `util/SearchRelevance` 纯函数（标题完全相等 +1000 / 前缀 +400 / 包含 +300 / 正文 +100 / 位置加分 / 多词全在标题 +200），修掉「多词查询全落底」的旧问题 | note-gen `fuzzy_search.rs` 的**归一化打分**（`score / pattern_length`） | 低-中（约 120 行） |
| **B59** | 「多久没备份」：备份页显示上次自动备份时间 + 首页非阻塞提示条（藏青描边，不是红色警告 —— 红底会让人以为记笔记要付代价） | 应用宝有道云 2194.8 万下载，评论第 1 条「丢失了8篇笔记…」 | 低-中（约 90 行） |
| **B60** | 「永久免费」承诺明写在设置页：微简永久免费 · 无订阅 · 无内购 · 无广告 | 印象笔记 iOS 3.639 / WorkBuddy 3.356 → 收费与 AI 化是这赛道评分杀手；承诺必须看得见 | 低（约 20 行） |
| **C61** | **编辑页顶栏搜索改为就地展开**：搜索框直接占顶栏区域（不再在顶栏下方另起一行）；找词时视线不用在正文与搜索框之间上下跑 | 用户第 20 轮反馈：另起一行让搜索与正文分离 | 低 |
| **C62** | **顶栏「⋯」菜单保留在搜索框右侧**（用户明确要求不删）：搜索态下也能直接分享 / 收藏 / 锁定；撤销与大纲在搜索态临时让位 | 用户第 20 轮确认「右边的菜单不删除」 | 低 |
| **C63** | **搜索后按 ↓ 直接跳下一个命中**（↑ 跳上一个）：外接键盘用户最常用的手势，不用伸手去够按钮 | 用户第 20 轮要求 | 低（Compose `onKeyEvent` + `Key.DirectionDown`） |
| **C64** | **首次使用搜索时一次性提示**「输入要找的词，按 ↓ 跳下一个」：提示只出一次（DataStore 记 `editor_find_hint_shown`），老用户不再被教 | 用户第 20 轮要求；新用户上手即知手势 | 低 |
| **C65** | **底部工具栏面板四角同圆角 + 左右完全贴边**：原来只有上两角圆、左右还留 8dp 边距，看着像半截条 | 用户第 20 轮要求 | 低 |
| **C66** | **两级返回**：从侧边栏进去的分段（收藏 / 标签 / 私密 / 笔记本）返回时先回「全部笔记」，再按一次才退出；从二级页（设置 / 备份）返回也复位到全部笔记 | 用户第 20 轮要求：返回后要落到全部笔记页 | 中（新增 BackHandler + destination 监听） |
| **C67** | **首页右下角按钮的图标改为简单十字**（原为「文件+」的 NoteAdd） | 用户第 20 轮要求 | 低 |
| **C68** | **Markdown 摘要改走 CommonMark 解析层**：`MarkdownLineParser.plainText()` 用 `org.jetbrains:markdown:0.7.0`（GFM 方言）解析 AST 取纯文本，替掉自研正则 —— 转义、行内代码、链接、图片 alt、表格单元格按 CommonMark 语义；微简扩展（双链、待办）打补丁补回 | 用户第 21 轮「B、C 按建议做」；CommonMark 规范 | 低-中（多了 1 个依赖，摘要路径要重新测） |
| **C69** | **Markdown 边界单测 13 条**：对照 CommonMark 把转义、行内代码、嵌套列表、空引用、标题层级、表格转义竖线钉死 | 用户第 21 轮「B 按建议做」 | 低 |
| **C70** | **富文本编辑器可行性实测**（不落地编辑器）：往返探针 + 反编译 1.0.0-rc05 / 1.0.0 / 1.2.1，结论是任何版本都会静默删掉表格/待办/引用/代码块/二三级标题 → **回退**富文本改造，把路线选择交回用户 | 用户第 21 轮拍板富文本；实测推翻方案 | 低（纯文档 + 回退） |
| **D0** | **工具链升级**：Kotlin 1.9.24 → 2.0.21 + Compose BOM 2024.10（Compose 渲染库的前置；本机 15GB 内存，R8 阶段只剩 0.35GB，必须单独一轮） | md 渲染库全部要 Kotlin 2.x（实测 POM） | 高 |
| **D1** | **回顾页增强**：那年今日 / 连续记录天数 / 阅读时长 + 段落数 + 图片数 | jotsy 探索页 | 中 |
| **D2** | 发表时间可改 + 时间维度筛选 | D1 | 低 |
| **D3** | **日历**（农历/节气/节日 + 纪念日/倒数日 + 长按补写）+ **时间胶囊** + 按时段推荐模板 | lunar 类库 | 中 |
| **D4** | **瀑布流** + 日期格样式 + **年度热力图** + **媒体画廊** + 一篇多本 + 整本导出 + 上一篇/下一篇 | jotsy 浏览/日历 | 中 |
| **D5** | 写作与外观增强：行距/字间距、卡片与详情页风格、工具栏扩展（颜色/背景色/插入时间）、录音波形、导出网页/CSV、天气/地点手动填、心情趋势、功能管理开关 | D1 | 中 |
| **D6** | 导入器扩展（Day One / Keep / 日记类）+ S3 与网盘备份 + 补写有照片 + 视频附件 + 多语（日/俄）+ 法定节假日数据源 | jotsy 数据/导入 | 大 |
| **D7** | 渲染层换成成熟的 Compose md 渲染库（删自研 332 + 500 行） | **D0** | 中 |
| **D8** | **笔记封面**：编辑页标题上方的头图 + 列表行缩略图；入口在「⋯」→「封面」（相册选 / 用正文里的图 / 移除）；数据落 `cover_uri`（含版本历史与备份） | jotsy 的「设为封面」 | 低（一条可空列 + 一个纯函数） |
| **D9** | **外观定制**：8 种卡片风格 + 8 种详情页预设 + 48 个主题色 + 封面位置；入口在笔记本页面底部 | jotsy 的卡片风格 / 阅读页预设 / 主题色 / 封面位置 | 低（模型 + 全局状态 + 一个面板） |


**下一轮优先做 B43（平板三栏轻量版）**：用 `BoxWithConstraints` 在 ≥840dp 时把「列表 + 详情」放同一屏，先不动 NavHost；断点判定留在 Compose UI 里，不缓存进 ViewModel。其次 B42（Markdown 符号条，纯函数可单测）与 B40（收藏在列表里自动置顶，须改 DAO 排序）；B38 的备份 SHA-256 校验清单也还欠着。

## 13.5 明确不做（不变）

见 `11：账号 / 协作 / 付费 / 云同步 / AI / 白板 / 看板 / 查询语言 / 插件系统 / dex 热补丁。

### 13.6 已删除的功能（**不恢复**）

> **用户明确要求删掉的东西，后续任何一轮都不要再加回来**，也不要在调研里当成「缺失功能」重新建议。用户说过一次就够了。

| 删掉的东西 | 什么时候删的 | 为什么删 | 以后想找回怎么办 |
|---|---|---|---|
| 8 个低频垂直模板：`interview` `movie` `mistakes` `shopping` `gratitude` `ledger` `habit` `fitness` | 第 14 轮（2.0.577） | 22 个模板里这 8 个基本不用，留着只是噪音。模板精简到 **14 个高频场景**，并补了**搜索框**覆盖长尾 | 在搜索框里现写一个自定义模板，**不要把内置模板加回来** |
| 会员 / 试用 / 付费 / 激活码 | 早期 | **永久免费**，不设付费墙 | 不做付费解锁设计 |
| 列表页分段控件 + `onSegmentChange` 回调 | 第 9 轮 | 分段切换已收进空间抽屉，两处并列是「不知道该点哪个」的来源 | 不在列表页再加分段 chips |
| 底部导航栏（笔记 · ➕ · 搜索 三格） | 第 1 轮 | MD3 导航决策树：只有 2 个目的地时用顶栏动作 + 抽屉更合规 | 不恢复底栏 |
| 杂志馆亮蓝 `#0066FF` 主题 | 第 3 轮 | 改成纸白 + 藏青 `#2F4A6D`，Material 组件统一跟随 `colorScheme` | 不回退配色 |

**同时成立的规矩**：调研代理拿到的「缺失功能」清单里，凡是命中上表的，一律**跳过**，并在调研结论里写明「已按用户要求删除，不恢复」。

### 2.16 第十五轮补充：标签编辑交互 / 标签管理 / 备份版本闸门（Gitee + GitHub，换方向）

> 本轮用户诉求：继续搜 GitHub **和 Gitee** 的优秀项目，继续改软件；界面和功能都还有优化空间。
> Gitee 侧由子代理完整核实（5 个仓库，源码级）；GitHub 侧子代理**因 Token Plan 用量上限中断**，其中 AnkiDroid 的机制由我本人抓源码复核，其余如实标注未复核。

#### 一、Gitee 侧核实过的仓库（源码级）

| 仓库 | 技术栈 | 核实的文件与机制 | 可借鉴点 |
|---|---|---|---|
| [xueyuTYH/my-note](https://gitee.com/xueyuTYH/my-note) | Kotlin + Room + Paging3 + FTS5（XML View，非 Compose） | `data/dao/NoteDao.kt` 三条独立 `@Query` 对应三种排序；`data/dao/SortOrder.kt` 的 `enum class SortOrder`；`ui/activity/TagManagementActivity.kt` 里 `TagAdapter.TagViewHolder.bind()` 用 `position % colors.size` **循环取色**、TextWatcher 实时过滤、`showAddTagDialog()` | 标签列表按位置取模分配色点；标签管理页 = 搜索 + 列表 + 每项"N 篇笔记" + FAB 新建 |
| [noteplus/markor](https://gitee.com/noteplus/markor) | Java + WebView，文件型笔记（Apache-2.0） | `activity/DocumentEditAndViewFragment.java` 的 `setViewModeVisibility(show, animate)` 用 `fadeInOut` 淡入淡出切编辑/预览，`onPause` 里 `setDocumentPreviewState(path, isPreviewVisible)` **按文档记忆状态**；`util/BackupUtils.java` 的 `showBackupWriteToDialog()` / `showBackupSelectFromDialog()` 用文件浏览器选目录/选 `.json` | ① 备份是「选目录 / 选文件」而不是固定路径；② 备份范围显式列出（内容 + 偏好键）；③ 编辑/预览是一等公民且状态持久化 |
| [chowx/for-ai-markdown](https://gitee.com/chowx/for-ai-markdown) | **Kotlin + Compose**（MIT） | `ui/components/MarkdownSymbolBar.kt` 的 `data class SymbolAction(label, insertText, cursorOffset)` + `insertSymbol()` 两分支：无选区按 `cursorOffset` 定位光标，**有选区按 `insertText` 长度对半切分包围选中文本**并把选区设为被包围部分；`ui/screens/MarkdownPreviewScreen.kt` 的 `markdownColor(codeBackground = if (isDarkTheme) ...)` 代码块底色暗色另有一套 | 光标偏移 + 对称包围是 Markdown 工具栏的正确算法；代码块底色不要运行时取色 |
| [Joker-x-dev/AndroidProject-Compose](https://gitee.com/Joker-x-dev/AndroidProject-Compose) | Kotlin + Compose + Material 3 Adaptive 1.3.0（33 star） | `core/ui/adaptive/BreakpointInfo.kt` 的 `bp(xs, sm, md, lg, defaultValue)` 直接引用 `WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND`(600dp) / `WIDTH_DP_EXPANDED_LOWER_BOUND`(840dp)，只有 320dp 的 XS 是自定义；`bp()` 回退顺序为 当前断点 → 较小断点 → 较大断点 → 默认值；文档明确「适配逻辑留在 Compose UI，**不要把断点结果缓存到 ViewModel**」 | 断点用官方常量不写死；手机横屏也可能到 MD；断点是宽度不是设备 |
| [siyuan-note/siyuan](https://gitee.com/siyuan-note/siyuan) | TypeScript + Go + Electron（桌面端，806 star） | `app/src/layout/` 的 `Model.ts` / `Wnd.ts` / `resizePane.ts` / `tabDrag.ts` 构成**窗格模型**；每个布局模块都配一个 `*.test.ts`（`Model.test.ts`、`resizePane.test.ts`、`tabDrag.test.ts`） | 三栏 = 可拖拽窗格模型而非固定三列；布局模块要有成体系的单测 |

#### 二、GitHub 侧（子代理中断，我复核了 AnkiDroid）

**已复核（我本人抓源码）**：[AnkiDroid `TagsDialog`](https://raw.githubusercontent.com/ankidroid/Anki-Android/main/AnkiDroid/src/main/java/com/ichi2/anki/dialogs/tags/TagsDialog.kt)
- `enum class DialogType { EDIT_TAGS, FILTER_BY_TAG, CUSTOM_STUDY }` —— **一个对话框服务三种用途**
- `createAddTagDialog()` 里 `doAfterTextChanged` 实时调 `TagsUtil.getUniformedTag(rawTag)` 归一化后查重，重复时 `textInputLayout.error = CommonString.tag_already_exists` **并禁用确定按钮** —— 不是静默忽略
- 工具栏搜索框在 `EDIT_TAGS` 模式下 hint 变成 `CommonString.add_new_filter_tags` —— **搜索框兼新建输入框**
- `addTag()` 成功后用 snackbar 反馈（`tag_editor_add_feedback`），并自动 `tags.check(tag)` 勾选新标签
- `addTagFilter`（`InputFilter`）：标签名不允许空格，输入空格时**自动插入 `::`**（层级标签分隔符）

**代理核实但我未二次复核**（GitHub API 在本机被拦截，只有 raw 通道可用）：Anytype 的 Compose 标签选择器与 favorites 排序、Thunderbird 的 material3-adaptive `ListDetailPane`、Bitwarden 的导出完整性校验、Trilium 的 `#tag` 属性模型。

#### 三、这一轮的取舍（采纳 / 不采纳）

| 借鉴点 | 决定 | 落地 |
|---|---|---|
| 重名**实时提示**而不是静默忽略（AnkiDroid） | **采纳** | `TagEditorSheet.kt` 输入框 `isError` + `supportingText`；一串标签里只有部分重复时仍可添加没重复的那些 |
| 建议标签按**使用频次**排序（Gitee my-note） | **采纳** | `NotebookView.kt` 的 `tagSuggestions` 改为 `allTags.entries.sortedByDescending { it.value }` |
| 一次输入写多个标签（逗号分隔） | **采纳** | `TagEditorSheet.add()` 按逗号切分批量添加 |
| 标签**重命名**入口（`renameTag` 此前零 UI 调用方） | **采纳** | `AllNotesScreen.kt` 标签行加铅笔图标 + 对话框，复用 `NotebookViewModel.renameTag` |
| **备份版本闸门**：高版本备份导入低版本 App 会静默丢字段 | **采纳** | `BackupRepository.kt` 提 `BACKUP_FORMAT_VERSION` 常量，`parseBackupDataForPreview` 里版本高于当前则拒绝 |
| 标签**色点**（位置取模，Gitee my-note） | **不采纳** | 微简的视觉定位是「纸白底 + 藏青 `#2F4A6D` 唯一强调色」，彩色圆点会引入第二套色系 |
| 空格自动转 `::` 的层级标签输入（AnkiDroid） | **不采纳（留 B26）** | 微简标签还不支持层级；做的时候要一起定含 `/` 的旧标签兼容约定 |
| Markdown 符号条 + 光标偏移/对称包围（Gitee for-ai-markdown） | **候选（B42）** | 纯函数放 `util/`，可单测；但符号集合要按中文标题识别规则重算，别插坏 `###标题` |
| 编辑/预览状态按文档记忆（Markor） | **候选** | 建议先做全局值；按笔记 id 存偏好会无限增长 |
| 平板三栏（Gitee siyuan / Thunderbird） | **候选（B43），下一轮** | 先用 `BoxWithConstraints` 做「列表 + 详情同屏」的轻量版，别一上来改 NavHost；**断点判定留在 Compose UI，不进 ViewModel** |
| 备份 SHA-256 校验清单 | **候选（B38 后续）** | seedvault 的 chunk 校验思路 |

#### 四、排除项（含两个被否掉的"疑似 bug"）

- **`NoteDao.getNotesPaged` 与 `NoteSorting.sort()` 排序不一致** → **不成立**：`getNotesPaged` / `getNotesPagedSync` 在 `NoteRepository` 有封装，但**零 UI 调用方**，是死代码，列表走的是 `getAllNotes` 全量后内存排序，不存在滚动跳序
- **`WysiwygRenderer` 里硬编码了浅色底色（暗色下代码块白底黑字）** → **不成立**：全文件无 `Color(0x…)` / `Color.White` / `Color.Black` 硬编码
- Gitee 侧排除：[zkww/noteless](https://gitee.com/zkww/noteless)（Flutter + 停更两年）、[zeleven/mua](https://gitee.com/zeleven/mua)（Java + 内容陈旧）、思源笔记的多个个人 fork（5–6 年前快照）、`Joker-x-dev/CoolMallKotlin`（纯电商脚手架）、`ddonix386/dmemo`（README 是 AI 生成规范文档，不是可核实仓库）
- **技术手段排除**：Gitee 网页搜索与 `search.gitee.com` 被 WAF 验证码拦截、匿名 `search/repositories` API 返回空数组；实际可用的是 `/api/v5/repos/<o>/<r>` + `/git/trees` + `/raw`。GitHub 侧 API 在本机被拦截（连 `android/nowinandroid` 都 404），只有 `raw.githubusercontent.com` 通

### 2.17 第十六轮补充：编辑器手势 / 平板主从 / 中文输入法 / 分享导出（换方向）

> 本轮用户诉求：继续搜 GitHub + Gitee 的优秀项目，继续改软件；界面和功能都还有优化空间。
> **先验证、后加功能**：微简的平板三栏（`NotebookView.kt` 的 `isExpanded` 分支）其实早就实现了，但从未在真机跑过 ——
> 本轮把模拟器改成 1440dp + 暗色 + 1.3 倍字号，一跑就挖出真问题（见 `2.17 三）。

#### 一、GitHub 侧核实过的仓库（8 个，API 实测）

| 仓库 | 技术栈 | 星数/最后推送 | 核实的文件与机制 | 可借鉴点 |
|---|---|---|---|---|
| [mohamedrejeb/compose-rich-editor](https://github.com/mohamedrejeb/compose-rich-editor) | Kotlin / Compose (KMP) | 1867 / 2026-11-02 | `gesture/TapGestureDetector.kt` 自写 `detectTapGestures(onTap, onDoubleTap, onLongPress, consumeDown)`；`model/RichTextState.kt` 的 `handleCompositionChanged(composition: TextRange?)` 与 `tripleClickArmed`；`ui/BasicRichTextEditor.kt` 用 `snapshotFlow { state.textFieldState.composition }` 观察组合区，注释明确「**A composition can end with no text or caret change, which neither the InputTransformation nor the selection observer sees (#779)**」 | 拼音组合区（composition）是 Compose 侧唯一该抓的输入法抓手 |
| [v1tzor/TimePlanner](https://github.com/v1tzor/TimePlanner) | Kotlin / Compose | 702 / 2026-08-30 | `core/ui/.../AdaptiveListDetailPaneScaffold.kt` 的 `calculatePaneScaffoldDirective(WindowAdaptiveInfo, HingePolicy.AvoidSeparating)` + `calculateThreePaneScaffoldValue(...)` + `ListDetailPaneScaffold` + `AnimatedPane` + `focusGroup()`；`AdaptiveSupportingPaneScaffold.kt` 的 `SupportingPaneScaffold` + `rememberPaneExpansionState` + `VerticalDragHandle` | 生产级主从栏做法；**空间树栏可折叠**（正对应微简左栏）；铰链策略 |
| [element-hq/element-android](https://github.com/element-hq/element-android) | Kotlin / View+Compose | 3740 / 2026-09-25 | `vector/.../composer/ComposerEditText.kt` 覆写 `onCreateInputConnection(editorInfo)`：`InputConnectionCompat.createWrapper(...)` + `imeOptions or EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING` | 隐私输入不学习；但 Compose 的 `OutlinedTextField` 不暴露 `EditorInfo`，为一个 flag 改写成 View 性价比极低 |
| [standardnotes/app](https://github.com/standardnotes/app) | TypeScript / Web | 6699 / 2026-11-04 | `packages/web/.../Utils/NoteExportUtils.ts` 的 `getNoteFormat()`（读 `PrefKey.SuperNoteExportFormat`）、`getNoteFileName()`、`getNoteBlob()`（`text/markdown` / `text/plain` / html + MD frontmatter 开关 + PDF 页面尺寸）；`Components/NotesOptions/SuperExportModal.tsx` | 导出**格式集合**与用户可见形态；用偏好记住格式而不是每次弹向导 |
| [Automattic/Simplenote-Android](https://github.com/Automattic/Simplenote-Android) | Java / Volley 老栈 | 1918 / 2026-11-05 | `AndroidManifest.xml` 捕获矩阵：`ACTION_SEND`+`text/*` + 自研 action `com.automattic.simplenote.NEW_NOTE` + Gmail `AUTO_SEND` + 语音搜索 `SELF_NOTE`；`ShareBottomSheetDialog.java` 底部弹层（分享/发布/分享到其它 App） | 自研 action 放进 manifest 才有外部入口；分享收进底部弹层 |
| [wordpress-mobile/WordPress-Android](https://github.com/wordpress-mobile/WordPress-Android) | Kotlin / Compose | 3153 / 2026-11-06 | `SubscribersListDetailActivity.onCreate` 用 `savedInstanceState == null` 区分「首次进入」与「旋转重建」，选中项状态放 ViewModel | **旋转 vs 首次进入**要分开处理；状态入 ViewModel |
| [material-components/material-components-android](https://github.com/material-components/material-components-android) | Java | 17444 / MAINTENANCE | `MaterialContainerTransform` 共享元素转场；**已核实 master 无 `SlidingPaneLayout`** | 共享元素转场；两栏常驻时无意义，优先级低 |
| [signalapp/Signal-Android](https://github.com/signalapp/Signal-Android) | Kotlin | 29594 / 2026-11-06 | 全树 grep `BaseInputConnection|EditorInfo|InputConnection|InputMethod` → **0 命中** | **反证**：29k 星的主流 App 也不自造 InputConnection，别为「拼音友好」自造输入法层 |

#### 二、这一轮真正落地的东西（都是「验出来 / 查出来」的，不是拍脑袋加的）

| 发现 | 处理 | 文件 |
|---|---|---|
| **暗色模式下 FAB 是「浅蓝底 + 纯白图标」**，对比度约 1.9:1，远低于 WCAG AA（强调色暗色下本身就很浅） | 加 `WeijianTheme.OnAccent` 令牌（暗色用深前景 ≈ 8:1），FAB / 隐私密码页按钮 / 录音按钮统一改用 | `WeijianTheme.kt`、`NotebookView.kt`、`PrivacyPasswordScreen.kt`、`VoiceRecorderDialog.kt` |
| **平板第三栏白占半屏**，只有一行「Notes」 | 改成图标 + 引导语 + 「新建笔记」按钮 | `NotebookView.kt` |
| **旋转 / 折叠屏会丢编辑器**（`remember` 重建即丢） | `remember` → `rememberSaveable` | `NotebookView.kt` |
| **600–839dp 在列表态没有双栏**（只有编辑态有） | 补 `else if (isTablet)` 分支：列表 + 编辑器位 | `NotebookView.kt` |
| **分享进来会打断正在编辑的内容** | 建笔记但不切编辑器 | `NotebookView.kt` |
| **程序化改写正文会抹掉正在拼的拼音候选**（4 处漏了 composition 守卫） | 插块引用 / 重做 / 样式切换 / 插链接补 `composition != null` 早退 | `PageEditor.kt` |
| **只能分享图片 / PDF，没有文本分享** | 新增 `shareText`（纯文本不需要 FileProvider）+ 分享方式底部弹层（图片便签 / Markdown / 纯文本） | `NoteShareImage.kt`、`ShareOptionsSheet.kt`、`PageEditor.kt` |
| **外部 App 无法直接让微简新建笔记**（桌面快捷方式能，是因为它指定了组件；第三方发 action 打不开） | manifest 补 `com.tourisain.weijian.action.CREATE_NOTE` 的 intent-filter | `AndroidManifest.xml` |

#### 三、明确不采纳 / 排除

- **不采纳 `material3-adaptive`**（`ListDetailPaneScaffold` / `SupportingPaneScaffold`）：属新增依赖，折叠屏/分屏未实测；微简的固定分栏已能用。等真机折叠设备实测后再评估
- **不采纳自造 `InputConnection` / 自定义 IME**：Signal（29k 星）都不造，Compose 侧只需守好 `composition`
- **不采纳长按选词 / 双击选词 / 拖拽手柄自研**：正文已经是 `BasicTextField`，平台免费提供；自研手势反而会吞掉平台选区手势
- **不采纳「正文行滑动删除」**：与平台选区手势直接冲突，收益远低于成本（列表项左滑删除可另议）
- **不采纳「导出向导」多步流程**：用一次弹层选格式即可，别把极简 App 做成 Office
- **排除项**：Tusky（GitHub 上 `Tusky` org 是无关 Python 项目集合）、toggl-mobile-android（404）、mihon/mihon（仓库实为 49 星的漫画占位）、duckduckgo/Android（拉全树核实无借鉴点）、material-components 的 `SlidingPaneLayout`（master 已无）
- **用户明令删除项**：8 个低频模板、会员/付费/激活码、列表页分段控件、底部导航栏、亮蓝主题 —— 本轮全部建议均未涉及，也未提议任何回归

#### 四、Gitee 侧核实过的仓库（5 个，`git clone --filter=blob:none` 绕开 API 限流）

| 仓库 | 技术栈 | 核实的文件与机制 | 可借鉴点 |
|---|---|---|---|
| [xiaochenbian/todo](https://gitee.com/xiaochenbian/todo) | Kotlin；Compose + RemoteViews 小组件 + Room | `widget/TodoWidgetService.kt`（`RemoteViewsService`）→ `widget/TodoRemoteViewsFactory.kt`（`sealed class WidgetRow` 分派）→ `widget/TodoWidgetReceiver.kt`（`ACTION_TOGGLE_*` 路由 + `goAsync()`）→ `widget/WidgetStyleStore.kt`（SharedPreferences 存样式）；`res/layout/activity_add_todo_bar.xml` 的 `et_title` 是 `textMultiLine` + `maxLines=6` + `imeOptions=actionNext` | 列表型小组件完整链路；**小组件里不内嵌 EditText**，改用独立透明 Activity + 全宽多行输入条 |
| [tonyyang369/todo-mobile](https://gitee.com/tonyyang369/todo-mobile) | Kotlin + Compose M3 + Room | `ui/FeatureScreens.kt` 的 `NoteEditorSheet(note, onDismiss, onSave)` + `ExpandableNoteBody(expanded, previewHeight)` + 每条笔记独立的 `expandedNotes: MutableMap<String, Boolean>` + `keyboardController?.hide()`；`ui/TodoApp.kt` 的 `private enum class AppDestination` + `Scaffold` + FAB | 列表页「六行预览 + 手动展开」；编辑器用**底部面板**不抢列表焦点 |
| [openacademic/LiteNote-Offical](https://gitee.com/openacademic/LiteNote-Offical) | Kotlin + Compose(Material3 adaptive) + Room | `navigation/AdaptiveNavigationScaffold.kt` 用 `androidx.window.core.layout.WindowWidthSizeClass` 的 `isWidthAtLeastBreakpoint(840)` → `NavigationDrawer`、`(600)` → `NavigationRail`、否则 `NavigationBar`；`desktopwidget/MIUIPickCodeWidgetProvider.kt` 的 `onUpdate` + `PendingIntent.getActivities` | **反向结论更重要**：全仓 grep `TwoPane/ListDetailPaneScaffold/RowPane/screenWidthDp` **零命中** —— 中文 Android 项目做宽屏基本只做「导航形态自适应」，**没人做真正的列表-详情双栏**（微简的三栏反而是领先项） |
| [nobt/nobt-todo](https://gitee.com/nobt/nobt-todo) | TypeScript/React + Node | `src/App.tsx` 的 `getZoomShortcutIntent(event): "in"\|"out"\|"reset"\|null`、`getCardCollapseShortcutIntent(event): "collapse"\|"expand"\|null`、`isEditableTarget(target)`（`isContentEditable` ‖ `input/textarea/select`）、`shouldIgnoreSupplementShortcutTarget(target)`、`stopBrowserShortcut(event)`、`event.isComposing` 守卫；同一动作可绑多套键位（ctrlN ‖ altN ‖ ctrlAltN） | 快捷键写成**意图层**而非布尔层；**可编辑目标守卫**解决「编辑器里 Ctrl+Z 被面板抢走」；`isComposing` 守卫解决中文输入法回车误触发 —— 这三点微简 `ShortcutMap` 都缺 |
| [freework/TauriNote](https://gitee.com/freework/TauriNote) | Tauri + React + Rust（桌面） | `src/components/PopMenu/DownloadMenu.tsx` 的 `PdfExportOptions`（质量/页面大小/内容密度三组 `Radio.Group`）+ `handlePdfExport()` 的 `Modal.confirm` 两段式 | 两级导出向导：一级选格式、二级选参数 |

#### 五、Gitee 侧这一轮真正落地的东西

| 发现 | 处理 |
|---|---|
| **本轮自己写的 `shareText` 有 bug：`asMarkdown` 参数声明了却没用**，Markdown 与纯文本发出去的 MIME 都是 `text/plain`，收件 App 无法区分 | `asMarkdown` 时用 `type = "text/markdown"`，并把标题作为 `EXTRA_SUBJECT` |
| 命令面板只做布尔 `contains`，命中后按固定顺序排，搜「图」时「关系图」未必靠前 | 抽出纯函数 `util/CommandScore.kt`（前缀 > 标题包含 > 关键词包含 > 子序列），`AppCommand.score()` 调它，`SearchScreen` 按分排序（空输入时保持原顺序）+ 6 条单测 |

#### 六、Gitee 侧明确不做 / 排除

- **不做列表型小组件**（`RemoteViewsService` + 行工厂 + 刷新广播 + 布局改造）：改动面是本轮最大的，而静态小组件目前可用，优先级应排在命令面板打分之后
- **不做快捷键多套绑定**（`Map<Action, List<Shortcut>>`）：现有单测与 `label()` 签名都要跟着动，收益不抵回归成本
- **不做快捷键可编辑目标守卫**：这是行为变更（编辑器里 ⌘K 还开不开命令面板），要单独一轮做并配单测，不能顺手塞进本轮
- **排除项**：[knowshub/knows-note](https://gitee.com/knowshub/knows-note)（16 文件、只有 README，抓不到任何源码）、[MM-Q/jot](https://gitee.com/MM-Q/jot)（仓库不可公开访问）、[jackzzj/study_android_dev](https://gitee.com/jackzzj/study_android_dev)（脚手架学习项目）、[henryong/voice-notes](https://gitee.com/henryong/voice-notes)（方向与微简已有提醒重叠）、[lei_junior/mg-linker](https://gitee.com/lei_junior/mg-linker)（车况小组件，非笔记类）、[cutecuteyu/markdown-notes](https://gitee.com/cutecuteyu/markdown-notes)（Go + Web）、[WngShhng/MarkNote](https://gitee.com/WngShhng/MarkNote)（停更 6 年）、[jimyliu/miji](https://gitee.com/jimyliu/miji)（Flutter，无分享/导出实现）
- **技术手段说明**：Gitee 匿名 API `/repos` 与 `/git/trees` 限流极严（403，冷却 60s 仍复现），`/search/repositories` 恒返回 `[]`，`/explore/*` 被 WAF 拦；**唯一稳定通道是 `git clone --depth 1 --filter=blob:none --no-checkout`**

### 2.18 第十七轮补充：应用商店对标 + 同类开源（换方向：产品视角）

> 本轮用户诉求：搜 GitHub **和国内外应用商店**的同类型高质量、多用户软件；搜完要写**产品需求文档 + 改进文档**。
> 完整报告见 `docs/product/2026-11-07-competitive-research.md`；产品需求见 `docs/product/2026-11-07-weijian-prd.md`；改动排期见 `docs/product/2026-11-07-improvement-plan.md`。

#### 一、GitHub 侧新核实（5 个此前未提的高星项目）

| 仓库 | ★ | 技术栈 | 已核实的文件与机制 | 启示 |
|---|---|---|---|---|
| [usememos/memos](https://github.com/usememos/memos) | 64,335 | Go + React（自托管） | `markdown/ast/tag.go` 的 `TagNode{Tag, Source}`（**标签值与原始拼写分开存**）；`markdown/parser/tag.go` 的 `TagMatch{Start,End,Value}` + **Unicode XID_Continue** 判定（**支持中文标签**）；`core/memoexport/{reader,writer,format,path,validate}.go`；`memo_service.pb.go` 的 `Visibility{PRIVATE,PROTECTED,PUBLIC}` | ① **正文 `#tag` 解析的现成可抄实现**（B51）② 导出拆独立模块 ③ 私密性进数据模型 |
| [toeverything/AFFiNE](https://github.com/toeverything/AFFiNE) | 74,290 | Rust + TS | topics 含 `crdt`/`miro`/`notion-alternative`；画布 + 文档双形态 | 白板与文档统一；**但 CRDT 同步路线已否**，只借产品思路 |
| [appflowy-io/AppFlowy](https://github.com/appflowy-io/AppFlowy) | 78,370 | Dart + Rust | `sidebar_favorites_test.dart`（**收藏是侧栏一级入口，有专门测试**） | 一级入口 + 测试密度 |
| [hedgedoc/hedgedoc](https://github.com/hedgedoc/hedgedoc) | 7,505 | TS | topics 含 `collaboration`/`real-time` | 协作是全部价值 —— 微简不做；冲突处理思路可用于多端同步 |
| [silverbulletmd/silverbullet](https://github.com/silverbulletmd/silverbullet) | 6,476 | TS + Lua | 「Powered by Markdown and **Lua**」→ 用脚本把知识库变成可编程的 | 「可编程」是空位，但引脚本引擎对极简 App 是重武器 → **不做**，只借「一套文件 + 一个入口」 |

#### 二、应用商店侧（实测数据，非转述）

- **通道**：App Store 商品页 / 评论 RSS / iTunes lookup / 应用宝 **均可用**；**Google Play / 小米 / 酷安 / appbrain / apkpure 本机不可达**（region=cn 疑似不可达），因此**本轮不含任何经 Play 核实的一手下载量**
- **真实量级**：有道云笔记 应用宝 **2,194 万次** / 4.67；印象笔记 应用宝 137 万次 / 4.55、**iOS 仅 3.64**（付费反弹教科书）；滴答清单 4.88/149,423；极简待办 4.87/116,990；flomo 4.93/52,970；幕布 iOS 4.86/252,203、应用宝 86 万次；思源 应用宝 3,885 次
- **定价**：滴答清单 ¥16/¥168、flomo ¥99、有道云 月 18 / 年 198、Anki 买断 ¥168、记事本一次性买断 → **同类普遍「订阅锁核心功能」**
- **停滞样本**：Simplenote 4.83/1,293（2024-11 后未更新）、Logseq 4.38/265（2024-04 后未更新）→ ⚠️ **纯 Markdown 工具若无生态/同步，评分会停在数百**

#### 三、这一轮对方案的影响

1. **B47 升级为 P0**：列表页正文可展开 —— 高分同类里「快速捕获 + 回顾」是留存闭环
2. **B48 升级为 P0**：中文输入可靠性（不吞字 / 不抢焦点 / 删字不延迟）—— 有道云/Obsidian/幕布/Notion 的用户投诉最集中，**国产 App 的空白区**
3. **新增 B54：「数据绝对不丢」升级为产品承诺** —— Notability 文件夹全丢、Goodnotes 备份仍丢、自由笔记卸载不保存、印象笔记收费后无法导出；微简的备份/恢复/版本 diff 应做成对外可见的承诺（PRD R13）
4. **新增 B55：每日回顾 / 时间线** —— 思源/Anytype/Day One/flomo/吾记/Memos 都有，是行业标准入口（PRD R3）
5. **明确不做**：云同步 / 协作 / 桌面端客户端 / 闪卡 SRS / 云端 AI —— 记录需求但不在本产品定位内（PRD R16 写明 WebDAV/文件夹同步为替代路径）

### 2.19 第十九轮补充：应用商店实测 + 源码级打分与导入（换方向：数据视角）

> 本轮用户诉求：继续搜 GitHub **和国内外应用商店**的同类型高质量、多用户软件；继续改界面；搜完写产品需求与改进文档。
> 完整报告见 `docs/product/2026-11-07-competitive-research-v2.md`；PRD 见 `docs/product/2026-11-07-weijian-prd-v2.md`；排期见 `docs/product/2026-11-07-improvement-plan-v2.md`。

#### 一、渠道突破（本轮新发现，之前的抓取方式已失效）

| 通道 | 之前 | 本轮可用形态 |
|---|---|---|
| 应用宝 | `sj.qq.com/appdetail/<包名>` 返回 SPA 推荐流 | `android.myapp.com/myapp/detail.htm?apkName=<包名>&apkCode=<码>` → 301 → `sj.qq.com/myapp/detail.htm?...`；字段在 `GameDetailPCHeader_name/score/downloadNumber` 三个 class 里；包名可从 `sj.qq.com/topic/<id>` 页面的 `/appdetail/<包名>` 反查 |
| App Store | lookup 需准确 trackId，常失败 | `itunes.apple.com/search?term=…&country=cn&entity=software&limit=3`（search 比 lookup 好用） |
| GitHub 源码 | raw.githubusercontent.com 本机超时 | `api.github.com/repos/<owner>/<repo>/contents/<path>`（base64 解码，同原文） |

#### 二、腾讯应用宝实测（Android 中国区 · 备忘录/笔记类目）

| 应用 | 评分 | 下载量 | 包名 |
|---|---|---|---|
| 自由笔记 | **4.8** | 15.5 万 | `com.freenotes.freenotes` |
| 滴答清单 | **4.8** | 140.0 万 | `cn.ticktick.task` |
| 有道云笔记 | 4.7 | **2194.8 万** | `com.youdao.note` |
| 指尖笔记 | 4.7 | 4823 | `com.zhijianzhuoyue.timenote` |
| Notein 一笔记 | 4.6 | 4.8 万 | `com.orion.notein` |
| 印象笔记 | 4.5 | 137.6 万 | `com.yinxiang` |
| 千本笔记 | 4.0 | 35.1 万 | `com.topstack.kilonotes.pad` |
| 云记 | 3.9 | 25.2 万 | `com.jideos.jnotes` |
| 享做笔记 | 3.5 | 27.6 万 | `com.newskyer.draw` |
| OneNote | **3.1** | **2982.1 万** | `com.microsoft.office.onenote` |
| OK 笔记 | **1.5** | 1010 | `com.noah.oknotes` |

**三条硬结论：**

1. **评分与下载量几乎不相关**（OneNote 2982 万 / 3.1 分；指尖笔记 4823 / 4.7 分）→ 微简**不追量追分**，减法是产品力
2. **OneNote 是「功能债」教科书**：装机量最大、评分垫底 → 反向论证微简「打开就写 + 一个强调色」
3. **「丢失」是类目头号恐惧**：有道云 2194.8 万下载，评论第 1 条是「丢失了8篇笔记…要不是今天复盘最近这8天的笔记」→ **B59 升为 P1**

#### 三、App Store 中国区实测（iTunes search API）

flomo 4.931/52,970 ｜ 番茄 ToDo 4.906/**942,584** ｜ 吾记 4.887/377,390 ｜ 滴答清单 4.876/149,423 ｜ 幕布 4.859/252,203 ｜ Microsoft To Do 4.835 ｜ OneNote 4.807/458,858 ｜ 小日常 4.781/552,558 ｜ Notion 4.706/21,373 ｜ 有道云 4.694/66,517 ｜ Obsidian 4.366/1,131 ｜ **印象笔记 3.639**/18,592 ｜ WorkBuddy 3.356

**印象笔记 iOS 3.639 vs Android 4.5 —— 跨端差 0.86 分**：跨端一致性是**可被用户打分的产品指标** → 新增常设约束（四态验证：手机/平板/暗色/1.3 倍字号）。

#### 四、GitHub 源码级核实（5 个新仓库）

| 仓库 | ★ | 语言/许可 | 最后推送 | 已核实的文件与机制 |
|---|---|---|---|---|
| [codexu/note-gen](https://github.com/codexu/note-gen) | 12,987 | TS + Rust / GPL-3.0 | 2026-11-04 | `src-tauri/src/` 52 个模块；**`notion_import.rs`**（9,130 字节：`MAX_NESTED_DEPTH=3` / `MAX_EXTRACTED_BYTES=1GB` / `strip_notion_id` 剥 32 位 hex 块 ID / `rewrite_markdown_links` 重写失效链接）；**`fuzzy_search.rs`**（3,887 字节：`SkimMatcherV2.fuzzy_indices` + **归一化打分** `score / pattern_length` + 返回命中 `indices` 供高亮）；`system_trash.rs`（移动端明确返回「不支持」）；`quick_record.rs` / `backup_manager.rs` / `cloud_folder_sync.rs` / `document_parser.rs` |
| [massCodeIO/massCode](https://github.com/massCodeIO/massCode) | 7,097 | TS / AGPL-3.0 | 2026-11-02 | `components/command-palette/`（CommandPalette.vue 51,778 字节）与 `components/content-search/` **分离** |
| [glushchenko/fsnotes](https://github.com/glushchenko/fsnotes) | 7,566 | Swift / MIT | 2026-11-02 | 文件夹即结构，不建数据库层 |
| [standardnotes/app](https://github.com/standardnotes/app) | 6,703 | TS / AGPL-3.0 | 2026-11-04 | 2016 年创建、10 年维护；端到端加密 + **数据可携性**是产品承诺 |
| [notable/notable](https://github.com/notable/notable) | 23,483 | — / **无许可** | **2024-06-21** | ⚠️ **停滞样本**：2.5 年未更新、732 个未关闭 issue、无 LICENSE → 护城河不是功能，是**维护** |

#### 五、这一轮对方案的影响

1. **B56 列表型桌面小组件**（原 B49 升级）：同类把小组件当留存核心（朝暮计划 309.9 万下载）；但**必须用 RemoteViewsService**（Binder 事务上限），不能 onUpdate 里全量铺
2. **B57 导入向导**（原 B50 升级）：note-gen 专门写 9KB 导入清洗（限深/限量/洗名/重写链接）→ 微简按同样的骨架做，且**默认合并不覆盖**
3. **B58 搜索相关度排序**：note-gen 的**归一化打分**（除以查询长度）→ 微简原有 rank 只看整串，多词查询会全部落底；抽出 `util/SearchRelevance` 纯函数
4. **B59 「多久没备份」**：比「有几份备份」更能唤起行动（应用宝评论头号是「丢了」）
5. **B60 永久免费承诺**：印象笔记 3.639、WorkBuddy 3.356 → 收费与 AI 化是这赛道评分杀手；承诺必须**看得见**
6. **明确不做**：Notion 专用导入解析、`fuzzy_matcher`/SkimMatcherV2（Rust 跨语言边界不值当）、AI 摘要/写作（与永久免费冲突）、云同步

#### 六、实机验证踩到的三个坑（RemoteViews 的硬限制，踩过才知道）

B56 的列表型小组件在模拟器上第一次跑出来是 **「Problem loading widget」**，三次排查才通：

| 坑 | 现象 | 根因 | 解法 |
|---|---|---|---|
| **1. `<View>` 不能 inflate** | `Error inflating class android.view.View`（布局第 65 行） | RemoteViews 只支持有限几种标签，`<View>` 不在其中 | 用空 `<TextView android:text=""` 代替分隔线 |
| **2. `paddingVertical` 不支持** | 同上 | 该属性 API 26+ 才有，RemoteViews inflate 器不认 | 拆成 `paddingTop` / `paddingBottom` |
| **3. 行点击不转发** | 小组件显示正常，但点条目没反应 | 给行挂 `setOnClickPendingIntent` 不会被 ListView 转发 | 改用官方集合型机制：**ListView 挂 `setPendingIntentTemplate`（必须 `FLAG_MUTABLE`）+ 每行 `setOnClickFillInIntent`（挂在具体子 View 上）**；模板 Intent 必须带 `data` URI，否则 extras 被忽略 |

另外两个 API 细节（从 `android.jar` 里挖出来的，比查文档快）：
- `RemoteViews` / `RemoteViewsService` 在 **`android.widget`** 包，**不在** `android.appwidget`（后者只有 `AppWidgetManager` / `AppWidgetProvider`）
- 没有 `Intent.EXTRA_FILL_IN_INTENT` 这个常量 —— fill-in 的 extras 是**平铺合并进最终 Intent**，Activity 侧直接 `getStringExtra` 即可

**宿主进程取数**：小组件的 `RemoteViewsFactory` 跑在应用进程里（Hilt 可用），用 `EntryPointAccessors.fromApplication` 拿 `NoteRepository` / `UserRepository` —— 与 `BackupWorker` 同一套模式，不需要另起 DI。

#### 七、版本号会被构建脚本自动 +1（多轮打包要留意）

`build.gradle.kts` 在**每次成功的 release 构建后**把 `version.properties` 里的
`VERSION_CODE` +1、`VERSION_NAME` 递进一个小版本。

**后果**：一轮里如果因为修 bug 重打了多次包，APK 的版本号会连跳好几号
（本轮打了 4 次 → 从 2.0.588 跳到 2.0.591），与发布说明、PRD、投放目录里的版本对不上。

**对策**：
1. 每轮**先定好发布版本号**（本轮 = 2.0.588），发布说明与文档都按它写
2. 修完 bug 重打包后，若版本已跳号 → **把 `version.properties` 改回目标版本再打一次**
3. 出包前用 `aapt2 dump badging` 核对 APK 里的 `versionName` / `versionCode`，
   与 `update.json` 里的 `latestVersionCode` 对齐

#### 八、Compose 1.6.8 的键盘 API 边界（第 20 轮踩坑）

想在编辑页搜索框里用 ↓ 键跳下一个命中，第一版写成了：

```kotlin
.onPreviewKeyEvent { event ->
    if (!event.isKeyDown) return@onPreviewKeyEvent false
    when (event.key) { Key.DirectionDown -> ... }
}
```

编译报「Unresolved reference: isKeyDown / onPreviewKeyEvent」。查下来是 **Compose BOM 2024.06.00（= compose-ui 1.6.8）没有这两个 modifier 扩展**：
`compose.ui` 的 common artifact 里只有 `Key` / `KeyEvent` / `KeyEventType` 这几个类。

**本项目可用的写法**（与 PageEditor 既有快捷键处理一致）：

```kotlin
.onKeyEvent { event ->
    if (event.type != KeyEventType.KeyDown) return@onKeyEvent false
    when (event.key) {
        Key.DirectionDown -> { onNext(); true }
        Key.DirectionUp   -> { onPrev(); true }
        else -> false
    }
}
```

另一个坑：`androidx.compose.runtime.onDispose` 这个**顶层导入**在 1.6.8 里解析不到，
但 `DisposableEffect { onDispose { … } }` 里的 `onDispose` 是 `DisposableEffectScope` 的**成员**，
不需要顶层导入 —— 加了反而报未解析。

**结论**：Compose 的 modifier 扩展跨 artifact，用之前先在**本项目现有代码**里搜同款用法，别凭记忆写。

### 2.20 第二十一轮补充：富文本编辑器可行性实测 + CommonMark 解析层（换方向：数据安全优先）

用户拍板「富文本编辑器要做，Markdown 那套全部删掉」，方案见 `docs/product/2026-11-08-rich-text-editor-plan.md`。
实施时用**可复现的探针**（JVM 单测跑 `setMarkdown() → toMarkdown()` 往返 + fernflower 反编译对照）实测后发现：

**`compose-rich-editor` 任何版本都会静默删掉微简正文的一半内容。**

| 微简的写法 | rc05 往返后的结果 |
|---|---|
| `## 二级标题` / `### 三级标题` | 塌成加粗段落（`** 二级标题**`） |
| `- [ ] 待办` | 勾选框没了（`- 待办`） |
| `> 引用` | 引用标记没了 |
| ```` 代码块 ```` | 整段没了 |
| `---` 分隔线 | 没了 |
| 表格 | 结构没了，散成两行 |
| `<u>下划线</u>` | 没了 |

根因（反编译 `RichTextStateMarkdownParser`）：它认的块类型全集只有 9 个（`ATX_1..6` + 有序/无序列表 + LIST_ITEM），
段落模型只有 `DefaultParagraph / UnorderedList / OrderedList` —— **富文本模型里没有表格、引用、代码块这种段落**。
对照 1.0.0 与 1.2.1（最新），`markdownBlockElements` 集合**完全一致** → 升 Kotlin 到 2.4 也救不了。
HTML 存储路线同样救不了（`RichTextStateHtmlParser` 也只把 `ul/ol` 映射成段落类型，`<table>` 同样被拍平）。

**处置**：回退富文本改造（`PageEditor.kt` / `NotebookView.kt` 恢复 2.0.588 发布态，移除 `compose-rich-editor` 依赖；
顺带把 Compose 从被顶到 1.7.0 降回 1.6.8，与前 20 轮一致）。**富文本怎么做交回用户拍板**（三条路线见 feasibility 文档）。

本轮仍然交付了不空转的部分：

| 项 | 内容 |
|---|---|
| **B** | `MarkdownBoundaryTest.kt` —— 13 条对照 CommonMark 的边界单测（转义、行内代码、嵌套列表、空引用、标题层级、表格转义竖线） |
| **C** | `MarkdownLineParser.plainText()` 改走 **CommonMark 解析层**（`org.jetbrains:markdown:0.7.0`，GFM 方言）：转义、行内代码、链接、图片 alt、表格单元格全部按 CommonMark 语义处理，替掉自研正则；微简的扩展（双链 `[[笔记]]`、待办 `- [ ]`）打补丁补回来 |
| **修掉的 bug** | ① 摘要里「这是 \\*字面量\\*」被剥成「这是 \\字面量\\」；② 表格单元格里「a \\| b」被当成两格 |
| **文档** | 新增 `docs/product/2026-11-08-rich-text-feasibility.md`（实测数据 + 三条路线） |

**踩坑（intellij-markdown 0.7.0）**：

- `getTextInNode` 是**扩展函数**：Kotlin 侧要 `import org.intellij.markdown.ast.getTextInNode` 后写 `node.getTextInNode(source)`；
  写 `ASTUtilKt.getTextInNode(...)` 编译不过（那是 JVM 门面类）。
- **空格是独立的 token**（`MarkdownTokenTypes.WHITE_SPACE`），不收它的话「**粗** 文字」会粘成「粗文字」。
- 转义字符在 AST 里**保留反斜杠**（渲染器才去掉），所以取完文本还要自己按 CommonMark 规则解一次转义。
- `[[笔记]]` 会被当成**快捷引用链接**（方括号被吃掉、别名留下），所以双链要在解析**之前**先替换掉。
- 表格单元格的子节点就是单元格本身：`GFMElementTypes.HEADER / ROW` 的 children 逐个拼空格即可。
- 微简的依赖解析里 `org.jetbrains:markdown` 只有 jvm 变体（会带 `it.unimi.dsi:fastutil-core`），Kotlin 1.9.22 编译目标兼容。

**下一轮**：等用户拍板富文本路线（自研内核 / 混合 / 接受降级），先做 B43（平板三栏轻量版）。

### 2.21 第二十二轮补充：Markdown 交给库 + jotsy 功能融合（换方向：不自研、不做富文本）

用户指令：**用 GitHub 上成熟的 md 项目和依赖，别自己研发，也不要富文本了**；
同时**把 jotsy（https://github.com/CikeSeven/jotsy）的功能融合进微简**，缺的都补上，但要适配。

#### 2.21.1 md 库选型（实测，不是看文档猜的）

| 库 | 用途 | kotlin-stdlib | 结论 |
|---|---|---|---|
| `org.jetbrains:markdown:0.7.0` | CommonMark+GFM **解析器** | 1.9.22 | ✅ **已在 classpath，零新增依赖** |
| `com.mikepenz:multiplatform-markdown-renderer`（★1.1k） | Compose 渲染器 | 0.20.0 起 **2.0.0** | ❌ 要 Kotlin 2.x |
| `com.halilibo.compose-richtext` | CommonMark→AnnotatedString + Compose UI | 1.0.0-alpha02 要 **2.0.21** | ❌ 要 Kotlin 2.x |
| `ru.noties:markwon`（★9k） | Android View 系渲染 | — | ⚠️ 2024-04 停更 + 与纯 Compose 冲突 |
| `com.vladsch.flexmark:flexmark`（★2k） | Java CommonMark+GFM 解析器 | Java 8 | ✅ 可用，但比 intellij-markdown 大 |

**实测发现（决定了落点）**：CommonMark 的**表格必须文档级上下文**才能识别 ——
单独一行 `| a | b |` 在 AST 里是 PARAGRAPH，不是 TABLE。
所以「把行级判定换成 AST」在微简这儿收益很小（判定总共才 70 行，且承载微简方言：待办 / 表格 / 空项 / 只认 1–3 级标题）；
**真正该交给库的是渲染层**（自研 332 + 500 行），而它的前置是 **Kotlin 1.9 → 2.0 的工具链升级**（批次 D0）。

#### 2.21.2 jotsy 对标的结论

- **许可边界**：jotsy 是 **GPL-3.0**，微简是**闭源专有** → 不复制、不移植它的任何代码与素材，
  只做**功能对标**（功能不受版权保护），实现全部用微简自己的 Kotlin/Compose/Room 重写。
- **定位差**：jotsy 是日记（时间维度强、知识维度弱），微简是知识库（知识维度强、时间维度弱）。
  → 新功能一律作为**笔记的可选维度**或**时间维度的视图**，不把微简变成日记 App，不动「数据是纯文本 md」这条根本。
- 61 项功能逐条对标 → 批次 **D0–D7**（详见 `docs/product/2026-11-08-jotsy-feature-mapping.md`）。
- 不采纳：80 种主题色（微简是纸白 + 藏青单一强调色，用户定的规范）。

#### 2.21.3 本轮落地（D1 回顾页）

| 改动 | 落点 |
|---|---|
| **连续记录天数**（今天没写不算断，从昨天起算） | `util/NoteReview.streak()` + 回顾页统计卡 |
| **那年今日**（往年同月同日的笔记） | `util/NoteReview.onThisDay()` + 回顾页新区块 |
| **阅读时长 / 段落数 / 图片数** | `util/NoteReview.readingMinutes() / paragraphCount() / imageCount()` |
| 文案三语同步（中文 / English / Français） | `values/values-en/values-fr` |
| 9 条新单测（连续天数、断签、跨年、2/29、阅读时长取整…） | `util/NoteReviewTest` |

**踩坑**：`SimpleDateFormat` 的年份/日期口径要用**本地时区**；连续天数不能用「年内第几天」做 key
（跨年会对不上），要用「本地自然日序号」= `floorDiv(ts + 时区偏移, 一天毫秒)`。

### 2.22 第二十三轮补充：笔记封面（借鉴 jotsy 的「设为封面」，其它不做）

用户指令：jotsy 里「笔记配封面」这个设计值得借鉴，其他的（心情、瀑布流、日历…）不用管。

**为什么只借封面**：jotsy 的封面是「日记卡片 + 详情页头图」的组合，而微简的列表是**纯文本行**（不是卡片）。
整套卡片风格搬过来会推翻微简的列表形态 → 只借「封面图」这个概念，样式仍走纸白 + 藏青。

| 位置 | 做法 |
|---|---|
| 编辑页 | 标题**上方**显示头图：满宽、190dp、裁剪填充、下两角 16dp 圆角 |
| 编辑页入口 | 顶栏「⋯」→「封面」→ 底部面板：**从相册选 / 用正文里已有的图片 / 移除封面** |
| 列表行 | 右侧 46dp 圆角缩略图（**只有配了封面的笔记才有**，不改变纯文本列表的整体节奏） |

**实现落点**：

| 层 | 改动 |
|---|---|
| 数据 | `notes.cover_uri` + `note_revisions.cover_uri`（都可空）；迁移 **95 → 96**，两条 `ALTER TABLE ... ADD COLUMN cover_uri TEXT`（不动已有数据） |
| 版本历史 | 修订快照带上封面 → 回滚到旧版本时封面一起回来 |
| 备份 | `BackupData` 存的就是 `NoteEntity` 全量（Gson）→ 封面跟着备份走，换设备也在 |
| 纯逻辑 | `util/NoteCover.imageUris()`：正文里的 Markdown 图片可直接当封面，不用把同一张图存两遍 |

**踩坑**：

- **Room 加列必须同时做三件事**：改实体 + 升版本号 + 写迁移。少一条，老用户的库就升不上去
  （`fallbackToDestructiveMigration()` 会直接把整库清空）→ 加了 `NoteCoverSchemaTest` 做源码级守卫。
- 新列要**可空**（`TEXT`），不要 `NOT NULL DEFAULT ''`：后者会顺带把老行重写一遍。
- 新写的 `.kt` 别带 UTF-8 BOM（Gradle 的 init 脚本会直接报 `Unexpected character: '?'`）—— 写完统一剥一下。

**没做的**（用户说「其他的不用管」）：jotsy 的卡片 8 种风格、详情页 8 种预设、80 种主题色、封面位置/比例的自定义项 ——
微简只做「一张封面图 + 两处展示」。

### 2.24 第二十四轮补充：外观定制（卡片风格 / 详情页预设 / 主题色 / 封面位置）

用户指令：jotsy 的卡片 8 种风格、详情页预设、主题色、封面位置自定义都要做，**在笔记本页面**配置。

**实现落点**：

| 层 | 做法 |
|---|---|
| 模型 | `util/Appearance.kt`：卡片风格与详情页预设**不是 8 份各画一遍的布局**，而是几个「旋钮」的组合（标题多大 / 摘要几行 / 要不要色条 / 纸片底色 / 封面多大 / 衬线还是无衬线 / 标题居不居中 / 正文行距 / 窄不窄 / 纸张底纹）→ 8 种风格 = 8 组不同的旋钮值 |
| 全局状态 | `presentation/notebook/AppearanceState.kt`：跟 `WeijianTheme` 同一个套路（全局外观放全局对象），页面直接读 —— **不用把四个设置从 View 一路传到列表每一层** |
| 存储 | DataStore 四个键（卡片风格 / 详情页预设 / 封面位置 / 主题色），跟着备份走 |
| 入口 | **笔记本页面底部**的「外观定制」→ 底部面板，四段：卡片风格 / 详情页样式 / 封面位置 / 主题色 |
| 主题色 | 12 色系 × 4 档 = 48 个色块；浅色模式用同色系的明档、深色模式用暗档自动配（默认藏青第 3 档 = `#2F4A6D` 不变） |

**踩坑**：

- 全局外观**别用参数往下传**（AllNotesScreen → AllNotesList → NoteRow → NotebookNotesList 四层）→ 用全局状态对象。
- 主题色要**同时给浅色 / 深色两套值**：只存一个色值的话，深色模式底色深、强调色不够亮会掉到 3:1 以下。
- Android 的 string 里法语撇号要转义 `\'`。

**没做的**：jotsy 的「保存成我的样式 / 样式码分享」（那是它的样式市场，微简不做社交）。

### 2.25 第二十五轮补充：外观定制与封面的两个「没反应」（用户实测反馈）

用户在真机上点了两处都说「没反应」。**两个根因完全不同**，分别修：

#### ① 外观定制（在笔记本页面改卡片风格，页面毫无变化）

**根因不是状态没写进去**（状态写了、笔记行也确实变了），而是**改的地方和生效的地方不是同一屏**：
卡片风格原本只作用在**笔记行**（`NoteRow`），而用户在**笔记本页面**看到的是**笔记本行** —— 那一屏根本不受卡片风格管，
所以「在笔记本页面改卡片风格」当场看不到任何反应。

顺带发现两个连带问题：
- 笔记本为 0 时（空状态）根本没有「外观定制」入口 → 新用户摸不到
- `showMeta`（藏元信息）这个旋钮**漏接了**：紧凑 / 极简风格仍然显示日期那一行

**修法**：笔记本行也套用同一套卡片风格（行距 / 纸片底色 / 标题粗细字号 / 笔记数），空状态补上入口，
`showMeta` 补接。→ 改完当场就能看到变化。

#### ② 编辑页加封面（写进库了，界面看不见）

**根因**：`_selectedPage` 是**打开笔记时取的一次快照**（只有 `selectPage()` 时才刷新）。
封面是笔记级字段，`updateNoteCover` 写进库了，但编辑器读的 `note.coverUri` 还是旧快照里的 null → 永远看不见。

**修法**：写库成功后回写 `_selectedPage`（和收藏 / 标签 / 标题保存走的是同一条路，那三处本来就有回写，封面这条漏了）。

**教训**：笔记级字段（收藏 / 标签 / 封面 / 提醒）改完都要回写 `_selectedPage` ——
否则「写进库了但界面不动」，而且**只在真机上才暴露**（单测测不到，编译也测不到）。

#### 这轮的验证方式

模拟器 + uiautomator 抓 UI 树（`adb shell uiautomator dump`）逐屏核对：
切风格后比对行坐标与可见文本、选封面后确认编辑器标题上方出现 `desc="Cover"` 的 ImageView。

**踩坑**：模拟器的 DocumentsUI（系统选图器）点不动 —— 项目里早先记过这个怪癖；
改用「分享接收一篇带图片的笔记 → 用正文里的图片当封面」这条路径完成验证。

### 2.26 第二十六轮补充：顶栏瘦身 + 搜索进抽屉 + 删 FAB + 删备份横幅 + 设置项收紧

用户一次提了 5 处 UI 调整，都属于「入口/密度」问题：

| # | 改动 | 说明 |
|---|---|---|
| 1 | **删掉首页的「好久没备份了」横幅** | 连带删掉 `backupStale` 状态链（VM 的 flow + 刷新调用 + 参数）与两条文案；备份新鲜度仍在备份页里写着 |
| 2 | **设置里的条目按侧边栏的样式收紧** | 图标圆底 38→26dp、图标 20→15dp、行内间距 14→10dp、行高 14→2dp、组间距 16→8dp、左右留白 16→12dp |
| 3 | **顶栏的软件名删掉** | 品牌在空间抽屉里，顶栏只留位置类动作 |
| 4 | **顶栏搜索按钮删掉，抽屉里的搜索按钮接管** | 抽屉里那个搜索图标原本是摆设（onClick 只做了一次没意义的 `onSegmentSelect`）→ 现在真的开搜索 |
| 5 | **首页右下角的 FAB 删掉** | 列表底部有「新建笔记」行、顶部有快速记录条，入口不缺 |

**教训**：图标按钮的 onClick 要么真做事、要么别放 —— 抽屉里那个「搜索」图标挂了很久，
顶栏的搜索一撤，用户就没有能搜的地方了。**顶栏删一个入口时，先确认它的功能在别处接住了**。

### 2.27 第二十七轮补充：首页顶栏取消（导航收进空间抽屉）

用户把首页的顶栏整个取消了，导航重新分层：

| 位置 | 内容 |
|---|---|
| 左下角 | 空间抽屉按钮（原来的顶栏菜单按钮挪过来的） |
| 抽屉标题行 | 排序 / 搜索 / 设置三个按钮 |
| 抽屉列表 | 全部 / 今日 / 笔记本 / 标签 / 回顾 / 收藏 / 私密 / 回收站 / 关系图 / 属性筛选 |
| 首页顶部 | 两枚快捷按钮：**笔记本**、**回收站**（竖排） |

**顺带删掉的**：顶栏的快速记录条（「记点什么…（首行作标题，可多行）」）、顶栏的软件名与搜索按钮、上一轮删掉的右下角 FAB。新建笔记的入口只剩：列表底部的「新建笔记」行 + 命令面板（Ctrl+N）。

**为什么排序也要搬进抽屉**：顶栏删掉后排序按钮没有落脚点，而它是列表级动作 —— 放进抽屉的标题行，和搜索、设置并排，都是「作用于当前列表」的动作。

### 2.28 第二十八轮补充：编辑页底部配色 + 菜单重排 + 工具栏与格式面板对调

| 改动 | 说明 |
|---|---|
| **底部颜色统一** | 底部面板原来在 `windowInsetsPadding` 之外，导航栏那条露的是页面底色（`#FBFAF8`），和面板的白（`#FFFFFF`）不是一回事 → 把 inset 挪进 Surface 内部、底部两角改直角，面板一直铺到屏幕底 |
| **「⋯」菜单重排** | 常用在前（专注 / 收藏 / 标签 / 封面 / 提醒 / 分享 / 历史 / 锁定），**删除永远最后**；「导出 Markdown」移出菜单、进了分享面板（改名「导出 Markdown 文件」） |
| **工具栏 ⇄ 格式面板对调** | 工具栏四格：B/I/U/链接 → **待办清单 / 删除线 / 语音 / 图片**；格式面板：去掉标题 / 列表 / 待办 / 删除线，收进 B/I/U/链接 → 仍是 9 格 3×3 |
| **系统底色统一** | `themes.xml` 里 `windowBackground` / `navigationBarColor` / `statusBarColor` / `windowSplashScreenBackground` 还写着旧「杂志馆」的 `#F4EFE6`（夜间 `#211E19`），与现在的纸白 `#FBFAF8`（夜间 `#16161A`）不是一回事 → 冷启动闪色、编辑页最底那条也对不上 → 一并改掉 |
| **语音 / 图片进编辑器** | 录音不再新建笔记、而是录给当前这篇（复用 `VoiceRecorderDialog` 的 `pendingVoiceNoteId ?: selectedPage` 目标解析）；图片复用 `attachmentImagePicker` 存进当前笔记的附件 |

**坑**：编辑器面板的 inset 放在 Surface 外面，底部必然露一条页面底色 —— 「面板是纸片」和「面板铺到屏幕底」这两个目标只能选一个，要铺到屏幕底就不能在底部留圆角。

### 2.29 第二十九轮补充：属性功能下线 + 提醒自定义时间 + 私密笔记每次都输密码

| 改动 | 说明 |
|---|---|
| **侧边栏删「关系图」「按属性筛选」** | 关系图仍可从命令面板 `CommandIds.GRAPH` 进入，功能没丢；属性筛选整个功能下线 |
| **编辑页删「属性」按钮** | `EditorStatusBar` 里那枚齿轮（Tune）图标移除；`PropertySheet` / `PropertyFilterSheet` / `util.PropertyFilter` 及其单测一并删除 |
| **属性数据层保留** | `note_properties` 表、`NotePropertyEntity` / DAO / `NotePropertyRepository`、备份里的 `properties` 字段全部不动（用户已有的属性不丢）；模板 frontmatter 仍能把属性写进库 |
| **提醒支持自定义时间** | `ReminderPickerSheet` 加一行「自定义时间…」→ 平台 `DatePickerDialog` + `TimePickerDialog`（不自己造日历控件）；时刻计算下沉到 `ReminderSchedule.customTarget` |
| **私密笔记每次进入都要输密码** | 去掉 `NotebookView.unlockedPageIds`（原本验证一次就整个会话免密）|

**提醒时刻的过去值**：用户选的时间若已经过去，`ReminderSchedule.customTarget` 顺延到该钟点的下一个未来时刻 ——
`ReminderManager.scheduleReminder` 里 `time <= now` 是直接返回的，不顺延就会「设了提醒永远不响」。

**删一个功能要连带看清楚它留下的东西**：属性 UI 下线后，属性数据仍在库里（备份要带），
但筛选、面板、相关字符串与那条「删除附件」按钮上写错的「删除属性」无障碍文案都要一起收拾干净。

### 2.30 第三十轮补充：笔记本配色 + 顶栏齿轮 + 语音图片真接线 + 手写白板瘦身

| 改动 | 说明 |
|---|---|
| **笔记本菜单（重命名 + 换色）** | 「⋯」从「只改名」变成「笔记本设置」：名字输入框 + 12 色色板同层解决，颜色写进已有的 `note_categories.color`（抽屉里的点同步变色） |
| **编辑页顶栏齿轮** | 原来在底部状态栏的齿轮挪到顶栏，点它收起顶栏（`topBarHidden`）；收起后底栏补一枚同款齿轮点回来，旁边再加一枚返回箭头 —— 顶栏没了，返回不能跟着没 |
| **语音 / 图片真接线** | 上一轮把这两枚按钮放到底部工具栏，却没把回调接上（编译器一直在报 `editorRecordAudioLauncher` 未使用）→ 现在 `onRecordVoice` / `onInsertImage` 真的传进 `PageEditor` |
| **手写页瘦身成白板** | 底部只留「笔的颜色」「橡皮擦」两枚带文字的按钮；粗细点、5 个常用色、横滑色板全删，笔触粗细定为常量 6f、橡皮 14f |
| **顺手修 bug：`onSetCover` 被注释吞掉** | 上一轮往 `PageEditor(...)` 加参数时，注释和 `onSetCover = {...}` 挤在同一行 → 封面功能整体失效（编译能过，因为参数有默认值）。**注释后面别跟代码。** |

**两个入口都叫「⋯」但含义不同**：笔记本行的「⋯」是「这本本子怎么改」，编辑页的「⋯」是「这篇笔记能做什么」——
前者收成设置弹层（名字 + 颜色），后者保持动作菜单（专注 / 收藏 / 标签 / 封面 / 提醒 / 分享 / 历史 / 锁定 / 删除）。

**白板的价值在于少**：手写页原来底部横着 5 个色点 + 调色盘入口 + 橡皮擦 + 3 个粗细点 + 3 个擦除尺寸点，
一屏十几个圆点，找「我要画」变成找按钮。收成两枚带文字的按钮后，闭着眼睛也知道按哪边。

**实机截图抓到一个真 bug**：白板底部那两枚按钮一开始压在系统导航栏底下（手写页只加了 `statusBarsPadding`，
没加 `navigationBarsPadding`），按钮的下半截被导航条盖住 → 补上导航栏内边距。
**截图能看见的问题，编译器看不见** —— 纯图标的小圆点被盖住不明显，换成带文字的按钮立刻暴露。

**第二个截图 bug**：调色盘每行放 6 个色点，第 6 个被弹窗裁掉一半 → 改成每行 5 个（5×44dp + 4×12dp ≈ 268dp，弹窗内宽约 300dp）。

**实机验证（emulator-5554，2.0.600）**：笔记本「⋯」→ 设置弹层（名字 + 12 色色板，当前色带圈）→ 选红确认 → 列表色点立刻变红 ✓；
编辑页顶栏齿轮「Hide toolbar」→ 顶栏消失、底栏出现返回箭头与同款齿轮 → 点底栏齿轮顶栏恢复 ✓；
工具栏「Voice」→ 录音对话框真的弹出来 ✓；「Add image」→ 系统选图器真的弹出来 ✓（模拟器的 DocumentsUI 点不动是项目老毛病，能打开就说明接线通了）；
手写模板 → 白板底部只剩「Pen color」「Eraser」，且两枚按钮都在导航栏之上 ✓。

### 2.31 第三十一轮补充：每日首次进入查更新 + 启动图标重做

| 改动 | 说明 |
|---|---|
| **每日首次进入自动查更新** | 原来挂在 `LaunchedEffect` 上（只在冷启动跑一次）+ 滚动 24 小时窗口 → 改成挂 `onResume` + **自然日标记**（`RemoteUpdateChecker.todayMarker` = 年×1000+年积日） |
| **断网不占额度** | 原来先把时间戳写进去再请求 → 断网时这一整天都不再检查；现在**请求成功才记今天**，失败下次进入还能重试 |
| **后台过夜也会查** | 挂在 `onResume` 上：App 在后台放一夜，第二天切回来也算「今日首次进入」 |
| **启动图标重做** | 旧图标是「切角便签 + 三条文字线」的矢量；新图标是手写艺术体「微简」二字（藏青底 #2F4A6D + 米白 #FBFAF8），前景层用抠好的位图（`drawable-nodpi/ic_launcher_foreground.png`，432×432） |

**为什么「滚动 24 小时」不等于「每日首次」**：昨晚 23:50 查过、今早 00:10 再进 App —— 滚动窗口会跳过，
但用户心里的「今天第一次」是今天第一次。自然日标记才符合这句话。

**图标为什么用位图前景而不是矢量**：手写笔触的「飞白」「枯笔」是矢量画不出来的，
硬描一条路径会变成规整的印刷体，那就不是手写了。做法是：生成图 → 裁字区 → `colorkey` 抠掉藏青底 →
缩到 153×232（前景层 432×432 的安全区内）→ 居中贴到透明画布。单色层直接复用同一张 PNG（系统只取 alpha）。

**图标方案一共出了 40 版**（四批）：便签/「简」字/文字线/铅笔/叠纸/墨笔/对折页/清单/书签/横格纸 →
胶带/日历/放大镜/弯月/铅笔头/网格/对开书/撕边纸/签名/阶梯 → 手写笔触同族 10 版 → 手写「微简」× 10 套配色。
前三批被否掉，第四批定稿 —— **用户要的「简单」不是图形少，是有笔触感**。

图标方案原图与四张对照表留在工作区 `_icons/`（`batch1..batch4` 是对照表，`jian-01-navy.jpg` 是定稿稿），
不塞进仓库 —— 40 张图只是设计过程，定稿只留 `res/drawable-nodpi/ic_launcher_foreground.png` 一张。

### 2.32 第三十二轮补充：顶栏删齿轮、图片/录音可删除、稳定性与内存整理

| 改动 | 说明 |
|---|---|
| **删顶栏「收起顶栏」齿轮** | 搜索与「⋯」之间那枚齿轮只干一件事：把顶栏藏起来。这个能力和「⋯」菜单里的**专注模式**（连工具栏、状态栏一起藏）完全重叠 → 按钮连同整个 `topBarHidden` 机制一起删（含底栏补位的返回/唤回齿轮、`editor_hide_top_bar` / `editor_show_top_bar` 两条文案 ×3 语言） |
| **图片 / 录音卡片支持删除** | 编辑页附件卡片（`ImageAttachmentCard` / `AudioAttachmentCard`）加删除按钮（Trash2 + `attachment_delete`，与附件面板同一套文案） |
| **删除连文件一起删** | 之前删附件只删 JSON 条目，`filesDir/images`、`filesDir/attachments` 里的文件永远留着变成孤儿 → 现在先落库再删私有目录里的副本 |
| **选图复制挪出主线程** | `ImageUtils.copyToInternal` 原来在 ActivityResult 回调里同步跑，大图在低端机上能卡几百毫秒（ANR 风险）→ `withContext(Dispatchers.IO)` |
| **复制失败不再静默** | 之前复制失败什么都不发生，看着像「选了图没反应」→ toast「保存失败，请重试」 |
| **同名文件不再互相覆盖** | 两次选同名图片（都叫 `image.jpg`）时第二张把第一张的文件静默顶掉，两个附件指向同一份数据 → `uniqueDest` 加 `_2`、`_3` 序号（配 4 例单测） |
| **撤销栈内存预算** | 每步是全文快照 × 100 步，一篇 1MB 长文能吃掉 100MB 堆 → 加 2M 字符总预算，超了丢最旧步、始终保留当前态（配 3 例单测） |
| **删死代码 `AttachmentSheet.kt`** | 附件底部面板没有任何入口（`showAttachmentSheet` 全工程只被置 `false`），删除/预览能力已由卡片和图片预览接管 → 文件与接线整体删掉 |

**为什么删齿轮而不是把它挪进菜单**：「⋯」里的专注模式就是它的加强版（藏得更彻底），
给同一个需求留两套入口只会让人犹豫按哪个。删掉后顶栏只剩「返回 / 撤销 / 搜索 / 大纲 / ⋯」。

**附件删除为什么要连文件删**：附件文件在应用私有目录里，没有系统文件管理器能进去清；
只删 JSON 条目等于把文件变成永远摸不到的孤儿，用得越久占得越多。
安全边界：只删 `filesDir` / `cacheDir` 前缀路径 —— 万一附件指向外部 `content://` 原图，绝不动，删文件失败也不挡列表更新。

**这一轮是「减法 + 打磨」而不是加功能**：用户三件事里两件是删（删按钮、删完要能删干净），
第三件是把地基（稳定性 / 容错 / 内存 / 加载）里已经找到的裂缝补上 —— 
主线程 IO、静默失败、文件覆盖、撤销栈内存四条都是**能写出复现步骤的真实缺陷**，不是理论优化。

### 2.33 第三十三轮补充：图标重做（宣纸连笔签名）+ 开屏一笔一划动画

| 改动 | 说明 |
|---|---|
| **图标换成「宣纸底 + 墨色连笔签名」** | 前面六批共 30 版（便签 / 线条 / 钢笔 / 手写 / 行草 / 篆 / 木刻 / 点阵 / 浮雕 / 描金 / 单线 / 花体 / 各种底色）后定稿第 3 版：偏心构图 + 长拖尾，米白宣纸底 `#F5F4EF` + 浓墨连笔 |
| **背景层改为宣纸米白** | `ic_launcher_background.xml` 从藏青 `#2F4A6D` 改成米白 `#F5F4EF` —— 底色在落地时是**自由变量**：自适应图标本就是「纯色背景层 + 透明字形前景层」，改一处 XML，桌面图标与开屏一起变 |
| **字形抠图** | 位图不能直接当前景层（米白底会糊住笔画）。做法：亮度阈值取 alpha（阈值 215、斜率 4）→ 双线性重采样 → 居中贴进 432×432 透明画布。用亮度阈值而不是 `colorkey`：后者会把抗锯齿的浅灰边缘一起吃掉，笔画显毛 |
| **按对角线约束缩放** | 自适应图标会被圆形 / 水滴形 mask 裁切，安全区只有 108dp 的 66%。约束的是**包围盒对角线**（不是宽或高）≤ 安全区，字形缩到 174×207 居中 |
| **开屏「一笔一划」写字** | `SplashScreen` 从「淡入一张图」改成「笔尖沿笔势推进，把字一笔笔写出来」 |
| **修掉动画写完瞬间的崩溃** | 进度到 100% 时 `n = points.size`，折线索引越界 → **每次启动都会抛异常**。第一版包（2.0.603）带着这个 bug，是靠「用 Node 复刻同一套路径算法渲帧」把它撞出来的 —— 同一段算法写两遍，第二遍先崩 |
| **开屏只留图标** | 去掉「微简」标题与副标题，整屏只有纸上一笔签名 |
| **动画改成真正的逐笔** | 原来是一条粗笔刷带扫过 → 字整块出现，像"盖章"不像"写字"。改成**按墨迹密度图手工定位的 7 段笔势路径**（彳 / 微中 / 攵 / 竹 / 门左 / 日 / 门右+拖尾），每段分两阶段：前 78% 细笔刷**描**（笔画一点点长出来），后 22% 笔刷半径涨开**洇**（这段笔画完整显形）。连笔字只描不洇会缺笔画，所以必须有洇这一步 |

**开屏动画怎么做的（零依赖）**：图标是位图，拿不到笔画路径，所以用**笔势遮罩**近似 ——
一条沿书写方向（左上「微」→ 右下「简」→ 左下拖尾）的三次贝塞尔折线，笔尖沿它推进，
笔迹扫过的地方把字形显出来。实现上是把字形层单独离屏渲染（`graphicsLayer` 的 `Offscreen` 策略），
再用 `BlendMode.DstIn` 拿笔迹带当 alpha 遮罩裁掉没写到的那部分，笔尖再叠一个径向渐变的墨点。
笔迹带宽度取归一化 0.22 —— 要盖住笔画，又不能大到字一次性全显出来。

**为什么开屏底色直接引用 `ic_launcher_background`**：同一个 drawable，桌面图标和开屏永远一致。
以后想换成深底（米白底墨字在浅色壁纸上确实会「融」），只改那一个 XML 即可，
字形层保持不变。

**六批 30 版图标的教训**：模型对「汉字 + 特定书体」的把握是**时好时坏**的 ——
同一条 prompt，第一次字形完整、带缺笔的修正版反而退化；「单线一笔书」与「微简」这种复杂字天然冲突
（笔画连起来部件就丢了）。所以每次生成后都用视觉模型复核字形，不合格的重生成或改用参考图修正。
连笔体的固有代价是「简」的竹字头与门框会被拉长，视觉模型容易误判成别的字 —— 最终以人眼为准。

### 2.34 第三十四轮补充：编辑页增强 + 稳定性 / 性能 / 内存整理

| 改动 | 说明 |
|---|---|
| **正则全部提为文件级常量** | 全仓扫了一遍「函数体里现建 `Regex(`」：预览态**每一行**现建一次行内公式正则、代码高亮**每个 token** 现建 3 个正则、摘要每次现建一次空白正则、导出文件名与 SHA 校验各现建一次。提到常量后，预览一篇带代码块的长文不再触发上千次 Pattern 编译 |
| **CommonMark 解析器复用单例** | `MarkdownParser` 原先每次 `plainText` 都 new 一个。反编译 `markdown-jvm-0.7.0` 确认它**不存跨文档状态**（`InlineBuilder` / `TopLevelBuilder` 都是每次调用内部新建），因此提成一个共享实例 |
| **大纲 + 字数合并为一次行扫描** | 编辑页每敲一个字原本要跑三趟全量扫描。现在合成一次：行不再 `split("\n")`（那会为每行分配一个子串 + 一个列表），只有首字符是 `#` 的行才切子串去匹配正则 |
| **封面图片改成按需取** | `NoteCover.imageUris` 是整篇正则 `findAll`，只在打开封面面板时才有意义 —— 之前每敲一个字都在扫 |
| **预览态改行不再重建全文** | 点勾选框 / 点格式 span，原本 `split("\n").toMutableList()` + `joinToString("\n")`：每点一次就把整篇正文拆成列表再拼回去。改成按行偏移只重拼那一行 |
| **渲染缓存加内存上限 + 离开编辑页释放** | `WysiwygTransformation` 的缓存是**进程级静态**：离开编辑页后它还攥着上一篇的正文与渲染结果。现在编辑页销毁时 `clearCache()`；超过 64k 的正文不进缓存（长文档的 `AnnotatedString` + span 列表能到几 MB） |

**为什么先做这几条**：这一轮不加功能，全是「每次按键都要重复做的事」。
编辑页的主成本是**每次按键的固定开销**，而不是功能缺失 ——
一篇 500 行的笔记，每敲一个字都要：拆一次全文列表、跑一次逐行正则、跑一次逐字统计、跑一次整篇图片正则。
这些全是**跟用户输入无关的重复劳动**，砍掉它们比加任何功能都更能让编辑变顺。

**正则提常量的收益在预览态最明显**：行内公式的正则原本写在 `for` 循环体里（每行编译一次），
代码高亮的 `split` 正则和三个 `matches` 正则原本每个 token 编译一次 ——
一个 100 个 token 的代码块就是 400 次 Pattern 编译。提为常量后归零。

**「一次扫描」的写法讲究**：不是把三个函数包一层，而是真的合成一趟遍历 ——
`NoteOutline.scan` 按 `\n` 定位行区间，行内先算字数、再看行首第一个非空白字符决定要不要匹配标题正则。
这样长文档下每行不再产生子串分配（只有标题行才切），也少一趟全文字符遍历。
**行为完全不变**：缩进标题、CRLF 结尾、四个反引号的围栏、行中间的井号都单测钉住了。

**内存这一条是「用完就放」**：`WysiwygTransformation` 的缓存原本是进程级静态变量，
离开编辑页后它会一直攥着上一篇的正文和渲染结果 —— 用户翻十篇笔记，旧的那份在 GC 看来仍然「可达」。
现在编辑页 `onDispose` 里显式 `clearCache()`。

**这一轮没做的**：① `applyStyleToggle` 里的四个正则没法提常量（它们内嵌了被点击的文本），
但那是用户点击才触发，一次编译换不来什么，不动；② WYSIWYG 变换每次按键仍要重渲染整篇正文 ——
这是 `VisualTransformation` 的机制，要做增量渲染等于重写编辑器，本轮不碰；
③ 列表页摘要的 CommonMark 解析是固有成本（每条笔记摘要 800 字符上限），
要再快只能加缓存或改存储，本轮不碰。

### 2.35 第三十五轮补充：逐功能审计出的四处实锤缺陷

> 起点是「每个功能做到极致、不要通用答案」。做法：三语 strings 键位 + AppCommands + NotebookViewModel 约 70 个 public fun 对照实现逐个读，全仓 TODO/FIXME 扫描零命中 —— 缺口不在待办里，都在实现里。

| 功能 | 缺陷实锤 | 修法 |
|---|---|---|
| **回顾面板** | 「今日字数/总字数/预计阅读」用 plainText(content).length —— plainText 是 120 字摘要，长笔记的字数恒被截在 121 以内，三个统计全错 | 改用 NoteOutline.wordCount（全量字数，2.34 已提为单次行扫描） |
| **编辑器格式动作** | 编辑态不是 toggle：连点标题得 "# # 标题"、连点加粗得 "****"（WYSIWYG 下渲染成字面星号）；预览态 applyStyleToggle 本来就是 toggle，两端行为不一致。Checklist 只认小写 - [x]，遇到解析器认的 - [X] 会套成 "- [ ] - [X] 任务" | 重写 EditorActions：togglePrefix 认任意层级标题后取消（不升级层级）、列表/引用认既有写法；wrap 判 alreadyWrapped 拆回原字（adjacentToStar 防斜体拆开粗体的双星号）；Checklist ignoreCase |
| **PDF 导出** | renderPdf 单页 startPage + maxLines + ellipsize(END)，超过一页的正文被省略号**悄悄吞掉**，导出的 PDF 内容不完整且无提示 | 排版不设 maxLines，按几何行容量切页循环 startPage：首页带标题+分隔线，后续页从页边距起；切片用 getLineStart/getLineEnd 取行边界子串重排（切点即行首，贪心换行与整篇一致）。分页是纯函数 paginateLines 进 util/ 并配 5 组单测；Density.maxLines 随之删除 |
| **手写** | ① 新画一笔不清重做栈，点重做会用旧快照覆盖刚画的笔 ② 「清除全部」立刻持久化空表且撤销按钮此时禁用，清掉即永久丢失 ③ 快照栈无上限 | ① onStrokeAdded 清空栈 ② 清空前先把整篇推进栈（重做按钮成为找回路径）③ takeLast(50) |

**为什么手写的栈叫 undoStack 却存整篇快照**：它是「重做栈」—— 撤销的实现是 strokes.dropLast(1)（当前列表本身就是撤销历史），压栈的是撤销前的状态供重做取回。所以「新笔迹清栈」= 旧分支失效，这是标准编辑器语义，不是新功能。

**这一轮没做的**：① PDF 页码/页眉（导出是分享场景，无页码不影响完整性）；② 手写笔迹改增量 diff 存栈（现状是共享 Stroke 引用的整列表快照，50 步上限下内存可控，diff 要为几行代码引入序列化复杂度）；③ 图片便签 render() 的 MAX_BODY_LINES=12 截断保留 —— 它是便签卡片的版式定义，不是数据导出；④ GitHub/Gitee 外部调研这轮没跑（本轮判据是仓内实锤，逐功能读码比同类项目横向对比更直接）。

### 2.36 第三十六轮：换应用图标（新字形 + 开屏同步）

> 起点：「将软件图标改为 D:\Pictures\微信图片_20261119205848_261_2.png」。图标不是换个文件就完事 —— 前景层、底色层、开屏动画三处共用同一张图，漏一处就露馅。

| 位置 | 问题 | 改法 |
|---|---|---|
| `ic_launcher_foreground.png` | 原图 1536² 米白底不透明，且字形超出自适应图标安全区（maxR 174 > 144） | 亮度阈值抠底（(222-lum)/14 夹取 alpha，四角归零），围绕字形中心缩放 0.85 → maxR 142，输出 432×432 透明前景 |
| `ic_launcher_background.xml` | 底色 #F5F4EF 是旧图标纸底，与新图原色 #FBF5EE 差一档 | 改为 #FBF5EE（新图原色），前景抠透明后盖上去无缝 |
| `SplashScreen.kt` | 开屏 7 段手工折线按旧字形定位，与新字形 IoU 仅 0.059（旧路径覆盖新字形 r0=7.9%），留着会露出错位碎片 | 删掉整套路径机制（SEGMENTS / StrokeState / strokeOutline 等，-70 行），改为扫描线遮罩：自字形 bbox 上界扫到下界 + 行进笔尖墨点；DstIn 离屏裁切机制不变 |

**为什么是扫描线**：新字形是位图艺术体，拿不到笔画路径；它恰好是竖排三段笔势，按行显形就是书写顺序。`GLYPH_TOP=93` / `GLYPH_BOTTOM=339` 从前景 PNG 的墨迹 bbox 量出，换图标时只需同步这两个常量。

**自检（同一套算法在 Node 里复刻）**：抠图后 maxR=142 ≤ 144、ink=7730 ≥ 5000、四角 alpha=0；0.87 试探因越界被 exit 2 拦下，0.85 定稿。旧开屏路径与新字形重合度 IoU=0.059 —— 这是「开屏必须同步改」的实锤，不是感觉。

**这一轮没做的**：① 各 dpi mipmap 逐密度重采样 —— 前景是 drawable-nodpi 单张 432，系统自行缩放，Launcher 实显远小于 432 无糊图风险；② Android 13 主题图标（monochrome 层）复用同一前景 PNG，单色化后即新字形剪影，未单独做实机验收；③ 模拟器桌面实拍对比（本轮没起模拟器）。

### 2.37 第三十七轮：图标转横 + 编辑页工具栏逐功能审计

> 起点两件事合一轮出包：①「现在图标是竖着的，改成横着」；②「优化和增强编辑页面的工具栏里的所有功能」。第二件按逐功能审计出实锤再修，不给泛泛的"优化了体验"。

**一、图标竖改横**

| 位置 | 改法 |
|---|---|
| `ic_launcher_foreground.png` | 逆时针 90° 旋转（dst(x,y)=src(W-1-y,x)，上段笔势转到左侧 = 横排从左到右的书写顺序）；自检 ink=7682 守恒、bbox [93,140,339,290] 变横向、maxR=143 ≤ 144、四角透明 |
| `SplashScreen.kt` | 扫描线自上而下改自左而右（遮罩 RectF 改横向 + 笔尖圆随行）；`GLYPH_TOP/BOTTOM` → `GLYPH_LEFT=93 / GLYPH_RIGHT=339` —— 旋转把 y 值域映到 x，数值恰好不变，仍从前景 bbox 量出 |

**二、工具栏审计实锤与修法**

| # | 实锤（逐功能审计） | 修法 |
|---|---|---|
| A1-A3 | Heading / List / Divider 有逻辑有单测，但全仓零 UI 调用点 —— 9 格精简时被误删 | 格式抽屉补回三格，9 格 3×3 → 12 格 3×4 |
| A4 | `doRedo`/`canRedo` 无触屏入口：快捷键在正文聚焦时让位撤销，重做永不触发 | 顶栏撤销旁加重做按钮（`canRedo()` 才显示，不占死位置） |
| A5 | `EditorAction.Find` 死枚举（no-op + 全仓零引用） | 删 |
| B1 | Checklist 多行选区只改第一行（lineEnd 用 selStart），与 KDoc 承诺矛盾 | 改行级循环，与 lineAction 同口径 |
| B2 | `- 条目` 点待办 → `- [ ] - 条目` 双标记 | `toggleChecklist` 先剥列表行标记 |
| B3 | 光标在标记内点同格式 → 插 `****` 字面星号而非取消 | 新 `enclosingRegion` 状态机扫描（open==close 也能配对），光标态同格式=取消 |
| B4 | 分割线光标落 `---` 行尾，紧接着输入变 `---字`（解析器精确匹配，线被改坏） | 光标移到插入块末尾的新空行 |
| B5/B6 | 链接对话框全文找 `](https://)` 替换，可能改错文首旧链接；且无条件把选中文字换成占位符 —— 选中「百度」插链后原文丢失 | URL 直传 `linkUrl` 参数就地拼装；选区文字即链接文字，不再有占位替换 |
| C1 | 格式抽屉 A−/A+ 只有增减没有读数 | 抽屉标题行显示「当前字号 N」 |
| C2 | 底栏待办 / 删除线无 active 高亮，开没开全靠猜 | `ToolbarButton` 加 `active` 参数；光标在待办行 / 删除线内时点亮 |

**自检**：EditorActions 新增 8 组单测（光标态取消 ×3、待办行级每行、列表行不叠双标记、分割线光标位置、链接选区保留 / 无选区占位符），连同原 13 例全绿；PageEditor 接线 8 处逐一回读核对字节。

**这一轮没做的**：① 格式抽屉里粗/斜/下划/链接格子的 active 高亮（与底栏同款机制，抽屉是瞬态面板优先级低，留待下轮）；② 实机点击验收（用户可跳过实机验证）。

### 2.38 第三十八轮：格式无限叠加/取消 + 无选区作用于整篇

> 起点两件事合一轮出包：①「对同一段文本叠加多种格式失败（斜体后再加粗体就失败），彻底解决——无限制施加和取消」；②「没自己选中文本时，点工具栏功能按钮自动对上面所有内容生效」（问卷确认：格式类=整篇正文，插入类按光标）。

**一、根因（三处同构缺陷）**

| 位置 | 缺陷 |
|---|---|
| `EditorActions.wrap()` | `alreadyWrapped`/`adjacentToStar` 判定：`*文字*` 再加粗叠成 `***文字***` 后层层加星成 `****`，不等长 run 无法配对 |
| `WysiwygRenderer.render()` | 线性扫描无 `***` 分支、`**` 分支错位配对且不递归 → 叠层文本显示字面星号 |
| 预览态 `InlineMarkdownText` | 与 `applyStyleToggle` 同构缺陷，预览点击切换叠层同样失败 |

**二、修法**

| 改动 | 内容 |
|---|---|
| 星号 run 配对模型 | `matchStarRuns()`：围栏+行内反引号保护区 → 星号 run 栈配对，不等长按短者拆分、余数转新 open run；`StarPair(openStart,openEnd,closeStart,closeEnd,used)`，bold=used≥2、italic=used 奇 → `***` = 一对 used=3 的粗+斜 |
| `starWrap(count)` | 选区/光标先扩到最内层含它的 pair：①紧贴内容→拆这一层 ②罩住整对标记→拆 ③剥掉选区内已有该层再整体包裹 → 任意层施加/取消、收敛不震荡 |
| 渲染器 | 末尾按 pair 内容区间 1:1 加 Bold/Italic span（原文坐标=输出坐标）；透明游标前移修复半开区间；旧 `**`/`*` 分支删除 |
| 预览态 | `InlineMarkdownText` 重写为输出坐标记录法（`openEndAt`/`closeStartAt`/`outStart` + `addStyle`/`addStringAnnotation`），`~~`/`<u>`/`++`/`[` 保留 push/pop 递归 |
| 无选区=整篇 | `applyEditorAction` 顶层：`rawStart==rawEnd && action.affectsWholeBody` → 逐行只包「块级标记之后的内容」（`# **标题**`、`- **条目**`），跳过代码围栏与表格行；全部行已带→整篇取消，否则施加（已带跳过），光标收回原位。行级动作（标题/列表/引用/待办）等效全选；插入类 `affectsWholeBody=false` 保持按光标 |

**自检**：单测 438 → 452 全绿（新增 14：叠层开关链、部分加粗补齐/全取消、三层独立反向拆、整篇逐行包裹/取消、收敛、围栏表格跳过、标题整篇、affectsWholeBody 枚举、渲染 span×3、matchStarRuns×3）。

**这一轮没做的**：① 预览态 `InlineMarkdownText` 的 Compose UI 测试（工程无 UI test 基建，靠渲染器同构单测覆盖）；② 实机点击验收（用户可跳过）。
