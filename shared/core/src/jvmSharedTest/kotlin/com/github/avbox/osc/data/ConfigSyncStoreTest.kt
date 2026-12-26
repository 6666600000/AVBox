package com.github.avbox.osc.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ConfigSyncStoreTest {

    @Test
    fun encodeDecode_roundTrips() {
        val meta = ConfigSyncMeta(siteCount = 42, syncAtMs = 1_700_000_000_000L)
        assertEquals(meta, ConfigSyncStore.decodeMeta(ConfigSyncStore.encodeMeta(meta)))
    }

    @Test
    fun decode_rejectsMissingAndCorrupt() {
        assertNull(ConfigSyncStore.decodeMeta(null))
        assertNull(ConfigSyncStore.decodeMeta(""))
        assertNull(ConfigSyncStore.decodeMeta("42"))
        assertNull(ConfigSyncStore.decodeMeta("42|0"))
        assertNull(ConfigSyncStore.decodeMeta("-1|1700000000000"))
        assertNull(ConfigSyncStore.decodeMeta("x|y"))
        assertNull(ConfigSyncStore.decodeMeta("1|2|3"))
    }

    @Test
    fun decode_zeroSitesIsValid() {
        // 配置解析成功但无站点：仍是真同步记录，不回落 URL。
        assertEquals(
            ConfigSyncMeta(0, 1_700_000_000_000L),
            ConfigSyncStore.decodeMeta("0|1700000000000"),
        )
    }
}
