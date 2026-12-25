<div align="center">

# 微简 Weijian

### 极简生活记录 | Minimalist Life Log

[![Version](https://img.shields.io/badge/version-2.0.550-blue.svg)](https://github.com/tourisain/weijian/releases)
[![Platform](https://img.shields.io/badge/platform-Android_8.0+-green.svg)](https://github.com/tourisain/weijian/releases)
[![Language](https://img.shields.io/badge/language-Kotlin-purple.svg)](https://kotlinlang.org)
[![License](https://img.shields.io/badge/license-PolyForm%20Noncommercial%201.0.0-blue.svg)](LICENSE)
[![Downloads](https://img.shields.io/github/downloads/tourisain/weijian/total.svg)](https://github.com/tourisain/weijian/releases)

**笔记 + 生活记录二合一 | 无广告 · 无追踪 · 永久免费 · 数据本地优先**

**Note-taking + life log in one | No ads · No tracking · Free forever · Local-first**

</div>

---

## 为什么选择微简 | Why Weijian

<!-- 截图占位：请添加 4 张界面截图 -->
<!-- ![截图1](screenshots/01.png) ![截图2](screenshots/02.png) -->

### 永久免费 | Free Forever

**所有功能全部免费，无付费档位、无激活码、不需要注册账号。**

No paid tier, no activation code, no account registration. Every feature is unlocked locally.

| 特性 | 微简 Weijian | 主流笔记应用 |
|------|:---:|:---:|
| 笔记 + 生活记录二合一 | ✅ | ❌ |
| 永久免费 | ✅ | 多数有订阅 |
| 无广告 SDK | ✅ | 多数有 |
| 无统计追踪 SDK | ✅ | 多数有 |
| 应用自身声明权限 | **4 项** | 10-20+ |
| 数据本地存储 | ✅ | 部分云端 |
| WebDAV 自主云备份 | ✅ | 少数 |
| 离线可用 | ✅ | 需登录 |
| 源码开放 | 源码公开，可学习、修改、再分发，禁止商用 | 部分开源 |

---

## 中文介绍

### 核心功能

#### 笔记本 · 分区 · 页面
- **三层结构** — 笔记本 → 分区 → 页面，笔记归位清晰
- **书架视图** — 跨笔记本总览，笔记数与最近更新时间一屏可见
- **今日流** — 今日笔记按时间聚合，快速回顾
- **全局搜索** — 跨笔记本检索标题与正文
- **收藏 / 归档** — 常用内容置顶收藏，历史内容归档
- **版本历史** — 误改可回滚到保存前的版本

#### 编辑器
- **富文本工具栏** — 粗体 / 斜体 / 下划线 / 删除线 / 标题 / 待办 / 有序无序列表 / 引用 / 代码块 / 分割线
- **所见即所得预览** — 编辑时实时渲染标记，光标永不偏移
- **事务化保存** — 仅内容真正变化时才落库，400ms 防抖 + 切后台立即冲刷
- **撤销 / 重做** — 100 步历史栈，分支操作自动清空重做
- **智能粘贴与输入法保护** — 组合输入期间不丢字

#### 手写 · 附件 · 模板
- **手写板** — 自由笔迹、颜色 / 粗细调节、撤销重做，可直接存为笔记
- **附件** — 图片与任意文件，统一挂到笔记上
- **便签模板** — 内置多种模板，新建即套用
- **杂志式排版** — 纸感底纹、衬线标题、克制的圆角与图标

#### 备份与恢复
- **本地备份** — 一键导出 / 导入，保留最近 10 个历史版本
- **WebDAV 云备份** — 自动 / 手动备份到你自己的 WebDAV 服务器，配置仅存本机
- **恢复前预览** — 恢复前查看笔记、笔记本、分区、设置项数量明细
- **恢复前安全备份** — 恢复前自动创建当前数据快照，防误操作
- **备份加密** — 可选密码加密备份文件

#### 隐私与安全
- **无广告** — 不含任何广告 SDK
- **无追踪** — 不包含统计分析 SDK，不采集用户行为
- **本地优先** — 所有数据存储在设备本地，离线完全可用
- **权限最小化** — 仅 4 项权限，拒绝后不影响核心功能
- **隐私锁** — 4-6 位 PIN 码应用锁 + 私密笔记独立入口
- **合规中心** — 内置隐私政策与用户协议，首次启动前需明确同意

#### 个性化
- **明暗模式** — 跟随系统 / 浅色 / 深色（暖纸暗色调校）
- **动态取色** — Android 12+ 经典风格支持壁纸取色
- **字体选择** — 系统字体 / 衬线 / 等宽
- **文字大小** — 紧凑 / 标准 / 较大
- **多语言** — 中文、英文、法文

#### 其他
- **桌面小组件** — 快速新建便签，无需打开应用
- **版本更新提示** — 启动时最多每 24 小时查一次官网；有新版可在应用内直接下载，**校验 SHA-256 后**交由系统安装器安装（App 自身不执行下载的代码）
- **本地提醒** — 到点通知，精确闹钟
- **语音备忘** — 在笔记内录音并保存
- **多格式导出** — Markdown 导出与分享

### 权限说明 | Permissions

应用**自身声明 4 项权限**：

| 权限 | 用途 | 是否必须 |
|------|------|----------|
| `INTERNET` | WebDAV 备份 | 否（仅备份时使用） |
| `POST_NOTIFICATIONS` | 提醒通知 | 否 |
| `SCHEDULE_EXACT_ALARM` | 精确闹钟提醒 | 否 |
| `RECORD_AUDIO` | 语音备忘录音 | 否（仅录音时使用） |
| `REQUEST_INSTALL_PACKAGES` | 应用内更新时调起系统安装器 | 否（不点「立即更新」就不会触发） |

> **无存储权限、无位置权限、无相机权限、无读取应用列表权限。** 文件访问全部通过系统 SAF 选择器实现，你完全掌控自己的文件。
>
> 合并后的清单里另有 `USE_BIOMETRIC` / `USE_FINGERPRINT`（生物识别解锁）、`WAKE_LOCK` / `RECEIVE_BOOT_COMPLETED` / `FOREGROUND_SERVICE`（后台任务与提醒）、`ACCESS_NETWORK_STATE`（网络状态判断），这些由依赖库（Biometric、WorkManager、OkHttp）自动合入，**不采集任何用户数据**，其中生物识别与后台唤醒类权限在系统权限列表里通常显示为普通权限、不会弹窗。

### 下载安装

从 [Releases 页面](https://github.com/tourisain/weijian/releases) 下载最新 APK，直接安装即可。

**最低系统要求：Android 8.0 (API 26)**

---

## English Introduction

### Core Features

#### Notebook · Section · Page
- **Three-level structure** — notebooks, sections, and pages
- **Shelf view** — cross-notebook overview with note counts and last-updated times
- **Today flow** — today's notes grouped by time for a quick recap
- **Global search** — search titles and bodies across all notebooks
- **Favorites / Archive** — keep what you use, archive what you don't
- **Version history** — roll back to a previous saved version

#### Editor
- **Rich text toolbar** — bold, italic, underline, strikethrough, headings, checklists, lists, quotes, code blocks, dividers
- **WYSIWYG preview** — markers render live while typing; the caret never drifts
- **Transactional saves** — writes only when content actually changed (400ms debounce, flushed on backgrounding)
- **Undo / redo** — 100-step history, a new edit clears the redo stack
- **IME-safe input** — composition input never drops characters

#### Handwriting · Attachments · Templates
- **Handwriting canvas** — freehand strokes with color and width control, saveable as a note
- **Attachments** — images and arbitrary files, attached to the note
- **Sticky-note templates** — built-in templates applied on creation
- **Magazine-style layout** — paper grain, serif headings, restrained corners and icons

#### Backup & Restore
- **Local backup** — one-click export/import, keeps the last 10 history versions
- **WebDAV cloud backup** — auto/manual backup to your own WebDAV server, credentials stored locally only
- **Pre-restore preview** — review counts before restoring
- **Pre-restore safety backup** — auto-snapshot current data before any restore
- **Backup encryption** — optional password-protected backups

#### Privacy & Security
- **No ads** — zero ad SDKs
- **No tracking** — no analytics SDKs, no behavioral data collection
- **Local-first** — all data on-device, fully usable offline
- **Minimal permissions** — only 4 permissions; core features work without granting any
- **Privacy lock** — 4-6 digit PIN app lock with a dedicated private-notes area
- **Compliance center** — built-in privacy policy and user agreement, explicit consent before first launch

#### Personalization
- **Dark mode** — follow system / light / dark (warm paper dark palette)
- **Dynamic color** — Android 12+ wallpaper-based coloring (Classic style)
- **Font choice** — system / serif / monospace
- **Text size** — compact / standard / large
- **Multi-language** — Chinese, English, French

#### Also
- **Home screen widget** — quick note creation without opening the app
- **Update prompts** — checks the official site at most once every 24 hours; a new version can be downloaded in-app, **verified by SHA-256**, and handed to the system installer (the app never executes downloaded code)
- **Local reminders** — exact-alarm notifications
- **Voice memos** — record audio inside a note
- **Markdown export** — export and share notes

### Permissions

| Permission | Purpose | Required |
|------|------|----------|
| `INTERNET` | WebDAV backup | No (only when backing up) |
| `POST_NOTIFICATIONS` | Reminder notifications | No |
| `SCHEDULE_EXACT_ALARM` | Exact alarm reminders | No |
| `RECORD_AUDIO` | Voice memo recording | No (only when recording) |

> **No storage, location, camera, or app-list permissions.** All file access goes through the system file picker (SAF).

### Download & Install

Download the latest APK from the [Releases page](https://github.com/tourisain/weijian/releases) and install directly.

**Minimum requirement: Android 8.0 (API 26)**

---

## 常见问题 | FAQ

**Q: 微简是开源的吗？| Is Weijian open source?**

源码公开，采用 PolyForm Noncommercial 1.0.0 许可证：可以学习、修改、再分发（包括二次修改），但不能用于商业用途；商用需获得作者授权。APK 安装包在 Releases 页面免费下载。

The source is public under the PolyForm Noncommercial 1.0.0 license: you may study, modify, and redistribute it (including derivative works), but not for commercial purposes — commercial use requires the author's permission. APK packages are freely available on the Releases page.

**Q: 数据存储在哪里？| Where is my data stored?**

所有数据存储在你的设备本地。WebDAV 备份使用你自己的服务器，数据不经任何第三方。

All data is stored locally on your device. WebDAV backup uses your own server — no third-party involved.

**Q: 微简收费吗？| Is Weijian paid?**

不收费。微简永久免费，没有付费档位、没有激活码、不需要注册账号，所有功能在本地直接可用。

No. Weijian is free forever: there is no paid tier, no activation code, and no account registration. Every feature is unlocked locally.

**Q: 需要联网才能用吗？| Does it work offline?**

完全离线可用。联网只在你主动配置 WebDAV 备份时才需要。

Fully usable offline. Network access is only needed when you explicitly configure WebDAV backup.

**Q: 微简会联网检查更新吗？| Does Weijian check for updates over the network?**

会，但很克制：只有在你同意隐私政策之后才会联网，启动时最多每 24 小时查一次官网的版本配置文件，只读取版本号、更新说明和更新包的 SHA-256 校验值。发现新版本时，你可以点「立即更新」在应用内下载——App 会先校验 SHA-256，校验通过后交给**系统安装器**，由你确认安装；App 自身不执行任何下载下来的代码。也可以在「设置 → 检查更新」手动检查。

It does, but very conservatively: only after you agree to the privacy policy, at most once every 24 hours on launch, and it only reads the version number, release notes, and the update package's SHA-256 checksum. When a new version is found you can tap "Update now" to download it in-app — the app verifies the SHA-256 first, then hands the package to the **system installer** for your confirmation; the app itself never executes downloaded code. You can also trigger it manually from Settings → Check for Update.

**Q: 支持哪些语言？| What languages are supported?**

中文、英文、法文三种语言完整本地化。

Chinese, English, and French are fully localized.

---

## 路线图 | Roadmap

- [ ] 应用图标适配（自适应图标 + monochrome）
- [ ] 更多桌面小组件样式
- [ ] 笔记全文搜索增强
- [ ] 更多语言支持

---

## 技术栈 | Tech Stack

| 技术 | 版本 | 说明 |
|------|------|------|
| Kotlin | JVM 17 | Primary language |
| Jetpack Compose | BOM 2024.06.00 | Declarative UI framework |
| Hilt | 2.51.1 | Dependency injection |
| Room | 2.6.1 | Local database |
| WorkManager | 2.9.0 | Background tasks (auto backup) |
| Coil | 2.5.0 | Image loading |
| OkHttp | 4.12.0 | HTTP client (WebDAV) |
| Gson | 2.10.1 | JSON serialization |
| kotlinx-serialization | 1.6.3 | Backup data serialization |
| DataStore | 1.0.0 | Preferences storage |
| Navigation Compose | 2.7.7 | Screen navigation |
| Google Fonts | — | Typography |
| compileSdk / targetSdk | 36 | Android 16 |
| minSdk | 26 | Android 8.0 |

---

## 更新日志 | Changelog

详见 [RELEASE_NOTES.md](RELEASE_NOTES.md)。

See [RELEASE_NOTES.md](RELEASE_NOTES.md) for detailed changelog.

---

## 反馈 | Feedback

- **邮箱 | Email**: tourisain@163.com / grllq458@gmail.com
- **官网 | Websites**: [tourisain.cn](https://tourisain.cn)
- **问题反馈 | Issues**: [GitHub Issues](https://github.com/tourisain/weijian/issues)

---

## 许可证 | License

本项目采用 [PolyForm Noncommercial 1.0.0](LICENSE) 许可证：可以学习、修改、再分发（包括二次修改），但不得用于商业用途；商用需获得作者授权（联系：tourisain@163.com）。

Licensed under the [PolyForm Noncommercial 1.0.0](LICENSE): you may study, modify, and redistribute this software (including derivative works), but not for commercial purposes. Commercial use requires the author's permission (contact: tourisain@163.com).

版权所有 © 2024-2026 Tourisain.

Copyright © 2024-2026 Tourisain.

---

<div align="center">

**[⬇ 下载最新版本 | Download Latest Release](https://github.com/tourisain/weijian/releases/latest)**

**⭐ 如果微简对你有帮助，请给个 Star | If Weijian helps you, please give it a Star ⭐**

</div>
