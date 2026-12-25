package com.tourisain.weijian.presentation.notebook

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.isAltPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.compose.ui.platform.LocalLifecycleOwner
import coil.compose.AsyncImage
import com.tourisain.weijian.R
import com.tourisain.weijian.data.database.entity.NoteEntity
import com.tourisain.weijian.data.database.entity.NoteRevisionEntity
import com.tourisain.weijian.presentation.common.AppleAlertDialog
import com.tourisain.weijian.presentation.common.paperGrain
import com.tourisain.weijian.presentation.icons.Lucide
import com.tourisain.weijian.presentation.icons.AppBrushIcons
import com.tourisain.weijian.presentation.note.detail.EditorAction
import com.tourisain.weijian.presentation.note.detail.applyEditorAction
import com.tourisain.weijian.presentation.note.detail.enclosingRegion
import com.tourisain.weijian.util.NoteCover
import com.tourisain.weijian.util.NoteOutline
import com.tourisain.weijian.util.BlockRefText
import com.tourisain.weijian.util.OutlineEntry
import com.tourisain.weijian.util.MarkdownLineKind
import com.tourisain.weijian.util.MarkdownLineParser
import com.tourisain.weijian.util.NoteTags
import com.tourisain.weijian.util.buildMarkdownExport
import com.tourisain.weijian.util.formatFileSize
import com.tourisain.weijian.util.safeFileName
import com.tourisain.weijian.util.ShortcutMap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import android.graphics.Bitmap
import android.widget.Toast
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import com.tourisain.weijian.util.BlockLocator

/** 已勾选的待办标记（- [x] / - [X]） */
private val TASK_MARKER_CHECKED = Regex("- \\[[xX]\\]")

/** 整行就是一个行内公式：$...$ */
private val INLINE_FORMULA = Regex("""^\$([^$]+)\$$""")

/** 代码高亮：按非单词字符切词，再逐个词判类型 */
private val CODE_TOKEN_SPLIT = Regex("(?<=\\W)|(?=\\W)")
private val CODE_STRING_DOUBLE = Regex("\"[^\"]*\"")
private val CODE_STRING_SINGLE = Regex("'[^']*'")
private val CODE_NUMBER = Regex("-?\\d+")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PageEditor(
    note: NoteEntity,
    onSaveNote: (title: String, content: String) -> Unit,
    onDelete: () -> Unit,
    onShowHistory: () -> Unit = {},
    onPageLink: ((String) -> Unit)? = null,
    attachments: List<Attachment> = emptyList(),
    onPlayAudio: (Attachment) -> Unit = {},
    /** 删除附件（图片 / 录音卡片上的删除按钮） */
    onDeleteAttachment: (Attachment) -> Unit = {},
    onToggleFavorite: () -> Unit = {},
    isFavorite: Boolean = false,
    onToggleLock: () -> Unit = {},
    isLocked: Boolean = false,
    /** 设置 / 清除提醒（传 null 表示清除） */
    onSetReminder: (Long?) -> Unit = {},
    /** 给当前笔记录一段语音 */
    onRecordVoice: () -> Unit = {},
    /** 往当前笔记插一张图片 */
    onInsertImage: () -> Unit = {},
    /** 设置 / 清除封面（传 null 表示清除） */
    onSetCover: (String?) -> Unit = {},
    onBack: () -> Unit = {},
    notebookName: String? = null,
    backlinks: List<NoteEntity> = emptyList(),
    onOpenBacklink: (NoteEntity) -> Unit = {},
    /** 全部笔记（块引用选择器用） */
    allNotes: List<NoteEntity> = emptyList(),
    /** 给某段文字分配 / 复用块 id；返回 null 表示分配失败 */
    onResolveBlockId: suspend (noteId: String, lineIndex: Int, text: String) -> String? = { _, _, _ -> null },
    /** 从关系图跳进来时要定位的块 id；打开后滚到正文那一段 */
    initialBlockId: String? = null,
    /** 查块在正文里的行号；返回 null 表示定位不到 */
    onResolveBlockLine: suspend (blockId: String) -> Int? = { null },
    /** 这篇笔记当前的标签 */
    noteTags: List<String> = emptyList(),
    /** 库里已有的其它标签（一键补全用） */
    tagSuggestions: List<String> = emptyList(),
    /** 保存标签 */
    onSaveTags: (List<String>) -> Unit = {},
    /**
     * 首次打开页内搜索时调用：返回提示文案则显示（一次性），返回 null 则不提示。
     * 由 ViewModel 判定是否首次 —— 提示只出现一次，老用户不该每次都被教。
     */
    onFirstFindHint: suspend () -> String? = { null }
) {
    var title by remember(note.id) { mutableStateOf(note.title) }
    var isEditMode by remember(note.id) { mutableStateOf(true) }
    var contentTfv by remember(note.id) { mutableStateOf(TextFieldValue(note.content)) }
    // 上次已保存值：保存脏检查基准，与 note 对象身份解耦（note 保存后被 VM 回写刷新也不误判）
    var lastSavedTitle by remember(note.id) { mutableStateOf(note.title) }
    var lastSavedContent by remember(note.id) { mutableStateOf(note.content) }
    // 当前提醒时刻（设置后立即生效，不等 VM 回写）
    var reminderAt by remember(note.id) { mutableStateOf(note.reminderAt) }
    var fontSize by remember(note.id) { mutableIntStateOf(18) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var showLinkDialog by remember { mutableStateOf(false) }
    var showEditorMenu by remember { mutableStateOf(false) }
    // 封面选择面板
    var showCoverSheet by remember { mutableStateOf(false) }
    // 分享便签：预览位图 + 对话框开关
    var showShareDialog by remember { mutableStateOf(false) }
    // 分享方式选择（底部弹层：图片便签 / Markdown / 纯文本）
    var showShareOptions by remember { mutableStateOf(false) }
    var shareBitmap by remember { mutableStateOf<Bitmap?>(null) }
    // 专注模式：隐藏全部 chrome，只留正文（MD3：编辑器默认安静，次级控件按需露出）
    var focusMode by remember { mutableStateOf(false) }
    // 顶栏收起（顶栏齿轮切换）：只藏顶栏，工具栏与状态栏留着 —— 正文留白更大

    // 格式抽屉：工具栏上非高频的块级格式收在这里，不与正文抢第一次点击
    var showFormatSheet by remember { mutableStateOf(false) }
    // 页内搜索：输入词 + 命中下标（-1 表示无命中）
    var showSearch by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var searchMatchIndex by remember { mutableIntStateOf(0) }
    // 首次使用搜索的一次性提示（教用户 ↓ 键能跳下一个）
    var findHint by remember { mutableStateOf<String?>(null) }
    // 设置提醒的预设选择
    var showReminderPicker by remember { mutableStateOf(false) }
    // 块引用选择器：正文里输入 [[ 触发
    var showBlockPicker by remember { mutableStateOf(false) }
    // 标签抽屉：给这篇笔记打 / 摘标签
    var showTagEditor by remember { mutableStateOf(false) }
    // 正文输入框是否有焦点：撤销/重做该不该让位给输入框自己，取决于此
    var contentHasFocus by remember { mutableStateOf(false) }
    // 记录上一刻正文有没有焦点，用来捕捉「刚失去焦点」这一刻
    var bodyHadFocus by remember(note.id) { mutableStateOf(false) }
    /** 用户敲下的那两个 [[ 在正文里的起点（选中段落后从这里替换） */
    var linkPickAnchor by remember { mutableIntStateOf(-1) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    // 大纲（Markdown 标题层级）与字数统计：一次行扫描同时得出（编辑页每次按键都会重算）
    val bodyScan = remember(contentTfv.text) { NoteOutline.scan(contentTfv.text) }
    val outline = bodyScan.outline
    val wordCount = bodyScan.wordCount
    // 正文里的图片：可以直接拿来当封面 —— 只有打开封面面板时才需要，别每次按键都全量扫一遍
    val noteImages = remember(contentTfv.text, showCoverSheet) {
        if (showCoverSheet) NoteCover.imageUris(contentTfv.text) else emptyList()
    }
    var showOutline by remember { mutableStateOf(false) }
    // 跳转锚点：编辑态用文本布局行顶，预览态用标题块纵坐标（均相对滚动内容原点）
    var editLayout by remember { mutableStateOf<TextLayoutResult?>(null) }
    var editFieldTop by remember { mutableFloatStateOf(0f) }
    var previewColumnTop by remember { mutableFloatStateOf(0f) }
    val previewHeadingTops = remember { mutableStateMapOf<Int, Float>() }
    val contentScrollState = rememberScrollState()

    // 封面：从相册选一张，复制进应用私有目录再存 URI
    val coverImagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            val copied = ImageUtils.copyToInternal(context, uri)
            if (copied != null) onSetCover(copied.toString())
        }
    }

    // 导出单篇 Markdown（SAF 选择保存位置，数据归用户所有）
    val exportMarkdownLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/markdown")
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val ok = withContext(Dispatchers.IO) {
                runCatching {
                    val md = buildMarkdownExport(
                        title = title,
                        content = contentTfv.text,
                        tags = note.tags,
                        createdAt = note.createdAt,
                        updatedAt = note.updatedAt
                    )
                    context.contentResolver.openOutputStream(uri)?.bufferedWriter()?.use { it.write(md) }
                        ?: error("openOutputStream returned null")
                }.isSuccess
            }
            Toast.makeText(
                context,
                if (ok) R.string.note_export_done else R.string.note_export_failed,
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    // 大纲跳转：编辑态滚动到标题行行顶，预览态滚动到标题块顶
    fun jumpToOutline(entry: OutlineEntry) {
        showOutline = false
        val target = if (isEditMode) {
            val layout = editLayout ?: return
            editFieldTop + layout.getLineTop(layout.getLineForOffset(entry.offset))
        } else {
            val top = previewHeadingTops[entry.lineIndex] ?: return
            previewColumnTop + top
        }
        if (isEditMode) {
            contentTfv = contentTfv.copy(selection = TextRange(entry.offset))
        }
        scope.launch { contentScrollState.animateScrollTo(target.toInt().coerceAtLeast(0)) }
    }

    val historyManager = remember(note.id) { EditorHistoryManager() }

    // 页内搜索：命中位置随正文变化重算（编辑态 WYSIWYG 与原文 1:1，偏移可直接用）
    val searchMatches = remember(contentTfv.text, searchQuery) {
        com.tourisain.weijian.util.TextSearch.findAll(contentTfv.text, searchQuery)
    }

    // 未链接提及：哪些笔记提到了本篇，但没用 [[...]] 建链（Logseq 的 Unlinked References）
    // 只随「笔记列表 / 本篇标题」变化重算 —— 被提及方的正文在编辑本篇时不会变
    val unlinkedMentions = remember(allNotes, note.title, note.id) {
        if (note.title.isBlank() || allNotes.isEmpty()) {
            emptyList()
        } else {
            allNotes.asSequence()
                .filter { it.id != note.id }
                .filter { other ->
                    com.tourisain.weijian.util.UnlinkedMentions
                        .find(other.content, listOf(note.title))
                        .isNotEmpty()
                }
                .toList()
        }
    }
    // 命中下标越界时夹回合法范围（正文改动后命中数会变）
    val activeMatchIndex = if (searchMatches.isEmpty()) -1 else searchMatchIndex.coerceIn(0, searchMatches.lastIndex)

    /** 跳到第 index 个命中：选中它并滚动到所在行 */
    fun jumpToMatch(index: Int) {
        val match = searchMatches.getOrNull(index) ?: return
        contentTfv = contentTfv.copy(selection = TextRange(match.start, match.end))
        val layout = editLayout
        if (layout != null) {
            val top = editFieldTop + layout.getLineTop(layout.getLineForOffset(match.start))
            scope.launch { contentScrollState.animateScrollTo(top.toInt().coerceAtLeast(0)) }
        }
    }

    /** 上一个 / 下一个命中：到末尾后绕回开头 */
    fun stepMatch(delta: Int) {
        if (searchMatches.isEmpty()) return
        val next = (activeMatchIndex + delta + searchMatches.size) % searchMatches.size
        searchMatchIndex = next
        jumpToMatch(next)
    }

    // 从关系图跳进来：定位到指定块所在的那一行（选中并滚动过去）
    LaunchedEffect(initialBlockId, note.id, isEditMode) {
        val blockId = initialBlockId ?: return@LaunchedEffect
        val lineIndex = onResolveBlockLine(blockId) ?: return@LaunchedEffect
        val offset = BlockLocator.offsetOfLine(contentTfv.text, lineIndex)
        contentTfv = contentTfv.copy(selection = TextRange(offset))
        val layout = editLayout
        if (layout != null) {
            val top = editFieldTop + layout.getLineTop(layout.getLineForOffset(offset))
            scope.launch { contentScrollState.animateScrollTo(top.toInt().coerceAtLeast(0)) }
        }
    }

    // 块引用：把用户敲下的 [[ 占位替换成 [[标题#^blk_x]]
    fun insertBlockRef(text: String) {
        // 拼音候选还没上屏时改文本会把候选区抹掉，先等它结束
        if (contentTfv.composition != null) return
        val tfv = contentTfv
        val r = BlockRefText.insertBlockRef(tfv.text, linkPickAnchor, tfv.selection.start, text)
        contentTfv = TextFieldValue(r.text, TextRange(r.cursor))
        linkPickAnchor = -1
    }

    // 正文失去焦点时：把正文里的 #标签 并进标签字段。
    // 只增不删 —— 标签是索引，正文才是用户的原文，删标签不能动正文。
    LaunchedEffect(contentHasFocus) {
        if (bodyHadFocus && !contentHasFocus) {
            val found = NoteTags.extractFromContent(contentTfv.text)
            if (found.isNotEmpty()) {
                val current = NoteTags.parse(note.tags)
                val merged = (current + found).distinctBy { it.lowercase() }
                if (merged.size > current.size) onSaveTags(merged)
            }
        }
        bodyHadFocus = contentHasFocus
    }

    // 统一保存入口：标题+正文携带完整状态一次落库，脏检查避免重复写库、杜绝跨字段覆盖
    fun flushSave() {
        val t = title
        val c = contentTfv.text
        if (t != lastSavedTitle || c != lastSavedContent) {
            lastSavedTitle = t
            lastSavedContent = c
            onSaveNote(t, c)
        }
    }

    // 撤销/重做：光标尽量回到原位置附近（clamp 到新文本长度）
    fun doUndo() {
        if (contentTfv.composition != null) return
        val selStart = contentTfv.selection.start
        historyManager.undo()?.let { prev ->
            contentTfv = TextFieldValue(prev, TextRange(selStart.coerceAtMost(prev.length)))
        }
    }

    fun doRedo() {
        if (contentTfv.composition != null) return
        val selStart = contentTfv.selection.start
        historyManager.redo()?.let { next ->
            contentTfv = TextFieldValue(next, TextRange(selStart.coerceAtMost(next.length)))
        }
    }

    // 格式化动作统一入口：IME 组合输入（拼音未上屏）时忽略动作避免丢字；动作即时入历史（可立即撤销）
    // 无选区时格式类作用于整篇正文（逐行口径在 applyEditorAction 内实现）；插入类仍按光标
    fun applyAction(action: EditorAction) {
        if (contentTfv.composition != null) return
        contentTfv = applyEditorAction(contentTfv, action)
        historyManager.push(contentTfv.text)
    }

    // 预览态直接交互：按原文行号切换 to-do 勾选（写回缓冲，防抖保存）
    fun toggleTaskState(lineIndex: Int, checked: Boolean) {
        val text = contentTfv.text
        val raw = BlockLocator.lineAt(text, lineIndex) ?: return
        val newLine = when {
            checked -> raw.replaceFirst("- [ ]", "- [x]")
            else -> raw.replaceFirst(TASK_MARKER_CHECKED, "- [ ]")
        }
        if (newLine == raw) return
        val updated = BlockLocator.replaceLine(text, lineIndex, newLine) ?: return
        contentTfv = TextFieldValue(updated)
        historyManager.push(updated)
    }

    // 预览态直接交互：按行号翻转粗体/斜体/下划线/删除线标记（写回缓冲，防抖保存）
    fun toggleStyleState(lineIndex: Int, style: MarkdownStyleType, renderedText: String) {
        if (contentTfv.composition != null) return
        val text = contentTfv.text
        val raw = BlockLocator.lineAt(text, lineIndex) ?: return
        val newLine = applyStyleToggle(raw, style, renderedText) ?: return
        val updated = BlockLocator.replaceLine(text, lineIndex, newLine) ?: return
        contentTfv = TextFieldValue(updated)
        historyManager.push(updated)
    }

    DisposableEffect(Unit) {
        onDispose {
            // 离开页面时冲刷防抖窗口内未落库的编辑（标题+正文完整保存）
            flushSave()
            // 渲染缓存是进程级静态的：别把这一篇的正文攥着不放
            WysiwygTransformation.clearCache()
        }
    }

    // 生命周期兜底：切后台/锁屏/杀进程前立即保存，最多丢一个防抖窗口
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE || event == Lifecycle.Event.ON_STOP) {
                flushSave()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Pre-compute strings used in non-Composable callbacks
    val linkTextPlaceholderStr = stringResource(R.string.link_text_default)

    // Initialize history with initial content
    LaunchedEffect(note.id) {
        title = note.title
        contentTfv = TextFieldValue(note.content)
        lastSavedTitle = note.title
        lastSavedContent = note.content
        historyManager.clear()
        historyManager.push(note.content)
    }

    // 标题防抖保存（携带完整状态，防止跨字段覆盖）
    LaunchedEffect(title) {
        if (title != lastSavedTitle) {
            delay(400)
            flushSave()
        }
    }

    // 内容防抖保存 + 历史入栈（IME 组合输入保护：composition 非空时跳过，避免打断输入与光标跳动）
    LaunchedEffect(contentTfv.text) {
        if (contentTfv.composition == null) {
            delay(400)
            historyManager.push(contentTfv.text)
            flushSave()
        }
    }

    // 元信息页脚：日期 · 笔记本 · 字数（MD3：元信息放下方，正文画布才干净）
    // 声明在根层级：底部状态栏（在页面 Column 之外）也要用它
    val wordCountText = stringResource(R.string.editor_word_count, wordCount)
    val metaInfo = remember(note.id, wordCountText, notebookName) {
        val date = SimpleDateFormat("yyyy.MM.dd", Locale.getDefault()).format(note.updatedAt)
        val time = SimpleDateFormat("HH:mm", Locale.getDefault()).format(note.updatedAt)
        buildList {
            add("$date · $time")
            if (!notebookName.isNullOrBlank()) add(notebookName)
            add(wordCountText)
        }.joinToString(" · ")
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(WeijianTheme.White)
            .paperGrain()
    ) {
        // Column: page content (top bar / title / meta / body)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
        ) {
        // Top bar: back button + outline + focus + more menu（专注模式下整体隐藏）
        if (!focusMode) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    AppBrushIcons.ArrowBackBrush,
                    contentDescription = stringResource(R.string.back),
                    tint = WeijianTheme.AccentBlack,
                    modifier = Modifier.size(20.dp)
                )
            }
            // 搜索态：顶栏右侧整块让位给搜索框（展开式，不是另起一行）。
            // 不用另起一行的原因：找词时视线在正文与搜索框之间来回跳，
            // 搜索框贴在顶栏上，视线不用上下跑。
            if (showSearch) {
                EditorFindBar(
                    query = searchQuery,
                    onQueryChange = {
                        searchQuery = it
                        searchMatchIndex = 0
                    },
                    matchCount = searchMatches.size,
                    activeIndex = activeMatchIndex,
                    onPrev = { stepMatch(-1) },
                    onNext = { stepMatch(1) },
                    onClose = {
                        showSearch = false
                        searchQuery = ""
                        searchMatchIndex = 0
                        findHint = null
                    },
                    hint = findHint,
                    modifier = Modifier.weight(1f)
                )
            } else {
            Spacer(modifier = Modifier.weight(1f))
            // 撤销：高频动作，放顶栏（与搜索 / 大纲同级），不再挤在格式抽屉里
            if (historyManager.canUndo()) {
                IconButton(onClick = { doUndo() }) {
                    Icon(
                        AppBrushIcons.UndoBrush,
                        contentDescription = stringResource(R.string.undo),
                        tint = WeijianTheme.AccentBlack,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            // 重做：撤销的镜像，只在有可重做历史时露出（平时不占顶栏位置）
            if (historyManager.canRedo()) {
                IconButton(onClick = { doRedo() }) {
                    Icon(
                        Lucide.Redo,
                        contentDescription = stringResource(R.string.redo),
                        tint = WeijianTheme.AccentBlack,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            // 页内搜索：位置类动作（与大纲同级），长笔记里找词是高频需求
            IconButton(onClick = {
                showSearch = true
                // 首次使用给一次性提示（教 ↓ 键能跳下一个）
                scope.launch { findHint = onFirstFindHint() }
            }) {
                Icon(
                    Lucide.Search,
                    contentDescription = stringResource(R.string.editor_find),
                    tint = WeijianTheme.AccentBlack,
                    modifier = Modifier.size(19.dp)
                )
            }
            // 大纲：仅当正文含 Markdown 标题时出现（MD3 supporting-pane：手机是底部 sheet）
            if (outline.isNotEmpty()) {
                IconButton(onClick = { showOutline = true }) {
                    Icon(
                        Lucide.List,
                        contentDescription = stringResource(R.string.outline_title),
                        tint = WeijianTheme.AccentBlack,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            } // 非搜索态：撤销 / 搜索 / 大纲
            // 专注模式、收藏等低频 / 笔记级动作都收进「⋯」菜单：
            // 顶栏只留「返回 / 大纲」两个位置类动作，避免与下方工具栏、状态栏抢位置。
            // 搜索态下这个按钮仍在搜索框右边 —— 找词时也能直接分享 / 收藏 / 锁定。
            // More actions menu: focus / favorite / delete / history / share / export / lock
            Box {
                IconButton(onClick = { showEditorMenu = true }) {
                    Icon(
                        AppBrushIcons.DotsBrush,
                        contentDescription = stringResource(R.string.more),
                        tint = WeijianTheme.AccentBlack,
                        modifier = Modifier.size(20.dp)
                    )
                }
                DropdownMenu(
                    expanded = showEditorMenu,
                    onDismissRequest = { showEditorMenu = false }
                ) {
                    // 顺序：常用的在前（专注 / 收藏 / 标签 / 封面 / 提醒 / 分享 / 历史 / 锁定），
                    // 破坏性的「删除」永远排最后 —— 菜单里删除最容易被误点。
                    // 专注模式：隐藏顶栏 / 工具栏 / 状态栏，只留正文
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.editor_focus_mode)) },
                        onClick = {
                            showEditorMenu = false
                            focusMode = true
                        }
                    )
                    // 收藏：笔记级操作，不属于「格式」
                    DropdownMenuItem(
                        text = {
                            Text(
                                stringResource(if (isFavorite) R.string.remove_from_favorites else R.string.favorite)
                            )
                        },
                        onClick = {
                            showEditorMenu = false
                            onToggleFavorite()
                        }
                    )
                    // 标签：打 / 摘标签（此前只能靠导入带标签，App 里没有任何入口）
                    DropdownMenuItem(
                        text = {
                            Text(
                                stringResource(R.string.note_action_tags),
                                color = WeijianTheme.PrimaryText
                            )
                        },
                        onClick = {
                            showEditorMenu = false
                            showTagEditor = true
                        }
                    )
                    // 封面：给这篇笔记配一张头图（借鉴 jotsy 的「设为封面」）
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.note_cover)) },
                        onClick = {
                            showEditorMenu = false
                            showCoverSheet = true
                        }
                    )
                    // 提醒：笔记级操作，此前没有任何入口，提醒功能整个是死的
                    DropdownMenuItem(
                        text = {
                            Text(
                                stringResource(
                                    if (reminderAt != null) R.string.reminder_edit else R.string.reminder_set
                                )
                            )
                        },
                        onClick = {
                            showEditorMenu = false
                            showReminderPicker = true
                        }
                    )
                    // 分享：收进底部弹层（图片便签 / Markdown / 纯文本 / 导出 Markdown 文件）
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.note_action_share)) },
                        onClick = {
                            showEditorMenu = false
                            showShareOptions = true
                        }
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.note_action_history)) },
                        onClick = {
                            showEditorMenu = false
                            onShowHistory()
                        }
                    )
                    // 笔记隐私：设为隐私/取消隐私（隐私笔记不出现在普通列表，打开需隐私密码）
                    DropdownMenuItem(
                        text = {
                            Text(
                                stringResource(if (isLocked) R.string.unlock_page else R.string.lock_page),
                                color = if (isLocked) WeijianTheme.Destructive else WeijianTheme.PrimaryText
                            )
                        },
                        onClick = {
                            showEditorMenu = false
                            onToggleLock()
                        }
                    )
                    // 删除：破坏性操作，放最后
                    DropdownMenuItem(
                        text = {
                            Text(
                                stringResource(R.string.delete),
                                color = WeijianTheme.Destructive
                            )
                        },
                        onClick = {
                            showEditorMenu = false
                            showDeleteConfirm = true
                        }
                    )
                }
            }
        }
        } // 专注模式下隐藏顶栏

        // 封面：标题上方的头图
        if (AppearanceState.showCoverInDetail && note.coverUri != null) {
            AsyncImage(
                model = note.coverUri,
                contentDescription = stringResource(R.string.note_cover),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
                    .clip(RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp))
            )
        }

        val preset = AppearanceState.detailPreset

        // Title field (always editable)
        BasicTextField(
            value = title,
            onValueChange = { title = it },
            textStyle = MaterialTheme.typography.headlineSmall.copy(
                fontFamily = if (preset.serifTitle) FontFamily.Serif else FontFamily.SansSerif,
                color = WeijianTheme.AccentBlack,
                fontWeight = FontWeight.Medium,
                fontSize = preset.titleSizeSp.sp,
                textAlign = if (preset.centerTitle) TextAlign.Center else TextAlign.Start
            ),
            cursorBrush = SolidColor(WeijianTheme.PrimaryText),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            decorationBox = { inner ->
                Box {
                    if (title.isBlank()) {
                        Text(
                            stringResource(R.string.untitled_note),
                            color = WeijianTheme.TertiaryText,
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontFamily = if (preset.serifTitle) FontFamily.Serif else FontFamily.SansSerif,
                                fontWeight = FontWeight.Medium,
                                fontSize = preset.titleSizeSp.sp,
                                textAlign = if (preset.centerTitle) TextAlign.Center else TextAlign.Start
                            )
                        )
                    }
                    inner()
                }
            }
        )

        // 元信息页脚：日期 · 笔记本 · 字数（MD3：元信息放下方，正文画布才干净）

        HorizontalDivider(color = WeijianTheme.Separator, thickness = 0.5.dp)

        // Attachments: visible cards (image / audio) below the title, above the body
        if (attachments.isNotEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                attachments.forEach { att ->
                    when (att.type) {
                        "image" -> ImageAttachmentCard(att, onDeleteAttachment)
                        "audio" -> AudioAttachmentCard(att, onPlayAudio, onDeleteAttachment)
                    }
                }
            }
        }

        // Content area
        // 用 Column 而不是 Box：Box 里正文与「相关笔记」会叠在同一位置（正文在滚动容器里
        // 高度塌成 0、文字溢出绘制，反链块又贴在左上角 → 两块字重叠）。
        // Column 让正文先排、反链跟在正文后面，和正文一起滚动。
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                // 窄栏预设：正文收成一条窄列，读起来不跳行
                .padding(horizontal = if (preset.narrowColumn) 28.dp else 0.dp)
                .verticalScroll(contentScrollState)
                .drawBehind {
                    if (!isEditMode) {
                        when (if (note.skinId != "classic") note.skinId else if (AppearanceState.detailPreset.paperTexture) "lined" else note.skinId) {
                            "lined" -> {
                                val lineSpacing = 28f
                                var y = lineSpacing
                                while (y < size.height) {
                                    drawLine(
                                        color = WeijianTheme.Separator,
                                        start = Offset(0f, y),
                                        end = Offset(size.width, y),
                                        strokeWidth = 1f
                                    )
                                    y += lineSpacing
                                }
                            }
                            "grid" -> {
                                val spacing = 28f
                                var y = spacing
                                while (y < size.height) {
                                    drawLine(WeijianTheme.Separator, Offset(0f, y), Offset(size.width, y), 0.5f)
                                    y += spacing
                                }
                                var x = spacing
                                while (x < size.width) {
                                    drawLine(WeijianTheme.Separator, Offset(x, 0f), Offset(x, size.height), 0.5f)
                                    x += spacing
                                }
                            }
                            "dotted" -> {
                                val spacing = 24f
                                var y = spacing
                                while (y < size.height) {
                                    var x = spacing
                                    while (x < size.width) {
                                        drawCircle(WeijianTheme.TertiaryText.copy(alpha = 0.3f), 1.5f, Offset(x, y))
                                        x += spacing
                                    }
                                    y += spacing
                                }
                            }
                            "cream" -> {
                                drawRect(WeijianTheme.TopBarCream.copy(alpha = 0.5f))
                            }
                        }
                    }
                }
                .padding(horizontal = 20.dp, vertical = 14.dp)
                .padding(bottom = if (isEditMode) 72.dp else 0.dp)
        ) {
            if (isEditMode) {
                // Edit mode: WYSIWYG（透明标记渲染，标记字符隐藏、内容带样式，光标 1:1 对齐）
                BasicTextField(
                    value = contentTfv,
                    onValueChange = {
                        contentTfv = it
                        // 敲下 [[ 触发块引用选择器（Logseq / Obsidian 的肌肉记忆）
                        val trigger = BlockRefText.detectLinkTrigger(it.text, it.selection.start)
                        if (trigger >= 0) {
                            linkPickAnchor = trigger
                            showBlockPicker = true
                        }
                    },
                    textStyle = MaterialTheme.typography.bodyLarge.copy(
                        color = WeijianTheme.PrimaryText,
                        lineHeight = (if (preset.bodyLineHeightSp > 0) preset.bodyLineHeightSp else 26).sp,
                        fontSize = fontSize.sp
                    ),
                    cursorBrush = SolidColor(WeijianTheme.PrimaryText),
                    visualTransformation = WysiwygTransformation,
                    onTextLayout = { editLayout = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        // 滚动容器里高度无界，fillMaxSize 会把正文压成 0 高；给一个最小高度，
                        // 正文短时空白处也能点到、能获得焦点
                        .heightIn(min = 240.dp)
                        .onGloballyPositioned { editFieldTop = it.positionInParent().y }
                        .onFocusChanged { contentHasFocus = it.isFocused }
                        .onKeyEvent { event ->
                        if (!isEditMode) return@onKeyEvent false
                        if (event.type == KeyEventType.KeyDown) {
                            // 快捷键查表（util/ShortcutMap）：mac 用 ⌘，其它平台用 Ctrl
                            val pressed = buildSet {
                                if (event.isCtrlPressed) add(ShortcutMap.Modifier.CTRL)
                                if (event.isMetaPressed) add(ShortcutMap.Modifier.META)
                                if (event.isShiftPressed) add(ShortcutMap.Modifier.SHIFT)
                                if (event.isAltPressed) add(ShortcutMap.Modifier.ALT)
                            }
                            val keyName = ShortcutMap.keyNameFromCode(event.key.keyCode)
                                ?: return@onKeyEvent false
                            // 拼音候选没上屏、或撤销该由输入框自己处理时，让位（见 ShortcutMap.shouldYield）
                            val composing = contentTfv.composition != null
                            fun hit(action: ShortcutMap.Action) =
                                !ShortcutMap.shouldYield(action, composing, contentHasFocus) &&
                                    ShortcutMap.matchesAndroid(action, keyName, pressed)
                            when {
                                hit(ShortcutMap.Action.BOLD) -> { applyAction(EditorAction.Bold); true }
                                hit(ShortcutMap.Action.ITALIC) -> { applyAction(EditorAction.Italic); true }
                                hit(ShortcutMap.Action.UNDERLINE) -> { applyAction(EditorAction.Underline); true }
                                hit(ShortcutMap.Action.SAVE) -> { flushSave(); true }
                                hit(ShortcutMap.Action.UNDO) -> { doUndo(); true }
                                hit(ShortcutMap.Action.REDO) -> { doRedo(); true }
                                else -> false
                            }
                        } else false
                    },
                    decorationBox = { inner ->
                        Box {
                            if (contentTfv.text.isBlank()) {
                                Text(
                                    stringResource(R.string.input_note_content),
                                    color = WeijianTheme.TertiaryText,
                                    style = MaterialTheme.typography.bodyLarge
                                )
                            }
                            inner()
                        }
                    }
                )
            } else {
                // View mode: Markdown rendering（预览态直接交互：点击 to-do 勾选、点击格式 span 切换）
                MarkdownContent(
                    text = contentTfv.text,
                    isPlaceholder = contentTfv.text.isBlank(),
                    onPageLink = onPageLink,
                    onToggleTask = ::toggleTaskState,
                    onToggleStyle = ::toggleStyleState,
                    onColumnTop = { previewColumnTop = it },
                    onHeadingTop = { lineIndex, top -> previewHeadingTops[lineIndex] = top },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // 反向链接：引用了本笔记的其它笔记
            if (backlinks.isNotEmpty()) {
                Spacer(Modifier.height(20.dp))
                HorizontalDivider(color = WeijianTheme.Separator, thickness = 0.5.dp)
                Spacer(Modifier.height(14.dp))
                Text(
                    text = stringResource(R.string.link_related_notes),
                    style = AppType.Heading,
                    color = WeijianTheme.SecondaryText
                )
                Spacer(Modifier.height(6.dp))
                backlinks.forEach { linked ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenBacklink(linked) }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = linked.title.ifBlank { stringResource(R.string.untitled_note) },
                            style = AppType.Body,
                            color = WeijianTheme.AccentBlack,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Icon(
                            imageVector = Lucide.ChevronRight,
                            contentDescription = null,
                            tint = WeijianTheme.TertiaryText,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            // 未链接提及：提到了本篇但没建链的笔记（Logseq 的 Unlinked References）
            if (unlinkedMentions.isNotEmpty()) {
                Spacer(Modifier.height(20.dp))
                HorizontalDivider(color = WeijianTheme.Separator, thickness = 0.5.dp)
                Spacer(Modifier.height(14.dp))
                Text(
                    text = stringResource(R.string.link_unlinked_mentions),
                    style = AppType.Heading,
                    color = WeijianTheme.SecondaryText
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = stringResource(R.string.link_unlinked_mentions_hint),
                    style = AppType.Caption,
                    color = WeijianTheme.TertiaryText
                )
                Spacer(Modifier.height(6.dp))
                unlinkedMentions.forEach { mentioned ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenBacklink(mentioned) }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = mentioned.title.ifBlank { stringResource(R.string.untitled_note) },
                            style = AppType.Body,
                            color = WeijianTheme.AccentBlack,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Icon(
                            imageVector = Lucide.ChevronRight,
                            contentDescription = null,
                            tint = WeijianTheme.TertiaryText,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            // 底部浮动工具栏叠在内容区之上，留一段可滚动空白把末尾内容顶到工具栏上方
            if (isEditMode) {
                Spacer(Modifier.height(96.dp))
            }
        }
        } // Column end

        // 底部区：格式工具栏 + 元信息状态栏
        // MD3：底部操作区是一个整体面板 —— 工具行与状态行同宽、同表面，中间一条分隔线，
        // 不要再做成两个各自独立的全宽条（那样左右不对齐、看着也散）。
        // windowInsetsPadding：键盘弹出时贴键盘；键盘收起时贴导航栏上沿（union 取较大值）
        if (!focusMode) {
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
            ) {
                Surface(
                    color = WeijianTheme.Surface,
                    // 底部两角不圆：面板要一直铺到屏幕底，导航栏那条也是同一块白 ——
                    // 圆角 + 留白会让最下面露出页面底色，看着像颜色不一致
                    shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(6.dp, RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp))
                ) {
                    Column(
                        // 键盘弹出时贴键盘；键盘收起时贴导航栏上沿（union 取较大值）
                        modifier = Modifier
                            .windowInsetsPadding(WindowInsets.ime.union(WindowInsets.navigationBars))
                    ) {
                        if (isEditMode) {
                            EditorBottomToolbar(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                checklistActive = contentTfv.text
                                    .substring(0, contentTfv.selection.start.coerceIn(0, contentTfv.text.length))
                                    .substringAfterLast('\n')
                                    .let { it.startsWith("- [ ]") || it.startsWith("- [x]", ignoreCase = true) },
                                strikethroughActive = enclosingRegion(
                                    contentTfv.text, contentTfv.selection.start, "~~", "~~"
                                ) != null,
                                onAction = { action ->
                                    when (action) {
                                        EditorAction.Link -> showLinkDialog = true
                                        else -> applyAction(action)
                                    }
                                },
                                onOpenFormatSheet = { showFormatSheet = true },
                                onRecordVoice = onRecordVoice,
                                onInsertImage = onInsertImage
                            )
                            HorizontalDivider(
                                color = WeijianTheme.Separator,
                                modifier = Modifier.padding(horizontal = 12.dp)
                            )
                        }
                        EditorStatusBar(
                            metaInfo = metaInfo,
                            isEditMode = isEditMode,
                            onEditModeChange = { isEditMode = it }
                        )
                    }
                }
            }
        }
    }

    // 专注模式：返回键先退出专注，再退出编辑器
    BackHandler(enabled = focusMode) { focusMode = false }

    // 块引用选择器：正文里输入 [[ 触发，选中段落插入 [[标题#^blk_x]]
    if (showBlockPicker) {
        BlockLinkPickerDialog(
            notes = allNotes,
            onResolveBlockId = onResolveBlockId,
            onInsert = { text -> insertBlockRef(text) },
            onDismiss = {
                showBlockPicker = false
                linkPickAnchor = -1
            }
        )
    }

    // 格式抽屉：低频块级格式收在这里
    if (showFormatSheet) {
        EditorFormatSheet(
            fontSize = fontSize,
            onAction = { action ->
                showFormatSheet = false
                if (action == EditorAction.Link) showLinkDialog = true else applyAction(action)
            },
            onDecreaseFontSize = { if (fontSize > 15) fontSize-- },
            onIncreaseFontSize = { if (fontSize < 24) fontSize++ },
            onDismiss = { showFormatSheet = false }
        )
    }

    // 标签抽屉：给这篇笔记打 / 摘标签
    if (showTagEditor) {
        TagEditorSheet(
            currentTags = noteTags,
            suggestions = tagSuggestions,
            onSave = { tags ->
                onSaveTags(tags)
            },
            onDismiss = { showTagEditor = false }
        )
    }

    // 封面选择
    if (showCoverSheet) {
        CoverSheet(
            currentCover = note.coverUri,
            noteImages = noteImages,
            onPickFromGallery = { coverImagePicker.launch("image/*") },
            onPickImage = { uri -> onSetCover(uri) },
            onRemove = { onSetCover(null) },
            onDismiss = { showCoverSheet = false }
        )
    }

    // 设置提醒：预设档位（1 分钟后 / 1 小时后 / 今晚 / 明天）+ 自定义 + 清除
    if (showReminderPicker) {
        ReminderPickerSheet(
            currentReminderAt = reminderAt,
            onPick = { time ->
                reminderAt = time
                onSetReminder(time)
            },
            onDismiss = { showReminderPicker = false }
        )
    }

    // 大纲弹层：列出正文标题层级，点击跳转到对应章节
    if (showOutline) {
        ModalBottomSheet(onDismissRequest = { showOutline = false }) {
            Column(Modifier.padding(horizontal = 20.dp)) {
                Text(
                    text = stringResource(R.string.outline_title),
                    style = AppType.Heading,
                    color = WeijianTheme.AccentBlack
                )
                Spacer(Modifier.height(4.dp))
                LazyColumn(Modifier.heightIn(max = 380.dp)) {
                    items(outline, key = { it.lineIndex }) { entry ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { jumpToOutline(entry) }
                                .padding(start = ((entry.level - 1) * 14).dp, top = 10.dp, bottom = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = entry.title.ifBlank { stringResource(R.string.untitled_note) },
                                style = AppType.Body,
                                color = if (entry.level <= 2) WeijianTheme.PrimaryText else WeijianTheme.SecondaryText,
                                fontWeight = if (entry.level == 1) FontWeight.SemiBold else FontWeight.Normal,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                Spacer(Modifier.height(28.dp))
            }
        }
    }

    // Link insert dialog
    if (showLinkDialog) {
        LinkInsertDialog(
            onDismiss = { showLinkDialog = false },
            onConfirm = { url ->
                showLinkDialog = false
                // 拼音候选还没上屏时改文本会把候选区抹掉
                if (contentTfv.composition != null) return@LinkInsertDialog
                // URL 直接交给动作拼装；不再全文找占位符替换（会改到文首的旧链接）
                contentTfv = applyEditorAction(
                    contentTfv,
                    EditorAction.Link,
                    linkTextPlaceholder = linkTextPlaceholderStr,
                    linkUrl = url
                )
                historyManager.push(contentTfv.text)
            }
        )
    }

    // Delete confirmation dialog
    if (showDeleteConfirm) {
        AppleAlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = {
                Text(
                    stringResource(R.string.delete_note),
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Medium,
                    fontSize = 18.sp,
                    color = WeijianTheme.AccentBlack
                )
            },
            text = { Text(stringResource(R.string.delete_note_message)) },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteConfirm = false
                    onDelete()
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
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text(
                        stringResource(R.string.cancel),
                        color = WeijianTheme.SecondaryText,
                        fontFamily = FontFamily.Serif
                    )
                }
            }
        )
    }

    // 分享方式选择（底部弹层）
    if (showShareOptions) {
        ShareOptionsSheet(
            onDismiss = { showShareOptions = false },
            onShareImage = {
                showShareOptions = false
                scope.launch {
                    shareBitmap = withContext(Dispatchers.IO) {
                        NoteShareImage.render(context, title, contentTfv.text)
                    }
                    showShareDialog = true
                }
            },
            onShareMarkdown = {
                showShareOptions = false
                NoteShareImage.shareText(
                    context,
                    buildMarkdownExport(
                        title = title,
                        content = contentTfv.text,
                        tags = note.tags,
                        createdAt = note.createdAt,
                        updatedAt = note.updatedAt
                    ),
                    asMarkdown = true,
                    title = title
                )
            },
            // 导出 Markdown 文件：系统文件选择器保存，数据归用户所有
            onExportMarkdown = { exportMarkdownLauncher.launch("${safeFileName(title)}.md") },
            onSharePlainText = {
                showShareOptions = false
                NoteShareImage.shareText(
                    context,
                    buildString {
                        if (title.isNotBlank()) append(title).append("\n\n")
                        append(contentTfv.text)
                    },
                    asMarkdown = false,
                    title = title
                )
            }
        )
    }

    // 分享预览对话框（杂志报刊风内容：图片 / PDF 双格式，仅保存与分享）
    if (showShareDialog) {
        val bmp = shareBitmap
        var shareIsImage by remember { mutableStateOf(true) }
        // PDF 导出参数：纸型 + 内容密度
        var pdfPaper by remember { mutableStateOf(NoteShareImage.Paper.A4) }
        var pdfDensity by remember { mutableStateOf(NoteShareImage.Density.NORMAL) }
        // PDF 在选中 PDF 格式时惰性生成（临时文件）
        val pdfFile = remember(shareIsImage, pdfPaper, pdfDensity) {
            if (shareIsImage) null
            else NoteShareImage.renderPdf(
                context, title, contentTfv.text,
                NoteShareImage.PdfOptions(pdfPaper, pdfDensity)
            )
        }
        Dialog(onDismissRequest = { showShareDialog = false }) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = WeijianTheme.White
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Spacer(Modifier.height(2.dp))
                    ShareFormatSegmentedControl(isImage = shareIsImage, onIsImageChange = { shareIsImage = it })
                    Spacer(Modifier.height(14.dp))
                    if (shareIsImage) {
                        if (bmp != null) {
                            Image(
                                bitmap = bmp.asImageBitmap(),
                                contentDescription = null,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(max = 380.dp)
                                    .clip(RoundedCornerShape(14.dp)),
                                contentScale = ContentScale.Fit
                            )
                        }
                    } else {
                        // 导出参数：纸型 + 内容密度（一次选完，不做多步向导）
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            PdfOptionChips(
                                label = stringResource(R.string.pdf_option_paper),
                                options = NoteShareImage.Paper.entries.map { it to it.name },
                                selected = pdfPaper,
                                onSelect = { pdfPaper = it }
                            )
                            PdfOptionChips(
                                label = stringResource(R.string.pdf_option_density),
                                options = NoteShareImage.Density.entries.map { it to it.name },
                                selected = pdfDensity,
                                onSelect = { pdfDensity = it }
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 140.dp),
                            shape = RoundedCornerShape(14.dp),
                            color = WeijianTheme.Background
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    Lucide.FileText,
                                    contentDescription = null,
                                    tint = WeijianTheme.SecondaryText,
                                    modifier = Modifier.size(40.dp)
                                )
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    stringResource(R.string.share_pdf_preview_hint),
                                    color = WeijianTheme.SecondaryText,
                                    fontFamily = FontFamily.Serif,
                                    fontSize = 14.sp,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(18.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(onClick = {
                            if (shareIsImage) {
                                bmp?.let { NoteShareImage.saveToGallery(context, it) }
                            } else {
                                pdfFile?.let { NoteShareImage.savePdf(context, it) }
                            }
                        }) {
                            Text(stringResource(R.string.share_save), color = WeijianTheme.AccentBlack, fontFamily = FontFamily.Serif)
                        }
                        TextButton(onClick = {
                            if (shareIsImage) {
                                bmp?.let { NoteShareImage.share(context, it) }
                            } else {
                                pdfFile?.let { NoteShareImage.sharePdf(context, it) }
                            }
                        }) {
                            Text(stringResource(R.string.note_action_share), color = WeijianTheme.AccentBlack, fontFamily = FontFamily.Serif)
                        }
                    }
                }
            }
        }
    }
}

// -------------------- Edit/Preview segmented pill --------------------

@Composable
private fun EditPreviewSegmentedControl(
    isEditMode: Boolean,
    onEditModeChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(WeijianTheme.TrackSurface)
            .padding(2.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Edit segment
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .background(if (isEditMode) WeijianTheme.AccentBlack else Color.Transparent)
                .clickable { onEditModeChange(true) }
                .padding(horizontal = 12.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                stringResource(R.string.edit),
                color = if (isEditMode) WeijianTheme.White else WeijianTheme.SecondaryText,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
        }
        // Preview segment
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .background(if (!isEditMode) WeijianTheme.AccentBlack else Color.Transparent)
                .clickable { onEditModeChange(false) }
                .padding(horizontal = 12.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                stringResource(R.string.preview),
                color = if (!isEditMode) WeijianTheme.White else WeijianTheme.SecondaryText,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

// -------------------- Share format segmented pill --------------------

@Composable
private fun ShareFormatSegmentedControl(
    isImage: Boolean,
    onIsImageChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(WeijianTheme.TrackSurface)
            .padding(2.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ShareFormatSegment(
            label = stringResource(R.string.share_format_image),
            selected = isImage
        ) { onIsImageChange(true) }
        ShareFormatSegment(
            label = stringResource(R.string.share_format_pdf),
            selected = !isImage
        ) { onIsImageChange(false) }
    }
}

@Composable
private fun ShareFormatSegment(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) WeijianTheme.AccentBlack else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 24.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            label,
            color = if (selected) WeijianTheme.White else WeijianTheme.SecondaryText,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

// -------------------- Attachment Cards --------------------

@Composable
private fun ImageAttachmentCard(att: Attachment, onDelete: (Attachment) -> Unit) {
    Surface(
        color = WeijianTheme.Background,
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            AsyncImage(
                model = att.uri,
                contentDescription = att.name,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 340.dp)
                    .background(WeijianTheme.White)
                    .clip(RoundedCornerShape(12.dp))
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = att.name,
                    color = WeijianTheme.TertiaryText,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = { onDelete(att) }) {
                    Icon(
                        Lucide.Trash2,
                        contentDescription = stringResource(R.string.attachment_delete),
                        tint = WeijianTheme.Destructive,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun AudioAttachmentCard(
    att: Attachment,
    onPlayAudio: (Attachment) -> Unit,
    onDelete: (Attachment) -> Unit
) {
    Surface(
        color = WeijianTheme.Background,
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { onPlayAudio(att) }) {
                Icon(
                    Lucide.Play,
                    contentDescription = stringResource(R.string.play),
                    tint = WeijianTheme.AccentBlack,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = att.name,
                    color = WeijianTheme.SecondaryText,
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = formatFileSize(att.size),
                    color = WeijianTheme.TertiaryText,
                    fontSize = 11.sp
                )
            }
            IconButton(onClick = { onDelete(att) }) {
                Icon(
                    Lucide.Trash2,
                    contentDescription = stringResource(R.string.attachment_delete),
                    tint = WeijianTheme.Destructive,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

// -------------------- Bottom Toolbar --------------------

private const val TOOLBAR_BUTTON_SIZE = 38

/**
 * 编辑器状态栏（元信息页脚）：左 = 日期 · 笔记本 · 字数，右 = 编辑 / 预览切换。
 *
 * 2026 年笔记 App 模式矩阵把编辑器标准构成列为
 * 「标题字段 → 正文画布 → 附件行 → 上下文格式工具栏 → 溢出菜单 → **元信息页脚**」，
 * 并警告「正文画布被常驻功能堆满」是头号反模式。元信息放页脚，正文区才安静。
 */
@Composable
private fun EditorStatusBar(
    metaInfo: String,
    isEditMode: Boolean,
    onEditModeChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (AppearanceState.detailPreset.showMetaFooter) Text(
            text = metaInfo,
            style = AppType.Caption,
            color = WeijianTheme.TertiaryText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        TextButton(
            onClick = { onEditModeChange(!isEditMode) },
            modifier = Modifier.padding(horizontal = 4.dp)
        ) {
            Text(
                text = stringResource(if (isEditMode) R.string.preview else R.string.edit),
                style = AppType.Caption,
                color = WeijianTheme.AccentBlack
            )
        }
    }
}

/**
 * 页内搜索条：输入词 + 命中计数 + 上一个 / 下一个 / 关闭。
 *
 * 参照 Markor 的 `TextSearchHandler`（调研见方案文档 §2.11）：命中的位置随正文变化重算，
 * 跳转时选中命中并滚动到所在行 —— 把「找到词」变成「跳到词」。
 *
 * 现在直接嵌在顶栏里（展开式），不再另起一行 —— 找词时视线不用在正文与搜索框之间上下跑。
 * 键盘 ↓ 直接跳下一个命中（外接键盘用户最常用的手势，不用去够按钮）。
 */
@Composable
private fun EditorFindBar(
    query: String,
    onQueryChange: (String) -> Unit,
    matchCount: Int,
    activeIndex: Int,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    /** 首次使用提示：告诉用户 ↓ 键能跳下一个（只显示一次） */
    hint: String? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        val focusRequester = remember { FocusRequester() }
        // 打开即聚焦：用户是来「找词」的，不必先点一下输入框
        LaunchedEffect(Unit) { focusRequester.requestFocus() }
        BasicTextField(
            value = query,
            onValueChange = onQueryChange,
            textStyle = AppType.Body.copy(color = WeijianTheme.PrimaryText),
            cursorBrush = SolidColor(WeijianTheme.PrimaryText),
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            modifier = Modifier
                .weight(1f)
                .focusRequester(focusRequester)
                .background(WeijianTheme.TrackSurface, RoundedCornerShape(10.dp))
                .padding(horizontal = 10.dp, vertical = 7.dp)
                // ↓ 直接跳下一个命中；↑ 跳上一个 —— 外接键盘用户最常用的手势，
                // 不用在输入框和「下一个」按钮之间来回伸手。
                .onKeyEvent { event ->
                    if (event.type != KeyEventType.KeyDown) return@onKeyEvent false
                    when (event.key) {
                        Key.DirectionDown -> { onNext(); true }
                        Key.DirectionUp -> { onPrev(); true }
                        else -> false
                    }
                },
            decorationBox = { inner ->
                Box {
                    if (query.isEmpty()) {
                        Text(
                            text = hint ?: stringResource(R.string.editor_find_hint),
                            style = AppType.Body,
                            color = WeijianTheme.TertiaryText
                        )
                    }
                    inner()
                }
            }
        )
        // 命中计数：没有命中时也显示，让用户知道「搜过了但没有」
        Text(
            text = if (matchCount > 0) "${activeIndex + 1}/$matchCount" else "0",
            style = AppType.Caption,
            color = WeijianTheme.TertiaryText,
            modifier = Modifier.padding(horizontal = 4.dp)
        )
        IconButton(onClick = onPrev, enabled = matchCount > 0) {
            Icon(
                imageVector = Lucide.ChevronUp,
                contentDescription = stringResource(R.string.editor_find_prev),
                tint = if (matchCount > 0) WeijianTheme.AccentBlack else WeijianTheme.Outline,
                modifier = Modifier.size(18.dp)
            )
        }
        IconButton(onClick = onNext, enabled = matchCount > 0) {
            Icon(
                imageVector = Lucide.ChevronDown,
                contentDescription = stringResource(R.string.editor_find_next),
                tint = if (matchCount > 0) WeijianTheme.AccentBlack else WeijianTheme.Outline,
                modifier = Modifier.size(18.dp)
            )
        }
        IconButton(onClick = onClose) {
            Icon(
                imageVector = Lucide.X,
                contentDescription = stringResource(R.string.close),
                tint = WeijianTheme.TertiaryText,
                modifier = Modifier.size(17.dp)
            )
        }
    }
}

/**
 * 上下文格式工具栏：常驻待办 / 删除线 / 语音 / 图片 + 一个「格式」入口；
 * 待办与删除线带 active 高亮（光标处已带该标记时点亮）。
 *
 * 其余格式（粗 / 斜 / 下划 / 链接 / 标题 / 列表 / 引用 / 代码 / 表格 / 分割线 / 字号）
 * 收进格式抽屉 —— 让格式与分享、导出只在相关时才露出。
 *
 * 表面由外层底部面板统一提供，这里只管按钮的排布（靠左，与下方状态栏左对齐）。
 */
@Composable
private fun EditorBottomToolbar(
    modifier: Modifier = Modifier,
    onAction: (EditorAction) -> Unit,
    onOpenFormatSheet: () -> Unit,
    /** 给当前笔记录一段语音 */
    onRecordVoice: () -> Unit,
    /** 往当前笔记插一张图片 */
    onInsertImage: () -> Unit,
    /** 光标已在待办行里 */
    checklistActive: Boolean = false,
    /** 光标已在删除线标记里 */
    strikethroughActive: Boolean = false
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 四格常驻：待办 / 删除线 / 语音 / 图片（粗斜下划与链接都收进「格式」面板）
        ToolbarButton(icon = Lucide.Checklist, label = stringResource(R.string.checklist), active = checklistActive, onClick = { onAction(EditorAction.Checklist) })
        ToolbarButton(icon = Lucide.Strikethrough, label = stringResource(R.string.strikethrough), active = strikethroughActive, onClick = { onAction(EditorAction.Strikethrough) })
        ToolbarButton(icon = Lucide.Mic, label = stringResource(R.string.voice), onClick = onRecordVoice)
        ToolbarButton(icon = Lucide.Image, label = stringResource(R.string.add_image), onClick = onInsertImage)

        Spacer(modifier = Modifier.width(2.dp))

        // 格式：其余块级格式收进抽屉
        Surface(
            color = WeijianTheme.AccentSoft,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.clickable { onOpenFormatSheet() }
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Lucide.FormatSize,
                    contentDescription = null,
                    tint = WeijianTheme.AccentBlack,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(5.dp))
                Text(
                    text = stringResource(R.string.editor_format_more),
                    style = AppType.Caption,
                    color = WeijianTheme.AccentBlack
                )
            }
        }
    }
}

/** 格式抽屉里的一格 */
private data class FormatCell(
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val label: String,
    /** 无障碍朗读用的完整文案；格子里的短标签（如「A+」）读起来不清楚 */
    val desc: String = label,
    val enabled: Boolean = true,
    val onClick: () -> Unit
)

/** 格式抽屉：低频块级格式收在这里，点一下即插入并关闭。 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EditorFormatSheet(
    fontSize: Int,
    onAction: (EditorAction) -> Unit,
    onDecreaseFontSize: () -> Unit,
    onIncreaseFontSize: () -> Unit,
    onDismiss: () -> Unit
) {
    // 这里只放**块级格式**与排版；收藏、专注、撤销这类动作在顶栏 /「⋯」菜单里，
    // 避免同一个动作在两个地方出现（用户会不知道该点哪个）。
    // 12 格 = 3×4；标题 / 列表 / 分割线是工具栏审计补回的入口（精简成 9 格时被误删）。
    val cells = listOf(
        // 粗 / 斜 / 下划 / 链接从底部工具栏搬进来（工具栏那四格换成待办、删除线、语音、图片）
        FormatCell(AppBrushIcons.BoldBrush, stringResource(R.string.bold)) { onAction(EditorAction.Bold) },
        FormatCell(AppBrushIcons.ItalicBrush, stringResource(R.string.italic)) { onAction(EditorAction.Italic) },
        FormatCell(AppBrushIcons.UnderlineBrush, stringResource(R.string.underline)) { onAction(EditorAction.Underline) },
        FormatCell(Lucide.Link, stringResource(R.string.link)) { onAction(EditorAction.Link) },
        FormatCell(Lucide.Heading, stringResource(R.string.heading)) { onAction(EditorAction.Heading) },
        FormatCell(Lucide.List, stringResource(R.string.list)) { onAction(EditorAction.List) },
        FormatCell(Lucide.Quote, stringResource(R.string.quote)) { onAction(EditorAction.Quote) },
        FormatCell(Lucide.Code, stringResource(R.string.code)) { onAction(EditorAction.Code) },
        FormatCell(Lucide.Minus, stringResource(R.string.divider)) { onAction(EditorAction.Divider) },
        FormatCell(Lucide.Table, stringResource(R.string.table)) { onAction(EditorAction.Table) },
        FormatCell(
            AppBrushIcons.MinusBrush,
            stringResource(R.string.editor_font_smaller_short),
            desc = stringResource(R.string.editor_font_smaller),
            enabled = fontSize > 15
        ) { onDecreaseFontSize() },
        FormatCell(
            AppBrushIcons.PlusBrush,
            stringResource(R.string.editor_font_larger_short),
            desc = stringResource(R.string.editor_font_larger),
            enabled = fontSize < 24
        ) { onIncreaseFontSize() }
    )

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(Modifier.padding(start = 20.dp, end = 12.dp, bottom = 28.dp)) {
            // 标题行右侧要有明确的关闭按钮：光靠下滑或点外面，用户不知道从哪退
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.editor_format_more),
                    style = AppType.Heading,
                    color = WeijianTheme.PrimaryText,
                    modifier = Modifier.weight(1f)
                )
                // 当前字号：A− / A+ 两格只有增减没有读数，用户不知道现在是多少
                Text(
                    text = stringResource(R.string.editor_font_size_current, fontSize),
                    style = AppType.Caption,
                    color = WeijianTheme.SecondaryText,
                    modifier = Modifier.padding(end = 8.dp)
                )
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Lucide.X,
                        contentDescription = stringResource(R.string.close),
                        tint = WeijianTheme.TertiaryText,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            cells.chunked(3).forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    row.forEach { cell ->
                        FormatSheetCell(cell = cell, modifier = Modifier.weight(1f))
                    }
                    repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
                }
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}

/** 格式抽屉里的一格：图标 + 文案 */
@Composable
private fun FormatSheetCell(cell: FormatCell, modifier: Modifier = Modifier) {
    Surface(
        color = if (cell.enabled) WeijianTheme.SurfaceAlt else WeijianTheme.Background,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier.clickable(enabled = cell.enabled) { cell.onClick() }
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = cell.icon,
                contentDescription = null,
                tint = if (cell.enabled) WeijianTheme.AccentBlack else WeijianTheme.TertiaryText,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.height(5.dp))
            Text(
                text = cell.label,
                style = AppType.Caption,
                color = if (cell.enabled) WeijianTheme.SecondaryText else WeijianTheme.TertiaryText,
                maxLines = 1,
                modifier = Modifier.semantics { contentDescription = cell.desc }
            )
        }
    }
}

@Composable
private fun ToolbarButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
    destructive: Boolean = false,
    /** 光标处已带该格式（如待办行 / 删除线内）时点亮，让「开没开」一眼可见 */
    active: Boolean = false,
    tintOverride: Color? = null
) {
    val contentColor = tintOverride ?: when {
        !enabled -> WeijianTheme.TertiaryText
        active -> WeijianTheme.AccentBlack
        destructive -> WeijianTheme.Destructive
        else -> WeijianTheme.SecondaryText
    }
    Surface(
        color = if (active) WeijianTheme.AccentSoft else WeijianTheme.Background,
        shape = CircleShape
    ) {
        IconButton(
            onClick = onClick,
            enabled = enabled,
            modifier = Modifier.size(TOOLBAR_BUTTON_SIZE.dp)
        ) {
            Icon(
                icon,
                contentDescription = label,
                tint = contentColor,
                modifier = Modifier.size(19.dp)
            )
        }
    }
}

// -------------------- Markdown Renderer --------------------

@Composable
private fun MarkdownContent(
    text: String,
    isPlaceholder: Boolean,
    onPageLink: ((String) -> Unit)? = null,
    onToggleTask: ((lineIndex: Int, checked: Boolean) -> Unit)? = null,
    onToggleStyle: ((lineIndex: Int, style: MarkdownStyleType, renderedText: String) -> Unit)? = null,
    onColumnTop: ((Float) -> Unit)? = null,
    onHeadingTop: ((lineIndex: Int, top: Float) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    if (isPlaceholder) {
        Text(
            text = stringResource(R.string.input_note_content),
            color = WeijianTheme.TertiaryText,
            style = MaterialTheme.typography.bodyLarge,
            modifier = modifier
        )
        return
    }

    val lines = text.split("\n")
    var inCodeBlock = false
    var codeBlockLanguage = ""
    val codeBlockLines = mutableListOf<String>()
    val processedContent = mutableListOf<MarkdownBlock>()
    var tableLines = mutableListOf<String>()

    fun flushCodeBlock() {
        if (codeBlockLines.isNotEmpty()) {
            processedContent.add(
                MarkdownBlock.CodeBlock(codeBlockLines.joinToString("\n"), codeBlockLanguage)
            )
            codeBlockLines.clear()
        }
        codeBlockLanguage = ""
    }

    fun flushTable() {
        if (tableLines.size >= 2) {
            val headerLine = tableLines[0]
            val separatorLine = tableLines[1]
            val headers = headerLine.trim('|').split("|").map { it.trim() }
            val isSeparator = separatorLine.trim().all { c -> c == '|' || c == '-' || c == ' ' || c == ':' }
            if (isSeparator && headers.isNotEmpty()) {
                val rows = tableLines.drop(2).map { line ->
                    line.trim('|').split("|").map { it.trim() }
                }
                processedContent.add(MarkdownBlock.Table(headers, rows))
            } else {
                // Not a valid table, treat lines as paragraphs
                tableLines.forEach { processedContent.add(MarkdownBlock.Paragraph(it, -1)) }
            }
        } else {
            tableLines.forEach { processedContent.add(MarkdownBlock.Paragraph(it, -1)) }
        }
        tableLines = mutableListOf()
    }

    lines.forEachIndexed { lineNumber, line ->
        val trimmed = line.trim()
        if (trimmed.startsWith("```")) {
            flushTable()
            if (inCodeBlock) {
                flushCodeBlock()
            }
            inCodeBlock = !inCodeBlock
            if (inCodeBlock) {
                codeBlockLanguage = trimmed.removePrefix("```").trim()
            }
            return@forEachIndexed
        }
        if (inCodeBlock) {
            codeBlockLines.add(line)
            return@forEachIndexed
        }

        // Collect table lines
        if (trimmed.startsWith("|") && trimmed.endsWith("|")) {
            tableLines.add(line)
            return@forEachIndexed
        } else if (tableLines.isNotEmpty()) {
            flushTable()
        }

        // 行分类交给纯函数（util/MarkdownLineParser）：空列表项 / 空待办 / 空引用 / 空序号
        // 在这里被正确归类，不会掉进段落分支渲染成字面量符号
        val parsed = MarkdownLineParser.classify(line)
        when (parsed.kind) {
            MarkdownLineKind.HEADING ->
                processedContent.add(MarkdownBlock.Heading(parsed.text, parsed.level, lineNumber))
            MarkdownLineKind.DIVIDER -> processedContent.add(MarkdownBlock.Divider)
            MarkdownLineKind.QUOTE -> processedContent.add(MarkdownBlock.Quote(parsed.text))
            MarkdownLineKind.TASK_DONE ->
                processedContent.add(MarkdownBlock.TaskListItem(parsed.text, true, lineNumber))
            MarkdownLineKind.TASK_TODO ->
                processedContent.add(MarkdownBlock.TaskListItem(parsed.text, false, lineNumber))
            MarkdownLineKind.UNORDERED ->
                processedContent.add(MarkdownBlock.UnorderedList(parsed.text, lineNumber))
            MarkdownLineKind.ORDERED ->
                processedContent.add(MarkdownBlock.OrderedList(parsed.text, lineNumber, parsed.marker))
            MarkdownLineKind.BLANK -> processedContent.add(MarkdownBlock.Blank)
            // 表格行在上面的多行状态机里已被收集成 MarkdownBlock.Table，走不到这里
            MarkdownLineKind.TABLE -> processedContent.add(MarkdownBlock.Paragraph(line, lineNumber))
            MarkdownLineKind.PARAGRAPH -> {
                val formulaMatch = INLINE_FORMULA.find(parsed.text)
                if (formulaMatch != null) {
                    processedContent.add(MarkdownBlock.InlineFormula(formulaMatch.groupValues[1]))
                } else {
                    processedContent.add(MarkdownBlock.Paragraph(line, lineNumber))
                }
            }
        }
    }
    flushTable()
    flushCodeBlock()

    Column(modifier = modifier.onGloballyPositioned { onColumnTop?.invoke(it.positionInParent().y) }) {
        processedContent.forEach { block ->
            when (block) {
                is MarkdownBlock.Heading -> {
                    val size = when (block.level) {
                        1 -> 24.sp
                        2 -> 20.sp
                        else -> 18.sp
                    }
                    Text(
                        text = block.text,
                        color = WeijianTheme.PrimaryText,
                        fontWeight = FontWeight.Bold,
                        fontSize = size,
                        modifier = Modifier
                            .onGloballyPositioned { onHeadingTop?.invoke(block.lineIndex, it.positionInParent().y) }
                            .padding(vertical = 4.dp)
                    )
                }
                is MarkdownBlock.Paragraph -> {
                    InlineMarkdownText(
                        block.text,
                        block.lineIndex,
                        onPageLink = onPageLink,
                        onToggleStyle = onToggleStyle
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                }
                is MarkdownBlock.InlineFormula -> Text(
                    text = block.text.replace("^", "↑").replace("_", "↓"),
                    style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier.padding(vertical = 2.dp)
                )
                is MarkdownBlock.Blank -> {
                    Spacer(modifier = Modifier.height(8.dp))
                }
                is MarkdownBlock.Divider -> {
                    HorizontalDivider(
                        color = WeijianTheme.Separator,
                        thickness = 1.dp,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
                is MarkdownBlock.Quote -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 2.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .width(4.dp)
                                .height(24.dp)
                                .background(WeijianTheme.AccentBlack, RoundedCornerShape(2.dp))
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = block.text,
                            color = WeijianTheme.SecondaryText,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontStyle = FontStyle.Italic
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                is MarkdownBlock.CodeBlock -> {
                    Surface(
                        color = WeijianTheme.Background,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        CodeBlockHighlight(
                            code = block.code,
                            language = block.language,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
                is MarkdownBlock.UnorderedList -> {
                    Row(
                        modifier = Modifier.padding(vertical = 1.dp)
                    ) {
                        Text("\u2022  ", color = WeijianTheme.PrimaryText, fontWeight = FontWeight.Bold)
                        InlineMarkdownText(
                            block.text,
                            block.lineIndex,
                            onPageLink = onPageLink,
                            onToggleStyle = onToggleStyle
                        )
                    }
                }
                is MarkdownBlock.OrderedList -> {
                    Row(
                        modifier = Modifier.padding(vertical = 1.dp)
                    ) {
                        // 序号是内容的一部分：编辑态显示原文，这里也要显示，两边才对得上
                        if (block.marker.isNotEmpty()) {
                            Text(
                                block.marker,
                                color = WeijianTheme.PrimaryText,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        InlineMarkdownText(
                            block.text,
                            block.lineIndex,
                            onPageLink = onPageLink,
                            onToggleStyle = onToggleStyle
                        )
                    }
                }
                is MarkdownBlock.Table -> {
                    // 列宽按内容估算 + 横向滚动：均分权重会把长内容挤成多行
                    val colWidths = remember(block.headers, block.rows) {
                        com.tourisain.weijian.util.TableLayout.columnWidths(block.headers, block.rows)
                    }
                    val tableScroll = rememberScrollState()
                    Surface(
                        color = WeijianTheme.Background,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .padding(8.dp)
                                .horizontalScroll(tableScroll)
                        ) {
                            // Header row
                            Row(
                                modifier = Modifier
                                    .background(WeijianTheme.TrackSurface, RoundedCornerShape(4.dp))
                                    .padding(horizontal = 8.dp, vertical = 6.dp)
                            ) {
                                block.headers.forEachIndexed { index, header ->
                                    Text(
                                        text = header,
                                        color = WeijianTheme.PrimaryText,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        modifier = Modifier.width(
                                            colWidths.getOrElse(index) { 96f }.dp
                                        )
                                    )
                                }
                            }
                            HorizontalDivider(color = WeijianTheme.Separator, thickness = 0.5.dp)
                            // Data rows with zebra striping
                            block.rows.forEachIndexed { rowIndex, row ->
                                Row(
                                    modifier = Modifier
                                        .background(
                                            if (rowIndex % 2 == 1) WeijianTheme.Background
                                            else WeijianTheme.White,
                                            RoundedCornerShape(4.dp)
                                        )
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    row.forEachIndexed { index, cell ->
                                        Text(
                                            text = cell,
                                            color = WeijianTheme.PrimaryText,
                                            fontSize = 13.sp,
                                            modifier = Modifier.width(
                                            colWidths.getOrElse(index) { 96f }.dp
                                        )
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                is MarkdownBlock.TaskListItem -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onToggleTask?.invoke(block.lineIndex, !block.checked) }
                            .padding(vertical = 1.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = block.checked,
                            onCheckedChange = null,
                            colors = CheckboxDefaults.colors(
                                checkedColor = WeijianTheme.AccentBlack,
                                uncheckedColor = WeijianTheme.TertiaryText
                            ),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        InlineMarkdownText(
                            block.text,
                            block.lineIndex,
                            checked = block.checked,
                            onPageLink = onPageLink
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun InlineMarkdownText(
    text: String,
    lineIndex: Int,
    checked: Boolean = false,
    onPageLink: ((String) -> Unit)? = null,
    onToggleStyle: ((lineIndex: Int, style: MarkdownStyleType, renderedText: String) -> Unit)? = null
) {
    val uriHandler = LocalUriHandler.current
    val annotatedString = buildAnnotatedString {
        // 星号格式与编辑态共用同一套 run 配对（*** / ** / * 与不对称 run 一并处理）：
        // 标记本身不显示，粗体/斜体按内容区间施加。输出与原文长度不同，需单独记录起点。
        val stars = matchStarRuns(text)
        val openEndAt = HashMap<Int, MutableList<StarPair>>()
        val closeStartAt = HashMap<Int, MutableList<StarPair>>()
        stars.pairs.forEach { p ->
            openEndAt.getOrPut(p.openEnd) { mutableListOf() }.add(p)
            closeStartAt.getOrPut(p.closeStart) { mutableListOf() }.add(p)
        }
        // pair -> 内容在输出串里的起点；开 run 被整段消费时未记录，闭合处守卫跳过
        val outStart = HashMap<StarPair, Int>()
        var i = 0
        val n = text.length
        var si = 0

        fun scan(until: Int) {
            while (i < until) {
                openEndAt[i]?.forEach { p -> outStart[p] = length }
                closeStartAt[i]?.forEach { p ->
                    val s = outStart[p] ?: return@forEach
                    val e = length
                    if (e > s) {
                        if (p.bold) addStyle(SpanStyle(fontWeight = FontWeight.Bold), s, e)
                        if (p.italic) addStyle(SpanStyle(fontStyle = FontStyle.Italic), s, e)
                        val style = if (p.bold) MarkdownStyleType.BOLD else MarkdownStyleType.ITALIC
                        addStringAnnotation(
                            "mdStyle",
                            "$style|${text.substring(p.openEnd, p.closeStart)}",
                            s,
                            e
                        )
                    }
                }
                // 星号标记不显示：区间半开 [first, last+1)；被整段消费的位置让游标前移
                while (si < stars.delimiters.size && stars.delimiters[si].last < i) si++
                if (si < stars.delimiters.size && i == stars.delimiters[si].first) {
                    i = stars.delimiters[si].last + 1
                    si++
                    continue
                }
                when {
                    // 删除线 ~~...~~（内容递归：内嵌粗体/斜体/下划线各自生效）
                    text.startsWith("~~", i) -> {
                        val end = text.indexOf("~~", i + 2).takeIf { it > i + 2 && it + 2 <= until }
                        if (end == null) {
                            append(text[i])
                            i++
                        } else {
                            pushStringAnnotation(
                                "mdStyle",
                                "${MarkdownStyleType.STRIKETHROUGH}|${text.substring(i + 2, end)}"
                            )
                            i += 2
                            withStyle(SpanStyle(textDecoration = TextDecoration.LineThrough)) {
                                scan(end)
                            }
                            pop()
                            i = end + 2
                        }
                    }
                    // 下划线 <u>...</u>（编辑器工具栏插入的标记）
                    text.startsWith("<u>", i) -> {
                        val end = text.indexOf("</u>", i + 3).takeIf { it > i + 3 && it + 4 <= until }
                        if (end == null) {
                            append(text[i])
                            i++
                        } else {
                            pushStringAnnotation(
                                "mdStyle",
                                "${MarkdownStyleType.UNDERLINE}|${text.substring(i + 3, end)}"
                            )
                            i += 3
                            withStyle(SpanStyle(textDecoration = TextDecoration.Underline)) {
                                scan(end)
                            }
                            pop()
                            i = end + 4
                        }
                    }
                    // 下划线 ++...++（历史遗留标记）
                    text.startsWith("++", i) -> {
                        val end = text.indexOf("++", i + 2).takeIf { it > i + 2 && it + 2 <= until }
                        if (end == null) {
                            append(text[i])
                            i++
                        } else {
                            pushStringAnnotation(
                                "mdStyle",
                                "${MarkdownStyleType.UNDERLINE}|${text.substring(i + 2, end)}"
                            )
                            i += 2
                            withStyle(SpanStyle(textDecoration = TextDecoration.Underline)) {
                                scan(end)
                            }
                            pop()
                            i = end + 2
                        }
                    }
                    // 行内代码（代码内星号按字面显示，不递归）
                    text.startsWith("`", i) -> {
                        val end = text.indexOf("`", i + 1).takeIf { it > i + 1 && it + 1 <= until }
                        if (end == null) {
                            append(text[i])
                            i++
                        } else {
                            withStyle(
                                SpanStyle(
                                    background = WeijianTheme.Background,
                                    color = WeijianTheme.PrimaryText
                                )
                            ) {
                                append(text.substring(i + 1, end))
                            }
                            i = end + 1
                        }
                    }
                    // 双链 [[...]]（标题按字面显示，点击跳页）
                    text.startsWith("[[", i) -> {
                        val end = text.indexOf("]]", i + 2).takeIf { it > i + 2 && it + 2 <= until }
                        if (end == null) {
                            append(text[i])
                            i++
                        } else {
                            val pageTitle = text.substring(i + 2, end)
                            pushStringAnnotation("wikilink", pageTitle)
                            withStyle(
                                SpanStyle(
                                    color = WeijianTheme.PrimaryText,
                                    textDecoration = TextDecoration.Underline
                                )
                            ) {
                                append(pageTitle)
                            }
                            pop()
                            i = end + 2
                        }
                    }
                    // 链接 [text](url)：文字递归解析（内嵌格式生效），](url) 隐藏
                    text.startsWith("[", i) -> {
                        val closeBracket = text.indexOf("](", i + 1).takeIf { it > i && it + 1 < until }
                        val closeParen = closeBracket?.let { b ->
                            text.indexOf(")", b + 2).takeIf { p -> p + 1 <= until }
                        }
                        if (closeBracket == null || closeParen == null || closeParen <= closeBracket) {
                            append(text[i])
                            i++
                        } else {
                            pushStringAnnotation("url", text.substring(closeBracket + 2, closeParen))
                            withStyle(
                                SpanStyle(
                                    color = WeijianTheme.PrimaryText,
                                    textDecoration = TextDecoration.Underline
                                )
                            ) {
                                i++
                                scan(closeBracket)
                            }
                            pop()
                            i = closeParen + 1
                        }
                    }
                    else -> {
                        append(text[i])
                        i++
                    }
                }
            }
        }

        scan(n)
    }

    androidx.compose.foundation.text.ClickableText(
        text = annotatedString,
        style = MaterialTheme.typography.bodyLarge.copy(
            color = if (checked) WeijianTheme.TertiaryText else WeijianTheme.PrimaryText,
            textDecoration = if (checked) TextDecoration.LineThrough else TextDecoration.None,
            lineHeight = 26.sp
        ),
        onClick = { offset ->
            annotatedString.getStringAnnotations("url", offset, offset)
                .firstOrNull()?.let { annotation ->
                    runCatching { uriHandler.openUri(annotation.item) }
                }
            annotatedString.getStringAnnotations("wikilink", offset, offset)
                .firstOrNull()?.let { annotation ->
                    onPageLink?.invoke(annotation.item)
                }
            annotatedString.getStringAnnotations("mdStyle", offset, offset)
                .firstOrNull()?.let { annotation ->
                    val parts = annotation.item.split("|", limit = 2)
                    if (parts.size == 2) {
                        val style = runCatching { MarkdownStyleType.valueOf(parts[0]) }.getOrNull()
                        if (style != null && parts[1].isNotEmpty()) {
                            onToggleStyle?.invoke(lineIndex, style, parts[1])
                        }
                    }
                }
        }
    )
}

// -------------------- Markdown Block Types --------------------

private sealed class MarkdownBlock {
    data class Heading(val text: String, val level: Int, val lineIndex: Int) : MarkdownBlock()
    data class Paragraph(val text: String, val lineIndex: Int) : MarkdownBlock()
    data object Blank : MarkdownBlock()
    data object Divider : MarkdownBlock()
    data class Quote(val text: String) : MarkdownBlock()
    data class CodeBlock(val code: String, val language: String = "") : MarkdownBlock()
    data class InlineFormula(val text: String) : MarkdownBlock()
    data class UnorderedList(val text: String, val lineIndex: Int) : MarkdownBlock()
    /** [marker] 是序号原文（如 "1. "），编号是内容的一部分，两种模式都要显示 */
    data class OrderedList(val text: String, val lineIndex: Int, val marker: String = "") : MarkdownBlock()
    data class Table(val headers: List<String>, val rows: List<List<String>>) : MarkdownBlock()
    data class TaskListItem(val text: String, val checked: Boolean, val lineIndex: Int) : MarkdownBlock()
}

/** 预览态可点击切换的行内格式（与编辑工具栏 markdown 标记一一对应） */
private enum class MarkdownStyleType { BOLD, ITALIC, UNDERLINE, STRIKETHROUGH }

/** 预览态点击格式 span：在行内翻转 markdown 标记（已包裹→去除；未包裹→包裹首个出现位置） */
private fun applyStyleToggle(line: String, style: MarkdownStyleType, renderedText: String): String? {
    if (renderedText.isBlank()) return null
    val escaped = Regex.escape(renderedText)
    // 下划线兼容两种标记：++...++（历史）与 <u>...</u>（工具栏）
    val wrappedRegex = when (style) {
        MarkdownStyleType.BOLD -> Regex("\\*\\*$escaped\\*\\*")
        MarkdownStyleType.ITALIC -> Regex("(?<!\\*)\\*$escaped\\*(?!\\*)")
        MarkdownStyleType.UNDERLINE -> Regex("(?:\\+\\+$escaped\\+\\+|<u>$escaped</u>)")
        MarkdownStyleType.STRIKETHROUGH -> Regex("~~$escaped~~")
    }
    if (wrappedRegex.containsMatchIn(line)) {
        return line.replace(wrappedRegex) { renderedText }
    }
    val idx = line.indexOf(renderedText)
    if (idx < 0) return null
    // 包裹时统一使用工具栏标记 <u>...</u>
    val marker = when (style) {
        MarkdownStyleType.BOLD -> "**"
        MarkdownStyleType.ITALIC -> "*"
        MarkdownStyleType.UNDERLINE -> "<u>"
        MarkdownStyleType.STRIKETHROUGH -> "~~"
    }
    return if (style == MarkdownStyleType.UNDERLINE) {
        line.substring(0, idx) + "<u>" + renderedText + "</u>" + line.substring(idx + renderedText.length)
    } else {
        line.substring(0, idx) + marker + renderedText + marker + line.substring(idx + renderedText.length)
    }
}

// -------------------- Link Insert Dialog --------------------

@Composable
private fun LinkInsertDialog(
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var url by remember { mutableStateOf("") }
    AppleAlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.insert_link)) },
        text = {
            OutlinedTextField(
                value = url,
                onValueChange = { url = it },
                singleLine = true,
                label = { Text(stringResource(R.string.link_url)) },
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = WeijianTheme.PrimaryText,
                    unfocusedBorderColor = WeijianTheme.Separator,
                    cursorColor = WeijianTheme.PrimaryText,
                    focusedLabelColor = WeijianTheme.PrimaryText
                )
            )
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(url) },
                enabled = url.isNotBlank()
            ) {
                Text(
                    stringResource(R.string.confirm),
                    color = if (url.isNotBlank()) WeijianTheme.PrimaryText else WeijianTheme.TertiaryText
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}

// -------------------- Code Highlight --------------------

private val CODE_KEYWORDS = mapOf(
    "kotlin" to setOf("fun", "val", "var", "class", "object", "if", "else", "return", "when", "import", "package", "private", "public", "suspend", "null", "true", "false", "override", "data", "sealed"),
    "java" to setOf("public", "private", "class", "static", "void", "int", "String", "new", "return", "if", "else", "null", "true", "false"),
    "python" to setOf("def", "class", "import", "return", "if", "else", "elif", "for", "while", "None", "True", "False", "lambda", "in", "not")
)

@Composable
private fun CodeBlockHighlight(
    code: String,
    language: String,
    modifier: Modifier = Modifier
) {
    val keywords = CODE_KEYWORDS[language.lowercase()] ?: emptySet()
    val annotated = buildAnnotatedString {
        val tokens = code.split(CODE_TOKEN_SPLIT)
        tokens.forEach { token ->
            if (token in keywords) {
                withStyle(SpanStyle(color = WeijianTheme.CodeKeyword, fontWeight = FontWeight.Bold)) { append(token) }
            } else if (token.matches(CODE_STRING_DOUBLE) || token.matches(CODE_STRING_SINGLE)) {
                withStyle(SpanStyle(color = WeijianTheme.CodeString)) { append(token) }
            } else if (token.matches(CODE_NUMBER)) {
                withStyle(SpanStyle(color = WeijianTheme.CodeNumber)) { append(token) }
            } else {
                append(token)
            }
        }
    }
    Text(
        text = annotated,
        color = WeijianTheme.PrimaryText,
        fontFamily = FontFamily.Monospace,
        fontSize = 12.sp,
        modifier = modifier
    )
}

// -------------------- Version History Dialog --------------------

@Composable
internal fun VersionHistoryDialog(
    revisions: List<NoteRevisionEntity>,
    /** 现稿正文（用于与历史版本做 diff） */
    currentContent: String,
    onDismiss: () -> Unit,
    onRestore: (NoteRevisionEntity) -> Unit
) {
    val dateFormat = remember { SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()) }
    // 选中的历史版本：非空时展示并排 diff（参照 vscode-trilium-extension 的 Compare）
    var selectedRevision by remember { mutableStateOf<NoteRevisionEntity?>(null) }

    val comparing = selectedRevision
    if (comparing != null) {
        VersionDiffView(
            revision = comparing,
            currentContent = currentContent,
            onBack = { selectedRevision = null },
            onRestore = {
                selectedRevision = null
                onRestore(comparing)
            }
        )
        return
    }

    AppleAlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.note_history_title)) },
        text = {
            if (revisions.isEmpty()) {
                Text(
                    text = stringResource(R.string.note_history_empty),
                    color = WeijianTheme.TertiaryText,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(vertical = 16.dp)
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                ) {
                    items(revisions) { revision ->
                        Surface(
                            color = WeijianTheme.Background,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clickable { selectedRevision = revision }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Lucide.FileText,
                                    contentDescription = null,
                                    tint = WeijianTheme.PrimaryText,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = dateFormat.format(Date(revision.createdAt)),
                                        color = WeijianTheme.PrimaryText,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Text(
                                        text = revision.content.take(60) + if (revision.content.length > 60) "..." else "",
                                        color = WeijianTheme.TertiaryText,
                                        style = MaterialTheme.typography.bodySmall,
                                        maxLines = 2
                                    )
                                }
                                Icon(
                                    imageVector = Lucide.ChevronRight,
                                    contentDescription = null,
                                    tint = WeijianTheme.TertiaryText,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.close))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}

/**
 * 版本对比：左旧版 / 右现稿，并排显示差异。
 *
 * 参照 vscode-trilium-extension 的 Compare 弹窗（调研见方案文档 §2.11）：
 * 旧版只读、现稿可编辑，能一眼看出改了哪几行。
 */
@Composable
private fun VersionDiffView(
    revision: NoteRevisionEntity,
    currentContent: String,
    onBack: () -> Unit,
    onRestore: () -> Unit
) {
    val diffLines = remember(revision.id, currentContent) {
        com.tourisain.weijian.util.TextDiff.diff(revision.content, currentContent)
    }
    val (addedCount, removedCount) = remember(diffLines) {
        com.tourisain.weijian.util.TextDiff.countChanges(diffLines)
    }
    val dateFormat = remember { SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()) }

    AppleAlertDialog(
        onDismissRequest = onBack,
        title = { Text(stringResource(R.string.note_history_diff_title)) },
        text = {
            Column {
                Text(
                    text = stringResource(
                        R.string.note_history_diff_summary,
                        addedCount,
                        removedCount
                    ),
                    style = AppType.Caption,
                    color = WeijianTheme.TertiaryText
                )
                Text(
                    text = dateFormat.format(Date(revision.createdAt)),
                    style = AppType.Caption,
                    color = WeijianTheme.TertiaryText,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 300.dp)
                ) {
                    items(diffLines) { line ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 1.dp)
                        ) {
                            // 左：旧版
                            Text(
                                text = line.oldText ?: "",
                                style = AppType.Caption.copy(fontFamily = FontFamily.Monospace),
                                color = if (line.kind == com.tourisain.weijian.util.TextDiff.Kind.SAME) {
                                    WeijianTheme.TertiaryText
                                } else {
                                    WeijianTheme.Destructive
                                },
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .weight(1f)
                                    .background(WeijianTheme.Background, RoundedCornerShape(4.dp))
                                    .padding(horizontal = 6.dp, vertical = 3.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            // 右：现稿
                            Text(
                                text = line.newText ?: "",
                                style = AppType.Caption.copy(fontFamily = FontFamily.Monospace),
                                color = if (line.kind == com.tourisain.weijian.util.TextDiff.Kind.SAME) {
                                    WeijianTheme.TertiaryText
                                } else {
                                    WeijianTheme.AccentBlack
                                },
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .weight(1f)
                                    .background(WeijianTheme.Background, RoundedCornerShape(4.dp))
                                    .padding(horizontal = 6.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onRestore) {
                Text(stringResource(R.string.note_history_restore))
            }
        },
        dismissButton = {
            TextButton(onClick = onBack) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}
