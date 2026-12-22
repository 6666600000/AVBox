package com.github.avbox.osc.bean

data class SkipSegment(
    val startMs: Long?,
    val endMs: Long?,
)

data class IntroSkipSegments(
    val intro: SkipSegment?,
    val outro: SkipSegment?,
    val source: String,
    val outroTailMs: Long? = null,
    val introEstimated: Boolean = false,
    val outroEstimated: Boolean = false,
) {
    val isEmpty: Boolean get() = intro == null && outro == null && outroTailMs == null
}

enum class SkipSegmentKind { INTRO, OUTRO }

data class SkipSegmentUi(
    val kind: SkipSegmentKind,
    val startMs: Long,
    val endMs: Long,
    val done: Boolean,
    val estimated: Boolean = false,
)

data class IntroSkipSnapshot(
    val segments: List<SkipSegmentUi> = emptyList(),
    val activeKind: SkipSegmentKind? = null,
    val nextKind: SkipSegmentKind? = null,
    val enabled: Boolean = true,
    val notify: Boolean = true,
    val contentKey: String = "",
)
