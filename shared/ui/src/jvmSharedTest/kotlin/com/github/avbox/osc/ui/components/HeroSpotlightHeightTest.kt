package com.github.avbox.osc.ui.components

import org.junit.Assert.assertEquals
import org.junit.Test

class HeroSpotlightHeightTest {

    @Test
    fun smallPortraitFollowsRatio() {
        assertEquals(294f, heroSpotlightHeight(600).value, 0.01f)
    }

    @Test
    fun landscapeShortScreenClampsToMinHeight() {
        assertEquals(240f, heroSpotlightHeight(400).value, 0.01f)
    }

    @Test
    fun normalScreenFollowsRatio() {
        assertEquals(392f, heroSpotlightHeight(800).value, 0.01f)
    }

    @Test
    fun tallScreenClampsToMaxHeight() {
        assertEquals(480f, heroSpotlightHeight(1400).value, 0.01f)
    }
}
