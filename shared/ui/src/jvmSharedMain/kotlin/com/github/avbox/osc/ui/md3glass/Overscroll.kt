package com.github.avbox.osc.ui.md3glass

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.Velocity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.abs

/**
 * 越界回弹：内容到边继续拖时整体平移（阻尼），松手弹簧
 * 回位。postScroll 累加但不消费（下拉刷新祖先仍能收到
 * available）；存在 PullToRefresh 祖先时下拉方向不回弹
 * （下拉刷新承担），仅底端回弹，两者共存不打架。
 */
private class OverscrollState(
    private val vertical: Boolean,
    private val onOffsetChanged: ((Float) -> Unit)?,
) {
    val offset = Animatable(0f)
    private var settleJob: Job? = null
    var pullToRefreshActive: Boolean = false

    fun connection(scope: CoroutineScope): NestedScrollConnection =
        object : NestedScrollConnection {
            override fun onPreScroll(
                available: Offset,
                source: NestedScrollSource,
            ): Offset {
                // 已回弹时反向拖先收回偏移。
                val delta = if (vertical) available.y else available.x
                if (offset.value != 0f && delta != 0f &&
                    (offset.value > 0f) != (delta > 0f)
                ) {
                    val consumed = if (offset.value > 0f) {
                        maxOf(delta, -offset.value)
                    } else {
                        minOf(delta, -offset.value)
                    }
                    scope.launch {
                        offset.snapTo(offset.value + consumed)
                        onOffsetChanged?.invoke(offset.value)
                    }
                    return if (vertical) Offset(0f, consumed) else Offset(consumed, 0f)
                }
                return Offset.Zero
            }

            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource,
            ): Offset {
                val delta = if (vertical) available.y else available.x
                if (delta == 0f || source != NestedScrollSource.UserInput) {
                    return Offset.Zero
                }
                // 下拉刷新祖先承担下拉方向，overscroll 只做底端。
                if (vertical && pullToRefreshActive && delta > 0f) {
                    return Offset.Zero
                }
                settleJob?.cancel()
                val resistance = 0.45f
                scope.launch {
                    offset.snapTo(offset.value + delta * resistance)
                    onOffsetChanged?.invoke(offset.value)
                }
                // 不消费：祖先（下拉刷新/顶栏）仍收到 available。
                return Offset.Zero
            }

            override suspend fun onPreFling(available: Velocity): Velocity {
                settle(scope)
                return Velocity.Zero
            }

            override suspend fun onPostFling(
                consumed: Velocity,
                available: Velocity,
            ): Velocity {
                settle(scope)
                return Velocity.Zero
            }
        }

    private fun settle(scope: CoroutineScope) {
        if (offset.value == 0f) return
        settleJob?.cancel()
        settleJob = scope.launch {
            offset.animateTo(
                targetValue = 0f,
                animationSpec = spring(dampingRatio = 0.8f, stiffness = 350f),
            ) {
                onOffsetChanged?.invoke(value)
            }
            onOffsetChanged?.invoke(0f)
        }
    }
}

@Composable
private fun Modifier.overScrollImpl(
    vertical: Boolean,
    onOffsetChanged: ((Float) -> Unit)?,
    isEnabled: Boolean,
): Modifier {
    if (!isEnabled) return this
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    val pullActive = LocalPullToRefreshActive.current
    val state = remember(vertical) { OverscrollState(vertical, onOffsetChanged) }
    state.pullToRefreshActive = pullActive
    val connection = remember(state, scope) { state.connection(scope) }
    return this
        .clipToBounds()
        .nestedScroll(connection)
        .graphicsLayer {
            if (vertical) {
                translationY = state.offset.value
            } else {
                translationX = state.offset.value
            }
        }
}

/** 纵向越界回弹（对位 rc06 overScrollVertical）。 */
@Composable
fun Modifier.overScrollVertical(
    onOffsetChanged: ((Float) -> Unit)? = null,
    isEnabled: Boolean = true,
): Modifier = overScrollImpl(
    vertical = true,
    onOffsetChanged = onOffsetChanged,
    isEnabled = isEnabled,
)

/** 横向越界回弹（对位 rc06 overScrollHorizontal）。 */
@Composable
fun Modifier.overScrollHorizontal(
    onOffsetChanged: ((Float) -> Unit)? = null,
    isEnabled: Boolean = true,
): Modifier = overScrollImpl(
    vertical = false,
    onOffsetChanged = onOffsetChanged,
    isEnabled = isEnabled,
)

/** 双向越界回弹（对位 rc06 overScrollOutOfBound）。 */
@Composable
fun Modifier.overScrollOutOfBound(
    onOffsetChanged: ((Offset) -> Unit)? = null,
    isEnabled: Boolean = true,
): Modifier {
    if (!isEnabled) return this
    var currentOffset = Offset.Zero
    return this
        .overScrollVertical(
            onOffsetChanged = { y ->
                currentOffset = Offset(currentOffset.x, y)
                onOffsetChanged?.invoke(currentOffset)
            },
            isEnabled = true,
        )
        .overScrollHorizontal(
            onOffsetChanged = { x ->
                currentOffset = Offset(x, currentOffset.y)
                onOffsetChanged?.invoke(currentOffset)
            },
            isEnabled = true,
        )
}

/**
 * 滚动到边触觉（对位 rc06 scrollEndHaptic）：fling 撞到
 * 顶/底边界时触发一次触觉反馈；拖拽中不触发，阈值对齐
 * rc06（postFling available>1 且 consumed 未过滤）。
 */
@Composable
fun Modifier.scrollEndHaptic(
    hapticFeedbackType: HapticFeedbackType = HapticFeedbackType.TextHandleMove,
): Modifier {
    val hapticFeedback = LocalHapticFeedback.current
    val connection = remember(hapticFeedback, hapticFeedbackType) {
        object : NestedScrollConnection {
            private var lastPreScrollDelta = 0f

            override fun onPreScroll(
                available: Offset,
                source: NestedScrollSource,
            ): Offset {
                lastPreScrollDelta = available.y
                return Offset.Zero
            }

            override suspend fun onPostFling(
                consumed: Velocity,
                available: Velocity,
            ): Velocity {
                val hitBoundary = abs(available.y) > 1f &&
                    abs(consumed.y) < abs(available.y)
                if (hitBoundary && lastPreScrollDelta != 0f) {
                    hapticFeedback.performHapticFeedback(hapticFeedbackType)
                }
                lastPreScrollDelta = 0f
                return Velocity.Zero
            }
        }
    }
    return this.nestedScroll(connection)
}
