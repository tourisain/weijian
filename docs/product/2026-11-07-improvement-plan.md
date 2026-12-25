# 微简 Weijian — 改进计划（Improvement Plan）

> 版本：v1.0 ｜ 2026-11-07 ｜ 对应 PRD：`2026-11-07-weijian-prd.md`
> 用途：把调研结论拆成**可执行的改动项**，每项带落点文件、验收方式、风险与工作量估计。
> 规则：一次只推进一个批次；每个批次结束必须实机验证 + 出包，不攒着。

---

## 0. 本轮（17 轮）做了什么

| 批次 | 内容 | 状态 |
|---|---|---|
| B44 | **编辑页工具栏规范化**（MD3）：底部工具栏 + 状态栏合成一块面板；格式抽屉 11 格 4 行 → 9 格 3×3 + 右上角 ×；撤销从抽屉挪到顶栏；字号改 A−/A+ | ✅ 已做（2.0.585） |
| B45 | **手写页色板规范化**（MD3）：触摸目标 36dp → 44dp；颜色组 / 工具组分组并加分隔；调色盘 20 色 → 12 色，HSV 精确取色折叠为「更多颜色」 | ✅ 已做（2.0.586） |
| B46 | **产品需求文档 + 改进文档 + 同类产品对标调研**（PRD / 本文件 / 竞品报告） | ✅ 已做（2.0.586） |
| B47 | 列表项正文可展开（默认 6 行截断，展开态按笔记 id 记忆） | ✅ 已做（2.0.587） |
| B48 | 快捷键让位规则（IME 组合中一律让位；输入框内撤销/重做让位）+ 4 条单测 | ✅ 已做（2.0.587） |
| B51 | 正文 `#tag` 与标签字段联动（只增不删，算法参照 Memos）+ 9 条单测 | ✅ 已做（2.0.587） |
| B52 | 宽屏独立页限宽居中（设置/备份/隐私/语言等 6 页，≤720dp） | ✅ 已做（2.0.587） |
| B53 | PDF 导出参数（纸型 A4/Letter + 密度三档） | ✅ 已做（2.0.587） |
| B54 | 「数据绝对不丢」产品化：备份页显示恢复前安全备份份数 | ✅ 已做（2.0.587） |
| B55 | 每日回顾 / 时间线入口（今天/7 天/30 天统计 + 最近记录）+ `util/NoteReview.kt` + 4 条单测 | ✅ 已做（2.0.587） |

> 本轮调研的两条硬结论（来自竞品报告）：
> ① **中文输入可靠性是国产笔记的空白区**（有道云「吞字/删字延迟」、Obsidian「光标乱跳」、幕布「焦点丢失」、Notion「语音跳行」）→ B48 提前升为 P0
> ② **「数据绝对不丢 + 一键找回」全行业没人认真做**（Notability 文件夹全丢、Goodnotes 备份仍丢、自由笔记卸载不保存、印象笔记收费后无法导出）→ 微简的备份/恢复/版本 diff 应该升级成**对外可见的产品承诺**，不只是功能（PRD R13）

---

## 1. 下一批（B47）：列表页正文可展开 —— R1

### 1.1 为什么要做
随手记用户（P0）在列表页「扫一眼」就能确认自己记了什么。现在每条只显示一行摘要，长笔记必须点进编辑器才看得到，等于把「记录」和「回顾」割裂成两步。

### 1.2 怎么做
- 列表项在标题 + 摘要之后，追加一个**可展开的正文区**：默认显示 6 行（超出省略），右下角一个「展开 / 收起」小字按钮
- 展开态按 `noteId` 存在 `rememberSaveable` 的 `Map<String, Boolean>` 里
- 正文渲染复用 `util/MarkdownLineParser` 的纯文本提取（不要二次解析 Markdown）

### 1.3 落点
| 文件 | 改什么 |
|---|---|
| `presentation/notebook/AllNotesScreen.kt` | 笔记行组件：追加可展开正文区 + 展开按钮 |
| `util/MarkdownLineParser.kt` | 复用 `plainText()`；如无现成入口则加一个纯函数 |

### 1.4 验收
1. 长笔记（> 6 行）在列表里只显示 6 行，底部有「展开」
2. 点「展开」显示全文，按钮变「收起」
3. 退出再进列表，展开态保留（同一次会话内）
4. 短笔记不显示展开按钮

### 1.5 风险
- 列表项变高 → 滚动性能。**对策**：用 `LazyColumn` 的 `key` + 高度不参与测量的纯文本截断（按行数截，不测量像素），避免每项触发测量
- 展开态 Map 无限增长 → 只存展开的（不是全部）

### 1.6 工作量
小（约 60 行 + 1 条单测）

---

## 2. B48：快捷键「可编辑目标守卫」 —— R5

### 2.1 为什么要做
现在 `util/ShortcutMap` 只比按键和修饰键，**不看焦点在哪**。结果：正文输入框里按 Ctrl+K 可能被编辑器抢走；输入法正在拼拼音时按回车可能被当成命令。Gitee 调研里 nobt-todo 用 `isEditableTarget()` + `event.isComposing` 解决这两个问题。

### 2.2 怎么做
- `util/ShortcutMap.kt` 加纯函数：
  ```kotlin
  /** 焦点在可编辑区域 / 输入法正在组合时，是否应让位（不响应快捷键） */
  fun shouldYield(hasFocusedTextField: Boolean, isComposing: Boolean): Boolean
  ```
- `PageEditor.kt` / `NotebookView.kt` 的按键处理处传入这两个状态
- **例外**：命令面板（⌘K）在编辑器内**仍要可用**（Obsidian 就是这样），只挡格式化类动作

### 2.3 落点
| 文件 | 改什么 |
|---|---|
| `util/ShortcutMap.kt` | 新增纯函数 + 单测 |
| `presentation/notebook/PageEditor.kt` | 工具栏动作按守卫早退 |
| `presentation/notebook/NotebookView.kt` | 命令面板判定 |

### 2.4 验收
1. 正文输入框内 Ctrl+K → 仍能打开命令面板
2. 正文输入框内 Ctrl+B → **不**误改内容（改为等待失焦或提示）
3. 拼音候选上屏过程中按回车 → 不触发命令
4. 单测覆盖守卫的四种组合

### 2.5 风险
行为变更可能让「⌘K 失灵」的老用户困惑 → 命令面板必须保持可用，且在设置里给快捷键页留入口

### 2.6 工作量
中（约 40 行 + 6 条单测）

---

## 3. B49：列表型桌面小组件 —— R2

### 3.1 为什么要做
小组件是 Android 上「随手记」最高频的入口。现有小组件只能点开 App，等于浪费了桌面。

### 3.2 怎么做
照 Gitee 调研里 xiaochenbian/todo 的完整链路（**只借结构，不抄色板**）：

```
NoteWidgetProvider（现有，改为 Receiver）
  └─ onReceive(ACTION_REFRESH) → WidgetUpdater.refresh()
NoteWidgetUpdater
  └─ notifyAppWidgetViewDataChanged(id, R.id.widget_list)
NoteWidgetService : RemoteViewsService
  └─ NoteRemoteViewsFactory : RemoteViewsFactory
       ├─ onDataSetChanged()  读 Room 最近 N 条
       ├─ getViewAt(position) 按行类型返回 RemoteViews
       └─ getCount()
```

### 3.3 落点
| 文件 | 改什么 |
|---|---|
| `presentation/widget/NoteWidgetService.kt` | **新增** RemoteViewsService |
| `presentation/widget/NoteRemoteViewsFactory.kt` | **新增** 行工厂 |
| `presentation/widget/NoteWidgetUpdater.kt` | **新增** 刷新工具 |
| `presentation/widget/NoteWidgetProvider.kt` | 加 `onReceive` 分支 |
| `res/layout/widget_note.xml` | 换成 ListView + 空态 |
| `data/repository/NoteRepository.kt` | 提供同步查询（widget 进程要同步读） |

### 3.4 验收
1. 桌面小组件显示最近 5 条笔记标题 + 时间
2. 新建/删除笔记后小组件自动刷新（不靠 24 小时周期）
3. 小组件里**不放输入框**（RemoteViews 里的 EditText 在多数桌面不可用）→ 点「+」跳 App 走现有 `create_type=text` 入口

### 3.5 风险
- RemoteViews 事务大小限制 → 必须用 RemoteViewsService，不能在 onUpdate 里全量铺
- widget 进程读库要同步方法 → 确认 DAO 有同步版本，没有就补 `getXxxSync()`
- 数据量大时要限条数（对方的缺陷，别照抄）

### 3.6 工作量
**大**（新增一整个子系统，约 300 行）→ 排在 B47/B48 之后

---

## 4. B50：导入向导 —— R4

### 4.1 怎么做
- 入口：设置 → 备份设置 → 「导入数据」
- 三步：① 选来源（备份文件 / Markdown 目录 / 单个 .md）→ ② 预览（将导入多少条笔记、检测到多少标签/属性）→ ③ 确认（**必须先自动做一份恢复前安全备份**）
- 复用已有能力：`restoreBackup(uri)` / `restoreBackupBytes` / 目录读取；**不要重写解析**

### 4.2 落点
`presentation/settings/BackupSettingsScreen.kt` + `data/repository/BackupRepository.kt`

### 4.3 验收
1. 选一个 .bin 备份 → 预览显示条目数 → 确认 → 恢复成功
2. 选一个含 .md 的目录 → 递归识别并导入
3. 导入前自动生成安全备份，可在回收站式的列表里看到

### 4.4 风险
导入是**破坏性操作**（整库覆盖）→ 必须：恢复前安全备份（已有）、预览确认、失败不清空现状

### 4.5 工作量
中

---

## 5. B51：正文 `#tag` 与标签字段联动 —— R6

### 5.1 规则（必须先定清楚，否则会打架）
| 时机 | 行为 |
|---|---|
| 正文失焦 / 停止输入 1.5s | 扫描正文中的 `#标签`（中文/英文、允许 `/` 层级），**并入**标签字段 |
| 标签字段里删除某标签 | **不清**正文（正文是用户的原文，删了会丢内容），只在标签分段消失 |
| 正文里删掉 `#标签` | 下一轮同步时该标签从字段里移除 |

### 5.2 算法参考：Memos 的现成实现（已核实源码）
`usememos/memos`（★64,335）的 `markdown/ast/tag.go` + `markdown/parser/tag.go`：
- `TagNode{ Tag, Source }` —— **标签值与原始拼写分开存**：回写正文时用 `Source` 才能不改用户原文
- `TagMatch{ Start, End, Value }` —— `Start` 是 `#` 的偏移，`Value` 是去掉 `#` 的值
- 标签字符合法性用 **Unicode XID_Continue** 判定（`isXIDContinue` / `isDefaultIgnorable` / `isCombiningMark`）→ **天然支持中文标签与 emoji 组合**
- `tag_unicode_tables.go` 是自动生成的码点表（用二分查找，O(log n)）

### 5.3 落点
- `util/NoteTags.kt`：加 `extractFromContent(text): List<String>`（纯函数，可单测）
- `presentation/notebook/PageEditor.kt`：失焦/防抖后调 `viewModel.saveNoteTags(...)`

### 5.4 验收
1. 正文写 `#项目 A`，失焦后标签分段出现「项目」
2. 标签字段已有的标签不会被正文扫描清掉
3. 单测覆盖：中文标签、层级 `/`、`#` 后无空格、重复、大小写

### 5.5 风险
**最容易出 bug 的一块**（会误删用户的标签）。必须：只增不删（除非正文里明确消失了）、先在 `util/` 写成纯函数并测透

---

## 6. B52：宽屏独立页限宽 —— R8

### 6.1 怎么做
设置 / 备份 / 隐私密码 / 语言四个独立路由页，在 ≥840dp 时把内容收在中间一栏（≤720dp）居中，背景铺满。
做法：抽一个共用 composable（`ReadablePage`），各页把 `Column(fillMaxSize)` 换成它。

### 6.2 落点
`presentation/settings/SettingsScreen.kt`、`BackupSettingsScreen.kt`、`presentation/privacy/PrivacyPasswordScreen.kt`、`LanguageSettingsScreen.kt`、`presentation/common/`（新组件）

### 6.3 验收
- 手机：与现在一致
- 平板：内容居中一栏，宽度 ≤720dp，左右留白均匀

---

## 7. B53：PDF 导出参数 —— R9

导出时先弹一次参数选择（纸型 A4/Letter、密度 compact/normal/comfortable），再落盘。照 Gitee 调研里 TauriNote 的 `PdfExportOptions` 形态，但**只做一屏**，不要多步向导。

---

## 8. 执行纪律

1. **一次一个批次**：每批次独立出包、独立写发布说明、独立实机验证
2. **每个批次结束跑全量单测**（当前 296 例）
3. **不攒改动**：一个批次只碰一个主题的文件，避免回归定位困难
4. **改 UI 必须实机截图**：尤其暗色、平板、大字号三种场景
5. **不删用户已习惯的功能**：见 PRD §7 硬约束清单
6. **不新增依赖**：除非用户明确批准（material3-adaptive、Paparazzi 等都要先问）

---

## 9. 风险登记

| 风险 | 概率 | 影响 | 缓解 |
|---|---|---|---|
| 宿主机内存不足导致 R8 被 OOM 杀 | 高 | 构建失败 | 打包前 `adb emu kill` 释放内存；`--max-workers=1`；失败重跑即可（编译产物已缓存） |
| 模拟器 DocumentsUI 点文件不返回 URI | 高 | SAF 导入链路无法端到端验证 | 已知是模拟器怪癖非应用问题；改用 `adb shell am` / 直接注入文件绕过验证 |
| 模拟器上装了旧包 `com.tourisain.onenotes` 会崩溃自启抢前台 | 中 | 误判「App 没启动」 | 验证前 `pm disable com.tourisain.onenotes`，验完恢复 |
| GitHub 未认证 API 60 次/小时限流 | 高 | 调研中断 | 优先 raw.githubusercontent.com；tree API 一次拿全仓库 |
| 正文 `#tag` 联动误删用户标签 | 中 | **用户数据损失** | 只增不删；先纯函数 + 单测；失焦才同步 |
| 小组件子系统改动面大 | 中 | 回归难 | 排最后；单独一轮；不改现有静态小组件的可用性 |
