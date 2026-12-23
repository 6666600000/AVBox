package com.github.avbox.osc.ui.navbar

import com.github.avbox.osc.ui.WindowWidthClass

object NavMetrics {

    /** 竖轨边距：官方 GlassNavigationRailDefaults.Margin（12dp），右下搜索钮同档。 */
    const val MARGIN_DP = 12

    /**
     * 横栏底边距下限：锁定版 rc06
     * miuix-ui internal/NavigationBarInsets.kt
     * NavigationBarMinimumBottomPadding = 24dp，官方
     * GlassNavigationBar 内部自带该下边距（与系统
     * navigationBars inset 取大）。预留只算下限档，
     * 系统 inset 更大时由 pageContentPadding 另加。
     */
    const val BOTTOM_MARGIN_DP = 24

    /** 玻璃栏高：官方 GlassNavigationBarDefaults.Height（54dp）。 */
    const val BAR_CROSS_DP = 54

    const val FLOATING_OVERLAY_DP = BAR_CROSS_DP + BOTTOM_MARGIN_DP

    /** 玻璃导航栏 backdrop 采样带在栏体之外的余量。 */
    const val GLASS_BACKDROP_BAND_MARGIN_DP = 64

    const val BAND_EXTENT_DP = FLOATING_OVERLAY_DP + GLASS_BACKDROP_BAND_MARGIN_DP

    /**
     * 官方 GlassNavigationRail 展开阈值：example
     * shouldExpandNavigationRail（窗宽 >= 1200dp 展开面板，
     * 以下收起为顶部胶囊）。
     */
    const val RAIL_EXPAND_MIN_WIDTH_DP = 1200

    /**
     * 展开面板占用的起始预留：官方
     * GlassNavigationRailDefaults.Margin（12dp）+
     * ExpandedWidth（250dp），同 example overlayStart 口径。
     * 收起胶囊悬在顶栏行内，不预留起始宽度。
     */
    const val RAIL_EXPANDED_RESERVE_DP = 262

    fun axisFor(widthClass: WindowWidthClass): NavAxis =
        if (widthClass == WindowWidthClass.Compact) NavAxis.Horizontal else NavAxis.Vertical

    fun railExpandedForWidth(windowWidthDp: Int): Boolean =
        windowWidthDp >= RAIL_EXPAND_MIN_WIDTH_DP

    fun railReserveDp(expanded: Boolean): Int =
        if (expanded) RAIL_EXPANDED_RESERVE_DP else 0

    /** 底部预留：横栏悬浮预留栏高+边距，竖轨不占底部。 */
    fun bottomReserveDp(axis: NavAxis): Int =
        if (axis == NavAxis.Horizontal) FLOATING_OVERLAY_DP else 0
}
