package com.github.avbox.osc.ui.md3host

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.DecayAnimationSpec
import androidx.compose.animation.core.animate
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.unit.Velocity
import kotlin.math.abs

/** 滚动行为接口（对位 rc06 ScrollBehavior）。 */
@Stable
interface ScrollBehavior {
    val state: TopAppBarState
    val isPinned: Boolean
    val snapAnimationSpec: AnimationSpec<Float>?
    val flingAnimationSpec: DecayAnimationSpec<Float>?
    val nestedScrollConnection: NestedScrollConnection
}

/**
 * 顶栏滚动状态（对位 rc06 TopAppBarState）：
 * [heightOffset] 钳制于 [heightOffsetLimit, 0]，
 * [contentOffset] 累计内容滚动量。
 */
@Stable
class TopAppBarState(
    initialHeightOffsetLimit: Float,
    initialHeightOffset: Float,
    initialContentOffset: Float,
) {
    private val heightOffsetLimitState =
        mutableFloatStateOf(initialHeightOffsetLimit)
    private val heightOffsetState = mutableFloatStateOf(initialHeightOffset)

    var heightOffsetLimit: Float
        get() = heightOffsetLimitState.floatValue
        set(value) {
            heightOffsetLimitState.floatValue = value
            if (heightOffset < value) heightOffset = value
        }

    var heightOffset: Float
        get() = heightOffsetState.floatValue
        set(value) {
            heightOffsetState.floatValue = value.coerceIn(heightOffsetLimit, 0f)
        }

    var contentOffset by mutableFloatStateOf(initialContentOffset)

    val collapsedFraction: Float
        get() = if (heightOffsetLimit != 0f) {
            (heightOffset / heightOffsetLimit).coerceIn(0f, 1f)
        } else {
            0f
        }

    val visualContentOffset: Float
        get() = contentOffset

    companion object {
        val Saver: Saver<TopAppBarState, List<Float>> = Saver(
            save = {
                listOf(it.heightOffsetLimit, it.heightOffset, it.contentOffset)
            },
            restore = {
                // 内容在顶（contentOffset>=0）时顶栏必展开：
                // 恢复出「内容回顶+栏全折叠」脱节态时归一
                // heightOffset=0，冷启动/回顶大标题必显；
                // 内容确已滚动的恢复态原样保留折叠进度。
                TopAppBarState(
                    initialHeightOffsetLimit = it[0],
                    initialHeightOffset = if (it[2] >= 0f) 0f else it[1],
                    initialContentOffset = it[2],
                )
            },
        )
    }
}

@Composable
fun rememberTopAppBarState(
    initialHeightOffsetLimit: Float = -Float.MAX_VALUE,
    initialHeightOffset: Float = 0f,
    initialContentOffset: Float = 0f,
): TopAppBarState = rememberSaveable(saver = TopAppBarState.Saver) {
    TopAppBarState(
        initialHeightOffsetLimit = initialHeightOffsetLimit,
        initialHeightOffset = initialHeightOffset,
        initialContentOffset = initialContentOffset,
    )
}

/**
 * ExitUntilCollapsed 滚动行为（对位 rc06 Md3ScrollBehavior）：
 * 上滑先折叠顶栏再滚内容，下滑内容到顶后展开顶栏；
 * fling 时按速度/位置 snap 到展开或折叠端。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Md3ScrollBehavior(
    state: TopAppBarState = rememberTopAppBarState(),
    canScroll: () -> Boolean = { true },
    // snap/fling 档位直接取官方 token（1.5.0
    // TopAppBarDefaults.snapAnimationSpec/
    // flingAnimationSpec 公开 getter），不再手抄
    // defaultEffects 猜官方档（错档修）。
    snapAnimationSpec: AnimationSpec<Float>? =
        TopAppBarDefaults.snapAnimationSpec,
    flingAnimationSpec: DecayAnimationSpec<Float>? =
        TopAppBarDefaults.flingAnimationSpec,
): ScrollBehavior = remember(state, canScroll) {
    ExitUntilCollapsedScrollBehavior(
        state = state,
        canScroll = canScroll,
        snapAnimationSpec = snapAnimationSpec,
        flingAnimationSpec = flingAnimationSpec,
    )
}

private class ExitUntilCollapsedScrollBehavior(
    override val state: TopAppBarState,
    private val canScroll: () -> Boolean,
    override val snapAnimationSpec: AnimationSpec<Float>?,
    override val flingAnimationSpec: DecayAnimationSpec<Float>?,
) : ScrollBehavior {

    override val isPinned: Boolean = false

    override val nestedScrollConnection: NestedScrollConnection =
        object : NestedScrollConnection {
            override fun onPreScroll(
                available: Offset,
                source: NestedScrollSource,
            ): Offset {
                if (!canScroll()) return Offset.Zero
                // 大标题未测高（limit 未回填）时不消费：
                // 否则 limit=-MAX 会把上滑全吞、内容永不滚。
                val limit = state.heightOffsetLimit
                if (limit == 0f || limit == -Float.MAX_VALUE) {
                    return Offset.Zero
                }
                // 上滑（delta<0）先折叠顶栏。
                if (available.y < 0f) {
                    val previous = state.heightOffset
                    state.heightOffset += available.y
                    val consumed = state.heightOffset - previous
                    state.contentOffset += available.y - consumed
                    return Offset(0f, consumed)
                }
                return Offset.Zero
            }

            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource,
            ): Offset {
                if (!canScroll()) return Offset.Zero
                state.contentOffset += consumed.y
                // 下滑且内容已到顶（available>0）展开顶栏。
                if (available.y > 0f) {
                    val previous = state.heightOffset
                    state.heightOffset += available.y
                    val consumedByBar = state.heightOffset - previous
                    return Offset(0f, consumedByBar)
                }
                return Offset.Zero
            }

            override suspend fun onPreFling(available: Velocity): Velocity {
                if (!canScroll()) return Velocity.Zero
                val limit = state.heightOffsetLimit
                if (limit == 0f || limit == -Float.MAX_VALUE) {
                    return Velocity.Zero
                }
                val current = state.heightOffset
                if (current <= limit || current >= 0f) return Velocity.Zero
                // 半折叠状态：按速度方向 snap。
                val target = when {
                    available.y > 0f -> 0f
                    available.y < 0f -> limit
                    abs(current) < abs(limit) / 2f -> 0f
                    else -> limit
                }
                val spec = snapAnimationSpec ?: return Velocity.Zero
                var lastValue = current
                animate(
                    initialValue = current,
                    targetValue = target,
                    initialVelocity = available.y,
                    animationSpec = spec,
                ) { value, _ ->
                    state.heightOffset = value
                    lastValue = value
                }
                state.heightOffset = target
                return available
            }
        }
}
