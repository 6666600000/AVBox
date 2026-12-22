package com.github.avbox.osc.util

import org.junit.Assert.assertEquals
import org.junit.Test

class KVKeysSettingsValueTest {

    @Test
    fun literalFoldedKeysKeepStoredNames() {
        assertEquals("home_layout", KVKeys.HOME_LAYOUT)
        assertEquals("history_merge", KVKeys.HISTORY_MERGE)
        assertEquals("search_exact_match", KVKeys.SEARCH_EXACT_MATCH)
        assertEquals("search_result_layout", KVKeys.SEARCH_RESULT_LAYOUT)
        assertEquals("search_sources_empty", KVKeys.SEARCH_SOURCES_EMPTY)
    }
}
