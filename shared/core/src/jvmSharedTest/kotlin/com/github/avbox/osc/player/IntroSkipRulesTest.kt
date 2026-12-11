package com.github.avbox.osc.player

import com.github.avbox.osc.bean.SkipSegment

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class IntroSkipRulesTest {

    @Test
    fun introFromStartSeeksToEnd() {
        val segment = SkipSegment(null, 90_000)
        assertEquals(90_000L, IntroSkipRules.introSeekTarget(0, 2_700_000, segment))
        assertEquals(90_000L, IntroSkipRules.introSeekTarget(45_000, 2_700_000, segment))
    }

    @Test
    fun introAfterRecapWaitsForSegmentStart() {
        val segment = SkipSegment(228_664, 246_511)
        assertNull(IntroSkipRules.introSeekTarget(120_000, 3_480_000, segment))
        assertEquals(246_511L, IntroSkipRules.introSeekTarget(230_000, 3_480_000, segment))
        assertNull(IntroSkipRules.introSeekTarget(246_000, 3_480_000, segment))
    }

    @Test
    fun introRejectsImplausibleSegments() {
        assertNull(IntroSkipRules.introSeekTarget(0, 2_700_000, null))
        assertNull(IntroSkipRules.introSeekTarget(0, 2_700_000, SkipSegment(0, null)))
        assertNull(IntroSkipRules.introSeekTarget(0, 60_000, SkipSegment(null, 90_000)))
        assertNull(IntroSkipRules.introSeekTarget(0, 7_200_000, SkipSegment(null, 1_200_000)))
        assertNull(IntroSkipRules.introSeekTarget(0, 0, SkipSegment(null, 90_000)))
    }

    @Test
    fun outroToEndAdvances() {
        val segment = SkipSegment(3_433_024, null)
        assertFalse(IntroSkipRules.outroShouldAdvance(3_000_000, 3_480_000, segment))
        assertTrue(IntroSkipRules.outroShouldAdvance(3_440_000, 3_480_000, segment))
        assertNull(IntroSkipRules.outroSeekTarget(3_440_000, 3_480_000, segment))
    }

    @Test
    fun outroWithPostCreditsSeeksPastCreditsOnly() {
        val segment = SkipSegment(2_500_000, 2_580_000)
        assertEquals(2_580_000L, IntroSkipRules.outroSeekTarget(2_510_000, 2_700_000, segment))
        assertFalse(IntroSkipRules.outroShouldAdvance(2_510_000, 2_700_000, segment))
    }

    @Test
    fun outroRejectsImplausibleSegments() {
        assertFalse(IntroSkipRules.outroShouldAdvance(100_000, 2_700_000, SkipSegment(90_000, null)))
        assertFalse(IntroSkipRules.outroShouldAdvance(2_600_000, 2_700_000, SkipSegment(2_500_000, 2_900_000)))
        assertFalse(IntroSkipRules.outroShouldAdvance(2_600_000, 2_700_000, null))
        assertFalse(IntroSkipRules.outroShouldAdvance(2_600_000, 0, SkipSegment(2_500_000, null)))
    }
}
