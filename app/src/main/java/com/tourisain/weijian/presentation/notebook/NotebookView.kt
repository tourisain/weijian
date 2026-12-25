package com.tourisain.weijian.presentation.notebook

import android.Manifest
import android.content.pm.PackageManager
import android.media.MediaPlayer
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.tourisain.weijian.R
import com.tourisain.weijian.data.database.entity.NoteCategoryEntity
import com.tourisain.weijian.presentation.common.AppleAlertDialog
import com.tourisain.weijian.presentation.icons.Lucide
import com.tourisain.weijian.presentation.icons.AppBrushIcons
import com.tourisain.weijian.util.NoteTags
import com.tourisain.weijian.util.parseQuickCapture
import com.tourisain.weijian.util.ShortcutMap
import java.io.File
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// 全部笔记页面已删除（2026-08-14 用户要求）：四分段、标签面板、笔记本筛选 chips 一并移除

@Composable
fun NotebookView(
    navController: NavController,
    initialTab: String? = null,
    initialNoteId: String? = null,
    initialCreateType: String? = null,
    /** 从关系图跳进来时要定位到的块 id（打开笔记后滚到正文那一段） */
    initialBlockId: String? = null,
    /** 分享进来的文本：非空时直接建一篇笔记并打开 */
    sharedText: String? = null,
    viewModel: NotebookViewModel = hiltViewModel()
) {
    val notebooks by viewModel.notebooks.collectAsStateWithLifecycle()
    val selectedNotebookId by viewModel.selectedNotebookId.collectAsStateWithLifecycle()
    val pages by viewModel.pages.collectAsStateWithLifecycle()
    val selectedPage by viewModel.selectedPage.collectAsStateWithLifecycle()
    val pageRevisions by viewModel.pageRevisions.collectAsStateWithLifecycle()
    val showFavorites by viewModel.showFavorites.collectAsStateWithLifecycle()
    val globalSearchQuery by viewModel.globalSearchQuery.collectAsStateWithLifecycle()
    val globalSearchResults by viewModel.globalSearchResults.collectAsStateWithLifecycle()
    val globalSearchParsed by viewModel.globalSearchParsed.collectAsStateWithLifecycle()
    val recentNotes by viewModel.recentNotes.collectAsStateWithLifecycle()
    val shelfStats by viewModel.shelfStats.collectAsStateWithLifecycle()
    val allNotesCache by viewModel.allNotesCache.collectAsStateWithLifecycle()
    val noteSortOrder by viewModel.noteSortOrder.collectAsStateWithLifecycle()
    val favoritePages by viewModel.favoritePages.collectAsStateWithLifecycle()
    val lockedNotes by viewModel.lockedNotes.collectAsStateWithLifecycle()
    val allTags = viewModel.getAllTagsWithCount()
    val backlinks by viewModel.backlinks.collectAsStateWithLifecycle()
    val deletedNotes by viewModel.deletedNotes.collectAsStateWithLifecycle()

    LaunchedEffect(notebooks) {
        if (selectedNotebookId == null && notebooks.isNotEmpty()) {
            viewModel.selectNotebook(notebooks.first().id)
        }
    }
    LaunchedEffect(selectedNotebookId) {
        if (selectedNotebookId != null) {
            viewModel.loadNotebookAllPages()
        }
    }
    // 排序偏好（note_sort_order 此前一直悬空，这里真正读出来）
    LaunchedEffect(Unit) {
        viewModel.loadNoteSortOrder()
        // 备份新鲜度：启动时查一次，回到首页时再查一次
        }

    val selectedNotebook = notebooks.find { it.id == selectedNotebookId }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // UI state
    // rememberSaveable：平板旋转 / 折叠屏展开后编辑器要还在（remember 会被重建丢掉）
    var isShowingEditor by rememberSaveable { mutableStateOf(false) }
    var showHistoryDialog by remember { mutableStateOf(false) }

    // Locked-page state
    var pendingLockedPage by remember { mutableStateOf<com.tourisain.weijian.data.database.entity.NoteEntity?>(null) }
    var lockPassword by remember { mutableStateOf("") }
    var lockPasswordError by remember { mutableStateOf(false) }
    var isVerifyingLock by remember { mutableStateOf(false) }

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

    // Dialogs
    var showDeleteNotebookDialog by remember { mutableStateOf(false) }
    // 笔记本设置弹层：重命名 + 名字左侧色点换色（点「⋯」进来）
    var notebookOptions by remember { mutableStateOf<NoteCategoryEntity?>(null) }
    var notebookNameText by remember { mutableStateOf("") }
    var notebookColor by remember { mutableStateOf("#FFB800") }
    var showTemplateDialog by remember { mutableStateOf(false) }
    var showHandwritingEditor by remember { mutableStateOf(false) }

    // 外部入口指定打开的笔记（隐私笔记页面 → notebook_view?openNote=xxx）：
    // 先加载该笔记，随后若为隐私笔记则走既有密码闸门，否则直接打开编辑器/手写页
    var pendingOpenNoteId by remember { mutableStateOf(initialNoteId) }
    LaunchedEffect(Unit) {
        pendingOpenNoteId?.let { viewModel.selectPage(it) }
    }
    LaunchedEffect(selectedPage) {
        val pendingId = pendingOpenNoteId ?: return@LaunchedEffect
        val page = selectedPage
        if (page != null && page.id == pendingId) {
            pendingOpenNoteId = null
            if (page.isLocked) {
                pendingLockedPage = page
            } else if (page.type == "handwriting") {
                showHandwritingEditor = true
            } else {
                isShowingEditor = true
            }
        }
    }

    // 分享接收：从别的 App 分享来的文字 → 按「首行标题 / 其余正文」建一篇笔记并打开
    LaunchedEffect(sharedText) {
        val text = sharedText?.trim().orEmpty()
        if (text.isEmpty()) return@LaunchedEffect
        // 正在编辑时不要把人打断：先把内容存成笔记，不切走当前编辑
        val editing = isShowingEditor
        val parsed = parseQuickCapture(text)
        val id = viewModel.createNoteNow(title = parsed.title, content = parsed.content)
        if (id != null && !editing) isShowingEditor = true
    }

    // Attachment state
    var showImagePreview by remember { mutableStateOf<String?>(null) }
    var selectedPageAttachments by remember { mutableStateOf(emptyList<Attachment>()) }

    // Voice recorder state
    var showVoiceRecorderDialog by remember { mutableStateOf(false) }
    // 语音/图片快速捕获：createNoteNow 异步创建，先记下笔记 id，保存附件时优先使用
    var pendingVoiceNoteId by remember { mutableStateOf<String?>(null) }
    var pendingImageNoteId by remember { mutableStateOf<String?>(null) }

    // 音频播放：同一时刻只播一个附件，重复点击停止
    var playingAudio by remember { mutableStateOf<String?>(null) }
    val audioPlayer = remember { MediaPlayer() }
    DisposableEffect(Unit) {
        onDispose { runCatching { audioPlayer.release() } }
    }

    // 音频播放公共逻辑：附件面板与编辑器音频卡共用（同一时刻只播一个，重复点击停止）
    val playAttachment: (Attachment) -> Unit = { att ->
        if (playingAudio == att.uri) {
            runCatching { audioPlayer.stop() }
            playingAudio = null
        } else {
            runCatching {
                audioPlayer.reset()
                audioPlayer.setDataSource(context, Uri.parse(att.uri))
                audioPlayer.setOnCompletionListener { playingAudio = null }
                audioPlayer.prepare()
                audioPlayer.start()
                playingAudio = att.uri
            }.onFailure {
                Toast.makeText(context, context.getString(R.string.playback_failed), Toast.LENGTH_SHORT).show()
            }
        }
    }

    // 删除附件（图片 / 录音卡片、图片预览共用）：先落库再删文件。
    // 只删应用私有目录里的副本（外部 content:// 原图不动）；文件删不掉也不挡列表更新
    val deleteAttachment: (Attachment) -> Unit = { att ->
        val updated = selectedPageAttachments.filterNot { it.id == att.id }
        selectedPageAttachments = updated
        selectedPage?.let { viewModel.saveAttachments(it.id, AttachmentData.toJson(updated)) }
        scope.launch(Dispatchers.IO) {
            runCatching {
                val path = Uri.parse(att.uri).path
                if (path != null &&
                    (path.startsWith(context.filesDir.path) || path.startsWith(context.cacheDir.path))
                ) {
                    File(path).delete()
                }
            }
        }
    }

    // Load revisions when history dialog opens
    LaunchedEffect(showHistoryDialog) {
        if (showHistoryDialog) selectedPage?.let { viewModel.loadPageRevisions(it.id) }
    }

    // Parse attachments when the selected page changes
    LaunchedEffect(selectedPage?.id) {
        selectedPageAttachments = AttachmentData.parse(selectedPage?.attachments)
    }

    // Image picker for the attachments sheet
    val attachmentImagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            // 竞态兜底：快速选图时 createNote（异步）可能尚未置位 selectedPage，
            // 取最新 text 笔记，再退化为任意最新笔记，保证点击图片能真实保存图片笔记
            val target = selectedPage
                ?: recentNotes.firstOrNull { it.type == "text" }
                ?: recentNotes.firstOrNull()
                ?: return@rememberLauncherForActivityResult
            scope.launch {
                // 复制到私有目录是磁盘 IO，挪后台线程，别在主线程卡选图回调
                val copied = withContext(Dispatchers.IO) { ImageUtils.copyToInternal(context, uri) }
                if (copied != null) {
                    val att = Attachment(
                        id = UUID.randomUUID().toString(),
                        type = "image",
                        uri = copied.toString(),
                        name = uri.lastPathSegment?.substringAfterLast('/') ?: "image_${System.currentTimeMillis()}.jpg"
                    )
                    val updated = AttachmentData.parse(target.attachments) + att
                    selectedPageAttachments = updated
                    viewModel.saveAttachments(target.id, AttachmentData.toJson(updated))
                } else {
                    // 之前复制失败是静默的，看着像"选了图没反应"
                    Toast.makeText(context, context.getString(R.string.save_failed_retry), Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    // 图片笔记选择器：直接选图成笔记（不走附件面板），保存成功后进入编辑器查看
    val imageNotePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            // 目标笔记优先用 createNoteNow 返回的 id（异步已就绪），再兜底 selectedPage / 最新笔记
            val targetId = pendingImageNoteId
                ?: selectedPage?.id
                ?: recentNotes.firstOrNull()?.id
            val target = if (targetId != null) {
                if (selectedPage?.id == targetId) selectedPage else recentNotes.firstOrNull { it.id == targetId }
            } else null
            if (target == null) {
                Toast.makeText(context, context.getString(R.string.save_failed_retry), Toast.LENGTH_SHORT).show()
            } else {
                scope.launch {
                    // 复制到私有目录是磁盘 IO，挪后台线程，别在主线程卡选图回调
                    val copied = withContext(Dispatchers.IO) { ImageUtils.copyToInternal(context, uri) }
                    if (copied != null) {
                        val att = Attachment(
                            id = UUID.randomUUID().toString(),
                            type = "image",
                            uri = copied.toString(),
                            name = uri.lastPathSegment?.substringAfterLast('/') ?: "image_${System.currentTimeMillis()}.jpg"
                        )
                        val updated = AttachmentData.parse(target.attachments) + att
                        selectedPageAttachments = updated
                        viewModel.saveAttachments(target.id, AttachmentData.toJson(updated))
                        pendingImageNoteId = null
                        isShowingEditor = true
                    } else {
                        // 之前复制失败是静默的，看着像"选了图没反应"
                        Toast.makeText(context, context.getString(R.string.save_failed_retry), Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    // 录音权限：授予后打开录音对话框；拒绝则 toast 提示
    val recordAudioPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            scope.launch {
                pendingVoiceNoteId = viewModel.createNoteNow(type = "voice")
                // 失败时 ViewModel 已 toast 并上报
                if (pendingVoiceNoteId != null) showVoiceRecorderDialog = true
            }
        } else {
            Toast.makeText(context, context.getString(R.string.record_permission_denied), Toast.LENGTH_SHORT).show()
        }
    }

    // 编辑页工具栏的「语音」：给当前这篇笔记录音（不新建笔记）
    val editorRecordAudioLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            showVoiceRecorderDialog = true
        } else {
            Toast.makeText(context, context.getString(R.string.record_permission_denied), Toast.LENGTH_SHORT).show()
        }
    }
    // 语音捕获公共入口（快速捕获 pill 与模板弹窗共用）：
    // 先检查 RECORD_AUDIO → 创建 voice 笔记 → 打开录音对话框
    val startVoiceCapture: () -> Unit = {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
            scope.launch {
                pendingVoiceNoteId = viewModel.createNoteNow(type = "voice")
                // 失败时 ViewModel 已 toast 并上报
                if (pendingVoiceNoteId != null) showVoiceRecorderDialog = true
            }
        } else {
            recordAudioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    // 桌面快捷方式入口（长按桌面图标 → 新建文字/手写/图片/语音笔记）：
    // 复用快速捕获逻辑，按类型自动创建并进入对应编辑器/选择器
    LaunchedEffect(initialCreateType) {
        when (initialCreateType) {
            "handwriting" -> {
                val id = viewModel.createNoteNow(title = "", content = "", type = "handwriting")
                if (id != null) showHandwritingEditor = true
            }
            "image" -> {
                val id = viewModel.createNoteNow(title = "", content = "", type = "text")
                if (id != null) { pendingImageNoteId = id; imageNotePicker.launch("image/*") }
            }
            "voice" -> startVoiceCapture()
            "text" -> {
                val id = viewModel.createNoteNow(title = "", content = "", type = "text")
                if (id != null) isShowingEditor = true
            }
        }
    }

    // Shared page-open handler
    val onOpenPage: (com.tourisain.weijian.data.database.entity.NoteEntity) -> Unit = { page ->
        // 私密笔记每次进入都要单独输一次密码（不做会话内永久解锁）
        if (page.isLocked) {
            // Locked page: require password to open
            pendingLockedPage = page
            viewModel.selectPage(page.id)
            isShowingEditor = false
        } else if (page.type == "handwriting") {
            viewModel.selectPage(page.id)
            isShowingEditor = false
            showHandwritingEditor = true
        } else {
            viewModel.selectPage(page.id)
            isShowingEditor = true
        }
    }

    val isTablet = LocalConfiguration.current.screenWidthDp >= 600
    // MD3 窗口尺寸类：Expanded(≥840dp) 用三栏，Medium(600–839dp) 用两栏
    val isExpanded = LocalConfiguration.current.screenWidthDp >= 840

    // 空间抽屉（层级式导航：笔记本树）
    var showSpaceDrawer by remember { mutableStateOf(false) }
    // 外观定制面板：笔记本页面的入口按钮已按需求移除，状态与面板保留（恢复入口时置 true 即可）
    var showAppearanceSheet by remember { mutableStateOf(false) }
    // 笔记本下钻目标（抽屉与「笔记本」分段共用）
    var drilledNotebookId by remember { mutableStateOf<String?>(null) }
    val drilledNotebook = notebooks.firstOrNull { it.id == drilledNotebookId }

    // 从二级页（设置 / 备份 / 隐私…）返回时，列表回到「全部笔记」。
    // 不这么做的话：用户在「收藏」里点进设置，返回后还停在「收藏」——
    // 看着像没返回，其实返回了，只是落点不对。
    //
    // 挂在 destination 回调上：pop 回列表时 previousBackStackEntry 会变 null，靠它判断不到。
    // 监听器用 remember 持有：removeOnDestinationChangedListener 需要同一个实例，
    // 每次 new 一个 lambda 是移不掉的（会重复注册）。
    val segmentResetListener = remember(navController) {
        NavController.OnDestinationChangedListener { _, destination, _ ->
            // 回到列表页（route 以 notebook_view 开头）时统一复位
            if (destination.route?.startsWith("notebook_view") == true) {
                notesSegment = NotesSegment.All
                drilledNotebookId = null
                currentTab = AppTab.Notes
            }
        }
    }
    DisposableEffect(navController) {
        navController.addOnDestinationChangedListener(segmentResetListener)
        onDispose { navController.removeOnDestinationChangedListener(segmentResetListener) }
    }

    // 空间抽屉是模态层：返回键先关抽屉
    BackHandler(enabled = showSpaceDrawer) { showSpaceDrawer = false }

    // 两级返回：从侧边栏进去的页面（收藏 / 标签 / 私密 / 笔记本…）返回时，
    // 先回到「全部笔记」，再按一次才退出软件。
    // 否则用户在收藏里按返回就直接退出了 —— 丢了一个层级，来不及反应。
    // 放在这里而不是 AppNavigation：NotebookView 是 AppNavigation 的子组合，
    // 后注册的 BackHandler 优先，能抢在退出逻辑之前。
    BackHandler(
        enabled = !showSpaceDrawer &&
            !isShowingEditor && !showHandwritingEditor &&
            !showTemplateDialog && !showVoiceRecorderDialog && showImagePreview == null &&
            notesSegment != NotesSegment.All
    ) {
        notesSegment = NotesSegment.All
        drilledNotebookId = null
        currentTab = AppTab.Notes
    }

    // 命令面板：⌘K / Ctrl+K 打开（事实标准，见方案文档 §2.7）
    val appCommands = rememberAppCommands()

    // 列表排序在内存里做（不动 DAO、不动 schema）
    val filteredNotes = remember(allNotesCache, noteSortOrder) {
        com.tourisain.weijian.util.NoteSorting.sort(allNotesCache, noteSortOrder)
    }

    /** 切到某个空间分段（抽屉与命令面板共用） */
    val selectSegment: (NotesSegment) -> Unit = { seg ->
        notesSegment = seg
        drilledNotebookId = null
        currentTab = AppTab.Notes
        when (seg) {
            NotesSegment.Trash -> viewModel.loadDeletedNotes()
            // 收藏 / 私密分段各有独立的数据源，切过去时现拉一次，否则一直是空的
            NotesSegment.Favorites -> viewModel.refreshFavoritePages()
            NotesSegment.Private -> viewModel.loadLockedNotes()
            else -> Unit
        }
    }

    // 空间栏：平板常驻第一栏，手机模态抽屉复用同一份内容
    val spacePane: @Composable () -> Unit = {
        SpaceDrawerContent(
            notebooks = notebooks,
            shelfStats = shelfStats,
            currentSegment = notesSegment,
            drilledInto = drilledNotebook,
            onSegmentSelect = { seg ->
                selectSegment(seg)
                showSpaceDrawer = false
            },
            onOpenNotebook = { nb ->
                notesSegment = NotesSegment.Notebooks
                drilledNotebookId = nb.id
                viewModel.selectNotebook(nb.id)
                showSpaceDrawer = false
            },
            onOpenSearch = {
                showSpaceDrawer = false
                currentTab = AppTab.Search
                viewModel.setGlobalSearchQuery("")
            },
            onOpenToday = {
                showSpaceDrawer = false
                scope.launch {
                    val id = viewModel.openTodayNote()
                    if (id != null) isShowingEditor = true
                }
            },
            // 设置：从顶栏挪进抽屉
            onOpenSettings = {
                showSpaceDrawer = false
                navController.navigate(com.tourisain.weijian.presentation.navigation.Screen.Settings.route) { launchSingleTop = true }
            },
            // 排序：从顶栏挪进抽屉
            sortOrder = noteSortOrder,
            onSortOrderChange = { viewModel.setNoteSortOrder(it) },
        )
    }

    // 平板第三栏未选中笔记时的占位（MD3：空面板会被读成渲染坏了）
    val editorPlaceholder: @Composable () -> Unit = {
        Box(
            modifier = Modifier.fillMaxSize().background(WeijianTheme.Background),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Lucide.FileText,
                    contentDescription = null,
                    tint = WeijianTheme.TertiaryText,
                    modifier = Modifier.size(34.dp)
                )
                Text(
                    text = stringResource(R.string.editor_placeholder_hint),
                    style = AppType.Body,
                    color = WeijianTheme.TertiaryText
                )
                TextButton(onClick = { showTemplateDialog = true }) {
                    Text(
                        text = stringResource(R.string.editor_placeholder_new),
                        color = WeijianTheme.AccentBlack,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }

    // 当前 Tab 内容：原 when(currentTab) 四分支原样搬移，捕获状态不变（平板编辑时左侧 320dp 复用）
    val tabContent: @Composable () -> Unit = {
        when (currentTab) {
                    AppTab.Notes -> AllNotesScreen(
                        allNotes = filteredNotes,
                        notebooks = notebooks,
                        shelfStats = shelfStats,
                        favoritePages = favoritePages,
                        lockedNotes = lockedNotes,
                        allTags = allTags,
                        segment = notesSegment,
                        sortOrder = noteSortOrder,
                        onOpenNote = onOpenPage,
                        onOpenNotebook = { nb ->
                            viewModel.selectNotebook(nb.id)
                        },
                        onCreateNote = { showTemplateDialog = true },
                        onCreateNotebook = {
                            viewModel.createNotebook(context.getString(R.string.notebook_default_name))
                        },
                        // 顶部的笔记本 / 回收站快捷按钮：切分段
                        onSwitchSegment = { seg ->
                            selectSegment(seg)
                            showSpaceDrawer = false
                        },
                        onDeleteNote = { page ->
                            viewModel.deleteNote(page.id)
                            if (showFavorites) viewModel.refreshFavoritePages()
                        },
                        onDeleteTag = { tag -> viewModel.removeTag(tag) },
                        onRenameTag = { from, to -> viewModel.renameTag(from, to) },
                        deletedNotes = deletedNotes,
                        onRestoreNote = { viewModel.restoreDeletedNote(it) },
                        onPermanentDelete = { viewModel.permanentlyDeleteNote(it) },
                        onClearTrash = { viewModel.clearRecycleBin() },
                        drilledNotebook = drilledNotebook,
                        onDrillChange = { nb -> drilledNotebookId = nb?.id },
                        onNotebookOptions = { nb ->
                            notebookOptions = nb
                            notebookNameText = nb.name
                            notebookColor = nb.color
                        },
                        onDeleteNotebook = { nb ->
                            viewModel.selectNotebook(nb.id)
                            showDeleteNotebookDialog = true
                        }
                    )
                    AppTab.Search -> SearchScreen(
                        query = globalSearchQuery,
                        results = globalSearchResults,
                        parsed = globalSearchParsed,
                        onQueryChange = { viewModel.setGlobalSearchQuery(it) },
                        onBack = { currentTab = AppTab.Notes },
                        onOpenNote = onOpenPage,
                        commands = appCommands,
                        onRunCommand = { cmd ->
                            currentTab = AppTab.Notes
                            when (cmd.id) {
                                CommandIds.NEW_NOTE -> showTemplateDialog = true
                                CommandIds.TODAY -> scope.launch {
                                    val id = viewModel.openTodayNote()
                                    if (id != null) isShowingEditor = true
                                }
                                CommandIds.GRAPH -> navController.navigate(
                                    com.tourisain.weijian.presentation.navigation.Screen.Graph.route
                                ) { launchSingleTop = true }
                                CommandIds.SETTINGS -> navController.navigate(
                                    com.tourisain.weijian.presentation.navigation.Screen.Settings.route
                                ) { launchSingleTop = true }
                                else -> selectSegment(
                                    when (cmd.id) {
                                        CommandIds.TRASH -> NotesSegment.Trash
                                        CommandIds.FAVORITES -> NotesSegment.Favorites
                                        CommandIds.PRIVATE -> NotesSegment.Private
                                        CommandIds.TAGS -> NotesSegment.Tags
                                        else -> NotesSegment.All
                                    }
                                )
                            }
                        }
                    )
        }
    }

    // 编辑器内容：PageEditor 全部参数原样（含 T4 新增 onBack/notebookName）
    val pageEditor: @Composable () -> Unit = {
        val page = selectedPage
        if (page != null) {
        PageEditor(
            note = page,
            onSaveNote = { newTitle, newContent ->
                viewModel.saveNoteContent(page.id, newTitle, newContent)
            },
            onDelete = {
                viewModel.deleteNote(page.id)
                isShowingEditor = false
            },
            onShowHistory = { showHistoryDialog = true },
            onPageLink = { pageTitle ->
                val match = pages.find { it.title.equals(pageTitle, ignoreCase = true) }
                if (match != null) viewModel.selectPage(match.id)
            },
            attachments = selectedPageAttachments,
            onPlayAudio = playAttachment,
            onDeleteAttachment = deleteAttachment,
            onToggleFavorite = { viewModel.toggleFavorite(page.id) },
            isFavorite = page.isFavorite,
            onToggleLock = { viewModel.toggleLock(page.id) },
            isLocked = page.isLocked,
            onSetReminder = { time -> viewModel.setPageReminder(page.id, time) },
            onSetCover = { uri -> viewModel.updateNoteCover(page.id, uri) },
            // 工具栏的「语音」：录给当前这篇笔记（不新建笔记）
            onRecordVoice = {
                if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                    showVoiceRecorderDialog = true
                } else {
                    editorRecordAudioLauncher.launch(Manifest.permission.RECORD_AUDIO)
                }
            },
            // 工具栏的「图片」：选图存进当前这篇笔记的附件
            onInsertImage = { attachmentImagePicker.launch("image/*") },
            onBack = { isShowingEditor = false },
            notebookName = selectedNotebook?.name,
            backlinks = backlinks,
            onOpenBacklink = { linked -> onOpenPage(linked) },
            allNotes = allNotesCache,
            onResolveBlockId = { noteId, lineIndex, text ->
                viewModel.ensureBlockId(noteId, lineIndex, text)
            },
            initialBlockId = initialBlockId,
            onResolveBlockLine = { blockId -> viewModel.blockLineIndex(blockId) },
            noteTags = NoteTags.parse(page.tags),
            onSaveTags = { tags -> viewModel.saveNoteTags(page.id, NoteTags.join(tags)) },
            // 首次用页内搜索时的一次性提示（教 ↓ 键跳下一个）
            onFirstFindHint = { viewModel.editorFindHintText() },
            // 建议按使用频次排（用得多的先出现）
            tagSuggestions = allTags.entries.sortedByDescending { it.value }.map { it.key },
        )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(if (isShowingEditor || showHandwritingEditor) WeijianTheme.White else WeijianTheme.Background)
            .statusBarsPadding()
            // ⌘K / Ctrl+K 打开命令面板（移动端没有物理键盘，但外接键盘 / 平板可用）
            .onPreviewKeyEvent { event ->
                if (event.type == KeyEventType.KeyDown) {
                    val pressed = buildSet {
                        if (event.isCtrlPressed) add(ShortcutMap.Modifier.CTRL)
                        if (event.isMetaPressed) add(ShortcutMap.Modifier.META)
                    }
                    val keyName = ShortcutMap.keyNameFromCode(event.key.keyCode)
                    if (keyName != null && ShortcutMap.matchesAndroid(
                            ShortcutMap.Action.COMMAND_PALETTE, keyName, pressed
                        )
                    ) {
                        currentTab = AppTab.Search
                        viewModel.setGlobalSearchQuery("")
                        true
                    } else {
                        false
                    }
                } else {
                    false
                }
            }
            // 首页左边缘右滑打开空间抽屉：与左下角按钮同一开关（编辑态/抽屉已开/搜索页不抢手势）
            .pointerInput(!isShowingEditor && currentTab == AppTab.Notes && !showSpaceDrawer) {
                if (isShowingEditor || currentTab != AppTab.Notes || showSpaceDrawer) return@pointerInput
                var onEdge = false
                detectHorizontalDragGestures(
                    onDragStart = { offset -> onEdge = offset.x < 48.dp.toPx() },
                    onDragEnd = { onEdge = false },
                    onDragCancel = { onEdge = false }
                ) { _, dragAmount ->
                    if (onEdge && dragAmount > 0f) {
                        showSpaceDrawer = true
                        onEdge = false
                    }
                }
            }
    ) {
        if (isShowingEditor && selectedPage != null) {
            if (isExpanded) {
                // 平板三栏（MD3 list-detail）：空间树 | 列表 | 编辑器
                Row(modifier = Modifier.fillMaxSize()) {
                    Box(modifier = Modifier.width(220.dp)) { spacePane() }
                    Column(modifier = Modifier.width(320.dp)) {
                        // 中栏顶部返回线索（收起编辑态）
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { isShowingEditor = false }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Lucide.ArrowLeft,
                                contentDescription = null,
                                tint = WeijianTheme.AccentBlack,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.back),
                                color = WeijianTheme.AccentBlack,
                                fontWeight = FontWeight.Medium,
                                fontSize = 14.sp
                            )
                        }
                        Box(modifier = Modifier.weight(1f)) { tabContent() }
                    }
                    Box(modifier = Modifier.weight(1f)) { pageEditor() }
                }
            } else if (isTablet) {
                // 中等屏两栏：列表 + 编辑器
                Row(modifier = Modifier.fillMaxSize()) {
                    Column(modifier = Modifier.width(320.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { isShowingEditor = false }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Lucide.ArrowLeft,
                                contentDescription = null,
                                tint = WeijianTheme.AccentBlack,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.back),
                                color = WeijianTheme.AccentBlack,
                                fontWeight = FontWeight.Medium,
                                fontSize = 14.sp
                            )
                        }
                        Box(modifier = Modifier.weight(1f)) { tabContent() }
                    }
                    Box(modifier = Modifier.weight(1f)) { pageEditor() }
                }
            } else {
                // 手机：编辑器全屏覆盖
                Box(modifier = Modifier.fillMaxSize()) { pageEditor() }
            }
        } else {
            // 列表 / 搜索页：平板三栏（空间树常驻 | 列表 | 编辑器位），中屏两栏，手机单栏
            if (isExpanded) {
                Row(modifier = Modifier.fillMaxSize()) {
                    Box(modifier = Modifier.width(220.dp)) { spacePane() }
                    Box(modifier = Modifier.width(340.dp)) { tabContent() }
                    Box(modifier = Modifier.weight(1f)) { editorPlaceholder() }
                }
            } else if (isTablet) {
                // 中屏（600–839dp）：列表 + 编辑器位，与打开态的两栏结构一致
                Row(modifier = Modifier.fillMaxSize()) {
                    Box(modifier = Modifier.width(320.dp)) { tabContent() }
                    Box(modifier = Modifier.weight(1f)) { editorPlaceholder() }
                }
            } else {
                Box(modifier = Modifier.fillMaxSize()) { tabContent() }
            }
        }


        // 左下角：打开空间抽屉（顶栏取消了，抽屉从这里进）
        if (!isShowingEditor && currentTab == AppTab.Notes) {
            IconButton(
                onClick = { showSpaceDrawer = true },
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(12.dp)
                    .size(44.dp)
            ) {
                Icon(
                    imageVector = Lucide.Menu,
                    contentDescription = stringResource(R.string.space_drawer_title),
                    tint = WeijianTheme.AccentBlack,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
        // 模态空间抽屉（手机）：层级式导航用抽屉，不用底部导航栏
        if (showSpaceDrawer) {
            Box(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.32f))
                        .clickable { showSpaceDrawer = false }
                )
                Box(modifier = Modifier.width(300.dp).fillMaxHeight()) { spacePane() }
            }
        }
    }

    // 外观定制：卡片风格 / 详情页预设 / 主题色 / 封面位置（入口在笔记本页面）
    if (showAppearanceSheet) {
        AppearanceSheet(
            cardStyle = AppearanceState.cardStyleId,
            detailPreset = AppearanceState.detailPresetId,
            coverSlot = AppearanceState.coverSlot.name,
            themeColor = AppearanceState.themeColorIndex,
            onCardStyle = { viewModel.setCardStyle(it) },
            onDetailPreset = { viewModel.setDetailPreset(it) },
            onCoverSlot = { viewModel.setCoverSlot(it) },
            onThemeColor = { viewModel.setThemeColor(it) },
            onDismiss = { showAppearanceSheet = false }
        )
    }
    // ── Handwriting Editor Overlay ──
    if (showHandwritingEditor) {
        val hwNote = selectedPage
        if (hwNote != null) {
            val strokes = remember(hwNote.id) {
                com.tourisain.weijian.presentation.handwriting.HandwritingData.parse(hwNote.attachments)
            }
            com.tourisain.weijian.presentation.handwriting.HandwritingEditorScreen(
                initialStrokes = strokes,
                onBack = {
                    showHandwritingEditor = false
                },
                onSave = { strokeList ->
                    viewModel.saveHandwritingAttachments(
                        hwNote.id,
                        com.tourisain.weijian.presentation.handwriting.HandwritingData.toJson(strokeList)
                    )
                }
            )
        } else {
            // 兜底：页面未就绪时显示加载态而非静默空白
            Box(Modifier.fillMaxSize().background(WeijianTheme.White), contentAlignment = Alignment.Center) {
                Text(stringResource(R.string.loading), color = WeijianTheme.TertiaryText)
            }
        }
    }

    // ── Voice Recorder Dialog ──
    if (showVoiceRecorderDialog) {
        VoiceRecorderDialog(
            onDismiss = {
                showVoiceRecorderDialog = false
                pendingVoiceNoteId = null
            },
            onSaved = { audioFile ->
                // 竞态兜底：createNoteNow 为异步（内部 currentUserId.first() 挂起），快速录制保存时
                // 优先用 pendingVoiceNoteId（已确认创建成功），再兜底 selectedPage / 最新 voice 笔记
                val noteId = pendingVoiceNoteId ?: selectedPage?.id ?: recentNotes.firstOrNull { it.type == "voice" }?.id
                val target = if (noteId != null) {
                    if (selectedPage?.id == noteId) selectedPage else recentNotes.firstOrNull { it.id == noteId }
                } else null
                if (target != null) {
                    val att = Attachment(
                        id = UUID.randomUUID().toString(),
                        type = "audio",
                        uri = Uri.fromFile(audioFile).toString(),
                        name = audioFile.name,
                        size = audioFile.length()
                    )
                    // 附件基于持久数据重新解析（不用缓存 selectedPageAttachments），避免旧页附件被拼入新笔记
                    val updated = AttachmentData.parse(target.attachments) + att
                    selectedPageAttachments = updated
                    viewModel.saveAttachments(target.id, AttachmentData.toJson(updated))
                } else {
                    // 仍找不到目标笔记：提示重试
                    Toast.makeText(context, context.getString(R.string.save_failed_retry), Toast.LENGTH_SHORT).show()
                }
                showVoiceRecorderDialog = false
                pendingVoiceNoteId = null
                isShowingEditor = true
            }
        )
    }

    // ── Image Preview Dialog ──
    showImagePreview?.let { previewUri ->
        ImagePreviewDialog(
            uri = previewUri,
            onDismiss = { showImagePreview = null },
            onDelete = {
                val previewUri = showImagePreview
                showImagePreview = null
                selectedPageAttachments.find { it.uri == previewUri }?.let { deleteAttachment(it) }
            }
        )
    }

    // ── 系统返回：优先关闭浮层/编辑器，其次才由根级 BackHandler 处理退出 ──
    BackHandler(
        enabled = isShowingEditor || showHandwritingEditor || showTemplateDialog || showVoiceRecorderDialog || showImagePreview != null
    ) {
        when {
            showTemplateDialog -> showTemplateDialog = false
            showVoiceRecorderDialog -> {
                showVoiceRecorderDialog = false
                pendingVoiceNoteId = null
            }
            showImagePreview != null -> showImagePreview = null
            showHandwritingEditor -> showHandwritingEditor = false
            isShowingEditor -> isShowingEditor = false
        }
    }

    // ── Locked Page Dialog ──
    val lockedPage = pendingLockedPage
    if (lockedPage != null) {
        LaunchedEffect(isVerifyingLock) {
            if (isVerifyingLock) {
                val ok = viewModel.verifyPrivacyPassword(lockPassword)
                isVerifyingLock = false
                if (ok) {
                    pendingLockedPage = null
                    lockPassword = ""
                    lockPasswordError = false
                    if (lockedPage.type == "handwriting") {
                        showHandwritingEditor = true
                    } else {
                        isShowingEditor = true
                    }
                } else {
                    lockPassword = ""
                    lockPasswordError = true
                }
            }
        }
        AppleAlertDialog(
            onDismissRequest = {
                pendingLockedPage = null
                lockPassword = ""
                lockPasswordError = false
            },
            title = { Text(stringResource(R.string.lock_page)) },
            text = {
                Column {
                    Text(
                        stringResource(R.string.locked_page_message, lockedPage.title.ifBlank { stringResource(R.string.untitled_note) }),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = lockPassword,
                        onValueChange = {
                            lockPassword = it
                            lockPasswordError = false
                        },
                        label = { Text(stringResource(R.string.privacy_password)) },
                        singleLine = true,
                        isError = lockPasswordError,
                        supportingText = if (lockPasswordError) {
                            { Text(stringResource(R.string.privacy_wrong_password)) }
                        } else null,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !isVerifyingLock,
                    onClick = { isVerifyingLock = true }
                ) { Text(stringResource(R.string.confirm), color = WeijianTheme.PrimaryText) }
            },
            dismissButton = {
                TextButton(onClick = {
                    pendingLockedPage = null
                    lockPassword = ""
                    lockPasswordError = false
                }) { Text(stringResource(R.string.cancel)) }
            }
        )
    }

    // ── Dialogs ──

    if (showHistoryDialog && selectedPage != null) {
        VersionHistoryDialog(
            revisions = pageRevisions,
            currentContent = selectedPage?.content.orEmpty(),
            onDismiss = { showHistoryDialog = false },
            onRestore = { revision ->
                // 安全解包：回调触发时刻页面可能已失效
                selectedPage?.let { page ->
                    viewModel.saveNoteContent(page.id, revision.title, revision.content)
                }
                showHistoryDialog = false
            }
        )
    }

    // ── Template Picker（自定义 2/3 高度面板）──
    if (showTemplateDialog) {
        Box(modifier = Modifier.fillMaxSize()) {
            // 遮罩：点击外部关闭
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.4f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { showTemplateDialog = false }
            )
            // 内容：底部对齐，占 2/3 高度
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .fillMaxHeight(0.66f),
                shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
                color = WeijianTheme.White
            ) {
                TemplatePickerDialog(
                    onDismiss = { showTemplateDialog = false },
                    onSelect = { template ->
                        showTemplateDialog = false
                        // 模板变量替换（{{date}}/{{time}}/{{title}}）+ frontmatter 并入笔记属性
                        scope.launch {
                            val applied = com.tourisain.weijian.util.TemplateVariables.apply(
                                templateTitle = template.title,
                                templateContent = template.content
                            )
                            // createNoteNow 等待笔记落库（含 selectedPage 置位）后再进编辑器，保证模板正式可用
                            val id = viewModel.createNoteNow(title = applied.title, content = applied.content)
                            // 失败时 ViewModel 已 toast 并上报
                            if (id != null) {
                                applied.properties.forEach { p ->
                                    viewModel.saveProperty(
                                        com.tourisain.weijian.data.database.entity.NotePropertyEntity(
                                            noteId = id,
                                            key = p.key,
                                            value = p.value
                                        )
                                    )
                                }
                                isShowingEditor = true
                            }
                        }
                    },
                    onHandwriting = {
                        showTemplateDialog = false
                        scope.launch {
                            val id = viewModel.createNoteNow(title = "", content = "", type = "handwriting")
                            if (id != null) showHandwritingEditor = true
                        }
                    },
                    onImage = {
                        showTemplateDialog = false
                        scope.launch {
                            val id = viewModel.createNoteNow(title = "", content = "", type = "text")
                            if (id != null) { pendingImageNoteId = id; imageNotePicker.launch("image/*") }
                        }
                    },
                    onVoice = {
                        showTemplateDialog = false
                        startVoiceCapture()
                    }
                )
            }
        }
    }

    // 笔记本设置：重命名 + 名字左侧的色点（同一层里一起改，不用来回开两个弹层）
    notebookOptions?.let { nb ->
        NotebookOptionsDialog(
            name = notebookNameText,
            color = notebookColor,
            onNameChange = { notebookNameText = it },
            onColorChange = { notebookColor = it },
            onConfirm = {
                val name = notebookNameText.trim()
                if (name.isNotEmpty() && name != nb.name) viewModel.renameNotebook(nb.id, name)
                if (notebookColor != nb.color) viewModel.updateNotebookColor(nb.id, notebookColor)
                notebookOptions = null
            },
            onDismiss = { notebookOptions = null }
        )
    }

    if (showDeleteNotebookDialog) {
        AppleAlertDialog(
            onDismissRequest = { showDeleteNotebookDialog = false },
            title = {
                Text(
                    stringResource(R.string.delete_notebook),
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Medium,
                    fontSize = 18.sp,
                    color = WeijianTheme.AccentBlack
                )
            },
            text = { Text(stringResource(R.string.delete_notebook_message, selectedNotebook?.name ?: "")) },
            confirmButton = {
                TextButton(onClick = {
                    val id = selectedNotebookId
                    if (id != null) viewModel.deleteNotebook(id)
                    showDeleteNotebookDialog = false
                }) {
                    Text(
                        stringResource(R.string.delete),
                        color = WeijianTheme.Destructive,
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Medium
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteNotebookDialog = false }) {
                    Text(
                        stringResource(R.string.cancel),
                        color = WeijianTheme.SecondaryText,
                        fontFamily = FontFamily.Serif
                    )
                }
            }
        )
    }
}

/**
 * 笔记本色点可选色（12 色）。
 *
 * 名字左边那个圆点就是这个颜色 —— 抽屉里、笔记本列表里共用同一份 `note_categories.color`。
 */
private val NOTEBOOK_COLORS = listOf(
    "#FFB800", "#E53935", "#EC407A", "#8E24AA", "#5E35B1", "#3949AB",
    "#1E88E5", "#039BE5", "#00ACC1", "#43A047", "#7CB342", "#8D6E63"
)

/**
 * 笔记本设置弹层：重命名 + 名字左侧色点换色。
 *
 * 两个动作放在同一层里 —— 点「⋯」进来就能改，不用先关掉再开另一个弹层。
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun NotebookOptionsDialog(
    name: String,
    color: String,
    onNameChange: (String) -> Unit,
    onColorChange: (String) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AppleAlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.notebook_edit_title)) },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = onNameChange,
                    singleLine = true,
                    label = { Text(stringResource(R.string.notebook_name)) }
                )
                Spacer(Modifier.height(14.dp))
                Text(
                    text = stringResource(R.string.notebook_color),
                    style = AppType.Caption,
                    color = WeijianTheme.TertiaryText
                )
                Spacer(Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    NOTEBOOK_COLORS.forEach { hex ->
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(parseNotebookColor(hex))
                                .border(
                                    width = if (hex == color) 2.dp else 0.dp,
                                    color = WeijianTheme.PrimaryText,
                                    shape = CircleShape
                                )
                                .clickable { onColorChange(hex) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onConfirm) { Text(stringResource(R.string.confirm)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
        }
    )
}

