# 微简 Weijian — 改进计划（第 19 轮）

> 日期：2026-11-07 ｜ 对应 PRD：`2026-11-07-weijian-prd-v2.md`
> 竞品依据：`2026-11-07-competitive-research-v2.md`
> 规则：一次一个批次；每批次独立出包 + 实机验证；不新增依赖；不恢复已删除功能。

---

## 0. 本轮（19 轮）做了什么

| 批次 | 内容 | 状态 |
|---|---|---|
| B56 | **列表型桌面小组件**：RemoteViewsService + 行工厂 + 刷新广播 + 布局改造 | 🔄 本轮实现 |
| B57 | **导入向导**：备份文件 / Markdown 目录 / 单 .md → 预览 → 确认 | 🔄 本轮实现 |
| B58 | **搜索相关度排序 + 命中高亮**（纯函数 `util/SearchRelevance`） | 🔄 本轮实现 |
| B59 | **「上次自动备份」时间 + 首页非阻塞提示** | 🔄 本轮实现 |
| B60 | **「永久免费」承诺文案**（设置/关于页可见） | 🔄 本轮实现 |

### 本轮调研的四条硬结论

1. **评分与下载量脱钩**（应用宝：OneNote 2982 万下载 / 3.1 分；指尖笔记 4823 下载 / 4.7 分）
   → 微简不追量追分，减法是产品力。
2. **「丢失」是笔记类目的头号恐惧**（有道云 2194.8 万下载，评论第 1 条就是「丢失了8篇笔记」）
   → 「多久没备份」必须看得见（B59）。
3. **导入是换机流失主因**（note-gen 专门写 9KB 导入清洗，微简只能导 .bin）
   → 导入向导是本轮最大的一块（B57）。
4. **搜索结果不排序不高亮**（note-gen 用归一化打分 + 命中索引）
   → 微简只有布尔容错，结果按创建时间排（B58）。

---

## 1. B56：列表型桌面小组件

### 1.1 为什么要做

现在小组件只有一个「快速新建」按钮——用户看不到任何已写的东西。
同类的朝暮计划（309.9 万下载）把「桌面小组件」写成核心卖点；
滴答清单、番茄 ToDo 都把小组件当留存入口。

**一个只能新建、不能查看的小组件，等于把桌面浪费掉了。**

### 1.2 怎么做（结构）

```
NoteWidgetProvider (改造为「双形态」)
  ├─ 旧形态 widget_note.xml 保持不变（静态「快速新建」卡片）
  └─ 新形态：RemoteViewsService + ListView
       NoteWidgetService : RemoteViewsService
         └─ NoteRemoteViewsFactory : RemoteViewsFactory
              ├─ onDataSetChanged()  → DAO 同步读最近 N 条
              ├─ getViewAt(position) → 按行类型返回 RemoteViews
              ├─ getCount()
              └─ getLoadingView()    → 加载中占位
       NoteWidgetUpdater
         └─ notifyAppWidgetViewDataChanged(id, R.id.widget_list)
```

**关键约束（从 note-gen / 官方 samples 抄来的教训）：**

| 约束 | 原因 |
|---|---|
| **必须用 RemoteViewsService，不能在 onUpdate 里全量铺** | RemoteViews 事务有大小上限，铺多了会 `TransactionTooLargeException` |
| **widget 进程要同步读库** | `RemoteViewsFactory.onDataSetChanged()` 是同步回调，不能挂协程 → 需要 DAO 的 `suspend` 版本 |
| **不放 EditText** | RemoteViews 里的输入框在多数桌面不可用（这是硬限制，不是偷懒） |
| **限条数（默认 5 条）** | 桌面空间有限，且数据量大时全量铺必炸 |
| **不做「点条目打开 App」以外的交互** | RemoteViews 支持的交互有限，别硬凑 |

### 1.3 落点

| 文件 | 改什么 |
|---|---|
| `presentation/widget/NoteWidgetService.kt` | **新增** RemoteViewsService |
| `presentation/widget/NoteRemoteViewsFactory.kt` | **新增** 行工厂 |
| `presentation/widget/NoteWidgetUpdater.kt` | **新增** 刷新工具 |
| `presentation/widget/NoteWidgetProvider.kt` | 加 `onReceive` 分支 + 监听数据变化 |
| `res/layout/widget_note_list.xml` | **新增** 列表型布局（ListView + 空态 + 底部「新建」行） |
| `res/layout/widget_note_list_item.xml` | **新增** 行布局（标题 + 时间） |
| `res/xml/widget_note_list_info.xml` | **新增** 小组件声明 |
| `AndroidManifest.xml` | 注册 Service + 第二个 receiver |
| `data/database/dao/NoteDao.kt` | 加 `getRecentNotesSync`（**已有 `getRecentNotes` 是 Flow**，需补同步版） |
| `data/repository/NoteRepository.kt` | 提供 widget 用的同步查询 |

### 1.4 验收

1. 桌面加「微简 · 最近」小组件 → 显示最近 5 条笔记标题 + 相对时间
2. 点某一条 → 直接打开**那篇笔记**（不是首页）
3. 底部「+」行 → 新建笔记（走现有 `create_type=text` 入口）
4. 没有笔记时 → 显示空态文案，不是空白
5. 新建/删除笔记后 → 小组件自动刷新（不靠 24 小时周期）

### 1.5 风险

- **RemoteViews 事务大小**：限 5 条 + 每条 2 个 TextView，安全
- **widget 进程读库**：Room 主进程单例在 widget 进程不存在 → 需要能独立初始化（**看现有 `MemoApplication` 是否用 Hilt**，若是则 widget 进程不能直接用 `@HiltAndroidApp` 注入）
  → **对策**：widget 用 `Room.databaseBuilder(context, ...).build()` 独立实例，只读
- **隐私**：widget 上不显示私密笔记（`is_locked = 1` 必须排除）

### 1.6 工作量
大（约 300 行 + 1 条单测）→ 排本轮第一个，单独出包

---

## 2. B57：导入向导

### 2.1 为什么要做

备份页现在能「从文件恢复 .bin」，但**不能导入 Markdown 文件或目录**。
用户从 Obsidian / 思源 / 纯 .md 文件迁过来时，唯一路径是手工拼一个 .bin。

### 2.2 怎么做（三步）

```
① 选来源            ② 预览                ③ 确认
备份文件 .bin   →   将导入 N 篇笔记      →   ⚠ 会覆盖当前 M 篇
Markdown 目录   →   检出 K 个标签         →   导入前自动做安全备份
单个 .md        →   检出 X 个标签/属性     →   （可取消）
```

**规则（照 `note-gen/notion_import.rs` 的三层防护）：**
- 目录导入**限深度**（默认 3 层，参照 `MAX_NESTED_DEPTH`）
- 单文件**限大小**（参照 `MAX_EXTRACTED_BYTES` 的思路，取更保守值）
- `.md` 的 frontmatter 解析出 `tags` / `title` / `created` / `updated`
- 导入前**必做恢复前安全备份**（复用 `createPreRestoreSafetyBackup`）
- 失败**绝不清空现状**

### 2.3 落点

| 文件 | 改什么 |
|---|---|
| `util/MarkdownImport.kt` | **新增** 纯函数：frontmatter 解析 + 文件名兜底 + 标签提取 |
| `data/repository/ImportRepository.kt` | **新增**：读目录 → 解析 → 预览 → 写入 |
| `presentation/settings/ImportWizardScreen.kt` | **新增** 三步向导 UI |
| `presentation/settings/BackupSettingsScreen.kt` | 加「导入数据」入口 |
| `data/model/ImportPreview.kt` | **新增** 预览数据模型 |

### 2.4 验收

1. 选一个含 3 篇 .md 的目录 → 预览显示「3 篇 / 2 个标签」→ 确认 → 3 篇进库、标签齐全
2. 选单个 .md → 预览显示标题 + 标签 → 确认 → 进库
3. 导入前自动生成安全备份，能在备份页看到
4. 选一个坏文件 → 报错，**当前笔记一条不少**
5. 目录嵌套超过 3 层 → 跳过深层目录并提示

### 2.5 风险
导入是**破坏性操作** → 必须：预览确认 + 恢复前安全备份 + 失败不清库

### 2.6 工作量
中（约 250 行 + 6 条单测）

---

## 3. B58：搜索相关度排序 + 命中高亮

### 3.1 为什么要做

现在搜索结果按 `created_at DESC` 排。搜「周报」，先出上周的周报而不是最像的那篇；
而且命中处不高亮，用户得自己在正文里找。

### 3.2 怎么做

**纯函数先行**（照 note-gen 的归一化打分）：
```kotlin
// util/SearchRelevance.kt
object SearchRelevance {
    /** 相关度：标题命中权重远高于正文；同权重下命中越靠前、越全词命中越高 */
    fun score(query: String, title: String, content: String): Int
    /** 标题中的命中字符区间，供 UI 高亮 */
    fun titleMatchRanges(query: String, title: String): List<IntRange>
}
```

**打分规则（明确、可测）：**
| 因素 | 分值 |
|---|---|
| 标题**完全相等**（忽略大小写） | +1000 |
| 标题**前缀**命中 | +400 |
| 标题**包含** | +300 |
| 正文包含 | +100 |
| 命中位置靠前 | 每提前 10 字 +10（上限 +50） |
| 多词查询全部命中 | +200 |

**为什么不用 SkimMatcherV2**：那是 Rust 库，跨语言边界不值当。
上面的规则用 Kotlin 写 40 行就够，且**可单测**（note-gen 用它是因为要覆盖任意模糊查询，
微简不需要）。

### 3.3 落点

| 文件 | 改什么 |
|---|---|
| `util/SearchRelevance.kt` | **新增** 纯函数 |
| `presentation/notebook/SearchScreen.kt` | 结果按相关度排；标题命中高亮 |

### 3.4 验收
1. 搜「会议纪要」，标题含该词的笔记排最前
2. 标题里的命中文字高亮（藏青底 + 白字）
3. 相关度相同 → 退回创建时间倒序（稳定）
4. 单测覆盖：完全相等 / 前缀 / 包含 / 正文命中 / 多词 / 无命中

### 3.5 风险
排序变化会让用户「找不到刚才那篇」→ 保留创建时间排序为可切换项

### 3.6 工作量
中（约 120 行 + 8 条单测）

---

## 4. B59：「上次自动备份」+ 首页提示

### 4.1 为什么要做

B54 已做「安全备份份数」，但用户仍不知道自己**多久没备份了**。
应用宝有道云笔记 2194.8 万下载，评论区第 1 条是「丢失了8篇笔记…」。
**「多久没备份」比「有几份备份」更能唤起行动。**

### 4.2 怎么做
- 备份页显示「上次自动备份：N 天前」（无记录则「从未」）
- 超过 7 天没备份 → 首页顶部一条**非阻塞**提示条（藏青描边，不是红色警告），点进去备份
- 备份成功后提示条消失

### 4.3 落点
| 文件 | 改什么 |
|---|---|
| `data/preferences/UserPreferences.kt` | 加 `lastBackupAt` |
| `data/repository/BackupRepository.kt` | 备份成功后写 `lastBackupAt` |
| `presentation/settings/BackupSettingsScreen.kt` | 显示上次备份时间 |
| `presentation/notebook/AllNotesScreen.kt` | 首页提示条 |

### 4.4 验收
1. 从未备份 → 备份页显示「从未自动备份」
2. 备份后 → 显示「刚刚」，首页提示条消失
3. 把 `lastBackupAt` 改成 30 天前 → 首页出现提示条

### 4.5 风险
提示条不能挡内容 → 用 `Surface` + 描边，不做全屏弹窗

### 4.6 工作量
低-中（约 90 行）

---

## 5. B60：「永久免费」承诺文案

### 5.1 为什么要做
印象笔记 iOS 3.639、WorkBuddy 3.356 —— 收费与 AI 化是这个赛道最大的评分杀手。
微简的「永久免费」是**最硬的差异化**，但现在**用户看不到**。

### 5.2 怎么做
设置页「关于」区加一行：**「微简永久免费 · 无订阅 · 无内购 · 无广告」**
（多语言：中文 / English / Français，法文撇号需转义 `\'`）

### 5.3 落点
`presentation/settings/SettingsScreen.kt` + `res/values/strings.xml`（3 个语言）

### 5.4 验收
设置页可见该行；三种语言均正确显示

### 5.5 风险
无（纯文案）

### 5.6 工作量
低（约 20 行）

---

## 6. 执行纪律（不变）

1. **一次一个批次**：每批次独立出包、独立写发布说明、独立实机验证
2. **每个批次结束跑全量单测**（当前 313 例）
3. **不攒改动**：一个批次只碰一个主题的文件
4. **改 UI 必须四态实机截图**：手机 / 平板 / 暗色 / 1.3 倍字号
5. **不删用户已习惯的功能**：见 PRD §7 + 方案文档 §13.6
6. **不新增依赖**
7. **中文文件改动用 Node.js 写**（PowerShell 5.1 按 ANSI 解析会毁中文字面量）
8. **Android 资源里的撇号必须转义 `\'`**（法文/英文）

---

## 7. 风险登记（本轮新增）

| 风险 | 概率 | 影响 | 缓解 |
|---|---|---|---|
| widget 进程无法用 Hilt 注入 Room | **高** | B56 走不通 | widget 用 `Room.databaseBuilder` 独立实例，只读；不碰 DI |
| RemoteViews 事务超限 | 中 | 小组件崩溃 | 限 5 条、每条 2 个 TextView |
| 目录导入覆盖现有笔记 | 中 | **用户数据损失** | 预览确认 + 恢复前安全备份 + 失败不清库；**导入默认为「合并」而非「覆盖」** |
| 搜索排序变化导致用户不适应 | 中 | 体验倒退 | 保留创建时间排序为可切换项 |
| 宿主机内存不足致 R8 被 OOM 杀 | 高 | 构建失败 | 打包前 `adb emu kill`；`--max-workers=1`；失败重跑 |
| 模拟器 DocumentsUI 点文件不返回 URI | 高 | 导入链路无法端到端验证 | 已知怪癖；改用 `adb push` + 直接注入验证 |
| 模拟器旧包 `com.tourisain.onenotes` 抢前台 | 中 | 误判「App 没启动」 | 验证前 `pm disable`，验完恢复 |

---

## 8. 下轮候选（按优先级）

1. **B61 搜索框内快捷跳转**：搜到后可直接回车打开 / Tab 切换（Obsidian 做法）
2. **B62 属性模板一键套用**（B12 剩余项）
3. **B63 编辑态表格行/列提示**（B14 剩余项）
4. **B64 动态快捷方式**（B16，Android 官方静态 2 + 动态 2）
5. **B65 剪贴板快速捕获**（`util/QuickCapture` 已有基础）
