package com.github.avbox.osc.ui.navbar

import com.github.avbox.osc.ui.WindowWidthClass

object NavMetrics {

    /** 悬浮搜索钮边距（MD3 FAB 边距 16dp）。 */
    const val MARGIN_DP = 16

    /** 悬浮底栏底距（Floating Toolbar 距屏边 16dp，另加手势条 inset）。 */
    const val BOTTOM_MARGIN_DP = 16

    /** 悬浮导航胶囊高：MD3ex Floating Toolbar 64dp（D 案）。 */
    const val BAR_CROSS_DP = 64

    /** 独立搜索圆钮直径与胶囊同高 64dp（B 案），与胶囊间距 12dp。 */
    const val SEARCH_BUTTON_DP = 64
    const val SEARCH_GAP_DP = 12

    /** 悬浮层占位 = 胶囊高 + 底距（不含系统 inset）。 */
    const val FLOATING_OVERLAY_DP = BAR_CROSS_DP + BOTTOM_MARGIN_DP

    /**
     * 内容底部留白全页统一 96dp = 悬浮占位 80 + 页面既有
     * 16dp 呼吸距（首页/记录/设置滚动区均在 navBottom 上
     * 再加 16）。故传给页面的预留是 [FLOATING_OVERLAY_DP]，
     * 落到内容底边合计 96。
     */
    const val CONTENT_BOTTOM_RESERVE_DP = FLOATING_OVERLAY_DP + 16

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

    /** 底部预留：悬浮胶囊占位（页面再加 16 合计 96），竖轨不占底部。 */
    fun bottomReserveDp(axis: NavAxis): Int =
        if (axis == NavAxis.Horizontal) FLOATING_OVERLAY_DP else 0
}
