package com.tourisain.weijian.util

/**
 * 外观定制（借鉴 jotsy 的卡片风格 / 阅读页预设 / 主题色 / 封面位置）。
 *
 * 写法上刻意**不写 8 份各画一遍的布局**：每种风格只是几个「旋钮」的组合
 * （标题多大、摘要几行、要不要色条、纸片底色、封面多大……），
 * 外观差异一眼能看出来，新增一种风格也只多一行。
 */
object Appearance {

    /** 封面出现在哪里 */
    enum class CoverSlot { DETAIL_TOP, LIST_THUMB, BOTH, NONE }

    /** 列表卡片风格 */
    data class CardStyle(
        val id: String,
        val showSnippet: Boolean = true,
        val snippetLines: Int = 1,
        val titleBold: Boolean = true,
        /** 标题字号；0 = 用默认 */
        val titleSizeSp: Int = 0,
        val showMeta: Boolean = true,
        val accentBar: Boolean = true,
        /** 纸片底色（便签 / 手账风） */
        val paperSurface: Boolean = false,
        /** 封面缩略图边长；0 = 不显示 */
        val coverSizeDp: Int = 46,
        val rowPaddingDp: Int = 10
    )

    /** 详情页预设 */
    data class DetailPreset(
        val id: String,
        val coverSlot: CoverSlot = CoverSlot.DETAIL_TOP,
        val titleSizeSp: Int = 24,
        /** 标题用衬线（纸书风）还是无衬线 */
        val serifTitle: Boolean = true,
        /** 标题居中 */
        val centerTitle: Boolean = false,
        val showMetaFooter: Boolean = true,
        /** 正文行距；0 = 用默认 */
        val bodyLineHeightSp: Int = 0,
        /** 正文收成窄栏（居中阅读） */
        val narrowColumn: Boolean = false,
        /** 纸张底纹（横线） */
        val paperTexture: Boolean = false
    )

    /** 8 种卡片风格（经典 / 紧凑 / 杂志 / 极简 / 画廊 / 便签 / 手账 / 心情色） */
    val CARD_STYLES: List<CardStyle> = listOf(
        CardStyle("classic"),
        CardStyle("compact", showSnippet = false, showMeta = false, rowPaddingDp = 6),
        CardStyle("magazine", snippetLines = 2, titleSizeSp = 17, rowPaddingDp = 14),
        CardStyle("minimal", showSnippet = false, showMeta = false, accentBar = false, rowPaddingDp = 8),
        CardStyle("gallery", snippetLines = 2, titleSizeSp = 18, coverSizeDp = 56, rowPaddingDp = 12),
        CardStyle("sticky", snippetLines = 2, paperSurface = true, rowPaddingDp = 12),
        CardStyle("journal", titleBold = false, snippetLines = 2, accentBar = false, rowPaddingDp = 12),
        CardStyle("mood", snippetLines = 2, titleSizeSp = 16, paperSurface = true, accentBar = false)
    )

    /** 8 种详情页预设（经典 / 纸书 / 杂志 / 极简 / 夜读 / 手账 / 心情色 / 沉浸） */
    val DETAIL_PRESETS: List<DetailPreset> = listOf(
        DetailPreset("classic"),
        DetailPreset("paper", paperTexture = true, narrowColumn = true, bodyLineHeightSp = 28),
        DetailPreset("magazine", titleSizeSp = 28, showMetaFooter = false, centerTitle = true, serifTitle = false),
        DetailPreset("minimal", coverSlot = CoverSlot.NONE, titleSizeSp = 20, showMetaFooter = false, serifTitle = false, narrowColumn = true),
        DetailPreset("night", bodyLineHeightSp = 32, narrowColumn = true, serifTitle = false),
        DetailPreset("journal", titleSizeSp = 26, paperTexture = true, bodyLineHeightSp = 30),
        DetailPreset("mood", titleSizeSp = 26, bodyLineHeightSp = 30, centerTitle = true),
        DetailPreset("immersive", coverSlot = CoverSlot.NONE, titleSizeSp = 22, showMetaFooter = false, bodyLineHeightSp = 32, serifTitle = false)
    )

    /** 封面位置的 4 种选择 */
    val COVER_SLOTS: List<CoverSlot> = listOf(
        CoverSlot.DETAIL_TOP, CoverSlot.LIST_THUMB, CoverSlot.BOTH, CoverSlot.NONE
    )

    /** 主题色：12 色系 × 4 档 = 48 个色块 */
    const val THEME_HUES = 12
    const val THEME_LEVELS = 4
    const val THEME_COUNT = THEME_HUES * THEME_LEVELS
    /** 默认：藏青第 3 档（浅色模式正好是 #2F4A6D） */
    const val DEFAULT_THEME = 2

    private val HUES = intArrayOf(
        0xFF2F4A6D.toInt(), 0xFF3B5B8A.toInt(), 0xFF1F5D52.toInt(), 0xFF2E6B4F.toInt(),
        0xFF4E6B2A.toInt(), 0xFF8A6320.toInt(), 0xFF8C3A2B.toInt(), 0xFF96355A.toInt(),
        0xFF6B3A8C.toInt(), 0xFF4A3C8C.toInt(), 0xFF4A5568.toInt(), 0xFF3F3F46.toInt()
    )

    private val LIGHT_FACTORS = floatArrayOf(1.55f, 1.24f, 1.0f, 0.72f)
    private val DARK_FACTORS = floatArrayOf(2.6f, 2.3f, 2.1f, 1.8f)

    /** 主题色块的 ARGB（浅色模式用 / 深色模式用） */
    fun themeArgb(index: Int, dark: Boolean): Int {
        val safe = index.coerceIn(0, THEME_COUNT - 1)
        val hue = HUES[safe / THEME_LEVELS]
        val level = safe % THEME_LEVELS
        return shade(hue, if (dark) DARK_FACTORS[level] else LIGHT_FACTORS[level])
    }

    private fun shade(argb: Int, factor: Float): Int {
        val a = (argb ushr 24) and 0xFF
        val r = (((argb shr 16) and 0xFF) * factor).toInt().coerceIn(0, 255)
        val g = (((argb shr 8) and 0xFF) * factor).toInt().coerceIn(0, 255)
        val b = ((argb and 0xFF) * factor).toInt().coerceIn(0, 255)
        return (a shl 24) or (r shl 16) or (g shl 8) or b
    }

    fun cardStyle(id: String): CardStyle = CARD_STYLES.firstOrNull { it.id == id } ?: CARD_STYLES.first()

    fun detailPreset(id: String): DetailPreset = DETAIL_PRESETS.firstOrNull { it.id == id } ?: DETAIL_PRESETS.first()

    fun coverSlot(id: String): CoverSlot = COVER_SLOTS.firstOrNull { it.name == id } ?: CoverSlot.DETAIL_TOP

    /** 卡片风格里的封面位置由「封面位置」总开关决定 */
    fun coverInList(style: CardStyle, slot: CoverSlot): Boolean =
        slot == CoverSlot.LIST_THUMB || slot == CoverSlot.BOTH

    fun coverInDetail(preset: DetailPreset, slot: CoverSlot): Boolean =
        slot == CoverSlot.DETAIL_TOP || slot == CoverSlot.BOTH
}
