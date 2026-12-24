package com.github.avbox.osc.ui.page

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.github.avbox.osc.bean.TmdbPosterCache
import com.github.avbox.osc.ui.WindowSize
import com.github.avbox.osc.ui.components.AppTopBarScaffold
import com.github.avbox.osc.ui.components.LoadState
import com.github.avbox.osc.ui.components.LoadStateBox
import com.github.avbox.osc.ui.components.LoadStateOverlay
import com.github.avbox.osc.ui.components.LoadStateOverlayData
import com.github.avbox.osc.ui.components.RowListSkeleton
import com.github.avbox.osc.ui.components.ProvideTmdbPosterLookup
import com.github.avbox.osc.ui.components.WeekdayChip
import com.github.avbox.osc.ui.components.WeekdayRes
import com.github.avbox.osc.ui.components.motionEffectsSpec
import com.github.avbox.osc.ui.components.motionSpatialSpec
import com.github.avbox.osc.ui.platform.PlatformBackHandler
import com.github.avbox.osc.ui.uniqueLazyKeys
import com.github.avbox.osc.util.VodKeys
import com.github.avbox.shared.ui.resources.*
import org.jetbrains.compose.resources.stringResource
import com.github.avbox.osc.ui.md3.SmallTitle
import com.github.avbox.osc.ui.md3.Md3Icons
import com.github.avbox.osc.ui.components.LoadStateActionButton
import com.github.avbox.osc.ui.components.OfficialPullToRefresh

@Composable
fun FollowingPage(
    items: List<FollowEntry>,
    loading: Boolean,
    today: Int,
    selectedDay: Int?,
    editMode: Boolean,
    selected: Set<Int>,
    episodeTotals: Map<String, Int>,
    playedPercents: Map<String, Int>,
    traktSchedule: Map<String, TraktScheduleUi> = emptyMap(),
    contentPadding: PaddingValues = PaddingValues(0.dp),
    tmdbLookup: TmdbPosterCache? = null,
    loadError: Boolean = false,
    onRetryLoad: () -> Unit = {},
    onRefresh: () -> Unit = onRetryLoad,
    onSelectDay: (Int?) -> Unit,
    onEnterEdit: (Int?) -> Unit,
    onExitEdit: () -> Unit,
    onToggleSelected: (Int) -> Unit,
    onPruneSelection: (Set<Int>) -> Unit,
    onSetWatched: (Int, Boolean) -> Unit,
    onDeleteSelected: () -> Unit,
    onDeleteItem: (Int) -> Unit,
    onClearAll: () -> Unit,
    onOpenItem: (FollowRowModel) -> Unit,
) {
    val navStart = contentPadding.calculateStartPadding(LocalLayoutDirection.current)
    val navBottom = contentPadding.calculateBottomPadding()
    val effectsSpec = motionEffectsSpec<Float>()
    val spatialSpec = motionSpatialSpec<Float>()
    val placementSpec = motionSpatialSpec<IntOffset>()

    val listState = rememberLazyGridState()
    var deleteDialog by remember { mutableStateOf(false) }
    var singleDelete by remember { mutableStateOf<FollowRowModel?>(null) }
    var clearDialog by remember { mutableStateOf(false) }

    val follows = remember(items) { items.map { it.follow } }
    val visible = remember(items, selectedDay) { FollowListRules.visible(items, selectedDay) }
    val dayLabels = WeekdayRes.map { stringResource(it) }

    val followingOverlay = when {
        loadError && items.isEmpty() -> LoadStateOverlayData(state = LoadState.Error())
        loading -> LoadStateOverlayData(state = LoadState.Loading)
        items.isEmpty() -> LoadStateOverlayData(
            state = LoadState.Empty,
            emptyText = stringResource(Res.string.following_empty),
            emptyIcon = Md3Icons.Symbol.Starred,
        )

        else -> null
    }

    PlatformBackHandler(enabled = editMode) { onExitEdit() }
    LaunchedEffect(follows) { onPruneSelection(follows.map { it.id }.toSet()) }
    LaunchedEffect(selectedDay) { if (visible.isNotEmpty()) listState.scrollToItem(0) }

    AppTopBarScaffold(
        topBarStartInset = navStart,
        largeTitle = stringResource(Res.string.tab_following),
        actions = {
            AnimatedContent(
                targetState = editMode,
                transitionSpec = {
                    (fadeIn(animationSpec = effectsSpec) +
                        scaleIn(initialScale = 0.8f, animationSpec = spatialSpec))
                        .togetherWith(fadeOut(animationSpec = effectsSpec))
                },
                label = "followingTopAction",
            ) { managing ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (managing) {
                        ManageActionIcon(
                            icon = Md3Icons.Symbol.Ok,
                            contentDescription = stringResource(Res.string.common_done),
                            onClick = { onExitEdit() },
                        )
                        ManageActionIcon(
                            icon = Md3Icons.Symbol.Delete,
                            contentDescription = stringResource(Res.string.common_delete_selected),
                            enabled = selected.isNotEmpty(),
                            onClick = { deleteDialog = true },
                        )
                    } else if (items.isNotEmpty()) {
                        ManageActionIcon(
                            icon = Md3Icons.Symbol.Edit,
                            contentDescription = stringResource(Res.string.common_edit),
                            onClick = { onEnterEdit(null) },
                        )
                        ManageActionIcon(
                            icon = Md3Icons.Symbol.Delete,
                            contentDescription = stringResource(Res.string.following_clear),
                            onClick = { clearDialog = true },
                        )
                    }
                }
            }
        },
        // 星期条钉顶栏下（官方 bottomContent，example tonal page
        // 次行同款 padding top6/bottom12；navStart 已由
        // topBarStartInset 承担，行内只留页边距 12）。
        bottomContent = {
            if (items.isNotEmpty()) {
                WeekdayFilterBar(
                    items = items,
                    selectedDay = selectedDay,
                    onSelectDay = onSelectDay,
                )
            }
        },
    ) { topPad, _ ->
        // 星期条已迁入顶栏 bottomContent（M10），topPad 含其高
        // （空列表时 bottomContent 为空、topPad 随之收起）。
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = topPad),
        ) {
            if (items.isNotEmpty()) {
                val currentDay = selectedDay
                // 分组标题官方 SmallTitle（subtitle Bold/onBackgroundVariant，
                // 默认 insideMargin 28x8 = 页边距12+卡内距16 文字列）。
                SmallTitle(
                    text = if (currentDay == null) {
                        stringResource(Res.string.following_section_week, visible.size)
                    } else {
                        stringResource(Res.string.following_section_day, dayLabels[currentDay], visible.size)
                    },
                    modifier = Modifier.padding(start = navStart),
                )
            }
            when {
                loading -> Box(modifier = Modifier.fillMaxSize())

                items.isEmpty() -> Box(modifier = Modifier.fillMaxSize())

                visible.isEmpty() -> LoadStateBox(
                    state = LoadState.Empty,
                    emptyText = stringResource(Res.string.following_day_empty),
                    errorText = "",
                    retryText = "",
                    emptyAction = {
                        LoadStateActionButton(
                            text = stringResource(Res.string.following_view_week),
                            onClick = { onSelectDay(null) },
                        )
                    },
                    modifier = Modifier.fillMaxSize(),
                )

                else -> BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val columns = WindowSize.rowColumns((maxWidth - 32.dp - navStart).value.toInt(), 3)
                    val itemKeys = remember(visible) { visible.uniqueLazyKeys { it.follow.id.toString() } }
                    val body: @Composable () -> Unit = {
                        LazyVerticalGrid(
                            state = listState,
                            columns = GridCells.Fixed(columns),
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(
                                start = 16.dp + navStart,
                                end = 16.dp,
                                top = 8.dp,
                                bottom = 16.dp + navBottom,
                            ),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            itemsIndexed(visible, key = { index, _ -> itemKeys.getOrElse(index) { "__idx_$index" } }) { _, entry ->
                                val follow = entry.follow
                                FollowRow(
                                    follow = follow,
                                    history = entry.history,
                                    totalEpisodes = episodeTotals[VodKeys.of(follow.sourceKey, follow.vodId)],
                                    traktSchedule = traktSchedule[VodKeys.of(follow.sourceKey, follow.vodId)],
                                    playedPercent = playedPercents[VodKeys.of(follow.sourceKey, follow.vodId)],
                                    watched = FollowListRules.isWatched(entry, selectedDay),
                                    editMode = editMode,
                                    selected = follow.id in selected,
                                    selectedDay = selectedDay,
                                    today = today,
                                    modifier = Modifier.animateItem(
                                        fadeInSpec = effectsSpec,
                                        placementSpec = placementSpec,
                                        fadeOutSpec = effectsSpec,
                                    ),
                                    onClick = {
                                        if (editMode) {
                                            onToggleSelected(follow.id)
                                        } else {
                                            onOpenItem(follow)
                                        }
                                    },
                                    onLongClick = {
                                        if (editMode) onToggleSelected(follow.id) else singleDelete = follow
                                    },
                                    onWatchedChange = { onSetWatched(follow.id, it) },
                                )
                            }
                        }
                    }
                    // isRefreshing 恒 false 同搜索页：绑 loading 锁
                    // 滚动且与覆盖层圆环重复，进度只留覆盖层一处。
                    OfficialPullToRefresh(
                        isRefreshing = loading && items.isNotEmpty(),
                        onRefresh = onRefresh,
                        enabled = !editMode,
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        if (tmdbLookup != null) {
                            ProvideTmdbPosterLookup(tmdbLookup) { body() }
                        } else {
                            body()
                        }
                    }
                }
            }
        }
        LoadStateOverlay(
            data = followingOverlay,
            modifier = Modifier.fillMaxSize(),
            errorText = stringResource(Res.string.common_load_failed_network),
            retryText = stringResource(Res.string.common_retry),
            onRetry = onRetryLoad,
            loadingContent = { RowListSkeleton(modifier = Modifier.fillMaxSize()) },
        )
    }

    if (deleteDialog) {
        ConfirmDeleteDialog(
            title = stringResource(Res.string.common_delete_selected),
            text = stringResource(Res.string.following_delete_selected_message, selected.size),
            onConfirm = {
                onDeleteSelected()
                deleteDialog = false
            },
            onDismiss = { deleteDialog = false },
        )
    }

    val removing = singleDelete
    if (removing != null) {
        ConfirmDeleteDialog(
            title = stringResource(Res.string.common_delete),
            text = stringResource(Res.string.following_remove_message, removing.name.orEmpty()),
            onConfirm = {
                onDeleteItem(removing.id)
                singleDelete = null
            },
            onDismiss = { singleDelete = null },
        )
    }

    if (clearDialog) {
        ConfirmDeleteDialog(
            title = stringResource(Res.string.following_clear),
            text = stringResource(Res.string.following_clear_message),
            onConfirm = {
                onClearAll()
                clearDialog = false
            },
            onDismiss = { clearDialog = false },
        )
    }
}

@Composable
private fun WeekdayFilterBar(
    items: List<FollowEntry>,
    selectedDay: Int?,
    onSelectDay: (Int?) -> Unit,
) {
    val counts = remember(items) { FollowListRules.dayCounts(items) }
    val labels = WeekdayRes.map { stringResource(it) }
    // WeekdayChip 内预留徽章位 top/end 8：顶距收 0、格距
    // 收 4（+格内 end 8 = 视觉 12），总高与改前一致。
    Row(
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 8.dp, top = 0.dp, bottom = 12.dp),
    ) {
        WeekdayChip(
            label = stringResource(Res.string.following_week),
            selected = selectedDay == null,
            onClick = { onSelectDay(null) },
            modifier = Modifier.weight(1f),
            compact = true,
        )
        labels.forEachIndexed { index, label ->
            WeekdayChip(
                label = label,
                selected = selectedDay == index,
                badgeCount = counts[index] ?: 0,
                onClick = { onSelectDay(index) },
                modifier = Modifier.weight(1f),
                compact = true,
            )
        }
    }
}
