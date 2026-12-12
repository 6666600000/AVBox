package com.github.avbox.osc.util

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TitleMatcherTest {

    @Test
    fun exactAndPunctuationVariantsMatch() {
        assertTrue(TitleMatcher.matches("此刻的生活", "此刻的生活"))
        assertTrue(TitleMatcher.matches("此刻的生活", " 此刻 的生活 "))
        assertTrue(TitleMatcher.matches("Spider-Man", "Spider Man"))
        assertTrue(TitleMatcher.matches("云初令", "云初令！"))
    }

    @Test
    fun bracketAndTagSuffixesMatch() {
        assertTrue(TitleMatcher.matches("云初令", "云初令【4K】"))
        assertTrue(TitleMatcher.matches("云初令", "[蓝光]云初令"))
        assertTrue(TitleMatcher.matches("云初令", "云初令 2026"))
        assertTrue(TitleMatcher.matches("云初令", "云初令蓝光4K"))
        assertTrue(TitleMatcher.matches("云初令", "云初令 国语中字"))
    }

    @Test
    fun sequelsAndDifferentTitlesDoNotMatch() {
        assertFalse(TitleMatcher.matches("云初令", "云初令2"))
        assertFalse(TitleMatcher.matches("云初令", "云初令第二季"))
        assertFalse(TitleMatcher.matches("云初令", "云初令外传"))
        assertFalse(TitleMatcher.matches("此刻的生活", "此刻的幸福"))
        assertFalse(TitleMatcher.matches("", "云初令"))
        assertFalse(TitleMatcher.matches("云初令", null))
    }
}
