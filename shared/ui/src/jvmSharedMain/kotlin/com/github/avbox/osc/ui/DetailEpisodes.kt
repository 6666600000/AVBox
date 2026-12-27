package com.github.avbox.osc.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed as gridItemsIndexed
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.shape.CircleShape
import coil3.compose.AsyncImage
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.github.avbox.osc.bean.TmdbEpisode
import com.github.avbox.osc.ui.components.animateScrollToItemWithMotion
import com.github.avbox.osc.ui.md3host.Md3Motion
import com.github.avbox.osc.bean.VodInfo
import com.github.avbox.osc.ui.components.AVBoxBottomSheet
import com.github.avbox.osc.ui.components.LocalSheetDismiss
import com.github.avbox.osc.ui.components.Md3Chip
import com.github.avbox.osc.ui.components.md3ChipHeightDp
import com.github.avbox.osc.ui.components.motionSpatialSpec
import com.github.avbox.osc.ui.components.mouseDragScroll
import com.github.avbox.osc.ui.md3.Md3Icons
import com.github.avbox.osc.ui.md3.Md3Spacing
import com.github.avbox.osc.ui.md3.Md3Theme
import com.github.avbox.osc.ui.md3.toImageVector
import com.github.avbox.osc.ui.platform.PlatformToast
import com.github.avbox.osc.ui.platform.screenHeightDp
import com.github.avbox.osc.util.EpisodeMatcher
import com.github.avbox.osc.util.TmdbImages
import com.github.avbox.shared.ui.resources.*
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * 选集（纯规范版批 3，屏 17）：组头（选集 + 范围
 * chevron 进全部选集抽屉）+ 工具行（TMDB/原始切换、
 * 定位当前集、正倒序、全部）+ 选集横滑：TMDB 模式
 * 且有单集剧照时恢复原沉浸版 160×90 剧照卡（偏差
 * 第 19 条裁决）；无剧照整组回退连接按钮组数字钮
 * （当前集胶囊 + play 图标，官方 ToggleButton），
 * 不填整剧封面、不用原名卡。全部选集抽屉网格不变。
 * 颜色/字阶/间距只读主题角色与 Md3Spacing，跟随浅深。
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun EpisodeRow(
    state: DetailUiState,
    host: DetailHost,
    info: VodInfo,
    episodes: List<VodInfo.VodSeries>,
    playIndex: Int,
    currentFlag: String?,
) {
    val listState = rememberLazyListState()
    var prevReverseSort by remember { mutableStateOf(info.reverseSort) }
    var prevEpisodes by remember { mutableStateOf<List<VodInfo.VodSeries>?>(null) }
    var tmdbMode by remember { mutableStateOf(true) }
    val scope = rememberCoroutineScope()
    val seasonHint = remember(info.name, currentFlag) {
        host.seasonHintFor(info.name, currentFlag)
    }
    val episodeNumbers = remember(episodes, info.reverseSort) {
        episodes.map { EpisodeMatcher.extractEpisodeNumber(it.name) }
    }
    val episodeMeta = rememberEpisodeMeta(
        state,
        host,
        info.name,
        info.en,
        info.year,
        episodes.size,
        seasonHint,
        episodeNumbers,
        info.reverseSort,
    )
    LaunchedEffect(playIndex, currentFlag, episodes.size, info.reverseSort) {
        if (episodes.isEmpty()) return@LaunchedEffect
        snapshotFlow { listState.layoutInfo.totalItemsCount }.first { it > 0 }
        val listReplaced = prevEpisodes !== episodes
        prevEpisodes = episodes
        val reverseChanged = info.reverseSort != prevReverseSort
        prevReverseSort = info.reverseSort
        if (reverseChanged && !listReplaced) return@LaunchedEffect
        if (playIndex >= 0) listState.scrollToItem(minOf(playIndex, episodes.size - 1))
    }
    val tmdbModeText = stringResource(Res.string.detail_episode_tmdb_mode)
    val originalModeText = stringResource(Res.string.detail_episode_original_mode)
    val showStills = episodeStillsVisible(tmdbMode, episodeMeta)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = Md3Spacing.xl),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Md3Spacing.pageMargin),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(Res.string.detail_episodes),
                style = MaterialTheme.typography.titleLargeEmphasized,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
            )
            TextButton(onClick = { host.onEpisodeSheetOpen() }) {
                Text(
                    text = "1–${episodes.size}",
                    style = MaterialTheme.typography.labelLargeEmphasized,
                )
                Icon(
                    imageVector = Md3Icons.Symbol.ChevronForward.toImageVector(),
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Md3Spacing.pageMargin),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = {
                tmdbMode = !tmdbMode
                PlatformToast.show(if (tmdbMode) tmdbModeText else originalModeText)
            }) {
                Icon(
                    painter = painterResource(Res.drawable.ic_detail_sparkles),
                    contentDescription = stringResource(Res.string.detail_episode_tmdb_mode),
                    tint = if (tmdbMode) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    modifier = Modifier.size(24.dp),
                )
            }
            IconButton(onClick = {
                if (playIndex in episodes.indices) {
                    scope.launch { listState.animateScrollToItemWithMotion(playIndex) }
                }
            }) {
                Icon(
                    painter = painterResource(Res.drawable.ic_detail_crosshair),
                    contentDescription = stringResource(Res.string.detail_jump_episode),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(24.dp),
                )
            }
            Spacer(Modifier.weight(1f))
            TextButton(onClick = { host.onToggleReverse() }) {
                Icon(
                    imageVector = Md3Icons.Symbol.Sort1.toImageVector(),
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(Md3Spacing.xs))
                Text(
                    text = stringResource(
                        if (info.reverseSort) {
                            Res.string.detail_order_asc
                        } else {
                            Res.string.detail_order_desc
                        },
                    ),
                    style = MaterialTheme.typography.labelLargeEmphasized,
                )
            }
            TextButton(onClick = { host.onEpisodeSheetOpen() }) {
                Icon(
                    imageVector = Md3Icons.Symbol.GridView.toImageVector(),
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(Md3Spacing.xs))
                Text(
                    text = stringResource(Res.string.common_all),
                    style = MaterialTheme.typography.labelLargeEmphasized,
                )
            }
        }
        LazyRow(
            state = listState,
            modifier = Modifier
                .mouseDragScroll(listState)
                .padding(top = Md3Spacing.sm),
            contentPadding = PaddingValues(horizontal = Md3Spacing.pageMargin),
            horizontalArrangement = Arrangement.spacedBy(
                if (showStills) Md3Spacing.cardGap
                else ButtonGroupDefaults.ConnectedSpaceBetween,
            ),
        ) {
            itemsIndexed(
                episodes,
                key = { i, ep -> i.toString() + "_" + ep.name.orEmpty() },
            ) { index, ep ->
                val originalName = ep.name?.takeIf { it.isNotBlank() }
                    ?: (index + 1).toString()
                val meta = episodeMeta?.getOrNull(index)
                val label = if (tmdbMode) {
                    meta?.name?.takeIf { it.isNotBlank() } ?: originalName
                } else {
                    originalName
                }
                if (showStills) {
                    EpisodeStillCard(
                        title = label,
                        episodeNumber = episodeNumbers.getOrNull(index)
                            ?.takeIf { it > 0 } ?: (index + 1),
                        showBadge = episodes.size > 1,
                        stillPath = meta?.stillPath.orEmpty(),
                        selected = index == playIndex,
                        onClick = { host.onEpisodeClick(index) },
                    )
                } else {
                    DetailEpisodeToggleButton(
                        label = label,
                        selected = index == playIndex,
                        position = index,
                        count = episodes.size,
                        onClick = { host.onEpisodeClick(index) },
                        modifier = Modifier.widthIn(min = 56.dp, max = 176.dp),
                    )
                }
            }
        }
    }
}

/**
 * 剧照卡整组开关（第 19 条）：TMDB 模式且任一集有
 * 单集剧照才整组切卡；无剧照整组回退连接组数字钮。
 * 组内个别集缺剧照只留占位底，不填整剧封面。
 */
internal fun episodeStillsVisible(
    tmdbMode: Boolean,
    episodeMeta: List<TmdbEpisode>?,
): Boolean = tmdbMode && episodeMeta?.any { it.stillPath.isNotBlank() } == true

/**
 * 原沉浸版剧照卡几何（批 3 删除前 ImmersiveEpisodeCard）：
 * 160dp 宽、16:9 图、圆角 shapes.small(8)、集号角标
 * 左上（选中 primary 底/onPrimary 字，未选中黑 72% 底
 * 白字）、选中 2dp primary 框画在图上 + 右下 18dp
 * 白色播放圆钮、卡下集名 14sp 一行省略。集名色适配
 * 浅深：选中 primary+加粗，未选中 onSurface（原恒白
 * 只适配恒深详情，纯规范版详情跟随主题故改角色色）。
 */
@Composable
private fun EpisodeStillCard(
    title: String,
    episodeNumber: Int,
    showBadge: Boolean,
    stillPath: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val cardShape = MaterialTheme.shapes.small
    // 选中过渡：框 alpha（effects）/角标底+字色/标题色
    // （effects）不硬切；播放圆钮 fade+scale 进出。
    val frameAlpha by animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        animationSpec = if (selected) {
            Md3Motion.defaultEffects()
        } else {
            Md3Motion.fastEffects()
        },
        label = "stillFrameAlpha",
    )
    val badgeContainer by animateColorAsState(
        targetValue = if (selected) {
            colors.primary
        } else {
            Color.Black.copy(alpha = 0.72f)
        },
        animationSpec = Md3Motion.defaultEffects(),
        label = "stillBadgeContainer",
    )
    val badgeContent by animateColorAsState(
        targetValue = if (selected) colors.onPrimary else Color.White,
        animationSpec = Md3Motion.defaultEffects(),
        label = "stillBadgeContent",
    )
    val titleColor by animateColorAsState(
        targetValue = if (selected) colors.primary else colors.onSurface,
        animationSpec = Md3Motion.defaultEffects(),
        label = "stillTitleColor",
    )
    Column(
        modifier = Modifier
            .width(EpisodeStillCardWidth)
            .clickable(onClick = onClick),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .clip(cardShape)
                .background(colors.surfaceContainerHigh),
        ) {
            if (stillPath.isNotBlank()) {
                AsyncImage(
                    model = TmdbImages.stillUrl(stillPath),
                    contentDescription = title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }
            if (showBadge) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(6.dp)
                        .defaultMinSize(minWidth = 19.dp, minHeight = 19.dp)
                        .clip(MaterialTheme.shapes.extraSmall)
                        .background(badgeContainer)
                        .padding(horizontal = Md3Spacing.xs),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = episodeNumber.toString(),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = badgeContent,
                        maxLines = 1,
                    )
                }
            }
            EpisodeStillPlayBadge(selected, Modifier.align(Alignment.BottomEnd))
            // 选中框必须画在剧照之上，否则被图片盖住；
            // 常驻组合以 alpha 过渡，取消选中淡出不硬切。
            if (frameAlpha > 0.01f) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .graphicsLayer { alpha = frameAlpha }
                        .border(2.dp, colors.primary, cardShape),
                )
            }
        }
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            color = titleColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 7.dp),
        )
    }
}

private val EpisodeStillCardWidth = 160.dp

@Composable
internal fun rememberEpisodeMeta(
    state: DetailUiState,
    host: DetailHost,
    name: String?,
    altName: String?,
    year: Int,
    episodeCount: Int,
    seasonHint: Int?,
    episodeNumbers: List<Int>,
    reversed: Boolean,
): List<TmdbEpisode>? {
    val enabled = !name.isNullOrBlank() && episodeCount > 0
    val sourceOrder = remember(episodeNumbers, reversed) {
        if (reversed) episodeNumbers.reversed() else episodeNumbers
    }
    val epoch by TmdbImages.configEpoch.collectAsState()
    LaunchedEffect(host, name, altName, year, episodeCount, seasonHint, sourceOrder, epoch) {
        host.ensureTmdbEpisodeMeta(name, altName, year, episodeCount, seasonHint, sourceOrder)
    }
    val meta = state.tmdbEpisodeMeta
    if (!enabled) return null
    return if (reversed) meta?.asReversed() else meta
}

@Composable
private fun EpisodeStillPlayBadge(selected: Boolean, modifier: Modifier) {
    Box(modifier = modifier) {
            AnimatedVisibility(
                visible = selected,
                enter = fadeIn(
                    animationSpec = Md3Motion.defaultEffects(),
                ) + scaleIn(
                    initialScale = 0.6f,
                    animationSpec = Md3Motion.defaultSpatial(),
                ),
                exit = fadeOut(
                    animationSpec = Md3Motion.fastEffects(),
                ) + scaleOut(
                    targetScale = 0.6f,
                    animationSpec = Md3Motion.fastSpatial(),
                ),
            ) {
                Box(
                    modifier = Modifier
                        .padding(7.dp)
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(Color.White),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Md3Icons.Symbol.Play.toImageVector(),
                        contentDescription = null,
                        tint = Color.Black,
                        modifier = Modifier
                            .offset(x = 1.dp)
                            .size(12.dp),
                    )
                }
            }
    }
}

@Composable
fun EpisodeSheet(state: DetailUiState, host: DetailHost, showQuality: Boolean) {
    if (!state.episodeSheetOpen) return
    val info = state.info ?: return
    val currentFlag = info.playFlag
    val episodes = info.seriesMap?.get(currentFlag).orEmpty()
    val playIndex = info.playIndex
    val qualityOptions = state.qualityOptions
    val qualitySelected = state.qualitySelected

    val groupCount = when {
        episodes.size > 400 -> 120
        episodes.size > 100 -> 60
        else -> 20
    }
    val groups = if (episodes.size > groupCount) {
        val result = ArrayList<String>()
        var i = 0
        while (i < episodes.size) {
            val end = minOf(i + groupCount, episodes.size)
            result.add("${i + 1} - $end")
            i += groupCount
        }
        result
    } else {
        emptyList()
    }
    // pagerState 上提到 header/content 共同作用域：画质/
    // 分组行走官方 headerBottomContent 槽（经宿主
    // headerContent 转发，固定标题区之下），网格留在正文。
    // 以 remember(keys) 重建 PagerState 保留原 key 重置
    // 语义（切线路/集数变化整表重置），但不把 key 包到
    // 宿主外——宿主请求 id 保持稳定，不重播入场动画。
    val initialIndex = playIndex.takeIf { it in episodes.indices } ?: 0
    val pagerState = remember(currentFlag, playIndex, episodes.size, info.reverseSort) {
        PagerState(
            currentPage = initialIndex / groupCount,
            pageCount = { groups.size.coerceAtLeast(1) },
        )
    }
    val pagerScope = rememberCoroutineScope()
    val pageAnimationSpec = motionSpatialSpec<Float>()
    // 选集抽屉跟随浅/深主题（批 3 删恒深包装；全屏播放
    // 时同口径，播放器 chrome 批 6 再对屏 18）。
    val fullscreenSheet = state.fullScreen
    AVBoxBottomSheet(
        onDismissRequest = { host.onEpisodeSheetDismiss() },
        rightInLandscape = fullscreenSheet,
        title = if (info.name.isNullOrEmpty()) {
                stringResource(Res.string.detail_episodes)
            } else {
                stringResource(Res.string.detail_episodes_of, info.name.orEmpty())
            },
        isScrollable = false,
        modifier = Modifier.heightIn(max = (screenHeightDp() * 0.9f).dp),
        headerContent = if ((showQuality && qualityOptions.size > 1) || groups.isNotEmpty()) {
            {
                key(currentFlag, playIndex, episodes.size, info.reverseSort) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    if (showQuality && qualityOptions.size > 1) {
                        val qualityState = rememberLazyListState()
                        val qualityKeys = remember(qualityOptions) { qualityOptions.uniqueLazyKeys { it } }
                        LazyRow(
                            state = qualityState,
                            modifier = Modifier.mouseDragScroll(qualityState),
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            itemsIndexed(
                                qualityOptions,
                                key = { index, _ -> qualityKeys.getOrElse(index) { "__idx_$index" } },
                            ) { index, option ->
                                Md3Chip(
                                    selected = index == qualitySelected,
                                    onClick = { host.onQualitySwitch(index) },
                                    label = option,
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                    if (groups.isNotEmpty()) {
                        val selectedGroup = pagerState.targetPage
                        val groupState = rememberLazyListState(initialFirstVisibleItemIndex = selectedGroup)
                        val groupKeys = remember(groups) { groups.uniqueLazyKeys { it } }
                        LaunchedEffect(selectedGroup) {
                            val layout = snapshotFlow { groupState.layoutInfo }
                                .first { it.totalItemsCount == groups.size }
                            val visible = layout.visibleItemsInfo.any {
                                it.index == selectedGroup && it.offset >= layout.viewportStartOffset &&
                                    it.offset + it.size <= layout.viewportEndOffset
                            }
                            if (!visible) groupState.animateScrollToItemWithMotion(selectedGroup)
                        }
                        LazyRow(
                            state = groupState,
                            modifier = Modifier.mouseDragScroll(groupState),
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            itemsIndexed(
                                groups,
                                key = { index, _ -> groupKeys.getOrElse(index) { "__idx_$index" } },
                            ) { index, label ->
                                Md3Chip(
                                    selected = index == selectedGroup,
                                    onClick = {
                                        pagerScope.launch {
                                            pagerState.animateScrollToPage(index, animationSpec = pageAnimationSpec)
                                        }
                                    },
                                    label = label,
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
                }
            }
        } else {
            null
        },
    ) {
        val dismissAnimated = LocalSheetDismiss.current
        val maxNameUnits = episodes.mapIndexed { index, ep ->
            episodeNameUnits(ep.name?.takeIf { it.isNotBlank() } ?: (index + 1).toString())
        }.maxOrNull() ?: 1f
        val columnUpperBound = 4
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                // fill=false：网格按行数收拢，长网格吃满上限滚动。
                .weight(1f, fill = false),
        ) {
            val fontSizeDp = with(LocalDensity.current) {
                Md3Theme.textStyles.body2.fontSize.toDp().value
            }
            val columnCount = episodeGridColumns(
                maxWidthDp = maxWidth.value,
                fontSizeDp = fontSizeDp,
                maxNameUnits = maxNameUnits,
                upperBound = columnUpperBound,
            )
            val episodeKeys = remember(episodes) { episodes.uniqueLazyKeys { it.name.orEmpty() } }
            // 底距只留内容档 16dp：宿主已加导航栏 inset，
            // 此处再加即双叠。
            val gridBottomPadding = EpisodeGridSidePadding
            // 网格内容高封顶：一页行数 × chip 实际高 + 行距
            // + 底距；集少时抽屉随之收拢，集多时仍由 0.9
            // 上限截断后网格内滚动。chip 实际高走
            // md3ChipHeightDp 统一口径（MD3 FilterChip 固定
            // 32dp）；列数估算的 body2 字号口径存量不变。
            val pageRows = ((minOf(episodes.size, groupCount) + columnCount - 1) / columnCount)
                .coerceAtLeast(1)
            val buttonFontSizeDp = with(LocalDensity.current) {
                Md3Theme.textStyles.button.fontSize.toDp().value
            }
            val chipHeight = md3ChipHeightDp(buttonFontSizeDp).dp
            val gridContentHeight = chipHeight * pageRows +
                EpisodeGridSpacing * (pageRows - 1) + gridBottomPadding
            HorizontalPager(
                state = pagerState,
                beyondViewportPageCount = 1,
                userScrollEnabled = groups.isNotEmpty(),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = gridContentHeight),
            ) { page ->
                val pageStart = page * groupCount
                val pageEpisodes = episodes.subList(pageStart, minOf(pageStart + groupCount, episodes.size))
                // 同 pagerState：keys 变化重建网格状态，
                // 保留原 key 整表重置语义。
                val gridState = remember(
                    currentFlag, playIndex, episodes.size, info.reverseSort, page,
                ) {
                    LazyGridState(
                        firstVisibleItemIndex = (initialIndex - pageStart)
                            .takeIf { it in pageEpisodes.indices } ?: 0,
                    )
                }
                LazyVerticalGrid(
                    state = gridState,
                    columns = GridCells.Fixed(columnCount),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = EpisodeGridSidePadding,
                        end = EpisodeGridSidePadding,
                        bottom = gridBottomPadding,
                    ),
                    horizontalArrangement = Arrangement.spacedBy(EpisodeGridSpacing),
                    verticalArrangement = Arrangement.spacedBy(EpisodeGridSpacing),
                ) {
                    gridItemsIndexed(
                        pageEpisodes,
                        key = { index, _ -> episodeKeys.getOrElse(pageStart + index) { "__idx_${pageStart + index}" } },
                    ) { pageIndex, ep ->
                        val index = pageStart + pageIndex
                        Md3Chip(
                            selected = index == playIndex,
                            onClick = {
                                host.onEpisodeClick(index)
                                dismissAnimated()
                            },
                            label = ep.name?.takeIf { it.isNotBlank() } ?: (index + 1).toString(),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        }
    }
}
internal val EpisodeGridSidePadding = 16.dp

internal val EpisodeGridSpacing = 8.dp

// chip 横内距单侧（官方 ButtonDefaults.InsideMargin
// 横距 16dp），总横距 = 单侧 ×2；旧口径靠 16+16 slack
// 凑齐总宽，口径脆弱，此处写明单侧语义，数值不变。
internal const val ChipHorizontalPaddingPerSideDp = 16f

private const val AsciiCharWidthUnits = 0.6

internal fun episodeNameUnits(name: String): Float =
    name.sumOf { if (it.code < 0x80) AsciiCharWidthUnits else 1.0 }.toFloat()

internal fun episodeGridColumns(
    maxWidthDp: Float,
    fontSizeDp: Float,
    maxNameUnits: Float,
    upperBound: Int,
): Int {
    if (upperBound <= 1) return 1
    val contentWidth = maxWidthDp - EpisodeGridSidePadding.value * 2
    val minCellWidth =
        fontSizeDp * maxNameUnits.coerceAtLeast(1f) + ChipHorizontalPaddingPerSideDp * 2
    var columns = 1
    while (columns < upperBound) {
        val next = columns + 1
        val needed = minCellWidth * next + EpisodeGridSpacing.value * (next - 1)
        if (needed > contentWidth) break
        columns = next
    }
    return columns
}
