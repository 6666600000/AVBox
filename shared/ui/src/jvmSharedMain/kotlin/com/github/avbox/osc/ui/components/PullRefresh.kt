package com.github.avbox.osc.ui.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.github.avbox.shared.ui.resources.*
import org.jetbrains.compose.resources.stringResource
import com.github.avbox.osc.ui.md3host.PullToRefresh
import com.github.avbox.osc.ui.md3host.PullToRefreshDefaults
import com.github.avbox.osc.ui.md3host.rememberPullToRefreshState

/**
 * 下拉刷新：MD3 contained 指示器浮层（[PullToRefresh] 垫片
 * nestedScroll 状态机），文案换本地化四态。无 enabled 时
 * 直接渲染内容、不挂手势。竖版网格与横版列表共用。
 *
 * 内容恒不位移：垫片不推内容，指示器只在内容上方浮层
 * 出现。旧钳制抵消（clampContent）是 Miuix 刷新头排在
 * 内容上方同列、头高推内容时代的产物；垫片时代再抵消
 * 会把整页上移盖住固定顶栏，并与垫片自带指示器双绘
 * 重影（首页下拉 SearchBar 消失、hero 上窜、蓝色
 * cookie 双影即此因），已整体删除。
 */
@Composable
fun OfficialPullToRefresh(
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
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
        content()
    }
}
