# 微简 Weijian — 更好的替代项目推荐（20 个）

> 日期：2026-11-08（第 21 轮）
> 上游：`2026-11-08-component-evaluation.md`（你给的 17 个组件的评估）
> 状态：**仅调研与推荐，未改任何代码**。等你挑完再动手。
> 依据：全部为 **GitHub API 实测**（star / 最后推送 / 许可 / issue 数 / 根目录结构 / README 依赖坐标），不是凭记忆

---

## 0. 一句话结论

> **这 20 个里，有 3 个真正值得进微简的候选清单**：
> **① `compose-rich-editor`（富文本编辑器）**、**② `multiplatform-markdown-renderer`（Markdown 渲染）**、**③ `compottie`（Compose 原生 Lottie）**。
>
> **其余 17 个是「同类产品参考」**——不是要引入的依赖，而是**要看它们怎么做的竞品与同类实现**（joplin / markor / orgzly / Omni-Notes / solomd 等），
> 它们对微简的价值在**设计与交互的参照**，不在代码复用。

**为什么这么分**：上一轮已经确认微简是**纯 Compose + 自研 Markdown 渲染**的形态。
能「替换掉微简现有做法」的库，价值远大于「多一个功能」的库；
而纯功能库（图表/媒体/文件选择器）除非微简真的要做那个功能，否则加了就是负担。

---

## 1. 候选总表（20 个，全部实测）

| # | 项目 | ★ | 最后推送 | 许可 | 类型 | 对微简的判断 |
|---|---|---|---|---|---|---|
| 1 | **joplin/joplin** | 57,071 | 2026-11-07 | AGPL-3.0 | 笔记 App | 📖 **竞品参照**（不是依赖）：端到端加密 + 本地优先 + 插件的完整形态 |
| 2 | **gsantner/markor** | 6,394 | 2026-11-06 | GPL-3.0 | Markdown App | 📖 **竞品参照**：纯文件式 Markdown 笔记的极简范式 |
| 3 | **plainhub/plain-app** | 7,156 | 2026-11-07 | AGPL-3.0 | 笔记 App | 📖 竞品参照：自托管同步 + Web 端 |
| 4 | **federicoiosue/Omni-Notes** | 2,808 | 2026-11-06 | GPL-3.0 | 笔记 App | 📖 竞品参照：FOSS 笔记的分类/标签体系 |
| 5 | **orgzly/orgzly-android** | 2,819 | 2026-01-29 | GPL-3.0 | 大纲笔记 App | 📖 竞品参照：**大纲式笔记**（与微简的大纲功能同源思路） |
| 6 | **LinwoodDev/Butterfly** | 2,092 | 2026-11-06 | AGPL-3.0 | 笔记 App | 📖 竞品参照：极简 + 跨平台 |
| 7 | **zhitongblog/solomd** | 1,515 | 2026-11-07 | MIT | Markdown 编辑器 | 📖 竞品参照：Tauri 本地优先 + Obsidian 替代 |
| 8 | **Kin69/EasyNotes** | 1,080 | 2026-01-25 | GPL-3.0 | 笔记 App | 📖 竞品参照：**纯 Compose MVVM 笔记**（架构最像微简） |
| 9 | **Crustack/NotallyX** | 792 | 2026-11-07 | GPL-3.0 | 笔记 App | 📖 竞品参照：极简 + 任务清单合一 |
| 10 | **YangDai2003/OpenNote-Compose** | 781 | 2025-09-17 | GPL-3.0 | Markdown App | 📖 竞品参照：Compose 版 Markdown 笔记 |
| 11 | **Shouheng88/MarkNote** | 918 | 2021-11-11 | AGPL-3.0 | Markdown App | ⛔ **已停更 5 年**（2021-11），仅作历史参考 |
| 12 | **qinci/MarkdownEditors** | 1,581 | 2016-12-15 | Apache-2.0 | Markdown App | ⛔ **已停更 10 年**，无参考价值 |
| 13 | **MohamedRejeb/compose-rich-editor** | 1,867 | 2026-11-02 | Apache-2.0 | **Compose 富文本编辑器** | ✅ **候选 ①**：微简最缺的能力 |
| 14 | **MohamedRejeb/Calf** | 1,753 | 2026-11-06 | Apache-2.0 | **Compose 自适应布局** | ✅ **候选 ②**：平板三栏的成熟解法 |
| 15 | **mikepenz/multiplatform-markdown-renderer** | 1,132 | 2026-11-07 | Apache-2.0 | **Compose Markdown 渲染** | 🟡 **候选 ③**：可能替代自研渲染器（**但有硬伤，见 §3**） |
| 16 | **alexzhirkevich/compottie** | 700 | 2026-11-04 | MIT | **Compose Lottie** | 🟡 **候选 ④**：比 airbnb 原版轻，纯 Kotlin 渲染 |
| 17 | **patrykandpatrick/vico** | 3,200 | 2026-11-06 | Apache-2.0 | Compose 图表 | ❌ 不要：微简无图表需求（回顾面板是纯数字，不是图表） |
| 18 | **Kamel-Media/Kamel** | 795 | 2026-10-29 | Apache-2.0 | Compose 媒体加载 | ❌ 不要：微简已用 Coil，且只需加载本地图片 |
| 19 | **ChochaNaresh/FilePicker** | 177 | 2026-07-11 | Apache-2.0 | 文件选择器 | ❌ 不要：微简用系统 SAF（`OpenDocument` / `OpenDocumentTree`），够用 |
| 20 | **AndroidMath** | 208 | 2025-12-22 | MIT | LaTeX 公式渲染 | 🟡 保留上一轮结论：**唯一修「公式假渲染」的方案**，但走 JitPack 有风险 |

---

## 2. 三个真正值得考虑的（详细）

### 候选 ① `MohamedRejeb/compose-rich-editor` —— 微简最缺的能力

| 项 | 实测 |
|---|---|
| 仓库 | `MohamedRejeb/compose-rich-editor` ★1,867，forks 162 |
| 最后推送 | **2026-11-02**（活跃） |
| 许可 | **Apache-2.0**（商用友好） |
| 分发 | **Maven Central**：`com.mohamedrejeb.richeditor:richeditor-compose:1.1.0` |
| 形态 | Compose + Compose Multiplatform（Android/iOS/Desktop/Web） |
| 模块 | `richeditor-compose` / `richeditor-compose-coil3` / `richeditor-compose-json` |

**微简缺什么**：现在的编辑器是**纯文本 Markdown**（自研 `WysiwygRenderer` 渲染预览）。
用户要「选中文字 → 加粗」时，实际做的是**插入 `**` 标记**（`EditorAction.Bold` → `WysiwygTransformation`）。
WYSIWYG 富文本编辑器是 Notion / Obsidian 体验的标配，微简目前没有。

**但有三个真问题必须说清楚**：

| # | 问题 | 严重度 | 说明 |
|---|---|---|---|
| 1 | **与微简的 Markdown 模型冲突** | 🔴 高 | 微简的正文**就是 Markdown 源码**（存进数据库、导出成 .md）。富文本编辑器存的是**富文本内部模型**，要转回 Markdown 得写双向转换器 —— 这是**最容易出错**的地方（粗体、列表、嵌套、代码块转一圈就丢格式）。 |
| 2 | **与自研渲染器冲突** | 🔴 高 | 预览态现在是 `WysiwygRenderer`（11 种块级类型）。若编辑态换成富文本、预览态还是 Markdown 渲染器，**两边会长得不一样**。 |
| 3 | **依赖体积** | 🟡 中 | 引入 `richeditor-compose` + `richeditor-compose-json`（HTML 序列化）会带 JSON 解析依赖；APK 会长多少**需实测**（微简现在 2.75 MB，这个比例敏感） |

**结论**：**先不要。** 微简的「Markdown 即真相源」是它区别于 Notion 类产品的**根本设计**（导出即标准 .md、数据不锁死）。
为了富文本而引入双向转换器，等于给这个根本设计加一层最容易出错的转换 —— 收益（选中加粗不用记语法）不值这个风险。
**若要做**，正确路径是**在 Markdown 语法层做**（比如选中文本时给个「加粗」按钮插入 `**` 并选中标记内文本 —— 这正是 `WysiwygTransformation` 已经在做的事），
把「所见即所得」的诉求在**现有模型内**满足，而不是换编辑器。

> **但这个项目值得抄设计**：它的 `RichTextState` / `RichTextEditor` 抽象（光标、选区、样式 span 的统一模型）
> 是做「编辑态 ↔ 渲染态 1:1」的好范式 —— 微简的自研渲染器正是在解决同一个问题，可以借鉴它的**状态抽象**而不引入它的**存储模型**。

---

### 候选 ② `MohamedRejeb/Calf` —— 平板三栏的成熟解法

| 项 | 实测 |
|---|---|
| 仓库 | `MohamedRejeb/Calf` ★1,753 |
| 最后推送 | **2026-11-06**（活跃） |
| 许可 | Apache-2.0 |
| 定位 | 「自适应 UI 库」—— 让一套界面在手机 / 平板 / 折叠屏 / 桌面自动变形 |

**微简的现状**：平板三栏**已经自己实现了**（`NotebookView.kt` 的 `isExpanded`（≥840dp）/ `isTablet`（600–839dp）两档断点 + `BoxWithConstraints`）。
Calf 做的事和微简做的事**高度重叠**。

**差异在哪**：
| 维度 | 微简自研 | Calf |
|---|---|---|
| 断点定义 | 硬编码 600 / 840 dp 两档 | **窗口尺寸类别**（compact / medium / expanded），跟随系统折叠屏/桌面模式 |
| 折叠屏展开 | 不会自动适配（断点只看宽度） | **支持**（监听 WindowSizeClass 变化） |
| 组件覆盖 | 只有自己用到的几个 | 一整套自适应容器、列表-详情、导航栏等 |
| 学习成本 | 零（自己的代码） | 要读它的 API 与心智模型 |

**结论**：**不建议整体引入**，但**值得抄两个点**：
1. **用 `WindowSizeClass` 而不是硬编码 dp 断点** —— 折叠屏展开时微简现在不会自动变三栏（宽度够才会，但系统给的 expanded 类别更准）。
2. **折叠屏展开/合上的状态保持** —— 微简现在靠 `rememberSaveable` 撑着，展开时编辑器内容可能丢。

> **正确做法**：**只加 `androidx.compose.material3:material3-window-size-class`**（官方库，几十 KB），
> 把断点判断从硬编码 dp 换成官方 size class —— 不引第三方 UI 框架，但拿到官方断点语义。

---

### 候选 ③ `mikepenz/multiplatform-markdown-renderer` —— 可能替代自研渲染器？

| 项 | 实测 |
|---|---|
| 仓库 | `mikepenz/multiplatform-markdown-renderer` ★1,132 |
| 最后推送 | **2026-11-07**（当天，活跃） |
| 许可 | Apache-2.0 |
| 分发 | **Maven Central**：`com.mikepenz:multiplatform-markdown-renderer:0.43.0`（+ `-m2` / `-m3` 变体） |
| 依赖 | README 自称「**Lightweight** - Minimal dependencies and optimized for performance」 |
| 特点 | commonmark-java 规范、插件化、Compose 原生渲染（`-m3` 走 Material3） |

**它比 Markwon 强在哪**：① **Compose 原生**（不是 Spannable 绑 TextView）；② **活跃维护**（2026-11-07）；③ **Maven Central**（不是 JitPack）；④ 支持 Compose Multiplatform。

**但对微简有一个硬伤**：

> 微简的渲染器是**编辑器的一部分**，不是「预览器」。
> 它必须在编辑态做到「光标偏移 ↔ 渲染位置」1:1 —— 大纲跳转、块引用定位、撤销回滚全依赖这个。
> **multiplatform-markdown-renderer 是纯渲染器**，它只给你「Markdown → Compose 树」，
> **给不了「这段渲染对应原文哪几个字符」**（也就是微简需要的那张偏移映射表）。

**结论**：**不替代自研渲染器。** 但**值得做一次对照测试**：
把微简渲染器当前**覆盖不到**的 Markdown 边界（嵌套列表、引用里套代码块、HTML 实体、转义字符）
列出来，跟这个库的解析结果对比 —— **如果自研解析器在这些边界上确实出错**，
那就说明**至少该借它的解析层**（把 commonmark-java 的 AST 拿过来，自己做偏移映射），
而不是引入整个渲染层。

> 这是**「用它的解析，不换它的渲染」**的路子：能拿到 CommonMark 的完整语义，
> 又保住微简的偏移映射这个核心资产。

**具体要验证的 5 个边界**（写单测对照）：
1. 嵌套无序列表（`- a` 里再嵌 `- b`）
2. 引用里套代码块
3. 行内代码里的 `*` `_`（不该被当强调）
4. 转义字符 `\*文字\*`
5. 表格里的 `\|` 转义

---

### 候选 ④ `alexzhirkevich/compottie` —— 比 airbnb 原版更适合微简

| 项 | airbnb/lottie-android | **compottie** |
|---|---|---|
| ★ | 35,769 | 700 |
| 最后推送 | 2026-02-15 | **2026-11-04** |
| 许可 | Apache-2.0 | **MIT** |
| 分发 | Maven Central | **Maven Central**：`io.github.alexzhirkevich:compottie` |
| 渲染 | Android 原生 View 解析 + Canvas | **纯 Kotlin 解析 + Compose 渲染** |
| 关键模块 | `lottie`（全量） | `compottie-lite` / `compottie-dot` / `compottie` |

**compottie 的核心优势**：`compottie-dot` 是**纯 Kotlin 实现的 Lottie 渲染**（不依赖 Android 的 `LottieCompositionFactory`），
体积远小于 airbnb 原版，且能跑 Compose Multiplatform。

**对微简的价值**：如果将来要做**引导动画 / 成就动画 / 空态插画**，compottie 是更合适的选择 —— MIT 许可更宽松、纯 Kotlin、可裁剪模块。

**结论**：**暂不加**（微简当前零动效需求），但**记在候选清单第一位**，
将来真要动效时**优先选它而不是 airbnb/lottie-android**。

---

## 3. 值得「看」但不该「抄」的竞品（12 个）

这些是**同类产品**。它们的价值是：**看成熟产品怎么处理微简正在纠结的问题**。

| 项目 | 看什么 | 对微简的具体问题 |
|---|---|---|
| **joplin**（★57k, AGPL） | 端到端加密 + 本地优先 + 插件体系的完整形态 | 微简的「永久免费 + 数据归自己」如何在有同步的情况下仍成立（答案：**不提供同步，只给导出**） |
| **markor**（★6.4k, GPL） | 纯文件式 Markdown 笔记：目录即结构、todo.txt 支持 | 微简的**目录化导出**已经抄了它的形态；还能看它的「快速记录落到单文件」 |
| **orgzly**（★2.8k, GPL） | **大纲式笔记**的双向同步（大纲 ↔ 正文） | 微简有大纲功能但**大纲不能编辑标题**（只能跳转）—— orgzly 做了完整的双向 |
| **Omni-Notes**（★2.8k, GPL） | FOSS 笔记的分类/标签/搜索三层 | 微简的标签抽屉刚做完，可以对比它的标签管理交互 |
| **plain-app**（★7.2k, AGPL） | 自托管同步 + Web 端 + 端到端加密 | 微简的 WebDAV 方案可参考它的「用户自带服务端」思路 |
| **solomd**（★1.5k, MIT） | Tauri 本地优先 + Obsidian 替代 + **MCP 服务** | 它的 **wikilinks / 白板 / 本地优先**三件套与微简重叠；MIT 许可友好 |
| **EasyNotes**（★1.1k, GPL） | **纯 Compose MVVM 笔记 App** —— 架构最像微简 | 看它怎么做 Compose 的状态管理、导航、主题切换 |
| **NotallyX**（★792, GPL） | 极简 + 任务清单合一 + `AGENTS.md` 驱动 AI 协作 | 它的「笔记 + 待办」合一正是微简在做但没做完的方向 |
| **Butterfly**（★2.1k, AGPL） | 极简 + 跨平台笔记 | 看极简到什么程度算合适 |
| **OpenNote-Compose**（★781, GPL） | Compose 版 Markdown 笔记 | 同上，但它是 Compose 的，可比对渲染实现 |
| MarkNote（★918, 2021） | ⛔ 停更 5 年 | 仅作「Compose 笔记怎么起步」的历史参考 |
| MarkdownEditors（★1.6k, 2016） | ⛔ 停更 10 年 | 无参考价值 |

---

## 4. 明确不推荐的（3 个）

| 项目 | 为什么 |
|---|---|
| **vico**（★3.2k，Compose 图表） | 微简**没有图表需求**。「回顾」面板现在是纯数字统计（今天/7天/30天 各多少字），不需要图表；加图表 = 加依赖 + 加「数据可视化」这个新定位，与「极简」相悖 |
| **Kamel**（★795，Compose 媒体加载） | 微简用 **Coil**，且只加载**本地图片**（附件 URI），不上网络图。Kamel 强在 GIF/视频/SVG/网络媒体 —— 用不上 |
| **FilePicker**（★177） | 微简用**系统 SAF**（`OpenDocument` / `OpenDocumentTree`），已是 Android 标准做法。第三方选择器只是换个 UI，还可能引入权限问题 |

---

## 5. 我的建议（等你拍板）

### 立刻可做（低风险、明确收益）

| # | 做什么 | 依赖 | 收益 | 风险 |
|---|---|---|---|---|
| **A** | 断点判断从硬编码 dp 换成 `material3-window-size-class` | **官方库**，几十 KB | 折叠屏展开能自动变三栏；断点语义跟系统一致 | 低 |
| **B** | 对照 `multiplatform-markdown-renderer` 补 Markdown 解析边界（5 个） | **零依赖**（只是抄它的行为写单测） | 修掉潜在的解析 bug | 低 |

### 值得先验证再决定

| # | 做什么 | 验证方式 | 决策点 |
|---|---|---|---|
| **C** | 是否借 `commonmark-java` 的**解析层** | 先写 5 条边界单测，看微简自研解析器是否真错 | 若真错 → 只借解析层，**不换渲染层**（保住偏移映射） |
| **D** | 是否上公式渲染（AndroidMath） | 先验证 **JitPack 能不能在本机拉到**（上轮的最大未知数） | 拉不到 → 放弃；拉到 → 只在**预览态**启用 |
| **E** | 是否需要富文本 | 先做「选中加粗」按钮（插入 `**` 并选中标记内文本）看够不够用 | 够用 → 永不引入富文本编辑器 |

### 明确不做

- 不引入 `compose-rich-editor`（与「Markdown 即真相源」的根本设计冲突 + 双向转换风险）
- 不引入 `Calf`（微简自研的断点已够；只借官方的 size class 语义）
- 不引入 `multiplatform-markdown-renderer` 作为渲染层（给不了偏移映射）
- 不引入 vico / Kamel / FilePicker（无对应需求）

---

## 6. 一句话总结

> **最值得做的是 A 和 B：**
> **A** 用官方 `material3-window-size-class` 换掉硬编码断点（几十 KB，解决折叠屏）；
> **B** 对照 `multiplatform-markdown-renderer` 的解析行为，给自研解析器补 5 个边界单测（零依赖，可能顺手修 bug）。
>
> **最不该做的是引入富文本编辑器** —— 微简的价值就是「正文即 Markdown」，为了「所见即所得」引入双向转换器，
> 是拿根本设计去换一次性体验。

---

## 附录：本轮实测记录（可复核）

| 数据 | 来源 |
|---|---|
| 全部 ★ / pushed / license / issues | `api.github.com/repos/<owner>/<repo>` |
| 候选池 | `api.github.com/search/repositories?q=<关键词>&sort=stars` |
| 依赖坐标（Maven Central / JitPack） | 各仓库 README 的 `dependencies { }` 段 |
| 模块结构 | `api.github.com/repos/<owner>/<repo>/contents/` |
| 微简现状（纯 Compose / 自研渲染 / Coil / DataStore / minSdk 26 / 2.75 MB） | 本仓库源码实读 |
