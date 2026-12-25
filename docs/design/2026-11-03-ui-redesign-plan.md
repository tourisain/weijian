# 微简 3.0 — 界面与功能整体重设计方案

> 日期：2026-11-03
> 基线：v2.0.548（104 个 Kotlin 文件 / 267 个三语 key / Room v92 / 5 张表）
> 状态：待用户确认后分阶段实施

> **实施状态（2026-11-03 更新）**：本方案已按下述三个决定实施完毕：
>
> - **分区层选 B**：数据库升到 **v93**，分区名合并进标签，`sections` 表与 `notes.section_id` / `sort_order_in_section` 已物理删除（`MIGRATION_92_93`）。
> - **视觉按推荐**：新增「纸白 · 高可读」色板（`WeijianTheme`）与新字阶（`AppType`，替代 `MagazineType`），元信息文字对比度从 2.0:1 提到 4.6:1，纸纹收敛到只在编辑器正文区（1.5%），四个无语义卡片色删除。
> - **双向链接做**：新增 `note_links` 表、`NoteLinkParser`（`[[标题]]` 解析）、`NoteLinkRepository`；编辑器底部有「相关笔记」反链面板。
>
> 底部 3 Tab 导航（今天 / 笔记 / 搜索）与「全部笔记」页已落地（`AllNotesScreen.kt`）。
> 尚未实施：单篇 Markdown 导出（F1）、笔记属性面板（F3）、搜索高亮与光标定位（F5）、WebDAV 自动同步（G1）、编辑器工具栏分层与文件拆分（T6）。

---

## 0. 一页结论

| 维度 | 决策 |
|------|------|
| **产品定位** | 「把 Markdown 放在手心的本地笔记本」——文件即数据、永久免费、零账号、打开即写 |
| **保留** | Room 数据层、Markdown 存储格式、WYSIWYG 编辑器内核、撤销栈、隐私锁、合规中心、备份、小组件、手写、模板、提醒、远程更新 |
| **推翻** | 导航结构、视觉语言、编辑工具栏组织、信息层级 |
| **瘦身** | 砍掉「分区」层（笔记本 → 分区 → 页面 三层变两层） |
| **新增** | 双向链接 `[[ ]]`、笔记属性面板、单篇 Markdown 导出、WebDAV 自动同步 |
| **不引入** | 任何账号体系、任何云服务、任何付费点、任何 AI 在线推理 |

---

## 1. 现状诊断（17 个具体问题）

### 1.1 导航层

**问题 1 —— 严重：两个 Tab 里有一个根本进不去。**
`presentation/notebook/XingzhouScaffold.kt:10-12` 的注释说：

> M3a：底部导航栏与平板 72dp 细栏已删除，页面切换由首页 ☰ 菜单与底部英文入口驱动。

**但那个 ☰ 菜单和"底部英文入口"都已经不存在了。** `MagazineType.EntryEnglish`（`MagazineType.kt:66`）**零引用**；`NotebookView.kt:123` 里 `currentTab` 只在初始化和 deep link `tab=notebooks` 时被置位，`:382` 开笔记本后还会强制切回今日流。

> 实际后果：**「书架」页（笔记本列表）在正常交互路径下完全不可达。** 用户创建笔记本后看不到自己建的笔记本，只能靠桌面小部件/快捷方式的 deep link 进去。

这不是"入口藏得深"，是**功能断链**。整个「笔记本」这一层数据（`note_categories` 表）目前等于不可见。

**问题 2 —— 两个 Tab 心智割裂。**
今日流按**时间**组织，书架按**笔记本**组织，是两套互不相通的坐标系。用户想「找回上周写的那条」，要么在今日流里翻时间轴，要么去搜索。**缺一个「所有笔记」的统一入口。**

**问题 3 —— 没有全局列表页。**
`presentation/notebook/` 下只有 `TodayFlowScreen.kt`（时间流）和 `NotebookShelfScreen.kt`（书架），**没有"全部笔记"页**。而旧的 `NoteListScreen` 在 2026-08-13「一比一终版」改造时被删除了（`docs/design/2026-08-13-1to1-final-plan.md` 记载）。这导致用户无法按笔记本 / 标签 / 收藏三个维度浏览同一批笔记。

### 1.2 编辑器

**问题 4 —— 工具栏 17 个按钮挤在一个吸底浮动胶囊里。**
`PageEditor.kt:530-533` / `:906-918`：工具栏是 `BottomCenter` 的 **24dp 圆角浮动胶囊，横向滚动**。里面塞了 17 个控件：撤销、字号−、字号数值(15-24)、字号+、粗体、斜体、下划线、删除线、标题、待办、列表、引用、代码块、分割线、表格、链接、收藏。

在 5.1"–6.1" 屏幕上，这条胶囊**要横向拖才能看全**，用户根本不知道右边还有什么。**缺「常用 5 个 + 更多面板」的分层。**（`EditorAction` 枚举本身是 13 项，另有撤销/重做/字号三档/收藏 4 个按钮直连。）

**问题 5 —— 单文件 1654 行。**
`PageEditor.kt` 一个文件里塞了：文本状态机、撤销栈、13 个 action 分发、WYSIWYG 变换调用、图片/链接/表格/分享 4 个弹窗、工具栏 UI、选区处理。**任何一次改动都在 1654 行里动刀**，这是"不敢改界面"的根因。

另外 `EditorActions.kt:95` 的 **Find（查找替换）实现是空的**，工具栏里也没有入口——功能定义了但没做完。

**问题 6 —— 一个功能被明确延期。**
`NotebookView.kt:545`：

```kotlin
// 简化实现：完整"插入到正文"功能延期，点击"插入"复用预览逻辑
```

### 1.3 视觉

**问题 7 — 列表页有纸纹噪点。**
`presentation/common/PaperGrain.kt` 的 `.paperGrain()` 被应用在 `Column`/`Scaffold` 的背景上（`NotebookView.kt`、`NotebookShelfScreen.kt`、`SettingsScreen.kt` 等）。纹理随列表滚动，在密集列表里制造视觉噪声，也让文字边缘发糊。

**问题 8 — 元信息对比度不达标。**
`WeijianTheme.kt:39`：

```kotlin
val TertiaryText get() = if (isDark) Color(0xFF8B867D) else Color(0xFFA6A29A)
```

亮色下 `#A6A29A` 对背景 `#F4EFE6` 的对比度约 **2.0:1**，远低于 WCAG AA 正文要求的 4.5:1。而 `MagazineType.Caption`（11.5sp）大量用于时间戳、计数、说明文字——**这是全局可读性问题，不只是审美问题**。

**问题 9 — 强调色四色并置。**
`WeijianTheme.kt` 同时存在 `AccentBlack`（藏青 #3A4657）、`BrandBlue`（#5B7280）、`Ochre`（赭 #B98B4E）、`Mustard`（芥末 #C9A64F）四个可做强调的颜色。在一屏里它们互相抢注意力，用户不知道该看哪个。

**问题 10 — 四个无语义卡片色。**
`WeijianTheme.kt:47-50` 的 `CardBlueGray` / `CardPinkGray` / `CardWarmGray` / `CardSage`，用途只有一个——「杂志版式里卡片纸面交替」。它们不承载任何信息，纯装饰。

**问题 11 — 两套图标体系并存。**
`presentation/icons/IconMapper.kt` 里的 `Lucide`（线性 Material 图标）已经存在并被广泛使用；但 `presentation/notebook/MagazineIcons.kt` 又维护了 40+ 个手绘笔刷图标（`MagazineIcons.BoldBrush` 等），编辑器工具栏用的就是后者。**同一屏里两种笔触风格**。

### 1.4 功能

**问题 12 —— 数据拿不走。**
`BackupRepository.kt` 导出的只有整个加密包（`.bin`，压缩 + AES）。**单篇笔记没有 Markdown 导出**。对一个"本地优先、文件即数据"的承诺来说，这是硬伤——用户应该能把这篇笔记用任何编辑器打开。

### 1.5 死代码与本地化缺口（改造前必须清）

**问题 13 —— 一整套通用 UI 组件写好了但从没接上。**
`presentation/components/` 下的 `ShimmerPlaceholder.kt` / `EmptyState.kt` / `ErrorStateCard.kt` / `StatefulLazyColumn.kt` —— **全库零调用**（只有自己的 `@Preview`）。也就是说：**现在没有骨架屏、没有通用空状态、没有通用错误态**。每个页面各自手写，加载/空/错误三种状态没有统一。

**问题 14 —— 更多的"写了但进不去"。**
- `AttachmentSheet`（附件面板）不可达：`NotebookView.kt:163/539` 的 `showAttachmentSheet` **从不置 true**
- `showFavorites` 恒为 false：`NotebookViewModel.kt:733` 的 `toggleFavorites` **无任何调用**——**收藏功能整个是死的**（尽管 `NoteEntity` 有 `isFavorite` 字段、编辑器工具栏有收藏按钮）
- `EditorActions.kt:95` 的 Find 实现为空

**问题 15 —— 模板和首页标题是硬编码的，英文环境会露馅。**
`NoteTemplates.kt:10-200`：**19 个模板的 name / title / description / category 全是中文硬编码**，直接上屏（`TemplatePickerDialog.kt:157/289/301`）。英文/法文用户看到的模板列表是中文。
`MagazineArt.kt:11-15`：首页 5 组水彩头图的**英文主副标题硬编码**。
还有 `SplashScreen.kt:60/67`「微简」、`EditorActions.kt:22`「链接文字」、`PageEditor.kt:1233`「• 」、`UpdateFlowDialog.kt:156`「· 」。

> `strings.xml` 三语各 267 条、零缺失 —— **缺口全在 Kotlin 硬编码里**。

**问题 16 —— 没有间距令牌体系。**
`presentation/common/Spacing.kt` 存在（`Spacing.kt:5-26`）但 notebook 页**一行没用**，全是散写的 `dp` 值。改版时若不先立令牌，后面每次调间距都要翻遍文件。

**问题 17 —— 编辑器顶栏还有「编辑/预览」双模式。**
`PageEditor.kt:263-340`：顶栏有返回 + **编辑/预览分段控件** + ⋯ 菜单。但输入区本身已经是所见即所得（`BasicTextField` + `WysiwygTransformation`，标记隐藏、长度 1:1）。**"预览模式"是历史包袱**——WYSIWYG 之后，编辑和预览看到的是同一套渲染，多一个模式切换只会让人困惑。

---

## 2. GitHub 参考项目调研

> 数据为 2026-11-03 通过 GitHub API 实测，非记忆。

| 项目 | Star | 语言 | 值得抄的 |
|------|------|------|----------|
| [Joplin](https://github.com/laurent22/joplin) | **57,006** | TS | 端到端加密 + 可插拔同步后端（WebDAV / Nextcloud / Dropbox / OneDrive 同构）；**笔记即纯 Markdown 文件**；桌面与移动同构的编辑器内核 |
| [SiYuan 思源](https://github.com/siyuan-note/siyuan) | **47,054** | TS | 块级引用 + **双向链接/反链**；块级属性；纯本地优先；图谱视图 |
| [Obsidian](https://github.com/obsidianmd/obsidian-releases) | **22,876** | — | **Properties 属性面板**（折叠元信息区）；Canvas 白板；Bases 表格视图；纯本地 Markdown 零锁定 |
| [Markor](https://github.com/gsantner/markor) | **6,376** | Java | **纯文件系统存储**，无数据库；todo.txt 语法；文件管理器式导航（比 Tab 更适合"文件夹即层级"） |
| [Noto](https://github.com/alialbaali/Noto) | 572 | Kotlin | Compose 极简笔记的干净范式 |
| [Notify](https://github.com/aritra-tech/Notify) | 357 | Kotlin | MVVM + Compose + M3 的教科书分层（适合当重构模板） |
| [Shkiper](https://github.com/Efimj/Shkiper) | 288 | Kotlin | Compose + notebook 分类 + Realm/文件双存储 |
| [innotebox](https://github.com/Cloakyi/innotebox) | — | Kotlin | **输入 / 工作区 / 归档** 三段式信息架构（收集 → 处理 → 沉淀） |
| [lapisnote](https://github.com/zexadev/lapisnote) | 15 | TS | 本地优先 + **MCP server**，让 AI 直接读写你的笔记（对开发者用户是强差异点） |
| [rapier](https://github.com/jackskip22/rapier) | 1 | HTML | 单文件 Markdown 编辑器 + 内嵌水彩/图表 |


### 2.1 第二轮补充调研（2026-11-04）

| 项目 | Star | 值得抄的 |
|------|------|----------|
| [Logseq](https://github.com/logseq/logseq) | **44,909** | 块级引用与嵌入；**双链 + 自动反链**；**类型化属性**（文本/数字/日期/复选）；TODO 状态机；查询语言；每日笔记 |
| [Trilium Notes](https://github.com/zadam/trilium) | **38,600** | **笔记属性**（可组织、可查询、可脚本化）；笔记聚焦；关系图 / 链接图；**Markdown 导入导出**；单篇粒度加密 |
| [MarkdownNote](https://github.com/xihaowen/MarkdownNote) | — | 实时 Markdown 编辑；**大纲（章节导航）**；**字数统计**；语法高亮；SAF 打开外部 Markdown 文件夹；本地 Mermaid 渲染 |
| [AppFlowy](https://github.com/appflowy-io/appflowy) | — | 数据库 / 看板视图；行属性；评论；AI 摘要；三端一致性（AGPL） |
| [Joplin](https://github.com/laurent22/joplin) | **57,006** | 纯 Markdown 文件 + 可插拔同步 + 端到端加密（本轮复查，确认"文件即数据"仍是主线） |

### 2.2 第二轮结论：这一轮补的三件事

把两轮调研加总，同行能力可以收敛成四类；微简这一轮只做**"感知最强 + 成本最低 + 不动数据模型"**的那一类：

| 类别 | 同行怎么做 | 微简本轮落地 |
|------|-----------|--------------|
| **数据归用户所有** | Joplin 纯 Markdown 文件、Trilium Markdown 导出、Logseq 纯文本、Markor 直接操作文件系统 | **F1 单篇 Markdown 导出**：SAF 选位置存 .md，带 YAML frontmatter（title / tags / created / updated） |
| **长文可导航** | MarkdownNote 大纲、SiYuan 块级导航、Logseq 大纲 | **大纲弹层**：编辑态用 TextLayoutResult 行顶定位，预览态用标题块纵坐标定位，点击直达章节 |
| **写作有反馈** | MarkdownNote 字数统计、Notion 字数 | **编辑器元信息行显示字数**：CJK 按字 + 拉丁按词 |
| **搜索能定位** | 通用能力 | **搜索结果摘要以首个命中为中心截取 + 关键词高亮**（标题与摘要都高亮） |

**明确没抄的**（成本或风险不对等）：块级引用与关系图（要改数据模型）、笔记属性面板（要新表 + 新 UI）、查询语言 / Dataview、Canvas 白板、PDF 标注、闪卡、看板与数据库视图、MCP server、手写笔迹转 SVG。前三项仍是 P2。
**调研结论**：这个赛道的高星项目没有一个靠"好看的界面"取胜，靠的是三件事——**① 数据是你自己的（纯 Markdown / 文件系统）② 链接把笔记连成网络 ③ 打开即写、不被引导**。微简现在三条都不占（数据锁在加密包里、没有链接、两个 Tab 藏在菜单里）。

---

## 3. 新产品定义

### 3.1 一句话

> **微简 —— 把 Markdown 放在手心的本地笔记本。**
> 永久免费、零账号、不联网也能用；你的笔记是标准 `.md` 文件，随时能被任何工具接管。

### 3.2 三条不可妥协的原则

| 原则 | 具体含义 | 怎么验证 |
|------|----------|----------|
| **文件即数据** | 单篇笔记可导出为标准 `.md` | 随便一篇笔记 → 导出 → 用记事本打开，内容完全一致 |
| **永久免费无账号** | 无订阅、无激活码、无登录、无广告位 | 全项目 grep 不到 membership / activation / premium |
| **打开即写** | 冷启动到输入框 ≤ 1.5s，零引导页 | 真机计时 |

### 3.3 目标用户（收窄）

放弃"全能生活记录工具"，聚焦：**用手机随手写 Markdown 的人**（学生 / 写作者 / 程序员 / 隐私敏感用户）。
不服务：记账人群、习惯打卡人群、协作人群。

---

## 4. 信息架构重设计

### 4.1 目标结构

```
┌──────────────────────────────────────────────┐
│  微简                                  ⚙ 搜索 │  ← 顶栏（极简，只有标题 + 2 个图标）
├──────────────────────────────────────────────┤
│                                              │
│              内容区（随 Tab 变化）              │
│                                              │
├──────────────────────────────────────────────┤
│   ◉ 今天        ▤ 笔记        ⌕ 搜索          │  ← Material3 NavigationBar
└──────────────────────────────────────────────┘
```

### 4.2 三个 Tab 各自承担什么

| Tab | 定位 | 内容 | 解决的问题 |
|-----|------|------|-----------|
| **今天** | **收集** | 顶部一个常驻输入框（一行，点开写），下面是今日时间线 | 记录零摩擦 |
| **笔记** | **沉淀** | 全部笔记；顶部分段切换：全部 / 笔记本 / 标签 / 收藏 / 私密 | 找回 + 统一入口（问题 2、3） |
| **搜索** | **查找** | 搜索框 + 搜索历史 + 标签云 + 筛选（时间/笔记本/标签） | 找回 + 筛选 |

### 4.3 与现状的对照

| | 现状 (v2.0.548) | 方案 |
|---|---|---|
| 顶级导航 | 无，藏在 ☰ 菜单 | **底部 NavigationBar，3 项** |
| 笔记列表 | ❌ 不存在 | **笔记 Tab，按 5 个维度分组** |
| 今日流 | ✅ 已有 | 升级为「收集」入口，前置常驻输入框 |
| 书架 | ✅ 已有（只列笔记本） | 降级为「笔记」Tab 的一个分段 |
| 笔记本/分区/页面 | 3 层 | **2 层**：笔记本 → 笔记（去掉分区） |
| 编辑器工具栏 | 13 个平铺 | **5 个常用 + 「格式」面板**（全部 13 个在面板里，分组） |
| 设置 | 独立 route | ⚙ 图标直达（保留独立 route 但入口唯一） |

### 4.4 去掉「分区」层的理由

`SectionEntity` 是 2026-08「阶段五」引入的中间层。当前 UI 上它就是"书架里每个笔记本下面的二级列表"：

- 用户认知成本：**「笔记本」和「分区」到底什么区别**，文档里解释是「分区 = 笔记本内的页签」，但绝大多数用户不会用两层来组织几十条笔记。
- 收益：分区只是给笔记本内的笔记加了个二级归类。用**标签**能做到同样的事，而且标签是全局的、可交叉的。
- 代价：一次数据迁移（`sections` 表合并进 `notes.section_id` → 标签或直接丢弃），`notes` 表保留 `section_id` 列先不删。

**决策**：本轮**不删** `sections` 表和 `section_id` 列（避免动数据），但**UI 上不再暴露分区概念**——分区在「笔记」Tab 里降级为「笔记本」下的一个可选筛选维度，或者在迁移时合并为标签。**先不做破坏性迁移**，等新界面跑顺了再决定。

---

## 5. 视觉系统重设计

### 5.1 方向：从「杂志馆」到「纸白 · 高可读」

**保留暖纸的温度，去掉装饰。** 现在的问题是暖纸被推到了极端（米色背景 + 纸纹 + 手绘笔刷图标 + 四色卡片），结果不是"优雅"而是"用力"、且牺牲了可读性。

### 5.2 色板（替换 `WeijianTheme.kt`）

**亮色**

| 令牌 | 新值 | 旧值 | 说明 |
|------|------|------|------|
| `Background` | `#FBFAF8` | `#F4EFE6` | 近乎白的暖底，去掉大面积米色 |
| `Surface` | `#FFFFFF` | `#EAE2D4` | 卡片纯白，与背景拉开 |
| `SurfaceAlt` | `#F2F0EC` | — | 次级填充（新令牌） |
| `Outline` | `#E4E0D8` | — | 描边/分隔线（新令牌，替代 Separator 语义） |
| `PrimaryText` | `#1F1E1C` | `#4A463F` | 更黑，对比度 ~15:1 |
| `SecondaryText` | `#5C5952` | `#8A97A5` | ~7:1 |
| `TertiaryText` | `#8A867E` | `#A6A29A` | **~4.6:1（原来是 2.0:1）** |
| `Accent` | `#2F4A6D` | `#3A4657` | **唯一强调色**，藏青 |
| `AccentSoft` | `#EEF2F7` | — | 选中底色（新令牌） |
| `Highlight` | `#F5E6C8` | — | 赭黄**降级为高亮底色**，不再做图标色 |
| ~~`CardBlueGray`~~ | 删除 | `#D9DEE3` | 无语义装饰色 |
| ~~`CardPinkGray`~~ | 删除 | `#E5DCD4` | 同上 |
| ~~`CardWarmGray`~~ | 删除 | `#E0DBD2` | 同上 |
| ~~`CardSage`~~ | 删除 | `#DDE3DA` | 同上 |
| ~~`Mustard`~~ | 删除 | `#C9A64F` | 与 Ochre 职责重叠 |
| `Ochre` | `#B98B4E` | `#B98B4E` | 保留，但只用于"高亮/选中标记"，不再当图标色 |

**暗色**

| 令牌 | 新值 |
|------|------|
| `Background` | `#16161A` |
| `Surface` | `#1E1E23` |
| `SurfaceAlt` | `#26262C` |
| `Outline` | `#33333A` |
| `PrimaryText` | `#ECEAE5` |
| `SecondaryText` | `#B3B0A9` |
| `TertiaryText` | `#8C8983` |
| `Accent` | `#8FB3DC` |
| `AccentSoft` | `#1B2530` |

### 5.3 字阶（替换 `MagazineType.kt`）

| 令牌 | 字体 | 字号/行高 | 字重 | 用途 |
|------|------|-----------|------|------|
| `Display` | Serif | 26/32 | Medium | 页面大标题（唯一保留杂志感的地方） |
| `Title` | Serif | 20/26 | Medium | 笔记标题 |
| `Heading` | Sans | 16/22 | Medium | 分组标题 |
| `BodyLarge` | Sans | 17/26 | Regular | 编辑器正文 |
| `Body` | Sans | 15/23 | Regular | 列表正文（从 14 提到 15，中文小字号可读性） |
| `Label` | Sans | 13/18 | Medium | 按钮/标签 |
| `Caption` | Sans | 12/16 | Regular | 元信息（配新 TertiaryText） |

**保留衬线**（这是微简的辨识度），但**只用在标题**，正文一律无衬线。

### 5.4 组件规范

| 组件 | 规范 |
|------|------|
| 列表项 | 行高 56dp，图标 20dp，标题 Body / 副标题 Caption，右侧 chevron，**无卡片阴影**，靠 Outline 分隔 |
| 卡片 | 只用 `Surface` + 1dp `Outline` 圆角 12dp，**零阴影** |
| 弹窗 | 圆角 16dp（现 20dp），按钮顺序：主操作在右 |
| 底栏 | Material3 `NavigationBar`，高 64dp，图标 22dp，标签 11sp |
| 工具栏 | 编辑器底部 56dp 图标条 + 「格式」入口 |
| 图标 | **统一用 `Lucide` 线性图标**，弃用 `MagazineIcons` 手绘笔刷 |
| 纸纹 | **只在编辑器正文区保留**，alpha ≤ 0.02；列表页全部去掉 |

---

## 6. 核心页面设计

### 6.1 今天（收集）

**现状**（`TodayFlowScreen.kt:87-118`）：暖纸底 + 纸纹 → 顶栏（**只有搜索/设置两个图标**，无返回）→ **150dp 水彩头图**（5 组按 dayOfYear 轮换）→ 英文标题 + 斜体副标题 → **四纸片捕获**（文字/手写/图片/语音）→ 日期分组时间线（今天/昨天/yyyy/MM/dd）→ 笔记行（7dp 类型色点 + 标题 + 斜体时间 + 长按删除）→ 末尾「+ 新建笔记」。

**问题**：水彩头图占 150dp（占屏 1/4），每组英文硬编码；四纸片捕获是"创建入口"，但和「+ 新建笔记」重复；没有行内快速输入。

**方案**：

```
┌────────────────────────────────┐
│  今天                    🔍  ⚙  │  ← 标题 + 2 图标
├────────────────────────────────┤
│  ✎ 记一笔…                      │  ← 常驻输入框（行内展开成编辑器）
│                                │
│  ┌──────────────────────────┐  │
│  │ 14:20  买咖啡          ✎ │  │  ← 今日时间线
│  │ 09:05  项目进度更新    ✍ │  │
│  └──────────────────────────┘  │
│         （空态：插画 +         │
│          "今天还没有记录"）    │
└────────────────────────────────┘
```

- **删掉 150dp 水彩头图**（换成标题栏），把空间还给内容；`MagazineArt.kt` 的 5 组图降级为可选主题背景
- **常驻输入框**：点一下就地展开成全屏编辑器，写完自动收起并插入时间线 —— 这是"收集"环节零摩擦的关键
- 四纸片捕获**合并进输入框**（输入框里展开工具选择手写/图片/语音）
- 时间线条目行内直接显示类型图标（手写/图片/语音），不再用 7dp 色点（色点在暗色下几乎不可见）
- 平板：左 320dp 列表 + 右编辑器（沿用 `NotebookView.kt:439-469` 现有双栏逻辑，手机改为全屏覆盖 `:470-473`）

### 6.2 笔记（沉淀）

```
┌────────────────────────────────┐
│  笔记              ＋    ⚙     │
├────────────────────────────────┤
│  全部  笔记本  标签  收藏  私密   │  ← 分段控件（横向滚动）
├────────────────────────────────┤
│  ▸ 今天                      3  │
│    买咖啡                      │
│    项目进度更新                │
│  ▸ 昨天                      2  │
│    …                           │
│  ▸ 更早                     18  │
│    …                           │
└────────────────────────────────┘
```

- **默认「全部」按时间倒序分组**（今天/昨天/更早）—— 这是最常用的视图
- 「笔记本」分段 → 左侧笔记本列表 + 右侧笔记列表（双栏，平板上一栏）
- 「标签」分段 → 标签云 + 该标签下的笔记
- 「收藏」分段 → 收藏的笔记
- 「私密」分段 → 隐私锁保护的笔记
- 每行：标题 + 1 行预览 + 右侧时间戳（对比度已修正）+ 附件/手写小图标

### 6.3 搜索（查找）

```
┌────────────────────────────────┐
│  ⌕ 搜索笔记…                    │
│                                │
│  最近搜索                       │
│  [项目进度]  [买咖啡]  …        │
│                                │
│  标签                           │
│  #工作(12) #想法(5) #生活(8)     │
│                                │
│  ─────────────────────         │
│  筛选：时间 ▾  笔记本 ▾  标签 ▾  │
└────────────────────────────────┘
```

- 结果实时（现有 `SearchScreen.kt` 已有基础）
- 结果项显示**命中片段高亮**（新增）
- 点结果 → 直达编辑页并把光标定位到命中处（新增）

### 6.4 编辑器

**现状**：顶栏 = 返回 + **编辑/预览分段控件** + ⋯ 菜单（删除/历史/分享便签/锁定，`:263-340`）；标题 24sp Serif（`:343-372`）；元信息行（`:375-387`）；附件卡（`:392-406`）；输入区 WYSIWYG（`:467-507`）；底部浮动胶囊工具栏 17 按钮（`:530-533`, `:906-991`）。

**方案**：

```
┌────────────────────────────────┐
│  ←   无标题笔记        ⋯        │  ← 标题行（标题直接在这里编辑）
├────────────────────────────────┤
│                                │
│  正文区（纸纹 ≤0.02）            │
│                                │
├────────────────────────────────┤
│  B  I  H  •  [格式]             │  ← 4 常用 + 格式面板入口
└────────────────────────────────┘
```

**改动要点**：
- **删掉「编辑/预览」分段控件**——WYSIWYG 之后两模式渲染相同，留着只会让人困惑（`PageEditor.kt:263-340`）
- **工具栏分层**：
  - **常驻 4 个**：粗体 / 斜体 / 标题 / 列表
  - **「格式」面板**（底部弹出，2×N 网格）：下划线、删除线、待办、引用、代码块、分割线、表格、链接、图片、附件、字号±、撤销/重做、收藏
  - 收藏从工具栏移到 ⋯ 菜单（它不是高频格式操作）
- 胶囊**改通栏扁平方**（圆角 0 或 12dp），不再用 `BottomCenter` 悬浮胶囊——悬浮胶囊在小屏上会压住正文最后一行
- **先拆文件**：把 `PageEditor.kt`（1654 行）拆成 `PageEditor.kt`（状态与编排）+ `EditorToolbar.kt` + `EditorDialogs.kt` + `EditorFormatPanel.kt`，再改 UI

### 6.5 设置

现结构保留（语言 / 备份 / 隐私密码 / 合规中心 / 版本 / 检查更新），但：
- 「检查更新」新增（已实现）
- 「会员中心」**移除**
- 新增「外观」分段（主题模式 / 字体 / 文字大小 / 纸张风格）——现已有孤儿字符串 `appearance_*` 可复用

---

## 7. 功能路线图

### P0 — 界面彻底改版（这一轮的核心）

| # | 任务 | 主要改动文件 | 风险 | 工作量 |
|---|------|-------------|------|--------|
| T0 | **修好断链**：先让书架页可达（临时在今日流顶栏加一个「笔记本」入口），再做 T1 | `NotebookView.kt` | 低 | 0.5d |
| T1 | **底部导航**：加 Material3 `NavigationBar`，3 Tab 切换 | `AppNavigation.kt`、`XingzhouScaffold.kt`（改名 `AppTabs.kt`）、`NotebookView.kt` | 低 | 0.5d |
| T2 | **设计令牌重写**：新色板 + 字阶 + 新增 `Outline`/`SurfaceAlt`/`Accent`/`AccentSoft`/`Highlight` | `WeijianTheme.kt`、`MagazineType.kt`（改名 `AppType.kt`） | **中**（443 处 `TuruyTheme`→`WeijianTheme` 引用要跟着改令牌名） | 1d |
| T3 | **对比度修正**：`TertiaryText` 等全部文字色过 WCAG AA | 同 T2 | 低 | 0.5d |
| T4 | **纸纹收敛**：列表页去掉 `.paperGrain()`，编辑器保留 alpha ≤0.02 | `NotebookView.kt`、`NotebookShelfScreen.kt`、`SettingsScreen.kt`、`PaperGrain.kt` | 低 | 0.5d |
| T5 | **图标统一**：编辑器工具栏等处 `MagazineIcons.*` → `Lucide.*`；删 `MagazineIcons.kt` | `PageEditor.kt`、`MagazineIcons.kt` | 低 | 0.5d |
| T6 | **工具栏分层**：常驻 4 个 + 「格式」面板；**先拆 `PageEditor.kt`（1654 行）再改** | `PageEditor.kt` → 拆 4 个文件 | 中 | 1.5d |
| T7 | **列表页重做**：统一行高/字号/间距/分隔线，新「全部笔记」列表 | 新增 `AllNotesList.kt` | 中 | 1.5d |
| T8 | **删除会员残留**：`membership_*` / `activation_*` 字符串与 `Member*` 组件 | `strings.xml` ×3 | 低 | 0.5d |
| **T9** | **接上已写好的通用组件**：`EmptyState` / `ErrorStateCard` / `ShimmerPlaceholder` / `StatefulLazyColumn` 接入各页 | `presentation/components/*` + 各页面 | 低 | 1d |
| **T10** | **修死代码**：删除不可达的 `AttachmentSheet` 路径、或修好 `showAttachmentSheet`；**接通收藏功能**（`toggleFavorites` 无调用 → 收藏是死的）；补齐或删除空的 Find 实现 | `NotebookView.kt`、`NotebookViewModel.kt`、`EditorActions.kt` | 低 | 1d |
| **T11** | **本地化补齐**：19 个模板的中文硬编码 → 三语资源；`MagazineArt` 英文标题 → 三语资源 | `NoteTemplates.kt`、`MagazineArt.kt`、`strings.xml` ×3 | 低 | 1d |
| **T12** | **立间距令牌**：把 `Spacing.kt` 真正用起来，消灭散写 dp | `Spacing.kt` + 各页面 | 低 | 0.5d |

### P1 — 功能补齐（第二批）

> **实施状态（2026-11-04）**：F1 ✅ 本轮完成（单篇 Markdown 导出，SAF + YAML frontmatter）；F2 ✅ 已完成（双向链接 + 反链面板）；F5 ◐ 部分完成（命中高亮 + 摘要居中截取 ✅；光标定位 ⏳ 未做）；F3 / F4 / F6 ⏳ 未做。


| # | 任务 | 说明 | 工作量 |
|---|------|------|--------|
| F1 | **单篇 Markdown 导出** | 一篇笔记 → 标准 `.md`（含 front-matter：tags / created / updated）→ 存到「文件」或直接分享。这是"文件即数据"的兑现 | 1d |
| F2 | **双向链接 `[[ ]]`** | 输入 `[[` 弹出笔记选择；笔记页底部「反向链接」区列出引用了本页的笔记。表结构：`notes.links`（JSON 数组）或独立 `note_links` 表 | 2d |
| F3 | **笔记属性面板** | 标题下方可折叠的属性区：标签 / 提醒时间 / 关联笔记本 / 置顶 / 私密 / 收藏 | 1.5d |
| F4 | **标签与收藏统一入口** | 见 4.2「笔记」Tab 的分段 | 0.5d |
| F5 | **搜索增强** | 命中高亮 + 光标定位 + 多维筛选 | 1d |
| F6 | **分区层降级** | UI 不再暴露「分区」；提供一次性迁移把 sections 折叠进标签（**需用户拍板是否执行**） | 0.5d（不含迁移） |

### P2 — 长期（第三批）

| # | 任务 | 参考 | 工作量 |
|---|------|------|--------|
| G1 | **WebDAV 自动同步 + 冲突处理** | Joplin 的同步后端设计 | 3-5d |
| G2 | **手写笔迹内嵌为 SVG** | 让手写笔记导出成真正可读的 .md | 1.5d |
| G3 | **MCP server（让外部 AI 读写笔记）** | lapisnote | 2d |
| G4 | **自定义模板 / 模板库** | — | 1d |
| G5 | **平板双栏适配** | 笔记本列表 + 笔记列表并排 | 2d |

---

## 8. 实施顺序与验收

### 8.1 批次划分

```
批次 0（止血，0.5 天）      T0  → 让书架页先可达
   ↓ 验收：正常交互能进「笔记本」页
批次 1（视觉地基，2 天）    T2 → T3 → T4 → T5 → T12
   ↓ 验收：全 App 文字对比度 ≥ 4.5:1；无手绘笔刷图标；列表无纸纹；间距走令牌
批次 2（导航与列表，3 天）  T1 → T7 → T9
   ↓ 验收：底部 3 Tab 可见可切；「全部笔记」能按时间/笔记本/标签/收藏浏览；加载/空/错误态统一
批次 3（编辑器，2 天）      T6（先拆 PageEditor.kt 再改工具栏）
   ↓ 验收：小屏 5.1" 上工具栏不横滚；17 个功能全在「格式」面板里可达；编辑/预览双模式已删
批次 4（清理，2 天）        T8 + T10 + T11 + 空目录 + 死代码
   ↓ 验收：grep membership/activation/premium 零命中；模板中英法三语齐全；收藏功能真的能用
批次 5（功能，3 天）        F1 → F4 → F3 → F5 → F2
批次 6（P2 按需）           G1 / G2 / G4
```

### 8.2 会被测试卡住的地方（改 UI 前必读）

现有单测锁死了这几处，**改之前先确认不会踩**：

| 测试 | 锁死了什么 | 对改版的影响 |
|------|-----------|-------------|
| `WysiwygTransformationTest`（9 例） | WYSIWYG 输出与原文**长度严格 1:1**；待办→☐/☑；分割线→———；列表符→•；超长降级纯文本；明暗切换仍 1:1 | **硬约束**。任何改动编辑器渲染方式（拆 `WysiwygTransformation`、改标记语法）的方案都会红。这是光标/IME 正确性的地基，不可动 |
| `EditorHistoryManagerTest`（9 例） | 去重入栈、上限丢最旧、undo/redo 往返、push 清 redo、空栈不抛 | 拆 `PageEditor.kt` 时别把 `EditorHistoryManager` 逻辑挪走 |
| `AppleNotesStyleTest`（3 例） | `GroupRadiusDp=20`、`SearchRadiusDp=16`、行内边距 10、`ListIconSizeDp=30`/`ListIconGlyphSizeDp=17`、`DialogMaxHeightDp≤320` | **T5/T7 会撞上**。新圆角/行高/图标尺寸改完要同步更新这些常量与断言 |
| `PermissionDisclosureTest`（2 例） | 断言源码引用 + strings.xml 原文「同意并选择文件 / 拒绝并取消 / 同意并继续」 | 动权限披露文案即红（T11 注意别碰这几条） |
| `DynamicAppearancePolicyTest`（1 例） | 锁 `MainActivity.kt:299-303` 的动态取色判定 | 动 MainActivity 主题逻辑即红 |

**好消息**：**Tab 结构、工具栏按钮、弹窗都没有被测试锁死** —— 导航和工具栏重做是安全的。

### 8.3 每批次统一验收命令

```powershell
cd D:\bianchen\xiangmu\first
.\gradlew.bat --no-daemon assembleDebug testDebugUnitTest assembleRelease
```

外加：
- 新增/修改的 UI 行为要有单测（沿用现有 `app/src/test/java/.../presentation/` 的源码断言模式）
- 三语 strings key 数一致、无重复
- 截图对比：每批次留 3 张（亮色首页 / 暗色列表 / 编辑器）放 `docs/design/screenshots/`
- **对比度自查**：新增/改动任何文字色，必须满足正文 4.5:1、大字 3:1

---

## 9. 明确不做的事

| 不做 | 原因 |
|------|------|
| 账号 / 登录 / 云同步服务 | 与"永久免费无账号"承诺冲突；且需要服务器运维 |
| 任何付费点 / 订阅 / 激活码 | 已定永久免费 |
| 引入 AI 在线推理 | 要联网、要密钥、要服务器；与本地优先冲突 |
| 图表 / 报表 / 数据分析 | 是旧记账功能的遗产，已下线就别复活 |
| 协作 / 分享账号 | 单机工具不做多人 |
| 彻底重写数据层 | Room + Markdown 存储没问题，重写风险大于收益 |

---

## 10. 改造者避坑清单

**路径订正**（实测，文档里的老路径已失效）：
- `EmptyState` / `ErrorStateCard` / `ShimmerPlaceholder` / `StatefulLazyColumn` 在 `presentation/components/`，**不在** `presentation/common/`
- 主题对象是 `presentation/notebook/WeijianTheme.kt` + `presentation/theme/MemoAppTheme.kt` 两个，不是 `TuruyTheme.kt`

**深链契约**：改导航时别忘了 `notebook_view?tab={tab}&openNote={noteId}` 这两个 query 参数——
`NotebookView.kt:129` 用 `tab=notebooks` 切书架、`:295-311` 用 `create_type` 走桌面小部件/快捷方式创建、
`PrivateNotesScreen.kt:100` 用 `openNote=` 直达私密笔记。这三条外部入口必须继续工作。

**签名与升级**：`app/build.gradle.kts` 的 keystore 路径、别名、`REQUEST_INSTALL_PACKAGES` 权限
（v2.0.548 新增，用于应用内更新）都别动，否则老用户覆盖升级会失败。

**别碰的硬约束**：`WysiwygTransformation` 的 1:1 长度不变量（见 8.2）。

---

## 11. 现状未核查项

本次为**纯静态阅读**，未运行构建、未跑真机、未截图。以下未核查：
- `values-en` / `values-fr` 的文案质量（只核对过 key 数一致、无缺失）
- `AppleNotesStyle.kt` 与 `presentation/note/components/` 的视觉细节
- `presentation/privacy/`、`presentation/handwriting/` 的完整内部结构（仅按调用关系扫读）
- 现有 UI 的实际观感（没有真机截图，所有视觉判断基于代码里的令牌值与布局参数）
- 水彩头图 `MagazineArt` 的 5 组图具体长什么样

> 界面方案的第一件事应该是**装上真机截一次图**。上面的诊断全部来自代码，视觉判断（"太米""太用力"）需要截图来确认。

---

## 12. 需要你拍板的 3 件事

1. **「分区」层怎么处理？**
   - A（推荐）：UI 上彻底隐藏，数据库保留不动（0 风险，不删数据）
   - B：迁移合并进标签，删掉 `sections` 表和 `notes.section_id`（干净，但动数据）

2. **视觉方向确认**：暖纸去掉米色和纸纹 → 改成"纸白 · 高可读"，保留衬线标题。还是要更"杂志"的暖色（保留米色底、只修对比度）？

3. **双向链接做不做？** 这是本方案里开发量最大的新功能（2 天 + 一张新表），但它是"笔记 App 变知识库"的关键一步。做 / 不做 / 放 P2？

---

## 附：现状关键数据（供对照）

| 项 | 现状 |
|---|---|
| Kotlin 文件 | 104（`app/src/main/java`） |
| 代码行数 | 约 19,000 |
| Room | v92，5 表：`notes` / `users` / `note_categories` / `note_revisions` / `sections` |
| 导航 route | **8 条**（`notebook_view` / `settings` / `compliance_center` / `compliance_document` / `privacy_password` / `private_notes` / `backup_settings` / `language_settings`） |
| 顶级 Tab | 2（`TodayFlow` / `Shelf`），**底部导航已删除，且书架页当前无 UI 入口** |
| 字符串 | 267 key × 3 语言（另有 19 个模板 + 5 组头图硬编码中文/英文） |
| 单测 | 11 类 / 46 例 |
| 权限 | 4 项自有 + 7 项库合并 |
| 依赖 | 无第三方 UI 库（纯 Compose + Material3） |
| 死代码 | `ShimmerPlaceholder` / `EmptyState` / `ErrorStateCard` / `StatefulLazyColumn` / `AttachmentSheet` / `toggleFavorites` / `EditorAction.Find` 全部零调用 |
