package com.github.avbox.osc.ui.navbar

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.github.avbox.osc.ui.md3.Icon
import com.github.avbox.osc.ui.md3glass.Backdrop
import com.github.avbox.osc.ui.md3glass.GlassIconButton
import com.github.avbox.osc.ui.md3glass.GlassNavigationBarDefaults
import com.github.avbox.osc.ui.md3glass.GlassNavigationItem
import com.github.avbox.osc.ui.md3glass.GlassNavigationRail
import com.github.avbox.osc.ui.md3glass.GlassNavigationRailState

/**
 * 宽屏竖轨宿主：官方 [GlassNavigationRail] 本体（展开面板 /
 * 收起顶部胶囊的 morph、拖拽指示器、Role.Tab + selected
 * 语义、body1 标签随系统字号缩放并按实测标签宽收口胶囊，
 * 全官方默认，不自组行/指示器）。直播与其他条目同列
 * [items]（点按打开直播页、不占 pager 页），偏好设置里的
 * 导航栏自定义开关在调用方过滤 [items] 后传入，语义不变。
 *
 * 搜索不进 rail 条目：官方 rail 无独立动作槽，
 * secondaryItems 只在展开时显示、收起即消失，故搜索走
 * 独立玻璃钮（直径同横栏 trailing 钮
 * [GlassNavigationBarDefaults.Height]、图标同栏内条目
 * [GlassNavigationBarDefaults.IconSize]），锚右下角，
 * 展开/收起两态恒可见、恒独立于胶囊/面板。
 *
 * rail 是覆盖层：填满宿主、内部按官方
 * defaultWindowInsetsPadding 避开 systemBars/captionBar/
 * displayCutout；内容起始预留由调用方按
 * [NavMetrics.railReserveDp] 承担。backdrop 为宿主录制的
 * 内容层，传 null（系统不支持模糊）走官方不透明回退。
 */
@Composable
fun GlassNavRailOverlay(
    items: List<GlassNavigationItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    backdrop: Backdrop?,
    state: GlassNavigationRailState,
    searchIcon: ImageVector,
    searchContentDescription: String,
    onSearchClick: () -> Unit,
    expandContentDescription: String,
    collapseContentDescription: String,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.fillMaxSize()) {
        GlassNavigationRail(
            items = items,
            selectedIndex = selectedIndex,
            onSelect = onSelect,
            backdrop = backdrop,
            state = state,
            expandContentDescription = expandContentDescription,
            collapseContentDescription = collapseContentDescription,
        )
        GlassIconButton(
            onClick = onSearchClick,
            backdrop = backdrop,
            size = GlassNavigationBarDefaults.Height,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(end = 24.dp, bottom = NavMetrics.MARGIN_DP.dp),
        ) {
            Icon(
                imageVector = searchIcon,
                contentDescription = searchContentDescription,
                modifier = Modifier.size(GlassNavigationBarDefaults.IconSize),
            )
        }
    }
}
