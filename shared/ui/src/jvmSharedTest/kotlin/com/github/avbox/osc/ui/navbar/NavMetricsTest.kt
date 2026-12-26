package com.github.avbox.osc.ui.navbar

import com.github.avbox.osc.ui.WindowWidthClass
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NavMetricsTest {

    @Test
    fun axisFor_onlyCompactUsesBottomBar() {
        assertEquals(NavAxis.Horizontal, NavMetrics.axisFor(WindowWidthClass.Compact))
        assertEquals(NavAxis.Vertical, NavMetrics.axisFor(WindowWidthClass.Medium))
        assertEquals(NavAxis.Vertical, NavMetrics.axisFor(WindowWidthClass.Expanded))
    }

    @Test
    fun railExpandedForWidth_matchesOfficialExampleThreshold() {
        assertFalse(NavMetrics.railExpandedForWidth(600))
        assertFalse(NavMetrics.railExpandedForWidth(840))
        assertFalse(NavMetrics.railExpandedForWidth(1199))
        assertTrue(NavMetrics.railExpandedForWidth(1200))
        assertTrue(NavMetrics.railExpandedForWidth(1600))
    }

    @Test
    fun railCollapsedDp_isFirstFrameReserveEstimate() {
        // 批 6 官方 WideNavigationRail：预留以实测宽为准，
        // 常量仅首帧估计。
        assertEquals(80, NavMetrics.RAIL_COLLAPSED_DP)
    }

    @Test
    fun bottomReserveDp_onlyHorizontalBarReserves() {
        assertEquals(
            NavMetrics.BAR_HEIGHT_DP,
            NavMetrics.bottomReserveDp(NavAxis.Horizontal),
        )
        assertEquals(0, NavMetrics.bottomReserveDp(NavAxis.Vertical))
    }

    @Test
    fun barHeight_matchesOfficialNavigationBar() {
        // 纯规范版批 2：官方 NavigationBar 高 80，悬浮胶囊/
        // 外挂搜索圆钮度量已删；内容底部预留即栏高。
        assertEquals(80, NavMetrics.BAR_HEIGHT_DP)
        assertEquals(16, NavMetrics.MARGIN_DP)
        assertEquals(
            NavMetrics.BAR_HEIGHT_DP,
            NavMetrics.bottomReserveDp(NavAxis.Horizontal),
        )
    }
}
