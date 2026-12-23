package com.github.avbox.osc.ui.page

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.github.avbox.osc.bean.Movie
import com.github.avbox.osc.bean.MovieSort
import com.github.avbox.osc.ui.WindowSize
import com.github.avbox.osc.ui.components.FilterSheet
import com.github.avbox.osc.ui.components.MiuixChip
import com.github.avbox.osc.ui.components.OfficialPullToRefresh
import com.github.avbox.osc.ui.components.LoadState
import com.github.avbox.osc.ui.components.LoadStateBox
import com.github.avbox.osc.ui.components.VodCard
import com.github.avbox.osc.ui.components.VodCardStyle
import com.github.avbox.osc.ui.components.motionEffectsSpec
import com.github.avbox.osc.ui.components.mouseDragScroll
import com.github.avbox.osc.ui.uniqueLazyKeys
import com.github.avbox.shared.ui.resources.*
import kotlinx.coroutines.flow.first
import org.jetbrains.compose.resources.stringResource
import top.yukonga.miuix.kmp.basic.CircularProgressIndicator
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.TabRowDefaults
import top.yukonga.miuix.kmp.basic.TabRow
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.*
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter
import com.github.avbox.osc.ui.components.LoadStateActionButton

private val HomeTabWheelStep = 64.dp

private val HomeFilterChipSpacing = 8.dp

private val HomeFilterChipFitSlack = 2.dp

// 官方 Button InsideMargin 水平档（MiuixChip 本体），等宽判定按此算。
private val HomeFilterChipPadding = 16.dp

private val HomeFilterChipEqualWidthMaxWidth = 600.dp

private val HomeGridItemSpacing = 16.dp

private val HomeGridContentTopPadding = 16.dp





fun shouldPrefetchNextPage(
    lastVisibleIndex: Int,
    totalItemsCount: Int,
    columns: Int,
): Boolean = totalItemsCount > 0 && lastVisibleIndex >= totalItemsCount - 1 - columns

@Composable
fun HomeGridLayout(
    modifier: Modifier = Modifier,
    sorts: List<MovieSort.SortData>,
    partitions: List<HomePartitionUi>,
    activeSortId: String?,
    sortLoadFailed: Boolean,
    sourceKey: String?,
    topPadding: Dp,
    contentPadding: PaddingValues,
    onCardClick: (Movie.Video) -> Unit,
    onCardLongClick: (Movie.Video) -> Unit,
    onSelectSort: (String) -> Unit,
    onApplyFilter: (String, Map<String, String>) -> Unit,
    onRetrySort: () -> Unit,
    onRetryPartition: (String) -> Unit,
    onLoadMore: (String) -> Unit,
    pullRefreshing: Boolean = false,
    onPullRefresh: (() -> Unit)? = null,
    gridStates: MutableMap<String, LazyGridState>? = null,
) {
    val selectedSortId = activeSortId.orEmpty()
    var filterOpen by remember { mutableStateOf(false) }
    val fallbackGridStates = remember(sourceKey) { mutableMapOf<String, LazyGridState>() }
    val resolvedGridStates = gridStates ?: fallbackGridStates

    val partition = partitions.firstOrNull { it.sort.id == selectedSortId }
    val sort = partition?.sort ?: sorts.firstOrNull { it.id == selectedSortId }
    val navStart = contentPadding.calculateStartPadding(LocalLayoutDirection.current)

    val pullEnabled = onPullRefresh != null

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = topPadding),
        ) {
            HomeSortTabRow(
                sorts = sorts,
                selectedId = selectedSortId,
                onSelect = onSelectSort,
                showFilter = sort?.filters?.isNotEmpty() == true,
                onFilter = { filterOpen = true },
                startInset = navStart,
            )
            Crossfade(
                targetState = selectedSortId,
                animationSpec = motionEffectsSpec<Float>(),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                label = "homeGridTab",
            ) { tabId ->
            val tabPartition = partitions.firstOrNull { it.sort.id == tabId }
            val tabSort = tabPartition?.sort ?: sorts.firstOrNull { it.id == tabId }
            val tabGridState = resolvedGridStates.getOrPut(tabId) { LazyGridState() }
            val partitionVideos = tabPartition?.videos.orEmpty()
            val videoKeys = remember(partitionVideos) { partitionVideos.uniqueLazyKeys { it.id.orEmpty() } }
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val gridColumns = WindowSize.gridColumns(
                availableWidthDp = (maxWidth - 24.dp - navStart).value.toInt(),
                minColumns = 3,
            )
            OfficialPullToRefresh(
                isRefreshing = pullRefreshing,
                onRefresh = { onPullRefresh?.invoke() },
                enabled = pullEnabled,
                // 顶端钳制：下拉不推网格、不露空档（同横版首页）。
                clampContent = true,
                modifier = Modifier.fillMaxSize(),
            ) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(gridColumns),
                state = tabGridState,
                overscrollEffect = null,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 12.dp + navStart,
                    end = 12.dp,
                    top = HomeGridContentTopPadding,
                    bottom = 88.dp + contentPadding.calculateBottomPadding(),
                ),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(HomeGridItemSpacing),
            ) {
                if (tabSort != null && tabSort.filters.isNotEmpty()) {
                    item(key = "chips_${tabSort.id}_${tabSort.filterSelect.hashCode()}", span = { GridItemSpan(maxLineSpan) }) {
                        Box(
                            modifier = Modifier.padding(
                                top = (HomeGridItemSpacing - HomeGridContentTopPadding).coerceAtLeast(0.dp),
                            ),
                        ) {
                            HomeFilterChipsRow(sort = tabSort) { selection ->
                                onApplyFilter(tabId, selection)
                            }
                        }
                    }
                }
                when (tabPartition?.state) {
                    null -> if (sorts.isEmpty()) {
                        item(key = "no_sort", span = { GridItemSpan(maxLineSpan) }) {
                            if (sortLoadFailed) {
                                LoadStateBox(
                                    state = LoadState.Error(),
                                    emptyText = "",
                                    errorText = stringResource(Res.string.common_load_failed_network),
                                    retryText = stringResource(Res.string.common_retry),
                                    errorIcon = MiuixIcons.Symbol.Error1,
                                    onRetry = onRetrySort,
                                    modifier = Modifier.fillMaxWidth().padding(top = 48.dp),
                                )
                            } else {
                                HomeGridHint(text = stringResource(Res.string.common_empty_content))
                            }
                        }
                    } else {
                        item(key = "loading_$tabId", span = { GridItemSpan(maxLineSpan) }) {
                            // 官方无骨架屏：LoadStateBox 加载态整行占位。
                            LoadStateBox(
                                state = LoadState.Loading,
                                emptyText = "",
                                errorText = "",
                                retryText = "",
                                modifier = Modifier.fillMaxWidth().padding(top = 48.dp),
                            )
                        }
                    }

                    HomePartitionState.Idle, HomePartitionState.Loading -> item(key = "loading_$tabId", span = { GridItemSpan(maxLineSpan) }) {
                            // 官方无骨架屏：LoadStateBox 加载态整行占位。
                            LoadStateBox(
                                state = LoadState.Loading,
                                emptyText = "",
                                errorText = "",
                                retryText = "",
                                modifier = Modifier.fillMaxWidth().padding(top = 48.dp),
                            )
                        }

                    HomePartitionState.Empty -> item(
                        key = "empty_$tabId",
                        span = { GridItemSpan(maxLineSpan) },
                    ) {
                        HomeGridHint(text = stringResource(Res.string.common_empty_content))
                    }

                    HomePartitionState.Error -> item(
                        key = "error_$tabId",
                        span = { GridItemSpan(maxLineSpan) },
                    ) {
                        LoadStateBox(
                            state = LoadState.Error(),
                            emptyText = "",
                            errorText = stringResource(Res.string.common_load_failed_network),
                            retryText = stringResource(Res.string.common_retry),
                            errorIcon = MiuixIcons.Symbol.Error1,
                            onRetry = { onRetryPartition(tabId) },
                            modifier = Modifier.fillMaxWidth().padding(top = 48.dp),
                        )
                    }

                    HomePartitionState.Ready -> {
                        val videos = tabPartition.videos
                        itemsIndexed(
                            videos,
                            key = { index, _ -> videoKeys.getOrElse(index) { "__idx_$index" } },
                        ) { _, video ->
                            VodCard(
                                video = video,
                                onClick = { onCardClick(video) },
                                onLongClick = { onCardLongClick(video) },
                                style = VodCardStyle.Stacked,
                                showRatingBadges = true,
                            )
                        }
                        item(key = "more_$tabId", span = { GridItemSpan(maxLineSpan) }) {
                            LaunchedEffect(videos.size) {
                                if (tabPartition.hasMore) onLoadMore(tabId)
                            }
                            Box(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = stringResource(
                    if (tabPartition.hasMore) Res.string.common_loading_more else Res.string.common_no_more,
                ),
                                    style = MiuixTheme.textStyles.footnote2,
                                    color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
                                )
                            }
                        }
                    }
                }
            }
            }
            if (tabPartition?.state == HomePartitionState.Ready) {
                LaunchedEffect(tabGridState, tabId, tabPartition.videos.size) {
                    snapshotFlow { tabGridState.layoutInfo }
                        .first { info ->
                            val last = info.visibleItemsInfo.lastOrNull()?.index ?: return@first false
                            shouldPrefetchNextPage(last, info.totalItemsCount, gridColumns)
                        }
                    onLoadMore(tabId)
                }
            }
            }
            }
        }
    }

    if (filterOpen) {
        sort?.let {
            FilterSheet(
                sort = it,
                onDismiss = { filterOpen = false },
                onConfirm = { selection -> onApplyFilter(selectedSortId, selection) },
            )
        }
    }
}

@Composable
private fun HomeGridHint(text: String, onRetry: (() -> Unit)? = null) {
    LoadStateBox(
        state = LoadState.Empty,
        emptyText = text,
        errorText = "",
        retryText = stringResource(Res.string.common_retry),
        emptyAction = onRetry?.let { retry ->
            {
                LoadStateActionButton(
                    text = stringResource(Res.string.common_retry),
                    onClick = retry,
                )
            }
        },
        modifier = Modifier.fillMaxWidth().padding(top = 48.dp),
    )
}

@Composable
private fun HomeSortTabRow(
    sorts: List<MovieSort.SortData>,
    selectedId: String,
    onSelect: (String) -> Unit,
    showFilter: Boolean,
    onFilter: () -> Unit,
    startInset: Dp,
) {
    if (sorts.isEmpty()) {
        // 空态占位与有分段时同高（官方 TabRowHeight 42 + 上距 6），
        // 内容不跳位。
        Spacer(
            modifier = Modifier
                .fillMaxWidth()
                .height(TabRowDefaults.TabRowHeight + 6.dp),
        )
        return
    }
    val selectedIndex = sorts.indexOfFirst { it.id == selectedId }.coerceAtLeast(0)
    val tabListState = rememberLazyListState()
    // 页面底分段照 example TabRowSection：页面灰底用官方
    // TabRow（高 TabRowHeight 42dp，rc06 basic/TabRow.kt），
    // TabRowWithContour 只用于白卡内描边轨道；无自创分隔线。
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = startInset, top = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TabRow(
            tabs = sorts.map { it.name ?: "" },
            selectedTabIndex = selectedIndex,
            onTabSelected = { index -> onSelect(sorts[index].id.orEmpty()) },
            modifier = Modifier
                .weight(1f)
                .padding(start = 12.dp)
                .horizontalWheelScroll(tabListState)
                .mouseDragScroll(tabListState),
            listState = tabListState,
            // 分段全改胶囊圆角（半径 = 官方高度一半，用户拍板值，
            // 非官方默认圆角）。
            cornerRadius = TabRowDefaults.TabRowHeight / 2,
        )
        if (showFilter) {
            IconButton(
                onClick = onFilter,
                minWidth = 40.dp,
                minHeight = 40.dp,
                cornerRadius = 20.dp,
            ) {
                Icon(
                    painter = rememberSymbolPainter(MiuixIcons.Symbol.Filter),
                    contentDescription = stringResource(Res.string.common_filter),
                    tint = MiuixTheme.colorScheme.onSurfaceContainerVariant,
                                    )
            }
        }
        Spacer(Modifier.width(12.dp))
    }
}

private fun Modifier.horizontalWheelScroll(state: LazyListState): Modifier = pointerInput(state) {
    awaitPointerEventScope {
        while (true) {
            val event = awaitPointerEvent(PointerEventPass.Initial)
            if (event.type != PointerEventType.Scroll) continue
            val change = event.changes.firstOrNull() ?: continue
            val delta = change.scrollDelta
            if (delta.x != 0f || delta.y == 0f) continue
            state.dispatchRawDelta(delta.y * HomeTabWheelStep.toPx())
            change.consume()
        }
    }
}

@Composable
private fun HomeFilterChipsRow(sort: MovieSort.SortData, onPick: (Map<String, String>) -> Unit) {
    val filter = sort.filters.firstOrNull() ?: return
    val entries = remember(filter) { filter.values.orEmpty().entries.toList() }
    val selectedKey = sort.filterSelect[filter.key]
    // chip 文字走官方 button 字阶（MiuixChip 本体），测宽同阶。
    val style = MiuixTheme.textStyles.button
    val density = LocalDensity.current
    val measurer = rememberTextMeasurer()

    fun pick(entry: Map.Entry<String, String>) {
        val next = HashMap(sort.filterSelect)
        if (selectedKey == entry.key) {
            next.remove(filter.key)
        } else {
            next[filter.key] = entry.key
        }
        onPick(next)
    }

    val neededWidth = remember(entries, measurer, density, style) {
        entries.fold(0.dp) { acc, entry ->
            acc + with(density) { measurer.measure(entry.value, style).size.width.toDp() } +
                HomeFilterChipPadding * 2 + HomeFilterChipSpacing
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        if (maxWidth <= HomeFilterChipEqualWidthMaxWidth &&
            neededWidth - HomeFilterChipSpacing + HomeFilterChipFitSlack <= maxWidth
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(HomeFilterChipSpacing),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                entries.forEach { entry ->
                    HomeFilterChip(
                        text = entry.value,
                        selected = selectedKey == entry.key,
                        onClick = { pick(entry) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        } else {
            val chipState = rememberLazyListState()
            LazyRow(
                state = chipState,
                modifier = Modifier
                    .fillMaxWidth()
                    .mouseDragScroll(chipState),
                horizontalArrangement = Arrangement.spacedBy(HomeFilterChipSpacing),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                items(entries, key = { it.key }) { entry ->
                    HomeFilterChip(
                        text = entry.value,
                        selected = selectedKey == entry.key,
                        onClick = { pick(entry) },
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeFilterChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // 与筛选/Weekday/历史同一套（见 MiuixChip）：官方 Button
    // 本体，选中 buttonColorsPrimary、未选中 buttonColors 默认。
    MiuixChip(
        label = text,
        selected = selected,
        onClick = onClick,
        modifier = modifier,
    )
}
