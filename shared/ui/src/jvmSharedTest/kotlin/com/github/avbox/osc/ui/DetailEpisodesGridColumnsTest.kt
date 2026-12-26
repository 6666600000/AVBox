package com.github.avbox.osc.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

private const val FontMetricsTolerance = 1.25f

class DetailEpisodesGridColumnsTest {

    @Test
    fun narrowPhone_dropsToThreeColumns() {
        assertEquals(3, episodeGridColumns(360f, 13f, 4f, 4))
    }

    @Test
    fun wideScreen_keepsFourColumns() {
        assertEquals(4, episodeGridColumns(800f, 13f, 4f, 4))
    }

    @Test
    fun shortChineseNames_keepFourColumns() {
        assertEquals(4, episodeGridColumns(360f, 13f, 3f, 4))
    }

    @Test
    fun numberedNames_fitFourColumns() {
        assertEquals(4, episodeGridColumns(360f, 13f, episodeNameUnits("第01集"), 4))
    }

    @Test
    fun asciiCharsCountAsFractionalUnits() {
        assertEquals(3.2f, episodeNameUnits("第01集"), 0.01f)
        assertEquals(2.6f, episodeNameUnits("第1集"), 0.01f)
        assertEquals(6f, episodeNameUnits("第九集彩蛋上"), 0.01f)
    }

    @Test
    fun bonusNames_keepThreeColumns() {
        assertEquals(3, episodeGridColumns(360f, 13f, episodeNameUnits("第09集彩蛋"), 4))
    }

    @Test
    fun veryNarrow_dropsToTwoColumns() {
        assertEquals(2, episodeGridColumns(280f, 13f, 4f, 4))
    }

    @Test
    fun extremelyNarrow_keepsSingleColumn() {
        assertEquals(1, episodeGridColumns(200f, 13f, 4f, 4))
    }

    @Test
    fun longNames_respectUpperBound() {
        assertEquals(2, episodeGridColumns(360f, 13f, 8f, 2))
        assertEquals(1, episodeGridColumns(360f, 13f, 20f, 1))
    }

    @Test
    fun largerFontScale_reducesColumns() {
        assertEquals(3, episodeGridColumns(360f, 16f, 4f, 4))
    }

    @Test
    fun fourColumnCell_keepsSlackForFontMetrics() {
        val contentWidth = 360f - EpisodeGridSidePadding.value * 2
        val cellWidth = (contentWidth - EpisodeGridSpacing.value * 3) / 4
        val textBudget = cellWidth - ChipHorizontalPaddingPerSideDp
        val widestAllowedName = cellWidth - ChipHorizontalPaddingPerSideDp * 2
        assertEquals(60f, textBudget, 0.01f)
        assertTrue(textBudget >= widestAllowedName * FontMetricsTolerance)
    }

    @Test
    fun narrowScreen_budgetCoversWidestAllowedName() {
        val maxUnits = 3.38f
        val columns = episodeGridColumns(320f, 13f, maxUnits, 4)
        assertEquals(3, columns)
        val contentWidth = 320f - EpisodeGridSidePadding.value * 2
        val cellWidth = (contentWidth - EpisodeGridSpacing.value * (columns - 1)) / columns
        val textBudget = cellWidth - ChipHorizontalPaddingPerSideDp
        val widestAllowedName = cellWidth - ChipHorizontalPaddingPerSideDp * 2
        assertTrue(textBudget >= widestAllowedName * FontMetricsTolerance)
    }
}

class EpisodeStillsVisibleTest {

    private fun ep(still: String) =
        com.github.avbox.osc.bean.TmdbEpisode(name = "集", stillPath = still)

    @Test
    fun tmdbModeWithAnyStill_showsCards() {
        assertTrue(episodeStillsVisible(true, listOf(ep(""), ep("/a.jpg"))))
    }

    @Test
    fun noStills_fallsBackToConnectedGroup() {
        assertTrue(!episodeStillsVisible(true, listOf(ep(""), ep("  "))))
        assertTrue(!episodeStillsVisible(true, emptyList()))
        assertTrue(!episodeStillsVisible(true, null))
    }

    @Test
    fun originalMode_neverShowsCards() {
        assertTrue(!episodeStillsVisible(false, listOf(ep("/a.jpg"))))
    }
}
