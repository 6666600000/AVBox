package com.github.avbox.osc.ui.page

import com.github.avbox.osc.bean.VodInfo
import com.github.avbox.osc.data.PlaybackProgress
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeContinueWatchingTest {

    private fun record(id: String) = VodInfo(id = id, name = "片$id", sourceKey = "site")

    @Test
    fun finishedRecordsAreExcludedAndOrderKept() {
        val records = listOf(record("1"), record("2"), record("3"))
        val details = mapOf(
            PlaybackProgress.key("site", "1") to PlaybackProgress.ProgressDetail(40, 3_600_000),
            PlaybackProgress.key("site", "2") to PlaybackProgress.ProgressDetail(100, 3_600_000),
        )
        val items = HomeViewModel.deriveContinueWatching(records, details)
        assertEquals(listOf("1", "3"), items.map { it.info.id })
        // 无进度明细的记录保留（集数语义仍可续播）。
        assertEquals(null, items[1].percent)
    }

    @Test
    fun limitTruncatesAfterFiltering() {
        val records = (1..15).map { record(it.toString()) }
        val items = HomeViewModel.deriveContinueWatching(records, emptyMap())
        assertEquals(HomeViewModel.CONTINUE_WATCHING_LIMIT, items.size)
        assertEquals("1", items.first().info.id)
    }

    @Test
    fun positionAndRemainingDerivedFromPercentAndDuration() {
        val item = HomeViewModel.ContinueItem(record("1"), percent = 25, durationMs = 3_600_000)
        assertEquals(900_000, item.positionMs)
        assertEquals(2_700_000, item.remainingMs)
        val noDetail = HomeViewModel.ContinueItem(record("2"), percent = null, durationMs = 0)
        assertEquals(0, noDetail.positionMs)
        assertEquals(0, noDetail.remainingMs)
    }

    @Test
    fun formatContinueTimeMmSsAndHours() {
        assertEquals("31:24", formatContinueTime(31 * 60_000 + 24_000))
        assertEquals("1:12:08", formatContinueTime(3_600_000 + 12 * 60_000 + 8_000))
        assertEquals("00:05", formatContinueTime(5_000))
        assertTrue(formatContinueTime(-1) == "00:00")
    }
}
