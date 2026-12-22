package com.github.avbox.osc.ui.player

import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class PlayerControlsAnimationTest {

    @Test
    fun everyChromeAnimationRunsForOneHundredTwentyMillis() {
        assertEquals(120, PLAYER_IN_MS)
        assertEquals(120, PLAYER_OUT_MS)
        assertEquals(120, PLAYER_HINT_IN_MS)
        assertEquals(120, PLAYER_HINT_OUT_MS)
        assertEquals(120, PLAYER_SIDE_IN_MS)
        assertEquals(120, PLAYER_SIDE_OUT_MS)
        assertEquals(120, PLAYER_OSD_IN_MS)
        assertEquals(120, PLAYER_OSD_OUT_MS)
    }

    @Test
    fun hintAnimationIsFarShorterThanItsOneSecondLifetime() {
        assertTrue(PLAYER_HINT_IN_MS + PLAYER_HINT_OUT_MS <= 1000 / 3)
    }

    @Test
    fun everyTimingConstantIsUnified() {
        assertEquals(PLAYER_IN_MS, PLAYER_HINT_IN_MS)
        assertEquals(PLAYER_OUT_MS, PLAYER_HINT_OUT_MS)
    }

    @Test
    fun sideButtonsMatchTheBarTiming() {
        assertEquals(PLAYER_IN_MS, PLAYER_SIDE_IN_MS)
        assertEquals(PLAYER_OUT_MS, PLAYER_SIDE_OUT_MS)
    }

    @Test
    fun osdMatchesTheBarTiming() {
        assertEquals(PLAYER_IN_MS, PLAYER_OSD_IN_MS)
        assertEquals(PLAYER_OUT_MS, PLAYER_OSD_OUT_MS)
    }

    @Test
    fun enterUsesDecelerateAndExitUsesAccelerate() {
        assertSame(LinearOutSlowInEasing, PLAYER_ENTER_EASING)
        assertSame(FastOutLinearInEasing, PLAYER_EXIT_EASING)
    }

    @Test
    fun hintSlideStaysInsideTheLocalMotionBudget() {
        assertTrue(PLAYER_HINT_SLIDE_DP in 1..16)
    }

    @Test
    fun pressAndSideScalesStayInsideTheProjectRange() {
        assertTrue(PLAYER_SIDE_SCALE in 0.85f..0.95f)
        // 按压缩放走官方 GlassMotion 0.99 口径，不再与侧边
        // 入场缩放同档。
        assertEquals(0.99f, PLAYER_PRESS_SCALE, 0.001f)
    }

    @Test
    fun reentryBudgetStaysUnderHalfASecond() {
        assertTrue(PLAYER_IN_MS + PLAYER_OUT_MS <= 500)
    }
}
