package com.github.avbox.osc.ui.md3host

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

/** 刷新状态（对位 rc06 RefreshState）。 */
sealed interface RefreshState {
    data object Idle : RefreshState
    data object Pulling : RefreshState
    data object ThresholdReached : RefreshState
    data object Refreshing : RefreshState
    data object RefreshComplete : RefreshState
}

/**
 * 下拉刷新状态：[dragOffset] 为原始下拉量（px，阻尼后），
 * [visualProgress] 为头高视觉进度（宿主钳制公式读数），
 * [fullDragProgress]/[pullProgress] 为阈值进度。
 * 常量对位 rc06：MAX_DRAWRATIO=1/6、THRESHOLD_RADIO=1/4，
 * 阈值偏移=窗高/24（refreshThreshold=0.25 时）。
 */
@Stable
class PullToRefreshState {
    var refreshThreshold by mutableFloatStateOf(0.25f)
        internal set

    var dragOffset by mutableFloatStateOf(0f)

    var refreshState by mutableStateOf<RefreshState>(RefreshState.Idle)
        internal set

    internal var windowHeightPx by mutableFloatStateOf(0f)

    val thresholdOffset: Float
        get() = windowHeightPx * refreshThreshold * THRESHOLD_RADIO

    val maxDragOffset: Float
        get() = windowHeightPx * MAX_DRAWRATIO

    val pullProgress: Float
        get() = if (thresholdOffset > 0f) {
            (dragOffset / thresholdOffset).coerceIn(0f, 1f)
        } else {
            0f
        }

    val fullDragProgress: Float
        get() = pullProgress

    val visualProgress: Float
        get() = pullProgress

    companion object {
        const val MAX_DRAWRATIO: Float = 1f / 6f
        const val THRESHOLD_RADIO: Float = 1f / 4f
    }
}

@Composable
fun rememberPullToRefreshState(): PullToRefreshState = remember {
    PullToRefreshState()
}

/** 下拉刷新默认（数值对位 rc06 PullToRefreshDefaults）。 */
object PullToRefreshDefaults {
    val circleSize: Dp = 48.dp
    val refreshTexts: List<String> = listOf(
        "Pull to refresh",
        "Release to refresh",
        "Refreshing",
        "Refresh complete",
    )
    val refreshTextStyle: TextStyle = TextStyle(
        fontSize = 14.sp,
        fontWeight = FontWeight.Medium,
    )
}

/**
 * 下拉刷新垫片：签名对位 rc06 `PullToRefresh`，自研
 * nestedScroll 状态机（material3 PullToRefreshBox 状态
 * 语义与 dragOffset/visualProgress/头高公式对不上）。
 * header 高度严格按宿主钳制公式：base=circleSize+36dp，
 * stretchExtra=dragOffset-窗高/24，Idle 时 0、未超阈
 * base*visualProgress、超阈 base+stretchExtra；header 以
 * [contentPadding] 顶部 offset，content 本身不加 padding。
 * [topAppBarScrollBehavior] 仅兼容参数（顶栏展开协调由
 * 宿主 scrollBehavior 链承接）。
 */
@Composable
fun PullToRefresh(
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    pullToRefreshState: PullToRefreshState = rememberPullToRefreshState(),
    contentPadding: PaddingValues = PaddingValues(0.dp),
    circleSize: Dp = PullToRefreshDefaults.circleSize,
    refreshTexts: List<String> = PullToRefreshDefaults.refreshTexts,
    refreshTextStyle: TextStyle = PullToRefreshDefaults.refreshTextStyle,
    color: Color = MaterialTheme.colorScheme.primary,
    topAppBarScrollBehavior: ScrollBehavior? = null,
    onPullProgress: ((Float) -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val state = pullToRefreshState
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val windowInfo = LocalWindowInfo.current
    val currentOnRefresh by rememberUpdatedState(onRefresh)
    val currentOnPullProgress by rememberUpdatedState(onPullProgress)
    val dragAnimatable = remember { Animatable(0f) }

    LaunchedEffect(windowInfo.containerSize.height) {
        state.windowHeightPx = windowInfo.containerSize.height.toFloat()
    }
    LaunchedEffect(state) {
        snapshotFlow { state.fullDragProgress }.collectLatest { progress ->
            currentOnPullProgress?.invoke(progress)
        }
    }

    fun animateDragTo(target: Float, onFinished: (() -> Unit)? = null) {
        scope.launch {
            dragAnimatable.snapTo(state.dragOffset)
            dragAnimatable.animateTo(
                targetValue = target,
                animationSpec = Md3Motion.default(),
            ) {
                state.dragOffset = value
            }
            state.dragOffset = target
            onFinished?.invoke()
        }
    }

    suspend fun completeRefresh() {
        state.refreshState = RefreshState.RefreshComplete
        kotlinx.coroutines.delay(600)
        animateDragTo(0f) {
            state.refreshState = RefreshState.Idle
        }
    }

    // 外部 isRefreshing 驱动：true 程序化展开，false 完成短暂停留后收起。
    LaunchedEffect(isRefreshing) {
        if (isRefreshing) {
            if (state.refreshState != RefreshState.Refreshing) {
                state.refreshState = RefreshState.Refreshing
                animateDragTo(state.thresholdOffset)
            }
        } else if (state.refreshState == RefreshState.Refreshing) {
            completeRefresh()
        }
    }

    // 看门狗：手势已进 Refreshing、但外部 isRefreshing 始终
    // 没变 true（有数据时 retryLoad 不置 loading、刷新后变空
    // 使 isRefreshing 表达式恒 false 等），上面 effect 永不
    // 重跑，指示器会常驻。宽限期后仍未 true 就自完成收起；
    // 宽限内变 true 时本 effect 重启取消，不误杀真刷新。
    LaunchedEffect(state.refreshState, isRefreshing) {
        if (state.refreshState == RefreshState.Refreshing && !isRefreshing) {
            kotlinx.coroutines.delay(900)
            if (state.refreshState == RefreshState.Refreshing && !isRefreshing) {
                completeRefresh()
            }
        }
    }

    val nestedScrollConnection = remember(state) {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                // 已下拉时上滑先回收 dragOffset 再滚内容。
                if (state.dragOffset > 0f && available.y < 0f &&
                    state.refreshState != RefreshState.Refreshing
                ) {
                    val consumed = maxOf(available.y, -state.dragOffset)
                    state.dragOffset += consumed
                    updatePullState(state)
                    return Offset(0f, consumed)
                }
                return Offset.Zero
            }

            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource,
            ): Offset {
                // 内容到顶继续下拉：阻尼累加（越拉越难），上限窗高/6。
                if (available.y > 0f && source == NestedScrollSource.UserInput &&
                    state.refreshState != RefreshState.Refreshing
                ) {
                    val maxDrag = state.maxDragOffset.coerceAtLeast(1f)
                    val resistance = (1f - state.dragOffset / maxDrag)
                        .coerceIn(0.15f, 1f)
                    state.dragOffset = (state.dragOffset + available.y * resistance)
                        .coerceIn(0f, maxDrag)
                    updatePullState(state)
                    return Offset(0f, available.y)
                }
                return Offset.Zero
            }

            override suspend fun onPreFling(available: Velocity): Velocity {
                if (state.dragOffset > 0f &&
                    state.refreshState != RefreshState.Refreshing
                ) {
                    if (state.dragOffset >= state.thresholdOffset &&
                        state.thresholdOffset > 0f
                    ) {
                        state.refreshState = RefreshState.Refreshing
                        animateDragTo(state.thresholdOffset)
                        currentOnRefresh()
                    } else {
                        state.refreshState = RefreshState.Idle
                        animateDragTo(0f)
                    }
                    return available
                }
                return Velocity.Zero
            }
        }
    }

    val headerHeight = with(density) {
        val base = circleSize + 16.dp
        val stretchExtraPx = state.dragOffset - state.windowHeightPx / 24f
        when {
            state.refreshState == RefreshState.Idle && state.dragOffset <= 0f -> 0.dp
            stretchExtraPx <= 0f -> base * state.visualProgress
            else -> base + stretchExtraPx.toDp()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .nestedScroll(nestedScrollConnection),
    ) {
        content()
        if (headerHeight > 0.dp) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(headerHeight)
                    .offset {
                        IntOffset(
                            0,
                            with(density) {
                                contentPadding.calculateTopPadding().roundToPx()
                            },
                        )
                    },
                contentAlignment = Alignment.Center,
            ) {
                // 官方 ContainedLoadingIndicator（五处
                // OfficialPullToRefresh 调用点共用本垫片，
                // 一处换全覆盖）：下拉中定态进度、刷新中
                // 不定态 shape morph，无常驻文字。容器
                // 48dp 官方档，header base 64dp 容得下。
                PullRefreshIndicator(
                    refreshing = state.refreshState == RefreshState.Refreshing,
                    progress = state.visualProgress,
                    color = color,
                    modifier = Modifier.size(48.dp),
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun PullRefreshIndicator(
    refreshing: Boolean,
    progress: Float,
    color: Color,
    modifier: Modifier = Modifier,
) {
    // 容器色对官方 PullToRefresh indicator 口径
    // surfaceContainer、指示色 primary（调用方 color）。
    // 下拉中随进度缩放/淡入，刷新中恒全显。
    val containerColor = MaterialTheme.colorScheme.surfaceContainer
    val shownProgress = if (refreshing) 1f else progress.coerceIn(0f, 1f)
    val layerModifier = modifier.graphicsLayer {
        val p = shownProgress
        scaleX = 0.6f + 0.4f * p
        scaleY = 0.6f + 0.4f * p
        alpha = p
    }
    if (refreshing) {
        ContainedLoadingIndicator(
            modifier = layerModifier,
            containerColor = containerColor,
            indicatorColor = color,
        )
    } else {
        ContainedLoadingIndicator(
            progress = { progress.coerceIn(0f, 1f) },
            modifier = layerModifier,
            containerColor = containerColor,
            indicatorColor = color,
        )
    }
}

private fun updatePullState(state: PullToRefreshState) {
    state.refreshState = when {
        state.dragOffset <= 0f -> RefreshState.Idle
        state.thresholdOffset > 0f &&
            state.dragOffset >= state.thresholdOffset ->
            RefreshState.ThresholdReached
        else -> RefreshState.Pulling
    }
}
