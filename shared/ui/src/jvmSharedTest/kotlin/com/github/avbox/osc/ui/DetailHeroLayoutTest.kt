package com.github.avbox.osc.ui

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DetailHeroLayoutTest {

    @Test
    fun flat_offForPhonePortrait() {
        assertFalse(flatHeroLayout(360, 360, 800))
    }

    @Test
    fun flat_offForPhoneLandscape() {
        assertFalse(flatHeroLayout(360, 800, 360))
    }

    @Test
    fun flat_onForTabletLandscape() {
        assertTrue(flatHeroLayout(617, 1097, 617))
    }

    @Test
    fun flat_onAtSmallestWidthBoundary() {
        assertTrue(flatHeroLayout(600, 1000, 600))
    }

    @Test
    fun flat_offForTabletPortrait() {
        assertFalse(flatHeroLayout(617, 617, 1097))
    }

    @Test
    fun heroImageHeight_tallerForWhiteCardFlow() {
        // 沉浸式详情海报：0.60 屏高，钳制 400..600dp。
        assertEquals(480.dp, detailHeroImageHeight(800))
        assertEquals(400.dp, detailHeroImageHeight(400))
        assertEquals(600.dp, detailHeroImageHeight(1200))
    }

    @Test
    fun flat_offForSquareWindow() {
        assertFalse(flatHeroLayout(700, 700, 700))
    }
}
