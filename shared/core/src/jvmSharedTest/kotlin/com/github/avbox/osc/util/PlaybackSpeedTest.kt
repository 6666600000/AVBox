package com.github.avbox.osc.util

import org.junit.Assert.assertEquals
import org.junit.Test

class PlaybackSpeedTest {

    @Test
    fun optionsMatchPlayerSpeedPanel() {
        assertEquals(
            listOf(0.75f, 1.0f, 1.25f, 1.5f, 1.75f, 2.0f, 3.0f),
            PlaybackSpeed.OPTIONS,
        )
    }

    @Test
    fun normalizeKeepsOptionAndResetsDirtyValue() {
        assertEquals(1.5f, PlaybackSpeed.normalize(1.5f), 0f)
        assertEquals(1.0f, PlaybackSpeed.normalize(1.3f), 0f)
        assertEquals(1.0f, PlaybackSpeed.normalize(0f), 0f)
        assertEquals(1, PlaybackSpeed.indexOf(9f))
    }
}
