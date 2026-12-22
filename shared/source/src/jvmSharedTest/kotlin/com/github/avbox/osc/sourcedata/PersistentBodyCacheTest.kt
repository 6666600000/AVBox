package com.github.avbox.osc.sourcedata

import java.io.File
import java.nio.file.Files
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PersistentBodyCacheTest {

    private var now = 1_000_000L

    private fun cache(
        dir: File,
        maxTotal: Long = PersistentBodyCache.MAX_TOTAL_BYTES,
        maxEntry: Long = PersistentBodyCache.MAX_ENTRY_BYTES,
    ) = PersistentBodyCache({ dir }, maxTotal, maxEntry) { now }

    @Test
    fun roundTripAndExpiry() {
        val dir = Files.createTempDirectory("snap").toFile()
        val cache = cache(dir)
        cache.put("k1", "{\"list\":[]}", ttlMs = 1000)
        assertEquals("{\"list\":[]}", cache.get("k1")?.body)
        now += 1001
        assertNull("过期快照不得返回", cache.get("k1"))
        assertTrue(dir.listFiles().orEmpty().isEmpty())
    }

    @Test
    fun oversizeEntryNotStored() {
        val dir = Files.createTempDirectory("snap").toFile()
        val cache = cache(dir, maxEntry = 4)
        cache.put("k", "12345", ttlMs = 1000)
        assertNull(cache.get("k"))
    }

    @Test
    fun lruTrimKeepsNewestWithinBudget() {
        val dir = Files.createTempDirectory("snap").toFile()
        val cache = cache(dir, maxTotal = 200)
        cache.put("a", "x".repeat(80), ttlMs = 60_000)
        now += 10
        cache.put("b", "y".repeat(80), ttlMs = 60_000)
        now += 10
        cache.put("c", "z".repeat(80), ttlMs = 60_000)
        assertNull("最旧条目应被 LRU 清理", cache.get("a"))
        assertEquals("z".repeat(80), cache.get("c")?.body)
    }

    @Test
    fun invalidateAndClear() {
        val dir = Files.createTempDirectory("snap").toFile()
        val cache = cache(dir)
        cache.put("a", "1", ttlMs = 60_000)
        cache.put("b", "2", ttlMs = 60_000)
        cache.invalidate("a")
        assertNull(cache.get("a"))
        cache.clear()
        assertNull(cache.get("b"))
    }

    @Test
    fun corruptFileIsDropped() {
        val dir = Files.createTempDirectory("snap").toFile()
        val cache = cache(dir)
        cache.put("a", "body", ttlMs = 60_000)
        dir.listFiles().orEmpty().forEach { it.writeText("garbage") }
        assertNull(cache.get("a"))
    }

    @Test
    fun ttlTieringByNote() {
        assertEquals(SnapshotTtl.DETAIL_SERIAL_MS, SnapshotTtl.detailMs("更新至第20集"))
        assertEquals(SnapshotTtl.DETAIL_FINISHED_MS, SnapshotTtl.detailMs("全24集"))
        assertEquals(SnapshotTtl.DETAIL_FINISHED_MS, SnapshotTtl.detailMs("已完结"))
        assertEquals(SnapshotTtl.DETAIL_SERIAL_MS, SnapshotTtl.detailMs(null))
        assertEquals(
            SnapshotTtl.SEARCH_FINISHED_MS,
            SnapshotTtl.searchMs(listOf("全24集", "已完结")),
        )
        assertEquals(
            SnapshotTtl.SEARCH_SERIAL_MS,
            SnapshotTtl.searchMs(listOf("全24集", "更新至第3集")),
        )
    }
}
