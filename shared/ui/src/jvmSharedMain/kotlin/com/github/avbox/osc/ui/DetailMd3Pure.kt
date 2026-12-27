package com.github.avbox.osc.ui

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SplitButtonDefaults
import androidx.compose.material3.SplitButtonLayout
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.github.avbox.osc.bean.VodInfo
import com.github.avbox.osc.ui.components.AVBoxBottomSheet
import com.github.avbox.osc.ui.md3host.Md3Motion
import com.github.avbox.osc.ui.md3.LoadingIndicator
import com.github.avbox.osc.ui.theme.ConstantDarkTheme
import com.github.avbox.osc.ui.theme.rememberConstantDarkColors
import com.github.avbox.osc.ui.md3.Md3Icons
import com.github.avbox.osc.ui.md3.Md3Spacing
import com.github.avbox.osc.ui.md3.toImageVector
import com.github.avbox.shared.ui.resources.*
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * 详情纯规范官方组件隔离文件（批 3，屏 17/19/25/28）：
 * SplitButton / HorizontalFloatingToolbar / ModalBottomSheet /
 * ToggleButton 连接组 / MaterialShapes 实验 API 只在本文件
 * OptIn，签名按 material3 1.5.0 缓存 AAR 反编译核对
 * （SplitButtonLayout(leadingButton, trailingButton, modifier,
 * spacing)、SplitButtonDefaults.LeadingButton/TrailingButton
 * (checked, onCheckedChange, shapes, colors, contentPadding)、
 * HorizontalFloatingToolbar(expanded, modifier, colors,
 * contentPadding, scrollBehavior, shape, leadingContent,
 * trailingContent, expandedShadowElevation,
 * collapsedShadowElevation, content)、ModalBottomSheet
 * (onDismissRequest, sheetState, shape, containerColor,
 * contentColor, dragHandle, content)）。
 * 颜色只读 MaterialTheme 角色或海报种子色显式用色点
 * （批 1 口径：种子色只喂显式点、不整页换色）。
 */

/** 海报面文字：压海报 + scrim 渐变，恒白（设计稿 17/19/28）。 */
internal val DetailPosterContentColor: Color = Color.White

/** 播放分体按钮高：设计稿 56（MD3 按钮 M 档）。 */
private val DetailSplitButtonHeight = 56.dp

/**
 * 官方 SplitButton（屏 17/19/28）：左主钮播放、右下拉钮换源，
 * 间隔/内角/按压变形全官方 token；容器色取海报种子色
 * primary（显式用色点），无种子时回退主题 primary。
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun DetailPlaySplitButton(
    label: String,
    sourceSheetOpen: Boolean,
    onPlay: () -> Unit,
    onSourceSheetChange: (Boolean) -> Unit,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
) {
    val colors = ButtonDefaults.buttonColors(
        containerColor = containerColor,
        contentColor = contentColor,
    )
    SplitButtonLayout(
        leadingButton = {
            SplitButtonDefaults.LeadingButton(
                onClick = onPlay,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(DetailSplitButtonHeight),
                shapes = SplitButtonDefaults.leadingButtonShapesFor(DetailSplitButtonHeight),
                colors = colors,
                contentPadding = SplitButtonDefaults
                    .leadingButtonContentPaddingFor(DetailSplitButtonHeight),
            ) {
                Icon(
                    imageVector = Md3Icons.Symbol.Play.toImageVector(),
                    contentDescription = null,
                    modifier = Modifier.size(
                        SplitButtonDefaults.leadingButtonIconSizeFor(DetailSplitButtonHeight),
                    ),
                )
                Spacer(Modifier.width(ButtonDefaults.IconSpacing))
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleMediumEmphasized,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        },
        trailingButton = {
            SplitButtonDefaults.TrailingButton(
                checked = sourceSheetOpen,
                onCheckedChange = onSourceSheetChange,
                modifier = Modifier.height(DetailSplitButtonHeight),
                shapes = SplitButtonDefaults.trailingButtonShapesFor(DetailSplitButtonHeight),
                colors = colors,
                contentPadding = SplitButtonDefaults
                    .trailingButtonContentPaddingFor(DetailSplitButtonHeight),
            ) {
                Icon(
                    imageVector = Md3Icons.Symbol.ExpandMore.toImageVector(),
                    contentDescription = stringResource(Res.string.detail_switch_source),
                    modifier = Modifier.size(
                        SplitButtonDefaults.trailingButtonIconSizeFor(DetailSplitButtonHeight),
                    ),
                )
            }
        },
        modifier = modifier.fillMaxWidth(),
    )
}

/**
 * 官方 HorizontalFloatingToolbar（屏 28）：次操作胶囊悬浮
 * 内容之上。设计稿 download/share 本应用详情无此功能，
 * 以存量入口投屏/TMDB 手动匹配承接（偏差 D-浮动工具栏动作），
 * 不自创假入口；收藏/追更选中态靠 primary 色区分
 * （图标族偏差同批 2 口径）。
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun DetailFloatingToolbar(
    collected: Boolean,
    followed: Boolean,
    onCollect: () -> Unit,
    onFollow: () -> Unit,
    onCast: () -> Unit,
    onTmdbMatch: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val primary = MaterialTheme.colorScheme.primary
    val content = MaterialTheme.colorScheme.onSurface
    HorizontalFloatingToolbar(
        expanded = true,
        modifier = modifier.navigationBarsPadding(),
        colors = FloatingToolbarDefaults.standardFloatingToolbarColors(),
        contentPadding = PaddingValues(horizontal = Md3Spacing.sm, vertical = Md3Spacing.xs),
    ) {
        IconButton(onClick = onCollect) {
            Icon(
                imageVector = Md3Icons.Symbol.FavoritesFill.toImageVector(),
                contentDescription = stringResource(
                    if (collected) Res.string.detail_uncollect else Res.string.detail_collect,
                ),
                tint = if (collected) primary else content,
            )
        }
        IconButton(onClick = onFollow) {
            Icon(
                imageVector = Md3Icons.Symbol.BookmarkSelected.toImageVector(),
                contentDescription = stringResource(Res.string.tab_following),
                tint = if (followed) primary else content,
            )
        }
        IconButton(onClick = onCast) {
            Icon(
                painter = painterResource(Res.drawable.ic_detail_cast),
                contentDescription = stringResource(Res.string.common_cast),
                tint = content,
                modifier = Modifier.size(24.dp),
            )
        }
        VerticalDivider(
            modifier = Modifier
                .height(24.dp)
                .padding(horizontal = Md3Spacing.xs),
            color = MaterialTheme.colorScheme.outlineVariant,
        )
        IconButton(onClick = onTmdbMatch) {
            Icon(
                imageVector = Md3Icons.Symbol.Cut.toImageVector(),
                contentDescription = stringResource(Res.string.detail_tmdb_manual_match),
                tint = content,
            )
        }
    }
}

/**
 * 选集连接按钮（屏 17）：官方 ToggleButton + ButtonGroup
 * connected shapes，当前集 checked 胶囊 + play 图标。
 * 集数可达上千，官方 ButtonGroup 非 lazy 不适用，连接组
 * 由 LazyRow 逐项组装（偏差 D-选集连接组实现），间隔取
 * ButtonGroupDefaults.ConnectedSpaceBetween。
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun DetailEpisodeToggleButton(
    label: String,
    selected: Boolean,
    position: Int,
    count: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ToggleButton(
        checked = selected,
        onCheckedChange = { checked -> if (checked) onClick() },
        // 选中 play 图标出现/消失时宽 animateContentSize
        // spatial 过渡，连接组内不跳宽挤邻钮。
        modifier = modifier
            .animateContentSize(animationSpec = Md3Motion.defaultSpatial())
            .heightIn(min = 48.dp),
        shapes = when {
            count == 1 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
            position == 0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
            position == count - 1 -> ButtonGroupDefaults.connectedTrailingButtonShapes()
            else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
        },
        colors = ToggleButtonDefaults.colors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            checkedContainerColor = MaterialTheme.colorScheme.primary,
            checkedContentColor = MaterialTheme.colorScheme.onPrimary,
        ),
        icon = if (selected) {
            {
                Icon(
                    imageVector = Md3Icons.Symbol.Play.toImageVector(),
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
            }
        } else {
            null
        },
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLargeEmphasized,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** 演职员头像异形裁切（屏 17）：官方 MaterialShapes 轮换。 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun detailCastAvatarShape(index: Int): Shape = when (index % 4) {
    0 -> MaterialShapes.Cookie9Sided.toShape()
    1 -> MaterialShapes.Arch.toShape()
    2 -> MaterialShapes.Clover4Leaf.toShape()
    else -> MaterialShapes.Sunny.toShape()
}

/**
 * 选源底抽屉（屏 25）：官方 ModalBottomSheet（拖拽柄官方
 * 默认、顶圆角 extraLargeIncreased 32 由形状 token 承担），
 * 内含线路（flag）与站源（sourceChips）两组分组列表：
 * dns 图标容器三色轮换、名称、摘要、当前 check_circle、
 * 其余 chevron。无测速数据/功能，不自创测速入口与响应
 * 摘要（偏差 D-测速缺位），摘要走集数/备注/年份存量字段。
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun DetailSourceSheet(
    state: DetailUiState,
    info: VodInfo?,
    host: DetailHost,
    onDismiss: () -> Unit,
) {
    LaunchedEffect(Unit) { host.onSourceSheetOpen() }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = MaterialTheme.shapes.extraLargeIncreased,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(bottom = Md3Spacing.lg),
        ) {
            Text(
                text = stringResource(Res.string.detail_select_source),
                style = MaterialTheme.typography.titleLargeEmphasized,
                modifier = Modifier.padding(
                    start = Md3Spacing.pageMargin,
                    end = Md3Spacing.pageMargin,
                    top = Md3Spacing.sm,
                ),
            )
            DetailSourceListContent(
                state = state,
                info = info,
                horizontalPadding = Md3Spacing.pageMargin,
                onFlagClick = { name ->
                    onDismiss()
                    if (name != info?.playFlag) host.onFlagClick(name)
                },
                onSourceSwitch = { chip ->
                    onDismiss()
                    if (!chip.current && chip.key.isNotEmpty()) {
                        host.onSourceSwitch(chip.key, chip.id)
                    }
                },
            )
        }
    }
}

/**
 * 第 40 条播放器内选源面板：横屏右侧深色抽屉（现码
 * rightInLandscape 口径）、竖屏底抽屉，恒深色经
 * themeWrapper 双包（同参数面板）；标题「选择播放源」+
 * 当前源·线路·集数摘要，行形态与详情抽屉共用
 * [DetailSourceListContent] 单实现。面板开着背景继续播，
 * 点行关面板才切换（切换/回退/取消在 DetailViewModel）。
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun PlayerSourceSheet(
    state: DetailUiState,
    info: VodInfo?,
    host: DetailHost,
    onDismiss: () -> Unit,
) {
    LaunchedEffect(Unit) { host.onPlayerSourceSheetOpen() }
    val currentSummary = listOfNotNull(
        state.currentSourceName?.takeIf { it.isNotBlank() },
        info?.playFlag?.takeIf { it.isNotBlank() },
        info?.seriesMap?.get(info.playFlag)?.getOrNull(info.playIndex)?.name
            ?.takeIf { it.isNotBlank() },
    ).joinToString(" · ")
    AVBoxBottomSheet(
        onDismissRequest = onDismiss,
        title = stringResource(Res.string.detail_select_source),
        containerColor = rememberConstantDarkColors().surfaceContainer,
        themeWrapper = { content -> ConstantDarkTheme(content) },
        rightInLandscape = true,
                isScrollable = false,
        headerContent = if (currentSummary.isNotEmpty()) {
            {
                Text(
                    text = stringResource(Res.string.player_source_current, currentSummary),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(bottom = Md3Spacing.sm),
                )
            }
        } else {
            null
        },
    ) {
        DetailSourceListContent(
            state = state,
            info = info,
            horizontalPadding = 0.dp,
            maxListHeight = 720.dp,
            onFlagClick = { name ->
                onDismiss()
                if (name != info?.playFlag) host.onPlayerFlagClick(name)
            },
            onSourceSwitch = { chip ->
                onDismiss()
                if (!chip.current && chip.key.isNotEmpty()) {
                    host.onPlayerSourceSwitch(chip.key, chip.id)
                }
            },
        )
    }
}

/**
 * 选源两组列表单实现（详情抽屉 + 第 40 条播放器面板共用）：
 * 线路组摘要=集数，可用站源组摘要=备注·年份·标题；
 * 无测速（第 15 条已裁）。搜索中行与空态同口径。
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun DetailSourceListContent(
    state: DetailUiState,
    info: VodInfo?,
    horizontalPadding: androidx.compose.ui.unit.Dp,
    maxListHeight: androidx.compose.ui.unit.Dp = 520.dp,
    onFlagClick: (String) -> Unit,
    onSourceSwitch: (DetailSourceChip) -> Unit,
) {
    val flags = info?.seriesFlags.orEmpty()
    val entries = buildList {
        if (state.currentSourceName != null && state.sourceChips.none { it.current }) {
            add(DetailSourceChip("", state.currentSourceName, current = true))
        }
        addAll(state.sourceChips)
    }
    if (state.sourcesSearching) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Md3Spacing.sm),
            modifier = Modifier.padding(
                start = horizontalPadding,
                end = horizontalPadding,
                top = Md3Spacing.sm,
            ),
        ) {
            LoadingIndicator(modifier = Modifier.size(20.dp))
            Text(
                text = stringResource(Res.string.detail_searching_sources),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = maxListHeight)
            .padding(top = Md3Spacing.md),
        contentPadding = PaddingValues(horizontal = horizontalPadding),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        if (flags.isNotEmpty()) {
            item(key = "flags_title") {
                DetailSourceGroupTitle(stringResource(Res.string.detail_line))
            }
            itemsIndexed(flags, key = { i, flag -> "flag_$i" }) { index, flag ->
                val name = flag.name.orEmpty()
                DetailSourceRow(
                    name = name,
                    summary = stringResource(
                        Res.string.detail_line_video_count,
                        info?.seriesMap?.get(name)?.size ?: 0,
                    ),
                    current = name == info?.playFlag,
                    position = index,
                    count = flags.size,
                    onClick = { onFlagClick(name) },
                )
            }
        }
        if (entries.isNotEmpty()) {
            item(key = "sites_title") {
                DetailSourceGroupTitle(
                    stringResource(Res.string.detail_available_sources),
                    topPadding = flags.isNotEmpty(),
                )
            }
            itemsIndexed(entries, key = { i, chip -> "site_${chip.key}_$i" }) { index, chip ->
                val summary = listOfNotNull(
                    chip.note?.takeIf { it.isNotBlank() },
                    chip.year.takeIf { it > 0 }?.toString(),
                    chip.title?.takeIf { it.isNotBlank() && it != chip.name },
                ).joinToString(" · ")
                DetailSourceRow(
                    name = chip.name,
                    summary = summary,
                    current = chip.current,
                    position = index,
                    count = entries.size,
                    onClick = { onSourceSwitch(chip) },
                )
            }
        }
        if (flags.isEmpty() && entries.isEmpty() && !state.sourcesSearching) {
            item(key = "empty") {
                Text(
                    text = stringResource(Res.string.detail_no_other_sources),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = Md3Spacing.md),
                )
            }
        }
    }
}

@Composable
private fun DetailSourceGroupTitle(text: String, topPadding: Boolean = false) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLargeEmphasized,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(
            top = if (topPadding) Md3Spacing.lg else 0.dp,
            bottom = Md3Spacing.sm,
        ),
    )
}

/**
 * 源分组行（屏 19/25）：段落圆角（首 extraLarge 28 /
 * 中 extraSmall 4 / 尾 extraLarge 28，2dp 间隔）、
 * surfaceContainerHigh 面、dns 图标容器 42 三色轮换。
 */
@Composable
private fun DetailSourceRow(
    name: String,
    summary: String,
    current: Boolean,
    position: Int,
    count: Int,
    onClick: () -> Unit,
) {
    val shapes = MaterialTheme.shapes
    val shape = when {
        count == 1 -> shapes.extraLarge
        position == 0 -> androidx.compose.foundation.shape.RoundedCornerShape(
            topStart = 28.dp, topEnd = 28.dp, bottomStart = 4.dp, bottomEnd = 4.dp,
        )
        position == count - 1 -> androidx.compose.foundation.shape.RoundedCornerShape(
            topStart = 4.dp, topEnd = 4.dp, bottomStart = 28.dp, bottomEnd = 28.dp,
        )
        else -> shapes.extraSmall
    }
    val scheme = MaterialTheme.colorScheme
    val (iconContainer, iconContent) = when (position % 3) {
        0 -> scheme.primaryContainer to scheme.onPrimaryContainer
        1 -> scheme.secondaryContainer to scheme.onSecondaryContainer
        else -> scheme.tertiaryContainer to scheme.onTertiaryContainer
    }
    ListItem(
        headlineContent = {
            Text(
                text = name,
                style = MaterialTheme.typography.bodyLargeEmphasized,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        supportingContent = if (summary.isNotEmpty()) {
            {
                Text(
                    text = summary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = scheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        } else {
            null
        },
        leadingContent = {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(shapes.medium)
                    .background(iconContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Md3Icons.Symbol.Wlan.toImageVector(),
                    contentDescription = null,
                    tint = iconContent,
                    modifier = Modifier.size(22.dp),
                )
            }
        },
        trailingContent = {
            Icon(
                imageVector = if (current) {
                    Md3Icons.Symbol.CheckCircle.toImageVector()
                } else {
                    Md3Icons.Symbol.ChevronForward.toImageVector()
                },
                contentDescription = null,
                tint = if (current) scheme.primary else scheme.onSurfaceVariant,
                modifier = Modifier.size(24.dp),
            )
        },
        colors = ListItemDefaults.colors(
            containerColor = scheme.surfaceContainerHigh,
            headlineColor = scheme.onSurface,
            supportingColor = scheme.onSurfaceVariant,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .clickable(onClick = onClick),
    )
}
