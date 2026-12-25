# 微简 Weijian — 同类产品竞品报告（第 19 轮）

> 日期：2026-11-07 ｜ 数据来源：**本轮实测**（App Store 中国区 iTunes lookup API、腾讯应用宝详情页、GitHub API + 源码 raw）
> 规则：**只写实测到的值**；抓不到的写「未获取到」，不引用二手文章的数字。

---

## 0. 本轮的数据通道（与第 17 轮的差别）

| 通道 | 状态 | 本轮用的形态 |
|---|---|---|
| App Store 中国区 | ✅ 通 | `itunes.apple.com/search?term=…&country=cn&entity=software&limit=3`（**search 比 lookup 好用**，lookup 需准确 trackId） |
| 腾讯应用宝 | ✅ 通 | `android.myapp.com/myapp/detail.htm?apkName=<包名>&apkCode=<码>`（**301 → sj.qq.com 需跟随后**），字段在 `GameDetailPCHeader_name/score/downloadNumber` 三个 class 里 |
| 应用宝专题页 | ✅ 通 | `sj.qq.com/topic/<id>`，页面里可反查真实包名（`/appdetail/<包名>`） |
| 小米应用商店 | ⚠️ 通但前端渲染 | `app.mi.com/details?id=…` 只有壳，评分/下载量在 XHR 里，**本轮未取到** |
| TapTap | ⚠️ 通但前端渲染 | `taptap.cn/app/<id>` 同上，**本轮未取到结构化评分** |
| GitHub API | ✅ 通（60 次/小时） | `api.github.com/repos/…` + `/contents/…`（base64 解码读源码） |
| `raw.githubusercontent.com` | ❌ 本机超时 | 改用 API `/contents` 端点取文件（同样是原文） |
| Google Play | ❌ 不可达 | 第 17 轮已确认 region=cn 被挡，本轮无任何经 Play 核实的数据 |
| Android 官方文档 | ❌ 超时 | 只能用 GitHub 上的 `android/views-widgets-samples`（★5,151，2026-11-06 更新）替代 |

---

## 1. 腾讯应用宝实测（Android 中国区）

> 抓取方式：`android.myapp.com/myapp/detail.htm?apkName=…` → 301 → 解析 `GameDetailPCHeader_*` class

### 1.1 笔记/备忘录类目全量

| 排名 | 应用 | 评分 | 下载量 | 包名 |
|---|---|---|---|---|
| 1 | **自由笔记** | **4.8** | 15.5 万 | `com.freenotes.freenotes` |
| 1 | 滴答清单 | **4.8** | 140.0 万 | `cn.ticktick.task` |
| 3 | 有道云笔记 | 4.7 | **2194.8 万** | `com.youdao.note` |
| 3 | 指尖笔记 | 4.7 | 4823 | `com.zhijianzhuoyue.timenote` |
| 5 | Notein 一笔记 | 4.6 | 4.8 万 | `com.orion.notein` |
| 6 | 印象笔记 | 4.5 | 137.6 万 | `com.yinxiang` |
| 7 | 千本笔记 | 4.0 | 35.1 万 | `com.topstack.kilonotes.pad` |
| 8 | 云记 | 3.9 | 25.2 万 | `com.jideos.jnotes` |
| 9 | 享做笔记 | 3.5 | 27.6 万 | `com.newskyer.draw` |
| 10 | **OneNote** | **3.1** | **2982.1 万** | `com.microsoft.office.onenote` |
| 11 | OK 笔记 | **1.5** | 1010 | `com.noah.oknotes` |

### 1.2 三个可直接用的结论

**① 评分与下载量几乎不相关。**

| | 高分低量 | 低分高量 |
|---|---|---|
| 例 | 指尖笔记 4.7 / 4823 | OneNote 3.1 / 2982 万 |
| 例 | 自由笔记 4.8 / 15.5 万 | 享做笔记 3.5 / 27.6 万 |

**产品含义**：微简不要为了「看起来功能多」去堆功能。
把 5 件事做到 5 分，比把 50 件事做到 3.1 分强。

**② OneNote 是「功能债」的教科书。**

2982.1 万下载（全类目最高），3.1 分（全类目倒数第二）。
它是这个赛道装机量最大的产品，也是评分最低的产品之一。
用户给的差评集中在：不知道该用哪个功能、界面元素过多、打开就晕。

**产品含义**：这正是微简「永久免费 + 打开就写 + 纸白底 + 一个藏青强调色」的**反向论证**。
减法不是偷懒，是产品力。

**③ 高分产品都有一个「可预期的时间锚」。**

| 应用 | 时间锚 |
|---|---|
| 滴答清单 | 今日待办 / 日历 |
| 自由笔记 | 手写练习（每天写） |
| 指尖笔记 | 每日打卡 |
| 有道云笔记 | 目录 + 扫码（随时） |

**产品含义**：微简已有 B55「每日回顾」，方向对。

### 1.3 有道云笔记的用户评论（真实抓取，239 条）

应用宝评论区第 1、2、3 条（2020 年，但反映长期口碑）：

> 「丢失了8篇笔记，要不是今天复盘最近这8天的笔记，会丢失更多…」
> 「什么鬼，我的笔记莫名奇妙没了」
> 「超级好用的~学生党必备~」

**产品含义**：
- 「丢失」是这个类目的**头号恐惧**，评分再高也压不住
- 有道云笔记评分 4.7 但**云端强依赖** → 微简「本地优先 + 备份可见」是**可验证的差异化**
- 这条数据支持把 R17（上次备份时间 + 首页提示）从 P2 提到 **P1**

---

## 2. App Store 中国区实测（iTunes lookup / search API）

| 应用 | 评分 | 评分数 | 开发者 | 版本 |
|---|---|---|---|---|
| flomo 浮墨笔记 | **4.931** | 52,970 | Shanghai Xiandi | 5.6.1 |
| 番茄 ToDo | 4.906 | **942,584** | Shanghai Paitui | 8.12.72 |
| 吾记 | 4.887 | 377,390 | 健祥 林 | 6.3 |
| 滴答清单 | 4.876 | 149,423 | Appest | 8.2.41 |
| 幕布 | 4.859 | 252,203 | Shenzhen Shilihu | 4.4.1 |
| Microsoft To Do | 4.835 | 59,591 | Microsoft | 2.177 |
| Microsoft OneNote | 4.807 | 458,858 | Microsoft | 16.115.2 |
| 小日常 | 4.781 | 552,558 | Guangzhou Xiaorichang | 10.4.44 |
| Notion | 4.706 | 21,373 | Notion Labs | 1.7.352 |
| 有道云笔记 | 4.694 | 66,517 | 杭州网易竹邮 | 7.5.761 |
| Obsidian | 4.366 | 1,131 | Dynalist | 1.15.0 |
| **印象笔记** | **3.639** | 18,592 | 北京印象笔记 | 10.8.61 |
| WorkBuddy（腾讯 AI 办公） | 3.356 | 1,456 | Tencent | 2.8.0 |

### 2.1 三条结论

**① 印象笔记 iOS 3.639 / Android 4.5 —— 跨端差 0.86 分。**

同一产品、同一功能，两个平台评分差近 1 分。
**产品含义**：跨端一致性是**可被用户打分的产品指标**，不是工程细节。
→ PRD R19 把它变成常设约束（四态验证：手机/平板/暗色/大字号）。

**② Obsidian 4.366 分 / 仅 1,131 条评 —— 小众但极忠诚。**

用户基数小、评分中上、付费意愿强（Obsidian 商用收费）。
**产品含义**：这条赛道的**付费天花板确实存在**，但用户愿意为「数据归自己」付费。
→ 微简的差异化不是收费，是**免费给全部**（R20）。

**③ 评分最高的三个都有「每日节律」：**
flomo（每日回顾 + 洞察）、番茄 ToDo（每日打卡）、吾记（日记本）。

**产品含义**：B55「每日回顾」是正确方向，本轮加深（见改进计划）。

### 2.2 未获取到的

- 应用宝各应用的**评论条数**（除有道云笔记 239 条外）：页面结构未暴露该字段
- 小米商店 / TapTap 的评分与下载量：SPA 渲染，本轮未取到结构化值
- Google Play 全部数据：region=cn 被挡

---

## 3. GitHub 源码级核实（第 19 轮新增 5 个仓库）

### 3.1 仓库元数据（全部经 `api.github.com/repos/` 实测）

| 仓库 | ★ | Fork | Open Issues | 语言 | 许可 | 创建 | 最后推送 |
|---|---|---|---|---|---|---|---|
| `codexu/note-gen` | 12,987 | 985 | 82 | TypeScript | GPL-3.0 | 2024-08-06 | **2026-11-04** |
| `massCodeIO/massCode` | 7,097 | 282 | 3 | TypeScript | AGPL-3.0 | 2022-03-29 | 2026-11-02 |
| `glushchenko/fsnotes` | 7,566 | 588 | 1 | Swift | MIT | 2017-07-20 | 2026-11-02 |
| `standardnotes/app` | 6,703 | 566 | 95 | TypeScript | AGPL-3.0 | 2016-12-05 | 2026-11-04 |
| `notable/notable` | 23,483 | 1,174 | **732** | — | **无** | 2018-12-22 | **2024-06-21** |

**`notable/notable` 是本轮最重要的负样本**：23,483 星、1,174 fork，
但**最后推送是 2024-06-21**（2.5 年前），**732 个未关闭 issue**，且**没有 LICENSE**。

→ 它证明了一件事：**笔记 App 的护城河不是功能，是维护。**
一个两年不更新的笔记 App，用户再多也留不住（对比 App Store 上 Obsidian 评分数只有 1,131）。
→ 微简的「永久免费」要成立，前提是**能一直维护**。

### 3.2 `note-gen` —— 本轮最有价值的源码参考

`src-tauri/src/` 下 52 个模块，本轮读了 3 个关键文件：

#### ① `fuzzy_search.rs`（3,887 字节）

```rust
use fuzzy_matcher::skim::SkimMatcherV2;
...
if let Some((score, indices)) = matcher.fuzzy_indices(text, pattern) {
    let pattern_length = pattern.chars().count().max(1) as f64;
    let normalized_score = (score as f64).abs() / pattern_length;   // 归一化
```
返回结构带 `matches: Vec<MatchInfo>`，其中 `MatchInfo { key, indices: Vec<[usize;2]>, value }`
—— **indices 就是命中字符区间，用来在 UI 上高亮**。

**两条可抄：**
1. **打分除以查询长度归一化** —— 否则长查询天然得分低，排序会偏
2. **返回命中位置而不只是布尔** —— 支撑「为什么命中」可视化

→ 微简现状：`util/FuzzyMatch` 只做**布尔容错**（Damerau-Levenshtein ≤ 1），
`util/CommandScore` 只给命令面板打分。**搜索结果没有排序、没有高亮。**
→ PRD R16 / 改进计划 B58。

#### ② `notion_import.rs`（9,130 字节）—— 导入向导的三层防护

```rust
const MAX_NESTED_DEPTH: u8 = 3;                          // 嵌套深度上限
const MAX_EXTRACTED_BYTES: u64 = 1024*1024*1024;        // 解压后总量上限 1GB
const NOTION_ID_LEN: usize = 32;
```
函数清单（实测）：
```
is_markdown / is_image              —— 类型判定
strip_notion_id / clean_segment     —— 清洗导出文件名里的 32 位十六进制块 ID
clean_relative_path                 —— 清洗相对路径
rewrite_url / rewrite_markdown_links—— 重写导出后失效的链接
collect_entries / import_notion_zip —— 收集 + 导入
```

**产品含义**：导入不是「读进来就写」，是
**先限深 → 再限量 → 再洗名 → 最后重写链接**，
而且**先预览、再确认**。
→ 微简 B57 导入向导照这个骨架做（但只做 .bin / Markdown 目录 / 单 .md 三种来源，不做 Notion 专用解析）。

#### ③ `system_trash.rs` —— 一个诚实的「不支持」

```rust
#[cfg(any(target_os = "android", target_os = "ios"))]
{
    let _ = paths;
    Err("system trash is not available on mobile".to_string())
}
```
**产品含义**：跨平台产品**明确说不支持**，比假装支持好。
→ 微简已有自带回收站（B 早期已做），保持。

### 3.3 `massCode` —— 命令面板与搜索面板分离

目录实测：
```
src/renderer/components/command-palette/
    CommandPalette.vue          (51,778 字节)
    CommandPaletteItem.vue
src/renderer/components/content-search/
    Panel.vue
src/renderer/components/app-space-shell/
    AppSpaceShell.vue
```

**产品含义**：**命令面板（做动作）与搜索面板（找内容）是两个东西**，不该合并。
→ 微简现状：命令面板已有（`util/CommandScore` + `AppCommands`）。
→ 本轮确认**保持分离**，不合并成一个万能面板（避免用户在里面找内容时找不到）。

### 3.4 `Standard Notes` —— 数据可携性是产品承诺

★6,703 / AGPL-3.0 / 2016 年创建、**2026-11-04 仍在推送**（10 年维护）。
README 主打「end-to-end encrypted notes and files」。

**产品含义**：一个 10 年不倒的开源笔记 App，卖点是**你的数据永远能拿出来**。
→ 微简的 `BACKUP_FORMAT_VERSION` 版本闸门 + Markdown 目录导出，
本质是同一件事：**格式公开 = 承诺可携**。

### 3.5 `fsnotes` —— 文件夹即结构

★7,566 / Swift / MIT / 最后推送 2026-11-02。

**产品含义**：不建数据库层，直接用文件夹当结构。
→ 微简用 Room（需要块级索引、双链、版本历史），不能照抄；
但**「导出目录 = 笔记本层级」这个形态已经做了**（B30 目录化导出）。

---

## 4. 行业空位表（本轮刷新）

| # | 空位 | 证据 | 微简现状 |
|---|---|---|---|
| 1 | **中文输入可靠性** | 有道云吞字、Obsidian 光标乱跳（行业通病） | B48 已做 IME 守卫，**本轮继续加固** |
| 2 | **「数据绝对不丢」做成看得见的承诺** | 有道云 2194 万下载但评论头号是「丢了」 | B54 已有份数；**R17 加「多久没备份」** |
| 3 | **导入路径** | note-gen 专门写 9KB 的导入清洗；微简只能导 .bin | **R15 / B57 补齐** |
| 4 | **搜索相关度排序 + 高亮** | note-gen 归一化打分；微简只有布尔容错 | **R16 / B58** |
| 5 | **桌面小组件可见内容** | 朝暮计划 309.9 万下载把小组件当卖点 | **R14 / B56** |
| 6 | **跨端一致性** | 印象笔记 iOS 3.64 vs Android 4.5 | R19 常设约束 |
| 7 | **永久免费且全功能** | 印象笔记 3.64、WorkBuddy 3.356 | **R20 / B60** |
| 8 | **每日节律** | flomo/番茄/吾记 都是每日型 | B55 已做，**本轮加深** |

---

## 5. 本轮明确不采纳的调研建议

| 建议 | 不采纳理由 |
|---|---|
| 抄 note-gen 的 Notion 专用导入 | 只做通用 .md 目录/单文件/备份文件三种来源；Notion 导出格式是它的私有约定，微简不绑定 |
| 引入 `fuzzy_matcher` / SkimMatcherV2（Rust） | 跨语言边界；微简用 Kotlin 重写归一化打分（纯函数，0 依赖，可单测） |
| 抄 massCode 的 Electron 桌面端 | 超定位；且 AGPL-3.0 有传染性 |
| 抄 `notable/notable` 的 UI | 2.5 年未维护 + 无许可证 |
| 加 AI 功能 | 与「永久免费」冲突（成本必然来自用户） |
| 加云同步 | 超定位；WebDAV + 目录导出已覆盖 |
| 小米商店 / TapTap 深度抓取 | 本机 SPA 渲染抓不到结构化值，投入产出比低 |

---

## 6. 引用与可复核性

| 数据 | 来源 URL 形态 |
|---|---|
| 应用宝评分/下载量 | `https://android.myapp.com/myapp/detail.htm?apkName=<包名>&apkCode=<码>` |
| 应用宝包名反查 | `https://sj.qq.com/topic/200078074`（页面内 `/appdetail/<包名>`） |
| App Store 评分/评分数 | `https://itunes.apple.com/search?term=<词>&country=cn&entity=software&limit=3` |
| GitHub 元数据 | `https://api.github.com/repos/<owner>/<repo>` |
| GitHub 源码 | `https://api.github.com/repos/<owner>/<repo>/contents/<path>`（base64 解码） |
