# 微简项目 AI 交接文档

更新时间：2026-11-03
项目路径：`D:\bianchen\xiangmu\first`
应用名称：微简（Weijian）
包名：`com.tourisain.weijian`
开发者：Tourisain
联系邮箱：`tourisain@163.com`
备案号：青ICP备案026000119号-2A

## 0. 接手前必读（2026-11-03 重大重构）

本轮做了一次**大清理 + 大重构**，以下几条与旧文档完全不同，先看这里：

1. **产品永久免费**。会员/付费体系已**整体删除**：会员中心、激活码、激活码生成工具、本地会员账号、会员状态加密票据（MembershipStateProtector）、免费额度限制全部没了。**不要恢复任何会员、试用、付费、激活码相关功能。**
2. **产品名改回「微简」**。此前的 `Turuy` 品牌已全部替换为「微简」（中文界面）或 `Weijian`（英/法界面）。代码里的主题对象也从 `TuruyTheme` 改名为 `WeijianTheme`。
3. **只保留新架构**。旧的记账、聊天室、习惯打卡、任务清单、会员中心等界面与数据表全部删除，数据库升到 v92（**2026-11-03 再升到 v93**：分区层下线）。
3.5 **2026-11-03 第二轮大改**（界面重做）：
   - **分区层删除**：笔记本 → 分区 → 页面 三层变两层。分区名合并进标签（`MIGRATION_92_93`），`sections` 表与 `notes.section_id` / `sort_order_in_section` 已删除。
   - **视觉换血**：`WeijianTheme` 换成「纸白 · 高可读」色板；`MagazineType` 改名 `AppType` 并重做字阶；列表页去掉纸纹，只在编辑器正文区保留 1.5%。
   - **导航重做**：底部 3 Tab（今天 / 笔记 / 搜索），新增「全部笔记」页（`AllNotesScreen.kt`）。旧版两个 Tab 藏在菜单里、「书架」页完全不可达的问题已解决。
   - **双向链接**：`note_links` 表 + `NoteLinkParser`（`[[标题]]`）+ `NoteLinkRepository`，编辑器底部「相关笔记」反链面板。
4. **不再提交 git**。用户明确要求：此后不再做 git commit。工作区就是唯一真相，改动直接落盘即可。（仓库里 `git log` 只有 4 个提交且不含源码，**不要用 `git checkout` / `git reset --hard` / `git clean`**，会毁掉全部源码。）
5. **目录已瘦身**。`.worktrees/`（6.3 GB 旧分支）、`.trae/`、`.superpowers/`、`.idea/`、`temp_apk/` 等全部删除；根级一次性脚本与构建日志全部删除；`docs/` 只保留了两份与现有代码直接对应的设计稿。

## 1. 当前状态

微简是一个 Android 原生 Kotlin + Jetpack Compose 应用，定位为**离线优先、永久免费**的极简笔记 / 生活记录工具。核心是「笔记本 → 分区 → 页面」三层结构，配今日流、搜索、手写、附件、模板、备份恢复、隐私锁与合规中心。

源码规模：`app/src/main/java` 下 **99 个 Kotlin 文件**，`app/src/test` 下 **10 个测试类**。

## 2. 技术栈

- Kotlin 1.9.24（AGP 8.6.0，compileSdk / targetSdk 36，minSdk 26，JVM 17）
- Jetpack Compose（BOM 2024.06.00，Kotlin 扩展 1.5.14）
- Hilt 2.51.1、Room 2.6.1、KSP 1.9.24-1.0.20
- DataStore 1.0.0、WorkManager 2.9.0、Coil 2.5.0、OkHttp 4.12.0
- Gson 2.10.1 / kotlinx-serialization 1.6.3、R8 minify + shrinkResources

## 3. 关键路径

- 入口：`app/src/main/java/com/tourisain/weijian/MainActivity.kt`
- 应用初始化：`MemoApplication.kt`（崩溃捕获 → 数据库自愈 → 同意隐私政策后再做核心初始化）
- 导航：`presentation/navigation/AppNavigation.kt`（9 条路由，startDestination = `notebook_view`）
- 主题：`presentation/notebook/WeijianTheme.kt`（原 `TuruyTheme.kt`）
- 主界面：`presentation/notebook/NotebookView.kt` + `NotebookViewModel.kt` + `PageEditor.kt`
- 编辑器渲染：`presentation/notebook/WysiwygRenderer.kt`（WYSIWYG 视觉变换，非存储格式）
- 手写：`presentation/handwriting/`
- 隐私 / 合规：`presentation/privacy/`（隐私锁、私密笔记、隐私政策、用户协议、合规中心）
- 会员相关：**已全部删除，无**
- 数据层：`data/database/`、`data/repository/`、`data/preferences/UserPreferences.kt`
- 数据库：`data/database/AppDatabase.kt`（**version 92**）
- 备份：`data/repository/BackupRepository.kt`（备份格式 version 11）
- 工具：`util/`（崩溃捕获、错误上报、提醒、闹钟、备份任务、WebDAV、性能监控）

## 4. 数据库

- `AppDatabase` version **92**，5 张表：`notes`、`users`、`note_categories`、`note_revisions`、`sections`
- **迁移链只有一个来源**：`AppDatabase.getDatabase()`。`di/AppModule.kt` 的 `provideAppDatabase()` 现在直接复用它（`return AppDatabase.getDatabase(app)`）。**不要再写第二套 `Room.databaseBuilder`**，历史上正是因为两套 builder 的迁移列表不一致，导致 89/90 版数据库命中 `fallbackToDestructiveMigration()` 而清空用户数据。
- 迁移常量命名沿用既有约定：`MIGRATION_xx_yy` / `ENSURE_*` / `ADD_*` / `RECREATE_*`。新增迁移必须同时：
  1. 在 `AppDatabase` 里声明；
  2. 加进 `AppDatabase.getDatabase()` 的 `addMigrations(...)` 列表；
  3. 升级 `version`；
  4. Room 会自动导出 `app/schemas/.../92.json` 等 schema 快照，**要一起提交/留存**。
- 破坏性迁移兜底仍然保留（`fallbackToDestructiveMigration()`），但只在确实没有可用迁移路径时才会触发——写迁移时务必覆盖所有中间版本。

## 5. 备份格式（version 11）

`data/model/BackupData.kt` 字段：`version`、`timestamp`、`notes`、`noteRevisions`、`user`、`noteCategories`、`sections`、`appSettings`、`cardVisibility`。

- 2026-11-03 起新增了 `sections`（此前遗漏分区，恢复后会丢笔记本结构）。
- 移除了 `accountRecords` 与 `categories`（记账功能下线）。旧备份文件里的这两个字段会被 Gson 直接忽略，**不影响恢复**。

## 6. 构建规则

每次修改代码 / 资源 / 功能 / Manifest / Gradle 后执行：

```powershell
cd D:\bianchen\xiangmu\first
.\gradlew.bat --no-daemon assembleDebug testDebugUnitTest assembleRelease
```

构建后验证 APK：

```powershell
$buildTools = Get-ChildItem 'C:\Users\35962\AppData\Local\Android\Sdk\build-tools' -Directory | Sort-Object Name -Descending | Select-Object -First 1
& (Join-Path $buildTools.FullName 'apksigner.bat') verify --verbose --print-certs app\build\outputs\apk\release\app-release.apk
& (Join-Path $buildTools.FullName 'aapt.exe') dump badging app\build\outputs\apk\release\app-release.apk | Select-String "package:|application-label:|sdkVersion:|targetSdkVersion:|uses-permission"
```

**签名配置**（`app/build.gradle.kts`）：

- keystore：`D:/bianchen/xiangmu/tourisain`，别名 `tourisainkey`
- 密码来自环境变量 `RELEASE_STORE_PASSWORD` / `RELEASE_KEY_PASSWORD`（已设在用户级环境变量里；仓库内不再保存明文密码文件）
- 别名可用 `RELEASE_KEY_ALIAS` 覆盖，默认 `tourisainkey`
- SDK 路径在 `local.properties`：`sdk.dir=D:\Android\Sdk`（SDK 已从 `C:\Users\35962\AppData\Local\Android\Sdk` 迁走）

**发行产物归档（已自动化）**：`app/build.gradle.kts` 里的 `archiveReleaseArtifacts()` 会在 `assembleRelease` / `bundleRelease` 成功后，把 APK、idsig、output-metadata.json 与 R8 的 mapping / usage / seeds / resources / configuration 按 `weijian-<版本>-...` 命名复制到 `release/`，并只保留最近 5 组（`KEEP_RELEASES`）。**不再需要手工复制**，也避免 release/ 无限膨胀。

> ⚠️ **网络注意**：本机直连 `repo.maven.apache.org` 经常读超时，导致 Gradle 在配置阶段卡十几分钟后失败（报 `Could not download kotlin-compiler-embeddable-1.9.24.jar`）。若遇到，用临时镜像 init 脚本绕开（不改项目文件）：
>
> ```powershell
> # 临时 init.gradle：settings 层加 aliyun 镜像（注意项目用了 FAIL_ON_PROJECT_REPOS，不能在 allprojects 里加仓库）
> Set-Location D:\bianchen\xiangmu\first
> .\gradlew.bat -I D:\bianchen\xiangmu\_mirror.init.gradle --no-daemon --max-workers=2 `
>   "-Dorg.gradle.internal.http.socketTimeout=180000" compileDebugKotlin compileDebugUnitTestKotlin
> ```
>
> 镜像源：`https://maven.aliyun.com/repository/public`、`.../google`、`.../gradle-plugin`。用完删掉临时脚本即可。

**版本推进**：`version.properties` 在 `assembleRelease` / `bundleRelease` 成功后自动 +1（patch 位）。当前 `VERSION_NAME=2.0.545` / `VERSION_CODE=20545`，下一次 release 构建产出 **2.0.545 / 20545**，构建成功后文件自动推进到 2.0.546。

**发行产物归档**：构建后把 APK、idsig、output-metadata.json 与 R8 的 mapping / usage / seeds / resources / configuration 复制到 `release/`，命名 `weijian-<版本>-...`。R8 mapping 必须留档，没有 mapping 后续崩溃排查会非常痛苦。

## 7. 隐私合规（红线）

- 用户**未同意**隐私政策与用户协议前：不得读取 Android ID、不得生成本机设备码、不得联网检查更新、不得执行安全环境检测、不得注册账号。
- 同意后的初始化统一在 `MemoApplication.runPostConsentInitialization()` 里做。
- 新增任何权限、联网、文件访问、设备标识或第三方 SDK，都必须同步修改：
  - 应用内隐私政策与用户协议（`presentation/privacy/PrivacyPolicyScreen.kt`，中英法三套硬编码文案）
  - 仓库根目录 `privacy_policy.md`
  - `AndroidManifest.xml` 权限声明
- 当前权限共 4 个：`INTERNET`、`POST_NOTIFICATIONS`、`SCHEDULE_EXACT_ALARM`、`RECORD_AUDIO`。全部可选，拒绝后不影响核心功能。

## 8. UI 风格要求

整体对标苹果备忘录风格，保持：

- 背景柔和、纸张感（`WeijianTheme.Background` / `PaperGrain`）
- 卡片圆角克制、图标轻量、黄色为主强调色
- 页面不要做营销落地页，功能页就是功能页
- 弹窗统一用 `AppleDialog` / `AppleNotesStyle`
- 设置类页面复用 `SettingsGroup` / `SettingItem`（`presentation/settings/SettingsComponents.kt`）
- 不要随意大改主视觉

新增页面优先复用 `AppleNotesStyle`、`SettingsGroup`、`SettingItem`、`AppleDialog`。

## 9. 当前已知缺口（按优先级）

1. **远程更新已恢复**（`util/RemoteUpdateChecker.kt`）。规则见第 11 节：只提示不热更、HTTPS + 域名锁定、同意后才联网、24 小时节流。发布新版本时必须同步 `https://tourisain.cn/weijian/update.json`，模板见 `release/tourisain_update_config_template.json`，字段说明见 `release/remote_update_config_guide_2026-06-16.md`。
2. **官网入口未接回**。`strings.xml` 里的 `website_info` / `official_websites_subtitle` 目前没有代码引用（旧的「官方网站」页面已删）。
3. **`UserPreferences` 里已清掉一批孤立的 DataStore 键**（番茄钟 pomodoro 系列、`is_data_sync_enabled`、卡片可见性里的 `"account"` 项、回收站保留期、笔记密度等），对应界面已随旧架构删除。现在只剩仍在用的键。
4. **`DatabaseHealth` 失败即删库**。`util/DatabaseHealth.kt` 在数据库打不开时会 `deleteDatabase` 重建，用户数据静默丢失且无 UI 提示。根因已修（单一迁移链），但这个自愈策略本身仍然偏激进，改动时要留意。
5. **单文件体积偏大**：`PageEditor.kt` ~1650 行、`NotebookView.kt` ~810 行、`NotebookViewModel.kt` ~750 行、`TodayFlowScreen.kt` ~600 行。
6. **手写笔迹与普通附件共用 `notes.attachments` 列**，靠 `type` 字段区分（`"text"` / `"voice"` / `"handwriting"`），只有单侧校验，混用有互相覆盖风险。

## 10. 后续 AI 工作流程

1. 先读本文件。
2. 再读 `version.properties`、`app/build.gradle.kts`、`AppDatabase.kt`、`AppNavigation.kt`、`NotebookViewModel.kt` 和当前任务涉及的页面。
3. 用 `rg` / Grep 搜索，不要凭空猜。
4. 小步修改，优先低风险；**不做大规模重构**（本项目历史改动多，大重构容易把已可用的部分打乱）。
5. 改动前确认是否影响隐私合规、数据保存、数据库迁移、版本构建。
6. 改完运行 `./gradlew.bat --no-daemon assembleDebug testDebugUnitTest assembleRelease`。
7. 验证签名与包信息，复制发行产物到 `release/`。
8. 版本变了就同步 `release/tourisain_update_config_template.json`（该文件当前仍停在 2.0.212，需要一并更新）。
9. **不要执行 git commit**。
10. 最终回复用户时说明改了什么、APK 路径、验证结果。

## 11. 远程更新机制

代码：`util/RemoteUpdateChecker.kt`（纯逻辑 + 网络）、`presentation/update/UpdatePromptDialog.kt`（弹窗）。
入口：`MainActivity`（启动时自动检查）、`SettingsScreen`（「检查更新」手动入口）。

**红线，改动时必须守住**：

1. **只提示，不热更**：只读取版本号与更新说明，点击「前往更新」用系统浏览器打开下载页。
   **不下载 APK、不执行任何远程代码、不在 App 内安装。**
2. **HTTPS + 域名锁定**：只接受 `https://` 且 host 为 `tourisain.cn` 或其子域。
   `http://`、`tourisain.cn.evil.com`、`not-tourisain.cn`、`https://tourisain.cn@evil.com`、
   重定向到其它域名 —— 一律拒绝。配置里的 `downloadUrl` 同样受此限制，不合规就整份配置作废。
6. **SHA-256 必填**：官网配置里没给 `sha256` 就**拒绝安装**（`ApkDownloader.verifySha256`）。
   下载包落到 `cacheDir/updates/`，校验通过后经 FileProvider 交给系统安装器；
   App 自身不执行、不加载任何下载下来的代码。
7. **`REQUEST_INSTALL_PACKAGES`**：应用内更新需要这个权限；用户没授权「安装未知来源应用」时，
   App 会跳系统设置并提示用户授权后再点一次更新。
3. **必须先同意隐私政策**：用户点「同意隐私政策和用户协议并继续」之前不发起任何网络请求。
   实现在 `MainActivity` 的 `LaunchedEffect(hasAgreedToPrivacyPolicy, hasAgreedToUserAgreement)`。
4. **24 小时节流**：自动检查间隔 `RemoteUpdateChecker.CHECK_INTERVAL_MS`。
5. **「稍后」= 不再打扰**：记录 `dismissed_update_version_code`，同一版本不再自动弹窗。

**发布新版本时**：改 `version.properties` → 构建 → 把 `release/tourisain_update_config_template.json`
的 `latestVersionCode` / `latestVersionName` / `downloadUrl` / `releaseNotes` / `publishedAt`
同步到线上 `https://tourisain.cn/weijian/update.json`，并部署到官网。`latestVersionCode` 必须大于
用户 App 内的 `versionCode` 才会提示。

**线上配置的实际形态（2026-09-18 抓取确认，官网已在跑）**：

- 端点 `https://tourisain.cn/weijian/update.json` 返回 `application/json`，HTTP 200。
- 官网多带了 `minSupportedVersionCode` / `fileName` / `fileSize` / `fileSizeLabel` / `sha256` /
  `releasePageUrl` / `statusPageUrl` 等字段——**解析器已容忍未知字段**（Gson 忽略），
  `RemoteUpdateCheckerTest.parsesRealProductionConfigShape` 就是用线上真实 JSON 做的回归用例。
- 官网的 `downloadUrl` 指向**直接 APK 文件**（如 `https://tourisain.cn/downloads/weijian-2.0.388-release.apk`），
  不是下载页。App 会用系统浏览器打开该地址，由浏览器下载、系统安装流程接管——
  这也正是「不热更、App 不碰安装」的边界所在。
- 线上当前指向 2.0.388 / 20388，比 App 内版本旧，所以用户看到的是「已经是最新版本」；
  发布新版时记得把线上配置一起更新。

**测试**：`RemoteUpdateCheckerTest`（9 例）覆盖域名锁定的各种绕过手法、解析容错与线上真实配置的格式回归；
`ApkDownloaderTest`（6 例）覆盖 SHA-256 校验（含官网未给校验值必须拒绝安装）。
改这两个文件必须让这些用例继续全绿。
