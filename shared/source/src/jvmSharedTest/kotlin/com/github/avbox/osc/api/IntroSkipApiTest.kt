package com.github.avbox.osc.api

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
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
    fun parseRejectsEmptyAndBrokenPayloads() {
        assertNull(IntroSkipApi.parseTheIntroDb("""{"intro":[],"credits":[]}"""))
        assertNull(IntroSkipApi.parseTheIntroDb("not-json"))
        assertNull(IntroSkipApi.parseIntroDb("""{"intro":null,"outro":null}"""))
        assertNull(IntroSkipApi.parseIntroDb("""{"intro":{"start_ms":90000,"end_ms":1000}}"""))
    }
}
