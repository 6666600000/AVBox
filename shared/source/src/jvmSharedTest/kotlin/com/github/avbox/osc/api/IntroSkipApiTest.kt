package com.github.avbox.osc.api

import com.github.avbox.osc.bean.IntroSkipSegments
import com.github.avbox.osc.bean.SkipSegment
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class IntroSkipApiTest {

    @Test
    fun parseTheIntroDbReadsIntroAndCredits() {
        val json = """{"tvdb_id":81189,"type":"tv","season":1,"episode":1,"intro":[{"start_ms":228664,"end_ms":246511}],"credits":[{"start_ms":3433024,"end_ms":null}]}"""
        val segments = IntroSkipApi.parseTheIntroDb(json)!!
        assertEquals(228_664L, segments.intro?.startMs)
        assertEquals(246_511L, segments.intro?.endMs)
        assertEquals(3_433_024L, segments.outro?.startMs)
        assertNull(segments.outro?.endMs)
        assertEquals("theintrodb", segments.source)
    }

    @Test
    fun parseTheIntroDbNullStartMeansFromBeginning() {
        val json = """{"type":"movie","intro":[{"start_ms":null,"end_ms":90000}],"credits":[{"start_ms":5400000,"end_ms":null}]}"""
        val segments = IntroSkipApi.parseTheIntroDb(json)!!
        assertNull(segments.intro?.startMs)
        assertEquals(90_000L, segments.intro?.endMs)
    }

    @Test
    fun parseIntroDbReadsOutroAndNullIntro() {
        val json = """{"imdb_id":"tt0944947","media_type":"tv","season":1,"episode":1,"intro":null,"outro":{"start_sec":3631.5,"end_sec":3699.5,"start_ms":3631500,"end_ms":3699500}}"""
        val segments = IntroSkipApi.parseIntroDb(json)!!
        assertNull(segments.intro)
        assertEquals(3_631_500L, segments.outro?.startMs)
        assertEquals(3_699_500L, segments.outro?.endMs)
        assertEquals("introdb", segments.source)
    }

    @Test
    fun parseIntroDbFallsBackToSeconds() {
        val json = """{"intro":{"start_sec":2.5,"end_sec":58},"outro":null}"""
        val segments = IntroSkipApi.parseIntroDb(json)!!
        assertEquals(2_500L, segments.intro?.startMs)
        assertEquals(58_000L, segments.intro?.endMs)
        assertNull(segments.outro)
    }

    @Test
    fun parseDropsAbnormalSegmentsButKeepsValidSibling() {
        // 超长片头（结束点 20 分钟）丢弃，片尾保留，fallback/借用才有机会补片头
        val overlong = IntroSkipApi.parseTheIntroDb(
            """{"intro":[{"start_ms":0,"end_ms":1200000}],"credits":[{"start_ms":3433024,"end_ms":null}]}""",
        )!!
        assertNull(overlong.intro)
        assertEquals(3_433_024L, overlong.outro?.startMs)
        // 倒置片尾丢弃，片头保留
        val inverted = IntroSkipApi.parseIntroDb(
            """{"intro":{"start_ms":0,"end_ms":90000},"outro":{"start_ms":2580000,"end_ms":2500000}}""",
        )!!
        assertEquals(90_000L, inverted.intro?.endMs)
        assertNull(inverted.outro)
        // 超长片尾（段长 31 分钟）丢弃；20 分钟长片尾放宽后保留
        val longOutro = IntroSkipApi.parseIntroDb(
            """{"intro":{"start_ms":0,"end_ms":90000},"outro":{"start_ms":1000000,"end_ms":2860000}}""",
        )!!
        assertNull(longOutro.outro)
        val creditsOutro = IntroSkipApi.parseIntroDb(
            """{"intro":{"start_ms":0,"end_ms":90000},"outro":{"start_ms":1000000,"end_ms":2200000}}""",
        )!!
        assertEquals(2_200_000L, creditsOutro.outro?.endMs)
        // 数组首段异常时取下一段合理数据，不被首段占位
        val second = IntroSkipApi.parseTheIntroDb(
            """{"intro":[{"start_ms":0,"end_ms":1200000},{"start_ms":null,"end_ms":90000}],"credits":[]}""",
        )!!
        assertEquals(90_000L, second.intro?.endMs)
    }

    @Test
    fun parseRejectsEmptyAndBrokenPayloads() {
        assertNull(IntroSkipApi.parseTheIntroDb("""{"intro":[],"credits":[]}"""))
        assertNull(IntroSkipApi.parseTheIntroDb("not-json"))
        assertNull(IntroSkipApi.parseIntroDb("""{"intro":null,"outro":null}"""))
        assertNull(IntroSkipApi.parseIntroDb("""{"intro":{"start_ms":90000,"end_ms":1000}}"""))
    }

    @Test
    fun parseIntroHaterPicksVerifiedAndFiltersVideoId() {
        // 实查样本：权游 S1E1 三条 Intro，verified 的 437-535 胜出
        val json = """[{"start":7,"end":16,"label":"Intro","votes":2,"videoId":"tt0944947:1:1"},{"start":437,"end":535,"label":"Intro","votes":0,"verified":true,"videoId":"tt0944947:1:1"},{"start":745,"end":1033,"label":"Intro","votes":0,"videoId":"tt0944947:1:1"}]"""
        val segments = IntroSkipApi.parseIntroHater(json, "tt0944947:1:1")!!
        assertEquals(437_000L, segments.intro?.startMs)
        assertEquals(535_000L, segments.intro?.endMs)
        assertEquals("introhater", segments.source)
        // 小城良方 E1 实查：intro 0-142
        val chinese = IntroSkipApi.parseIntroHater(
            """[{"start":0,"end":142,"label":"Intro","votes":1,"verified":true,"videoId":"tt38715296:1:1"}]""",
            "tt38715296:1:1",
        )!!
        assertEquals(142_000L, chinese.intro?.endMs)
        // 电影按前缀返回整季条目时，videoId 不精确匹配的全丢
        assertNull(
            IntroSkipApi.parseIntroHater(
                """[{"start":0,"end":30,"label":"Intro","votes":1,"verified":true,"videoId":"tt0468569:1:1"}]""",
                "tt0468569",
            ),
        )
        assertNull(IntroSkipApi.parseIntroHater("[]", "tt38715296:1:10"))
        // Outro/Credits 标签归片尾，Recap 不收
        val outro = IntroSkipApi.parseIntroHater(
            """[{"start":0,"end":60,"label":"Recap","votes":1,"videoId":"tt1:1:1"},{"start":2600,"end":2700,"label":"Credits","votes":1,"verified":true,"videoId":"tt1:1:1"}]""",
            "tt1:1:1",
        )!!
        assertNull(outro.intro)
        assertEquals(2_600_000L, outro.outro?.startMs)
    }

    @Test
    fun parseSkipDbReadsSegmentsEstimateAndConfidence() {
        // 实查样本：绝命毒师 S1E1
        val json = """{"imdb_id":"tt0903747","season":1,"episode":1,"segments":{"intro":{"start_ms":229500,"end_ms":246500,"adjusted":false,"offset_ms":0,"match":"agnostic","confidence":0.75},"recap":null,"outro":{"start_ms":3434000,"end_ms":3500000,"adjusted":false,"offset_ms":0,"match":"agnostic","confidence":0.75},"preview":null},"intro_length_estimate_ms":17000}"""
        val result = IntroSkipApi.parseSkipDb(json)
        assertEquals(229_500L, result.segments?.intro?.startMs)
        assertEquals(3_434_000L, result.segments?.outro?.startMs)
        assertEquals(17_000L, result.introEstimateMs)
        // 小城良方实查：全 null
        val empty = IntroSkipApi.parseSkipDb(
            """{"imdb_id":"tt38715296","season":1,"episode":1,"segments":{"intro":null,"recap":null,"outro":null,"preview":null},"intro_length_estimate_ms":null}""",
        )
        assertNull(empty.segments)
        assertNull(empty.introEstimateMs)
        // 低置信度段丢弃，估算保留
        val low = IntroSkipApi.parseSkipDb(
            """{"segments":{"intro":{"start_ms":0,"end_ms":90000,"confidence":0.3},"outro":null},"intro_length_estimate_ms":90000}""",
        )
        assertNull(low.segments)
        assertEquals(90_000L, low.introEstimateMs)
    }

    @Test
    fun mergeKeepsPriorityAndEstimatedFlags() {
        val primary = IntroSkipSegments(SkipSegment(0, 90_000), null, "theintrodb")
        val fallback = IntroSkipSegments(
            null, SkipSegment(2_600_000, 2_700_000), "introhater",
            outroEstimated = true,
        )
        val merged = IntroSkipApi.merge(primary, fallback)!!
        assertEquals(90_000L, merged.intro?.endMs)
        assertEquals(2_600_000L, merged.outro?.startMs)
        assertFalse(merged.introEstimated)
        assertTrue(merged.outroEstimated)
        assertEquals("theintrodb+introhater", merged.source)
    }

    @Test
    fun seasonProfileInheritsIntroAndOutroTail() {
        val fromEpisode1 = IntroSkipSegments(
            SkipSegment(0, 142_000), SkipSegment(2_600_000, 2_700_000), "introdb",
        )
        var profile = IntroSkipApi.updateSeasonProfile(
            IntroSkipApi.SeasonProfile(), fromEpisode1, episode = 1,
        )
        assertEquals(listOf(1), profile.probed)
        // 本集无数据：整季套用并标估算
        val inherited = IntroSkipApi.applySeasonProfile(null, profile)!!
        assertEquals(142_000L, inherited.intro?.endMs)
        assertEquals(100_000L, inherited.outroTailMs)
        assertTrue(inherited.introEstimated)
        assertTrue(inherited.outroEstimated)
        // 本集有真实片头时不覆盖，只补片尾
        val own = IntroSkipSegments(SkipSegment(0, 100_000), null, "theintrodb")
        val filled = IntroSkipApi.applySeasonProfile(own, profile)!!
        assertEquals(100_000L, filled.intro?.endMs)
        assertFalse(filled.introEstimated)
        assertEquals(100_000L, filled.outroTailMs)
        // 估算段不回写档案，防误差滚雪球
        profile = IntroSkipApi.updateSeasonProfile(profile, inherited, episode = 10)
        assertEquals(142_000L, profile.intro?.endMs)
        assertEquals(listOf(1, 10), profile.probed)
    }

    @Test
    fun ttlSingleSegmentOrEstimatedIsOneDay() {
        val day = 24L * 60 * 60 * 1000
        assertEquals(
            7 * day,
            IntroSkipApi.ttlFor(
                IntroSkipSegments(SkipSegment(0, 90_000), SkipSegment(2_600_000, null), "x"),
            ),
        )
        assertEquals(
            day,
            IntroSkipApi.ttlFor(IntroSkipSegments(SkipSegment(0, 90_000), null, "x")),
        )
        assertEquals(
            day,
            IntroSkipApi.ttlFor(
                IntroSkipSegments(
                    SkipSegment(0, 90_000), SkipSegment(2_600_000, null), "x",
                    introEstimated = true,
                ),
            ),
        )
    }
}
