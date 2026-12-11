package com.github.avbox.osc.player

import com.github.avbox.osc.bean.SkipSegment

object IntroSkipRules {

    private const val INTRO_MAX_END_MS = 900_000L
    private const val INTRO_MAX_LENGTH_MS = 360_000L
    private const val OUTRO_MAX_LENGTH_MS = 900_000L
    private const val START_TOLERANCE_MS = 500L
    private const val END_TOLERANCE_MS = 1_000L
    private const val DURATION_TOLERANCE_MS = 30_000L
    private const val POST_CREDITS_MIN_MS = 10_000L

    fun introSeekTarget(positionMs: Long, durationMs: Long, segment: SkipSegment?): Long? {
        if (segment == null || positionMs < 0 || durationMs <= 0) return null
        val end = segment.endMs ?: return null
        val start = segment.startMs ?: 0L
        if (start < 0 || end <= start) return null
        if (end > INTRO_MAX_END_MS || end - start > INTRO_MAX_LENGTH_MS) return null
        if (end > durationMs) return null
        if (positionMs < start - START_TOLERANCE_MS) return null
        if (positionMs >= end - END_TOLERANCE_MS) return null
        return end
    }

    fun outroSeekTarget(positionMs: Long, durationMs: Long, segment: SkipSegment?): Long? {
        val start = outroStart(positionMs, durationMs, segment) ?: return null
        val end = segment?.endMs ?: return null
        if (end <= start) return null
        if (end >= durationMs - POST_CREDITS_MIN_MS) return null
        if (positionMs >= end - END_TOLERANCE_MS) return null
        return end
    }

    fun outroShouldAdvance(positionMs: Long, durationMs: Long, segment: SkipSegment?): Boolean {
        val start = outroStart(positionMs, durationMs, segment) ?: return false
        val end = segment?.endMs
        if (end != null && end < durationMs - POST_CREDITS_MIN_MS) return false
        return positionMs >= start
    }

    private fun outroStart(positionMs: Long, durationMs: Long, segment: SkipSegment?): Long? {
        if (segment == null || positionMs < 0 || durationMs <= 0) return null
        val start = segment.startMs ?: return null
        if (start <= 0 || start >= durationMs) return null
        if (start < durationMs / 2) return null
        if (durationMs - start > OUTRO_MAX_LENGTH_MS) return null
        val end = segment.endMs
        if (end != null && (end <= start || end > durationMs + DURATION_TOLERANCE_MS)) return null
        if (positionMs < start - START_TOLERANCE_MS) return null
        return start
    }
}
