package com.github.avbox.osc.ui.components

import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.CircularProgressIndicator

const val HomePullIndicatorTag = "home_pull_indicator"

private val DragPullThreshold = 80.dp

private val DragPullIndicatorSize = 48.dp

/**
 * 下拉刷新手势（自有等价，替代 M3 pullToRefresh）：列表在顶部
 * 时下拉累计进度，松手达阈值 80dp 触发；指示器为 Miuix
 * CircularProgressIndicator 进度环。竖版网格与横版列表共用。
 */
fun Modifier.dragPullRefresh(
    canScrollBackward: () -> Boolean,
    enabled: Boolean,
    refreshing: Boolean,
    onProgress: (Float) -> Unit,
    onTrigger: () -> Unit,
): Modifier {
    if (!enabled) return this
    return pointerInput(enabled, refreshing) {
        val thresholdPx = DragPullThreshold.toPx()
        awaitPointerEventScope {
            while (true) {
                val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                if (refreshing || canScrollBackward()) continue
                var pulled = 0f
                var triggered = false
                while (true) {
                    val change = awaitPointerEvent(PointerEventPass.Initial)
                        .changes.firstOrNull { it.id == down.id } ?: break
                    if (!change.pressed) {
                        triggered = pulled >= thresholdPx
                        break
                    }
                    val next = (pulled + change.positionChange().y).coerceAtLeast(0f)
                    if (next == pulled) continue
                    pulled = next
                    onProgress((pulled / thresholdPx).coerceIn(0f, 1f))
                    change.consume()
                }
                onProgress(0f)
                if (triggered) {
                    onTrigger()
                    return@awaitPointerEventScope
                }
            }
        }
    }
}

@Composable
fun DragPullIndicator(
    progress: () -> Float,
    topPadding: Dp,
    modifier: Modifier = Modifier,
) {
    val fraction = progress().coerceIn(0f, 1f)
    if (fraction <= 0f) return
    Box(
        modifier = modifier
            .offset(y = topPadding - DragPullIndicatorSize * (1f - fraction))
            .size(DragPullIndicatorSize)
            .alpha(fraction)
            .testTag(HomePullIndicatorTag),
        contentAlignment = Alignment.Center,
    ) {
        CircularProgressIndicator(
            progress = { fraction },
            size = DragPullIndicatorSize,
        )
    }
}
