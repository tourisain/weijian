# 笔记页面稳定性方案（2026-08-14）

> 范围：文字笔记页 PageEditor（WYSIWYG 编辑 / 预览渲染）+ 保存链路 + 撤销历史 + 分享渲染 + 附件展示；
> 手写/语音/图片笔记仅列入边界核对项，不在本方案内改。
> 原则：先修「丢数据/崩溃」类硬伤，再收敛状态一致性，最后做性能与体验边界。

---

## 一、目标

1. 任何正常操作（编辑、快速交替改标题正文、撤销重做、切换编辑/预览、返回、杀进程）都不丢已输入内容、不崩溃。
2. 保存结果与用户所见一致（标题/正文互为最新，不相互覆盖）。
3. 长文编辑与预览不卡顿、分享渲染不 OOM。
4. 全部措施可回归验证（单测 + 真机场景清单）。

---

## 二、现状风险清单（代码级核实）

### P0 —— 数据丢失 / 崩溃

| # | 风险 | 根因（代码定位） | 影响 |
|---|------|------------------|------|
| R1 | **跨字段覆盖保存（标题↔正文）** | PageEditor 的 `onTitleChange(title)` 只传标题，NotebookView 用 `selectedPage!!.content`（内存旧值）补正文（[NotebookView.kt L408-409](file:///d:/bianchen/xiangmu/first/app/src/main/java/com/tourisain/weijian/presentation/notebook/NotebookView.kt)）；`onContentChange(content)` 同理用 `selectedPage!!.title` 补标题（L411-412）。而 `saveNoteContent`（[NotebookViewModel.kt L608-618](file:///d:/bianchen/xiangmu/first/app/src/main/java/com/tourisain/weijian/presentation/notebook/NotebookViewModel.kt)）只写 DB、**不回写 `_selectedPage`**，内存值始终陈旧。 | 快速交替编辑标题与正文时，后触发的保存用「旧内存值」覆盖另一字段的新内容 → **静默丢内容** |
| R2 | **`selectedPage!!` 空指针** | 保存回调内强制解包（L408/411）；页面被删除/切换/清理后回调仍可能触发。 | 崩溃 |
| R3 | **进程被杀丢最新编辑** | 保存链路两级 500ms 防抖（[PageEditor.kt L195-218](file:///d:/bianchen/xiangmu/first/app/src/main/java/com/tourisain/weijian/presentation/notebook/PageEditor.kt)），无 `ON_PAUSE/ON_STOP` 兜底；进程被杀时最多丢约 1s 内容。 | 数据丢失 |

### P1 —— 一致性 / 正确性

| # | 风险 | 根因 | 影响 |
|---|------|------|------|
| R4 | 双状态同步链冗余、可能乱序 | `contentTfv` →(500ms)→ `content` →(500ms)→ `onContentChange` → saveNoteContent，加上 `pushAfterAction` 即时写与 DisposableEffect 冲刷，多写路径并存（L178-218），undo/redo 与键入竞争时存在覆盖窗口。 | 偶发保存乱序/重复写 |
| R5 | IME 组合输入期间工具栏/快捷键动作丢弃组合串 | `applyEditorAction` 直接重建 `TextFieldValue`（无 composition 保留），拼音未上屏时点格式按钮会丢组合串。 | 输入内容丢失（体验） |
| R6 | 历史栈重复入栈 | `historyManager.push` 未去重（[EditorHistoryManager.kt](file:///d:/bianchen/xiangmu/first/app/src/main/java/com/tourisain/weijian/presentation/notebook/EditorHistoryManager.kt)），防抖+动作双推可能连续相同文本。 | 撤销"看起来没反应" |

### P2 —— 性能 / 体验 / 边界

| # | 风险 | 根因 | 影响 |
|---|------|------|------|
| R7 | 超长笔记编辑/预览卡顿 | WYSIWYG `render()` 每键 O(n) 重建；预览整篇非惰性渲染（MarkdownContent 全量组合）。 | 大文档掉帧 |
| R8 | 分享图 OOM | `NoteShareImage.render` 固定宽动态高，超长内容位图高度爆炸。 | 崩溃/分享失败 |
| R9 | 撤销/重做光标跳 0,0 | `contentTfv = TextFieldValue(prev)` 重建丢 selection。 | 体验差 |
| R10 | 复杂块（表格/代码/分割线）编辑态为简化文本 | 设计取舍（预览完整渲染），记录不修。 | 已知可接受 |

---

## 三、措施（分阶段）

### 阶段一：P0 防数据丢失与崩溃（必做）

**M1 —— 保存回调携带完整状态**
- `PageEditor` 用 `onSaveNote(title: String, content: String)` 替换 `onTitleChange/onContentChange` 两个单字段回调。
- 标题防抖与正文防抖合并为**单条防抖**（约 800ms）：任一字段变化即 `onSaveNote(title, contentTfv.text)`，且仅在「标题或正文确实变化」时触发；`DisposableEffect` 冲刷保留。
- 顺手修 `onKeyEvent` Ctrl+S 只存正文的问题（同走 onSaveNote）。

**M2 —— 消除陈旧内存值 + 去 `!!`**
- `saveNoteContent` 成功后将新值回写 `_selectedPage`（`copy(title, content, updatedAt)`），保证后续保存/列表读到的都是最新。
- `NotebookView` 回调改为 `selectedPage?.let { ... }` 兜底，不再强解包。

**M3 —— 生命周期兜底**
- `PageEditor` 挂 `LifecycleEventObserver(ON_PAUSE/ON_STOP)` → 立即冲刷 `onSaveNote(title, contentTfv.text)`（与 DisposableEffect 幂等）。
- 可选增强：ViewModel 持有 `draftTitle/draftContent`，旋转/进程重建时恢复。

**验证**：交替快速改标题+正文 → 返回后重进内容完整；后台杀进程重进不丢最后输入；删除笔记瞬间回调不崩溃。

### 阶段二：P1 一致性（必做）

**M4 —— 单源状态收敛**
- `content`（raw markdown）为唯一真相源；`contentTfv` 仅编辑器缓冲。
- 删除 `LaunchedEffect(content)` 二级防抖链，统一为：`contentTfv` 防抖 → `onSaveNote`；Ctrl+S / undo / redo / 工具栏动作直写 `contentTfv` 并由防抖收敛。
- 保存比较基准从 `note.title/note.content` 改为「上次已保存值」状态位，避免 M2 回写造成误判。

**M5 —— 组合输入期间保护动作**
- `applyEditorAction`/`pushAfterAction` 前检查 `contentTfv.composition != null`：组合中则忽略动作（用户完成输入后再点），或先丢弃组合串再执行（简单方案：忽略并轻提示）。快捷键同理。

**M6 —— 历史去重**
- `push` 时若新文本与 `undoStack.last()` 相同则跳过；undo/redo 后入栈照常。

**验证**：连续编辑+撤销+重做 50 轮状态一致；拼音连续输入中途点格式按钮不丢字。

### 阶段三：P2 性能与边界（按需）

**M7 —— 渲染 memo 与超长降级**
- `WysiwygTransformation` 以「文本实例 + 主题色版本」为 key 缓存最近结果，同文本不重算。
- 超长文本（如 >64KB）降级：仅渲染行内样式、跳过块级前缀处理（或直接纯文本），避免每键全量解析卡顿。
- 预览端保持现有设计；若仍卡顿，后续可改惰性分块渲染（大改，单独排期）。

**M8 —— 分享图高度上限**
- `NoteShareImage.render`：内容按可用高度截断并加省略号；位图高度封顶（如 4096px）内等比缩放；超限走「截断渲染」。

**M9 —— 撤销/重做恢复光标**
- undo/redo 后尽量把 selection 放回旧位置附近（记录偏移，clamp 到新长度）。

---

## 四、验证策略

1. **单测（JVM）**
   - `saveNoteContent` 回写 `_selectedPage` 断言（标题/正文/updatedAt）。
   - `EditorHistoryManager` 去重（连续同文本只入栈一次）与 100 步上限。
   - `applyEditorAction` 在组合串场景的纯函数行为（selection/文本）。
2. **真机场景清单**
   1. 交替快速改标题+正文 10 次 → 返回重进内容完整。
   2. 键入后立即按返回/切预览/杀进程 → 内容已保存。
   3. 拼音连续输入中途点粗体/待办等按钮 → 不丢字、光标正常。
   4. 连续 Ctrl+Z/Ctrl+Y 50 轮 → 内容往返一致。
   5. 10 万字笔记编辑（含大量 `**` 标记）→ 无明显卡顿。
   6. 超长笔记分享图片 → 不崩溃、内容截断合理。
   7. 删除笔记瞬间回调 → 不崩溃。
   8. 编辑/预览反复切换 → 内容一致。
   9. 深色/浅色切换 → 编辑渲染不闪、颜色正确。
   10. 分享/PDF 生成内容与编辑器所见一致（含 `<u>` 下划线）。

---

## 五、实施顺序

1. **阶段一（P0）**：M1 → M2 → M3。构建 Release + 单测。
2. **阶段二（P1）**：M4 → M5 → M6。构建 Release + 单测。
3. **阶段三（P2）**：M7 → M8 → M9（可拆分，按需交付）。
4. 每阶段结束更新 `.superpowers/sdd/progress.md`，不执行任何 git 操作。

## 六、边界与不做

- 手写/语音/图片笔记编辑器稳定性另行排期（笔画保存、附件持久化已达标，暂不动）。
- 预览端惰性渲染（大改）仅当 M7 后仍卡顿再评估。
- 复杂块编辑态富文本化（表格/代码可视化编辑）不在本次范围。
