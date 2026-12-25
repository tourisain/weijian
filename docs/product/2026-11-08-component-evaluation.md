# 微简 Weijian — 第三方组件引入评估报告

> 日期：2026-11-08（第 20 轮）
> 范围：用户列出的 17 个组件，逐个对照微简现状，决定「用我的 / 用它的 / 不要」
> 状态：**仅评估，未改任何代码**。等你拍板后再动手。
> 依据：微简当前源码实读 + 四个库的 GitHub API 实测 + 应用商店/社区资料

---

## 0. 一句话结论

> **17 个组件里，15 个建议直接不要。**
> 真正值得考虑的只有 **1 个半**：**AndroidMath（公式渲染）** 和 **Lottie（可选的动效素材）**。
> 其余 15 个要么微简**已经有更好的做法**，要么**根本用不上**（View 体系组件，而微简是纯 Compose）。

**为什么不批量加**：微简现在 APK 只有 **2.88 MB**，单测 **358 例全绿**，0 次 commit 的干净工作区。
每加一个第三方库，都是往「永久免费 + 极简 + 本地优先」这个定位上加一块别人维护的重量级代码。
**加了就要一直维护，还得为它做 R8 混淆规则、体积回归、崩溃归因** —— 这些成本是永久的，收益却常常是零。

---

## 1. 微简的技术底色（决定了所有判断）

先说清楚微简是什么形态的 App，因为**下面 17 个里有 8 个是 View 体系的组件，对纯 Compose 项目要么用不上、要么是倒退**。

| 维度 | 现状（实读源码确认） |
|---|---|
| UI 框架 | **纯 Compose**（`buildFeatures { compose = true }`，无 `viewBinding`、无 XML 布局 Activity） |
| 架构 | 单 Activity + Navigation Compose，Hilt 依赖注入，Room 7 张表 |
| 语言/版本 | Kotlin，JVM target 17，Compose BOM 2024.06.00（= compose-ui 1.6.8） |
| minSdk | **26**（Android 8.0） |
| 现有依赖数 | **约 25 个**（core/activity/lifecycle/compose×6/navigation/hilt×3/room×3/coil/coroutines/work/biometric/gson/okhttp/datastore/security-crypto/fonts/serialization） |
| APK 体积 | **2,880,001 字节（2.75 MB）** |
| 单测 | 358 例全绿 |
| 存储 | Room（笔记）+ DataStore Preferences（33 个偏好键） |
| 图片加载 | **Coil 2.5.0**（`coil-compose` + 自定义 `ImageLoaderFactory`） |
| Markdown | **自研**：`MarkdownLineParser`（169 行） + `WysiwygRenderer`（318 行）+ `TableLayout`（53 行）+ `MarkdownExport` |
| 动画 | **零第三方**；Compose 内建（`AnimatedContentTransitionScope` 等） |
| 公式 | **自研但很弱**：`$...$` 只把 `^`/`_` 换成 `↑`/`↓` + 等宽斜体 |

### 关键判断依据

**微简的 Markdown 渲染器是「编辑器的一部分」，不是「预览器的一部分」。**
它必须在**编辑态**做到「光标偏移 ↔ 渲染位置」1:1 对应 —— 否则大纲跳转、块引用、撤销都会错位。
Markwon 这类库输出的是 `Spanned` 绑给 `TextView`，**给不了 Compose 编辑态提供偏移映射**。
这是「自研更好」的**硬理由**，不是偏好问题。

---

## 2. 逐个组件评估

### 2.1 结论速查表

| # | 组件 | 建议 | 核心理由（一句话） |
|---|---|---|---|
| 1 | **MMKV** | ❌ 不要 | 微简 33 个偏好键、全部低频读写，DataStore 的 ~2–5ms 完全够；MMKV 换来的是第三方 so 库 + 数据丢失风险 |
| 2 | **Glide** | ❌ 不要 | 微简已用 Coil 2.5.0（Compose 原生），Coil 性能实测全面优于 Glide；换 Glide 是**倒退** |
| 3 | **glide-compiler** | ❌ 不要 | 跟着 Glide 走，Glide 不要则它更不要；且它是注解处理器（kapt），拖慢构建 |
| 4 | **Lottie** | 🟡 **可考虑** | 活跃维护（2026-02）、Apache-2.0；但微简当前**零动效需求**，只在「想要一套精致引导动画」时才值 |
| 5 | **markwon-core** | ❌ 不要 | 自研渲染器已覆盖 11 种块级类型且能撑住编辑态偏移；Markwon **2024-04 停更 2.5 年**、102 个未关 issue |
| 6 | **markwon-ext-tables** | ❌ 不要 | 表格**自研已有**（`TableLayout` 53 行 + 预览态按内容估列宽 + 横向滚动）；且 ext-tables 依赖 markwon-core |
| 7 | **flexbox-layout** | ❌ 不要 | Compose 里 `FlowRow` 就是它；且该库 **2024-04 停更**，纯 View 组件 |
| 8 | **material-components-android** | ❌ 不要 | 这是 **View 体系**的 MDC（`com.google.android.material`）；微简用 Compose Material3，**两套并存会打架** |
| 9 | **androidx-constraintlayout** | ❌ 不要 | Compose 里用 `ConstraintLayout` 要另引 `constraintlayout-compose`；微简现在用 Box/Row/Column 就够 |
| 10 | **androidx-viewpager2** | ❌ 不要 | Compose 里用 `HorizontalPager`；且 ViewPager2 是 View 组件 |
| 11 | **AndroidMath** | ✅ **唯一值得认真考虑的** | 微简的公式渲染是「箭头 + 等宽斜体」的**假渲染**；AndroidMath 是真 LaTeX 排版 |
| 12 | **androidx-appcompat** | ❌ 不要 | 微简用 `ComponentActivity`，不需要 AppCompat 的主题/兼容层；引入会拖入 View 体系 |
| 13 | **androidx-lifecycle-process** | ❌ 不要 | 它只给 `ProcessLifecycleOwner`（进程级前后台）；微简已有 `ActivityLifecycleMonitor` + WorkManager 做同样的事 |
| 14 | **androidx-lifecycle-runtime-ktx** | ⚪ **已经有了** | `build.gradle.kts` 第 116 行已声明 `androidx.lifecycle:lifecycle-runtime-ktx:2.7.0`，无需再加 |
| 15 | **androidx-multidex** | ❌ 不要 | minSdk 26 早已原生支持多 dex（API 21+），加它是**纯粹的死重量** |
| 16 | **androidx-webkit** | ❌ 不要 | 微简**零 WebView 使用**（全项目 grep 无 `WebView`），webkit 是给 WebView 增强用的 |
| 17 | **androidx-coordinatorlayout** | ❌ 不要 | View 体系组件；Compose 里对应的是 `Scaffold` + `SnackbarHost`，微简已在用 |

---

### 2.2 需要展开说明的六个

#### ① MMKV —— 「性能优势」在微简这里没有意义

实测数据（社区基准，多方一致）：

| 操作 | SharedPreferences | DataStore | MMKV |
|---|---|---|---|
| 单次写入 | ~1.5 ms | ~3–5 ms | **~0.1 ms** |
| 单次读取 | ~1.2 ms | ~2 ms | **~0.05 ms** |

MMKV 确实快。但**快得没有意义**：

1. **微简的偏好读写量极小**：33 个键，全是「主题 / 语言 / 字号 / WebDAV 配置 / 上次备份时间」这类**用户配置**，一次会话读几十次，每次 2 ms —— 总计不到 1 ms 的差别，用户感知是零。
2. **微简的主存储是 Room，不是 KV**。笔记正文、块索引、双链、版本历史全在 SQLite 里。MMKV 替代不了 Room。
3. **DataStore 是官方方案，且微简已经在用**，33 个键全走 `Flow` 响应式（改主题、字号会即时生效）。MMKV 是**同步 API**，改回同步反而要重新包一层 Flow —— 净亏。
4. **数据安全**：DataStore 有事务保证（崩溃回滚到完整状态）；MMKV 靠 OS 回写，**极端崩溃/断电可能丢数据**。对一个主打「数据绝对不丢」的产品，这是拿命去换 2 ms。
5. **成本**：MMKV 是 so 库（每个 ABI 一份），R8 还要写 keep 规则，且它**不是官方组件**。

> **结论：不要。** 如果将来微简要做「高频缓存」（比如手写笔迹的实时落盘、大量缩略图缓存），那时再评估 MMKV —— 但那更可能用 Room + WAL 或直接内存 + 定时落盘。

#### ② Glide + ③ glide-compiler —— 换过去是**倒退**

微简**已经用 Coil 2.5.0**（`io.coil-kt:coil-compose`），并在 `MemoApplication` 里自定义了 `ImageLoaderFactory`（内存缓存 15% / 磁盘缓存 2% / crossfade 关掉）。

社区实测（100 张不同尺寸网络图）：

| 库 | 平均加载 | 首次加载 | 缓存加载 | 内存占用 |
|---|---|---|---|---|
| **Coil 3.3.0** | **185 ms** | **320 ms** | **25 ms** | **68 MB** |
| Glide 4.16.0 | 210 ms | 350 ms | 30 ms | 更高 |

- Coil 是 Kotlin 协程驱动、**Compose 原生**（`AsyncImage`），Glide 是 View 体系（`Glide.with().into(ImageView)`）。
- 微简现在有 **3 处 `AsyncImage`**（`PageEditor`、`ImagePreviewDialog`、附件行），全在 Compose 里。换 Glide 意味着这三处要退回 `AndroidView` 包装 —— **代码变多、性能变差**。
- `glide-compiler` 是 **kapt 注解处理器**，会拖慢构建（微简已经有 Room + Hilt 两个 kapt 了）。
- Glide 自身 2026-11 仍在更新，但它服务的是 **View 时代**。

> **结论：不要。** 唯一能考虑 Glide 的场景是「要读 Glide 生态的 transform」，微简没有这个需求。

#### ④ Lottie —— 唯一可能加的「体验型」依赖

| 项 | 实测 |
|---|---|
| 仓库 | `airbnb/lottie-android` ★35,769 |
| 最后推送 | **2026-02-15**（活跃） |
| 许可 | Apache-2.0 |
| 未关 issue | 84 |

**优势**：能用 JSON 做精致动画（引导页、成就、加载态），比 Compose 内建动画表达力强得多。

**微简的现状**：全项目 **零 Compose 动画 API 命中**（`animateFloatAsState` / `AnimatedVisibility` / `Crossfade` 都没用），转场动画用的是 Navigation 的 `AnimatedContentTransitionScope`。**说明微简目前是「安静」的设计取向** —— 这跟「纸白底 + 一个强调色 + 打开就写」的定位是一致的。

**判断**：
- 如果要做**首次启动的引导动画**（比如 3 帧讲清「打开就写 / 数据在本地 / 永久免费」），Lottie 是合适的工具。素材可用 LottieFiles 的现成 JSON（免费商用需逐个核对授权）。
- 但**现在不需要**。引导用一张静态插画 + 文字同样成立，且更省电、更快、无依赖。
- Lottie 会让 APK 增加约 **400 KB–1 MB**（取决于素材与 `lottie-compose` 模块），对一个 2.75 MB 的 App 是 **30%+ 体积增长** —— 这是**要慎重**的理由。

> **结论：暂不加。** 若将来要上引导动画，再引入，且只引 `lottie-compose`（不引 `lottie` 全量）。

#### ⑤ markwon-core + ⑥ markwon-ext-tables —— 三条硬理由

**理由一：Markwon 已停更 2.5 年。**

| 项 | 实测 |
|---|---|
| 仓库 | `noties/Markwon` ★3,421 |
| 最后推送 | **2024-04-17** |
| 未关 issue | **102** |
| 许可 | Apache-2.0 |
| 最新版 | 4.6.2 |

停更两年半、102 个 issue 悬而未决 —— 对一个要长期维护的 App，引入一个**停止维护的解析器**是长期负债。

**理由二：Markwon 渲染到 `TextView`，微简是 Compose。**
Markwon 的产物是 `Spanned`（`setMarkdown(textView, md)`）。要在 Compose 里用，得走 `AndroidView` + `remember` 桥接。微简现在的渲染是**原生 Compose 组件树**（`Row`/`Column`/`Surface`/`Text`），能直接做「点击标题跳大纲」「点击引用打开对应笔记」「行内代码块复制」等**交互式**能力 —— `Spanned` 做不了这些。

**理由三：微简的自研渲染器不是「凑合」，是有专门设计目标的。**

`MarkdownLineParser`（169 行）+ `WysiwygRenderer`（318 行）+ `TableLayout`（53 行）覆盖了：

| 能力 | 自研现状 |
|---|---|
| 标题 H1–H6 | ✅ 带层级字号映射 |
| 段落 + 行内格式（粗/斜/下划线/删除线） | ✅ `InlineMarkdownText` |
| 有序 / 无序列表 | ✅ **序号原文保留**（`1.` `2.` 是内容的一部分） |
| 任务列表 | ✅ `TaskListItem` 带勾选态 |
| 引用 | ✅ `Row` + 竖线 |
| 代码块 | ✅ `Surface` + 等宽 |
| 分隔线 | ✅ |
| **表格** | ✅ **按内容估算列宽 + 横向滚动**（均分权重会把长内容挤成多行） |
| 公式 | ⚠️ **弱**（见 §3） |

`MarkdownBlock` 的 11 个分支里，只有 `InlineFormula` 是「假渲染」。

**Markwon 唯一可能赢的地方**：CommonMark 规范完整性（嵌套列表、引用嵌套、HTML 实体等边界）。
微简的解析器是**面向编辑器**的简化实现，复杂嵌套（列表里套引用、引用里套代码块）可能解析不准。
→ 但这是**可以局部补强**的问题（改 `MarkdownLineParser` 几十行），不是引入一个 2.5 年没维护的库的理由。

#### ⑧ material-components-android —— 最容易踩的坑

这个包名看起来像「Material 组件」，容易误以为是 Compose 的 Material3。实际上：

- `com.google.android.material:material` = **View 体系**的 Material Components（`MaterialButton`、`TextInputLayout`、`BottomSheet`…）
- Compose 版是 `androidx.compose.material3:material3` —— **微简已经用了**（`build.gradle.kts` 第 123 行）

同时引入两套 Material 会带来：主题属性冲突（`?attr/colorPrimary` 两套定义）、`MaterialTheme` 与 `MaterialComponentsTheme` 语义打架、R8 规则翻倍、APK 涨 1–2 MB。

> **结论：绝对不要。** 如果确实要某个 MDC 的 View 组件（比如 `TextInputLayout` 的计数框），**单独引那个组件的依赖**（如 `com.google.android.material:material` 换成 `com.google.android.material:material-textfield`），不要引全量。

#### ⑨⑩⑫⑯⑰ —— View 体系组件，微简是纯 Compose

| 组件 | Compose 里的对应物 | 微简现状 |
|---|---|---|
| `constraintlayout` | `androidx.constraintlayout:constraintlayout-compose`（另引）或 Box/Row/Column | 用 Box/Row/Column，**够用** |
| `viewpager2` | `HorizontalPager`（Compose Foundation 1.4+） | 微简**没有横滑页面**（导航走 Navigation Compose） |
| `appcompat` | `ComponentActivity` | 微简的 `MainActivity` 继承 `ComponentActivity` ✅ |
| `coordinatorlayout` | `Scaffold` + `SnackbarHost` | 微简的 `Scaffold` 已在用 ✅ |
| `webkit` | WebView 增强（多进程 WebView、WebViewFeature） | **全项目零 WebView** ❌ |

这五个里，`appcompat` / `coordinatorlayout` / `constraintlayout` **已经被 Compose 天然覆盖**（而且微简已经覆盖了），
`viewpager2` / `webkit` **对应功能微简根本没有**（没有横滑页面、没有 WebView）。

引入它们 = 往纯 Compose 项目里塞 View 体系 = 引入生命周期/内存/主题的三重麻烦，换来零收益。

#### ⑬ androidx-lifecycle-process —— 功能重复

`lifecycle-process` 只有一个东西：`ProcessLifecycleOwner`（进程级 ON_START/ON_STOP）。
微简**已经有等价物**：

- `util/ActivityLifecycleMonitor.kt` —— 已在监听 Activity 前后台
- `util/CleanupWorker.kt`（WorkManager）—— 已在做定时清理
- `MemoApplication.runPostConsentInitialization()` —— 已在做进程级初始化

再加一个 `ProcessLifecycleOwner` 只是多一个生命周期观察者，不解决任何新问题。

#### ⑭ androidx-lifecycle-runtime-ktx —— **已经有了**

`build.gradle.kts` 第 116 行：
```kotlin
implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.7.0")
```
无需再加。（`lifecycle-runtime-compose`、`lifecycle-process` 是它的兄弟包，不是同一个东西。）

#### ⑮ androidx-multidex —— minSdk 26 下是**纯粹的死重量**

多 dex 支持从 **API 21** 就是系统原生能力（`dexopt` 的 `multidex` 标志）。
微简 `minSdk = 26` → **系统原生就是 multidex**，加 `androidx-multidex` 只会往 APK 里塞一个空壳类。
（多 dex 真正的问题是 **64K 方法数限制**，但那个 2026 年早就不是问题了 —— R8 + minSdk 26 的项目方法数早就够。）

---

## 3. 唯一值得认真考虑的：AndroidMath

### 3.1 微简现在的公式渲染是「假的」

```kotlin
// PageEditor.kt:2028
is MarkdownBlock.InlineFormula -> Text(
    text = block.text.replace("^", "↑").replace("_", "↓"),
    style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
    fontFamily = FontFamily.Monospace,
    ...
)
```

也就是说：写 `$\frac{a}{b}$`，微简显示成 `frac{a}{b}`（斜体等宽）。
写 `$x^2$` 显示成 `x↑2`。**这不是公式渲染，是文本替换。**

用户如果写数学/物理内容，导出的 Markdown 里是标准 LaTeX，但**在微简里看到的是乱码** —— 这是**当前唯一一处「导出格式 ≠ 显示格式」的硬伤**。

### 3.2 AndroidMath 的实测信息

| 项 | 实测 |
|---|---|
| 仓库 | `gregcockroft/AndroidMath` ★208 |
| 最后推送 | **2025-12-22**（活跃） |
| 许可 | **MIT** |
| 未关 issue | 19 |
| 分发 | **JitPack**（`com.github.gregcockroft:AndroidMath:v1.1.0`）—— 不是 Maven Central |
| 渲染方式 | **Native FreeType + JNI**，**不依赖 WebView** |
| 字体 | Latin Modern Math / Tex Gyre Termes / XITS Math（分别 GUST / GUST / OFL 许可，**可商用**） |
| 上游 | iosMath 的 Kotlin 移植 |

对比另一个选择 **MathView**（WebView + MathJax/KaTeX）：需要 WebView → 违背「零 WebView」的轻量目标，且 MathJax 冷启动慢、内存占用大。
**AndroidMath 明显更适合微简。**

### 3.3 引入它要解决的三件事（这决定了工作量）

| # | 事项 | 说明 |
|---|---|---|
| 1 | **JitPack 仓库** | 微简现在**只配了 aliyun 镜像 + google/mavenCentral**。加 JitPack 意味着构建要能访问 `jitpack.io` —— **本机实测 GitHub raw 不通**，JitPack 的构建产物能不能拉下来**未验证**。这是最大风险点。 |
| 2 | **View 组件 → Compose 桥接** | `MTMathView` 是 `View`。要用 `AndroidView { MTMathView(context).apply { latex = ... } }` 包一层，且要在 `AndroidView` 里**异步**算好尺寸（公式渲染是同步的，主线程算会卡）。 |
| 3 | **编辑态偏移映射** | 渲染后的公式高度 ≠ 源码行高 → **会破坏「编辑态 ↔ 渲染 1:1」**这个微简渲染器的核心假设（大纲跳转、块引用定位都依赖它）。**这是最大的技术风险。** |

### 3.4 建议的做法（若要做）

**不要动编辑态**。只在**预览态**（`isEditMode == false`）用 AndroidMath 渲染公式：

```
编辑态：公式行显示为等宽斜体的 LaTeX 源码（可编辑，偏移 1:1 不变）
预览态：公式行用 AndroidMath 渲染成真正的排版
```

这样：
- 编辑器核心机制**零风险**（偏移映射不受影响）
- 用户在「预览」里看到真公式（这是用户最常展示给别人看的地方）
- 导出仍是标准 LaTeX

**工作量**：约 **150–200 行**（AndroidView 包装 + 尺寸计算 + 缓存 + 降级兜底）+ 至少 **6 条单测**（LaTeX 解析边界、空公式、超长公式、中文混排、编辑/预览一致性、降级到纯文本）。

**收益**：补上唯一一处「导出 ≠ 显示」的硬伤；面向「笔记 + 生活记录」定位，公式是**少数派场景**（学习笔记、理工科用户），但对这类用户是**从「不能用」到「能用」**的质变。

### 3.5 风险清单

| 风险 | 等级 | 缓解 |
|---|---|---|
| JitPack 在本机拉不到 | **高** | 先单独试一次依赖解析；拉不到就**放弃**（不做本地 aar 集成，那会带来维护负担） |
| 破坏编辑态偏移映射 | **高** | **只在预览态启用** |
| APK 体积 +（含 so 与字体） | 中 | 用 `abiFilters` 只留 arm64-v8a；字体子集化（若可控） |
| JitPack 构建不稳定 | 中 | 锁定版本 `v1.1.0`，不用 `master-SNAPSHOT` |
| R8 混淆（FreeType JNI） | 中 | 加 keep 规则，实测 release 包 |

---

## 4. 如果你决定要加，怎么加（执行清单预览）

> 现在**不执行**，仅备查。

### 4.1 AndroidMath

1. `settings.gradle.kts` 加 `maven { url = uri("https://jitpack.io") }`（**先单独验证能否拉通**）
2. `app/build.gradle.kts` 加 `implementation("com.github.gregcockroft:AndroidMath:v1.1.0")`
3. `proguard-rules.pro` 加 FreeType / MTMathView 的 keep 规则
4. 新建 `presentation/notebook/MathFormulaView.kt`：`AndroidView` 包装 + 尺寸测量 + 缓存
5. `PageEditor.kt` 的 `MarkdownBlock.InlineFormula` 分支：**只在预览态**走新组件，编辑态保持原样
6. 降级兜底：渲染失败 → 回落现在的等宽斜体
7. 单测：LaTeX 边界 / 降级路径 / 编辑预览一致性
8. 实机：长公式、含中文公式、超长表达式的排版与滚动

### 4.2 Lottie（如果将来要做引导动画）

1. 只引 `com.airbnb.android:lottie-compose`（**不引全量 `lottie`**）
2. 素材从 LottieFiles 取，**逐个核对授权**（多数要求署名）
3. 引导页做成**可跳过**（不能强迫用户看动画）
4. 体积回归：加之前后各出一次包，比对

---

## 5. 明确不做的事（写进方案文档，避免以后反复讨论）

| 不做 | 理由 |
|---|---|
| 不换 Coil → Glide | 倒退（Compose 原生 → View 体系），性能实测更差 |
| 不加 MMKV | 微简偏好低频小量；DataStore 官方、事务安全、已是 Flow 响应式 |
| 不加 Markwon | 2024-04 停更 2.5 年；产物是 `Spanned` 绑 TextView，给不了 Compose 编辑态的偏移映射 |
| 不加 View 系 Material Components | 与 Compose Material3 主题冲突；真需要就单独引单个组件 |
| 不加 multidex | minSdk 26 原生支持，加了是死重量 |
| 不加 webkit | 全项目零 WebView |
| 不加 appcompat / coordinatorlayout / constraintlayout / viewpager2 | Compose 里已有对应物（`ComponentActivity` / `Scaffold` / Box-Row-Column / 无横滑页面） |
| 不加 lifecycle-process | 与既有 `ActivityLifecycleMonitor` + WorkManager 功能重复 |
| lifecycle-runtime-ktx | **已经有了**（`build.gradle.kts:116`） |

---

## 6. 我的建议（等你拍板）

**推荐方案：只加 AndroidMath，其余全部不加。**

理由：
1. 它修的是**一处真实硬伤**（公式显示是假的），且是**唯一一处「导出 ≠ 显示」的偏差**。
2. 它补的是**能力**，不是**替代** —— 不会跟微简已有的任何机制打架（前提是只在预览态启用）。
3. 其余 16 个加进去要么是倒退、要么是重复、要么是死重量 —— 每一个都在给「永久免费 + 极简 + 本地优先」减分。

**如果连 AndroidMath 的 JitPack 依赖风险也不想担**，那就**一个都不加**，这同样是完整且自洽的选择：
微简现在的自研栈（Coil + DataStore + 自研 Markdown 渲染 + Compose 内建动画）已经是**匹配这个定位的最优解**。

---

## 7. 附录：本轮评估的实测依据

| 结论 | 依据 |
|---|---|
| 微简是纯 Compose | `app/build.gradle.kts`（无 `viewBinding`/`composeViewBinding`）；源码无 XML 布局 Activity |
| 已有 Coil | `build.gradle.kts:141` `io.coil-kt:coil-compose:2.5.0`；`MemoApplication` 自定义 `ImageLoaderFactory` |
| 已有 lifecycle-runtime-ktx | `build.gradle.kts:116` |
| 零 WebView / ViewPager / ConstraintLayout / Flexbox / AppCompat | 全项目 grep 无命中 |
| 自研 Markdown 覆盖 11 种块 | `PageEditor.kt:2404-2417` `MarkdownBlock` sealed class |
| 表格已自研 | `util/TableLayout.kt`（53 行）+ `PageEditor.kt:2115` 预览态按内容估列宽 |
| 公式是假渲染 | `PageEditor.kt:2028-2033`（`^`→`↑`、`_`→`↓` + 等宽斜体） |
| 偏好 33 个键、全低频 | `UserPreferences.kt`（366 行，33 个 `PreferencesKey`） |
| 主存储是 Room 7 张表 | `AppDatabase.kt` 7 个 `Entity::class` |
| Markwon 停更 | GitHub API：`noties/Markwon` pushed=2024-04-17，issues=102 |
| Glide 活跃但服务 View 时代 | GitHub API：`bumptech/glide` pushed=2026-11-07 |
| Lottie 活跃 | GitHub API：`airbnb/lottie-android` pushed=2026-02-15，Apache-2.0 |
| MMKV 活跃但非官方 | GitHub API：`Tencent/MMKV` pushed=2026-11-04 |
| AndroidMath 活跃 + MIT + 无 WebView | GitHub API：`gregcockroft/AndroidMath` pushed=2025-12-22，MIT；README 明确「No dependency on WebView」 |
| flexbox 停更 | GitHub API：`google/flexbox-layout` pushed=2024-04-22 |
| MMKV/DataStore 性能差 | 社区多方基准一致：写入 ~0.1ms vs ~3–5ms，读取 ~0.05ms vs ~2ms |
| Coil 优于 Glide | 2025 对比实测：平均加载 185ms vs 210ms，缓存加载 25ms vs 30ms，内存 68MB 更低 |
| 公式在微简是少数派场景 | README 定位「笔记 + 生活记录二合一」 |
