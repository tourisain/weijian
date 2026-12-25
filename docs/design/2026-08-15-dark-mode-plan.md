# 暗色模式显示优化方案（2026-08-15）

> 范围：应用内暗色显示（含系统栏、冷启动开屏、桌面小部件、Material 组件一致性与暗色层次）。
> 原则：跟随应用内「深色/浅色/跟随系统」设置，四组合（应用×系统）均无不可见/刺眼/闪白。

---

## 一、现状（已代码级核实）

- 页内配色：`WeijianTheme` 全部令牌已有亮/暗双分支（[WeijianTheme.kt](file:///d:/bianchen/xiangmu/first/app/src/main/java/com/tourisain/weijian/presentation/notebook/WeijianTheme.kt)），`MainActivity` 通过 `SideEffect { WeijianTheme.isDark = darkTheme }` 驱动；页面/编辑器/预览/纸纹均用令牌，无硬编码白底。
- 已核验**非问题**：未传 tint 的 `MagazineIcons` 默认 `tint = LocalContentColor.current`，暗色下自动变亮，可见；分享图/PDF 按设计保持亮色内容输出（内容产物，非 UI）。
- **确认真实缺陷**集中在三处系统层 + 两处一致性：

| # | 级别 | 问题 | 根因 |
|---|------|------|------|
| D1 | P0 | 状态栏/导航栏图标明暗不随应用主题 | `MainActivity.enableEdgeToEdge()` 默认 `SystemBarStyle.auto()` **跟随系统**夜间模式；应用内暗色+系统亮色（或反之）时，图标与页面底色同色 → 不可见 |
| D2 | P0 | 冷启动/系统开屏固定暖白 | 无 `values-night`，`themes.xml`/`values-v31` 恒为 Light 主题 + `#F4EFE6/#F7F5EF` 背景与开屏色（[themes.xml](file:///d:/bianchen/xiangmu/first/app/src/main/res/values/themes.xml)）→ 暗色模式冷启动闪白、状态栏区域突兀 |
| D3 | P0 | 桌面小部件固定亮色 | `widget_note.xml` 与 `widget_background_shape` 写死暖白底/藏青字（[widget_note.xml](file:///d:/bianchen/xiangmu/first/app/src/main/res/layout/widget_note.xml)），暗色桌面下刺眼 |
| D4 | P1 | Material3 组件底色与纸面不一致 | `MemoAppTheme` 的 `DarkColorScheme` 用系统灰蓝系（#1C1C1E/#2C2C2E，[MemoAppTheme.kt](file:///d:/bianchen/xiangmu/first/app/src/main/java/com/tourisain/weijian/presentation/theme/MemoAppTheme.kt)）；开启动态取色时组件色随壁纸，与暖纸暗色（#211E19 系）错位 |
| D5 | P1 | 暗色下阴影分层失效 | 浮动工具栏/卡片靠 `shadow()` 分层，暗色下阴影不可见 → 层次感弱 |

---

## 二、措施（分阶段）

### 阶段一 P0（必做）

**M1 —— 系统栏图标随应用主题**
- 在 [MainActivity.kt](file:///d:/bianchen/xiangmu/first/app/src/main/java/com/tourisain/weijian/MainActivity.kt) 现有 `SideEffect`（设置 `WeijianTheme.isDark` 处）追加：
  `WindowCompat.getInsetsController(window, decorView)` 设 `isAppearanceLightStatusBars = !darkTheme`、`isAppearanceLightNavigationBars = !darkTheme`。
- 效果：应用内深/浅/跟随系统，状态栏与导航栏图标明暗即时与页面一致；四组合全覆盖。

**M2 —— 夜间主题资源**
- 新增 `values-night/themes.xml` + `values-night-v31/themes.xml`：深色父主题（`android:Theme.Material.NoActionBar`）、`windowLightStatusBar=false`、`windowBackground`/`statusBarColor`/`navigationBarColor`/`windowSplashScreenBackground` 用暗纸色（#211E19/#1C1C1E）。
- 效果：暗色系统下冷启动与系统开屏为暗纸底，不再闪白；状态栏区域与页面同色。
- 说明：Android 12+ 系统开屏由**系统**夜间模式决定（应用内"深色+系统浅色"组合仍会短暂亮底，属平台限制；应用内 SplashScreen 已用 WeijianTheme.Background 无缝衔接）。

**M3 —— 小部件夜间资源**
- 新增 `layout-night/widget_note.xml`（暗纸底 #211E19、品牌行/标题 #C7CFDB、副文案 #8B867D、分隔线暖赭 30%）+ `drawable-night/widget_background_shape.xml` +（如需要）`drawable-night/ic_widget_note.xml` 亮色描边版本。
- 说明：小部件配色随**系统**夜间模式自动切换（资源限定符机制），无需改 Provider 代码。

### 阶段二 P1（必做）

**M4 —— Material 组件配色对齐暖纸暗色**
- `MemoAppTheme` 的 `DarkColorScheme` 改为暖纸暗色值：background #211E19、surface #2B271F、surfaceVariant #302C26、onBackground/onSurface #E7E0D2、onSurfaceVariant #9AA6B4。
- 动态取色策略：经典主题下建议关闭动态取色（或仅亮色保留），使菜单/弹窗/开关等 Material 组件与纸面一致；避免壁纸色与暖纸冲突。

**M5 —— 暗色分层补描边**
- 浮动工具栏（EditorBottomToolbar）与主要卡片：暗色下 `shadow()` 之外叠加 1dp 细描边（白色 6~8% 或暖赭 12~15%），恢复层次感；亮色不变。

### 阶段三 P2（按需打磨）

- M6 暗色卡片对比度微调（Card* 色阶拉开一档）、纸纹暗色效果核验、`DropdownMenu` 容器色统一 WeijianTheme.Surface、会员/备份等页暗色复核。

---

## 三、验证策略

1. 真机四组合矩阵：应用(深/浅/跟随) × 系统(深/浅)，逐项检查：
   1. 状态栏/导航栏图标可见性与页面同色（重点 D1）。
   2. 冷启动无闪白、系统开屏底色为暗纸（D2）。
   3. 首页/书架/编辑器/预览/搜索/设置/弹窗/菜单文字与图标对比度（D4）。
   4. 桌面小部件在暗色桌面为暗色样式（D3）。
   5. 浮动工具栏/卡片在暗色下有清晰层次（D5）。
   6. 手写页、语音弹窗、模板弹窗、会员页、备份页、隐私密码页暗色显示。
   7. WYSIWYG 编辑器暗色渲染（含代码块高亮、勾选、分割线、纸纹）。
   8. 深浅色即时切换无闪烁、无残留亮色。
   9. 分享图/PDF 仍为亮色内容（按设计）。
   10. Android 12+ 开屏图标在暗色下可见（前景色适配）。
2. 单测：无新增（纯资源/UI 层，靠真机回归）。

---

## 四、实施顺序

1. 阶段一：M1（MainActivity 系统栏）→ M2（夜间主题资源）→ M3（小部件夜间资源）。
2. 阶段二：M4（Material 暗色对齐）→ M5（暗色描边分层）。
3. 阶段三：M6 按需。
4. 每阶段构建 Release + 真机验证，更新 `.superpowers/sdd/progress.md`，不做 git 操作。

## 五、不做/边界

- 分享图/PDF 保持亮色（内容产物设计如此）。
- 应用内"深色 + 系统浅色"组合下 Android 12 系统开屏仍受平台限制（仅此一瞬）。
- 手写/语音/图片编辑器不涉及暗色硬伤，仅纳入复核清单。
