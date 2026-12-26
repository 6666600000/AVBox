package com.github.avbox.osc.ui.navbar

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.WideNavigationRail
import androidx.compose.material3.WideNavigationRailItem
import androidx.compose.material3.WideNavigationRailState
import androidx.compose.material3.WideNavigationRailValue
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.github.avbox.osc.ui.md3.Md3Icons
import com.github.avbox.osc.ui.md3.toImageVector
import com.github.avbox.osc.ui.md3host.NavigationItem
import kotlinx.coroutines.launch

/**
 * 展开窗口导航轨（纯规范版批 6 屏 27）：官方
 * [WideNavigationRail] + [WideNavigationRailItem] 全默认
 * （收起图标+标签、展开 pill 行、指示器
 * secondaryContainer），替自组 Md3NavigationRail 宽轨。
 * header 按设计稿：menu 展开/收起钮 + FAB；稿面 add
 * 无对应功能，FAB 承接存量搜索入口（偏差
 * D-展开轨FAB），旧右下 tonal 搜索钮删除。
 * 目的地选中实心 / 未选中描边配对（D-图标族定案）。
 * rail 实际宽经 [onWidthChanged] 回报宿主做内容预留，
 * 不手抄官方收起/展开宽数值。
 */
@Composable
fun NavRailOverlay(
    items: List<NavigationItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    state: WideNavigationRailState,
    searchIcon: ImageVector,
    searchContentDescription: String,
    onSearchClick: () -> Unit,
    expandContentDescription: String,
    collapseContentDescription: String,
    onWidthChanged: (Dp) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val expanded = state.targetValue == WideNavigationRailValue.Expanded
    WideNavigationRail(
        state = state,
        modifier = modifier.onSizeChanged { size ->
            onWidthChanged(with(density) { size.width.toDp() })
        },
        header = {
            Column {
                IconButton(
                    onClick = { scope.launch { state.toggle() } },
                ) {
                    Icon(
                        imageVector = Md3Icons.Symbol.Menu.toImageVector(),
                        contentDescription = if (expanded) {
                            collapseContentDescription
                        } else {
                            expandContentDescription
                        },
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                FloatingActionButton(onClick = onSearchClick) {
                    Icon(
                        imageVector = searchIcon,
                        contentDescription = searchContentDescription,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }
        },
    ) {
        items.forEachIndexed { index, item ->
            val selected = index == selectedIndex
            WideNavigationRailItem(
                selected = selected,
                onClick = { onSelect(index) },
                icon = {
                    Icon(
                        imageVector = if (selected) {
                            item.icon
                        } else {
                            item.unselectedIcon ?: item.icon
                        },
                        contentDescription = item.label,
                    )
                },
                label = item.label?.let { label ->
                    { Text(text = label, maxLines = 1) }
                },
                railExpanded = expanded,
            )
        }
    }
}
