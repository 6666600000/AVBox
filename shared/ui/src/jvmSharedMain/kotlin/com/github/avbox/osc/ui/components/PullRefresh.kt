package com.github.avbox.osc.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateTopPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.github.avbox.shared.ui.resources.*
import org.jetbrains.compose.resources.stringResource
import top.yukonga.miuix.kmp.basic.CircularProgressIndicator
import top.yukonga.miuix.kmp.basic.PullToRefresh
import top.yukonga.miuix.kmp.basic.PullToRefreshDefaults
import top.yukonga.miuix.kmp.basic.PullToRefreshState
import top.yukonga.miuix.kmp.basic.RefreshState
import top.yukonga.miuix.kmp.basic.rememberPullToRefreshState
import kotlin.math.roundToInt

/**
 * 下拉刷新：官方 miuix [PullToRefresh]（弹簧回弹、20dp 圆环
 * [PullToRefreshDefaults.circleSize]、14sp Bold 文案
 * [PullToRefreshDefaults.refreshTextStyle] 均为官方默认），
 * 文案换本地化四态。官方无 enabled 参数，禁用时直接渲染
 * 内容、不挂手势。竖版网格与横版列表共用。
 *
 * [clampContent] 钳制顶端（首页）：官方实现把刷新头排在内容
 * 上方同列，下拉时头高把内容整体推下，hero 与固定顶栏间露出
 * backdrop 空档。钳制时内容反向抵消头高、顶端纹丝不动，官方
 * 刷新头被内容盖住，改在内容上方浮一枚官方圆环指示下拉/
 * 刷新状态；触发阈值与 onRefresh 仍走官方状态机不变。
 */
@Composable
fun OfficialPullToRefresh(
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    clampContent: Boolean = false,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    content: @Composable () -> Unit,
) {
    val pullState = rememberPullToRefreshState()
    if (!enabled) {
        content()
        return
    }
    PullToRefresh(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        modifier = modifier,
        pullToRefreshState = pullState,
        contentPadding = contentPadding,
        circleSize = PullToRefreshDefaults.circleSize,
        refreshTexts = listOf(
            stringResource(Res.string.pull_refresh_pull),
            stringResource(Res.string.pull_refresh_release),
            stringResource(Res.string.pull_refresh_refreshing),
            stringResource(Res.string.pull_refresh_done),
        ),
        refreshTextStyle = PullToRefreshDefaults.refreshTextStyle,
    ) {
        if (!clampContent) {
            content()
        } else {
            ClampedPullContent(
                state = pullState,
                contentPadding = contentPadding,
                content = content,
            )
        }
    }
}

/**
 * 钳制内容位移：按锁定版 rc06 官方 RefreshHeightModifier 的
 * 头高公式（base=circleSize+36dp；stretchExtra=dragOffset-
 * 窗高/24，MAX_DRAWRATIO 1/6 × THRESHOLD_RADIO 1/4）算当前
 * 头高，内容上移同量抵消并补高同量，顶底都钉住。官方头在
 * 内容下层被盖，指示改浮层圆环（下拉中随 pullProgress、
 * 刷新中不定态），位置在 contentPadding 顶距之下。
 */
@Composable
private fun ClampedPullContent(
    state: PullToRefreshState,
    contentPadding: PaddingValues,
    content: @Composable () -> Unit,
) {
    val density = LocalDensity.current
    val windowHeightPx = LocalWindowInfo.current.containerSize.height.toFloat()
    val headerHeightPx = if (state.refreshState == RefreshState.Idle) {
        0f
    } else {
        val basePx = with(density) {
            (PullToRefreshDefaults.circleSize + 36.dp).toPx()
        }
        val stretchExtraPx = state.dragOffset - windowHeightPx / 24f
        if (stretchExtraPx <= 0f) {
            basePx * state.visualProgress
        } else {
            basePx + stretchExtraPx
        }
    }
    val headerHeightDp = with(density) { headerHeightPx.toDp() }
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .offset { IntOffset(0, -headerHeightPx.roundToInt()) }
                .fillMaxWidth()
                .height(maxHeight + headerHeightDp),
        ) {
            content()
        }
        if (state.refreshState != RefreshState.Idle) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = contentPadding.calculateTopPadding() + 8.dp),
                contentAlignment = Alignment.TopCenter,
            ) {
                CircularProgressIndicator()
            }
        }
    }
}
