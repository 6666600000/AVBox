package com.github.avbox.osc.ui.navbar

import com.github.avbox.osc.ui.WindowWidthClass

object NavMetrics {

    /** 宽屏竖轨搜索钮边距（MD3 FAB 边距 16dp，批 6 展开窗口再定案）。 */
    const val MARGIN_DP = 16

    /**
     * 窄屏官方 NavigationBar 高 80dp（纯规范版批 2，合同
     * docs/md3ex-pure-checklist.md 屏 05）：贴底全宽、指示器
     * secondaryContainer、系统导航栏 inset 由组件自理；
     * 旧悬浮胶囊底栏 + 外挂搜索圆钮形态已删，不留开关。
     */
    const val BAR_HEIGHT_DP = 80

    /**
     * Wide rail 展开阈值：窗宽 >= 1200dp 默认展开
     * （expanded 档），以下收起 80 rail，可手动 toggle。
     */
    const val RAIL_EXPAND_MIN_WIDTH_DP = 1200

    /** Wide rail 首帧预留估计 80，实测宽回报后即以实测为准。 */
    const val RAIL_COLLAPSED_DP = 80

    fun axisFor(widthClass: WindowWidthClass): NavAxis =
        if (widthClass == WindowWidthClass.Compact) NavAxis.Horizontal else NavAxis.Vertical

    fun railExpandedForWidth(windowWidthDp: Int): Boolean =
        windowWidthDp >= RAIL_EXPAND_MIN_WIDTH_DP

    /** 底部预留：官方 NavigationBar 高（页面再加 16 呼吸距），竖轨不占底部。 */
    fun bottomReserveDp(axis: NavAxis): Int =
        if (axis == NavAxis.Horizontal) BAR_HEIGHT_DP else 0
}
