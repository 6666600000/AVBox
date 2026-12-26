package com.github.avbox.osc.ui.components

import org.junit.Assert.assertEquals
import org.junit.Test

class HeroSpotlightHeightTest {

    // 设计稿矮横幅固定 154dp，不随屏高变（横屏/宽窗同档），
    // 负向断言：旧 0.49 屏高把分类组挤出首屏不得回潮。
    @Test
    fun fixedDesignHeightAcrossScreens() {
        assertEquals(154f, heroSpotlightHeight(400).value, 0.01f)
        assertEquals(154f, heroSpotlightHeight(800).value, 0.01f)
        assertEquals(154f, heroSpotlightHeight(890).value, 0.01f)
        assertEquals(154f, heroSpotlightHeight(1400).value, 0.01f)
    }
}
