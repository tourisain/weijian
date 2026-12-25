# 微简 Weijian — 同类产品对标调研

> 2026-11-07 ｜ 第 17 轮调研 ｜ 配套：`2026-11-07-weijian-prd.md`、`2026-11-07-improvement-plan.md`
> 范围：① 国内外应用商店上的同类型高分/多用户产品 ② GitHub 上同类型高质量开源项目
> **数据原则**：能核实到商店页/源码的就写实测值；抓不到的写「未获取到」，绝不编造。

---

## 0. 核实通道与可信度（先看这个，再看结论）

| 通道 | 状态 | 说明 |
|---|---|---|
| App Store 商品页 | ✅ 可用 | 评分/评分数/版本/更新日期/内购档位，来自页面 `aggregateRating` JSON-LD，并与 `https://itunes.apple.com/lookup?id=<id>&country=cn` 互相印证（例：Obsidian 页 4.37/1131 ↔ lookup 4.366/1131） |
| App Store 用户评论 | ✅ 可用 | `https://itunes.apple.com/cn/rss/customerreviews/id=<id>/sortBy=mostRecent/json`，每 App 最近 50 条真实评论 —— 本文所有「用户抱怨」均出自这里 |
| 应用宝（Android 国内） | ✅ 可用 | `https://a.app.qq.com/o/simple.jsp?pkgname=<包名>`，页面 `window.systemData.appDetail` 含下载量/评分/版本 |
| **Google Play** | ❌ **不可达** | 本机 web_fetch 与 curl 均超时（region=cn 疑似不可达）。**本文不含任何「经 Play 页核实」的下载量** |
| 小米应用商店 / 酷安 / appbrain / apkpure | ❌ 不可达 | 超时或 404 |
| GitHub API | ⚠️ 限额 60 次/小时 | 优先用 `raw.githubusercontent.com`（不计配额）；tree API 一次拿全仓库文件树 |

**评分口径**：iOS 评分数 ≠ Android 评分数，两端不可合并（例：印象笔记 iOS 3.64/18,592，应用宝 Android 4.55/543）。

---

## 1. 应用商店对标（12 个主表）

| App | 平台 | 评分/评分数（来源） | 下载量（来源） | 更新活跃度 | 核心定位 | 微简该学什么 |
|---|---|---|---|---|---|---|
| **Notion** | iOS | 4.71 / 21,373（[id1232780281](https://apps.apple.com/cn/app/id1232780281)） | 未获取到 | v1.7.352，2026-11-06，极活跃 | 笔记+文档+数据库+任务+AI | 模板即增长飞轮；但移动端被批「越改越难用」→ 微简别学它的膨胀 |
| **Obsidian** | iOS | 4.37 / 1,131（[id1557175442](https://apps.apple.com/cn/app/id1557175442)） | 未获取到 | v1.15.0，2026-11-02 | 本地 Markdown 文件夹 + 关系图 + 插件 | 「本地纯文本文件 + 可选同步」路线；Quick Capture 已进化为**锁屏语音转写 + Spotlight/Siri 入口** |
| **Joplin** | iOS | 4.4 / 279（[id1315599797](https://apps.apple.com/cn/app/id1315599797)） | 未获取到 | v13.7.6，2026-09-25 | 开源 / E2EE / 多同步后端 | **WebDAV/自建同步是「无账号用户」的刚需**；评论明说「不要用坚果云同步」→ 同步踩坑要引导 |
| **Standard Notes** | iOS | 4.78 / 64（[id1285392450](https://apps.apple.com/cn/app/id1285392450)） | 未获取到 | v3.203.0，2026-11-03 | 端到端加密、跨端同步 | **隐私作为唯一卖点的成立条件**：加密同步 + 永久导出格式 + 不锁数据 |
| **Anytype** | iOS | 4.6 / 65（[id6449487029](https://apps.apple.com/cn/app/id6449487029)） | 未获取到 | v0.49.2，2026-09-25 | 离线优先 + E2EE + 自建网络 | 「本地存 + 加密同步 + 不绑账号」三件套 |
| **熊掌记 Bear** | iOS | 4.5 / 5,170（[id1016366447](https://apps.apple.com/cn/app/id1016366447)） | 未获取到 | v3.0.4，2026-11-03 | 优雅 Markdown 写作 + 反链 + 手写 | **「隐藏 Markdown 符号」的纯阅读态**；用户评论直接喊「能不能出个 Windows 版啊求求了」 |
| **思源笔记** | iOS + Android | 4.24 / 294（[id1583226508](https://apps.apple.com/cn/app/id1583226508)）；应用宝 0 分/0 评 | 应用宝 **3,885 次**（[org.b3log.siyuan](https://a.app.qq.com/o/simple.jsp?pkgname=org.b3log.siyuan)） | v3.8.9，2026-10-29 | 块 + 大纲 + 双链 + 全离线 | 形态最像的国产对标；评论把「同步要花钱」列为**最大缺点** → 印证「核心功能不能锁在付费后」 |
| **滴答清单** | iOS | 4.88 / 149,423（[id626144601](https://apps.apple.com/cn/app/id626144601)） | 未获取到 | v8.2.41，2026-10-30 | 待办 / GTD / 提醒 / 日历 / 番茄钟 | **提醒 + 日历视图**是刚需；「今晚7点陪老婆看电影」这种**自然语言时间识别**；内购仅 **¥16 / ¥168** 两档 |
| **flomo** | iOS | 4.93 / 52,970（[id1552314395](https://apps.apple.com/cn/app/id1552314395)） | 未获取到 | v5.6.1，2026-11-06 | 极简卡片流 + 语音备忘 | **「每日回顾 + 量化统计」把记录变成习惯**；官方页面自曝「flomo 不擅长做什么」；内购 ¥99（MAX） |
| **记事本 (Komorebi)** | iOS | 4.87 / 34,169（[id1004291915](https://apps.apple.com/cn/app/id1004291915)） | 未获取到 | v4.1.1，2026-10-28 | 极简便签：秒开即写、**便签小组件 + 锁屏小组件**、6 色分类、字数统计、买断去广告 | **微简最直接的正面对标**：10 年只做「简单」；无账户可离线；**小组件是留存核心** |
| **极简待办** | iOS | 4.87 / 116,990（[id993066159](https://apps.apple.com/cn/app/id993066159)） | 未获取到 | v2.27.9，2026-10-30 | 待办 + 便签 + 提醒 + 番茄钟 + 小组件 + 共享清单 | 「极简」在国内能撑起 **11 万+ 评分**；**终身会员**模式（评论「已购终身会员」） |
| **有道云笔记** | iOS + Android | 4.69 / 66,517（[id450748070](https://apps.apple.com/cn/app/id450748070)）；应用宝 4.67 / 10,635 | **应用宝 2,194 万次**（[com.youdao.note](https://a.app.qq.com/o/simple.jsp?pkgname=com.youdao.note)） | iOS v7.5.761 2026-10-12 | 扫描/OCR/语音/手写/MD/AI | 订阅定价实测：**月 18 元 / 年 198 元** → 同类普遍「订阅锁核心功能」；用户骂「吞字」「删字要反应一会」「多按几下就删多了」 |

### 已核实补充（不进主表，供 PRD 取用）

| App | 数据 | 用途 |
|---|---|---|
| **印象笔记 CN** | iOS **3.64** / 18,592（[id1356054761](https://apps.apple.com/cn/app/id1356054761)）；应用宝 4.55 / 543 / **137 万次** | **付费反弹教科书**：iOS 3.64 vs Android 4.55 |
| **幕布** | 4.86 / 252,203（iOS）；应用宝 4.84 / 1,644 / **86 万次** | 大众评价好但 Android 评价一般 |
| **自由笔记** | 4.86 / 458,767 | iOS 评分量级最大的国产笔记（手写 + PDF 批注） |
| **番茄ToDo** | 4.91 / 942,584 ｜ **吾记（日记）** 4.89 / 377,365 ｜ **OneNote** 4.81 / 458,858 ｜ **Goodnotes** 4.56 / 703,073 ｜ **Notability** 4.29 / 626,033 | 评分量级基准 |
| **Craft** 4.82/4,113 ｜ **Heptabase** 4.6/35（白板+卡片盒）｜ **Capacities** 4.28/116 ｜ **Metion** 4.75/2,759 ｜ **wolai** 4.08/1,308 ｜ **FlowUs** 3.79/1,072 | 付费/小众样本 |
| **停滞样本** | **Simplenote** 4.83/1,293，最后更新 **2024-11-04**（近 2 年未更新）；**Logseq** 4.38/265，最后更新 **2024-04-23**（2.5 年未更新） | **纯 Markdown 工具若无生态/同步，评分会停在数百** → 这是微简的警示 |
| **付费样本** | **Anki** ¥168 一次性（4.12/1,252）；**Day One** 描述自述「全球 1500 万+ 下载、20 万个 5 星」（4.84/24,335） | 学习刚需与订阅定价基准 |

---

## 2. GitHub 开源对标（本轮新增 5 个，均已核实仓库元信息）

| 仓库 | ★ | 技术栈 | 最后推送 | 核心机制（已核实到文件） | 对微简的启示 |
|---|---|---|---|---|---|
| [usememos/memos](https://github.com/usememos/memos) | **64,335** | Go + React（自托管，SQLite） | 2026-11-06 | `markdown/ast/tag.go` 的 `TagNode{Tag, Source}`（**标签值与原始拼写分开存**）；`markdown/parser/tag.go` 的 `TagMatch{Start, End, Value}` + **Unicode XID_Continue** 判定标签字符（**天然支持中文标签**）；`core/memoexport/{reader,writer,format,path,validate}.go`（导出是独立模块）；`proto/.../memo_service.pb.go` 的 `Visibility{PRIVATE, PROTECTED, PUBLIC}`（**可见性是数据模型一等字段**） | ① **正文 `#tag` 的现成算法参考**（R3 可直接抄）② 导出拆成 reader/writer/format/validate 的独立模块（微简 `util/MarkdownExport.kt` 已是同构）③ 私密性做进数据模型 |
| [toeverything/AFFiNE](https://github.com/toeverything/AFFiNE) | **74,290** | Rust + TypeScript（Electron） | 2026-11-07 | topics 含 `crdt` / `notion-alternative` / `miro` / `rust`；画布 + 文档双形态 | 白板与文档统一在同一编辑器 —— **但 CRDT 同步路线微简已否**，只借「双形态」的产品思路 |
| [appflowy-io/AppFlowy](https://github.com/appflowy-io/AppFlowy) | **78,370** | Dart / Flutter + Rust | 2026-11-02 | `frontend/appflowy_flutter/integration_test/desktop/sidebar/sidebar_favorites_test.dart`（**收藏是侧栏一级入口，有专门测试**） | 收藏/空间是**一级入口**（微简已同构，但可学它的测试密度） |
| [hedgedoc/hedgedoc](https://github.com/hedgedoc/hedgedoc) | **7,505** | TypeScript（实时协作 Markdown） | 2026-11-06 | topics: `collaboration` / `real-time` / `editor` | 协作是它的全部价值 —— 微简明确不做；但**多人同时编辑**的冲突处理思路可用于多端同步 |
| [silverbulletmd/silverbullet](https://github.com/silverbulletmd/silverbullet) | **6,476** | TypeScript + **Lua** | 2026-11-06 | 「The malleable knowledge base… Powered by Markdown and **Lua**」→ 用脚本把知识库**变成可编程的** | 「可编程」是差异化空位，但引入脚本引擎对极简 App 是重武器，**不做**；只借「一套文件 + 一个入口」的极简心智 |

> 其余 40+ 个项目已在 `2026-11-04-workbench-redesign-plan.md` §2.1–§2.17 逐轮核实，不在此重复。

---

## 3. 功能矩阵对标

| 能力 | 哪些 App 有（已核实） | 微简 | 差距 |
|---|---|---|---|
| Markdown 块级编辑 | 思源/Notion/Anytype/Bear/Joplin/Obsidian/HedgeDoc/SilverBullet/Memos | ✅ | 无差距 |
| 本地纯文本文件为存储 | Obsidian/思源/Bear/Logseq/SilverBullet/Memos | ✅ | 无差距 |
| 双向链接 / 关系图 | Obsidian/思源/Notion/Anytype/Heptabase/wolai | ✅ | 关系有，**图谱探索弱**（缺缩放/筛选/局部图） |
| **每日笔记 / 时间线** | 思源/Anytype/Day One/flomo/吾记/**Memos**（topics 含 timeline） | ❌ | **最大功能缺口**：行业标准入口 |
| **回顾 / 量化统计** | flomo 每日回顾+统计、Day One 时间/日历视图、Metion 写作统计小组件 | ❌ | 差异化空位（见 §4） |
| 闪卡 / 间隔重复 | 仅 Anki（独立 ¥168 买断） | ❌ | 空位：笔记 → 卡片 → 本地 SRS |
| 手写 / 笔迹 | Goodnotes/Notability/自由笔记/Bear(iPad)/有道云 | ✅ 有手写 | 持平 |
| 白板 / 空间化思考 | Heptabase/Goodnotes/Anytype/AFFiNE | ❌ | 成本高，可先用关系图轻量切入 |
| OCR / 扫描 | 有道云/印象笔记/自由笔记 | ❌ | Android 可行 |
| 语音转写 | Notion/Goodnotes/Notability/幕布/滴答清单/Obsidian Quick Capture(锁屏) | ❌ | 高频、用户呼声高 |
| 提醒 / 日程 / 番茄钟 | 滴答清单/极简待办/番茄ToDo/Joplin/Notion | ✅ 仅提醒 | 缺「日历视图 + 重复提醒 + 专注计时」 |
| 协作 / 共享清单 | Notion/幕布/有道云/极简待办/Anytype/HedgeDoc | ❌（有意不做） | 保持不做，但 PRD 要写明替代路径 |
| 云同步（账号制） | 几乎全部 | ❌ | **最大结构性差距**（与「无账号免费」定位冲突，是取舍不是缺陷） |
| 自建/自选同步 | Joplin/Obsidian/思源 | ✅ WebDAV | 补「同步状态可见 + 冲突处理」 |
| 端到端加密同步 | Standard Notes/Anytype/思源/Reflect Open/Day One | ❌（仅本地密码 + 私密笔记） | 空位 |
| 开放导出格式 | 几乎全部（md/html/pdf/纯文本） | ✅ .md 目录化 | 需「导出可完整再导入」（链接/标签/提醒往返） |
| 模板 | Notion(上千)/有道云/印象笔记/幕布/滴答清单 | ✅ 14 个 | 数量不重要，**可自建/参数化**才是差距 |
| 命令面板 / 快捷键 | Obsidian/Bear/Metion | ✅ ⌘K | 无差距 |
| 桌面小组件 | 极简待办/记事本/番茄ToDo/幕布/Metion | ✅ 仅静态 | 缺「可交互 / 锁屏 / 实时活动」 |
| 桌面端客户端 | Notion/Obsidian/Bear/Standard Notes/Anytype/Simplenote | ❌（仅分享导出） | 用户明确呼声（熊掌记评论） |
| 离线优先 | Obsidian/思源/Standard Notes/Anytype/Memos/Simplenote/记事本 | ✅ | 无差距 |
| AI 能力 | Notion/Goodnotes/Notability/有道云/印象笔记/自由笔记 | ❌ | 行业标配，但用户对「额度缩水 / AI 空洞洞察」强烈反弹 |
| **数据不丢 / 可恢复** | 普遍做得很差（Notability 文件夹丢失、Goodnotes 文件丢失、自由笔记卸载不保存） | ✅ 备份/恢复/版本 diff | **微简最强护城河，应产品化放大** |
| 版本历史 diff | wolai（页面/块历史）/思源 | ✅ | **领先项**，几乎无对手做行级 diff |
| 属性化 | Notion/Anytype/思源 | ✅ | 无差距 |
| 系统级快速捕获 | flomo(微信输入)/Obsidian(锁屏语音+Spotlight+Siri) | ✅ 快速记录（渠道待补） | 需覆盖锁屏/剪贴板/Spotlight |

---

## 4. 用户反复要、但行业普遍没做的需求（空位）

> 每条都有真实评论支撑（来源：对应 App 的 App Store 评论 RSS，URL 见 §1）。

**① 数据绝对不丢 + 一键找回（最强空位）**
- Notability：「恶性bug — 文件夹全部丢失」「考试笔记突然消失，只有机器人客服」
- Goodnotes：「垃圾 把我文件全部搞不见了 都备份了的」「一直闪退用不了」
- 自由笔记：「卸载之后不会保存…里面的所有东西都没有了」
- 印象笔记：「突然收费，里面的内容都无法导出来」
→ 全行业靠「云」掩盖本地可靠性，订阅一到就爆。**微简的备份/恢复 + 版本 diff 可以升级为「自动本地快照 + N 天可回滚 + 一键导出可自持」—— 没有第二个玩家做这个定位。**

**② 突然收费 / 锁数据的信任崩塌**
- 印象笔记 iOS 3.64 分 vs Android 4.55 分；评论：「没有任何通知的，突然收费…原先保存的重要内容都无法导出」
- 熊掌记：「已取消订阅自动扣费 :: 诈骗软件」
→ 用户为「可迁移性」付费，不为功能付费。**PRD 必须写死：未来任何收费都不得让导出能力退化。**

**③ 回顾 / 复盘机制（让旧笔记产生复利）**
- flomo 官方描述：「每日回顾：通过推送、小组件等方式，让过往记录持续产生价值」「量化统计：看见自己的成长轨迹」
- Day One：「时间和日历视图有助于保持动力」
→ 微简有版本历史 + 模板 + 标签，完全够格做「每日回顾 / 周复盘」，且 100% 免费本地完成。

**④ 中文输入可靠性（国内用户吐槽最集中的一层）**
- 有道云笔记：「吞字」「复制粘贴都能乱改…全部变成1、1、1」「新版 md 编辑器卡的要死 删除文字还要反应一会 多按几下就删多了」
- Obsidian：「光标乱跳，不听指挥」
- 幕布：「ipad 外接蓝牙键盘…输入框焦点丢失跳出，无法接续语音听写」
- Notion：「语音输入途中经常跳行或者自己中断…会把上一段的部分文字删除」
→ **「不吞字、不抢焦点、删字不延迟」在国产笔记里几乎是空白**，可写进 PRD 的硬指标。微简本轮已做的 IME 组合区守卫正对这个方向。

**⑤ 系统级快速捕获（已成独立品类）**
- Obsidian Quick Capture 已支持**锁屏语音转写 + Spotlight + Siri**
- flomo 支持微信输入
- 社区已有独立 App（CAPTURR / Capture for Roam：语音转写 + OCR + 离线 outbox）
→ 微简已有「快速记录 + ⌘K」，缺的是**锁屏 / 桌面 / 剪贴板 / Spotlight / 通知栏**这些系统入口。

**⑥ 本地优先 + 私密 AI 跑在用户自己的文件上**
- Reflect Open：「local-first note-taking app… private AI over your own files」
- 反面：Notion「新额度很令人不满…折扣太多太狠」；flomo「这个洞察无非就是加了一堆 skill 的聚合体…机械问一些老生常谈的问题」
→ 用户要「不缩水、不上传、能问自己笔记」的 AI。**微简走「本地小模型 / 自带 API Key + 永久免费」是唯一没被大厂占的位置。**

**⑦ 闪卡 / 记忆复习从笔记生成**
- Anki 独立存在且是 ¥168 买断的学习刚需；笔记 App 无「从我的笔记一键生成卡片 + 本地 SRS」
→ 微简有标签 + 属性 + 块结构，可做「块 → 卡片 → 本地间隔重复」，全程离线免费。

**⑧ 桌面端 + 无账号的多端路径**
- 熊掌记：「能不能出个 Windows 版啊求求了！！！」
- Standard Notes 评分关键词就是「Cross-platfo」
→ 用户要多端，但拒绝为多端注册账号。空位：**Windows/Mac 端只做本地 + WebDAV/文件夹同步，不做账号**。

**⑨ 移动端 Markdown 大纲**
- 有道云笔记：「非常需要查看 md 文档大纲功能…我看电脑端已经支持了，移动端这是核心需求」
- Joplin：「非常需要一个大纲目录，编写长文太需要这个了」
→ ⚠️ **注：微简已有大纲能力**（编辑器顶栏大纲按钮 → 标题层级列表），此项属**调研方未掌握微简现状**，非真实缺口。

**⑩ 本地提醒闭环**
- 滴答清单 / 极简待办 / 番茄ToDo 把提醒 + 番茄钟做成订阅卖点
- 思源用户把「同步要花钱」当最大缺点
→ 「提醒 + 日历 + 每日回顾」三件套若在微简保持免费，是最直接的口碑差异点。

---

## 5. 结论与优先级（直接喂给 PRD / 改进计划）

| 洞察 | 证据强度 | 实现成本 | 结论 |
|---|---|---|---|
| 「数据绝对不丢 + 一键找回」无人认真做 | **强**（4 个 App 的用户投诉） | 中 | **列为 P0**，把微简的备份/恢复/版本 diff 升级为产品卖点 |
| 中文输入可靠性是国产空白 | **强**（4 个 App 投诉） | 低-中 | **列为 P0**，已做一半（IME 守卫），继续补「删字不延迟」 |
| 每日回顾 / 时间线是行业标准入口 | **强**（5 个 App 有） | 低-中 | **列为 P0**（PRD G9），可复用现有「今天/本周」分段 |
| 列表型小组件是留存核心 | **中**（3 个高分 App 把小组件当核心） | 大 | P1，排在命令面板之后 |
| 正文 `#tag` 联动 | **中**（Memos 有成熟实现） | 中 | P1，但**算法已有源码可抄**（Memos `markdown/parser/tag.go`） |
| 桌面端（Win/Mac） | **强**（用户呼声） | 极高 | 记录需求，**本轮不做**（超出极简 App 定位） |
| 闪卡 / 本地 SRS | **中** | 中 | 记录需求，下一轮评估 |
| AI | 强（行业标配）但用户反弹大 | 高 | 只做「本地 / 自带 Key」，不做云端额度制 |
| 云同步 / 协作 | 强 | 极高 | **明确不做**（与定位冲突），但需在 PRD 写明「WebDAV/文件夹同步」是替代路径 |

---

## 6. 排除项 / 抓不到的数据

| 项 | 状态 | 原因 |
|---|---|---|
| 全部 Google Play 商品页 | ❌ | 本机双通道均超时（region=cn 疑似不可达）。**若需一手 Play 数据，请在可直连的网络环境按 `https://play.google.com/store/apps/details?id=<包名>&hl=zh_CN` 复核 §1 的 12 个包名** |
| Obsidian 的 Play 下载量 5,000,000+ / 4.41 / 17,683 | ⚠️ **仅二手** | 来自引用 Play 列表页的聚合文章，未直连核实，**不得作为一手数据写进对外材料** |
| 小米商店 / 酷安 / appbrain / apkpure | ❌ | 超时或 404 |
| 应用宝上的 Notion/Obsidian/Joplin/Anytype/Standard Notes/Anki/Goodnotes/滴答清单/flomo | 无数据 | 应用宝不收录这些包名（返回空壳页），Android 端下载量缺失 |
| App Store 内购档位**商品名**（Notion/Bear/Standard Notes/印象笔记） | 未取到 | 价格数值可取（滴答清单 ¥16/¥168、flomo ¥99、有道云 ¥198），商品名未落入解析窗口 |
| Trialogue | 未核实 | CN/US 商店搜索均无匹配 |
| App Store 评论覆盖 | 有局限 | 每 App 仅最近 50 条（CN 商店，偏 iOS 用户），不覆盖 Android 侧评论 |
| 微简自身的「缺口」判定 | 部分依赖前提 | 调研以任务简报给定的功能清单为准，**微简实际已有而简报未列的能力（如大纲、语音、手写）会被误判为缺口**，PRD 已回填修正 |
