package com.github.avbox.osc.ui.navbar

import com.github.avbox.osc.ui.WindowWidthClass
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import com.github.avbox.osc.ui.md3host.Md3NavigationRailDefaults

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
    fun railReserveDp_expandedMatchesWideRailGeometry() {
        assertEquals(
            Md3NavigationRailDefaults.ExpandedWidth.value.toInt(),
            NavMetrics.railReserveDp(expanded = true),
        )
        // 收起为贴边 80 rail，内容预留 80（非旧顶部胶囊 0）。
        assertEquals(
            Md3NavigationRailDefaults.CollapsedWidth.value.toInt(),
            NavMetrics.railReserveDp(expanded = false),
        )
        assertEquals(80, NavMetrics.railReserveDp(expanded = false))
        assertEquals(240, NavMetrics.railReserveDp(expanded = true))
    }

    @Test
    fun bottomReserveDp_onlyHorizontalBarReserves() {
        assertEquals(
            NavMetrics.FLOATING_OVERLAY_DP,
            NavMetrics.bottomReserveDp(NavAxis.Horizontal),
        )
        assertEquals(0, NavMetrics.bottomReserveDp(NavAxis.Vertical))
    }

    @Test
    fun barCrossDp_matchesFloatingToolbarD() {
        // D 案 B 档：胶囊高 64（Floating Toolbar）、底距 16、
        // 搜索圆钮同高 64、间距 12；内容底部留白合计 96。
        assertEquals(64, NavMetrics.BAR_CROSS_DP)
        assertEquals(16, NavMetrics.MARGIN_DP)
        assertEquals(16, NavMetrics.BOTTOM_MARGIN_DP)
        assertEquals(64, NavMetrics.SEARCH_BUTTON_DP)
        assertEquals(NavMetrics.BAR_CROSS_DP, NavMetrics.SEARCH_BUTTON_DP)
        assertEquals(12, NavMetrics.SEARCH_GAP_DP)
        assertEquals(80, NavMetrics.FLOATING_OVERLAY_DP)
        assertEquals(96, NavMetrics.CONTENT_BOTTOM_RESERVE_DP)
    }

    @Test
    fun bandExtent_leavesRoomBeyondTheNavItself() {
        assertTrue(NavMetrics.BAND_EXTENT_DP > NavMetrics.FLOATING_OVERLAY_DP)
    }

    @Test
    fun overlayReserve_isBarPlusMargin() {
        assertEquals(
            NavMetrics.BAR_CROSS_DP + NavMetrics.BOTTOM_MARGIN_DP,
            NavMetrics.FLOATING_OVERLAY_DP,
        )
    }
}
