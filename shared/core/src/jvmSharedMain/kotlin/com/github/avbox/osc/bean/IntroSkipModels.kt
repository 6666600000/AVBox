package com.github.avbox.osc.bean

data class SkipSegment(
    val startMs: Long?,
    val endMs: Long?,
)

data class IntroSkipSegments(
    val intro: SkipSegment?,
    val outro: SkipSegment?,
    val source: String,
) {
    val isEmpty: Boolean get() = intro == null && outro == null
}
