package com.tourisain.weijian.presentation.handwriting

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.tourisain.weijian.R
import com.tourisain.weijian.presentation.icons.Lucide
import com.tourisain.weijian.presentation.icons.AppBrushIcons
import com.tourisain.weijian.presentation.notebook.WeijianTheme

private val PEN_COLORS = listOf(0xFF000000, 0xFF1E88E5, 0xFFE53935, 0xFF43A047, 0xFFFFB300)

/** 底部色板按钮的触摸目标边长（MD3 要求 ≥ 48dp） */
private const val TOUCH_SIZE = 44
/** 笔触粗细（白板只留「颜色 + 橡皮擦」，粗细不再给用户挑） */
private const val PEN_WIDTH = 6f

/** 橡皮擦色：取暖纸底 White 的 ARGB（当前主题下 0xFFEAE2D4），以同色笔迹覆盖实现视觉擦除；get() 随主题实时取值 */
private val eraserColor: Long
    get() = WeijianTheme.White.toArgb().toLong()
private const val ERASER_WIDTH = 14f

/**
 * 扩展调色盘：12 色。
 *
 * 原先是 20 色（10 色系 × 深浅 2 档）铺满一屏，再加三条 HSV 滑块 —— 一屏塞不下、要滚动，
 * 找颜色的成本比画笔记还高。现在收敛到 12 个常用色，深浅成对；想要精确色值再展开自定义。
 */
private val EXTENDED_PALETTE = listOf(
    0xFFB71C1C, 0xFFE57373,
    0xFFF9A825, 0xFFFFEE58,
    0xFF2E7D32, 0xFF81C784,
    0xFF1565C0, 0xFF64B5F6,
    0xFF6A1B9A, 0xFFBA68C8,
    0xFF00838F, 0xFF4DD0E1
)

/**
 * 画笔颜色圆点（底部色板与调色盘弹窗共用）。
 *
 * 触摸目标 44dp（MD3 要求 ≥ 48dp，44 是常见折中），内圆按选中态放大。
 */
@Composable
private fun PenColorDot(
    color: Long,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = CircleShape,
        color = if (selected) WeijianTheme.PrimaryText else WeijianTheme.White,
        modifier = Modifier.size(TOUCH_SIZE.dp).clickable(onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Surface(
                shape = CircleShape,
                color = Color(color),
                modifier = Modifier.size(if (selected) 22.dp else 18.dp)
            ) {}
        }
    }
}

/** HSV → ARGB(Long)，供自定义调色使用 */
private fun hsvToArgb(h: Float, s: Float, v: Float): Long {
    val hi = ((h / 60f).toInt() % 6).coerceIn(0, 5)
    val f = h / 60f - (h / 60f).toInt()
    val p = v * (1f - s)
    val q = v * (1f - f * s)
    val t = v * (1f - (1f - f) * s)
    val (r, g, b) = when (hi) {
        0 -> Triple(v, t, p)
        1 -> Triple(q, v, p)
        2 -> Triple(p, v, t)
        3 -> Triple(p, q, v)
        4 -> Triple(t, p, v)
        else -> Triple(v, p, q)
    }
    fun toByte(x: Float) = (x * 255f).toInt().coerceIn(0, 255)
    return 0xFF000000L or (toByte(r).toLong() shl 16) or (toByte(g).toLong() shl 8) or toByte(b).toLong()
}

/** 单条 HSV 滑块：值域 0..1，左侧标签右侧百分比 */
@Composable
private fun HsvSliderRow(label: String, value: Float, onValueChange: (Float) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 2.dp)) {
        Text(
            text = label,
            fontSize = 12.sp,
            color = WeijianTheme.SecondaryText,
            modifier = Modifier.width(44.dp)
        )
        Slider(
            value = value.coerceIn(0f, 1f),
            onValueChange = onValueChange,
            modifier = Modifier.weight(1f),
            colors = SliderDefaults.colors(
                thumbColor = WeijianTheme.AccentBlack,
                activeTrackColor = WeijianTheme.AccentBlack,
                inactiveTrackColor = WeijianTheme.Separator
            )
        )
        Text(
            text = "${(value * 100f).toInt()}%",
            fontSize = 11.sp,
            color = WeijianTheme.TertiaryText,
            textAlign = TextAlign.End,
            modifier = Modifier.width(40.dp)
        )
    }
}

/** 手写笔记编辑器：顶部工具栏 + 画布 + 底部色板（可横滑、含调色盘与橡皮擦） */
@Composable
fun HandwritingEditorScreen(
    initialStrokes: List<Stroke>,
    onBack: () -> Unit,
    onSave: (List<Stroke>) -> Unit
) {
    // 系统返回与顶部返回按钮行为一致：笔迹实时保存，直接退出
    BackHandler(onBack = onBack)

    var strokes by remember { mutableStateOf(initialStrokes.toMutableList()) }
    // 撤销栈存「撤销前的整篇快照」，撤销/重做各存一份共享的 Stroke 引用
    var undoStack by remember { mutableStateOf(emptyList<List<Stroke>>()) }
    var currentColor by remember { mutableStateOf(PEN_COLORS.first()) }
    var currentWidth by remember { mutableStateOf(PEN_WIDTH) }
    var showPalette by remember { mutableStateOf(false) }
    // 调色盘里的 HSV 精确取色：默认收起，12 个常用色先顶着
    var showCustomColor by remember { mutableStateOf(false) }
    var eraserMode by remember { mutableStateOf(false) }
    // 进入橡皮擦模式前保存的颜色，退出时恢复
    var lastColor by remember { mutableStateOf(PEN_COLORS.first()) }
    // 自定义调色（HSV），会话内保留上次取值
    var customHue by remember { mutableStateOf(220f) }
    var customSat by remember { mutableStateOf(0.6f) }
    var customVal by remember { mutableStateOf(0.9f) }

    val persist = { list: List<Stroke> -> onSave(list) }

    // 切换橡皮擦：进入固定纸色+宽笔；再点恢复切换前的颜色
    val toggleEraser = {
        if (eraserMode) {
            currentColor = lastColor
            currentWidth = PEN_WIDTH
        } else {
            lastColor = currentColor
            currentColor = eraserColor
            currentWidth = ERASER_WIDTH
        }
        eraserMode = !eraserMode
    }

    // 选色（调色盘）：若处于橡皮擦模式则先退出，恢复笔触
    val selectColor = { color: Long ->
        if (eraserMode) {
            currentWidth = PEN_WIDTH
            eraserMode = false
        }
        currentColor = color
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WeijianTheme.White)
            .statusBarsPadding()
            // 底部两枚按钮要坐在系统导航栏之上，否则按不到
            .navigationBarsPadding()
    ) {
        // 顶部工具栏：无标题，背景与页面纸底一致
        Row(
            modifier = Modifier.fillMaxWidth().background(WeijianTheme.White).padding(horizontal = 4.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                // 手绘返回，不传 tint 保留自带藏青
                Icon(AppBrushIcons.ArrowBackBrush, stringResource(R.string.back))
            }
            Spacer(modifier = Modifier.weight(1f))
            IconButton(
                enabled = strokes.isNotEmpty(),
                onClick = {
                    if (strokes.isNotEmpty()) {
                        // shortcut: 只留最近 50 步，历史再深时旧状态无人回看
                        undoStack = (undoStack + listOf(strokes)).takeLast(50)
                        strokes = strokes.dropLast(1).toMutableList()
                        persist(strokes)
                    }
                }
            ) { Icon(AppBrushIcons.UndoBrush, stringResource(R.string.undo)) }
            // 无 RedoBrush，保留 Lucide
            IconButton(
                enabled = undoStack.isNotEmpty(),
                onClick = {
                    val last = undoStack.lastOrNull() ?: return@IconButton
                    undoStack = undoStack.dropLast(1)
                    strokes = last.toMutableList()
                    persist(strokes)
                }
            ) { Icon(Lucide.Redo, stringResource(R.string.redo), tint = WeijianTheme.PrimaryText) }
            // 无 EraserBrush，保留 Lucide
            IconButton(
                enabled = strokes.isNotEmpty(),
                onClick = {
                    // 清空前把整篇推进栈：撤销按钮此时已因空画布禁用，重做按钮成为唯一找回路径
                    undoStack = (undoStack + listOf(strokes)).takeLast(50)
                    strokes = mutableListOf()
                    persist(strokes)
                }
            ) { Icon(Lucide.Eraser, stringResource(R.string.clear_all), tint = WeijianTheme.PrimaryText) }
            // 无 CheckBrush，保留 Lucide
            IconButton(onClick = { persist(strokes) }) {
                Icon(Lucide.Check, stringResource(R.string.save), tint = WeijianTheme.PrimaryText)
            }
        }

        // 画布
        Box(modifier = Modifier.weight(1f)) {
            HandwritingCanvas(
                strokes = strokes,
                currentColor = currentColor,
                currentWidth = currentWidth,
                onStrokeAdded = { newStroke ->
                    strokes = (strokes + newStroke).toMutableList()
                    // 新笔迹使旧的重做分支失效，否则点重做会用旧快照覆盖刚画的笔
                    undoStack = emptyList()
                    persist(strokes)
                }
            )
        }

        // 底部：最简白板 —— 只留「笔的颜色」和「橡皮擦」两枚按钮
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(WeijianTheme.White)
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // 笔的颜色：当前色点 + 文字，点开调色盘
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = WeijianTheme.Surface,
                modifier = Modifier
                    .height(44.dp)
                    .clickable { showPalette = true }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color(if (eraserMode) lastColor else currentColor),
                        modifier = Modifier.size(18.dp)
                    ) {}
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.handwriting_pen_color),
                        fontSize = 14.sp,
                        color = WeijianTheme.PrimaryText
                    )
                }
            }
            // 橡皮擦：开关式，选中时反白
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = if (eraserMode) WeijianTheme.PrimaryText else WeijianTheme.Surface,
                modifier = Modifier
                    .height(44.dp)
                    .clickable { toggleEraser() }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Lucide.Eraser,
                        contentDescription = null,
                        tint = if (eraserMode) WeijianTheme.White else WeijianTheme.TertiaryText,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.handwriting_eraser),
                        fontSize = 14.sp,
                        color = if (eraserMode) WeijianTheme.White else WeijianTheme.PrimaryText
                    )
                }
            }
        }
    }

    // 调色盘弹窗：常用 5 色 + 扩展 12 色 + HSV 自定义调色
    if (showPalette) {
        Dialog(onDismissRequest = { showPalette = false }) {
            Surface(shape = RoundedCornerShape(16.dp), color = WeijianTheme.White) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = stringResource(R.string.handwriting_palette),
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Medium,
                            fontSize = 20.sp,
                            color = WeijianTheme.AccentBlack,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = { showPalette = false }) {
                            Icon(AppBrushIcons.CloseBrush, contentDescription = stringResource(R.string.close))
                        }
                    }
                    // 常用 5 色 + 扩展 12 色，一屏能挑完（每行 5 个，再多就被弹窗裁掉）
                    (PEN_COLORS + EXTENDED_PALETTE).chunked(5).forEach { rowColors ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.padding(vertical = 6.dp)
                        ) {
                            rowColors.forEach { color ->
                                PenColorDot(
                                    color = color,
                                    selected = currentColor == color,
                                    onClick = {
                                        selectColor(color)
                                        showPalette = false
                                    }
                                )
                            }
                        }
                    }
                    // 精确取色默认收起：12 个常用色够日常用了，要 HSV 再展开
                    TextButton(
                        onClick = { showCustomColor = !showCustomColor },
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        Text(
                            text = stringResource(
                                if (showCustomColor) R.string.handwriting_custom_color_hide
                                else R.string.handwriting_custom_color
                            ),
                            color = WeijianTheme.AccentBlack,
                            fontSize = 14.sp
                        )
                    }
                    if (showCustomColor) {
                        HsvSliderRow(label = stringResource(R.string.handwriting_hue), value = customHue / 360f) { customHue = it * 360f }
                        HsvSliderRow(label = stringResource(R.string.handwriting_saturation), value = customSat) { customSat = it }
                        HsvSliderRow(label = stringResource(R.string.handwriting_brightness), value = customVal) { customVal = it }
                    }
                    val customArgb = hsvToArgb(customHue, customSat, customVal)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(top = 8.dp)
                    ) {
                        Surface(shape = CircleShape, color = WeijianTheme.White, modifier = Modifier.size(40.dp)) {
                            Box(contentAlignment = Alignment.Center) {
                                Surface(shape = CircleShape, color = Color(customArgb), modifier = Modifier.size(26.dp)) {}
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = String.format("#%06X", customArgb.toInt() and 0xFFFFFF),
                            fontSize = 12.sp,
                            color = WeijianTheme.SecondaryText
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = WeijianTheme.AccentBlack,
                            modifier = Modifier.clickable {
                                selectColor(customArgb)
                                showPalette = false
                            }
                        ) {
                            Text(
                                text = stringResource(R.string.handwriting_apply_color),
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.Medium,
                                fontSize = 15.sp,
                                color = WeijianTheme.White,
                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
