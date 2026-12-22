package com.github.avbox.osc.ui.navbar

import com.github.avbox.osc.ui.WindowWidthClass

object NavMetrics {

    const val MARGIN_DP = 12

    /** 玻璃栏高：官方 GlassNavigationBarDefaults.Height（54dp）。 */
    const val BAR_CROSS_DP = 54

    /**
     * 悬浮导航单槽主轴长：官方 FloatingNavigationBarDefaults
     * 图标 28dp + IconPadding 10dp×2 = 48dp（横竖同档）。
     */
    const val SLOT_MAIN_DP = 48

    const val FLOATING_OVERLAY_DP = BAR_CROSS_DP + MARGIN_DP

    const val SURFACE_RAIL_WIDTH_DP = 80

    /** 玻璃导航栏 backdrop 采样带在栏体之外的余量。 */
    const val GLASS_BACKDROP_BAND_MARGIN_DP = 64

    const val BAND_EXTENT_DP = FLOATING_OVERLAY_DP + GLASS_BACKDROP_BAND_MARGIN_DP

    fun axisFor(widthClass: WindowWidthClass): NavAxis =
        if (widthClass == WindowWidthClass.Compact) NavAxis.Horizontal else NavAxis.Vertical

    fun actionSlotFor(tabCount: Int): Int = tabCount / 2

    fun slotIndexOfTab(tab: Int, actionSlot: Int?): Int =
        if (actionSlot != null && tab >= actionSlot) tab + 1 else tab

    fun tabIndexOfSlot(slot: Int, actionSlot: Int?): Int =
        if (actionSlot != null && slot > actionSlot) slot - 1 else slot

    fun reserveDp(blurSupported: Boolean, axis: NavAxis): Int = when {
        axis == NavAxis.Vertical -> if (blurSupported) FLOATING_OVERLAY_DP else SURFACE_RAIL_WIDTH_DP
        blurSupported -> FLOATING_OVERLAY_DP
        else -> 0
    }
}
