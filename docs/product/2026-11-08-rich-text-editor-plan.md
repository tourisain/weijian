# 微简 Weijian — 富文本编辑器接入方案（第 21 轮）

> 日期：2026-11-08
> 决策：**用户已拍板** —— 富文本编辑器要做，Markdown 那套舍弃；B/C 按建议做
> 前置调研：`2026-11-08-component-evaluation.md`、`2026-11-08-better-alternatives.md`
> 状态：**方案文档**，实施前先看这里
>
> ⚠️ **实施后被实测推翻** —— 见 `2026-11-08-rich-text-feasibility.md`：
> `compose-rich-editor` 的 Markdown 往返会静默删掉引用、代码块、分隔线、表格、待办、二三级标题，
> **任何版本都一样**（反编译对照 1.0.0-rc05 / 1.0.0 / 1.2.1）。
> 本文档保留为决策过程记录；**实施结论与三条路线以 feasibility 文档为准**。

---

## 0. 决策记录

| 项 | 决定 | 依据 |
|---|---|---|
| 富文本编辑器 | **做**，引入 `compose-rich-editor` | 用户拍板<br>⚠️ 后被实测推翻：该库会静默删掉微简的表格/待办/引用/代码块，已回退 |
| Markdown 那套 | **舍弃** | 用户拍板<br>⚠️ 后被实测推翻：Markdown 必须是存储格式，删了等于删产品根基 |
| B（补 Markdown 解析边界单测） | 做，但**范围收窄**（见 §4.2） | 用户「BC 都按建议做」<br>✅ 已交付（13 条，全绿） |
| C（借 commonmark 解析层） | 做，但**方式改变**（见 §4.3） | 用户「BC 都按建议做」<br>✅ 已交付（`plainText` 走 CommonMark 解析层） |
| A（window-size-class） | 做 | 上一轮建议<br>⚠️ 会把 Compose 从 1.6.8 顶到 1.7.0，收益只有「换掉两个魔数」→ 已回退 |

---

## 1. 关键实测结论（决定方案形态）

### 1.1 版本兼容：只有 `1.0.0-rc05` 可用

微简：**Kotlin 1.9.24** / AGP 8.6.0 / Compose BOM 2024.06.00（= compose 1.6.8）。
richeditor 各版本的 Kotlin 要求（实测 POM）：

| 版本 | kotlin-stdlib | compose.runtime | 能否用 |
|---|---|---|---|
| 0.1.0 – 1.0.0-beta03 | — | 1.4.0 – 1.5.1 | ✅ 可用（API 老） |
| **1.0.0-rc05** | **1.9.24** | **1.6.10** | ✅ **与微简完全对齐** |
| 1.0.0-rc06 – rc09 | 2.0.x – 2.0.20 | 1.6.11 | ❌ Kotlin 2.0 |
| 1.0.0（正式版） | 2.4.0 | 1.11.1 | ❌ |
| 1.1.0 / 1.2.x | 2.4.10 | 1.11.1 / 1.12.0 | ❌ |

→ **锁 `1.0.0-rc05`**（最后一个 Kotlin 1.9 兼容版，且 API 与 1.0.0 正式版基本一致）。
Kotlin metadata 版本不兼容是硬约束：Kotlin 2.x 编译的库**不能**被 Kotlin 1.9 消费。

### 1.2 它自带 Markdown 双向转换 —— 这是最大的好消息

`richeditor-compose` 内含：

```
com/mohamedrejeb/richeditor/parser/markdown/RichTextStateMarkdownParser.class
  ├─ encodeMarkdownToRichText(...)      // Markdown → RichTextState
  └─ decodeRichSpanToMarkdown(...)      // RichTextState → Markdown
com/mohamedrejeb/richeditor/model/RichTextState.class
  ├─ setMarkdown(markdown: String)
  ├─ toMarkdown(): String
  └─ setHtml(html: String) / toHtml()
```

**而且它用的是 JetBrains 的完整 CommonMark 解析器**（依赖树实测）：

```
org.jetbrains:markdown:0.7.0        ← IntelliJ 的 Markdown AST 解析器
com.mohamedrejeb.ksoup:ksoup-html:0.3.2    ← HTML 解析（HTML 导入用）
com.mohamedrejeb.ksoup:ksoup-entities:0.3.2
```

字节码里能看到它支持的 Markdown 元素：
`ATX_1..ATX_6`（标题）、`INLINE_LINK`、`LINK_DESTINATION`、`CODE_SPAN`、
`EMPH`（斜体）、`STRONG`（粗体）、`STRIKETHROUGH`（删除线）、
`UNORDERED_LIST` / `ORDERED_LIST` / `LIST_ITEM`。

→ **「舍弃 Markdown」不等于「舍弃 Markdown 文件格式」**：
富文本编辑器负责**交互**，Markdown 负责**存储与导出**。两者由这个库搭桥。

### 1.3 `RichTextState` 的 API 实测约束（rc05）

用编译探测确认（不是猜的）：

| API | 可用 | 说明 |
|---|---|---|
| `state.toMarkdown(): String` | ✅ | 取 Markdown 源码 |
| `state.setMarkdown(md: String)` | ✅ | 灌入 Markdown |
| `state.annotatedString: AnnotatedString` | ✅ | 富文本渲染结果（`.text` 是纯文本） |
| `state.selection: Int` | ✅ | 光标位置（富文本坐标系） |
| **`state.text`** | ❌ **不存在** | 只有 `annotatedString.text` |
| `state.textFieldValue` | ❌ internal | 带 `$richeditor_compose_release` 后缀，外部不可见 |
| `state.richParagraphList` | ❌ internal | 同上 |

→ **踩坑记录**：最初写 `richTextState.text` 编译报「Unresolved reference: text」，
因为它不是成员属性而是 `annotatedString` 的产物。

### 1.4 rc05 的 API 可用性实测（编译探测，逐一确认）

用「写一个探针文件 → 编译 → 看报错」的方式逐个确认（不是查文档猜的）：

| API | 可用 | 说明 |
|---|---|---|
| `state.toMarkdown(): String` | ✅ | 取 Markdown 源码 |
| `state.setMarkdown(md: String)` | ✅ | 灌入 Markdown |
| `state.setHtml(html: String)` / `toHtml()` | ✅ | **HTML 序列化**（富文本持久化的唯一可用格式，见下） |
| `state.annotatedString: AnnotatedString` | ✅ | 富文本渲染结果 |
| `state.selection: Int` | ✅ | 只读（光标位置） |
| `state.toggleSpanStyle(SpanStyle)` | ✅ | 粗/斜/下划线/删除线 |
| `state.toggleUnorderedList()` / `toggleOrderedList()` | ✅ | 无序 / 有序列表 |
| `state.addLink(text, url)` | ✅ | 链接 |
| `state.replaceSelectedText(text)` | ✅ | 替换选区文本 |
| **`state.text`** | ❌ | 只有 `annotatedString.text` |
| **`state.setSelection(pos)`** | ❌ | **internal**（`setSelection-5zc-tL8`），外部不可用 |
| **`state.textFieldValue`** | ❌ | internal |
| **`state.richParagraphList`** | ❌ | internal —— **无法从外部读取富文本结构** |

### 1.5 两条硬约束（决定了架构的形状）

**约束一：rc05 没有 JSON 序列化模块。**
`richeditor-compose-json` 只在 **1.1.0** 才有，而 1.1.0 要求 **Kotlin 2.4.10**（微简是 Kotlin 1.9.24，不兼容）。
→ **rc05 下富文本只能存 HTML**（`toHtml` / `setHtml` 可用）。

**约束二：不能从外部设置光标位置。**
`setSelection` 与 `textFieldValue` 都是 internal。
→ 大纲跳转 / 页内搜索 / 块引用定位**不能**直接设富文本选区。
→ 现实可行的做法：这些功能改为「**滚动到目标 + 在预览态高亮**」，
   或者保留 Markdown 解析（`org.jetbrains:markdown` 已在 classpath）算位置，
   再用 `setMarkdown` 重建（但会丢当前光标）。

**这直接推翻了「纯富文本 + 精确定位」的可行性。**

### 1.7 第四个硬约束：richeditor 不支持表格

实测 `RichTextStateMarkdownParser` 解析的块类型全集：

```
ATX_1..ATX_6（标题）、INLINE_LINK、LINK_DESTINATION、CODE_SPAN、
UNORDERED_LIST、ORDERED_LIST、LIST_ITEM、
STRONG、EMPH、STRIKETHROUGH
```

**没有 TABLE。**
→ 微简现有的表格（`TableLayout` 按内容估列宽 + 横向滚动）在富文本编辑器里**没有对应表达**。

---

## 1.8 四个硬约束汇总（决定了什么能做、什么做不了）

| # | 约束 | 后果 |
|---|---|---|
| 1 | 只有 rc05 兼容 Kotlin 1.9.24 | 1.1.0 的 JSON 序列化模块用不了 |
| 2 | rc05 无 JSON 序列化 | 富文本持久化只能靠 **HTML** |
| 3 | `setSelection` / `textFieldValue` / `richParagraphList` 都 internal | **不能设光标**、**读不到结构** → 大纲/搜索/块引用无法在编辑态精确定位 |
| 4 | 不支持表格 | 微简的表格功能在富文本里没有对应 |

**这四条合起来的结论**：
「完全删掉 Markdown、只存富文本」在 rc05 下 = **存 HTML + 失去表格 + 失去编辑态精确定位 + 导出改 .html + 存量要迁移**。

---

## 1.9 我的推荐：富文本编辑 + 保留 Markdown 作为存储与交换格式

**删的是「自研的 md 实现」，不是「Markdown 这个文件格式」。**

### 删什么（真删，约 490 行）

| 文件 | 行数 | 为什么能删 |
|---|---|---|
| `WysiwygRenderer.kt` | 318 | 编辑态自研 WYSIWYG → 换 richeditor |
| `MarkdownLineParser.kt` | 169 | 自研行分类 → 换 `org.jetbrains:markdown`（已在 classpath） |
| `util/RichTextBridge.kt` | 130 | 本轮新增，换方案后不需要 |
| `EditorActions.kt` 的 md 包裹逻辑 | ~90 | `applyEditorAction` 插 `**` 的做法 → 换 `toggleSpanStyle` |

### 留什么（以及为什么）

| 留 | 理由 |
|---|---|
| **存储格式仍是 Markdown** | ① 微简的核心承诺是「数据是纯文本 md，任何工具能打开」② 存量数据零迁移风险 ③ rc05 的双向转换就是 md↔富文本，存 HTML 就等于放弃了 richeditor 的现成转换 ④ 大纲/块引用/表格都以 md 为载体 |
| **导出仍 .md** | 同上；且 `toMarkdown()` 现成 |
| **导入仍 .md** | 用户从 Obsidian/思源迁入的路径不能断 |
| **表格** | 表格只能在 md 层做（richeditor 不支持）→ 编辑态用 md 源码编辑表格行，预览态用 `TableLayout` 渲染 |
| **大纲 / 块引用 / 页内搜索** | 位置计算改用 `org.jetbrains:markdown` 的 AST（比自研准） |

### 唯一的能力取舍（诚实说明）

**编辑态内的「跳到并选中」会退化为「跳到并滚动」。**

原因：rc05 的 `setSelection` 是 internal，外部无法设富文本选区。

三个选项：

| 做法 | 效果 | 代价 |
|---|---|---|
| A. 编辑态只滚动不选中，**预览态保留精确跳转 + 高亮** | 大纲/搜索/块引用在预览态完全可用（现在就是这样实现的） | 编辑态点了大纲不会高亮 |
| B. 用 `setMarkdown` 重建后靠 `RichTextState` 内部选中 | 不可行（setSelection internal） | — |
| C. 等 richeditor 支持后补 | 需要升级 Kotlin 到 2.x（工具链大升级） | 风险高 |

→ **推荐 A**：编辑态用富文本专注打字；大纲/搜索/块引用的精确跳转放在预览态（那本来就是「读」的场合）。
→ 若你更看重「编辑态也能一键跳到标题」，那就得升 Kotlin 到 2.x 换 richeditor 1.1.0（拿到 JSON + 可能拿到 setSelection），
   代价是 Kotlin 1.9→2.4 + kapt→KSP + Hilt/Compose/Room/AGP 全线升级，**本机 15GB 内存扛得住吗是个问题**。

### 「如果坚持纯富文本（存 HTML、删光 Markdown）」

那要做的事（我评估过，工作量比推荐方案大 2–3 倍）：

1. **自研 HTML ↔ 富文本结构往返**（rc05 没有 JSON 模块，且读不到 `richParagraphList`）→ 只能靠 `toHtml`/`setHtml` 的字符串往返，会丢结构信息
2. **重写大纲**：从 HTML 解析标题层级
3. **重写块引用**：`[[标题#^blk_x]]` 在 HTML 里没有对应表达 → 要改数据模型（锚点另存）→ **存量数据要迁移**
4. **重写表格**：HTML 表格能存，但要自己做列宽估算 + 横向滚动
5. **导出改 .html**，导入改 .html（或写 HTML→md 转换器）
6. **存量 Markdown 笔记迁移**（一次性，失败即丢数据）

我不推荐这条路，理由就一条：**它把微简从「纯文本 Markdown 笔记」变成「一个私有富文本格式的笔记」**——
数据不再能被 Obsidian/思源/任何文本编辑器打开，这是产品定位的改变，不是实现细节。

---

## 1.10 微简现有的 Markdown 那套是什么

| 模块 | 行数 | 作用 |
|---|---|---|
| `PageEditor.kt` | 2,649 | 编辑器主体（`BasicTextField` + `TextFieldValue` + `WysiwygTransformation`） |
| `WysiwygRenderer.kt` | 318 | **自研 WYSIWYG 渲染器**：`WysiwygTransformation`（VisualTransformation）+ 预览态渲染 |
| `MarkdownLineParser.kt` | 169 | 行级 Markdown 分类（HEADING/LIST/TABLE/QUOTE/CODE…） |

**关键**：`WysiwygTransformation` 其实是**已经实现了富文本交互**的 —— 它在 `BasicTextField` 里把
`**粗体**` 渲染成真粗体（用透明字符保持 1:1 长度 + `OffsetMapping.Identity`）。

所以微简的现状是：**「Markdown 源码 + VisualTransformation 伪装成富文本」**。
它的问题（也是这次要解决的）：
- 样式覆盖有限（自己写的那套 span 逻辑，不是完整的富文本模型）
- 列表/嵌套/表格在编辑态与预览态**两套代码**（已知不同步，见 `WysiwygRenderer.kt:139-143` 的注释）
- 加新样式要改两处

→ **换成 `RichTextEditor`：一套模型同时管编辑态与预览态，从根上消掉两套代码不同步的问题。**

---

## 2. 目标架构

```
                    ┌─────────────────────────────────────┐
  note.content      │           Markdown 源码              │  ← 唯一真相源（不变）
  (Room, String)    │   例：**粗体** / - 列表 / # 标题        │
                    └──────────────┬──────────────────────┘
                                   │ setMarkdown() / toMarkdown()
                    ┌──────────────▼──────────────────────┐
                    │   RichTextState（富文本内部模型）      │
                    │  RichParagraph + RichSpan + SpanStyle │
                    └──────────────┬──────────────────────┘
                                   │
              ┌────────────────────┴────────────────────┐
              │                                         │
    ┌─────────▼──────────┐                   ┌──────────▼─────────┐
    │  RichTextEditor    │                   │  预览态：同一个     │
    │  （编辑交互）        │                   │  RichTextState 渲染 │
    └────────────────────┘                   └────────────────────┘
```

**存储不变**（还是 Markdown 字符串），**导出不变**（还是标准 .md），**交互升级**（真富文本）。

---

## 3. 分批实施

### 批次 R1：引入依赖 + 断点换官方库（低风险，先跑通构建）

| 项 | 内容 |
|---|---|
| 依赖 | `com.mohamedrejeb.richeditor:richeditor-compose:1.0.0-rc05`<br>`androidx.compose.material3:material3-window-size-class:1.3.1` |
| 仓库 | **必须给 init 脚本加 `maven { url 'https://maven.aliyun.com/repository/central' }`** —— richeditor 只在 central，public 镜像没有 |
| 代码 | `NotebookView.kt` 的断点判断：`LocalConfiguration.screenWidthDp` → `calculateWindowSizeClass(activity)`，拿不到 Activity 时回落 dp |
| 验收 | 编译通过；平板三栏/两栏/单栏切换正常；折叠屏展开自动变三栏 |
| 风险 | 低。⚠️ **APK 会变大**（richeditor aar 474KB + intellij-markdown + ksoup），需实测 |

### 批次 R2：富文本编辑器接入（核心，有风险）

**要改的地方**（逐个列清楚，避免漏）：

| 文件 | 改什么 | 风险 |
|---|---|---|
| `PageEditor.kt` | `BasicTextField` + `TextFieldValue` → `RichTextEditor` + `RichTextState` | 🔴 高 |
| `PageEditor.kt` | `contentTfv` 状态 → `richTextState`；保存时 `toMarkdown()` | 🔴 高 |
| `PageEditor.kt` | `applyAction(EditorAction)` → `richTextState.toggleSpanStyle(...)` 等 | 🟡 中 |
| `PageEditor.kt` | `WysiwygTransformation` 去掉（不再需要） | 🟢 低 |
| `WysiwygRenderer.kt` | 预览态改为渲染 `RichTextState`（而不是自研 MarkdownBlock） | 🔴 高 |
| `MarkdownLineParser.kt` | **保留**（大纲、导出、搜索、导入都要用） | 🟢 低 |
| `util/TextSearch.kt` | 页内搜索：`RichTextState` 的文本 → 命中 → 选区设置 | 🟡 中 |
| `util/NoteOutline.kt` | 大纲跳转：偏移量语义可能变（富文本模型的 offset 与 Markdown 源码 offset 不同） | 🔴 高 |
| `util/BlockLocator.kt` / `BlockIndexer.kt` | 块引用定位：同上，偏移语义变化 | 🔴 高 |
| `util/EditorHistoryManager.kt` | 撤销栈：现在存的是 Markdown 文本快照 | 🟡 中 |
| `data/repository/NoteRepository.kt` | 存库仍写 Markdown（`toMarkdown()` 的结果） | 🟢 低 |

**最大的技术风险：偏移语义**

现在微简的模型是「**Markdown 源码的字符偏移**」：
- 大纲跳转 → `MarkdownLineParser` 给行偏移 → `contentTfv.copy(selection = TextRange(offset))`
- 块引用 `[[标题#^blk_x]]` → `BlockLocator` 找行号 → 定位
- 页内搜索 → `TextSearch.findAll` 给源码偏移 → 选中

换成 `RichTextState` 后，**富文本模型的 offset 与 Markdown 源码的 offset 不是一回事**：
- `setMarkdown(md)` 会把 md 解析成富文本段落，文本内容大体一致但**结构标记被剥离**
- 例：md 是 `**粗**`，富文本里是 `粗`（2 字），偏移完全不同

**三条出路**（必须选一条）：

| 方案 | 做法 | 优缺点 |
|---|---|---|
| **A. 全文转换 + 每次重算偏移** | 每次编辑后 `toMarkdown()` 得到 md，再在 md 上算偏移，跳转时 `setMarkdown(md)` + 按 md 偏移设置选区 | ✅ 偏移语义统一在 md 上，大纲/块引用/搜索的现有逻辑**几乎不用改**<br>❌ 每次按键都要转换（性能） |
| **B. 改用富文本偏移** | 大纲/块引用/搜索全部改用富文本模型的偏移 | ✅ 性能好<br>❌ 块 id 锚点是存在 md 里的（`^blk_x`），富文本模型里没有这个概念 → **块引用功能会坏**，这是数据层的改动 |
| **C. 双轨：正文用富文本，块/大纲另存** | 块引用锚点改存到 NoteProperty 表 | ✅ 干净<br>❌ **要迁移存量数据**（现有笔记里的 `[[标题#^blk_x]]`） |

→ **推荐 A**（先求对，再求快）：
微简的性能瓶颈不在「每次按键转换」（intellij-markdown 解析单个笔记是微秒级），而在别处。
先用 A 把功能跑通，用真实设备测性能，再决定要不要优化成 B。

**降级兜底（必须有）**：
`RichTextState` 的转换失败 / 渲染异常 → 回落到现在的 `BasicTextField` + `WysiwygTransformation` 方案。
这样即使富文本链路出问题，**编辑器也不会废**（现在就能用）。

### 批次 R3：B —— Markdown 解析边界单测

「舍弃 Markdown 那套」指的是**编辑器不再自己解析 Markdown**，
但 **B 的价值依然成立**：微简的 `MarkdownLineParser` 还被**大纲、导出、导入、搜索、块索引**用着，
它解析不准 → 这些功能都不准。

**范围收窄为 5 个边界**（对照 `org.jetbrains:markdown` 的 CommonMark 行为）：

| # | 边界 | 现状 | 期望 |
|---|---|---|---|
| 1 | 嵌套无序列表 | 缩进子列表不识别（`WysiwygRenderer.kt:142` 注释承认） | 子项归入父项 |
| 2 | 引用里套代码块 | ? | 引用块内代码块不外泄 |
| 3 | 行内代码里的 `*` `_` | ? | 不当强调处理 |
| 4 | 转义 `\*文字\*` | ? | 显示字面 `*` |
| 5 | 表格里的 `\|` | ? | 不当列分隔 |

做法：**零依赖**，只写单测描述 CommonMark 期望行为；若自研解析器不过，**改自研解析器**（几十行），不引库。

### 批次 R4：C —— 借 commonmark 解析层

**方式改变**：原建议是「借 intellij-markdown 的解析层」，
但既然 R2 已经引了 richeditor，而 **richeditor 本身就带 `org.jetbrains:markdown`** ——
**这个依赖已经在了**，不需要额外做任何事！

→ **C 变成**：如果 R3 的 5 个边界自研解析器修不动，
就把 `MarkdownLineParser` 的实现**换成调用 `org.jetbrains:markdown` 的 AST**。
这不需要新依赖（已在 classpath），只是换实现。

**这就是为什么 R2 要先做** —— 它把 C 的成本降到接近零。

---

## 4. 风险清单

| 风险 | 等级 | 缓解 |
|---|---|---|
| **rc05 是预发布版** | 🟡 中 | 锁死版本号（不用 `+`）；它的 API 与 1.0.0 正式版一致，将来升级只需改版本号 |
| **APK 体积** | 🟡 中 | richeditor aar 474KB + intellij-markdown + ksoup（HTML 解析用不上，可 R8 掉）；**必须实测出包对比** |
| **偏移语义断裂** | 🔴 高 | 方案 A（全文转换后在 md 上算偏移）；优先保功能 |
| **块引用功能坏掉** | 🔴 高 | 同上；块锚点是 md 里的 `^blk_x`，方案 A 下仍在 md 上算 |
| **大数据量笔记卡顿** | 🟡 中 | `RichTextState` 是全量解析；微简现有 `WYSIWYG_MAX_LENGTH` 有降级阈值，富文本也要有同等降级 |
| **预览态与编辑态不一致** | 🟡 中 | 这正是要消除的问题 —— 两态共用一个 `RichTextState` |
| **R8 混淆** | 🟡 中 | intellij-markdown 反射少，风险低；出包后验证 |
| **kotlin-metadata 不兼容** | 🔴 高 | 已解决：锁 rc05（stdlib 1.9.24） |

---

## 5. 执行顺序与验收

```
R1 加依赖 + window-size-class   →  编译通过 + 平板布局正确 + 体积基线
R2a 富文本编辑器最小接入        →  能打开笔记、能输入、能存、能导出 md（先不做工具栏）
R2b 工具栏接富文本动作          →  粗体/斜体/下划线/链接/列表/标题/代码
R2c 大纲/块引用/搜索接富文本    →  三个偏移相关功能都对
R2d 预览态改用 RichTextState    →  编辑与预览长得一样
R3 Markdown 解析边界单测        →  5 个边界全绿
R4 必要时换 commonmark 解析层    →  视 R3 结果
```

**每批次结束**：单测全绿 + 模拟器实机 + 独立出包。

---

## 6. 明确不做

| 不做 | 理由 |
|---|---|
| 不升级 richeditor 到 1.0.0+ | 要求 Kotlin 2.4，与项目 Kotlin 1.9.24 不兼容 |
| 不换存储模型（仍存 Markdown） | 微简的核心价值是「正文即 Markdown、导出即标准 .md」；换富文本存储 = 数据不互导 |
| 不引 `multiplatform-markdown-renderer` | richeditor 已经带了解析器（C 已顺带解决）；两个渲染器并存只会打架 |
| 不引 Calf / Lottie / vico / Kamel / FilePicker | 上一轮已判定不需要 |
| 不做富文本的「所见即所得表格」 | richeditor 不支持表格；表格仍走 Markdown 渲染器（预览态）或保持源码 |

---

## 7. 本轮实测依据

| 结论 | 依据 |
|---|---|
| 只有 rc05 兼容 Kotlin 1.9.24 | 逐版本读 Maven Central POM 的 `kotlin-stdlib` / `compose.runtime` 依赖 |
| richeditor 带 Markdown 双向转换 | 解包 `richeditor-compose-android-1.0.0-rc05.aar`，读 `RichTextState` 与 `RichTextStateMarkdownParser` 的字节码常量池 |
| 用 JetBrains CommonMark 解析器 | 依赖树含 `org.jetbrains:markdown:0.7.0`；字节码引用 `org/intellij/markdown/ast/ASTNode` |
| 支持的 Markdown 元素 | 字节码常量：`ATX_1..ATX_6` / `INLINE_LINK` / `CODE_SPAN` / `EMPH` / `STRONG` / `STRIKETHROUGH` / `UNORDERED_LIST` / `ORDERED_LIST` |
| 无 Coil3 依赖 | 模块元数据依赖列表（`richeditor-compose-coil3` 是独立可选模块） |
| rc05 能编译进微简 | `compileDebugKotlin` BUILD SUCCESSFUL（Kotlin 1.9.24 / Compose 1.6.8） |
| window-size-class 1.3.1 可解析 | aliyun google 镜像实测 200；本地构建通过 |
| aliyun 需加 central 仓库 | `public` 镜像 404、`central` 镜像 200（实测） |
| 微简现有 WYSIWYG 已是富文本交互 | `WysiwygRenderer.kt:43-76` `WysiwygTransformation` + `OffsetMapping.Identity` |
| 微简现有两套解析不同步 | `WysiwygRenderer.kt:139-143` 注释明写「编辑态自己一套 startsWith 判断…两边对不上」 |
