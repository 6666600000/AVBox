package com.github.avbox.osc.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SearchSiteNameTest {

    @Test
    fun stripsSharedPrefix() {
        val prefix = commonSitePrefix(listOf("初忆 | 4KMP", "初忆 | 网盘聚合", "初忆｜咕噜4K"))
        assertEquals("初忆", prefix)
        assertEquals("4KMP", displaySiteName("初忆 | 4KMP", prefix))
        assertEquals("网盘聚合", displaySiteName("初忆 | 网盘聚合", prefix))
        assertEquals("咕噜4K", displaySiteName("初忆｜咕噜4K", prefix))
    }

    @Test
    fun keepsFullNameWhenPrefixesDiffer() {
        // 混合订阅保留全名，避免同名站点无法区分。
        val prefix = commonSitePrefix(listOf("初忆 | 4KMP", "某某 | 4KMP"))
        assertNull(prefix)
        assertEquals("初忆 | 4KMP", displaySiteName("初忆 | 4KMP", prefix))
    }

    @Test
    fun keepsNameWithoutUsablePrefix() {
        assertNull(commonSitePrefix(emptyList()))
        assertNull(commonSitePrefix(listOf("4KMP", "网盘聚合")))
        assertNull(commonSitePrefix(listOf("初忆 | ", "初忆 | 4KMP")))
        assertEquals("4KMP", displaySiteName("4KMP", "初忆"))
        assertEquals("某某 | 4KMP", displaySiteName("某某 | 4KMP", "初忆"))
    }
}
