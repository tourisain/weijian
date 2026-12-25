<div align="center">

# 微简 Weijian

### 极简生活记录 | Minimalist Life Log

[![Version](https://img.shields.io/badge/version-2.0.613-blue.svg)](https://github.com/tourisain/weijian/releases)
[![Platform](https://img.shields.io/badge/platform-Android_8.0+-green.svg)](https://github.com/tourisain/weijian/releases)
[![Language](https://img.shields.io/badge/language-Kotlin-purple.svg)](https://kotlinlang.org)
[![License](https://img.shields.io/badge/license-CC--BY--NC--SA%204.0-lightgrey.svg)](LICENSE)
[![Downloads](https://img.shields.io/github/downloads/tourisain/weijian/total.svg)](https://github.com/tourisain/weijian/releases)

**笔记 + 生活记录二合一 | 无广告 · 无追踪 · 永久免费 · 数据本地优先**

**Note-taking + life log in one | No ads · No tracking · Free forever · Local-first**

</div>

---

## 界面预览 | Screenshots

| 首页 · 笔记列表 | 新建笔记 · 选择模板 | 富文本编辑器 |
|:---:|:---:|:---:|
| <img src="screenshots/01_home.png" width="230" alt="首页 · 笔记列表" /> | <img src="screenshots/02_templates.png" width="230" alt="新建笔记 · 选择模板" /> | <img src="screenshots/03_editor.png" width="230" alt="富文本编辑器" /> |
| **首页** — 笔记列表与分段入口 | **新建笔记** — 内置模板一键套用 | **编辑器** — 所见即所得富文本 |

| 阅读预览 | 格式面板 |
|:---:|:---:|
| <img src="screenshots/04_preview.png" width="230" alt="阅读预览" /> | <img src="screenshots/05_format.png" width="230" alt="格式面板" /> |
| **阅读预览** — 纸感排版与清晰层级 | **格式面板** — 标题、列表、引用、代码块等一键套用 |

## 为什么选择微简 | Why Weijian

### 永久免费 | Free Forever

**所有功能全部免费，无付费档位、无激活码、不需要注册账号。**

No paid tier, no activation code, no account registration. Every feature is unlocked locally.

| 特性 | 微简 Weijian | 主流笔记应用 |
|------|:---:|:---:|
| 笔记 + 生活记录二合一 | ✅ | ❌ |
| 永久免费 | ✅ | 多数有订阅 |
| 无广告 SDK | ✅ | 多数有 |
| 无统计追踪 SDK | ✅ | 多数有 |
| 应用自身声明权限 | **5 项** | 10-20+ |
| 数据本地存储 | ✅ | 部分云端 |
| Markdown 导入 / 导出 | ✅ | 部分 |
| 离线可用 | ✅ | 需登录 |
| 源码开放 | 源码公开，署名后可学习、修改、再分发，禁止商用 | 部分开源 |

---

## 中文介绍

### 核心功能

#### 笔记组织
- **三层结构** — 笔记本 → 分区 → 页面，笔记归位清晰
- **分段视图** — 全部 / 笔记本 / 标签 / 收藏 / 私密 / 回顾 / 回收站，一屏切换
- **侧边栏** — 从首页左边缘向右滑动（或点左下角按钮）打开空间侧边栏
- **全局搜索** — 跨笔记本检索标题与正文，支持 `#标签` 与 `^块` 过滤
- **标签** — 给笔记加 `#标签`，按标签归类
- **双向链接 · 关系图** — 用 `[[` 链接笔记，自动生成关系图，并列出「提到但未链接」的笔记
- **笔记封面** — 给笔记设置封面图
- **版本历史** — 误改可回滚到保存前的版本
- **回顾** — 今天 / 近 7 天 / 近 30 天的记录与统计：字数、连续天数、阅读时长
- **回收站** — 删除的笔记先进回收站，可恢复；过期自动清理

#### 编辑器
- **富文本工具栏** — 粗体 / 斜体 / 下划线 / 删除线 / 标题 / 待办清单 / 有序无序列表 / 引用 / 代码块 / 分割线 / 链接 / 表格 / 图片
- **所见即所得预览** — 编辑时实时渲染标记，光标永不偏移
- **格式可叠加** — 同一段文字可任意叠加多种格式，每层独立开关、逐层取消；未选文字时按钮作用于整篇正文
- **事务化保存** — 仅内容真正变化时才落库，400ms 防抖 + 切后台立即冲刷
- **撤销 / 重做** — 100 步历史栈，分支操作自动清空重做
- **智能粘贴与输入法保护** — 组合输入期间不丢字
- **分享与导出** — 图片 / PDF（自动分页）/ Markdown / 纯文本，也可导出为 .md 文件

#### 手写 · 附件 · 模板
- **手写板** — 自由笔迹、颜色 / 粗细调节、撤销重做，可直接存为笔记
- **附件** — 图片与任意文件，统一挂到笔记上
- **便签模板** — 内置多种模板，新建即套用
- **纸感设计** — 纸感底纹、衬线标题、克制的圆角与图标

#### 备份与恢复
- **本地备份** — 一键备份与恢复，保留最近 10 个历史版本
- **恢复前安全备份** — 每次恢复前自动创建当前数据快照，最多保留 5 份
- **自动备份** — 可设置每天 / 每 3 天 / 每周 / 每月自动备份
- **备份加密** — 备份文件使用隐私密码加密；导出备份前必须先设置隐私密码
- **导出 / 导入备份文件** — 导出后可存到手机或云盘，换设备再导入恢复
- **导入 Markdown** — 从 Obsidian、思源或普通 .md 文件迁移：先预览，确认后再导入，不覆盖已有笔记
- **导出为目录** — 每篇笔记导出为一个 .md 文件，文件夹层级对应笔记本，可用任意编辑器继续编辑
- **备份更稳** — 快照在同一事务内读取、文件原子写入（写临时文件再改名），写入中断或并发编辑不会留下损坏的备份

#### 隐私与安全
- **无广告** — 不含任何广告 SDK
- **无追踪** — 不包含统计分析 SDK，不采集用户行为
- **本地优先** — 所有数据存储在设备本地，离线完全可用
- **权限最小化** — 仅 5 项权限，拒绝后不影响核心功能
- **隐私锁** — 4-6 位 PIN 码应用锁 + 单篇锁定 + 私密笔记独立入口
- **合规中心** — 内置隐私政策与用户协议，首次启动前需明确同意

#### 个性化
- **深色模式** — 跟随系统，暖纸暗色调校
- **多语言** — 中文、英文、法文

#### 其他
- **桌面小组件** — 快速记录小组件 + 最近笔记小组件
- **长按快捷方式** — 新建文字 / 手写 / 图片 / 语音笔记
- **系统分享接收** — 在其他 App 里分享文字，直接存成微简笔记
- **快速操作** — 搜索页内置命令：新建笔记、今日笔记、关系图、标签、收藏、私密笔记、回收站等
- **版本更新提示** — 启动时最多每 24 小时查一次官网；有新版可在应用内直接下载，**校验 SHA-256 后**交由系统安装器安装（App 自身不执行下载的代码）
- **本地提醒** — 到点通知，精确闹钟
- **语音备忘** — 在笔记内录音并保存

### 权限说明 | Permissions

应用**自身声明 5 项权限**：

| 权限 | 用途 | 是否必须 |
|------|------|----------|
| `INTERNET` | 检查更新、下载新版本 APK | 否（仅在检查 / 下载更新时使用） |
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

#### Notes
- **Three-level structure** — notebooks, sections, and pages
- **Segments** — All / Notebooks / Tags / Favorites / Private / Review / Trash in one place
- **Side drawer** — swipe right from the left edge of the home screen (or tap the button at the bottom-left) to open the space drawer
- **Global search** — search titles and bodies across all notebooks, with `#tag` and `^block` filters
- **Tags** — tag notes with `#tags` and browse by tag
- **Backlinks & graph** — link notes with `[[`, see the graph, and find unlinked mentions
- **Note cover** — set a cover image for a note
- **Version history** — roll back to a previous saved version
- **Review** — today / last 7 days / last 30 days stats: word count, streak, reading time
- **Trash** — deleted notes go to the trash and can be restored; expired items are cleaned up automatically

#### Editor
- **Rich text toolbar** — bold, italic, underline, strikethrough, headings, checklists, lists, quotes, code blocks, dividers, links, tables, images
- **WYSIWYG preview** — markers render live while typing; the caret never drifts
- **Stackable formats** — any combination of formats can be layered on the same text, each toggled independently; with no selection the button applies to the whole note
- **Transactional saves** — writes only when content actually changed (400ms debounce, flushed on backgrounding)
- **Undo / redo** — 100-step history, a new edit clears the redo stack
- **IME-safe input** — composition input never drops characters
- **Share & export** — image / PDF (auto-paginated) / Markdown / plain text, or export as a .md file

#### Handwriting · Attachments · Templates
- **Handwriting canvas** — freehand strokes with color and width control, saveable as a note
- **Attachments** — images and arbitrary files, attached to the note
- **Templates** — built-in templates applied on creation
- **Paper-feel design** — paper grain, serif headings, restrained corners and icons

#### Backup & Restore
- **Local backup** — one-click backup and restore, keeps the last 10 history versions
- **Pre-restore safety backup** — auto-snapshot current data before any restore, keeps the last 5
- **Auto backup** — schedule automatic backups daily / every 3 days / weekly / monthly
- **Backup encryption** — backups are encrypted with your privacy password; a privacy password is required before exporting a backup file
- **Export / import backup file** — export to phone or cloud storage and import again on a new device
- **Import Markdown** — migrate from Obsidian, Siyuan or plain .md files: preview first, then import, existing notes are never overwritten
- **Export as directory** — one .md file per note, folders mirror notebooks, editable in any editor
- **Reliability** — snapshots are read in a single transaction and files are written atomically (temp file + rename), so interrupted writes or concurrent edits never leave a broken backup

#### Privacy & Security
- **No ads** — zero ad SDKs
- **No tracking** — no analytics SDKs, no behavioral data collection
- **Local-first** — all data on-device, fully usable offline
- **Minimal permissions** — only 5 permissions; core features work without granting any
- **Privacy lock** — 4-6 digit PIN app lock, per-note lock, and a dedicated private-notes area
- **Compliance center** — built-in privacy policy and user agreement, explicit consent before first launch

#### Personalization
- **Dark mode** — follows the system, warm paper dark palette
- **Multi-language** — Chinese, English, French

#### Also
- **Home screen widgets** — quick capture widget + recent notes widget
- **Long-press shortcuts** — new text / handwriting / image / voice note
- **Share target** — share text from any app straight into Weijian
- **Quick actions** — search page commands: new note, today's note, graph, tags, favorites, private notes, trash, and more
- **Update prompts** — checks the official site at most once every 24 hours; a new version can be downloaded in-app, **verified by SHA-256**, and handed to the system installer (the app never executes downloaded code)
- **Local reminders** — exact-alarm notifications
- **Voice memos** — record audio inside a note

### Permissions

| Permission | Purpose | Required |
|------|------|----------|
| `INTERNET` | Update check and APK download | No (only when checking or downloading an update) |
| `POST_NOTIFICATIONS` | Reminder notifications | No |
| `SCHEDULE_EXACT_ALARM` | Exact alarm reminders | No |
| `RECORD_AUDIO` | Voice memo recording | No (only when recording) |
| `REQUEST_INSTALL_PACKAGES` | Hand-off to the system installer for in-app updates | No (only when tapping "Update now") |

> **No storage, location, camera, or app-list permissions.** All file access goes through the system file picker (SAF).

### Download & Install

Download the latest APK from the [Releases page](https://github.com/tourisain/weijian/releases) and install directly.

**Minimum requirement: Android 8.0 (API 26)**

---

## 常见问题 | FAQ

**Q: 微简是开源的吗？| Is Weijian open source?**

源码公开，采用 CC BY-NC-SA 4.0（署名—非商业性使用—相同方式共享 4.0，SPDX: `CC-BY-NC-SA-4.0`）许可证：可以学习、修改、再分发（包括二次修改），但需注明作者、不能用于商业用途，衍生作品同样采用本许可证；商用需获得作者授权。APK 安装包在 Releases 页面免费下载。

The source is public under the CC BY-NC-SA 4.0 license (Attribution–NonCommercial–ShareAlike 4.0, SPDX: `CC-BY-NC-SA-4.0`): you may study, modify, and redistribute it (including derivative works) with attribution, for non-commercial purposes only, and derivative works must be shared under the same license — commercial use requires the author's permission. APK packages are freely available on the Releases page.

**Q: 数据存储在哪里？| Where is my data stored?**

所有数据存储在你的设备本地，不经过任何服务器；备份文件也只保存到你选择的位置。

All data is stored locally on your device with no server involved; backup files only go where you choose to save them.

**Q: 微简收费吗？| Is Weijian paid?**

不收费。微简永久免费，没有付费档位、没有激活码、不需要注册账号，所有功能在本地直接可用。

No. Weijian is free forever: there is no paid tier, no activation code, and no account registration. Every feature is unlocked locally.

**Q: 需要联网才能用吗？| Does it work offline?**

完全离线可用。联网只用于检查与下载新版本，且在你同意隐私政策之后才会发生。

Fully usable offline. Network access is only used for update checks and downloads, and only after you agree to the privacy policy.

**Q: 微简会联网检查更新吗？| Does Weijian check for updates over the network?**

会，但很克制：只有在你同意隐私政策之后才会联网，启动时最多每 24 小时查一次官网的版本配置文件，只读取版本号、更新说明和更新包的 SHA-256 校验值。发现新版本时，你可以点「立即更新」在应用内下载——App 会先校验 SHA-256，校验通过后交给**系统安装器**，由你确认安装；App 自身不执行任何下载下来的代码。也可以在「设置 → 检查更新」手动检查。

It does, but very conservatively: only after you agree to the privacy policy, at most once every 24 hours on launch, and it only reads the version number, release notes, and the update package's SHA-256 checksum. When a new version is found you can tap "Update now" to download it in-app — the app verifies the SHA-256 first, then hands the package to the **system installer** for your confirmation; the app itself never executes downloaded code. You can also trigger it manually from Settings → Check for Update.

**Q: 支持哪些语言？| What languages are supported?**

中文、英文、法文三种语言完整本地化。

Chinese, English, and French are fully localized.

---

## 路线图 | Roadmap

- [x] 应用图标适配（自适应图标 + monochrome）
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
| OkHttp | 4.12.0 | HTTP client (update check) |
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

本项目采用 [CC BY-NC-SA 4.0](LICENSE) 许可证（署名—非商业性使用—相同方式共享 4.0，SPDX: `CC-BY-NC-SA-4.0`）：可以学习、修改、再分发（包括二次修改），但需注明作者、不得用于商业用途，衍生作品同样采用本许可证；商用需获得作者授权（联系：tourisain@163.com）。

Licensed under [CC BY-NC-SA 4.0](LICENSE) (Attribution–NonCommercial–ShareAlike 4.0, SPDX: `CC-BY-NC-SA-4.0`): you may study, modify, and redistribute this software (including derivative works) with attribution, for non-commercial purposes only, and derivative works must be shared under the same license. Commercial use requires the author's permission (contact: tourisain@163.com).

版权所有 © 2024-2026 Tourisain.

Copyright © 2024-2026 Tourisain.

---

<div align="center">

**[⬇ 下载最新版本 | Download Latest Release](https://github.com/tourisain/weijian/releases/latest)**

**⭐ 如果微简对你有帮助，请给个 Star | If Weijian helps you, please give it a Star ⭐**

</div>
