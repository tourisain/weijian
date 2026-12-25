package com.tourisain.weijian.presentation.notebook

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tourisain.weijian.data.database.entity.NoteCategoryEntity
import com.tourisain.weijian.data.database.entity.NoteEntity
import com.tourisain.weijian.data.database.entity.NotePropertyEntity
import com.tourisain.weijian.data.database.entity.NoteRevisionEntity
import com.tourisain.weijian.data.repository.NoteCategoryRepository
import com.tourisain.weijian.data.repository.BlockRepository
import com.tourisain.weijian.data.repository.NoteLinkRepository
import com.tourisain.weijian.data.repository.NotePropertyRepository
import com.tourisain.weijian.data.repository.NoteRepository
import com.tourisain.weijian.data.repository.UserRepository
import com.tourisain.weijian.R
import com.tourisain.weijian.data.preferences.UserPreferences
import com.tourisain.weijian.presentation.widget.NoteWidgetUpdater
import com.tourisain.weijian.util.ErrorReporter
import com.tourisain.weijian.util.NoteTags
import com.tourisain.weijian.util.ReminderManager
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import android.widget.Toast
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

@HiltViewModel
class NotebookViewModel @Inject constructor(
    private val repository: NoteRepository,
    private val categoryRepository: NoteCategoryRepository,
    private val linkRepository: NoteLinkRepository,
    private val blockRepository: BlockRepository,
    private val propertyRepository: NotePropertyRepository,
    private val userRepository: UserRepository,
    private val reminderManager: ReminderManager,
    private val userPreferences: UserPreferences,
    @ApplicationContext private val context: Context
) : ViewModel() {
    private val createNoteMutex = Mutex()
    private val _notebooks = MutableStateFlow<List<NoteCategoryEntity>>(emptyList())
    val notebooks: StateFlow<List<NoteCategoryEntity>> = _notebooks.asStateFlow()

    private val _selectedNotebookId = MutableStateFlow<String?>(null)
    val selectedNotebookId = _selectedNotebookId.asStateFlow()

    private val _selectedPageId = MutableStateFlow<String?>(null)
    val selectedPageId = _selectedPageId.asStateFlow()

    private val _pages = MutableStateFlow<List<NoteEntity>>(emptyList())
    val pages: StateFlow<List<NoteEntity>> = _pages.asStateFlow()

    private val _selectedPage = MutableStateFlow<NoteEntity?>(null)
    val selectedPage: StateFlow<NoteEntity?> = _selectedPage.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _allPages = MutableStateFlow<List<NoteEntity>>(emptyList())

    private var pagesLoadJob: kotlinx.coroutines.Job? = null

    private val _showArchived = MutableStateFlow(false)
    val showArchived: StateFlow<Boolean> = _showArchived.asStateFlow()

    private val _selectedTag = MutableStateFlow<String?>(null)
    val selectedTag: StateFlow<String?> = _selectedTag.asStateFlow()

    private val _showFavorites = MutableStateFlow(false)
    val showFavorites: StateFlow<Boolean> = _showFavorites.asStateFlow()

    // Favorites-only pages
    private val _favoritePages = MutableStateFlow<List<Pair<NoteEntity, String>>>(emptyList())
    val favoritePages: StateFlow<List<Pair<NoteEntity, String>>> = _favoritePages.asStateFlow()

    private val _globalSearchQuery = MutableStateFlow("")
    val globalSearchQuery: StateFlow<String> = _globalSearchQuery.asStateFlow()

    private val _globalSearchResults = MutableStateFlow<List<Pair<NoteEntity, String>>>(emptyList())
    val globalSearchResults: StateFlow<List<Pair<NoteEntity, String>>> = _globalSearchResults.asStateFlow()

    // 解析后的查询条件（界面用来显示「当前生效的过滤」）
    private val _globalSearchParsed = MutableStateFlow(com.tourisain.weijian.util.SearchQuery.Parsed("", emptyList(), emptyList()))
    val globalSearchParsed: StateFlow<com.tourisain.weijian.util.SearchQuery.Parsed> = _globalSearchParsed.asStateFlow()

    // Cross-notebook note cache (for the "all tags" view)
    private val _allNotesCache = MutableStateFlow<List<NoteEntity>>(emptyList())
    val allNotesCache: StateFlow<List<NoteEntity>> = _allNotesCache.asStateFlow()

    // 笔记排序方式（偏好里已有 note_sort_order，这里真正接上）
    private val _noteSortOrder = MutableStateFlow(com.tourisain.weijian.util.NoteSorting.Order.MODIFIED_DESC)
    val noteSortOrder: StateFlow<com.tourisain.weijian.util.NoteSorting.Order> = _noteSortOrder.asStateFlow()

    // 今日流：跨笔记本最近笔记（常驻 Room flow，自动更新）
    private val _recentNotes = MutableStateFlow<List<NoteEntity>>(emptyList())
    val recentNotes: StateFlow<List<NoteEntity>> = _recentNotes.asStateFlow()

    private val _lockedNotes = MutableStateFlow<List<NoteEntity>>(emptyList())
    val lockedNotes: StateFlow<List<NoteEntity>> = _lockedNotes.asStateFlow()
    /** 私密笔记的常驻订阅句柄（重新加载时先取消旧的，避免重复订阅） */
    private var lockedNotesJob: Job? = null

    // 书架：笔记本 → 笔记统计（常驻 Room flow，实时反映笔记数/更新时间）
    private val _shelfStats = MutableStateFlow<Map<String, ShelfStats>>(emptyMap())
    val shelfStats: StateFlow<Map<String, ShelfStats>> = _shelfStats.asStateFlow()

    init {
        viewModelScope.launch {
            try {
                loadNotebooksInit()
            } catch (e: Exception) {
                ErrorReporter.reportException(context, e)
            }
        }
        loadRecentNotes()
        loadShelfStats()
    }

    private suspend fun loadNotebooksInit() {
        val userId = userRepository.currentUserId.first()
        // Room flow collect never completes, so warm the cross-notebook cache first
        refreshAllNotesCache()
        categoryRepository.getAllCategories(userId).collect { _notebooks.value = it }
    }

    /** 今日流：跨笔记本最近笔记（DAO 查询已过滤 isDeleted，这里保险再过滤一次） */
    fun loadRecentNotes() {
        viewModelScope.launch {
            runCatching {
                val userId = userRepository.currentUserId.first()
                repository.getRecentNotes(userId, 50).collect { list ->
                    _recentNotes.value = list
                        .filter { !it.isDeleted }
                        .sortedByDescending { it.updatedAt }
                }
            }.onFailure { reportError(it) }
        }
    }

    /** 隐私笔记：is_locked = 1 的笔记列表（隐私笔记页面使用） */
    fun loadLockedNotes() {
        // 这个列表是常驻订阅，每次进来都新起一个 collect 会漏；先掐掉上一个
        lockedNotesJob?.cancel()
        lockedNotesJob = viewModelScope.launch {
            runCatching {
                val userId = userRepository.currentUserId.first()
                repository.getLockedNotes(userId).collect { list ->
                    _lockedNotes.value = list.filter { !it.isDeleted }
                }
            }.onFailure { reportError(it) }
        }
    }

    /** 书架统计：跨笔记本全量笔记常驻 flow，按 categoryId 分组得出笔记数与最近更新时间 */
    fun loadShelfStats() {
        viewModelScope.launch {
            runCatching {
                val userId = userRepository.currentUserId.first()
                repository.getAllNotes(userId).collect { notes ->
                    val visible = notes.filter { !it.isDeleted }
                    _shelfStats.value = visible
                        .mapNotNull { note -> note.categoryId?.let { it to note } }
                        .groupBy({ it.first }, { it.second })
                        .mapValues { (_, list) ->
                            ShelfStats(
                                count = list.size,
                                latestUpdatedAt = list.maxOf { it.updatedAt }
                            )
                        }
                }
            }.onFailure { reportError(it) }
        }
    }

    /** 跨笔记本全量笔记缓存（用于"全部标签"视图） */
    fun refreshAllNotesCache() {
        viewModelScope.launch {
            runCatching {
                val userId = userRepository.currentUserId.first()
                _allNotesCache.value = repository.getAllNotes(userId).first().filter { !it.isDeleted }
            }.onFailure { reportError(it) }
        }
    }

    /**
     * 桌面小组件刷新：笔记变了要让桌面上的「最近」列表跟着变，
     * 不能等 30 分钟的系统刷新周期。
     */
    private fun refreshNoteWidget() {
        runCatching { NoteWidgetUpdater.refresh(context) }
    }

    /**
     * 编辑器页内搜索首次使用 → 提示一次「↓ 键跳下一个」。
     *
     * 只提示一次：老用户不该每次都被教一遍，新用户则一开始就知道这个手势。
     *
     * @return true 表示这是第一次（调用方据此提示一次）
     */
    suspend fun consumeEditorFindHint(): Boolean {
        return runCatching {
            val shown = userPreferences.isEditorFindHintShown.first()
            if (!shown) {
                userPreferences.setEditorFindHintShown(true)
                true
            } else {
                false
            }
        }.getOrDefault(false)
    }

    /**
     * 首次打开页内搜索时给的提示文案（一次性）。
     *
     * @return 提示文案；不是首次则返回 null
     */
    suspend fun editorFindHintText(): String? {
        return if (consumeEditorFindHint()) context.getString(R.string.editor_find_hint_first) else null
    }

    /** 读取排序偏好（启动时调一次） */
    fun loadNoteSortOrder() {
        viewModelScope.launch {
            runCatching {
                userPreferences.getNoteSortOrder().first()
            }.onSuccess { id ->
                _noteSortOrder.value = com.tourisain.weijian.util.NoteSorting.Order.from(id)
            }.onFailure { reportError(it) }
        }
    }

    /** 切换排序方式并记住 */
    fun setNoteSortOrder(order: com.tourisain.weijian.util.NoteSorting.Order) {
        _noteSortOrder.value = order
        viewModelScope.launch {
            runCatching { userPreferences.setNoteSortOrder(order.id) }
                .onFailure { reportError(it) }
        }
    }


    // ── 外观定制（卡片风格 / 详情页预设 / 封面位置 / 主题色）──

    fun setCardStyle(id: String) {
        AppearanceState.cardStyleId = id
        viewModelScope.launch {
            runCatching { userPreferences.setCardStyle(id) }.onFailure { reportError(it) }
        }
    }

    fun setDetailPreset(id: String) {
        AppearanceState.detailPresetId = id
        viewModelScope.launch {
            runCatching { userPreferences.setDetailPreset(id) }.onFailure { reportError(it) }
        }
    }

    fun setCoverSlot(slot: String) {
        AppearanceState.coverSlot = com.tourisain.weijian.util.Appearance.coverSlot(slot)
        viewModelScope.launch {
            runCatching { userPreferences.setCoverPosition(slot) }.onFailure { reportError(it) }
        }
    }

    fun setThemeColor(index: Int) {
        AppearanceState.themeColorIndex = index
        viewModelScope.launch {
            runCatching { userPreferences.setThemeColor(index) }.onFailure { reportError(it) }
        }
    }
    fun selectNotebook(notebookId: String) {
        _selectedNotebookId.value = notebookId
        _selectedPageId.value = null
        _selectedPage.value = null
        _searchQuery.value = ""
        _showArchived.value = false
        _showFavorites.value = false
        _selectedTag.value = null
        loadPages(notebookId)
    }

    /**
     * 加载笔记列表。notebookId 为 null 表示"全部笔记"（跨笔记本）。
     * 分区层已下线，笔记本即一级归属。
     */
    private fun loadPages(notebookId: String?) {
        pagesLoadJob?.cancel()
        pagesLoadJob = viewModelScope.launch {
            val userId = userRepository.currentUserId.first()
            val flow = if (notebookId == null) {
                repository.getAllNotes(userId)
            } else {
                repository.getNotesByNotebook(userId, notebookId)
            }
            flow.collect {
                _allPages.value = it
                applyFilter()
            }
        }
    }

    /** 加载全部笔记（跨笔记本，"全部"分段用） */
    fun loadAllPages() {
        loadPages(null)
    }

    /** 加载当前笔记本全部页面（跨分区，用于"全部笔记"列表） */
    fun loadNotebookAllPages() {
        // 离开回收站模式：恢复普通列表过滤（applyFilter 在 _showArchived=true 时跳过）
        _showArchived.value = false
        pagesLoadJob?.cancel()
        pagesLoadJob = viewModelScope.launch {
            val userId = userRepository.currentUserId.first()
            val nbId = _selectedNotebookId.value ?: return@launch
            repository.getNotesByCategory(userId, nbId).collect {
                _allPages.value = it.filter { n -> !n.isDeleted }
                applyFilter()
            }
        }
    }

    /** 加载全部已归档笔记（回收站分段，跨笔记本；DAO 查询已过滤 isDeleted，这里保险再过滤一次） */
    fun loadNotebookArchived() {
        // 标记回收站模式：applyFilter 跳过，避免常驻搜索覆盖归档列表
        _showArchived.value = true
        pagesLoadJob?.cancel()
        pagesLoadJob = viewModelScope.launch {
            val userId = userRepository.currentUserId.first()
            repository.getArchivedNotes(userId).collect { notes ->
                _pages.value = notes.filter { it.isArchived && !it.isDeleted }
            }
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
        applyFilter()
    }

    private fun applyFilter() {
        // 回收站模式下列表由 toggleShowArchived 直接写入归档数据，过滤会将其覆盖为普通笔记结果，故跳过
        if (_showArchived.value) return
        val q = _searchQuery.value.trim().lowercase()
        val tag = _selectedTag.value?.trim()?.lowercase()
        _pages.value = _allPages.value.filter { note ->
            val matchesQuery = q.isEmpty() ||
                note.title.lowercase().contains(q) || note.content.lowercase().contains(q)
            val matchesTag = tag == null ||
                (note.tags?.split(",")?.any { it.trim().lowercase() == tag } ?: false)
            matchesQuery && matchesTag
        }
    }

    fun toggleTagFilter(tag: String) {
        _selectedTag.value = if (_selectedTag.value == tag) null else tag
        applyFilter()
    }

    fun clearTagFilter() {
        _selectedTag.value = null
        applyFilter()
    }

    /** 全部标签及计数（跨笔记本全量 notes 缓存） */
    fun getAllTagsWithCount(): Map<String, Int> {
        return _allNotesCache.value
            .flatMap { NoteTags.parse(it.tags) }
            .groupingBy { it }
            .eachCount()
    }

    /** 重命名标签：将所有含 oldTag 的笔记 tags 更新 */
    fun renameTag(oldTag: String, newTag: String) {
        val clean = NoteTags.sanitize(newTag)
        if (clean.isBlank() || clean == oldTag) return
        viewModelScope.launch {
            runCatching {
                val userId = userRepository.currentUserId.first()
                val notes = repository.getAllNotes(userId).first()
                notes.forEach { note ->
                    val tags = NoteTags.parse(note.tags)
                    if (oldTag in tags) {
                        val updated = tags.map { if (it == oldTag) clean else it }.joinToString(",")
                        repository.updateNote(note.copy(tags = updated, updatedAt = System.currentTimeMillis()))
                    }
                }
                refreshAllNotesCache()
            }.onFailure { reportError(it) }
        }
    }

    /** 删除标签：从所有笔记移除 */
    fun removeTag(tag: String) {
        viewModelScope.launch {
            runCatching {
                val userId = userRepository.currentUserId.first()
                val notes = repository.getAllNotes(userId).first()
                notes.forEach { note ->
                    val tags = NoteTags.parse(note.tags)
                    if (tag in tags) {
                        val updated = tags.filterNot { it == tag }.joinToString(",")
                        repository.updateNote(note.copy(tags = updated, updatedAt = System.currentTimeMillis()))
                    }
                }
                refreshAllNotesCache()
            }.onFailure { reportError(it) }
        }
    }

    fun selectPage(pageId: String) {
        _selectedPageId.value = pageId
        viewModelScope.launch {
            runCatching {
                val userId = userRepository.currentUserId.first()
                // 查询失败时不覆盖 _selectedPage，避免下游消费方读到 null 而触发 NPE
                val loaded = repository.getNoteById(pageId, userId).getOrNull()
                if (loaded != null) {
                    _selectedPage.value = loaded
                    refreshBacklinks(loaded)
                }
            }.onFailure { reportError(it) }
        }
    }

    // --- Notebook CRUD ---

    fun createNotebook(name: String = "My Notebook", color: String = "#FFB800") {
        viewModelScope.launch {
            runCatching {
                val userId = userRepository.currentUserId.first()
                val notebook = NoteCategoryEntity(userId = userId, name = name, color = color)
                categoryRepository.createNoteCategory(notebook)
                // Use selectNotebook to properly init state
                selectNotebook(notebook.id)
            }.onFailure { reportError(it) }
        }
    }

    fun renameNotebook(notebookId: String, newName: String) {
        viewModelScope.launch {
            runCatching {
                _notebooks.value.find { it.id == notebookId }?.let {
                    categoryRepository.updateNoteCategory(it.copy(name = newName))
                }
            }.onFailure { reportError(it) }
        }
    }

    fun deleteNotebook(notebookId: String) {
        viewModelScope.launch {
            runCatching {
                _notebooks.value.find { it.id == notebookId }?.let { notebook ->
                    categoryRepository.deleteNoteCategory(notebook)
                    if (_selectedNotebookId.value == notebookId) {
                        _selectedNotebookId.value = null
                        _selectedPageId.value = null
                        _selectedPage.value = null
                        _pages.value = emptyList()
                    }
                }
            }.onFailure { reportError(it) }
        }
    }

    /** 移动笔记到目标笔记本（分区层已下线，只有一级归属） */
    fun moveNoteToNotebook(noteId: String, targetNotebookId: String) {
        viewModelScope.launch {
            runCatching {
                val userId = userRepository.currentUserId.first()
                val note = repository.getNoteById(noteId, userId).getOrNull() ?: return@launch
                repository.updateNote(note.copy(categoryId = targetNotebookId))
            }.onFailure { reportError(it) }
        }
    }

    fun togglePin(noteId: String) {
        viewModelScope.launch {
            runCatching {
                val userId = userRepository.currentUserId.first()
                val note = repository.getNoteById(noteId, userId).getOrNull() ?: return@launch
                repository.updateNote(note.copy(isPinned = !note.isPinned))
            }.onFailure { reportError(it) }
        }
    }

    fun toggleFavorite(noteId: String) {
        viewModelScope.launch {
            runCatching {
                val userId = userRepository.currentUserId.first()
                val note = repository.getNoteById(noteId, userId).getOrNull() ?: return@launch
                val newFavorite = !note.isFavorite
                repository.updateNote(note.copy(isFavorite = newFavorite))
                // 回写 _selectedPage 快照，保证编辑页 ♥ 图标即时刷新
                _selectedPage.value?.let { current ->
                    if (current.id == noteId) {
                        _selectedPage.value = current.copy(isFavorite = newFavorite)
                    }
                }
                // 「收藏」分段用的是另一份快照，不刷新的话刚收藏的笔记在收藏页里看不到
                loadFavoritePages()
            }.onFailure { reportError(it) }
        }
    }

    fun toggleArchive(noteId: String) {
        viewModelScope.launch {
            runCatching {
                val userId = userRepository.currentUserId.first()
                val note = repository.getNoteById(noteId, userId).getOrNull() ?: return@launch
                repository.updateNote(note.copy(isArchived = !note.isArchived))
            }.onFailure { reportError(it) }
        }
    }

    fun toggleLock(noteId: String) {
        viewModelScope.launch {
            runCatching {
                val userId = userRepository.currentUserId.first()
                val note = repository.getNoteById(noteId, userId).getOrNull() ?: return@launch
                val targetLocked = !note.isLocked
                // 设为隐私前必须已有隐私密码，否则笔记会被隐藏且无法打开
                if (targetLocked) {
                    val hasPassword = userPreferences.privacyPassword.first().orEmpty().isNotBlank()
                    if (!hasPassword) {
                        Toast.makeText(context, context.getString(R.string.note_lock_privacy_required), Toast.LENGTH_SHORT).show()
                        return@launch
                    }
                }
                repository.updateNote(note.copy(isLocked = targetLocked))
                // 私密列表是常驻订阅，直接改这份快照即可立刻生效
                _lockedNotes.value = if (targetLocked) {
                    (_lockedNotes.value + note.copy(isLocked = true)).distinctBy { it.id }
                } else {
                    _lockedNotes.value.filterNot { it.id == noteId }
                }
            }.onFailure { reportError(it) }
        }
    }

    // Returns true if the given password matches the app privacy password
    suspend fun verifyPrivacyPassword(password: String): Boolean {
        return runCatching {
            val stored = userPreferences.privacyPassword.first().orEmpty()
            stored.isNotBlank() && stored == password
        }.getOrDefault(false)
    }

    // --- Note CRUD ---

    /** 同步创建笔记（挂起），返回新笔记 id；失败返回 null */
    suspend fun createNoteNow(title: String = "", content: String = "", type: String = "text"): String? = createNoteMutex.withLock {
        val userId = try {
            userRepository.currentUserId.first()
        } catch (e: Exception) {
            reportError(e)
            Toast.makeText(context, context.getString(R.string.create_failed) + "：" + (e.message ?: e.javaClass.simpleName), Toast.LENGTH_LONG).show()
            return@withLock null
        }
        // 免费版：笔记数量不设上限
        // 笔记独立创建，不依赖兜底链；已有选中笔记本或首个笔记本时填归属，否则空归属插入
        val nbId = _selectedNotebookId.value ?: _notebooks.value.firstOrNull()?.id
        return try {
            val note = NoteEntity(
                userId = userId, title = title, content = content,
                color = "#FFFFFF", categoryId = nbId,
                type = type
            )
            repository.insertNote(note).getOrThrow()
            // 新建的笔记同样要建索引：否则快速记录里写的 [[标题]] 永远不成链（无反链、关系图无连线）
            linkRepository.rebuildLinksForNote(note)
            linkRepository.resolveLinksAfterRename(note)
            blockRepository.rebuildBlocks(note.id, note.content)
            _selectedPageId.value = note.id
            _selectedPage.value = note
            refreshAllNotesCache()
            refreshNoteWidget()
            note.id
        } catch (e: Exception) {
            reportError(e)
            Toast.makeText(context, context.getString(R.string.create_failed) + "：" + (e.message ?: e.javaClass.simpleName), Toast.LENGTH_LONG).show()
            null
        }
    }

    fun createNote(title: String = "", content: String = "", type: String = "text") {
        viewModelScope.launch { createNoteNow(title, content, type) }
    }

    /** 保存手写笔迹到 attachments */
    fun saveHandwritingAttachments(noteId: String, strokesJson: String) {
        viewModelScope.launch {
            runCatching {
                val userId = userRepository.currentUserId.first()
                val existing = repository.getNoteById(noteId, userId).getOrNull() ?: return@launch
                repository.updateNote(
                    existing.copy(attachments = strokesJson, updatedAt = System.currentTimeMillis())
                )
            }.onFailure { reportError(it) }
        }
    }

    /** 保存附件列表 JSON 到 attachments */
    fun saveAttachments(noteId: String, attachmentsJson: String) {
        viewModelScope.launch {
            runCatching {
                val userId = userRepository.currentUserId.first()
                val existing = repository.getNoteById(noteId, userId).getOrNull() ?: return@launch
                if (existing.type == "handwriting") return@launch
                repository.updateNote(
                    existing.copy(attachments = attachmentsJson, updatedAt = System.currentTimeMillis())
                )
            }.onFailure { reportError(it) }
        }
    }

    fun deleteNote(pageId: String) {
        viewModelScope.launch {
            runCatching {
                val userId = userRepository.currentUserId.first()
                repository.getNoteById(pageId, userId).getOrNull()?.let { repository.deleteNote(it) }
                if (_selectedPageId.value == pageId) {
                    _selectedPageId.value = null
                    _selectedPage.value = null
                }
                // 首页「全部」列表用的是 allNotesCache，不刷新的话删掉的笔记还留在首页上
                refreshAllNotesCache()
                refreshNoteWidget()
            }.onFailure { reportError(it) }
        }
    }

    // ── 回收站 ──
    // 之前删除只是软删除，数据层有完整 API（getDeletedNotes / restoreNote / permanentDeleteNote）
    // 但界面里一个入口都没有——删掉的笔记再也找不回来。现在把它接出来。

    private val _deletedNotes = MutableStateFlow<List<NoteEntity>>(emptyList())
    val deletedNotes: StateFlow<List<NoteEntity>> = _deletedNotes.asStateFlow()
    private var deletedNotesJob: Job? = null

    /** 载入回收站（已删除的笔记） */
    fun loadDeletedNotes() {
        deletedNotesJob?.cancel()
        deletedNotesJob = viewModelScope.launch {
            val userId = userRepository.currentUserId.first()
            repository.getDeletedNotes(userId).collect { _deletedNotes.value = it }
        }
    }

    /** 从回收站恢复 */
    fun restoreDeletedNote(note: NoteEntity) {
        viewModelScope.launch {
            runCatching {
                repository.restoreNote(note)
                // 恢复后要回到首页列表里
                refreshAllNotesCache()
            }.onFailure { reportError(it) }
        }
    }

    /** 永久删除（连带清掉它的块与双向链接） */
    fun permanentlyDeleteNote(note: NoteEntity) {
        viewModelScope.launch {
            runCatching {
                repository.permanentDeleteNote(note)
                refreshAllNotesCache()
            }.onFailure { reportError(it) }
        }
    }

    /** 清空回收站 */
    fun clearRecycleBin() {
        viewModelScope.launch {
            val userId = userRepository.currentUserId.first()
            runCatching { repository.clearRecycleBin(userId) }.onFailure { reportError(it) }
        }
    }

    // ── 属性（类型化字段）──
    // 界面上的属性入口已下线，只保留写入能力：模板 frontmatter 仍要把属性落库。

    /** 新增或更新一个属性 */
    fun saveProperty(property: NotePropertyEntity) {
        viewModelScope.launch {
            runCatching { propertyRepository.saveProperty(property) }.onFailure { reportError(it) }
        }
    }

    // ── 每日笔记 ──

    /**
     * 今日笔记：打开今天的笔记，没有就建一篇标题为 `yyyy-MM-dd` 的笔记。
     *
     * 同一天重复调用只会打开同一篇，不会建出第二篇。
     */
    suspend fun openTodayNote(): String? {
        val userId = userRepository.currentUserId.first()
        val title = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val existing = repository.getAllNotes(userId).first()
            .firstOrNull { it.title == title && !it.isDeleted }
        if (existing != null) {
            _selectedPageId.value = existing.id
            _selectedPage.value = existing
            return existing.id
        }
        return createNoteNow(title = title, content = "", type = "text")
    }

    /** 块引用选择器用：给某段文字分配 / 复用一个块 id */
    suspend fun ensureBlockId(noteId: String, lineIndex: Int, text: String): String? =
        blockRepository.ensureBlock(noteId, lineIndex, text)

    /** 关系图跳进来时用：查某个块在正文里的行号（定位不到返回 null） */
    suspend fun blockLineIndex(blockId: String): Int? =
        blockRepository.getBlock(blockId)?.lineIndex

    fun saveNoteContent(noteId: String, title: String, content: String) {        viewModelScope.launch {
            runCatching {
                val userId = userRepository.currentUserId.first()
                val existing = repository.getNoteById(noteId, userId).getOrNull()
                if (existing != null && (existing.title != title || existing.content != content)) {
                    val updated = existing.copy(title = title, content = content, updatedAt = System.currentTimeMillis())
                    repository.updateNote(updated)
                    // 回写内存快照：后续保存/编辑页读取到的都是最新值，杜绝跨字段覆盖
                    if (_selectedPage.value?.id == noteId) {
                        _selectedPage.value = updated
                    }
                    // 标题变了：重新解析指向它的链接
                    if (existing.title != title) {
                        linkRepository.resolveLinksAfterRename(updated)
                    }
                    // 正文变了：重建这篇笔记发出的链接
                    linkRepository.rebuildLinksForNote(updated)
                    // 正文变了：重建这篇笔记的块（块 id 靠内容指纹对齐，不会乱跳）
                    blockRepository.rebuildBlocks(updated.id, updated.content)
                    refreshBacklinks(updated)
                    // 正文/标题变了：跨笔记本缓存也要更新，否则「提到但未链接」这类
                    // 基于其它笔记正文的判定会拿到旧内容
                    refreshAllNotesCache()
                }
            }.onFailure { reportError(it) }
        }
    }

    fun saveNoteTags(noteId: String, tags: String) {
        viewModelScope.launch {
            runCatching {
                val userId = userRepository.currentUserId.first()
                val existing = repository.getNoteById(noteId, userId).getOrNull() ?: return@launch
                repository.updateNote(existing.copy(tags = tags, updatedAt = System.currentTimeMillis()))
                // 编辑页的快照要同步，否则再开一次标签抽屉看到的还是旧标签
                _selectedPage.value?.let { current ->
                    if (current.id == noteId) _selectedPage.value = current.copy(tags = tags)
                }
                refreshAllNotesCache()
            }.onFailure { reportError(it) }
        }
    }

    fun setGlobalSearchQuery(query: String) {
        _globalSearchQuery.value = query
        val parsed = com.tourisain.weijian.util.SearchQuery.parse(query)
        _globalSearchParsed.value = parsed
        if (parsed.isEmpty) {
            _globalSearchResults.value = emptyList()
            return
        }
        viewModelScope.launch {
            val userId = userRepository.currentUserId.first()
            val allNotes = repository.getAllNotes(userId).first()
                .filter { !it.isDeleted }
            // 相关度排序（打分规则见 util/SearchRelevance）：
            // 标题完全相等 > 标题开头 > 标题包含 > 正文包含；同分按 updatedAt 倒序
            val results = allNotes.filter {
                com.tourisain.weijian.util.SearchQuery.matches(it, parsed)
            }.sortedWith(
                compareByDescending<NoteEntity> {
                    com.tourisain.weijian.util.SearchRelevance.score(parsed.text, it.title, it.content)
                }.thenByDescending { it.updatedAt }
            )
                .map { note ->
                    val nbName = note.categoryId?.let { cid ->
                        _notebooks.value.find { it.id == cid }?.name ?: ""
                    } ?: ""
                    Pair(note, nbName)
                }
            _globalSearchResults.value = results
        }
    }

    fun updateNotebookColor(notebookId: String, color: String) {
        viewModelScope.launch {
            runCatching {
                _notebooks.value.find { it.id == notebookId }?.let {
                    categoryRepository.updateNoteCategory(it.copy(color = color))
                }
            }.onFailure { reportError(it) }
        }
    }

    /** 笔记排序（分区层下线后不再有 sort_order_in_section，排序仅在内存中体现） */
    fun reorderPages(reorderedPages: List<NoteEntity>) {
        viewModelScope.launch {
            runCatching {
                reorderedPages.forEachIndexed { index, note ->
                    repository.updateNote(note.copy(updatedAt = note.updatedAt))
                }
            }.onFailure { reportError(it) }
        }
    }

    // --- Revision History ---

    private val _pageRevisions = MutableStateFlow<List<NoteRevisionEntity>>(emptyList())
    val pageRevisions: StateFlow<List<NoteRevisionEntity>> = _pageRevisions.asStateFlow()

    fun loadPageRevisions(pageId: String) {
        viewModelScope.launch {
            try {
                val userId = userRepository.currentUserId.first()
                repository.getNoteRevisions(pageId, userId).collect { _pageRevisions.value = it }
            } catch (e: Exception) {
                reportError(e)
            }
        }
    }

    fun toggleShowArchived() {
        _showArchived.value = !_showArchived.value
        if (_showArchived.value) {
            loadNotebookArchived()
        } else {
            loadPages(_selectedNotebookId.value)
        }
    }

    fun toggleShowFavorites() {
        _showFavorites.value = !_showFavorites.value
        if (_showFavorites.value) {
            loadFavoritePages()
        } else {
            loadPages(_selectedNotebookId.value)
        }
    }

    /** 刷新收藏页面列表（删除后调用，避免残行） */
    fun refreshFavoritePages() {
        loadFavoritePages()
    }

    private fun loadFavoritePages() {
        viewModelScope.launch {
            runCatching {
                val userId = userRepository.currentUserId.first()
                val allNotes = repository.getAllNotes(userId).first()
                    .filter { it.isFavorite && !it.isDeleted }
                _favoritePages.value = allNotes.map { note ->
                    val nbName = note.categoryId?.let { cid ->
                        _notebooks.value.find { it.id == cid }?.name ?: ""
                    } ?: ""
                    Pair(note, nbName)
                }
            }.onFailure { reportError(it) }
        }
    }

    fun reorderPageItem(@Suppress("UNUSED_PARAMETER") pageId: String, fromIndex: Int, toIndex: Int) {
        val list = _pages.value.toMutableList()
        if (fromIndex in list.indices && toIndex in list.indices) {
            val item = list.removeAt(fromIndex)
            list.add(toIndex, item)
            _pages.value = list
            reorderPages(list)
        }
    }

    fun cloneNote(pageId: String) {
        viewModelScope.launch {
            runCatching {
                val userId = userRepository.currentUserId.first()
                val original = repository.getNoteById(pageId, userId).getOrNull() ?: return@launch
                val clone = original.copy(
                    id = java.util.UUID.randomUUID().toString(),
                    // 副本后缀走字符串资源，避免英文/法文环境下写入中文标题
                    title = original.title + context.getString(R.string.note_copy_suffix),
                    createdAt = System.currentTimeMillis(),
                    updatedAt = System.currentTimeMillis()
                )
                repository.insertNote(clone)
            }.onFailure { reportError(it) }
        }
    }

    /** 设置 / 清除提醒（null = 清除：同时撤掉已排的闹钟） */
    fun setPageReminder(pageId: String, reminderTime: Long?) {
        viewModelScope.launch {
            runCatching {
                val userId = userRepository.currentUserId.first()
                val note = repository.getNoteById(pageId, userId).getOrNull() ?: return@launch
                repository.updateNote(note.copy(reminderAt = reminderTime))
                val reminderId = "note_reminder_$pageId"
                if (reminderTime == null) {
                    reminderManager.cancelReminder(reminderId)
                } else {
                    reminderManager.scheduleReminder(
                        reminderId,
                        reminderTime,
                        note.title.ifBlank { context.getString(R.string.reminder_default_title) },
                        note.content.take(50)
                    )
                }
            }.onFailure { reportError(it) }
        }
    }

    fun updateNoteSkin(pageId: String, skinId: String) {
        viewModelScope.launch {
            runCatching {
                val userId = userRepository.currentUserId.first()
                val note = repository.getNoteById(pageId, userId).getOrNull() ?: return@launch
                repository.updateNote(note.copy(skinId = skinId))
            }.onFailure { reportError(it) }
        }
    }
    /** 设置 / 清除封面（传 null 表示清除） */
    fun updateNoteCover(pageId: String, coverUri: String?) {
        viewModelScope.launch {
            runCatching {
                val userId = userRepository.currentUserId.first()
                val note = repository.getNoteById(pageId, userId).getOrNull() ?: return@launch
                val updated = note.copy(coverUri = coverUri)
                repository.updateNote(updated)
                // 回写内存快照：编辑器读的是 _selectedPage（打开时取的一次快照），
                // 不回写的话封面写进库了、界面还是旧的 —— 和收藏/标签同一条路
                if (_selectedPage.value?.id == pageId) {
                    _selectedPage.value = updated
                }
            }.onFailure { reportError(it) }
        }
    }

    // ── 双向链接 ──

    /** 当前笔记的反链（引用了它的其它笔记） */
    private val _backlinks = MutableStateFlow<List<NoteEntity>>(emptyList())
    val backlinks: StateFlow<List<NoteEntity>> = _backlinks.asStateFlow()

    /** 刷新当前笔记的反链列表 */
    fun refreshBacklinks(note: NoteEntity) {
        viewModelScope.launch {
            runCatching {
                val userId = userRepository.currentUserId.first()
                val sourceIds = linkRepository.getBacklinkSourceIds(note.id, note.title).first()
                val notes = sourceIds.mapNotNull { id -> repository.getNoteById(id, userId).getOrNull() }
                _backlinks.value = notes.filter { !it.isDeleted }
            }.onFailure { reportError(it) }
        }
    }

    private fun reportError(error: Throwable) {
        ErrorReporter.reportException(context, error)
    }
}

/** 书架封面卡统计：笔记数 + 最近更新时间 */
data class ShelfStats(val count: Int, val latestUpdatedAt: Long)
