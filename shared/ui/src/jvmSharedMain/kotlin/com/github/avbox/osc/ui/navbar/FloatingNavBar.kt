package com.github.avbox.osc.ui.navbar

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.github.avbox.osc.ui.md3.Icon
import com.github.avbox.osc.ui.md3host.Md3Motion
import com.github.avbox.osc.ui.md3host.TonalIconButton
import com.github.avbox.osc.ui.md3host.Md3NavigationBarDefaults
import com.github.avbox.osc.ui.md3host.NavigationItem
import com.github.avbox.osc.ui.md3host.Md3NavigationRail
import com.github.avbox.osc.ui.md3host.Md3NavigationRailState

/**
 * 宽屏竖轨宿主：官方 [Md3NavigationRail] 本体（展开面板 /
 * 收起顶部胶囊的 morph、拖拽指示器、Role.Tab + selected
 * 语义、body1 标签随系统字号缩放并按实测标签宽收口胶囊，
 * 全官方默认，不自组行/指示器）。直播与其他条目同列
 * [items]（点按打开直播页、不占 pager 页），偏好设置里的
 * 导航栏自定义开关在调用方过滤 [items] 后传入，语义不变。
 *
 * 搜索不进 rail 条目：官方 rail 无独立动作槽，
 * secondaryItems 只在展开时显示、收起即消失，故搜索走
 * 独立 tonal 钮（直径 56、图标同栏内条目
 * [Md3NavigationBarDefaults.IconSize]），锚右下角，
 * 展开/收起两态恒可见、恒独立于胶囊/面板。
 *
 * rail 是覆盖层：填满宿主、内部按官方
 * defaultWindowInsetsPadding 避开 systemBars/captionBar/
 * displayCutout；内容起始预留由调用方按
 * [NavMetrics.railReserveDp] 承担。backdrop 为宿主录制的
 * 内容层，传 null（系统不支持模糊）走官方不透明回退。
 */
@Composable
fun NavRailOverlay(
    items: List<NavigationItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    state: Md3NavigationRailState,
    searchIcon: ImageVector,
    searchContentDescription: String,
    onSearchClick: () -> Unit,
    expandContentDescription: String,
    collapseContentDescription: String,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.fillMaxSize()) {
        Md3NavigationRail(
            items = items,
            selectedIndex = selectedIndex,
            onSelect = onSelect,
            state = state,
            expandContentDescription = expandContentDescription,
            collapseContentDescription = collapseContentDescription,
        )
        TonalIconButton(
            onClick = onSearchClick,
            size = 56.dp,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(end = 16.dp, bottom = NavMetrics.MARGIN_DP.dp),
        ) {
            Icon(
                imageVector = searchIcon,
                contentDescription = searchContentDescription,
                modifier = Modifier.size(Md3NavigationBarDefaults.IconSize),
            )
        }
    }
}

/**
 * 悬浮底栏 D 案（用户 2026-12-24 选定）：导航胶囊 +
 * 独立搜索圆钮。胶囊高 64 全圆角、左距 16、底距 16
 * （另加 navigationBars 手势条 inset，横向避 displayCutout），
 * tonal 实色 surfaceContainer + level3 阴影（elevation 6），
 * 无玻璃。仅选中项显示标签，选中 pill 高 48
 * secondaryContainer 滑动；未选实心图标靠颜色区分
 * （onSurfaceVariant / 选中 onSecondaryContainer）。
 * 槽位等宽固定，切换时 pill 滑动、标签横向展开/收起，
 * 图标随之平滑移位不跳位。搜索圆钮 56 主色实心、右距
 * 16、与胶囊间距 12、中心与胶囊对齐，点击走调用方
 * 既有搜索导航动作。内容底部留白由调用方按
 * [NavMetrics.CONTENT_BOTTOM_RESERVE_DP]（96）统一预留。
 * 宽屏 rail 模式不套本栏（见 [NavRailOverlay]）。
 */
@Composable
fun FloatingNavBar(
    items: List<NavigationItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    searchIcon: ImageVector,
    searchContentDescription: String,
    onSearchClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .windowInsetsPadding(
                WindowInsets.navigationBars.union(WindowInsets.displayCutout),
            )
            .padding(
                start = NavMetrics.MARGIN_DP.dp,
                end = NavMetrics.MARGIN_DP.dp,
                bottom = NavMetrics.BOTTOM_MARGIN_DP.dp,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .height(NavMetrics.BAR_CROSS_DP.dp)
                .shadow(elevation = 6.dp, shape = CircleShape, clip = false)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceContainer),
        ) {
            val itemCount = items.size.coerceAtLeast(1)
            // 内距 8、槽间距 4（Floating Toolbar 参数），槽等宽固定。
            val slotWidth = (maxWidth - 16.dp - 4.dp * (itemCount - 1)) / itemCount
            val pillOffset by animateDpAsState(
                targetValue = 8.dp +
                    (slotWidth + 4.dp) * selectedIndex.coerceIn(0, itemCount - 1),
                animationSpec = Md3Motion.navIndicator(),
                label = "floatingNavPill",
            )
            Box(
                modifier = Modifier
                    .offset(x = pillOffset, y = 8.dp)
                    .width(slotWidth)
                    .height(48.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.secondaryContainer),
            )
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 8.dp),
            ) {
                items.forEachIndexed { index, item ->
                    val selected = index == selectedIndex
                    val itemColor = if (selected) {
                        MaterialTheme.colorScheme.onSecondaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                    val interaction = remember { MutableInteractionSource() }
                    if (index > 0) Spacer(modifier = Modifier.width(4.dp))
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .clickable(
                                interactionSource = interaction,
                                indication = ripple(),
                                onClick = { onSelect(index) },
                            )
                            .semantics {
                                role = Role.Tab
                                this.selected = selected
                                contentDescription =
                                    item.contentDescription ?: item.label.orEmpty()
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (item.badge != null) {
                                BadgedBox(
                                    badge = {
                                        Badge(
                                            containerColor =
                                                MaterialTheme.colorScheme.error,
                                            contentColor =
                                                MaterialTheme.colorScheme.onError,
                                        ) {
                                            Text(text = item.badge)
                                        }
                                    },
                                ) {
                                    Icon(
                                        imageVector = item.icon,
                                        contentDescription = null,
                                        tint = itemColor,
                                        modifier = Modifier.size(
                                            Md3NavigationBarDefaults.IconSize,
                                        ),
                                    )
                                }
                            } else {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = null,
                                    tint = itemColor,
                                    modifier = Modifier.size(
                                        Md3NavigationBarDefaults.IconSize,
                                    ),
                                )
                            }
                            AnimatedVisibility(
                                visible = selected && item.label != null,
                                enter = expandHorizontally(
                                    animationSpec = Md3Motion.defaultSpatial(),
                                ) + fadeIn(
                                    animationSpec = Md3Motion.fastEffects(),
                                ),
                                exit = shrinkHorizontally(
                                    animationSpec = Md3Motion.defaultSpatial(),
                                ) + fadeOut(
                                    animationSpec = Md3Motion.fastEffects(),
                                ),
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = item.label.orEmpty(),
                                        style = MaterialTheme.typography.labelLarge
                                            .copy(fontWeight = FontWeight.SemiBold),
                                        color = itemColor,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.width(NavMetrics.SEARCH_GAP_DP.dp))
        TonalIconButton(
            onClick = onSearchClick,
            size = NavMetrics.SEARCH_BUTTON_DP.dp,
            fill = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .size(NavMetrics.SEARCH_BUTTON_DP.dp)
                .shadow(elevation = 6.dp, shape = CircleShape, clip = false),
        ) {
            Icon(
                imageVector = searchIcon,
                contentDescription = searchContentDescription,
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(Md3NavigationBarDefaults.IconSize),
            )
        }
    }
}
