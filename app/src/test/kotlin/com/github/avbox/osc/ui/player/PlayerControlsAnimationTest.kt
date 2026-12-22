package com.github.avbox.osc.ui.player

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PlayerControlsAnimationTest {

    // 控件显隐已改官方 GlassMotion folme 预设（popupEnter/
    // dialogExit/fadeIn/fadeOut），不再有 120ms tween 常量与
    // M3 easing 可断言；只保留几何/缩放预算。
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
}
