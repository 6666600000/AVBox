package com.github.avbox.osc.ui.navbar

import com.github.avbox.osc.ui.WindowWidthClass
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import com.github.avbox.osc.ui.md3glass.GlassNavigationBarDefaults
import com.github.avbox.osc.ui.md3glass.GlassNavigationRailDefaults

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
    fun railReserveDp_expandedMatchesOfficialPanelGeometry() {
        val official = GlassNavigationRailDefaults.Margin +
            GlassNavigationRailDefaults.ExpandedWidth
        assertEquals(official.value.toInt(), NavMetrics.railReserveDp(expanded = true))
        // 收起胶囊压顶栏行，不预留起始宽度（负向断言）。
        assertEquals(0, NavMetrics.railReserveDp(expanded = false))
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
    fun barCrossDp_matchesOfficialNavigationBarHeight() {
        assertEquals(
            GlassNavigationBarDefaults.Height.value.toInt(),
            NavMetrics.BAR_CROSS_DP,
        )
        assertEquals(
            GlassNavigationRailDefaults.Margin.value.toInt(),
            NavMetrics.MARGIN_DP,
        )
        // rc06 NavigationBarMinimumBottomPadding（internal，无公开
        // Defaults 可对照）：横栏预留 = 栏高 64 + 底边距下限 24。
        assertEquals(24, NavMetrics.BOTTOM_MARGIN_DP)
        assertEquals(88, NavMetrics.FLOATING_OVERLAY_DP)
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
