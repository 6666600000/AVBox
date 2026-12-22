package com.github.avbox.osc.ui.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.github.avbox.shared.ui.resources.*
import org.jetbrains.compose.resources.stringResource
import top.yukonga.miuix.kmp.basic.PullToRefresh
import top.yukonga.miuix.kmp.basic.PullToRefreshDefaults

/**
 * 下拉刷新：官方 miuix [PullToRefresh]（弹簧回弹、20dp 圆环
 * [PullToRefreshDefaults.circleSize]、14sp Bold 文案
 * [PullToRefreshDefaults.refreshTextStyle] 均为官方默认），
 * 文案换本地化四态。官方无 enabled 参数，禁用时直接渲染
 * 内容、不挂手势。竖版网格与横版列表共用。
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
    if (!enabled) {
        content()
        return
    }
    PullToRefresh(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        modifier = modifier,
        contentPadding = contentPadding,
        circleSize = PullToRefreshDefaults.circleSize,
        refreshTexts = listOf(
            stringResource(Res.string.pull_refresh_pull),
            stringResource(Res.string.pull_refresh_release),
            stringResource(Res.string.pull_refresh_refreshing),
            stringResource(Res.string.pull_refresh_done),
        ),
        refreshTextStyle = PullToRefreshDefaults.refreshTextStyle,
        content = content,
    )
}
