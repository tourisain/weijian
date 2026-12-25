package com.tourisain.weijian.presentation.notebook

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.tourisain.weijian.util.Appearance

/**
 * 外观定制的全局状态（卡片风格 / 详情页预设 / 封面位置 / 主题色）。
 *
 * 跟 [WeijianTheme] 同一个套路：全局外观放全局对象里，页面直接读，
 * 不用把四个设置从 View 一路传到列表的每一层。
 */
object AppearanceState {
    var cardStyleId by mutableStateOf("classic")
    var detailPresetId by mutableStateOf("classic")
    var coverSlot by mutableStateOf(Appearance.CoverSlot.BOTH)
    var themeColorIndex by mutableStateOf(Appearance.DEFAULT_THEME)

    /** 当前的卡片风格 */
    val cardStyle: Appearance.CardStyle get() = Appearance.cardStyle(cardStyleId)

    /** 当前的详情页预设 */
    val detailPreset: Appearance.DetailPreset get() = Appearance.detailPreset(detailPresetId)

    /** 列表里是否显示封面 */
    val showCoverInList: Boolean get() = Appearance.coverInList(cardStyle, coverSlot)

    /** 详情页是否显示封面 */
    val showCoverInDetail: Boolean get() = Appearance.coverInDetail(detailPreset, coverSlot)
}
