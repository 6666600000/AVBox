package com.github.avbox.osc.ui.md3host

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.gestures.ScrollableState
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.staggeredgrid.LazyStaggeredGridState
import androidx.compose.foundation.pager.PagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.material3.MaterialTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** 滚动条实验 API 标记（对位 rc06 ExperimentalScrollBarApi）。 */
@RequiresOptIn(
    message = "This scroll bar API is experimental and may change in future releases.",
    level = RequiresOptIn.Level.WARNING,
)
@Retention(AnnotationRetention.BINARY)
annotation class ExperimentalScrollBarApi

/** 滚动条适配器（对位 rc06 ScrollBarAdapter）。 */
@ExperimentalScrollBarApi
@Stable
interface ScrollBarAdapter {
    val scrollOffset: Double
    val contentSize: Double
    val viewportSize: Double
    suspend fun scrollTo(offset: Double)
}

/** 滚动条配色（对位 rc06 ScrollBarColors）。 */
class ScrollBarColors(
    val thumbColor: Color,
    val trackColor: Color = Color.Transparent,
)

/** 滚动条默认（数值对位 rc06 ScrollBarDefaults）。 */
object ScrollBarDefaults {
    val ThumbWidth: Dp = 4.dp
    val EndPadding: Dp = 4.dp
    val ThumbMinLength: Dp = 36.dp
    val CornerRadius: Dp = Dp.Unspecified
    const val FadeDelay: Long = 1000
    const val FadeDuration: Long = 500
    val TouchTargetWidth: Dp = 32.dp
    val DragThumbWidth: Dp = 6.dp
    const val ThumbAlpha: Float = 0.38f
    const val DragThumbAlpha: Float = 0.6f

    @Composable
    @ReadOnlyComposable
    fun colors(
        thumbColor: Color = MaterialTheme.colorScheme.onSurface,
        trackColor: Color = Color.Transparent,
    ): ScrollBarColors = ScrollBarColors(
        thumbColor = thumbColor,
        trackColor = trackColor,
    )
}

@OptIn(ExperimentalScrollBarApi::class)
private class ScrollableStateAdapter(
    private val state: ScrollableState,
    private val reverseLayout: Boolean,
) : ScrollBarAdapter {

    override val scrollOffset: Double
        get() {
            val indicator = state.scrollIndicatorState ?: return 0.0
            val offset = indicator.scrollOffset.toDouble()
            return if (reverseLayout) {
                (contentSize - viewportSize - offset).coerceAtLeast(0.0)
            } else {
                offset
            }
        }

    override val contentSize: Double
        get() = state.scrollIndicatorState?.contentSize?.toDouble() ?: 0.0

    override val viewportSize: Double
        get() = state.scrollIndicatorState?.viewportSize?.toDouble() ?: 0.0

    override suspend fun scrollTo(offset: Double) {
        val target = if (reverseLayout) {
            (contentSize - viewportSize - offset).coerceAtLeast(0.0)
        } else {
            offset.coerceAtLeast(0.0)
        }
        when (val scrollable = state) {
            is ScrollState -> scrollable.scrollTo(target.toInt())
            is LazyListState -> scrollToLazyList(scrollable, target)
            is LazyGridState -> scrollToLazyGrid(scrollable, target)
            is LazyStaggeredGridState -> scrollToLazyStaggered(scrollable, target)
            is PagerState -> {
                val pageSize = viewportSize.coerceAtLeast(1.0)
                scrollable.scrollToPage((target / pageSize).toInt())
            }
            else -> {
                val delta = (target - scrollOffset).toFloat()
                if (delta != 0f) scrollable.scrollBy(delta)
            }
        }
    }

    private suspend fun scrollToLazyList(state: LazyListState, target: Double) {
        val layoutInfo = state.layoutInfo
        val visible = layoutInfo.visibleItemsInfo
        if (visible.isEmpty()) return
        val first = visible.first()
        val averageSize = visible.map { it.size }.average().coerceAtLeast(1.0)
        val estimatedIndex = (target / averageSize).toInt()
            .coerceIn(0, (layoutInfo.totalItemsCount - 1).coerceAtLeast(0))
        val offsetWithin = (target - estimatedIndex * averageSize).toInt()
        if (kotlin.math.abs(estimatedIndex - first.index) > visible.size * 2) {
            state.scrollToItem(estimatedIndex, offsetWithin)
        } else {
            val currentOffset = first.index * averageSize - first.offset
            state.scrollBy((target - currentOffset).toFloat())
        }
    }

    private suspend fun scrollToLazyGrid(state: LazyGridState, target: Double) {
        val layoutInfo = state.layoutInfo
        val visible = layoutInfo.visibleItemsInfo
        if (visible.isEmpty()) return
        val averageSize = visible.map { it.size.height }.average().coerceAtLeast(1.0)
        val estimatedIndex = (target / averageSize).toInt()
            .coerceIn(0, (layoutInfo.totalItemsCount - 1).coerceAtLeast(0))
        state.scrollToItem(estimatedIndex)
    }

    private suspend fun scrollToLazyStaggered(
        state: LazyStaggeredGridState,
        target: Double,
    ) {
        val layoutInfo = state.layoutInfo
        val visible = layoutInfo.visibleItemsInfo
        if (visible.isEmpty()) return
        val averageSize = visible.map { it.size.height }.average().coerceAtLeast(1.0)
        val estimatedIndex = (target / averageSize).toInt()
            .coerceIn(0, (layoutInfo.totalItemsCount - 1).coerceAtLeast(0))
        state.scrollToItem(estimatedIndex)
    }
}

@ExperimentalScrollBarApi
@Composable
fun rememberScrollBarAdapter(
    scrollState: ScrollableState,
    reverseLayout: Boolean = false,
): ScrollBarAdapter = remember(scrollState, reverseLayout) {
    ScrollableStateAdapter(scrollState, reverseLayout)
}

/**
 * 纵向滚动条修饰符（对位 rc06 `Modifier.verticalScrollBar`）：
 * 在内容之上绘制 thumb（trackPadding 内缩、最小长度、
 * 滚动时显形静止 fade），end 侧 24dp 触控区可拖拽/点按
 * 跳滚，RTL 镜像到 start 侧。链在 verticalScroll 之前
 * 使用（存量口径）。
 */
@ExperimentalScrollBarApi
@Composable
fun Modifier.verticalScrollBar(
    state: ScrollableState,
    reverseLayout: Boolean = false,
    trackPadding: PaddingValues = PaddingValues(0.dp),
    colors: ScrollBarColors = ScrollBarDefaults.colors(),
    thumbWidth: Dp = ScrollBarDefaults.ThumbWidth,
    cornerRadius: Dp = ScrollBarDefaults.CornerRadius,
    thumbMinLength: Dp = ScrollBarDefaults.ThumbMinLength,
    endPadding: Dp = ScrollBarDefaults.EndPadding,
    isFadeEnabled: Boolean = true,
    interactive: Boolean = true,
    topAppBarScrollBehavior: ScrollBehavior? = null,
): Modifier {
    val adapter = rememberScrollBarAdapter(state, reverseLayout)
    return verticalScrollBar(
        adapter = adapter,
        reverseLayout = reverseLayout,
        trackPadding = trackPadding,
        colors = colors,
        thumbWidth = thumbWidth,
        cornerRadius = cornerRadius,
        thumbMinLength = thumbMinLength,
        endPadding = endPadding,
        isFadeEnabled = isFadeEnabled,
        interactive = interactive,
        topAppBarScrollBehavior = topAppBarScrollBehavior,
    )
}

@ExperimentalScrollBarApi
@Composable
fun Modifier.verticalScrollBar(
    adapter: ScrollBarAdapter,
    reverseLayout: Boolean = false,
    trackPadding: PaddingValues = PaddingValues(0.dp),
    colors: ScrollBarColors = ScrollBarDefaults.colors(),
    thumbWidth: Dp = ScrollBarDefaults.ThumbWidth,
    cornerRadius: Dp = ScrollBarDefaults.CornerRadius,
    thumbMinLength: Dp = ScrollBarDefaults.ThumbMinLength,
    endPadding: Dp = ScrollBarDefaults.EndPadding,
    isFadeEnabled: Boolean = true,
    interactive: Boolean = true,
    topAppBarScrollBehavior: ScrollBehavior? = null,
): Modifier {
    val layoutDirection = LocalLayoutDirection.current
    val scope = rememberCoroutineScope()
    var alpha by remember { mutableFloatStateOf(0f) }
    var dragging by remember { mutableStateOf(false) }
    var lastScrollTime by remember { mutableLongStateOf(0L) }
    val scrollOffset = adapter.scrollOffset
    // 上一偏移：显形判据是「偏移变化」而非「偏移>0」——
    // 旧判据下滚回顶（offset 变 0）效应重跑但条件不成立，
    // alpha 停在 1 永不淡出，thumb 贴顶常驻。
    var lastOffset by remember { mutableStateOf<Double?>(null) }

    LaunchedEffect(scrollOffset, dragging) {
        val offsetChanged = lastOffset != null && lastOffset != scrollOffset
        lastOffset = scrollOffset
        // alpha>0 覆盖拖拽结束（dragging 转 false 而偏移
        // 未再变）仍须排淡出；初始 alpha=0 不误显。
        if (dragging || offsetChanged || alpha > 0f) {
            alpha = 1f
            lastScrollTime = System.currentTimeMillis()
            if (isFadeEnabled && !dragging) {
                delay(ScrollBarDefaults.FadeDelay)
                // Effects spring 淡出（非步进 tween）。
                val fade = androidx.compose.animation.core.Animatable(1f)
                fade.animateTo(0f, Md3Motion.slowEffects()) {
                    alpha = value
                }
                alpha = 0f
            }
        }
    }

    val topPadding = trackPadding.calculateTopPadding()
    val bottomPadding = trackPadding.calculateBottomPadding()
    val endTrackPadding = trackPadding.calculateEndPadding(layoutDirection)
    val startTrackPadding = trackPadding.calculateStartPadding(layoutDirection)

    return this
        .drawWithContent {
            drawContent()
            val contentSize = adapter.contentSize
            val viewportSize = adapter.viewportSize
            if (contentSize <= viewportSize || viewportSize <= 0.0) return@drawWithContent
            val trackTop = topPadding.toPx()
            val trackBottom = size.height - bottomPadding.toPx()
            val trackHeight = (trackBottom - trackTop).coerceAtLeast(0f)
            if (trackHeight <= 0f) return@drawWithContent
            val thumbLength = (trackHeight * (viewportSize / contentSize).toFloat())
                .coerceIn(thumbMinLength.toPx(), trackHeight)
            val maxOffset = (contentSize - viewportSize).coerceAtLeast(1.0)
            val fraction = (adapter.scrollOffset / maxOffset).toFloat()
                .coerceIn(0f, 1f)
            val thumbTop = trackTop + (trackHeight - thumbLength) * fraction
            val width = if (dragging) {
                ScrollBarDefaults.DragThumbWidth.toPx()
            } else {
                thumbWidth.toPx()
            }
            val radius = if (cornerRadius == Dp.Unspecified) {
                width / 2f
            } else {
                cornerRadius.toPx()
            }
            val isRtl = layoutDirection == LayoutDirection.Rtl
            val thumbLeft = if (isRtl) {
                startTrackPadding.toPx() + endPadding.toPx()
            } else {
                size.width - endTrackPadding.toPx() - endPadding.toPx() - width
            }
            if (colors.trackColor != Color.Transparent) {
                drawRoundRect(
                    color = colors.trackColor,
                    topLeft = Offset(thumbLeft, trackTop),
                    size = Size(width, trackHeight),
                    cornerRadius = CornerRadius(radius, radius),
                )
            }
            val thumbAlpha = if (dragging) {
                ScrollBarDefaults.DragThumbAlpha
            } else {
                ScrollBarDefaults.ThumbAlpha
            }
            drawRoundRect(
                color = colors.thumbColor.copy(
                    alpha = colors.thumbColor.alpha * thumbAlpha *
                        alpha.coerceIn(0f, 1f),
                ),
                topLeft = Offset(thumbLeft, thumbTop),
                size = Size(width, thumbLength),
                cornerRadius = CornerRadius(radius, radius),
            )
        }
        .then(
            if (interactive) {
                Modifier.pointerInput(adapter, layoutDirection) {
                    val touchWidth = ScrollBarDefaults.TouchTargetWidth.toPx()
                    val isRtl = layoutDirection == LayoutDirection.Rtl
                    fun inTouchZone(x: Float): Boolean =
                        if (isRtl) x <= touchWidth else x >= size.width - touchWidth
                    fun offsetForY(y: Float): Double {
                        val trackTop = topPadding.toPx()
                        val trackHeight = (size.height - trackTop -
                            bottomPadding.toPx()).coerceAtLeast(1f)
                        val fraction = ((y - trackTop) / trackHeight)
                            .coerceIn(0f, 1f)
                        val maxOffset = (adapter.contentSize -
                            adapter.viewportSize).coerceAtLeast(0.0)
                        return fraction * maxOffset
                    }
                    detectTapGestures { offset ->
                        if (inTouchZone(offset.x)) {
                            scope.launch { adapter.scrollTo(offsetForY(offset.y)) }
                        }
                    }
                }.pointerInput(adapter, layoutDirection) {
                    val touchWidth = ScrollBarDefaults.TouchTargetWidth.toPx()
                    val isRtl = layoutDirection == LayoutDirection.Rtl
                    fun inTouchZone(x: Float): Boolean =
                        if (isRtl) x <= touchWidth else x >= size.width - touchWidth
                    fun offsetForY(y: Float): Double {
                        val trackTop = topPadding.toPx()
                        val trackHeight = (size.height - trackTop -
                            bottomPadding.toPx()).coerceAtLeast(1f)
                        val fraction = ((y - trackTop) / trackHeight)
                            .coerceIn(0f, 1f)
                        val maxOffset = (adapter.contentSize -
                            adapter.viewportSize).coerceAtLeast(0.0)
                        return fraction * maxOffset
                    }
                    detectDragGestures(
                        onDragStart = { offset ->
                            if (inTouchZone(offset.x)) {
                                dragging = true
                                scope.launch {
                                    adapter.scrollTo(offsetForY(offset.y))
                                }
                            }
                        },
                        onDragEnd = { dragging = false },
                        onDragCancel = { dragging = false },
                    ) { change, _ ->
                        if (dragging) {
                            change.consume()
                            scope.launch {
                                adapter.scrollTo(offsetForY(change.position.y))
                            }
                        }
                    }
                }
            } else {
                Modifier
            },
        )
}

/**
 * 纵向滚动条组件（对位 rc06 `VerticalScrollBar`）：
 * 占位 Box + 同一 thumb 绘制/交互逻辑，宿主以
 * align(CenterEnd)+fillMaxHeight 定位。
 */
@ExperimentalScrollBarApi
@Composable
fun VerticalScrollBar(
    adapter: ScrollBarAdapter,
    modifier: Modifier = Modifier,
    reverseLayout: Boolean = false,
    trackPadding: PaddingValues = PaddingValues(0.dp),
    colors: ScrollBarColors = ScrollBarDefaults.colors(),
    thumbWidth: Dp = ScrollBarDefaults.ThumbWidth,
    cornerRadius: Dp = ScrollBarDefaults.CornerRadius,
    thumbMinLength: Dp = ScrollBarDefaults.ThumbMinLength,
    endPadding: Dp = ScrollBarDefaults.EndPadding,
    isFadeEnabled: Boolean = true,
    interactive: Boolean = true,
    topAppBarScrollBehavior: ScrollBehavior? = null,
) {
    Box(
        modifier = modifier.verticalScrollBar(
            adapter = adapter,
            reverseLayout = reverseLayout,
            trackPadding = trackPadding,
            colors = colors,
            thumbWidth = thumbWidth,
            cornerRadius = cornerRadius,
            thumbMinLength = thumbMinLength,
            endPadding = endPadding,
            isFadeEnabled = isFadeEnabled,
            interactive = interactive,
            topAppBarScrollBehavior = topAppBarScrollBehavior,
        ),
    )
}
