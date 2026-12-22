package com.github.avbox.osc.ui.navbar

import com.github.avbox.osc.ui.WindowWidthClass

object NavMetrics {

    const val MARGIN_DP = 12

    /** 玻璃栏高：官方 GlassNavigationBarDefaults.Height（54dp）。 */
    const val BAR_CROSS_DP = 54

    /** 悬浮导航单槽主轴长 48dp（横竖同档，官方 Glass 栏形态）。 */
    const val SLOT_MAIN_DP = 48

    const val FLOATING_OVERLAY_DP = BAR_CROSS_DP + MARGIN_DP

    /** 玻璃导航栏 backdrop 采样带在栏体之外的余量。 */
    const val GLASS_BACKDROP_BAND_MARGIN_DP = 64

    const val BAND_EXTENT_DP = FLOATING_OVERLAY_DP + GLASS_BACKDROP_BAND_MARGIN_DP

    fun axisFor(widthClass: WindowWidthClass): NavAxis =
        if (widthClass == WindowWidthClass.Compact) NavAxis.Horizontal else NavAxis.Vertical

    /** 独立动作钮（搜索）恒在末端，不插进 tab 中间。 */
    fun actionSlotFor(tabCount: Int): Int = tabCount

    fun slotIndexOfTab(tab: Int, actionSlot: Int?): Int =
        if (actionSlot != null && tab >= actionSlot) tab + 1 else tab

    fun tabIndexOfSlot(slot: Int, actionSlot: Int?): Int =
        if (actionSlot != null && slot > actionSlot) slot - 1 else slot

    // 横栏官方 GlassNavigationBar 恒悬浮（无模糊 backdrop=null
    // 不透明回退）、竖轨恒悬浮，均预留。
    fun reserveDp(blurSupported: Boolean, axis: NavAxis): Int = FLOATING_OVERLAY_DP
}
