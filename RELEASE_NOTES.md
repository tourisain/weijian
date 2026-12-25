# 更新日志 | Changelog

本文档记录微简 (Weijian) 的版本更新历史。每个版本包含中文和英文说明。

This document records the version history of Weijian. Each version includes both Chinese and English notes.

---

## v2.0.613 (2026-11-29)

### 中文

- **首页左边缘右滑打开侧边栏**：不用再点左下角按钮，从屏幕左边缘向右滑动即可打开空间侧边栏
- **笔记本内新建笔记**：进入笔记本后，空态与列表底部都提供「新建笔记」按钮，新笔记直接归入当前笔记本
- **开屏图标停留缩短**：开屏动画中图标停留时间减少三分之一，进入首页更快
- **去掉多余提示与入口**：空态不再显示「点右下角 + 写下第一条」；笔记本列表移除「外观定制」入口按钮
- **设置页更紧凑**：按钮之间的间隙收紧，一屏能看更多选项

### English

- **Swipe from the left edge to open the drawer**: no need to tap the bottom-left button — swipe right from the left edge of the home screen to open the space drawer
- **New note inside a notebook**: once inside a notebook, both the empty state and the end of the list offer a "New note" button that creates the note in the current notebook
- **Shorter splash hold**: the icon stays on the splash screen for one third less time, so you reach the home screen sooner
- **Less clutter**: the empty-state hint "tap + at the bottom right to write your first note" is gone; the "Appearance" entry is removed from the notebook list
- **Tighter settings page**: smaller gaps between buttons so more options fit on one screen

## v2.0.612 (2026-11-21)

### 中文

- **格式无限叠加**：同一段文字可以任意叠加斜体、粗体、下划线、删除线——先斜体再加粗不再失败，每层格式都能单独开关、逐层拆除
- **不选文字也能整篇加格式**：没选中内容时点加粗/斜体/标题等按钮，直接作用于整篇正文（逐行只包文字，不破坏 # 标题、- 列表结构；代码块和表格自动跳过）；代码块、分割线、表格、链接仍按光标位置插入
- **星号标记渲染重做**：`***粗斜***`、跨行粗体等都能正确显示为粗体+斜体，标记字符透明，不再出现字面量星号

### English

- **Formats stack without limits**: apply italic, bold, underline and strikethrough to the same text in any order — bolding after italic no longer fails, and each layer toggles off on its own
- **No selection? The button formats the whole note**: tapping a format button without selecting text applies it to the entire body (each line wraps only its content so # headings and - lists stay intact; code blocks and tables are skipped). Code, divider, table and link still insert at the cursor
- **Star-markdown rendering rebuilt**: `***bold italic***` and bold spanning multiple lines now render correctly as styled text, with markers shown transparent instead of literal asterisks

## v2.0.611 (2026-11-21)

### 中文

- **图标横过来了**：桌面图标的墨色笔势由竖排改横排（按从左到右的书写顺序），开屏扫描动画同步改成从左往右扫
- **编辑页工具栏补全并修复**：格式面板找回丢失的「标题 / 列表 / 分割线」三个入口；撤销旁新增重做按钮；插链接不再吞掉选中的文字；待办勾选对多行选区整段生效、不再叠出双标记；分割线后面接着打字不会把线改坏
- **格式状态看得见**：待办、删除线按钮在光标已带该格式时高亮，格式面板标题旁显示当前字号

### English

- **Icon turned horizontal**: the ink brush mark on the home-screen icon now reads left-to-right instead of top-to-bottom, and the splash sweep follows the same direction
- **Editor toolbar completed and fixed**: the format sheet regains the missing Heading / List / Divider entries; a Redo button now sits next to Undo; inserting a link keeps the text you selected; checklist toggles apply to every selected line without stacking markers; typing right after a divider no longer breaks it
- **Format state is visible**: the checklist and strikethrough buttons light up when the cursor already carries that format, and the format sheet shows the current font size

## v2.0.610 (2026-11-19)

### 中文

- **换新图标**：米白宣纸底 + 竖排墨色笔势，底色取新图原色，桌面图标与开屏纸面一起换
- **开屏动画同步重做**：旧的 7 段手描路径是按旧字形定位的，与新字形只有 6% 重合；改为墨线自上而下扫过字形、笔尖随行，字形再换动画也对得上

### English

- **New app icon**: off-white rice-paper background with a vertical ink brush mark; the base color now comes from the new artwork, so the home-screen icon and the splash paper change together
- **Splash animation rebuilt to match**: the old hand-tuned 7-segment stroke paths belonged to the old glyph (only 6% overlap with the new one); it is now an ink line sweeping down the glyph with a leading brush tip, so it stays correct whatever the glyph is

## v2.0.609 (2026-11-17)

### 中文

- **导出 PDF 不再吞内容**：以前只排一页，超过一页的正文被省略号悄悄截掉；现在按页容量自动分页（首页带标题，后续页接排），多长的笔记都完整
- **编辑器格式按钮改成开关**：再点一次标题/列表/引用/加粗即取消，不再得到 "# # 标题" 或 "****"；待办也认大写 X
- **回顾面板字数不再被摘要截断**：今日/总字数与阅读时长改用全量字数，长笔记的统计从 120 字封顶变成真实值
- **手写三处数据安全**：新画一笔后重做不再覆盖刚画的笔；「清除全部」可从重做找回；撤销快照加上限

### English

- **PDF export no longer drops content**: it used to lay out a single page and quietly ellipsize the rest; it now paginates automatically (title on the first page, flow continues after), so notes of any length export in full
- **Editor format buttons are now toggles**: tapping heading/list/quote/bold again removes the formatting instead of producing "# # heading" or "****"; checkboxes also recognize uppercase X
- **Word counts in the Review panel are no longer cut off by the summary**: today/total counts and reading time now use the full word count instead of a 120-character cap
- **Three handwriting data-safety fixes**: drawing a new stroke invalidates redo (no more overwriting fresh strokes), "Clear all" can be recovered from redo, and undo snapshots are capped
## v2.0.608 (2026-11-17)

### 中文

- **编辑页每敲一个字少做三趟全文扫描**：大纲与字数合成一次行扫描（正文不再被拆成子串列表），封面图片改成打开封面面板时才找 —— 长笔记打字不再一顿一顿
- **预览不再反复编译正则**：行内公式与代码高亮的正则从循环体提到文件常量，预览一篇带代码块的长文不再触发上千次正则编译
- **内存用完就放**：关闭编辑页时主动清掉 Markdown 渲染缓存，不再攥着上一篇的正文；超长正文也不再进缓存
- **预览态点勾选框不再重建全文**：改一行只重拼那一行

### English

- **The editor scans the document once per keystroke instead of three times**: the outline and the word count now share a single line-by-line pass (the text is no longer split into a list of substrings), and cover images are only looked up when the cover sheet opens — typing in long notes no longer stutters
- **No more regex recompiling in the preview**: the inline-formula and code-highlighting patterns moved out of the loop into file-level constants, so previewing a long note with a code block no longer triggers thousands of pattern compilations
- **Memory is released as soon as it's done**: closing the editor now clears the Markdown render cache instead of holding on to the previous note, and very long documents no longer enter the cache at all
- **Ticking a checkbox in preview no longer rebuilds the whole document**: only the changed line is reassembled

## v2.0.607 (2026-11-16)

### 中文

- **删掉系统默认的图标开屏动画**：Android 12+ 启动时原本会先闪一下默认应用图标，现在只留一块纸白底，直接接上我们的书写动画 —— 两段开屏合成一段，不再重复
- **书写动画放慢**：从 1.6 秒延到 2.6 秒，写完停 0.5 秒再淡出，整段约 3.5 秒，一笔一划看得清

### English

- **Removed the default system icon splash**: on Android 12+ the launcher used to flash the app icon first — now it's just a blank paper background that flows straight into our writing animation, so there's one splash instead of two
- **The writing animation is slower**: extended from 1.6s to 2.6s, holds half a second at the end, and fades out — about 3.5 seconds in total, enough to follow every stroke

## v2.0.606 (2026-11-16)

### 中文

- **修掉开屏动画不动的 bug**：遮罩原先写在 `drawWithContent` 里，那里的混合模式不作用于已画出的图 —— 真机上字会整张显示，看起来就是一张固定图标。现在改成「字形与遮罩同处一个离屏层 + 独立 Canvas 画遮罩」，笔迹会真正一笔一笔长出来
- **开屏动画可预览**：完整书写过程做成了视频与动图（纸面上一笔签名，从起笔到长拖尾）

### English

- **Fixed the splash animation showing a static icon**: the mask used to live inside `drawWithContent`, where the blend mode doesn't apply to what was already drawn — on device the whole glyph showed at once. Now the glyph and its mask share one offscreen layer with the mask drawn in its own Canvas, so the strokes really grow one by one
- **The animation is now previewable**: the full writing sequence ships as a video and an animated GIF (one signature on paper, from the first stroke to the long trailing flourish)

## v2.0.605 (2026-11-16)

### 中文

- **开屏变成真正的一笔一划**：笔尖沿 7 段笔势路径依次描过 —— 先写「微」，再连笔到「简」，最后拖出长尾，每一段都看得见笔在长
- **开屏画面里只剩图标**：去掉「微简」标题和副标题，整屏就是纸上一笔签名

### English

- **The splash screen is now written stroke by stroke**: a brush follows seven stroke paths — 微 first, then the connecting sweep into 简, and finally the long trailing flourish; you can watch each stroke grow
- **Only the icon is left on the splash screen**: the title and subtitle are gone — the screen is just one signature on paper

## v2.0.604 (2026-11-16)

### 中文

- **修掉开屏动画写完瞬间的崩溃**：笔迹进度到 100% 时路径索引越界，会在每次启动时抛异常 —— 现在夹到最后一个点
- **图标与开屏动画同步微调**：字形显影按「微 → 简 → 拖尾」三段推进

### English

- **Fixed a crash at the end of the splash animation**: the stroke index went out of bounds at 100% progress and threw on every launch — it's now clamped to the last point
- **Icon and splash timing refined**: the signature reveals in three stages — 微, then 简, then the trailing flourish

## v2.0.603 (2026-11-16)

### 中文

- **新图标上线**：桌面图标换成「宣纸底 + 墨色连笔签名」—— 两个字一笔连下来，末尾拖一条长尾，像纸上签名
- **开屏会「写字」了**：启动时笔尖沿笔势推进，把「微简」两个字一笔写出来，而不是直接显示一张图
- **图标底色可随时换**：底色是独立的一层，换深底或换纸色都只改一处，桌面图标和开屏一起变

### English

- **New app icon**: a brush signature of the two characters joined by one continuous stroke on warm rice-paper cream — with a long trailing flourish
- **The splash screen now writes**: a brush tip travels along the stroke path and writes 「微简」 stroke by stroke on launch, instead of just showing a static image
- **The icon background is swappable**: it lives in its own layer, so switching to a darker or paper tone changes the launcher icon and the splash together

## v2.0.602 (2026-11-11)

### 中文

- **编辑页顶栏减一枚按钮**：搜索和「⋯」之间那枚「收起顶栏」的齿轮删掉了 —— 想专心写字，用「⋯」菜单里的专注模式就够了
- **图片和录音能删了**：笔记里的图片卡片、录音卡片右下角多了删除按钮；删了以后存的文件也一起清掉，不再白占空间
- **更稳更快**：选大图不再卡顿（复制挪到后台线程）；复制失败会提示重试而不是没反应；两次选同名图片不会再互相覆盖；长笔记的撤销历史加了内存上限

### English

- **One less button in the editor top bar**: the "hide toolbar" gear between search and the ⋯ menu is gone — focus mode in the ⋯ menu already does it better
- **Images and voice recordings can be deleted**: image and audio cards now show a delete button, and deleting also removes the stored file so it stops taking up space
- **Smoother and sturdier**: picking a large image no longer stutters (the copy now runs off the main thread), copy failures show a retry message instead of nothing, two same-named images no longer overwrite each other, and undo history is memory-capped for long notes

## v2.0.601 (2026-11-09)

### 中文

- **新图标上线**：桌面图标换成手写艺术体的「微简」二字 —— 藏青底、米白字，Android 13 的主题图标也跟着一起换
- **每天第一次进 App 会自动查一次更新**：按**自然日**算 —— 昨晚查过、今早再进来仍算今天第一次；断网时不占用今天的额度，下次进来还会再试
- **App 在后台放了一夜，第二天切回来也会查**：不再只在冷启动时才查
- **图标方案一共出了 40 版**：便签 / 线条 / 铅笔 / 墨笔 / 日历 / 书签 / 网格 / 手写笔触 … 最终选定「手写『微简』+ 藏青配色」

### English

- **New app icon**: the launcher icon is now a handwritten 「微简」 in brush calligraphy — deep navy background, paper-white strokes; Android 13 themed icons follow
- **The app now checks for updates on the first entry each day**: counted by **calendar day** — if it checked last night, this morning still counts as today's first check, and a failed check (offline) doesn't burn today's check, so it retries next time you open the app
- **Bringing the app back from the background after a night also triggers the check**, not just a cold start
- **40 icon directions were explored**: note page / text lines / pencil / ink / calendar / bookmark / grid / handwritten strokes … the winner is "handwritten 微简" in navy
## v2.0.600 (2026-11-09)

### 中文

- **笔记本能换颜色了**：点笔记本右边的「⋯」进设置，名字和名字左边那个色点一起改 —— 12 色可选，侧边栏里那个点也跟着变
- **编辑页顶栏多了一枚齿轮**：点它把顶栏收起来，正文留白更大；收起后底栏会出现同一枚齿轮把它点回来，旁边还留着返回箭头，不会把人困在编辑器里
- **工具栏的「语音」「图片」真能用了**：语音录给当前正在写的这篇笔记，图片存进这篇笔记的附件
- **顺手修好一个坏掉的功能**：菜单里的「封面」之前点了没反应 —— 有一行代码被注释吞掉了，现在封面能正常设
- **手写页改成最简白板**：底部只剩「笔的颜色」和「橡皮擦」两枚按钮，粗细点、五个常用色、横滑色板都收了；点「笔的颜色」仍能挑 17 色 + 自定义取色

### English

- **Notebooks can be recolored now**: tap "⋯" next to a notebook to rename it and recolor the dot left of its name — 12 colors, and the dot in the side drawer follows
- **The editor's top bar has a gear now**: tap it to hide the top bar and get more room for the text; when it is hidden the same gear shows up in the bottom bar to bring it back, next to a back arrow so you're never stuck
- **The toolbar's "Voice" and "Image" really work now**: voice is recorded into the note you're writing, images are stored as that note's attachments
- **Fixed a broken feature along the way**: "Cover" in the ⋯ menu did nothing — a line of code had been swallowed by a comment; covers can be set again
- **The handwriting page is now a plain whiteboard**: the bottom bar keeps just two buttons — pen color and eraser; the width dots, the five quick colors and the scrolling palette are gone. "Pen color" still opens a 17-color palette plus custom color
## v2.0.599 (2026-11-09)

### 中文

- **侧边栏又瘦了一圈**：「关系图」和「按属性筛选」两个入口都撤了 —— 关系图还能从命令面板（Ctrl+K）进去，不算丢功能
- **编辑页的「属性」按钮也删了**：属性面板整个下线；你笔记里已经写好的属性数据还留着，备份也不受影响
- **「设置提醒」能自己挑时间了**：多了一行「自定义时间…」，先选日期再选时间，跟日历应用一个路数
- **私密笔记每次进去都要重新输密码**：以前验证过一次就一直开着，现在每次点进去都得再输一遍
- **顺手修了个念错的提示**：附件列表里删除按钮的无障碍文案之前写的是「删除属性」，现在是「删除附件」

### English

- **The side drawer is leaner again**: the "Graph" and "Filter by property" entries are gone — the graph is still reachable from the command palette (Ctrl+K), so nothing is actually lost
- **The "Properties" button in the editor is gone too**: the properties panel is retired; properties already on your notes are kept, and backups are unaffected
- **"Set reminder" can now pick an exact time**: a new "Custom time…" row asks for the date and then the time, the way a calendar app does
- **Private notes ask for the password every time**: it used to stay unlocked for the rest of the session, now every entry asks again
- **Fixed a mislabeled hint**: the delete button in the attachment list announced itself as "Delete property"; it now says "Delete attachment"
## v2.0.598 (2026-11-08)

### 中文

- **编辑页最下面颜色统一了**：底部那块面板现在一直铺到屏幕底，导航栏那条不再露出另一种颜色
- **「⋯」菜单重新排过序**：常用的在前（专注 / 收藏 / 标签 / 封面 / 提醒 / 分享 / 历史 / 锁定），「删除」永远排最后 —— 误点少一点
- **「导出 Markdown」从菜单挪进分享面板**：想存成 .md 文件，在分享面板里选「导出 Markdown 文件」
- **底部工具栏换成四个更常用的**：待办清单 / 删除线 / 语音 / 图片；粗体、斜体、下划线、链接收进「格式」面板
- **格式面板瘦身**：去掉标题与列表，现在只剩粗 / 斜 / 下划 / 链接 / 引用 / 代码块 / 表格 / 字号加减
- **顺手统一了系统底色**：冷启动开屏与系统栏还留着旧版「杂志馆」的暖象牙 / 暖黑，跟现在的纸白不是一回事，现在统一了

### English

- **The bottom of the editor is one consistent color now**: the bottom panel runs all the way to the screen edge, so the navigation-bar strip no longer shows a different shade
- **The ⋯ menu is reordered**: the everyday actions come first (focus / favorite / tags / cover / reminder / share / history / lock) and Delete is always last, so it is harder to hit by accident
- **"Export Markdown" moved from the menu into the share sheet**: to save a .md file, pick "Export Markdown file" there
- **The bottom toolbar now holds four more useful buttons**: to-do list / strikethrough / voice / image; bold, italic, underline and link moved into the Format sheet
- **The Format sheet is leaner**: heading and list are gone, leaving bold / italic / underline / link / quote / code block / table / font size
- **System colors now match the app**: the cold-start splash and the system bars still carried the old warm-ivory palette instead of the paper white — that is unified now
## v2.0.596 (2026-11-08)

### 中文

- **首页顶栏取消了**：软件名、搜索、排序、设置都进了左侧空间抽屉，首页只剩内容
- **笔记本和回收站提到最上面**：首页顶部两枚快捷按钮，一按就到，不用先开抽屉
- **「记点什么…」那条也撤了**：新建笔记走列表底部的「新建笔记」，或命令面板（Ctrl+N）
- **左下角多了一个抽屉按钮**：原来的菜单按钮挪到左下角，点它开空间抽屉

### English

- **The home top bar is gone**: the app name, search, sort and settings all moved into the side drawer — the home page is only content now
- **Notebooks and Trash moved to the top**: two shortcut buttons at the top of the home page, one tap away
- **The "Capture a thought…" bar is gone**: create a note from the "New note" row at the bottom of the list, or the command palette (Ctrl+N)
- **A drawer button at the bottom left**: the menu button moved there
## v2.0.595 (2026-11-08)

### 中文

- **首页顶部那条「好久没备份了」不再挡路**：横幅整个删掉了 —— 备份多久没做，备份页里照旧写着「上次自动备份：3 天前」
- **顶栏干净了**：软件名和搜索按钮都撤了；搜索挪进左侧空间抽屉（原来抽屉里那个搜索图标点了没反应，现在它真能搜）
- **右下角的新建按钮删掉**：列表底部本来就有「新建笔记」那一行，顶部还有快速记录条，入口不缺
- **设置里的条目跟侧边栏一样紧凑**：图标变小、行距收紧、分组之间也不再隔那么远

### English

- **The "you haven't backed up in a while" strip is gone from the home page**: the banner is removed — the backup page still tells you when you last backed up ("Last auto backup: 3 days ago")
- **A cleaner top bar**: the app name and the search button are gone; search moved into the side drawer (that drawer button used to do nothing — now it really searches)
- **The new-note button at the bottom right is gone**: the list already ends with a "New note" row, plus a quick-capture bar at the top
- **Settings rows are as tight as the side drawer**: smaller icons, tighter rows, and the groups aren't spaced so far apart
## v2.0.594 (2026-11-08)

### 中文

- **修好了「外观定制改了没反应」**：在笔记本页面改卡片风格，笔记本列表当场就跟着变 —— 以前卡片风格只作用在笔记行，笔记本那一屏看着毫无动静
- **没有笔记本时也能进外观定制**：新用户打开笔记本页是空的，入口以前根本不显示，现在空状态里也有
- **修好了「加了封面看不见」**：封面之前其实写进数据库了，但界面还拿着打开笔记时的那份旧数据，所以一直没显示；现在封面立刻出现
- **紧凑 / 极简风格现在真的会藏掉日期那一行**：这个开关之前漏接了

### English

- **Appearance customization now reacts**: change the card style on the Notebooks page and the notebook rows change right there — before, the card style only touched note rows, so that screen looked unchanged
- **Appearance is reachable with no notebooks yet**: a fresh install opens the Notebooks page empty, and the entry used to be missing there
- **Adding a cover now shows up**: the cover was written to the database, but the screen still held the note it loaded when you opened it — so it stayed invisible. It shows up now
- **Compact / Minimal now really hide the meta line**: that toggle was never wired up
## v2.0.593 (2026-11-08)

### 中文

- **卡片可以换样子了**：笔记本页面底部新增「外观定制」—— 8 种卡片风格（经典 / 紧凑 / 杂志 / 极简 / 画廊 / 便签 / 手账 / 心情色）、8 种详情页样式、48 个主题色、封面放哪，都能自己挑
- **主题色跟着走**：换色系后整个 App 的强调色（选中态、主操作、列表色条）一起变；默认还是那个藏青
- **封面位置自己定**：只在详情页顶部、只在列表缩略图、两处都显示，或者干脆不显示
- **外观设置存在本机**：跟着备份一起走，换设备也在

### English

- **Cards can look different now**: an "Appearance" entry at the bottom of the Notebooks page — 8 card styles, 8 detail styles, 48 accent colors, and where the cover shows
- **The accent color follows your pick**: choosing a color changes the whole app's accent (selection, primary actions, list color bars). Navy is still the default
- **Choose where the cover goes**: detail page only, list thumbnail only, both, or hidden
- **Appearance settings live on your device**: they travel with your backups
## v2.0.592 (2026-11-08)

### 中文

- **笔记可以配封面了**：编辑页「⋯」菜单里选「封面」，从相册挑一张，或者直接用正文里已经有的图片；封面显示在标题上方，列表里也带一张小缩略图，一眼能认出是哪篇
- **不想有封面也能撤**：同一个入口里选「移除封面」，立刻回到原来的样子
- **回滚版本时封面跟着回来**：版本历史里存了封面，回滚到旧版本不会把封面弄丢
- **封面是纯数据**：存的是图片地址（不是二进制），跟着备份一起走，换设备也在

### English

- **Notes can have a cover now**: pick "Cover" from the ⋯ menu in the editor — choose a photo from the gallery, or reuse an image already in the note. The cover sits above the title, and the list shows a small thumbnail
- **Changed your mind? Remove it**: the same entry offers "Remove cover"
- **The cover comes back with version history**: rolling back to an older version keeps the cover
- **The cover is plain data**: it stores an image address, not binary blobs, so it travels with your backups
## v2.0.591 (2026-11-08)

### 中文

- **回顾页多了「连续记录」**：今天还没写不算断 —— 从昨天起算，写了今天就接上；中间断一天就归零
- **「那年今日」回来了**：往年同月同日写下的笔记直接列在回顾页里，点一下就进去
- **知道自己写了多少**：段落数、图片数、预计阅读时长（按每分钟 300 字）跟字数一起摆出来
- **两份新文档**：Markdown 库选型实测（四个候选的 Kotlin / Compose 兼容硬数据 + 结论）、jotsy 全功能对标与批次表（61 项功能逐条对标）

### English

- **The review panel now tracks your streak**: a day without writing doesn't break it — the count runs from yesterday and picks up when you write today
- **On this day is back**: notes you wrote on this date in previous years sit right in the review panel — tap to open
- **Know how much you've written**: paragraphs, images and estimated reading time (at 300 words a minute) now sit next to the word count
- **Two new documents**: a measured Markdown library comparison (four candidates, with their Kotlin / Compose requirements) and a feature-by-feature mapping of jotsy with the batch plan

## v2.0.590 (2026-11-08)
### 中文

- **笔记列表里的摘要更准了**：正文里的转义符号、行内代码、表格单元格现在按 CommonMark 的标准规则处理 —— 比如写了「这是 \*字面量\*」，摘要里就显示成「这是 *字面量*」，不会再少一个星号
- **表格里的竖线不用再躲**：单元格里写 `a \| b`，摘要不会再把它拆成两格
- **Markdown 判定补了 13 条边界用例**：对照 CommonMark 规范把转义、行内代码、嵌套列表、空引用这些边界钉死，以后再动解析不会悄悄改坏
- **新写了四份产品文档**：组件评估（17 个候选逐个给结论）、方案对比（20 个候选 + 12 款同类产品）、富文本编辑器接入方案，以及**富文本可行性实测** —— 这一轮的实测发现：现成的富文本库打开一篇笔记再保存，会静默删掉引用、代码块、分隔线、表格、待办和二三级标题，所以这一版没有换编辑器，先把 Markdown 这层修扎实

### English

- **Note previews are more accurate**: escapes, inline code and table cells now follow the CommonMark rules — write "This is \*literal\*" and the preview shows "This is *literal*", star and all
- **Pipes inside a table cell stay put**: `a \| b` is no longer split into two cells
- **13 boundary cases added to the Markdown checks**: escapes, inline code, nested lists and empty quotes are pinned to the CommonMark spec
- **Four new product documents**: a component evaluation (17 candidates, one verdict each), an alternatives comparison (20 candidates plus 12 similar products), a rich-text integration plan, and **a rich-text feasibility study** — this round's measurement found that the off-the-shelf rich text editor silently drops quotes, code blocks, dividers, tables, to-dos and level 2–3 headings when you open a note and save it, so no editor swap shipped this time

## v2.0.589 (2026-11-08 · 未发布)

这一版做的是富文本编辑器接入。实测发现它打开笔记再保存会**静默删掉表格、待办、引用、代码块和二三级标题**，已撤回未发布；详细数据见 docs/product/2026-11-08-rich-text-feasibility.md。

## v2.0.588 (2026-11-07)

### 中文

- **搜索框直接长在编辑页顶栏上了**：以前点搜索会在顶栏下面另起一条，现在就在顶栏里展开 —— 找词时视线不用在正文和搜索框之间上下跑
- **搜到了直接按 ↓ 跳下一个**：外接键盘不用再伸手去够「下一个」按钮，↑ 跳上一个；用软键盘的照旧点按钮
- **第一次用搜索会告诉你这个手势**：输入框里提示「输入要找的词，按 ↓ 跳下一个」，只提示一次，之后不再打扰
- **底部工具栏不再像半截条了**：上下四角一样圆，左右也完全贴着屏幕边 —— 以前只有上面两角是圆的、两边还留着一道边距
- **返回终于分了两级**：在「收藏」「标签」「私密」里按返回，先回「全部笔记」；在设置、备份这类页面里返回，也落回「全部笔记」而不是停在刚才那个分段 —— 再按一次返回才退出软件
- **首页右下角按钮换了个干净的十字**：原来那个「带加号的文件」图标太具体，看不出是「新建」
- **顶栏右边的「⋯」菜单保留**：找词时也能直接分享、收藏、锁定，不用先退出搜索

### English

- **The search box now lives in the editor top bar**: it expands in place instead of opening a separate strip below — your eyes no longer travel between the text and the search field.
- **Press ↓ to jump to the next match** (↑ for the previous one) with a hardware keyboard; the on-screen buttons still work as before.
- **First-time hint**: the field tells you "Type to find, press ↓ for the next match" once, then never again.
- **The bottom toolbar is no longer half a bar**: all four corners are rounded now and it sits flush against the screen edges.
- **Back is two levels again**: from Favorites / Tags / Private, back returns to All Notes first; returning from Settings or Backup also lands on All Notes. Only then does back exit the app.
- **The home button is now a plain cross** — the old "file with a plus" icon did not read as "new note".
- **The ⋯ menu stays on the right**: share, favorite and lock are one tap away even while searching.

## v2.0.587 (2026-11-07)

### 中文

- **桌面上能直接看到最近写的笔记了**：新增「微简 · 最近」列表型小组件，把最近 5 篇笔记（标题 + 「今天 / 昨天 / 3 天前」）摆在桌面上，点某一条直接进那篇笔记，底部还有「新建笔记」；原来的「快速新建」卡片继续保留，两种用法各管一段
- **从别处迁过来终于有路了**：备份设置里新增「导入 Markdown」，可以选一个 .md 文件或一个 Markdown 目录 —— 导入前先给你看「会导入几篇、检出几个标签」，确认后才动手；**已有笔记一条都不会被覆盖**（默认是「合并」而不是「覆盖」），导入目录最多往下翻 3 层、单个文件超过 10MB 会跳过
- **搜索结果更准了**：以前搜多个词（比如「周报 会议」）只能整串匹配，结果几乎全靠创建时间排；现在按相关度排 —— 标题完全一样排最前，其次是标题开头、标题包含、正文包含，命中位置靠前的也算加分
- **知道自己多久没备份了**：备份页现在会写「上次自动备份：3 天前」（从没备份过就写「从未备份」）；超过 7 天没备份，首页顶部会出现一条细提示，点一下就能去备份 —— 不用等你想起来才去翻
- **「永久免费」写在了设置页**：微简永久免费 · 无订阅 · 无内购 · 无广告 —— 这不是广告位，是一句承诺
- **新写了三份产品文档**：第二版产品需求文档（新增 R14–R20 七条需求）、同类产品对标调研（应用宝 11 款 + App Store 13 款实测评分下载量，GitHub 5 个新仓库源码核实）、改进计划（B56–B60 五个批次的落点与验收）

### English

- **Recent notes now live on the home screen**: a new list widget "Weijian · Recent" shows your 5 latest notes (title plus "today / yesterday / 3 days ago"). Tap a row to open that note directly; a "New note" row sits at the bottom. The original quick-capture card stays.
- **A real path to migrate in**: Backup settings gains "Import Markdown". Pick a .md file or a Markdown folder, see a preview first (how many notes, how many tags), then confirm. **Existing notes are never overwritten** — import merges instead of replacing. Directory scan stops at 3 levels; files over 10MB are skipped.
- **Search results rank by relevance**: multi-word queries (e.g. "周报 会议") used to fall back to creation order. Now an exact title match ranks first, then title prefix, title contains, body contains, with a bonus for earlier matches.
- **Know how long since your last backup**: the backup page now shows "Last auto backup: 3 days ago" (or "never"). After 7 days without one, a slim banner appears at the top of the home screen — tap it to back up.
- **"Free forever" is now visible**: Weijian is free forever — no subscription, no in-app purchases, no ads. Written in settings.
- **Three new product documents**: PRD v2 (requirements R14–R20), competitive research (11 apps on Tencent MyApp and 13 on the App Store, plus source-level review of 5 new GitHub repos), and the improvement plan (batches B56–B60 with acceptance criteria).

## v2.0.586 (2026-11-07)

### 中文

- **暗色模式终于看得清了**：此前深色下「新建」按钮是浅蓝底配白图标，对比度只有 1.9:1，远低于无障碍标准；现在改成深色图标，并把这条规则沉淀成一个颜色令牌，以后不会再有人写错
- **平板不再白占半屏**：平板第三栏过去只有孤零零一个「Notes」字样，现在换成图标、引导语和「新建笔记」按钮，空着的半屏终于能用了
- **旋转不再丢编辑器**：平板旋转或折叠屏展开后，正在编辑的笔记不会自己关掉
- **中屏也有双栏了**：600–839dp 宽的设备（横屏手机、小平板）在列表页也是左边列表、右边详情，不再是单栏
- **分享方式收进一个弹层**：点「分享」会弹出底部弹层，可以选「图片便签 / Markdown 文本 / 纯文本」—— 此前只能分享图片和 PDF，文本分享是全新的；选 Markdown 时会带上 Markdown 专用的类型标记，收件方能认出来
- **别的 App 现在可以直接让微简新建笔记**：新增对外的新建笔记入口，自动化工具和其他 App 都能触发
- **拼拼音时不会被工具栏打断**：插入引用、重做、切换样式、插链接这四个动作，在拼音候选还没上屏时会先让一步，不会把候选字抹掉
- **分享内容进来时不再抢走编辑器**：从别的 App 分享文字进微简，如果正在编辑，笔记会先存好但不切走
- **命令面板会按相关度排序**：搜「s」时「设置」会排到最前（以前它固定排在最后一位），搜「note」时「新建笔记」也排在最前
- **编辑页底部整齐了**：格式工具栏和下方的字数信息栏现在在**同一块面板**里，中间一条细线隔开 —— 以前是两条各自独立的全宽条，左右对不齐，看着散
- **「格式」面板不再是一堵墙**：从 11 格四行精简成 9 格整齐的 3×3，右上角多了明确的关闭按钮（以前只能靠下滑或点外面才知道能退）；字号两格改成「A−/A+」，朗读时仍读完整文案
- **撤销挪到顶栏了**：撤销是高频动作，和搜索、大纲放一起更顺手（以前埋在格式面板里，要翻两层才够得着）
- **手写页的画笔栏也理顺了**：颜色和工具分成两组、中间加一条分隔，不再混成一长条；所有按钮从 36dp 提到 **44dp**（以前低于无障碍标准的最小触摸目标，点不准）；橡皮擦不再竖着排字，跟其它按钮一样齐
- **调色盘从 20 色收到 12 色**：原先 20 个色块加三条滑块一屏塞不下，得上下翻；现在 12 个常用色一屏看完，想要精确色值再点「更多颜色」展开
- **新写了三份产品文档**：产品需求文档（PRD）、改进计划（把每个改动项拆成可执行的批次）、同类产品对标调研（GitHub 开源 + 国内外应用商店实测数据）
- **列表里能直接看正文了**：长笔记不再只有一行摘要，点「展开」就能在列表里看完，不用进编辑器；展开状态会记住
- **新增「回顾」**：空间栏里多了一个回顾入口，看今天 / 近 7 天 / 近 30 天各写了多少字，下面列出最近的记录 —— 让旧笔记重新有用
- **正文里的 #标签会自动进标签栏**：写「#项目」这样的标签，失焦后它就出现在标签页里（只会增加，不会偷偷删掉你写过的字）
- **Ctrl+Z 终于撤销的是刚输入的字**：以前在正文里按 Ctrl+Z 撤的是整篇笔记；现在撤销/重做让位给输入框，拼音候选没上屏时所有快捷键也让位
- **导出 PDF 可以选纸型和内容密度**：A4 或 Letter，紧凑 / 常规 / 宽松三档密度
- **平板上设置页不再一行字跑满屏**：设置、备份、隐私、语言这些独立页面在宽屏上收成中间一栏（不超过 720dp），好读得多
- **看得见「恢复前安全备份」**：备份页现在会告诉你「每次恢复前都会先自动备份一份」，并显示当前有几份 —— 数据不丢这个承诺，做成了看得见的东西

### English

- **Dark mode is finally readable**: the new-note button used to be light blue with a white icon — about 1.9:1, well below the accessibility bar; the icon is dark now, and the rule lives in a single color token so it can't be got wrong again
- **No more half-empty tablet**: the third pane used to show a lone "Notes" label; it now shows an icon, a hint and a "New note" button
- **Rotation no longer closes the editor**: rotating a tablet or unfolding a foldable keeps the note you're editing open
- **Medium screens get two panes too**: on 600–839dp devices (a phone in landscape, a small tablet) the list page is now list-left, detail-right instead of single-column
- **Share options live in one sheet**: tapping "Share" opens a bottom sheet with "Image sticker / Markdown text / Plain text" — before you could only share an image or a PDF, text sharing is brand new
- **Other apps can now create a note in Weijian**: a new external create-note entry point lets automation tools and other apps trigger it
- **The toolbar no longer interrupts you while typing pinyin**: inserting a reference, redo, toggling a style and inserting a link all wait for the IME candidate to land instead of wiping it
- **Incoming shares no longer steal the editor**: sharing text into Weijian while you're writing saves the note but leaves your current edit alone

---

## v2.0.581 (2026-11-07)

### 中文

- **笔记终于能打标签了**：编辑器「⋯」菜单新增「标签」—— 底部抽屉里输入标签名就能加，可以一次写多个（用逗号分隔），已有的标签会按使用次数排在下面一点就中；填了重复的标签会当场提示「已存在」，不会静默吞掉
- **标签能改名了**：标签列表每行多了一个铅笔图标，改名会同步改掉所有笔记上的这个标签 —— 此前这个功能写好了却没入口，等于一直是死的
- **备份版本不对会挡下来**：如果备份文件来自更新版本的微简，现在会明确提示「版本更高，请先升级」再让你恢复 —— 此前会照单全收，然后把新版本才有的字段悄悄丢掉
- **标签的处理收成一处**：解析、去重、清洗标签的逻辑此前散在 5 个地方各写一遍，现在统一到一个纯函数里，行为一致，也能单测

### English

- **You can finally tag a note**: the editor's "⋯" menu now has "Tags" — a bottom sheet where you type a tag name to add it, you can write several at once (comma separated), and existing tags are listed by how often you use them; typing a duplicate tells you right away instead of silently doing nothing
- **Tags can be renamed**: every tag row now has a pencil icon, and renaming updates that tag on all notes — the feature existed but had no entry point, so it was effectively dead
- **Mismatched backup versions are now blocked**: if a backup comes from a newer Weijian, you get a clear "version is higher, please update first" instead of a restore that quietly drops the newer fields
- **Tag handling lives in one place**: parsing, de-duplicating and cleaning tags was written five different ways; it is now a single pure function that behaves consistently and can be unit tested

---

## v2.0.578 (2026-11-07)

### 中文

- **侧边栏的标签能删了**：点标签会列出这个标签下的全部笔记，每行末尾有垃圾桶；删除前会二次确认，并说明「它会从所有笔记上移除」
- **备份终于看得见了**：设置 → 备份里现在有一份**备份列表**，每份都能恢复或删除 —— 此前备份只进不出，你根本看不到自己备份过什么、也没法恢复
- **备份能带走了**：新增「导出备份文件」把加密备份存到手机或云盘，新增「从文件恢复」在换设备后导回来
- **导出更安全**：导出到设备上的备份用**隐私密码加密**；还没设隐私密码时会先让你去设置 —— 不让私密笔记以明文落到 App 之外
- **关隐私密码现在要验密码**：以前随便输什么都能把隐私锁关掉，现在必须输入正确密码
- **自动备份也加密了**：定时自动备份此前存的是未加密文件，现在和手动备份一样用隐私密码加密
- **收藏终于能看见了**：在编辑器点♥收藏后，「收藏」里立刻能看到这篇笔记 —— 此前收藏列表从不刷新，收藏完切过去还是空的
- **私密笔记分段也能看了**：「私密」分段现在会拉取最新的私密笔记列表，锁一篇笔记后立刻能看到
- **模板精简了**：22 个模板砍到 14 个高频场景，并加了搜索框，按名字、描述或分类都能筛
- **返回键不再直接退出**：在任何二级页面按返回，都会先回到首页（设置、备份、隐私密码、标签详情页都一样）；在首页再按才会弹「确认退出」

### English

- **Sidebar tags can be deleted now**: tapping a tag lists every note under it, with a trash button on each row; a confirmation spells out the effect ("it will be removed from all notes")
- **Backups are finally visible**: Settings → Backup now lists your **backups**, and each one can be restored or deleted — previously backups were write-only, so you could neither see what you had backed up nor restore it
- **Backups can travel now**: "Export backup file" saves an encrypted backup to your phone or cloud drive, and "Restore from file" brings it back on another device
- **Safer exports**: exported backup files are **encrypted with your privacy password**; without one you're asked to set it first, so private notes never land outside the app unencrypted
- **Disabling the privacy password now asks for it**: any input used to turn the lock off — the correct password is now required
- **Automatic backups are encrypted too**: scheduled backups were stored unencrypted, now they use the privacy password just like manual ones
- **Favorites are finally visible**: tapping ♥ in the editor makes the note appear in "Favorites" right away — the list never refreshed before, so favorites looked empty
- **The private segment updates too**: "Private" now pulls the latest locked notes, so a note you lock shows up immediately
- **Templates slimmed down**: 22 templates reduced to 14 high-frequency ones, plus a search box that filters by name, description or category
- **Back no longer quits straight from a subpage**: pressing back on any secondary page returns to the home page first (Settings, Backup, Privacy password and the tag detail page included); pressing it again on the home page is what asks "Confirm exit"

---

## v2.0.576 (2026-11-07)

### 中文

- **搜不到的时候，现在搜得到了**：标题支持**前缀匹配**（搜「会议」能找到「会议纪要」）和**错一个字**的容错（拼音输入法选错字很常见，「周会记要」也能找到「周会纪要」）；正文仍按精确匹配，避免拖慢搜索
- **提醒终于能设了**：编辑器「⋯」菜单里新增「设置提醒」，可选 1 分钟后 / 1 小时后 / 今晚 20:00 / 明天 9:00，也能随时清除 —— 此前提醒功能**没有任何入口**，等于一直是关着的
- **提醒可以「稍后提醒」了**：通知上多了两个按钮 ——「稍后 10 分钟」和「明天 9:00」，点一下就重新排期，不用进 App
- **新增「导出为目录」**：可以把全部笔记导出成一个文件夹 —— 文件夹层级对应笔记本层级，每篇笔记一个 .md 文件（带 frontmatter），导出的文件能用任何编辑器继续写；同名笔记会自动加序号

### English

- **Now you find what you couldn't**: titles match by **prefix** (searching "会议" finds "会议纪要") and tolerate **one wrong character** (pinyin input picks the wrong character all the time, so "周会记要" still finds "周会纪要"); body text stays exact-match so search stays fast
- **Reminders can finally be set**: the editor's "⋯" menu now has "Set reminder" — 1 minute / 1 hour / tonight 8:00 / tomorrow 9:00, and it can be cleared again. Reminders previously had **no entry point at all**, so the feature was effectively switched off
- **Reminders can now be snoozed**: the notification carries two buttons — "In 10 minutes" and "Tomorrow 9:00". One tap reschedules it, without opening the app
- **New "Export as folder"**: export all notes into a directory where **folders mirror your notebooks and each note becomes a .md file** (with frontmatter) you can keep editing in any editor; same-titled notes get a number suffix so they never overwrite each other

---

## v2.0.575 (2026-11-07)

### 中文

- **提醒终于能设了**：编辑器「⋯」菜单里新增「设置提醒」，可选 1 分钟后 / 1 小时后 / 今晚 20:00 / 明天 9:00，也能随时清除 —— 此前提醒功能**没有任何入口**，等于一直是关着的
- **提醒可以「稍后提醒」了**：通知上多了两个按钮 ——「稍后 10 分钟」和「明天 9:00」，点一下就重新排期，不用进 App
- **新增「导出为目录」**：可以把全部笔记导出成一个文件夹 —— 文件夹层级对应笔记本层级，每篇笔记一个 .md 文件（带 frontmatter），导出的文件能用任何编辑器继续写；同名笔记会自动加序号，不会互相覆盖
- **导出的标签顺序稳定了**：同一篇笔记两次导出的文件内容完全一致，不会平白多出一堆 diff 噪声

### English

- **Reminders can finally be set**: the editor's "⋯" menu now has "Set reminder" — 1 minute / 1 hour / tonight 8:00 / tomorrow 9:00, and it can be cleared again. Reminders previously had **no entry point at all**, so the feature was effectively switched off
- **Reminders can now be snoozed**: the notification carries two buttons — "In 10 minutes" and "Tomorrow 9:00". One tap reschedules it, without opening the app
- **New "Export as folder"**: export all notes into a directory where **folders mirror your notebooks and each note becomes a .md file** (with frontmatter) you can keep editing in any editor; same-titled notes get a number suffix so they never overwrite each other
- **Exported tag order is now stable**: exporting the same note twice produces identical files, so diffs stay free of noise

---

## v2.0.574 (2026-11-06)

### 中文

- **提醒可以「稍后提醒」了**：通知上多了两个按钮 ——「稍后 10 分钟」和「明天 9:00」，点一下就重新排期，**不用进 App**。以前通知只能点开应用，想要晚点再被提醒一次只能自己记得
- **新增「导出为目录」**：可以把全部笔记导出成一个文件夹 —— **文件夹层级对应笔记本层级，每篇笔记一个 .md 文件**（带 frontmatter），导出的文件能用任何编辑器继续写；同名笔记会自动加序号，不会互相覆盖
- **导出的标签顺序稳定了**：同一篇笔记两次导出的文件内容完全一致，不会平白多出一堆 diff 噪声

### English

- **Reminders can now be snoozed**: the notification carries two buttons — "In 10 minutes" and "Tomorrow 9:00". One tap reschedules it, **without opening the app**. Previously a notification could only open the app, so catching it later meant remembering on your own
- **New "Export as folder"**: export all notes into a directory where **folders mirror your notebooks and each note becomes a .md file** (with frontmatter) you can keep editing in any editor; same-titled notes get a number suffix so they never overwrite each other
- **Exported tag order is now stable**: exporting the same note twice produces identical files, so diffs stay free of noise

---

## v2.0.573 (2026-11-06)

### 中文

- **笔记终于能排序了**：笔记页顶栏新增排序按钮，可按「最近修改 / 最近创建 / 最早创建 / 标题正序 / 标题倒序」排列，选完就记住 —— 此前排序选项一直存在却没接上线，列表永远按同一种顺序排
- **版本历史能看到差异了**：点开历史版本不再直接覆盖，而是**左右并排对比** —— 左边是当时的版本，右边是现在的稿子，改动过的行会标色，并显示「新增几行 / 删除几行」；确认无误再点「恢复此版本」
- **新增「提到但未链接」**：笔记底部现在会多出一栏，列出**正文里提到了本篇、但还没用双链连上**的笔记，点一下就能跳过去 —— 那些差点连上的关系不会被漏掉
- **同名笔记不再分不清**：块引用选择器里如果有几篇笔记标题相同，每一条会补上正文首行作为区分线索，选之前能看清指的是哪一篇

### English

- **Notes can finally be sorted**: the notes screen gains a sort button — by recently modified, recently created, oldest created, title A–Z or title Z–A, and the choice is remembered; sorting had existed as an option but was never wired up, so the list always came in the same order
- **Version history now shows the difference**: tapping a past version no longer overwrites it straight away — you get a **side-by-side comparison**, the old version on the left and the current draft on the right, with changed lines tinted and a count of added/removed lines; restore only when it looks right
- **New "Mentioned, not linked" section**: notes now end with a list of notes that **mention this one in their text but never linked to it** — tap to jump; almost-missed connections no longer slip away
- **Same-titled notes are no longer indistinguishable**: when several notes share a title, the block reference picker now shows each note's first line as a hint so you can tell them apart before picking

---

## v2.0.572 (2026-11-06)

### 中文

- **笔记终于能排序了**：笔记页顶栏新增排序按钮，可按「最近修改 / 最近创建 / 最早创建 / 标题正序 / 标题倒序」排列，选完就记住 —— 此前排序选项一直存在却没接上线，列表永远按同一种顺序排
- **版本历史能看到差异了**：点开历史版本不再直接覆盖，而是**左右并排对比** —— 左边是当时的版本，右边是现在的稿子，改动过的行会标色，并显示「新增几行 / 删除几行」；确认无误再点「恢复此版本」
- **新增「提到但未链接」**：笔记底部现在会多出一栏，列出**正文里提到了本篇、但还没用双链连上**的笔记，点一下就能跳过去 —— 那些差点连上的关系不会被漏掉
- **同名笔记不再分不清**：块引用选择器里如果有几篇笔记标题相同，每一条会补上正文首行作为区分线索，选之前能看清指的是哪一篇

### English

- **Notes can finally be sorted**: the notes screen gains a sort button — by recently modified, recently created, oldest created, title A–Z or title Z–A, and the choice is remembered; sorting had existed as an option but was never wired up, so the list always came in the same order
- **Version history now shows the difference**: tapping a past version no longer overwrites it straight away — you get a **side-by-side comparison**, the old version on the left and the current draft on the right, with changed lines tinted and a count of added/removed lines; restore only when it looks right
- **New "Mentioned, not linked" section**: notes now end with a list of notes that **mention this one in their text but never linked to it** — tap to jump; almost-missed connections no longer slip away
- **Same-titled notes are no longer indistinguishable**: when several notes share a title, the block reference picker now shows each note's first line as a hint so you can tell them apart before picking

---

## v2.0.571 (2026-11-06)

### 中文

- **编辑页内查找**：编辑器顶栏新增放大镜，点开可在正文里找词 —— 显示「第几个 / 共几处」，用上下箭头在命中之间跳转，跳到的词会被选中并滚到屏幕中间；长笔记里不用再靠肉眼翻
- **关系图双击直达**：在关系图上双击节点直接打开对应笔记；双击块节点会打开它所属的笔记，并**自动滚动定位到正文里被引用的那一段**
- **点击连线列表里的块也能定位**：关系图选中节点后，下方连线列表里的块条目同样会定位到正文对应位置

### English

- **Find inside the note**: the editor top bar gains a magnifier that searches the body text — it shows "which match of how many", you can step through hits with the up/down arrows, and each hit is selected and scrolled into view; no more eyeballing through long notes
- **Double-click in the graph goes straight there**: double-clicking a node in the relation graph opens the matching note directly; double-clicking a block node opens its note and **scrolls to the exact paragraph that was referenced**
- **Blocks in the connection list locate too**: picking a block from the list under a selected node also jumps to that spot in the text

---

## v2.0.570 (2026-11-06)

### 中文

- **繁简等价搜索**：搜索「诗」现在也能找到正文里写「詩」的笔记；「国学」能命中「中國學術」。对照表随包内置（约 4000 组常用字），装好即生效，不需要联网也不占额外空间
- **修复搜索在特殊系统语言下搜不到的问题**：此前按系统默认语言折叠大小写，在土耳其语等环境下字母 I 会被折成另一个字符，导致英文笔记搜不到；现改为固定规则，不再受系统语言影响
- **快捷键改为统一映射表**：⌘/Ctrl+B 加粗、⌘/Ctrl+I 斜体、⌘/Ctrl+U 下划线、⌘/Ctrl+S 保存、⌘/Ctrl+Z 撤销、⌘/Ctrl+Y 重做、⌘/Ctrl+K 命令面板，全部收进一张可查询的表；命令面板里「新建笔记」右侧会显示当前键位，外接键盘用户不用背
- **无障碍修复**：图片预览的关闭按钮、录音按钮此前对 TalkBack 是没有名字的「按钮」，现在会念出「关闭」「开始录音 / 停止录音」；附件列表的删除按钮同样补上了说明

### English

- **Traditional/Simplified equivalent search**: searching "诗" now also finds notes written with "詩"; "国学" matches "中國學術". The comparison table ships inside the app (about 4,000 common character pairs) — it works offline and adds no extra weight
- **Fixed search failing under some system languages**: letter case was folded using the default system locale, so under Turkish and similar locales "I" folded to a different character and English notes became unfindable; folding now follows a fixed rule
- **Shortcuts moved into one lookup table**: ⌘/Ctrl+B bold, ⌘/Ctrl+I italic, ⌘/Ctrl+U underline, ⌘/Ctrl+S save, ⌘/Ctrl+Z undo, ⌘/Ctrl+Y redo, ⌘/Ctrl+K command palette — all in one queryable table; the command palette now shows the current key binding next to "New note" so keyboard users don't have to memorise it
- **Accessibility fixes**: the image preview's close button and the record button used to be unnamed buttons for TalkBack; they now read as "Close" and "Start recording / Stop recording", and the attachment list's delete button got a label too

---

## v2.0.569 (2026-11-06)

### 中文

- **搜索支持过滤语法**：搜索框里可以直接写 `#标签`（只看在标签页签里的笔记）、`^块`（只看引用了该块的笔记），可以和普通关键词混用，例如 `#工作 会议`；多个条件之间是「同时满足」，生效的条件会以小标签显示在结果上方，空查询时也会提示这个语法
- **属性筛选支持多条件**：按属性筛选笔记时，可以同时勾选多个条件 —— 不同属性名之间是「同时满足」，同一属性名下勾多个值是「满足其一」；勾选后不自动关闭面板，可以连续调整后再关闭
- **表格不再被裁切**：预览态的表格按每列内容的实际长度估算列宽（中文按全角、英文按半角算），列宽超出屏幕时可以左右滑动查看，长内容不会再被挤成多行

### English

- **Search filter syntax**: the search box now understands `#tag` (notes carrying that tag) and `^block` (notes referencing that block), mixable with ordinary keywords — e.g. `#work meeting`; multiple conditions must all hold, and the active ones are shown as small chips above the results; the empty state now mentions the syntax
- **Multi-condition property filters**: when filtering notes by property you can tick several conditions at once — different property names must all match, while several values of the same property match any of them; the panel no longer closes on selection, so you can adjust and keep going
- **Tables are no longer clipped**: preview tables now size each column to its actual content (CJK counted full-width, Latin half-width) and can be swiped horizontally, so long cells are no longer squeezed into multiple lines

---

## v2.0.568 (2026-11-06)

### 中文

- **关系图布局改为力导向算法**：原先的位置更新方式在节点变多时会挤成一团，现改为速度更新的力导向布局（带引力与阻尼），大图能自然散开
- **加节点不再整体重排**：重进关系图时沿用上次的坐标缓存，新加的节点放在其邻居附近，老节点不会整体漂移
- **大图自动聚焦**：节点超过 500 个时只保留连接最多的那些，其余隐藏，并在页头明确提示「已聚焦，N 个节点未显示」，不再让用户误以为图就这么大
- **新增按属性筛选笔记**：空间抽屉新增「按属性筛选」入口，选一个属性名再选取值，命中的笔记才会出现在首页列表里

### English

- **Force-directed graph layout**: the previous position update crowded the canvas as nodes grew; the layout is now velocity-based with gravity and damping, so larger graphs spread out naturally
- **Adding a note no longer reshuffles everything**: revisiting the graph reuses the previous coordinates, new nodes land near their neighbours and existing ones stay put
- **Large graphs are focused automatically**: beyond 500 nodes only the most connected ones are drawn, the rest are hidden, and the header says plainly how many are not shown
- **Filter notes by property**: the space drawer now offers "Filter by property" — pick a property name and then a value, and only matching notes appear in the home list

---

## v2.0.552 (2026-11-04)

### 中文

- **应用图标全新绘制**：深藏青渐变底 + 奶白切角便签 + 三条粗线，替换旧版水彩手绘风；自适应图标版面重新计算，四角全部落在系统遮罩安全区内；额外提供 Android 13+ 主题图标单色层
- **导出 Markdown（F1）**：编辑器「更多」菜单新增「导出 Markdown」，经系统文件选择器存成标准 `.md` 文件，含 YAML frontmatter（title / tags / created / updated），标题自动转成文件名——数据归用户所有
- **大纲（章节导航）**：正文含 Markdown 标题时，编辑器顶栏出现大纲按钮，一键列出全部标题层级（按层级缩进），点击直达对应章节；编辑态按文本布局行顶定位，预览态按标题块坐标定位
- **字数统计**：编辑器元信息行新增字数，中文按字、英文按词统计，随输入实时更新
- **搜索命中高亮**：搜索结果的标题与摘要会把关键词高亮，摘要自动从首个命中位置附近截取并对齐词边界
- **修复元信息行显示错位**：此前在笔记没有所属笔记本时会错误显示一个空的笔记本名，现已修正

### English

- **Brand-new app icon** — a deep navy gradient with a cream cut-corner sheet and three bold rules, replacing the old hand-painted look. The adaptive icon geometry was recomputed so every corner stays inside the system mask safe zone, and a themed-icon monochrome layer was added for Android 13+
- **Export Markdown (F1)** — the editor overflow menu now offers "Export Markdown", which saves a standard `.md` file through the system file picker with YAML frontmatter (title / tags / created / updated); the note title becomes the file name. Your data stays yours
- **Outline (chapter navigation)** — when a note contains Markdown headings, an outline button appears in the editor top bar. It lists every heading level with indentation, and tapping one jumps straight to that chapter — positioned by text layout line tops while editing, and by heading block coordinates while previewing
- **Word count** — the editor metadata line now shows a word count (CJK characters counted individually, Latin words counted as words), updated live while typing
- **Search hit highlighting** — result titles and snippets highlight the query, and the snippet is now cut from around the first match and snapped to a word boundary
- **Fixed metadata line** — notes without a notebook no longer show an empty notebook name

---

## v2.0.567 (2026-11-05)

### 中文

- **新增命令面板**：顶栏的搜索升级为「笔记 + 命令」合一的面板 —— 不输入内容时列出 8 个常用操作（新建笔记 / 今日笔记 / 关系图 / 回收站 / 收藏 / 私密 / 标签 / 设置），输入时命令与笔记一起匹配；外接键盘或平板上按 **⌘K / Ctrl+K** 直接唤起
- **新增分享接收**：从浏览器、聊天等任意应用分享文字到微简，直接按「首行标题 / 其余正文」存成笔记并打开 —— 此前只能自己录，外部内容进不来
- 修复有序列表显示不规范：此前只有第一行被识别，第二行起直接把 2. 、3. 当普通文本打印出来
- 修复有序列表看不到编号：序号是内容的一部分，此前编辑态隐藏、预览态不渲染
- 修复缩进子列表两边不一致：编辑态显示字面量 - ，预览态却渲染成圆点
- 编辑器与预览共用一套 Markdown 解析：此前是两份独立实现，同一份内容在两个模式里长得不一样，来回切换会跳变
- 编辑页顶栏收敛：顶栏只留「返回 / 大纲 / ⋯」，专注模式与收藏收进「⋯」菜单
- 格式抽屉去掉「收藏」：收藏是笔记级操作不是格式，和删除 / 历史 / 分享 / 导出放在一起

### English

- **New command palette** — the top-bar search is now a combined "notes + commands" panel: with an empty query it lists 8 common actions (new note, today's note, graph, recently deleted, favourites, private, tags, settings); as you type, commands and notes match together. **⌘K / Ctrl+K** opens it when an external keyboard or tablet is attached
- **New share receiver** — share text to Weijian from a browser, a chat app or anywhere else and it is saved straight away as a note (first line becomes the title) and opened; until now micro-jian could only capture on its own
- Fixed ordered lists not rendering properly: only the first item was recognised, so "2. " and "3. " were printed as plain text
- Fixed ordered lists showing no numbers: the number is part of the content, but the editor hid it and the preview never rendered it
- Fixed indented sub-lists behaving differently in each mode: the editor showed a literal "- " while the preview drew a bullet
- The editor and the preview now share one Markdown parser: they used to be two separate implementations, so the same content looked different in each mode and jumped when switching
- Editor top bar trimmed down: only "back / outline / ⋯" remain, with focus mode and favourite moved into the "⋯" menu
- Favourite removed from the format sheet: it is a note-level action, not a format

---

## v2.0.566 (2026-11-05)

### 中文

- **修复有序列表显示不规范**：有序列表此前只有第一行被识别（正则用了行首锚点），第二行起直接把 `2. `、`3. ` 当普通文本打印出来；现在每一行都按 Markdown 规范渲染
- **修复有序列表看不到编号**：序号是内容的一部分，此前编辑态把序号隐藏、预览态干脆不渲染，两边都看不到「1. 2. 3.」；现在两种模式都显示编号
- **修复缩进子列表两边不一致**：编辑态不认缩进的列表项（显示字面量 `- `），预览态却渲染成圆点；现在编辑与预览统一按同一套规则解析
- **编辑器与预览共用一套 Markdown 解析**：此前是两份独立实现（编辑态一套 `startsWith`、预览态一套 `trim` 后前缀匹配），同一份内容在两个模式里长得不一样；现在统一到一个解析器，来回切换不再跳变
- **编辑页顶栏收敛**：顶栏只留「返回 / 大纲 / ⋯」；专注模式与收藏这类低频、笔记级动作统一收进「⋯」菜单
- **格式抽屉去掉「收藏」**：收藏是笔记级操作不是格式，和删除/历史/分享/导出放在一起才不打架；格式抽屉现在只剩块级格式与排版

### English

- **Fixed ordered lists not rendering properly** — only the first item was recognised (the pattern was anchored to the start of the text), so "2. " and "3. " were printed as plain text; every item now renders as Markdown intends
- **Fixed ordered lists showing no numbers** — the number is part of the content, but the editor hid it and the preview never rendered it, so neither mode showed "1. 2. 3."; both now show the numbers
- **Fixed indented sub-lists behaving differently in each mode** — the editor did not recognise them (showing a literal "- ") while the preview drew a bullet; editor and preview now share one set of rules
- **The editor and the preview now share one Markdown parser** — they used to be two separate implementations, so the same content looked different in each mode; switching modes no longer makes the text jump
- **Editor top bar trimmed down** — it now holds only "back / outline / ⋯"; focus mode and favourite, being low-frequency note-level actions, moved into the "⋯" menu
- **Favourite removed from the format sheet** — it is a note-level action, not a format, and belongs with delete/history/share/export; the sheet now holds only block formatting and typography

---

## v2.0.564 (2026-11-05)

### 中文

- **修复首页删除不生效**：删除走的是软删除，但首页列表用的那份缓存没有刷新，笔记删完还留在首页；现在删除 / 恢复 / 永久删除都会立刻刷新列表
- **修复模板笔记在预览里显示成一屏符号**：模板里的空列表项、空待办、空引用、空序号在预览时被当成普通段落，直接打印出 `- `、`- [ ]`、`>`、`1.` 这些字面量；现在预览与编辑一致
- **修复首页摘要显示原始 Markdown**：模板笔记在列表里显示成「## Done this week - ## Plan for next week」，现在摘要只出纯文本
- **修复开屏图标与桌面图标不一致**：开屏只画了图标的前景层，丢掉深藏青渐变底，白底上只剩一张看不见的奶白便签；现在背景层 + 前景层完整叠加
- **新建笔记改为弹出模板选择器**：之前右下角按钮直接建空白笔记，模板只在列表底部的「+ 新建笔记」里，空列表时根本选不到模板；现在按钮直接开模板选择器（第一个按钮就是空白笔记）

### English

- **Fixed deleting a note from the home screen** — deletion soft-deletes the note, but the list renders from a cache that was never refreshed, so the note stayed visible; deleting, restoring or purging now refreshes the list immediately
- **Fixed template notes turning into a wall of symbols in the preview** — empty list items, tasks, quotes and numbered items were treated as plain paragraphs and printed the literal "- ", "- [ ]", ">" and "1."; the preview now matches the editor
- **Fixed the home screen summary showing raw Markdown** — a template note read "## Done this week - ## Plan for next week"; the summary is now plain text
- **Fixed the splash icon not matching the launcher icon** — the splash drew only the icon's foreground layer, losing the deep-navy gradient background and leaving an invisible cream note on white; background and foreground are now stacked
- **The create button now opens the template picker** — it used to create a blank note straight away, and templates only lived behind "+ New note" at the bottom of the list, so they were unreachable with an empty list

---

## v2.0.563 (2026-11-05)

### 中文

- **新增属性面板**：编辑器状态栏右下角多一个属性按钮，点开可以给笔记挂上「状态 / 截止日期 / 负责人」这类字段，支持文本、日期、单选三种类型；属性存在数据库里，不写进正文，导出仍是干净 Markdown
- **新增每日笔记**：空间抽屉里点「今日」，打开或自动新建标题为 `2026-11-05` 的笔记；同一天再点只会打开同一篇，不会重复建
- **模板支持变量**：模板正文里可以写 `{{date}}` `{{time}}` `{{title}}`，插入时自动替换成今天的日期、时间与标题
- **模板支持 frontmatter**：模板开头写 `---` 属性块（如 `日期: {{date}}`），插入时这些属性会并入新笔记，正文里不残留标记
- 会议记录 / 项目计划 / 日记三个模板已带上日期与状态属性，装上就能看到效果
- 数据库升到 v95（新增 note_properties 表），备份格式升到 v14，属性随备份一起走
- 永久删除笔记时，属性也一并清掉，不留悬挂数据

### English

- **New properties panel** — the editor status bar gains a properties button; open it to attach fields like status, deadline or owner, in text, date or select form. Properties live in the database, not in the body, so exports stay clean Markdown
- **New daily note** — "Today" in the space drawer opens (or creates) the note titled `2026-11-05`; asking again the same day opens the same note instead of creating a second one
- **Template variables** — a template body can use `{{date}}`, `{{time}}` and `{{title}}`, replaced with the current date, time and title when inserted
- **Template frontmatter** — a `---` property block at the top of a template (e.g. `Date: {{date}}`) is merged into the new note's properties, leaving no markers in the body
- The meeting notes, project plan and diary templates now ship with a date and status property, so the effect is visible out of the box
- Database moves to v95 (new note_properties table), backup format to v14, and properties travel with backups
- Permanently deleting a note now removes its properties too

---

## v2.0.562 (2026-11-05)

### 中文

- **新增回收站**：删掉的笔记现在进「空间 → 回收站」，可以恢复、可以永久删除、可以一键清空；删除 30 天后自动清理（每天后台跑一次）
- **修复删掉的笔记再也找不回来**：此前删除只是软删除，数据层有完整接口但界面上没有任何入口，笔记删了就永久消失；现在回收站入口就在空间抽屉里
- **修复永久删除留下垃圾数据**：永久删除现在会连带清掉这篇笔记的块、出链与入链，不再留下指向已删笔记的悬挂引用（关系图与块引用会指到空）
- **模板跟随界面语言**：内置 22 个模板的名字、说明、分类与正文骨架全部三语化，英文 / 法文界面下不再是一排中文卡片、新建笔记也不再是中文骨架
- **修复模板里的表格在编辑态看不见结构**：编辑态现在把表格行按等宽字体渲染、分隔行压成一条淡线（预览态仍是完整表格）
- **模板图标更贴切**：项目 / 学习 / 地图 / 食谱 / 健身 / 观影 / 指标 / 团队各有自己的图标，不再用近似图标凑
- **修复编辑器正文与「相关笔记」重叠**：有反链的笔记里，正文第一行和「相关笔记」标题会叠在一起；现改为正文在前、反链跟在正文之后
- **修复快速记录建出的笔记不产生链接**：用快速记录或模板新建的笔记，正文里的 `[[标题]]` 此前永远不会成链（看不到反链，关系图里也不出现连线）

### English

- **New trash** — deleted notes now go to "Spaces → Recently deleted", where they can be restored, deleted for good, or emptied at once; anything left for 30 days is cleaned up automatically in the background
- **Fixed deleted notes being unrecoverable** — deleting only soft-deleted them, and although the data layer had a complete API there was no entry point anywhere in the UI, so a deleted note was gone for good; the trash now lives in the space drawer
- **Fixed permanent delete leaving rubbish behind** — it now also removes the note's blocks plus its outgoing and incoming links, so no dangling references survive (the graph and block references no longer point at nothing)
- **Templates follow the interface language** — all 22 built-in templates are now fully trilingual (name, description, category and body skeleton), so an English or French UI no longer shows a wall of Chinese cards or creates Chinese skeletons
- **Fixed tables looking structureless while editing** — table rows are now rendered in a monospaced face with the separator row drawn as a faint rule (the preview still shows a full table)
- **Better template icons** — project, study, map, recipe, fitness, film, metrics and team each get their own icon instead of a rough substitute
- **Fixed overlapping text in the editor** — on notes that have backlinks, the first line of the body and the "Related notes" heading were drawn on top of each other; the body now flows first with the backlinks after it
- **Fixed links created by quick capture** — a `[[title]]` written in a quick-captured or template note never became a link (no backlink, no edge in the graph)

---
## v2.0.561 (2026-11-05)

### 中文

- **新增关系图**：从空间抽屉最下方进入，把笔记与块级引用画成一张可缩放的关系网；点节点弹出它的连线列表，点列表里的条目直接跳到那篇笔记
- **关系图不卡**：布局在后台线程算一次并缓存（Black Myth 官方关系图的做法），绘制阶段只画不算，笔记再多也不掉帧
- **修复主题配色根因**：经典主题此前仍用旧「杂志馆」亮蓝 `#0066FF`，导致菜单、开关、输入框、对话框在纸白界面里是突兀的蓝、与页面强调色打架；现统一为藏青，所有 Material 组件自动跟随
- **块引用在正文里只显示标题**：`[[标题#^块ID]]` 的机器锚点不再占宽度（锚点仍以透明字符占位，光标与排版不会错位）
- **快速记录框支持多行**：首行作标题、其余行作正文，与解析规则一致
- **修复编辑器正文与「相关笔记」重叠**：有反链的笔记里，正文第一行和「相关笔记」标题会叠在一起；现改为正文在前、反链跟在正文之后，并留出空间让末尾内容不被浮动工具栏压住
- **关系图布局更稳**：竖屏下节点不再挤在屏幕边缘，最下面的节点也不会被系统导航条压住
- **修复快速记录建出的笔记不产生链接**：此前只有编辑器里保存的笔记才会建链接索引，用快速记录或模板新建的笔记，正文里的 `[[标题]]` 永远不会成链（看不到反链，关系图里也不出现连线）；现创建与保存走同一套索引
- **关系图只为「被引用过的段落」建节点**，避免块数量远大于笔记时图糊成一团

### English

- **New graph view** — open it from the bottom of the space drawer to see your notes and block references drawn as a zoomable network; tap a node for its link list, then tap a link to jump straight to that note
- **The graph stays smooth** — the layout is computed once on a background thread and cached (the same approach as Black Myth: Wukong's official graph), so drawing costs nothing and large vaults stay fluid
- **Fixed the theme at the root** — the classic theme still used the old magazine-blue `#0066FF`, which left menus, switches, text fields and dialogs in a jarring blue against the paper background; everything now follows the navy accent
- **Block references show only the title** — the machine anchor in `[[title#^blockID]]` no longer takes up space (it is still held by invisible characters, so the caret and layout stay aligned)
- **Quick capture accepts multiple lines** — the first line becomes the title and the rest becomes the body, matching how it is parsed
- **Fixed links created by quick capture** — only notes saved from the editor used to build their link index, so a `[[title]]` written in a quick-captured or template note never became a link (no backlink, no edge in the graph); creating and saving now share the same indexing
- **Fixed overlapping text in the editor** — on notes that have backlinks, the first line of the body and the "Related notes" heading were drawn on top of each other; the body now flows first with the backlinks after it, and the end of the note is no longer hidden under the floating toolbar
- **Steadier graph layout** — on a portrait screen the nodes no longer bunch against the edge, and the lowest one is no longer hidden behind the system navigation bar
- **The graph only creates nodes for paragraphs that are actually referenced**, so a vault with many blocks does not turn into a hairball

---
## v2.0.557 (2026-11-05)

### 中文

- **修复块引用选择器**：笔记列表原本用 `fillMaxHeight` 撑满对话框高度，把笔记行顶出了对话框的可点击区，点它会误判为「点击遮罩」从而关掉对话框；现改为列表只占剩余空间

### English

- **Fixed the block-reference picker** — the note list used `fillMaxHeight`, which pushed the rows out of the dialog’s touchable area so tapping one was treated as an outside tap and dismissed the dialog; the list now takes only the remaining space

---
## v2.0.556 (2026-11-05)

### 中文

- **新增块级引用**：正文里输入 `[[` 弹出选择器，先选笔记再选段落，插入 `[[标题#^块ID]]` —— 可以精确引用别人的某一段，而不只是整篇
- **块 ID 存在数据库里而不是写进正文**：导出的 .md 依旧干净无标记，任何 Markdown 工具和 AI 都能直接读（Logseq 用 `id::` 行标记每个 bullet 会污染文件，微简不走这条路）
- **块 ID 不会乱跳**：正文改动后按内容指纹重新对齐，用户在中间插入一行不会让旧引用指错地方
- **数据库升到 v94**：新增 `blocks` 表，`note_links` 加 `target_block_id` 列；备份格式升到 v13，块引用随备份一起走
- **导航重做（Material 3 规范修正）**：撤掉底部导航栏 —— 真目的地只有「笔记 / 搜索」两个，而 NavigationBar 的红线是「至少 3 项」，FAB 也不属于导航栏。改为顶栏「空间 / 搜索 / 设置」，新建笔记由浮在内容区右下角的 FAB 承担
- **新增空间抽屉**：笔记本树 + 标签 / 收藏 / 私密；列表页原先与抽屉重复的一排分段控件一并撤掉
- **平板三栏**：≥840dp 时空间树常驻第一栏、列表第二栏、编辑器第三栏；600–839dp 两栏；手机单栏 + 模态抽屉
- **编辑器重做为三段式**：顶部只留返回 / 专注 / 更多；元信息下沉为底部状态栏；工具栏只常驻加粗 / 斜体 / 下划线 / 链接四个高频动作
- **新增格式抽屉与专注模式**：格式与分享、导出只在相关时露出，不再与正文争抢第一次点击
- **应用图标全新绘制**：深藏青渐变底 + 奶白切角便签 + 三条粗线，版面按自适应图标 72dp 可见区重算，四角不会被任何遮罩削到；附 Android 13+ 主题图标单色层
- **新增导出 Markdown**：编辑器「更多」菜单新增「导出 Markdown」，经系统文件选择器存成标准 .md 文件，含 YAML frontmatter（title / tags / created / updated）
- **新增大纲**：含标题的笔记一键列出章节，点击直达对应位置
- **编辑器字数统计**：中文按字、英文按词，随输入实时更新
- **搜索命中高亮**：结果标题与摘要高亮关键词，摘要自动从首个命中位置附近截取并对齐词边界
- **永久免费**：移除会员、激活码与付费体系，所有功能本地直接解锁，笔记数量不再设上限
- **新增双向链接**：正文写 `[[笔记标题]]` 建立链接，笔记底部显示「相关笔记」反链
- **分区层下线**：笔记本 → 分区 → 页面 三层变两层，分区名自动合并为标签
- **视觉换血**：纸白高可读配色，元信息文字对比度由 2.0:1 提升到 4.6:1

### English

- **Block-level references** — type `[[` in the body to open a picker, pick a note and then a paragraph, and it inserts `[[title#^blockID]]`: you can point at one specific paragraph of someone else, not just the whole note
- **Block IDs live in the database, not in the text** — the exported .md stays clean and every Markdown tool or AI can read it directly (Logseq tags every bullet with an `id::` line, which pollutes the file; 微简 takes the other route)
- **Block IDs do not drift** — they are realigned by content fingerprint after edits, so inserting a line in the middle never points an old reference at the wrong place
- **Database v94** — new `blocks` table and a `target_block_id` column on `note_links`; backup format v13 carries block references along
- **Navigation rebuilt to Material 3** — the bottom navigation bar is gone: there were only two real destinations while NavigationBar requires at least three, and a FAB is not a navigation item. The top bar now carries Spaces / Search / Settings and a floating button creates notes
- **New Spaces drawer** — notebook tree plus Tags / Favorites / Private; the duplicate row of segment chips on the list page was removed
- **Tablet three-pane** — at 840dp and wider the Spaces tree is docked with the list and editor beside it; two panes at 600–839dp; single pane plus a modal drawer on phones
- **Editor rebuilt into three bands** — the top bar keeps only back / focus / more, the metadata line moved down into a status footer, and the toolbar keeps just bold, italic, underline and link
- **New format drawer and focus mode** — formatting, sharing and export now surface only when relevant instead of competing with the text for the first tap
- **Brand-new app icon** — deep navy gradient with a cream cut-corner sheet and three bold rules, recomputed for the adaptive-icon 72dp safe area so no mask clips the page, plus an Android 13+ themed-icon monochrome layer
- **Export Markdown** — the editor overflow menu now saves a standard .md file through the system picker with YAML frontmatter (title / tags / created / updated)
- **New outline sheet** — lists every heading level in the note and jumps straight to the chapter
- **Word count** — CJK characters counted individually, Latin words counted as words, updated live while typing
- **Search hit highlighting** — result titles and snippets highlight the query, and the snippet is cut from around the first match and snapped to a word boundary

---
## v2.0.555 (2026-11-05)

### 中文

- **导航重做（Material 3 规范修正）**：撤掉底部导航栏 —— 真目的地只有「笔记 / 搜索」两个，而 NavigationBar 的红线是「至少 3 项」，FAB 也不属于导航栏。改为顶栏「空间 / 搜索 / 设置」，新建笔记由浮在内容区右下角的 FAB 承担
- **新增空间抽屉**：笔记本树 + 标签 / 收藏 / 私密。层级式内容按 MD3 决策树统一走抽屉；列表页原先与抽屉重复的一排分段控件一并撤掉
- **平板三栏**：≥840dp 时空间树常驻第一栏、列表第二栏、编辑器第三栏；600–839dp 两栏；手机单栏 + 模态抽屉
- **编辑器重做为三段式**：顶部只留返回 / 专注 / 更多；元信息（日期 · 笔记本 · 字数）从标题下方下沉为底部状态栏；工具栏只常驻加粗 / 斜体 / 下划线 / 链接四个高频动作
- **新增格式抽屉**：标题、列表、待办、引用、代码、分割线、表格、删除线、撤销、字号、收藏收进一页，按需展开，不再与正文争抢第一次点击
- **新增专注模式**：隐藏全部界面元素只留正文；返回键先退出专注
- **新增大纲抽屉**：含标题的笔记一键列出章节，点击直达对应位置
- **新增导出 Markdown**：编辑器「更多」菜单新增「导出 Markdown」，经系统文件选择器存成标准 .md 文件，含 YAML frontmatter（title / tags / created / updated）
- **编辑器字数统计**：中文按字、英文按词，随输入实时更新
- **搜索命中高亮**：结果标题与摘要高亮关键词，摘要自动从首个命中位置附近截取并对齐词边界
- **应用图标全新绘制**：深藏青渐变底 + 奶白切角便签 + 三条粗线，版面按自适应图标 72dp 可见区重算，四角不会被任何遮罩削到；附 Android 13+ 主题图标单色层

### English

- **Navigation rebuilt to Material 3** — the bottom navigation bar is gone: there were only two real destinations, while NavigationBar requires at least three, and a FAB is not a navigation item. The top bar now carries Spaces / Search / Settings, and a floating button in the content area creates notes
- **New Spaces drawer** — the notebook tree plus Tags / Favorites / Private. Hierarchical content lives in a drawer per the MD3 decision tree, and the duplicate row of segment chips on the list page was removed
- **Tablet three-pane** — at 840dp and wider the Spaces tree is docked, with the list and editor beside it; two panes at 600–839dp; single pane plus a modal drawer on phones
- **Editor rebuilt into three bands** — the top bar keeps only back / focus / more; the metadata line (date · notebook · word count) moved down into a status footer; the toolbar keeps just bold, italic, underline and link
- **New format drawer** — heading, list, checklist, quote, code, divider, table, strikethrough, undo, font size and favorite live in one sheet that opens on demand instead of competing with the text for the first tap
- **New focus mode** — hides every piece of chrome and leaves only the writing canvas; back exits focus first
- **New outline sheet** — lists every heading level in the note and jumps straight to the chapter
- **Export Markdown** — the editor overflow menu now saves a standard .md file through the system picker with YAML frontmatter (title / tags / created / updated)
- **Word count** — CJK characters counted individually, Latin words counted as words, updated live while typing
- **Search hit highlighting** — result titles and snippets highlight the query, and the snippet is cut from around the first match and snapped to a word boundary
- **Brand-new app icon** — deep navy gradient with a cream cut-corner sheet and three bold rules, recomputed for the adaptive-icon 72dp safe area so no mask clips the page, plus an Android 13+ themed-icon monochrome layer

---
## v2.0.554 (2026-11-04)

### 中文

- **界面重做（工作台）**：删除杂志内页（150dp 水彩头图 + 英文衬线诗题 + 手绘纸片按钮），首页改为高密度笔记列表；`Magazine` 标识在 `presentation` 包内清零
- **底部导航改为「笔记 · ➕ · 搜索」**：中间是一键新建笔记的 FAB；原「今天」Tab 下线，它的时间分组能力本来就存在于笔记列表里
- **新增快速记录**：列表页顶部输入框，输完回车即存并直接进编辑器；第一行作标题、其余作正文
- **笔记行重做**：左侧笔记本色条（取笔记本颜色）、无衬线加粗标题、摘要行、元信息合并为一行；**长按删除**（补回随「今天」页一起下线的删除入口）
- **设置入口迁移**：原挂在「今天」页顶栏，现移到列表页顶栏
- **笔记本可下钻**：在「笔记本」分段点进某个笔记本，直接看它的笔记（带返回头）
- **图标集更名**：`MagazineIcons` → `AppBrushIcons`（图形未变）
- **旧色令牌清理**：`Ochre` / `Mustard` / `CardSage` / `CardWarmGray` 四个无语义色删除，全部替换到 `Outline` / `AccentSoft` / `AccentBlack` / `SecondaryText`
- **底栏选中态收口**：Material3 默认的紫色 `secondaryContainer` 换成藏青 `AccentSoft`，与全局强调色一致
- **新增两条守卫测试**：三语 `strings.xml` key 集合必须完全一致；`presentation` 包内不得再出现 `Magazine` 字样
- **应用图标全新绘制**：深藏青渐变底 + 奶白切角便签 + 三条粗线，版面按自适应图标 72dp 可见区重算，四角不会被任何遮罩削到；附 Android 13+ 主题图标单色层
- **导出 Markdown**：编辑器「更多」菜单新增「导出 Markdown」，经系统文件选择器存成标准 `.md` 文件，含 YAML frontmatter（title / tags / created / updated）
- **大纲（章节导航）**：正文含 Markdown 标题时，编辑器顶栏出现大纲按钮，一键列出全部标题层级（按层级缩进），点击直达对应章节
- **编辑器字数统计**：中文按字、英文按词，随输入实时更新
- **搜索命中高亮**：结果标题与摘要高亮关键词，摘要自动从首个命中位置附近截取并对齐词边界

### English

- **UI rebuilt as a workbench** — the magazine-style home page (150dp watercolor banner, English serif poetry, hand-drawn action pills) is gone; the home screen is now a dense note list. The `Magazine` identifier no longer appears anywhere in the `presentation` package
- **Bottom bar is now Notes | ➕ | Search** — the middle cell is a FAB that creates a note instantly; the old "Today" tab is gone because its time grouping already lived in the note list
- **Quick capture** — type in the bar at the top of the list, press enter, and the note is saved and opened; the first line becomes the title, the rest becomes the body
- **Rebuilt note rows** — a notebook color bar on the left, a bold sans-serif title, a snippet line, and one merged metadata line; **long-press to delete** (restoring the delete affordance that went away with the old home page)
- **Settings entry moved** — it used to live in the old home page header, now it sits in the list page header
- **Notebook drill-down** — tap a notebook in the Notebooks segment to see its notes, with a back header
- **Icon set renamed** — `MagazineIcons` → `AppBrushIcons` (drawings unchanged)
- **Legacy color tokens removed** — `Ochre` / `Mustard` / `CardSage` / `CardWarmGray` are gone, replaced by `Outline` / `AccentSoft` / `AccentBlack` / `SecondaryText`
- **Bottom bar selection fixed** — Material3’s default purple `secondaryContainer` is replaced with the navy `AccentSoft` so it matches the app’s single accent color
- **Two new guard tests** — the three locale `strings.xml` files must expose identical key sets, and no `Magazine` string may remain in the `presentation` package
- **Brand-new app icon** — deep navy gradient with a cream cut-corner sheet and three bold rules; the geometry was recomputed for the adaptive-icon 72dp safe area so no mask clips the page, plus an Android 13+ themed-icon monochrome layer
- **Export Markdown** — the editor overflow menu now offers "Export Markdown", saving a standard `.md` file through the system picker with YAML frontmatter (title / tags / created / updated)
- **Outline** — when a note contains Markdown headings, an outline button appears in the editor top bar, listing every heading level with indentation; tapping one jumps straight to that chapter
- **Word count** — CJK characters counted individually, Latin words counted as words, updated live while typing
- **Search hit highlighting** — result titles and snippets highlight the query, and the snippet is cut from around the first match and snapped to a word boundary

---
## v2.0.548 (2026-11-03)

### 中文

- **产品更名回「微简」**：应用内品牌名、桌面小组件、隐私政策与用户协议三语文案统一为「微简 / Weijian」，不再使用 Turuy 名称
- **永久免费**：移除全部会员与付费体系——会员中心、激活码、激活码生成工具、本地会员账号与会员状态加密票据全部删除，所有功能在本地直接解锁
- **移除笔记数量限制**：普通用户不再有 5 篇上限
- **移除已下线功能**：记账、聊天室、习惯打卡、任务清单、会员中心界面与对应数据表全部移除（数据库升级到 v92，自动迁移清理）
- **修复数据库迁移链不一致**：Hilt 注入的数据库实例此前少注册 89→90、90→91 迁移，命中破坏性回退会导致用户数据被清空；现统一复用同一套迁移链
- **备份补齐笔记本分区**：备份文件此前遗漏分区数据，恢复后会丢失笔记本结构，现已完整备份与还原
- **恢复版本更新提示**：只读取官网版本号与更新说明，最多 24 小时查一次，只弹提示并跳转官网下载页，不下载也不自动安装；设置页新增「检查更新」手动入口
- **清理冗余代码与文档**：删除空包目录、死代码与失效的一次性脚本、过期设计稿

### English

- **Renamed back to 微简 (Weijian)** — brand name unified across the app, widget, and the Chinese/English/French privacy policy and user agreement
- **Free forever** — the entire membership and activation system was removed: membership center, activation codes, activation code generators, the local membership account, and encrypted membership tickets. Every feature is unlocked locally
- **No note limit** — the 5-note cap for regular users is gone
- **Removed retired features** — accounting, chat room, habits, tasks, and the membership screen, along with their database tables (schema v92 migrates them away)
- **Fixed inconsistent Room migration chain** — the Hilt-provided database instance was missing the 89→90 and 90→91 migrations and could fall back to destructive migration, wiping user data; both now share one builder
- **Backups now include notebook sections** — section data was previously omitted, so restoring a backup lost the notebook structure
- **Version update prompts restored** — reads only the version number and release notes from the official site, checks at most once every 24 hours, and only prompts you to the official download page (nothing is downloaded or auto-installed); Settings now has a manual "Check for Update" entry
- **Cleaned up dead code and stale docs** — empty package directories, dead code, obsolete one-off scripts, and outdated design drafts removed

---

## v2.0.162 (2026-06-29)

### 中文

- 写笔记页面工具栏插入区域新增图片、链接和表格按钮的实际功能
- 图片插入后自动在文本中生成 Markdown 图片引用，并同步添加为附件
- 链接插入支持选中文字自动作为显示文本，未选中时提供默认占位
- 表格插入在光标位置生成标准三列表格模板，自动处理换行衔接
- 标题按钮增强为六级循环切换，连续点击可在 H1-H6 与普通文本间切换
- 全面检查并修复工具栏各按钮功能，撤销、重做、字体调节和格式操作均验证通过

### English

- Added working image, link, and table buttons to the note editor toolbar insert area
- Image insert now creates a Markdown image reference in text and adds it as an attachment
- Link insert uses selected text as display text, or provides a default placeholder when nothing is selected
- Table insert generates a standard three-column template at the cursor with proper line-break handling
- Heading button now cycles through H1-H6 and back to normal text on repeated taps
- Fully inspected and fixed all toolbar button functions: undo, redo, font sizing, and formatting actions

---

## v2.0.161 (2026-06-29)

### 中文

- 写笔记页面工具栏各按钮功能全面检查并修复，确保格式操作稳定可用
- 优化图片选择器逻辑，避免与附件选择器代码重复
- 分隔线、代码块、待办列表等格式按钮功能验证通过

### English

- Comprehensive inspection and fixes for all toolbar buttons in the note editor
- Optimized image picker logic to avoid duplication with attachment picker
- Verified divider, code block, and checklist formatting actions

---

## v2.0.160 (2026-06-28)

### 中文

- 写笔记页面工具栏结构梳理，插入区域新增图片、链接和表格按钮
- 为链接和表格按钮添加对应图标映射，保持工具栏视觉一致性
- 编辑器支持链接插入和表格插入的基础文本操作

### English

- Restructured note editor toolbar and added image, link, and table buttons to the insert area
- Added icon mappings for link and table buttons to maintain toolbar visual consistency
- Editor now supports basic text operations for link and table insertion

---

## v2.0.159 (2026-06-28)

### 中文

- 笔记编辑器工具栏格式按钮结构优化，分组显示更清晰
- 为图片插入功能准备独立的文件选择器

### English

- Improved toolbar format button grouping for clearer visual organization
- Prepared a dedicated file picker for image insertion

---

## v2.0.158 (2026-06-27)

### 中文

- 笔记列表新增真实待办筛选，首页在存在待办时显示待办入口，分类、全部和待办切换更清晰
- 桌面笔记和记账小组件接入快捷入口，点击即可进入新建笔记或新建记账
- 笔记编辑器补强当前待办行切换能力，减少大段文字中勾选待办时的重排负担
- 备份与恢复页新增备份健康提示，区分未备份、本地备份可用和 WebDAV 自动备份可用状态
- 更新弹窗与权限说明继续收紧明确按钮文案，减少审核误判并保持三语展示一致

### English

- Added a real todo filter for notes, with a home todo entry shown only when todo notes exist
- Note and accounting widgets now open the matching creation flows directly
- The note editor can now toggle the current checklist line more steadily in long text
- Backup and restore now shows backup health: no backup, local backup ready, or WebDAV auto backup ready
- Update dialogs and permission copy use clearer action labels to reduce review ambiguity across three languages

---

## v2.0.156 (2026-06-26)

### 中文

- 首页空状态新增写笔记、记一笔、建分类和启备份四个真实入口，新用户不再面对空白页
- 笔记详情页主工具栏继续减噪，待办移入格式层，书写时更安静
- 备份与恢复页新增本地优先信任说明，突出恢复前预览和安全备份
- 会员权益补充无广告统计 SDK 说明，强化纯粹离线体验
- 新增应用商店展示方案文档，围绕截图、卖点和转化文案整理上架表达

### English

- Home empty state now offers first actions for notes, accounting, folders, and backup
- The note detail primary toolbar is quieter, with checklist moved into the formatting layer
- Backup and restore now highlights local-first trust, restore preview, and safety backup protection
- Membership benefits now show the no ad or analytics SDK promise
- Added an app store presentation plan for screenshots, selling points, and conversion copy

---

## v2.0.155 (2026-06-25)

### 中文

- 记账解析从编辑页拆成独立模型，修复中英法金额、币种、分类和商户识别不稳定的问题
- 头像、通知和精确提醒入口接入统一权限说明，开启前提供明确同意和拒绝选项
- 笔记详情页键盘与工具栏避让规则统一，底部文字不再容易被工具栏遮挡
- 删除未调用的 OCR 旧布局、绘图文案、头像框工具和旧通知接口，继续收紧核心范围
- 质量门禁新增解析、权限、键盘布局、旧文件和更新日志检查，降低后续回归风险

### English

- Moved accounting note parsing into a focused model and improved amount, currency, category, and merchant detection across Chinese, English, and French
- Avatar, notification, and exact-alarm entry points now use unified permission disclosures with explicit accept and reject choices
- Note detail keyboard and toolbar avoidance now use one shared layout model so bottom text stays visible while writing
- Removed unused OCR layout, drawing copy, avatar-frame utilities, and an old notification interface to keep the core app lean
- Quality gates now cover parsing, permissions, keyboard layout, deleted legacy files, and current release notes

---

## v2.0.154 (2026-06-24)

### 中文

- 编辑器预览符号重新打磨，清单、列表和引用不再出现问号占位
- 普通笔记搜索下沉到数据库查询，减少列表页全量内存过滤压力
- 备份后台任务合并为单一 Worker，通过模式区分本地备份和 WebDAV 备份
- 文件导入、导出、附件和 WebDAV 操作统一明确权限说明与拒绝选项
- 删除未调用的旧格式入口和标签缓存路径，旧功能清理迁移改为显式兼容命名

### English

- Editor preview glyphs were polished so checklists, bullets, and quotes no longer fall back to question marks
- Normal note search now uses database queries to reduce full-list in-memory filtering
- Backup background work now uses one mode-based Worker for local and WebDAV backups
- File import, export, attachments, and WebDAV actions now share explicit permission disclosures and reject choices
- Removed unused formatting and tag-cache paths, and renamed old cleanup migration as explicit compatibility code

---

## v2.0.153 (2026-06-23)

### 中文

- 隐私政策文案按当前笔记、记账、分类和备份范围重新收紧，移除旧功能披露
- Android ID 直接读取集中到 DeviceUtil，质量门阻止未同意前或散落读取回归
- 笔记详情页拆分为更聚焦的编辑部件文件，降低单页复杂度并提升维护稳定性
- WebDAV 恢复增加恢复前预览，可先查看来源文件和可恢复数据再执行
- 旧兼容标记不再作为独立内容显示，分类与全部列表继续保持真实笔记范围

### English

- Privacy policy copy now matches the current notes, accounting, category, and backup scope
- Direct Android ID access is centralized in DeviceUtil, with a quality gate to prevent scattered reads
- The note detail screen was split into focused editor parts to reduce complexity and improve stability
- WebDAV restore now supports a preview showing the source file and restorable data before recovery
- Legacy compatibility markers no longer appear as standalone content in note lists

---

## v2.0.152 (2026-06-22)

### 中文

- 修复本次版本更新弹窗目录，确保打开后显示的就是当前版本改动
- 隐私合规门禁继续收紧，备份路径未同意前使用无害标识，阻止设备码提前读取
- 超长笔记中等规模修改进入保护性延迟同步，增强大段文字书写流畅度
- 本地备份恢复加入恢复前预览，先看笔记、记账、分类和设置数量再执行恢复
- 补充合规、编辑器和备份预览回归测试，发行前质量检查已覆盖

### English

- Corrected the local update dialog catalog so the installed version shows the exact changes for this build
- Privacy gates remain stricter: backup paths use a harmless id before consent and block early device-id access
- Moderate edits in ultra-long notes now use protective deferred sync for smoother long-form writing
- Local backup restore now shows a pre-restore preview of notes, accounting records, categories, and settings
- Added regression coverage for compliance, editor sync, and backup preview behavior before release

---

## v2.0.151 (2026-06-21)

### 中文

- 增强隐私合规门禁：备份路径在未同意前保持无害用户标识，质量检查会阻止设备码回归风险
- 超长笔记中等规模修改改为保护性延迟同步，降低大段文字书写和格式化时的卡顿
- 本地备份恢复新增恢复前预览，可先查看笔记、记账、分类和设置数量再执行恢复
- 备份校验和恢复预览共用同一套解析逻辑，减少空备份或元数据异常导致的失败
- 补充回归测试，锁定合规门禁、超长文本策略和备份预览行为

### English

- Strengthened privacy compliance gates so backup paths keep a harmless pre-consent user id and quality checks block device-id regressions
- Ultra-long notes now defer moderate edits more protectively, reducing stalls while writing or applying formatting to large text
- Local backup restore now includes a pre-restore preview for notes, accounting records, categories, and settings before recovery starts
- Backup verification and restore preview now share the same parsing checks to reject empty or invalid backup metadata earlier
- Added regression coverage for compliance gates, ultra-long editor sync, and backup preview behavior

---

## v2.0.150 (2026-06-20)

### 中文

- 收紧安全环境检测，不再查询其他应用包名，降低应用商店对安装列表采集的误判风险
- 清理启动层乱码、空延迟任务和强制 GC，低内存时改为轻量清理监控缓存
- 详情页富文本渲染独立成文件，降低大段文字编辑和后续维护风险
- 设置页无动作行不再显示可点击状态，开关行支持点击整行切换
- 新增本地质量门禁脚本，构建前可检查破坏性迁移、旧依赖、隐私文案和备份策略

### English

- Tightened security-environment checks so the app no longer queries other app packages, reducing store-review risk around installed-app collection
- Cleaned startup mojibake, removed an empty delayed task, and replaced forced GC with lightweight monitor-cache cleanup
- Moved rich note rendering into its own file to reduce risk while editing long notes and maintaining the detail page
- Settings rows without actions no longer look clickable, and switch rows can now be toggled by tapping the full row
- Added a local quality gate script for destructive migrations, old dependencies, privacy copy, and backup policy checks before release builds

---

## v2.0.149 (2026-06-19)

### 中文

- 移除数据库破坏性迁移入口，降低版本升级时静默清空数据的风险
- 删除未调用的旧数据库构建器，数据库入口收敛为一处
- 继续清理旧功能文案和日记兼容过滤，笔记列表只按归档状态隐藏内容
- 移除未使用的 Markdown、图表和图片预览依赖，并同步隐私合规说明

### English

- Removed destructive database migration fallbacks to reduce the risk of silent data loss during upgrades
- Deleted the unused legacy database builder so the app has a single production database entry
- Cleaned more old feature copy and removed diary compatibility filtering; notes are hidden only when archived
- Removed unused Markdown, chart, and photo preview dependencies, and updated privacy disclosures accordingly

---

## v2.0.148 (2026-06-18)

### 中文

- 关于微简页面新增用户反馈入口，可直接调起邮箱发送问题或建议
- 反馈邮件同时支持 tourisain@163.com 与 grllq458@gmail.com 两个收件地址
- 补充中英法三语反馈文案，语言切换后保持一致体验
- 新增反馈渠道回归测试，确保邮箱入口配置稳定

### English

- Added a User Feedback entry in About Weijian for sending issues or suggestions by email
- Feedback email now includes both tourisain@163.com and grllq458@gmail.com as recipients
- Added Chinese, English, and French feedback text for a consistent localized experience
- Added regression coverage to keep the email feedback channel configured correctly

---

## v2.0.147 (2026-06-17)

### 中文

- 增强详情页编号列表书写体验，输入 1. 后回车会自动延续到下一项
- 空编号行再次回车会自动退出列表，减少多余标记和盲删
- 补充详情页书写稳定性回归测试，覆盖编号列表延续和退出场景
- 保持轻量本地优化路线，不增加后台任务和额外依赖

### English

- Improved numbered-list writing in note details: pressing Enter after 1. now continues to the next item
- Pressing Enter on an empty numbered item exits the list, reducing stray markers and manual cleanup
- Added writing-stability regression coverage for continuing and exiting numbered lists
- Kept the optimization lightweight with no added background tasks or extra dependencies

---

## v2.0.146 (2026-06-16)

### 中文

- 修复会员中心开通会员弹窗长文本被遮挡的问题，联系信息现在可滚动查看
- 官方网站页面新增 aureate.vip 与 axutongxue.com.cn 两个开发者网站
- 会员状态票据新增 nonce 并加强永久会员形态校验，继续提升本地加密稳定性
- 优化动态取色策略：仅在 Android 12 及以上的经典风格中启用，其他风格保持稳定配色

### English

- Fixed clipped purchase text in Membership Center so contact details can be scrolled and read
- Added aureate.vip and axutongxue.com.cn to the official websites page
- Added a membership ticket nonce and stricter lifetime-membership shape checks for stronger local protection
- Improved dynamic color: it now applies only on Android 12+ in Classic style while other styles keep stable palettes

---

## v2.0.145 (2026-06-15)

### 中文

- 修复写笔记时底部文字进入工具栏下方导致只能盲打的问题
- 正文输入区会随键盘高度预留底部空间，让光标和新输入内容保持可见
- 保留工具栏贴近键盘的紧凑体验，同时减少底部遮挡
- 补充键盘避让回归测试，继续增强详情页书写稳定性

### English

- Fixed note text being hidden under the bottom toolbar while typing near the end of a note
- The editor now reserves space based on keyboard height so the cursor and new input stay visible
- Kept the toolbar compact near the keyboard while reducing bottom obstruction
- Added a keyboard avoidance regression test to improve note detail writing stability

---

## v2.0.144 (2026-06-14)

### 中文

- 优化笔记详情页工具栏格式化，列表、引用和标题不再污染空白行
- 详情页信息入口改为三语资源文案，减少硬编码和不自然字样
- 降低 Gradle 构建默认内存占用，减少低内存环境下构建失败
- 补充资源与格式化回归测试，继续增强书写稳定性

### English

- Improved note detail toolbar formatting so list, quote, and heading actions no longer dirty blank lines
- Moved the note info label to localized resources to remove hardcoded visible copy
- Reduced default Gradle build memory usage to avoid low-memory build failures
- Added resource and formatting regression tests to keep writing behavior stable

---

## v2.0.141 (2026-06-11)

### 中文

- 完成三刀收缩：移除预算、日记、倒数日、课程、森林等旧功能文件和入口
- 数据库迁移会清理旧表，备份范围收敛为笔记、记账、分类、设置和用户资料
- 隐私与合规文档同步核心功能范围，减少上架审核中的旧功能歧义
- 首页更多区改为常用，保留现有界面风格但削弱杂项感
- 删除未调用的 Markdown 文档表和旧列表函数，降低维护噪音

### English

- Completed the focused cleanup: removed old budget, diary, countdown, course, and forest feature files and entries
- Database migration now clears old tables, and backup scope is reduced to notes, accounting, categories, settings, and profile data
- Privacy and compliance documents now match the core feature scope to reduce store-review ambiguity
- The home More section is now Common, keeping the visual style while reducing miscellaneous clutter
- Removed the unused Markdown document table and old list function to lower maintenance noise

---

## v2.0.140 (2026-06-10)

### 中文

- 新增编辑状态机，区分输入、选择、格式化和恢复状态，减少详情页误触发重渲染
- 工具栏操作改为事务提交，只有内容或选区真实变化时才同步保存
- 超长文本启用更稳的延迟同步策略，大段书写和选择后应用工具更流畅
- 富文本预览避开选择和格式化过程，优先保证光标和键盘响应
- 完善详情页性能测试，覆盖编辑状态、同步延迟和工具栏提交边界

### English

- Added a lightweight editor state machine for typing, selection, formatting, and recovery states
- Toolbar formatting now commits as a transaction only when text or selection actually changes
- Ultra-long notes use a steadier deferred sync path for smoother writing and selection formatting
- Rich previews stay off during selection and formatting so cursor and keyboard response remain first
- Expanded detail page performance tests around editor state, sync delay, and toolbar commit boundaries

---

## v2.0.138 (2026-06-08)

### 中文

- 全局视觉节奏统一，圆角、行高、图标尺寸更克制
- 设置页行项收紧并统一图标尺寸，页面更像系统设置
- 弹窗使用统一最大高度和轻量容器，减少遮挡感
- 笔记列表行项更轻，时间和分类改用中点分隔
- 置顶和普通笔记状态更低调，减少列表视觉干扰

### English

- Global visual rhythm is now more consistent across corners, row height, and icon sizing
- Settings rows are tighter and use unified icons, making settings feel calmer and more system-like
- Dialogs use a shared maximum height and lighter container behavior to reduce visual blocking
- Note list rows are lighter, with time and folder separated by a quiet middle dot
- Pinned and normal note states are more restrained, reducing visual noise in long lists

---

## v2.0.137 (2026-06-07)

### 中文

- 更新弹窗现在会按当前版本显示本次真实更新内容
- 极简写作页继续收缩，正文区更像干净纸面
- 笔记信息入口变为轻量单行，减少编辑区视觉干扰
- 底部工具栏继续变薄，格式工具按需展开
- 增加本地版本更新说明目录，避免后续版本重复显示旧内容

### English

- The update dialog now shows the real release notes for the installed version
- The minimal writing page is cleaner, with the editor feeling more like a quiet sheet of paper
- Note metadata is shown as a lightweight single line to reduce visual noise while writing
- The bottom toolbar is slimmer, and formatting tools expand only when needed
- A local versioned release notes catalog prevents future versions from reusing old update text

---

## v2.0.136 (2026-06-06)

### 中文

- 笔记详情页改为极简写作模式
- 将分类、标签和附件收拢到信息入口
- 底部工具栏分为常用行和格式行，降低书写干扰

### English

- The note detail page now uses a minimal writing mode
- Folders, tags, and attachments are grouped under a single info entry
- The bottom toolbar is split into common actions and formatting actions to reduce distraction

---

<div align="center">

**[返回首页 | Back to Home](README.md)**

</div>
