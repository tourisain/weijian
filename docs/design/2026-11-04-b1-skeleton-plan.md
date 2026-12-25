# B1 骨架批次 实施计划（Workbench Skeleton）

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 拆掉「杂志馆」骨架，把首页换成高密度的笔记工作台列表，底部导航改为「笔记 · ➕ · 搜索」，全程不碰数据库。

**Architecture:** 保持现有单路由宿主（`NotebookView` 内部用 `currentTab` 切页）不动，只改壳层：删除 `TodayFlowScreen` / `MagazineArt` 两个杂志文件，把「今天」的分组能力归还给已有的 `AllNotesList`；`AppBottomBar` 从 3 个等宽 Tab 改成「笔记 | FAB | 搜索」；列表页新增快速记录输入框并重做笔记行。

**Tech Stack:** Kotlin / Jetpack Compose (BOM 2024.06.00) / Material3 / Hilt / Room v93（本批次不动）/ JUnit4

**依据方案：** `first/docs/design/2026-11-04-workbench-redesign-plan.md` §7 P0、§8 B1

---

## Global Constraints

以下约束适用于本计划每一个任务，**逐字执行**：

1. **永不做 git commit。** 每个任务的最后一步是「构建验证 + 刷新 zip 快照」，不是 `git commit`。工作区即唯一真相，禁止 `git checkout` / `git reset --hard` / `git clean`。
2. **不为几行代码新增依赖。** 本批次只允许用已存在的库：Compose BOM、Material3、Hilt、Room、Coil、kotlinx-coroutines。新增任何 `implementation(...)` 都要先问。
3. **含中文的文件改动一律用 Node.js 写**（PowerShell 5.1 把无 BOM 文件按 ANSI 解析，会毁掉中文字面量）。`strings.xml` 改动用 Node 脚本批量插入。
4. **Android 资源里的法文撇号必须转义成 `\'`**（`l\'export`），否则 aapt2 报 `Invalid unicode escape sequence`。
5. **本批次不碰 Room**：不改 `AppDatabase.kt`、不加 `@Entity`、不动 schema。`app/schemas/` 无需新增 JSON。
6. **避开带 JOIN 的 `@Query`**：Room 遇到复杂 JOIN 会静默中断整个 KAPT 轮（表现为「类型无法解析」但没有 `e:` 错误）。
7. **保留既有错误处理与校验**。被移动或合并的代码（如 `AllNotesScreen` 的各分段列表）必须保留原有的空状态文案与 `runCatching` 兜底。
8. **可访问性不能砍**：所有图标按钮必须有 `contentDescription`，对比度沿用 `WeijianTheme` 令牌。
9. **构建必须用临时 aliyun 镜像 init 脚本**（本机直连 maven central 会读超时），脚本用完即删（附录 A）。
10. **当前基线**：单测 71 例 / 0 失败。本批次结束后不得减少，只增不减。
11. **不破坏的两个入口**（删除 Today 页最容易被误删的功能，必须有替代）：
    - **设置入口**：原 `TodayFlowScreen` 顶栏有设置图标，删除该页后必须在列表页顶栏补一个设置按钮。
    - **笔记删除**：原 `TodayFlowScreen` 的笔记行带删除回调，删除该页后必须在新的列表行上用**长按删除**补回（编辑器 ⋯ 菜单里的 Delete 仍保留）。

### 已核实的既有事实（直接用，不要再猜）

| 事实 | 值 | 出处 |
|------|-----|------|
| `AppleAlertDialog` 签名 | `onDismissRequest: () -> Unit` / `title: @Composable (() -> Unit)?` / `text: @Composable (() -> Unit)?` / `confirmButton: @Composable () -> Unit` / `dismissButton: @Composable (() -> Unit)?` | `presentation/common/AppleDialog.kt:14-22` |
| `NotebookViewModel.createNoteNow` | `suspend fun createNoteNow(title: String = "", content: String = "", type: String = "text"): String?` | `NotebookViewModel.kt:449` |
| `NotebookViewModel.deleteNote` | `fun deleteNote(pageId: String)` | `NotebookViewModel.kt` |
| `NotebookViewModel.refreshFavoritePages` | `fun refreshFavoritePages()` | `NotebookViewModel.kt` |
| 已存在且三语齐全的字符串 | `app_name` `settings` `delete` `cancel` `untitled_note` `delete_note` `delete_note_message` `tab_notes` `tab_search` `notes_segment_*` | `values*/strings.xml` |
| `Lucide` 已有图标 | `ArrowLeft` `Book` `FilePlus` `Search` `Settings` `Plus` `Check` `ChevronUp/Down/Left/Right` `Circle` | `presentation/icons/IconMapper.kt` |
| `Lucide` **没有**的图标 | `ArrowUp` `Close` `Settings` 有 —— 别臆造 `Lucide.ArrowUp` / `Lucide.Close` | 同上 |
| `MagazineIcons` 删不掉 | 删掉 `TodayFlowScreen` 后仍有 19 处引用（NotebookView 1 / PageEditor 10 / SearchScreen 3 / TemplatePickerDialog 5）→ **必须改名，不是删除** | 全局 grep |

---

## 文件结构（本批次最终形态）

```
presentation/icons/
└── AppBrushIcons.kt        改自 MagazineIcons.kt（改名，object 同步改名）

presentation/notebook/
├── AppTabs.kt            改：AppTab 删 Today；AppBottomBar 改「笔记 | FAB | 搜索」
├── NotebookView.kt       改：宿主，删 Today 分支、加设置按钮、加快速记录回调
├── AllNotesScreen.kt     改：顶栏 + 快速记录框 + 笔记行重做（长按删除 / 色条）
├── TodayFlowScreen.kt    删：杂志首页
└── MagazineArt.kt        删：水彩插画与英文标题

util/
└── QuickCapture.kt       新建：快速记录的纯逻辑（可测）

test/
├── util/StringsParityTest.kt                  新建：三语 key 一致性守卫
├── util/QuickCaptureTest.kt                   新建：快速记录解析
└── presentation/notebook/MagazineResidueTest.kt  新建：杂志残留守卫
```

---

### Task 1: 三语字符串一致性守卫测试

**Files:**
- Create: `app/src/test/java/com/tourisain/weijian/util/StringsParityTest.kt`

**Interfaces:**
- Consumes: 无
- Produces: 后续任务新增字符串时的即时反馈。测试名固定 `StringsParityTest`；后续任务只依赖「三语 key 集合必须一致」这一约束，不依赖任何函数。

- [ ] **Step 1: 写测试**

创建 `app/src/test/java/com/tourisain/weijian/util/StringsParityTest.kt`：

```kotlin
package com.tourisain.weijian.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * 三语字符串一致性守卫。
 *
 * values / values-en / values-fr 三个 strings.xml 必须包含完全相同的 key 集合，
 * 否则某个语言下会显示另一种语言的文案（用户可见的中英混排）。
 *
 * 模块目录定位：从工作目录向上找 src/main/res 或 app/src/main/res，
 * 兼容 Gradle 把 workingDir 设为模块目录或仓库根两种情况。
 */
class StringsParityTest {

    private fun locateResDir(): File {
        var dir: File? = File(".").absoluteFile
        while (dir != null) {
            for (candidate in listOf("src/main/res", "app/src/main/res")) {
                val res = File(dir, candidate)
                if (File(res, "values/strings.xml").exists()) return res
            }
            dir = dir.parentFile
        }
        throw AssertionError("找不到 res/values/strings.xml（从 ${File(".").absolutePath} 向上未命中）")
    }

    private fun keysOf(resDir: File, variant: String): Set<String> {
        val file = File(resDir, "$variant/strings.xml")
        assertTrue("找不到 ${file.absolutePath}", file.exists())
        return Regex("""<string name="([^"]+)"""")
            .findAll(file.readText())
            .map { it.groupValues[1] }
            .toSet()
    }

    @Test
    fun `三语字符串 key 集合完全一致`() {
        val resDir = locateResDir()
        val zh = keysOf(resDir, "values")
        val en = keysOf(resDir, "values-en")
        val fr = keysOf(resDir, "values-fr")

        assertEquals("values-en 缺少这些 key：${en - zh}", zh, en)
        assertEquals("values-fr 缺少这些 key：${fr - zh}", zh, fr)
    }

    @Test
    fun `默认语言字符串数量不少于 250`() {
        val zh = keysOf(locateResDir(), "values")
        assertTrue("默认语言只有 ${zh.size} 个 key，疑似被误删", zh.size >= 250)
    }
}
```

- [ ] **Step 2: 跑测试，确认它现在是绿的**

```powershell
cd D:\bianchen\xiangmu\first
.\gradlew.bat -I D:\bianchen\xiangmu\_tmp_mirror.init.gradle --no-daemon --max-workers=2 `
  "-Dorg.gradle.internal.http.socketTimeout=180000" testDebugUnitTest --tests "com.tourisain.weijian.util.StringsParityTest"
```

Expected: `BUILD SUCCESSFUL`，2 个测试全过（当前三语同步，守卫应立即为绿）。

若报「找不到 res/values/strings.xml」：改 `locateResDir()` 的候选列表，**不要**硬编码绝对路径（换机器就失效）。

- [ ] **Step 3: 验证守卫真的会红（防止测试是空壳）**

临时在 `values-en/strings.xml` 的 `</resources>` 前插入：

```xml
    <string name="tmp_parity_probe">probe</string>
```

再跑 Step 2 同一条命令。

Expected: `三语字符串 key 集合完全一致` **FAILED**，报错里出现缺失 key 提示。

然后**删掉 probe 行**，重跑确认恢复绿。

- [ ] **Step 4: 刷新快照**（附录 B）

---

### Task 2: 底栏改「笔记 · ➕ · 搜索」，删除 Today Tab

**Files:**
- Modify: `app/src/main/java/com/tourisain/weijian/presentation/notebook/AppTabs.kt`
- Modify: `app/src/main/java/com/tourisain/weijian/presentation/notebook/NotebookView.kt`（Tab 状态 / initialTab / when 分支 / 底栏调用 / onOpenNotebook）
- Modify: `app/src/main/res/values*/strings.xml`（新增 `action_new_note`）

**Interfaces:**
- Consumes: `NotebookViewModel.createNoteNow(title, content, type): String?`（suspend）
- Produces:
  - `enum class AppTab { Notes, Search }`（`Today` 删除）
  - `fun AppBottomBar(currentTab: AppTab, onTabChange: (AppTab) -> Unit, onCreateNote: () -> Unit)` — **新增第三个参数**，Task 4 复用
  - `R.string.action_new_note`（三语）

- [ ] **Step 1: 改 AppTabs.kt**

把文件里的枚举与底栏函数整体替换为：

```kotlin
/**
 * 一级导航（底部导航栏）。
 *
 * 2026-11-04 工作台重构：删除「今天」Tab —— 它的内容是杂志内页（150dp 水彩头图 +
 * 英文衬线诗题），与「工具」定位冲突；「今天」的时间分组能力本来就存在于
 * AllNotesList 的「今天 / 昨天 / 更早」分组里，无需单开一页。
 *
 * 底栏改为「笔记 | ➕ | 搜索」三格，中间是新建笔记的 FAB。
 */
enum class AppTab(val icon: ImageVector, @StringRes val labelRes: Int) {
    /** 笔记：全部 / 笔记本 / 标签 / 收藏 / 私密 */
    Notes(Lucide.Book, R.string.tab_notes),

    /** 搜索：查找入口 */
    Search(Lucide.Search, R.string.tab_search)
}

/** 「笔记」Tab 内的分段 */
enum class NotesSegment(@StringRes val labelRes: Int) {
    All(R.string.notes_segment_all),
    Notebooks(R.string.notes_segment_notebooks),
    Tags(R.string.notes_segment_tags),
    Favorites(R.string.notes_segment_favorites),
    Private(R.string.notes_segment_private)
}

/**
 * 底部导航栏：笔记 | ➕ | 搜索。
 *
 * 中间的 FAB 直接新建一条空白笔记并打开编辑器（一步到位，不弹模板选择）。
 */
@Composable
fun AppBottomBar(
    currentTab: AppTab,
    onTabChange: (AppTab) -> Unit,
    onCreateNote: () -> Unit
) {
    NavigationBar(
        containerColor = WeijianTheme.Surface,
        contentColor = WeijianTheme.AccentBlack,
        tonalElevation = 0.dp
    ) {
        NavigationBarItem(
            selected = currentTab == AppTab.Notes,
            onClick = { onTabChange(AppTab.Notes) },
            icon = {
                Icon(
                    imageVector = AppTab.Notes.icon,
                    contentDescription = null,
                    modifier = Modifier.size(22.dp)
                )
            },
            label = { Text(stringResource(AppTab.Notes.labelRes), style = AppType.Caption) }
        )
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.Center
        ) {
            FloatingActionButton(
                onClick = onCreateNote,
                containerColor = WeijianTheme.AccentBlack,
                contentColor = androidx.compose.ui.graphics.Color.White,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.size(46.dp)
            ) {
                Icon(
                    imageVector = Lucide.FilePlus,
                    contentDescription = stringResource(R.string.action_new_note),
                    modifier = Modifier.size(22.dp)
                )
            }
        }
        NavigationBarItem(
            selected = currentTab == AppTab.Search,
            onClick = { onTabChange(AppTab.Search) },
            icon = {
                Icon(
                    imageVector = AppTab.Search.icon,
                    contentDescription = null,
                    modifier = Modifier.size(22.dp)
                )
            },
            label = { Text(stringResource(AppTab.Search.labelRes), style = AppType.Caption) }
        )
    }
}
```

`AppTabs.kt` 顶部补 imports：

```kotlin
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FloatingActionButton
import androidx.compose.ui.Alignment
```

`Lucide.FilePlus` 已存在（`IconMapper.kt` → `Icons.Outlined.NoteAdd`），无需新增。

- [ ] **Step 2: 加三语字符串**

用附录 C 的 Node 脚本追加（**不要**用 PowerShell 写含中文的文件）：

| key | zh | en | fr |
|-----|----|----|----|
| `action_new_note` | 新建笔记 | New note | Nouvelle note |

- [ ] **Step 3: 改 NotebookView 的 Tab 状态与 initialTab**

编辑 `NotebookView.kt:126-137`：

```kotlin
    // 一级 Tab（底部导航栏）。2026-11-04：删掉「今天」，默认落在「笔记」。
    var currentTab by remember { mutableStateOf(AppTab.Notes) }
    var notesSegment by remember { mutableStateOf(NotesSegment.All) }

    // 外部入口指定的初始 Tab
    LaunchedEffect(Unit) {
        when (initialTab) {
            "notebooks" -> {
                currentTab = AppTab.Notes
                notesSegment = NotesSegment.Notebooks
            }
            // 旧入口「today_flow」：今天的内容已并入「笔记」Tab 的时间分组，不再单独开页
            else -> Unit
        }
    }
```

- [ ] **Step 4: 删掉 when 分支里的 Today 分支**

`NotebookView.kt:339` 起的 `when (currentTab)`：**整块删除** `AppTab.Today -> TodayFlowScreen(...) { ... }` 分支（从 `AppTab.Today ->` 到该分支闭合的 `}`）。

删完后 `when` 只剩 `AppTab.Notes ->` 与 `AppTab.Search ->` 两支。**保留 `else -> Unit` 分支**，避免以后加枚举值时编译不过。

- [ ] **Step 5: 修掉因删分支而失效的引用**

`AppTab.Notes ->` 分支里的 `onOpenNotebook` 原本是：

```kotlin
                        onOpenNotebook = { nb ->
                            viewModel.selectNotebook(nb.id)
                            currentTab = AppTab.Today
                        },
```

改为（不再跳 Tab，笔记本筛选由 Task 4 的列表实现承担）：

```kotlin
                        onOpenNotebook = { nb ->
                            viewModel.selectNotebook(nb.id)
                        },
```

`recentNotes` 仍被别处使用（语音待定笔记、打开笔记的回退），**不要删** VM 里的 `_recentNotes`。

- [ ] **Step 6: 改底栏调用**

底栏调用处改为：

```kotlin
                        AppBottomBar(
                            currentTab = currentTab,
                            onTabChange = { currentTab = it },
                            onCreateNote = {
                                scope.launch {
                                    val id = viewModel.createNoteNow(title = "", content = "", type = "text")
                                    if (id != null) isShowingEditor = true
                                }
                            }
                        )
```

- [ ] **Step 7: 构建 + 单测**

```powershell
cd D:\bianchen\xiangmu\first
.\gradlew.bat -I D:\bianchen\xiangmu\_tmp_mirror.init.gradle --no-daemon --max-workers=2 `
  "-Dorg.gradle.internal.http.socketTimeout=180000" assembleDebug testDebugUnitTest
```

Expected: `BUILD SUCCESSFUL`，单测 ≥ 73（71 + Task 1 的 2）0 失败。

最可能的两种编译错误：
- `AppTab.Today` 仍有引用 → 全局搜 `AppTab.Today` 逐个改掉
- `AppBottomBar` 调用缺参数 → 只有 `NotebookView.kt` 一处调用

- [ ] **Step 8: 刷新快照**（附录 B）

---

### Task 3: 删除杂志首页，改名图标集，补设置入口

**Files:**
- Delete: `app/src/main/java/com/tourisain/weijian/presentation/notebook/TodayFlowScreen.kt`
- Delete: `app/src/main/java/com/tourisain/weijian/presentation/notebook/MagazineArt.kt`
- Rename: `app/src/main/java/com/tourisain/weijian/presentation/icons/MagazineIcons.kt` → `AppBrushIcons.kt`（object 同步改名）
- Modify: `presentation/notebook/NotebookView.kt`（`MagazineIcons.ArrowBackBrush` → `AppBrushIcons.ArrowBackBrush`；补 `onOpenSettings`）
- Modify: `presentation/notebook/PageEditor.kt`（10 处 `MagazineIcons.*` → `AppBrushIcons.*`）
- Modify: `presentation/notebook/SearchScreen.kt`（3 处）
- Modify: `presentation/notebook/TemplatePickerDialog.kt`（5 处）
- Modify: `presentation/notebook/AllNotesScreen.kt`（加顶栏 + `onOpenSettings` 参数）
- Create: `app/src/test/java/com/tourisain/weijian/presentation/notebook/MagazineResidueTest.kt`

**Interfaces:**
- Consumes: Task 2 的 `AppTab { Notes, Search }`
- Produces:
  - `object AppBrushIcons`（原 `MagazineIcons`，图标本身不变，只改名）
  - `AllNotesScreen` 新增参数 `onOpenSettings: () -> Unit`，Task 4 复用这个顶栏

- [ ] **Step 1: 写守卫测试**

创建 `app/src/test/java/com/tourisain/weijian/presentation/notebook/MagazineResidueTest.kt`：

```kotlin
package com.tourisain.weijian.presentation.notebook

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * 「杂志馆」残留守卫。
 *
 * 2026-11-04 工作台重构：旧的杂志内页（150dp 水彩头图、英文衬线诗题、
 * 手绘纸片按钮）整体下线；共享图标集也从 MagazineIcons 改名为 AppBrushIcons。
 * presentation 包内不该再出现 Magazine 字样，否则说明还有没删干净的分支。
 */
class MagazineResidueTest {

    private fun locatePresentationDir(): File {
        var dir: File? = File(".").absoluteFile
        while (dir != null) {
            for (candidate in listOf("src/main/java/com/tourisain/weijian/presentation", "app/src/main/java/com/tourisain/weijian/presentation")) {
                val pkg = File(dir, candidate)
                if (pkg.exists()) return pkg
            }
            dir = dir.parentFile
        }
        throw AssertionError("找不到 presentation 包目录")
    }

    @Test
    fun `presentation 包内不再有 Magazine 字样`() {
        val pkgDir = locatePresentationDir()
        val offenders = pkgDir.walkTopDown()
            .filter { it.isFile && it.extension == "kt" }
            .filter { it.readText().contains("Magazine") }
            .map { it.name }
            .sorted()
            .toList()

        assertTrue("仍有杂志残留：$offenders", offenders.isEmpty())
    }

    @Test
    fun `杂志插画与今日流文件已删除`() {
        val pkgDir = locatePresentationDir()
        val notebookDir = File(pkgDir, "notebook")
        assertTrue("MagazineArt.kt 未删除", !File(notebookDir, "MagazineArt.kt").exists())
        assertTrue("TodayFlowScreen.kt 未删除", !File(notebookDir, "TodayFlowScreen.kt").exists())
        assertTrue("MagazineIcons.kt 未改名", !File(pkgDir, "icons/MagazineIcons.kt").exists())
    }
}
```

- [ ] **Step 2: 跑测试确认它失败**

```powershell
cd D:\bianchen\xiangmu\first
.\gradlew.bat -I D:\bianchen\xiangmu\_tmp_mirror.init.gradle --no-daemon --max-workers=2 `
  "-Dorg.gradle.internal.http.socketTimeout=180000" testDebugUnitTest --tests "com.tourisain.weijian.presentation.notebook.MagazineResidueTest"
```

Expected: **FAILED**，报错里列出残留文件。

- [ ] **Step 3: 删两个杂志文件**

```powershell
Remove-Item D:\bianchen\xiangmu\first\app\src\main\java\com\tourisain\weijian\presentation\notebook\TodayFlowScreen.kt -Force
Remove-Item D:\bianchen\xiangmu\first\app\src\main\java\com\tourisain\weijian\presentation\notebook\MagazineArt.kt -Force
```

- [ ] **Step 4: 改图标集名字**

```powershell
Move-Item D:\bianchen\xiangmu\first\app\src\main\java\com\tourisain\weijian\presentation\icons\MagazineIcons.kt `
          D:\bianchen\xiangmu\first\app\src\main\java\com\tourisain\weijian\presentation\icons\AppBrushIcons.kt -Force
```

然后在 `AppBrushIcons.kt` 里把 `object MagazineIcons` 改成 `object AppBrushIcons`，并把文件头注释里的 "Magazine" 字样一并改掉。

再用编辑工具对 4 个文件做**全量替换**（`replace_all = true`）：

| 文件 | 替换 |
|------|------|
| `NotebookView.kt` | `MagazineIcons.` → `AppBrushIcons.` |
| `PageEditor.kt` | `MagazineIcons.` → `AppBrushIcons.` |
| `SearchScreen.kt` | `MagazineIcons.` → `AppBrushIcons.` |
| `TemplatePickerDialog.kt` | `MagazineIcons.` → `AppBrushIcons.` |

同时把这 4 个文件里的 `import com.tourisain.weijian.presentation.icons.MagazineIcons` 改成 `import com.tourisain.weijian.presentation.icons.AppBrushIcons`。

- [ ] **Step 5: 给列表页补设置入口**

删除 Today 页后设置入口会消失。在 `AllNotesScreen.kt` 的函数签名里加参数：

```kotlin
    onCreateNote: () -> Unit,
    onOpenSettings: () -> Unit,          // ← 新增：原「今天」页顶栏承载的设置入口迁移到这里
    onRenameNotebook: (NoteCategoryEntity) -> Unit,
```

在 `NotesSegmentBar(...)` **上方**插入顶栏：

```kotlin
        // 顶栏：品牌名 + 设置入口
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 12.dp, top = 12.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.app_name),
                style = AppType.Display,
                color = WeijianTheme.PrimaryText,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onOpenSettings) {
                Icon(
                    imageVector = Lucide.Settings,
                    contentDescription = stringResource(R.string.settings),
                    tint = WeijianTheme.SecondaryText,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
```

`AllNotesScreen.kt` 补 import：`androidx.compose.material3.Icon`、`androidx.compose.material3.IconButton`、`androidx.compose.ui.Alignment`（已有则跳过）、`com.tourisain.weijian.presentation.icons.Lucide`。

`NotebookView.kt` 的 `AppTab.Notes ->` 分支补参数：

```kotlin
                        onOpenSettings = {
                            navController.navigate(com.tourisain.weijian.presentation.navigation.Screen.Settings.route) { launchSingleTop = true }
                        },
```

> `R.string.app_name`（微简 / Weijian）与 `R.string.settings` 三语已齐全，**不需要新增字符串**。

- [ ] **Step 6: 构建 + 跑全部单测**

```powershell
cd D:\bianchen\xiangmu\first
.\gradlew.bat -I D:\bianchen\xiangmu\_tmp_mirror.init.gradle --no-daemon --max-workers=2 `
  "-Dorg.gradle.internal.http.socketTimeout=180000" assembleDebug testDebugUnitTest
```

Expected: `BUILD SUCCESSFUL`；`MagazineResidueTest` **通过**；单测 ≥ 75（73 + 本任务 2）0 失败。

若 `presentation/` 下还有 Magazine 残留，检查是不是漏了某个引用点（全局搜 `Magazine`）。

- [ ] **Step 7: 刷新快照**（附录 B）

---

### Task 4: 快速记录输入框 + 笔记行重做

**Files:**
- Create: `app/src/main/java/com/tourisain/weijian/util/QuickCapture.kt`
- Create: `app/src/test/java/com/tourisain/weijian/util/QuickCaptureTest.kt`
- Modify: `presentation/icons/IconMapper.kt`（加 `ArrowUp`）
- Modify: `presentation/notebook/AllNotesScreen.kt`（快速记录框 + `NoteRow` 重做）
- Modify: `presentation/notebook/NotebookView.kt`（接 `onQuickCapture` / `onDeleteNote`）

**Interfaces:**
- Consumes: Task 2 的 `AppBottomBar(..., onCreateNote)`；Task 3 的 `AllNotesScreen(..., onOpenSettings)` 与 `AppBrushIcons`
- Produces:
  - `data class QuickCapture(val title: String, val content: String)`
  - `fun parseQuickCapture(input: String): QuickCapture`
  - `Lucide.ArrowUp`（新图标别名）
  - `AllNotesScreen` 新增参数 `onQuickCapture: (String) -> Unit` 与 `onDeleteNote: (NoteEntity) -> Unit`

- [ ] **Step 1: 给 IconMapper 加 ArrowUp**

在 `IconMapper.kt` 的 `LucideToMaterial` 对象里，`val ArrowLeft` 那一行附近插入：

```kotlin
    val ArrowUp: ImageVector = Icons.Outlined.ArrowUpward
```

并在 `Lucide` 对象里对应位置插入：

```kotlin
    val ArrowUp = LucideToMaterial.ArrowUp
```

`Icons.Outlined.ArrowUpward` 来自已引入的 `material-icons-extended`，**不需要新增依赖**。

- [ ] **Step 2: 写失败测试**

创建 `app/src/test/java/com/tourisain/weijian/util/QuickCaptureTest.kt`：

```kotlin
package com.tourisain.weijian.util

import org.junit.Assert.assertEquals
import org.junit.Test

class QuickCaptureTest {

    @Test
    fun `单行输入全部作为标题`() {
        val q = parseQuickCapture("今天下午的会议要点")
        assertEquals("今天下午的会议要点", q.title)
        assertEquals("", q.content)
    }

    @Test
    fun `多行输入第一行是标题其余是正文`() {
        val q = parseQuickCapture("会议记录\n参会：甲乙\n结论：下周上线")
        assertEquals("会议记录", q.title)
        assertEquals("参会：甲乙\n结论：下周上线", q.content)
    }

    @Test
    fun `标题超长截断到 40 字`() {
        val q = parseQuickCapture("一".repeat(60))
        assertEquals(40, q.title.length)
    }

    @Test
    fun `空白输入不产生标题`() {
        assertEquals("", parseQuickCapture("").title)
        assertEquals("", parseQuickCapture("   \n  \n ").title)
    }

    @Test
    fun `首尾空白被裁掉`() {
        val q = parseQuickCapture("   标题   \n  正文  ")
        assertEquals("标题", q.title)
        assertEquals("正文", q.content)
    }
}
```

- [ ] **Step 3: 跑测试确认它失败**

```powershell
cd D:\bianchen\xiangmu\first
.\gradlew.bat -I D:\bianchen\xiangmu\_tmp_mirror.init.gradle --no-daemon --max-workers=2 `
  "-Dorg.gradle.internal.http.socketTimeout=180000" testDebugUnitTest --tests "com.tourisain.weijian.util.QuickCaptureTest"
```

Expected: **FAILED**，编译错误 `Unresolved reference: parseQuickCapture`。

- [ ] **Step 4: 写实现**

创建 `app/src/main/java/com/tourisain/weijian/util/QuickCapture.kt`：

```kotlin
package com.tourisain.weijian.util

/** 快速记录的解析结果：第一行当标题，其余当正文。 */
data class QuickCapture(val title: String, val content: String)

/** 标题最大长度，超出截断。 */
private const val MAX_TITLE = 40

/**
 * 解析快速记录输入框的内容。
 *
 * 第一行作为笔记标题（最多 40 字），其余行作为正文。纯空白输入返回空标题，
 * 调用方据此放弃创建（不产生空笔记）。
 */
fun parseQuickCapture(input: String): QuickCapture {
    val lines = input.replace("\r\n", "\n").replace("\r", "\n").split("\n")
    val title = lines.firstOrNull()?.trim().orEmpty().take(MAX_TITLE)
    val content = lines.drop(1).joinToString("\n").trim()
    return QuickCapture(title = title, content = content)
}
```

- [ ] **Step 5: 跑测试确认它通过**

同 Step 3 的命令。

Expected: `BUILD SUCCESSFUL`，5 个测试全过。

- [ ] **Step 6: 列表页加快记框**

`AllNotesScreen.kt` 函数签名加两个参数：

```kotlin
    onQuickCapture: (String) -> Unit,
    onDeleteNote: (NoteEntity) -> Unit,
```

在顶栏与 `NotesSegmentBar` 之间插入：

```kotlin
        // 快速记录：输入即存，输完立刻出现在列表顶部
        QuickCaptureBar(onSubmit = onQuickCapture)
```

新增组件（放在 `AllNotesScreen.kt` 文件末尾附近）：

```kotlin
/** 快速记录输入框：输入一行文字回车即存。 */
@Composable
private fun QuickCaptureBar(onSubmit: (String) -> Unit) {
    var text by remember { mutableStateOf("") }
    fun submit() {
        val payload = text.trim()
        if (payload.isNotEmpty()) {
            onSubmit(payload)
            text = ""
        }
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            color = WeijianTheme.SurfaceAlt,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.weight(1f)
        ) {
            BasicTextField(
                value = text,
                onValueChange = { text = it },
                textStyle = AppType.Body.copy(color = WeijianTheme.PrimaryText),
                cursorBrush = SolidColor(WeijianTheme.PrimaryText),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                decorationBox = { inner ->
                    Box {
                        if (text.isBlank()) {
                            Text(
                                text = stringResource(R.string.quick_capture_hint),
                                style = AppType.Body,
                                color = WeijianTheme.TertiaryText
                            )
                        }
                        inner()
                    }
                },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { submit() })
            )
        }
        Spacer(Modifier.width(8.dp))
        if (text.isNotBlank()) {
            IconButton(onClick = { submit() }) {
                Icon(
                    imageVector = Lucide.ArrowUp,
                    contentDescription = stringResource(R.string.quick_capture_submit),
                    tint = WeijianTheme.AccentBlack,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
```

补 imports：`BasicTextField`、`KeyboardOptions`、`KeyboardActions`、`ImeAction`、`remember`、`mutableStateOf`、`getValue`/`setValue`、`Box`、`Spacer`、`width`、`SolidColor`。

> `fun submit()` 是局部函数，在 `@Composable` 里定义局部函数是允许的。

- [ ] **Step 7: 笔记行重做**

把 `AllNotesScreen.kt` 里的 `NoteRow` 整个替换为：

```kotlin
/**
 * 单行笔记：左侧 3dp 色条 + 无衬线标题 + 摘要 + 合并后的元信息。
 * 长按删除（替代原「今天」页的删除入口）。
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun NoteRow(
    note: NoteEntity,
    notebooks: List<NoteCategoryEntity>,
    onOpenNote: (NoteEntity) -> Unit,
    onDeleteNote: (NoteEntity) -> Unit
) {
    val notebookName = note.categoryId?.let { id -> notebooks.firstOrNull { it.id == id }?.name } ?: ""
    var confirmDelete by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = { onOpenNote(note) },
                onLongClick = { confirmDelete = true }
            )
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.Top
    ) {
        // 左侧色条：取代旧的类型圆点
        Box(
            modifier = Modifier
                .width(3.dp)
                .height(32.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(parseColor(note.color))
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = note.title.ifBlank { stringResource(R.string.untitled_note) },
                style = AppType.Body.copy(fontWeight = FontWeight.SemiBold),
                color = WeijianTheme.PrimaryText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            val snippet = note.content.trim().replace("\n", " ")
            if (snippet.isNotEmpty()) {
                Text(
                    text = snippet,
                    style = AppType.Caption,
                    color = WeijianTheme.SecondaryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            // 元信息合并成一行
            Text(
                text = listOfNotNull(
                    formatTime(note.updatedAt).takeIf { it.isNotBlank() },
                    notebookName.takeIf { it.isNotBlank() }
                ).joinToString(" · "),
                style = AppType.Caption,
                color = WeijianTheme.TertiaryText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }

    if (confirmDelete) {
        AppleAlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = {
                Text(
                    text = stringResource(R.string.delete_note),
                    style = AppType.Title,
                    color = WeijianTheme.AccentBlack
                )
            },
            text = { Text(stringResource(R.string.delete_note_message)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmDelete = false
                        onDeleteNote(note)
                    }
                ) {
                    Text(stringResource(R.string.delete), color = WeijianTheme.Destructive)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) {
                    Text(stringResource(R.string.cancel), color = WeijianTheme.SecondaryText)
                }
            }
        )
    }
}
```

`R.string.delete_note`（删除笔记）与 `R.string.delete_note_message`（确定要删除这条笔记吗？）三语已齐全，**不需要新增字符串**。

补 imports：`ExperimentalFoundationApi`、`combinedClickable`、`AppleAlertDialog`、`TextButton`、`FontWeight`、`clip`。

同时把 `AllNotesList` 里调用 `NoteRow` 的地方改成传 `onDeleteNote`：

```kotlin
                    NoteRow(
                        note = note,
                        notebooks = notebooks,
                        onOpenNote = onOpenNote,
                        onDeleteNote = onDeleteNote
                    )
```

> `parseColor` 现在兜底到 `WeijianTheme.Ochre`（Task 5 会改成本批次的收口任务统一处理）。本任务先保持，Task 5 统一替换。

- [ ] **Step 8: NotebookView 接上新回调**

`AppTab.Notes ->` 分支里补两个参数：

```kotlin
                        onQuickCapture = { payload ->
                            scope.launch {
                                val q = parseQuickCapture(payload)
                                if (q.title.isNotEmpty()) {
                                    val id = viewModel.createNoteNow(title = q.title, content = q.content, type = "text")
                                    if (id != null) isShowingEditor = true
                                }
                            }
                        },
                        onDeleteNote = { page ->
                            viewModel.deleteNote(page.id)
                            if (showFavorites) viewModel.refreshFavoritePages()
                        },
```

补 import：`com.tourisain.weijian.util.parseQuickCapture`。

- [ ] **Step 9: 补三语字符串**

用附录 C 的 Node 脚本追加：

| key | zh | en | fr |
|-----|----|----|----|
| `quick_capture_hint` | 记点什么… | Capture a thought… | Notez une idée… |
| `quick_capture_submit` | 保存 | Save | Enregistrer |

- [ ] **Step 10: 构建 + 单测**

```powershell
cd D:\bianchen\xiangmu\first
.\gradlew.bat -I D:\bianchen\xiangmu\_tmp_mirror.init.gradle --no-daemon --max-workers=2 `
  "-Dorg.gradle.internal.http.socketTimeout=180000" assembleDebug testDebugUnitTest
```

Expected: `BUILD SUCCESSFUL`，单测 ≥ 80（75 + QuickCaptureTest 5）0 失败。

- [ ] **Step 11: 刷新快照**（附录 B）

---

### Task 5: 旧色令牌清理

**Files:**
- Modify: `presentation/notebook/WeijianTheme.kt`（删 4 个定义）
- Modify: `presentation/notebook/SearchScreen.kt`（7 处）
- Modify: `presentation/notebook/AllNotesScreen.kt`（2 处）
- Modify: `presentation/notebook/PageEditor.kt`（1 处）
- Modify: `presentation/privacy/PrivateNotesScreen.kt`（1 处）
- Modify: `presentation/privacy/PrivacyPasswordScreen.kt`（1 处）

**Interfaces:**
- Consumes: Task 1–4 的最终代码
- Produces: `WeijianTheme` 只剩 `Background` / `Surface` / `SurfaceAlt` / `Outline` / `PrimaryText` / `SecondaryText` / `TertiaryText` / `AccentBlack` / `AccentSoft` / `Highlight` 十个语义令牌（`BrandBlue` `TrackSurface` `Separator` `White` `TopBarCream` 是兼容旧名，保留）

**替换规则（逐条照做，不要自由发挥）：**

| 旧令牌 | 新令牌 |
|--------|--------|
| `WeijianTheme.Ochre`（边框 / 装饰线 / 分隔线） | `WeijianTheme.Outline` |
| `WeijianTheme.Ochre.copy(alpha = 0.22f)`（分隔线） | `WeijianTheme.Outline` |
| `WeijianTheme.Ochre.copy(alpha = 0.12f)`（标签底色） | `WeijianTheme.AccentSoft` |
| `WeijianTheme.Mustard`（语音类型点） | `WeijianTheme.AccentBlack` |
| `WeijianTheme.CardSage`（类型标识） | `WeijianTheme.AccentBlack.copy(alpha = 0.55f)` |
| `WeijianTheme.CardWarmGray` | `WeijianTheme.SurfaceAlt` |

- [ ] **Step 1: 找出全部引用**

```powershell
Select-String -Path D:\bianchen\xiangmu\first\app\src\main\java\com\tourisain\weijian\**\*.kt `
  -Pattern "WeijianTheme\.(Ochre|Mustard|CardSage|CardWarmGray)"
```

Expected: 17 处（`WeijianTheme.kt` 内 4 处定义除外）。

- [ ] **Step 2: 逐文件替换**

按上表逐处改。示例：

```kotlin
// 改前
HorizontalDivider(color = WeijianTheme.Ochre.copy(alpha = 0.22f), thickness = 0.5.dp)
// 改后
HorizontalDivider(color = WeijianTheme.Outline, thickness = 0.5.dp)
```

```kotlin
// 改前
Surface(color = WeijianTheme.Ochre.copy(alpha = 0.12f), shape = RoundedCornerShape(999.dp))
// 改后
Surface(color = WeijianTheme.AccentSoft, shape = RoundedCornerShape(999.dp))
```

```kotlin
// 改前
note.type == "voice" -> WeijianTheme.Mustard
// 改后
note.type == "voice" -> WeijianTheme.AccentBlack
```

`AllNotesScreen.kt` 里 `parseColor` 的兜底：

```kotlin
// 改前
}.getOrDefault(WeijianTheme.Ochre)
// 改后
}.getOrDefault(WeijianTheme.AccentBlack)
```

- [ ] **Step 3: 删掉 WeijianTheme 里的 4 个定义**

在 `WeijianTheme.kt` 删除这 4 处（含其上方注释行）：

```kotlin
    /** 语义色：鼠尾草（笔记类型标识） */
    val CardSage get() = if (isDark) Color(0xFF3A4438) else Color(0xFF5C6B57)
```
```kotlin
    /** 书架纸页交替的第二档（旧的无语义卡片色收敛成浅一档灰白） */
    val CardWarmGray get() = SurfaceAlt
```
```kotlin
    /** 暖赭：边框、选中标记 */
    val Ochre get() = if (isDark) Color(0xFFC89A5C) else Color(0xFFB98B4E)
```
```kotlin
    /** 芥末：笔记类型标识（语音） */
    val Mustard get() = if (isDark) Color(0xFFD2AE5E) else Color(0xFF96792A)
```

> `BrandBlue`（兼容旧名，指向 AccentBlack）、`TrackSurface`（兼容旧名，指向 SurfaceAlt）、`Separator`、`White`、`TopBarCream` **保留**，它们不是无语义色。

- [ ] **Step 4: 构建 + 单测**

```powershell
cd D:\bianchen\xiangmu\first
.\gradlew.bat -I D:\bianchen\xiangmu\_tmp_mirror.init.gradle --no-daemon --max-workers=2 `
  "-Dorg.gradle.internal.http.socketTimeout=180000" assembleDebug testDebugUnitTest
```

Expected: `BUILD SUCCESSFUL`，单测 80 例 0 失败。

再跑一次 Step 1 的搜索命令。

Expected: **0 处引用**。

- [ ] **Step 5: 刷新快照**（附录 B）

---

## 本批次完成标准

全部 5 个任务完成后，必须同时满足：

1. `assembleDebug testDebugUnitTest` → `BUILD SUCCESSFUL`，单测 ≥ 80 例、0 失败
2. `presentation/` 包内 `Magazine` 字样 0 命中（`MagazineResidueTest` 守着）
3. 三语 `strings.xml` key 集合完全一致（`StringsParityTest` 守着）
4. 底部导航是「笔记 | ➕ | 搜索」三格
5. 列表页顶部有快速记录框，输完即存并打开编辑器
6. 笔记行有左侧色条、无衬线标题、长按删除
7. 设置入口在列表页顶栏可达
8. `git status` **没有新增提交**（HEAD 仍是 `2fceb06`）
9. 模拟器实机截图 ≥ 3 张：列表页 / 快速记录 / 编辑器

## 推迟项（本批次不做，记入 B7）

| 项 | 原因 |
|----|------|
| 模板三语化（原 T9） | 只做名称会造成「英文名 + 中文正文骨架」的新不一致，比现状更糟。必须 name + desc + category + content 骨架全做，约 340 条三语字符串，一次做完放 B7 |
| 笔记本树抽屉 / 平板三栏 | 属 B2 布局批次 |
| 编辑器拆分 / 专注模式 / 目录抽屉 | 属 B3 编辑器批次 |
| `NotesSegment` 从分段控件改 chips | 属 B2（要配合抽屉一起做，否则笔记本 / 标签会失去入口） |
| `MagazineIcons` 图标本身重画 | 本批次只改名（`AppBrushIcons`），重画属 B3 编辑器批次 |

---

## 附录 A：临时 aliyun 镜像 init 脚本

写入 `D:\bianchen\xiangmu\_tmp_mirror.init.gradle`：

```groovy
// 临时镜像脚本：maven central 直连在本机读超时，改用 aliyun 镜像优先。用完即删。
def aliyun = { RepositoryHandler handler ->
    handler.maven { url 'https://maven.aliyun.com/repository/google' }
    handler.maven { url 'https://maven.aliyun.com/repository/central' }
    handler.maven { url 'https://maven.aliyun.com/repository/public' }
    handler.maven { url 'https://maven.aliyun.com/repository/gradle-plugin' }
}

settingsEvaluated { settings ->
    def pm = settings.pluginManagement.repositories
    pm.clear()
    aliyun(pm)
    pm.google()
    pm.mavenCentral()
    pm.gradlePluginPortal()

    def dm = settings.dependencyResolutionManagement.repositories
    dm.clear()
    aliyun(dm)
    dm.google()
    dm.mavenCentral()
    dm.maven { url 'https://jitpack.io' }
}
```

**每次构建结束后删除**：`Remove-Item D:\bianchen\xiangmu\_tmp_mirror.init.gradle -Force`

## 附录 B：快照脚本

写入 `D:\bianchen\xiangmu\_tmp_snapshot.ps1`（纯 ASCII，避免 PowerShell 5.1 的 ANSI 解析问题）。把上一版快照脚本里的 `$out` 改成新版本号：

```powershell
$out = 'D:\bianchen\xiangmu\_snapshot_weijian_v2.0.554.zip'
```

执行：

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File D:\bianchen\xiangmu\_tmp_snapshot.ps1
Remove-Item D:\bianchen\xiangmu\_tmp_snapshot.ps1 -Force
```

## 附录 C：三语字符串追加脚本模板

写入 `D:\bianchen\xiangmu\_tmp_strings.js`（**含中文，必须用 Node 写**）：

```javascript
// 一次性脚本：往三语 strings.xml 追加 key（用完即删）
const fs = require('fs');
const base = 'D:/bianchen/xiangmu/first/app/src/main/res/';

const additions = {
  'values': [
    ['action_new_note', '新建笔记'],
    ['quick_capture_hint', '记点什么…'],
    ['quick_capture_submit', '保存']
  ],
  'values-en': [
    ['action_new_note', 'New note'],
    ['quick_capture_hint', 'Capture a thought…'],
    ['quick_capture_submit', 'Save']
  ],
  'values-fr': [
    ['action_new_note', 'Nouvelle note'],
    ['quick_capture_hint', 'Notez une idée…'],
    ['quick_capture_submit', 'Enregistrer']
  ],
};

for (const [dir, items] of Object.entries(additions)) {
  const file = base + dir + '/strings.xml';
  let text = fs.readFileSync(file, 'utf8');
  for (const [key, value] of items) {
    if (text.includes(`name="${key}"`)) { console.log(`skip ${dir}/${key}`); continue; }
    text = text.replace('</resources>', `    <string name="${key}">${value}</string>\n</resources>`);
    console.log(`add ${dir}/${key}`);
  }
  fs.writeFileSync(file, text, 'utf8');
}
```

执行：`node D:\bianchen\xiangmu\_tmp_strings.js` 然后 `Remove-Item D:\bianchen\xiangmu\_tmp_strings.js -Force`

> 法文文案若含撇号（如 `l'export`），必须写成 `l\'export`，否则 aapt2 报 `Invalid unicode escape sequence`。本计划的三语文案不含撇号。
