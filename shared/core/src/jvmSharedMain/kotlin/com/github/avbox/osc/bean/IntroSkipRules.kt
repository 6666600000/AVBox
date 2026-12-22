package com.github.avbox.osc.bean

/**
 * 片头/片尾跳过合理性护栏。社区数据（TheIntroDB/IntroDB）与邻集借用都可能给出
 * 超长、倒置、超界的段，直接发布/执行会误跳正片甚至整集被吞（自查 Top10 #7）。
 * publish 与 skipManually 必须先过这里的校验，异常段丢弃、不跳。
 * 放 bean 包（与 SkipSegment 同包）：api 解析期与 player 发布期都要用，
 * 放 player 会与既有 player→api 形成 api↔player 新环（pkg_cycles 门禁）。
 */
object IntroSkipRules {

    private const val INTRO_MAX_END_MS = 900_000L
    private const val INTRO_MAX_LENGTH_MS = 360_000L
    private const val OUTRO_MAX_LENGTH_MS = 1_800_000L
    private const val OUTRO_MAX_DISTANCE_MS = 1_800_000L
    private const val OUTRO_TAIL_MIN_MS = 10_000L
    private const val OUTRO_TAIL_MAX_MS = 600_000L
    private const val START_TOLERANCE_MS = 500L
    private const val END_TOLERANCE_MS = 1_000L
    private const val POST_CREDITS_MIN_MS = 10_000L

    /**
     * 与播放位置无关的片头合理性校验，通过返回原段、异常返回 null。
     * [durationMs] <= 0 表示时长未知（解析期/时长未到），只查绝对上限；
     * 时长已知时片头结束点不得越过片尾（超界丢弃）。
     */
    fun plausibleIntro(segment: SkipSegment?, durationMs: Long = 0L): SkipSegment? {
        if (segment == null) return null
        val end = segment.endMs ?: return null
        val start = segment.startMs ?: 0L
        if (start < 0 || end <= start) return null
        if (end > INTRO_MAX_END_MS || end - start > INTRO_MAX_LENGTH_MS) return null
        if (durationMs > 0 && end > durationMs) return null
        return segment
    }

    /**
     * 与播放位置无关的片尾合理性校验，通过返回原段、异常返回 null。
     * [durationMs] <= 0 表示时长未知，只查绝对上限（起点为正、非倒置、长度不超限）；
     * 时长已知时还要求起点在后半段、距片尾不超 30 分钟；结束点越界钳到集末。
     */
    fun plausibleOutro(segment: SkipSegment?, durationMs: Long = 0L): SkipSegment? {
        if (segment == null) return null
        val start = segment.startMs ?: return null
        if (start <= 0) return null
        var end = segment.endMs
        if (durationMs > 0) {
            if (start >= durationMs) return null
            if (start < durationMs / 2) return null
            if (durationMs - start > OUTRO_MAX_DISTANCE_MS) return null
            // 源版本比社区数据短（或去广告删短）时段尾超界：钳到集末保留，
            // 不整段丢弃（片尾两修之一）；钳后按切集处理。
            if (end != null && end > durationMs) end = durationMs
        }
        if (end != null && (end <= start || end - start > OUTRO_MAX_LENGTH_MS)) return null
        return if (end == segment.endMs) segment else segment.copy(endMs = end)
    }

    /**
     * 邻集借用的片尾尾长换算成本集片尾起点，异常返回 null（不发布、不跳）。
     * 相对上限：尾长 ≤ 本集时长 25% 且起点 ≥ 本集时长 60%——短集借到长集的
     * 600s 尾长时起点会落到第 2 分钟，自动切集整集被吞，必须丢弃。
     */
    fun outroTailStartMs(durationMs: Long, outroTailMs: Long?): Long? {
        val tail = outroTailMs ?: return null
        if (durationMs <= 0) return null
        if (tail < OUTRO_TAIL_MIN_MS || tail > OUTRO_TAIL_MAX_MS) return null
        if (tail * 4 > durationMs) return null
        val start = durationMs - tail
        if (start * 5 < durationMs * 3) return null
        return start
    }

    fun introSeekTarget(positionMs: Long, durationMs: Long, segment: SkipSegment?): Long? {
        if (positionMs < 0 || durationMs <= 0) return null
        val plausible = plausibleIntro(segment, durationMs) ?: return null
        val end = plausible.endMs ?: return null
        val start = plausible.startMs ?: 0L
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
        if (positionMs < 0 || durationMs <= 0) return null
        val plausible = plausibleOutro(segment, durationMs) ?: return null
        val start = plausible.startMs ?: return null
        if (positionMs < start - START_TOLERANCE_MS) return null
        return start
    }
}
