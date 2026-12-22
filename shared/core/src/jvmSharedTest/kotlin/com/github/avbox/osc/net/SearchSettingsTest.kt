package com.github.avbox.osc.net

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SearchSettingsTest {

    @Test
    fun preciseMatch_ignoresBracketNotes() {
        assertTrue(SearchSettings.isPreciseMatch("庆余年(2019)", "庆余年"))
        assertTrue(SearchSettings.isPreciseMatch("庆余年【全46集】", "庆余年"))
        assertTrue(SearchSettings.isPreciseMatch("庆余年 [1080P]", "庆余年"))
        assertTrue(SearchSettings.isPreciseMatch("庆余年（第一季）", "庆余年"))
    }

    @Test
    fun preciseMatch_ignoresSpacePunctuationAndCase() {
        assertTrue(SearchSettings.isPreciseMatch(" 庆 余年 ", "庆余年"))
        assertTrue(SearchSettings.isPreciseMatch("Stranger-Things", "stranger things"))
    }

    @Test
    fun preciseMatch_containsKeywordInTitleBody() {
        // 包含匹配：续作/后缀标题不再被整批滤掉。
        assertTrue(SearchSettings.isPreciseMatch("庆余年 第二季", "庆余年"))
        assertTrue(SearchSettings.isPreciseMatch("庆余年2", "庆余年"))
        assertTrue(SearchSettings.isPreciseMatch("庆余年之少年纵横", "庆余年"))
        // 标题不含关键词仍滤掉；反向包含（标题短于关键词）不命中。
        assertFalse(SearchSettings.isPreciseMatch("雪中悍刀行", "庆余年"))
        assertFalse(SearchSettings.isPreciseMatch("庆余", "庆余年"))
    }

    @Test
    fun preciseMatch_emptyAndNullAreSafe() {
        assertFalse(SearchSettings.isPreciseMatch(null, "庆余年"))
        assertFalse(SearchSettings.isPreciseMatch("庆余年", null))
        assertFalse(SearchSettings.isPreciseMatch("", ""))
    }
}
