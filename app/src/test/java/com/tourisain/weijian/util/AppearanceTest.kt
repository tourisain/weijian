package com.tourisain.weijian.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** 外观定制：卡片风格 / 详情页预设 / 主题色 / 封面位置 */
class AppearanceTest {

    @Test
    fun `卡片风格八种且 id 唯一`() {
        assertEquals(8, Appearance.CARD_STYLES.size)
        assertEquals(8, Appearance.CARD_STYLES.map { it.id }.toSet().size)
    }

    @Test
    fun `详情页预设八种且 id 唯一`() {
        assertEquals(8, Appearance.DETAIL_PRESETS.size)
        assertEquals(8, Appearance.DETAIL_PRESETS.map { it.id }.toSet().size)
    }

    @Test
    fun `未知 id 回落���默认`() {
        assertEquals("classic", Appearance.cardStyle("nope").id)
        assertEquals("classic", Appearance.detailPreset("nope").id)
        assertEquals(Appearance.CoverSlot.DETAIL_TOP, Appearance.coverSlot("nope"))
    }

    @Test
    fun `默认主题色是藏青浅色`() {
        assertEquals(0xFF2F4A6D.toInt(), Appearance.themeArgb(Appearance.DEFAULT_THEME, dark = false))
    }

    @Test
    fun `主题色深浅两档不同且深色模式更亮`() {
        val light = Appearance.themeArgb(Appearance.DEFAULT_THEME, dark = false)
        val dark = Appearance.themeArgb(Appearance.DEFAULT_THEME, dark = true)
        assertNotEquals(light, dark)
        // 深色档的蓝通道要更亮（深色底上才看得清）
        assertTrue((dark and 0xFF) > (light and 0xFF))
    }

    @Test
    fun `四十八个色块覆盖十二色系四档`() {
        assertEquals(48, Appearance.THEME_COUNT)
        val all = (0 until Appearance.THEME_COUNT).map { Appearance.themeArgb(it, dark = false) }
        assertEquals(48, all.toSet().size)
    }

    @Test
    fun `封面位置决定列表与详情页是否显示`() {
        val style = Appearance.cardStyle("classic")
        val preset = Appearance.detailPreset("classic")
        assertTrue(Appearance.coverInList(style, Appearance.CoverSlot.LIST_THUMB))
        assertTrue(!Appearance.coverInList(style, Appearance.CoverSlot.DETAIL_TOP))
        assertTrue(Appearance.coverInDetail(preset, Appearance.CoverSlot.DETAIL_TOP))
        assertTrue(!Appearance.coverInDetail(preset, Appearance.CoverSlot.NONE))
        assertTrue(Appearance.coverInList(style, Appearance.CoverSlot.BOTH))
        assertTrue(Appearance.coverInDetail(preset, Appearance.CoverSlot.BOTH))
    }
}
