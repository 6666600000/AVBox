package com.github.avbox.osc.ui.navbar

import com.github.avbox.osc.ui.WindowWidthClass

object NavMetrics {

    /** 悬浮搜索钮边距（MD3 FAB 边距 16dp）。 */
    const val MARGIN_DP = 16

    /**
     * 横栏底边距下限 24dp（与系统 navigationBars inset
     * 取大，Md3NavigationBar 内部承接）；预留只算下限档。
     */
    const val BOTTOM_MARGIN_DP = 24

    /** 底栏高：MD3 navigation bar 80dp。 */
    const val BAR_CROSS_DP = 80

    const val FLOATING_OVERLAY_DP = BAR_CROSS_DP + BOTTOM_MARGIN_DP

    /** 导航采样带余量（tonal 化后仅预留口径保留）。 */
    const val GLASS_BACKDROP_BAND_MARGIN_DP = 64

    const val BAND_EXTENT_DP = FLOATING_OVERLAY_DP + GLASS_BACKDROP_BAND_MARGIN_DP

    /**
     * Wide rail 展开阈值：窗宽 >= 1200dp 默认展开
     * （expanded 档），以下收起 80 rail，可手动 toggle。
     */
    const val RAIL_EXPAND_MIN_WIDTH_DP = 1200

    /** Wide rail 收起宽 80 / 展开宽 240（贴边，无浮动边距）。 */
    const val RAIL_COLLAPSED_DP = 80
    const val RAIL_EXPANDED_RESERVE_DP = 240

    fun axisFor(widthClass: WindowWidthClass): NavAxis =
        if (widthClass == WindowWidthClass.Compact) NavAxis.Horizontal else NavAxis.Vertical

    fun railExpandedForWidth(windowWidthDp: Int): Boolean =
        windowWidthDp >= RAIL_EXPAND_MIN_WIDTH_DP

    /** 内容起始预留 = 当前 rail 宽（收起 80 / 展开 240）。 */
    fun railReserveDp(expanded: Boolean): Int =
        if (expanded) RAIL_EXPANDED_RESERVE_DP else RAIL_COLLAPSED_DP

    /** 底部预留：横栏悬浮预留栏高+边距，竖轨不占底部。 */
    fun bottomReserveDp(axis: NavAxis): Int =
        if (axis == NavAxis.Horizontal) FLOATING_OVERLAY_DP else 0
}
