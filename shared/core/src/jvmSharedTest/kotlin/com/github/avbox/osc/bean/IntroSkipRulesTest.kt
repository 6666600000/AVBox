package com.github.avbox.osc.bean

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
    fun plausibleIntroAcceptsNormalAndRejectsAbnormal() {
        assertEquals(
            SkipSegment(228_664, 246_511),
            IntroSkipRules.plausibleIntro(SkipSegment(228_664, 246_511), 3_480_000),
        )
        assertEquals(
            SkipSegment(null, 90_000),
            IntroSkipRules.plausibleIntro(SkipSegment(null, 90_000), 2_700_000),
        )
        // 时长未知只查绝对上限
        assertEquals(
            SkipSegment(null, 90_000),
            IntroSkipRules.plausibleIntro(SkipSegment(null, 90_000)),
        )
        assertNull(IntroSkipRules.plausibleIntro(null, 2_700_000))
        assertNull(IntroSkipRules.plausibleIntro(SkipSegment(90_000, null), 2_700_000))
        assertNull(IntroSkipRules.plausibleIntro(SkipSegment(-1, 90_000), 2_700_000))
        // 倒置
        assertNull(IntroSkipRules.plausibleIntro(SkipSegment(90_000, 90_000), 2_700_000))
        assertNull(IntroSkipRules.plausibleIntro(SkipSegment(120_000, 90_000), 2_700_000))
        // 超长：结束点越过 15 分钟 / 段长越过 6 分钟
        assertNull(IntroSkipRules.plausibleIntro(SkipSegment(null, 901_000), 7_200_000))
        assertNull(IntroSkipRules.plausibleIntro(SkipSegment(500_000, 900_000), 7_200_000))
        // 超界：结束点越过本集时长
        assertNull(IntroSkipRules.plausibleIntro(SkipSegment(null, 90_000), 60_000))
    }

    @Test
    fun plausibleOutroAcceptsNormalAndRejectsAbnormal() {
        assertEquals(
            SkipSegment(3_433_024, null),
            IntroSkipRules.plausibleOutro(SkipSegment(3_433_024, null), 3_480_000),
        )
        assertEquals(
            SkipSegment(2_500_000, 2_580_000),
            IntroSkipRules.plausibleOutro(SkipSegment(2_500_000, 2_580_000), 2_700_000),
        )
        // 段尾超界钳到集末保留，不整段丢弃
        assertEquals(
            SkipSegment(2_500_000, 2_700_000),
            IntroSkipRules.plausibleOutro(SkipSegment(2_500_000, 2_720_000), 2_700_000),
        )
        assertEquals(
            SkipSegment(2_500_000, 2_700_000),
            IntroSkipRules.plausibleOutro(SkipSegment(2_500_000, 2_900_000), 2_700_000),
        )
        // 距结尾 20 分钟的长片尾（字幕+彩蛋）放宽后收
        assertEquals(
            SkipSegment(6_000_000, null),
            IntroSkipRules.plausibleOutro(SkipSegment(6_000_000, null), 7_200_000),
        )
        // 时长未知只查绝对上限：电影片尾起点 90 分钟合法
        assertEquals(
            SkipSegment(5_400_000, null),
            IntroSkipRules.plausibleOutro(SkipSegment(5_400_000, null)),
        )
        assertNull(IntroSkipRules.plausibleOutro(null, 2_700_000))
        assertNull(IntroSkipRules.plausibleOutro(SkipSegment(null, 2_580_000), 2_700_000))
        assertNull(IntroSkipRules.plausibleOutro(SkipSegment(0, null), 2_700_000))
        // 倒置 / 超长
        assertNull(IntroSkipRules.plausibleOutro(SkipSegment(2_580_000, 2_500_000), 2_700_000))
        assertNull(IntroSkipRules.plausibleOutro(SkipSegment(1_000_000, 2_900_000)))
        // 超界：起点在前半段 / 起点越过片尾 / 距片尾超 30 分钟
        assertNull(IntroSkipRules.plausibleOutro(SkipSegment(120_000, null), 720_000))
        assertNull(IntroSkipRules.plausibleOutro(SkipSegment(2_700_000, null), 2_700_000))
        assertNull(IntroSkipRules.plausibleOutro(SkipSegment(5_300_000, null), 7_200_000))
    }

    @Test
    fun outroTailStartAppliesRelativeCaps() {
        // 45 分钟集借 90s 尾长：起点 43:30
        assertEquals(2_610_000L, IntroSkipRules.outroTailStartMs(2_700_000, 90_000))
        // 边界：尾长恰为时长 25% 通过
        assertEquals(1_800_000L, IntroSkipRules.outroTailStartMs(2_400_000, 600_000))
        // 自查案例：12 分钟短集借到 600s 尾长，起点落到第 2 分钟，丢弃
        assertNull(IntroSkipRules.outroTailStartMs(720_000, 600_000))
        // 尾长刚过 25% 丢弃
        assertNull(IntroSkipRules.outroTailStartMs(2_400_000, 601_000))
        assertNull(IntroSkipRules.outroTailStartMs(1_200_000, 301_000))
        // 起点 <60%（尾长 45%）丢弃
        assertNull(IntroSkipRules.outroTailStartMs(2_700_000, 1_215_000))
        // 绝对范围与未知时长
        assertNull(IntroSkipRules.outroTailStartMs(2_700_000, 9_999))
        assertNull(IntroSkipRules.outroTailStartMs(3_600_000, 601_000))
        assertNull(IntroSkipRules.outroTailStartMs(2_700_000, null))
        assertNull(IntroSkipRules.outroTailStartMs(0, 90_000))
        assertNull(IntroSkipRules.outroTailStartMs(2_700_000, -90_000))
    }

    @Test
    fun outroRejectsImplausibleSegments() {
        assertFalse(IntroSkipRules.outroShouldAdvance(100_000, 2_700_000, SkipSegment(90_000, null)))
        // 段尾超界钳到集末后按切集处理
        assertTrue(IntroSkipRules.outroShouldAdvance(2_600_000, 2_700_000, SkipSegment(2_500_000, 2_900_000)))
        assertFalse(IntroSkipRules.outroShouldAdvance(2_600_000, 2_700_000, null))
        assertFalse(IntroSkipRules.outroShouldAdvance(2_600_000, 0, SkipSegment(2_500_000, null)))
    }
}
