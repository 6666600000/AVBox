package com.github.avbox.osc.ui.page

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.dp
import com.github.avbox.osc.bean.TmdbPosterCache
import com.github.avbox.osc.bean.VodInfo
import com.github.avbox.osc.ui.components.AppTopBarScaffold
import com.github.avbox.osc.ui.components.animateScrollToItemWithMotion
import com.github.avbox.osc.ui.components.LoadState
import com.github.avbox.osc.ui.components.LoadStateOverlay
import com.github.avbox.osc.ui.components.LoadStateOverlayData
import com.github.avbox.osc.ui.components.OfficialPullToRefresh
import com.github.avbox.osc.ui.components.ProvideTmdbPosterLookup
import com.github.avbox.osc.ui.components.RowListSkeleton
import com.github.avbox.osc.ui.components.fadeThroughTransition
import com.github.avbox.osc.ui.components.sharedAxisXTransition
import com.github.avbox.osc.ui.ConnectedSegmentGroup
import com.github.avbox.osc.ui.ConnectedSegmentOption
import com.github.avbox.osc.ui.FabMenuEntry
import com.github.avbox.osc.ui.RecordsFabMenu
import com.github.avbox.osc.ui.md3.Md3Icons
import com.github.avbox.osc.ui.md3.Md3Theme
import com.github.avbox.osc.ui.md3.Text
import com.github.avbox.osc.ui.md3.TextButton
import com.github.avbox.osc.ui.platform.AppSnackbar
import com.github.avbox.osc.ui.platform.PlatformBackHandler
import com.github.avbox.shared.ui.resources.*
import org.jetbrains.compose.resources.stringResource

private enum class RecordsMode {
    History,
    Collect,
    Following,
}

private sealed interface RecordsDialog {
    data object ClearHistory : RecordsDialog
    data object ClearCollect : RecordsDialog
    data object ClearFollowing : RecordsDialog
    data object DeleteSelectedHistory : RecordsDialog
    data object DeleteSelectedCollect : RecordsDialog
    data object DeleteSelectedFollowing : RecordsDialog
    data class DeleteHistoryItem(val item: VodInfo) : RecordsDialog
    data class DeleteCollectItem(val item: CollectRowModel) : RecordsDialog
    data class DeleteFollowingItem(val item: FollowRowModel) : RecordsDialog
}

@Immutable
data class RecordsUiState(
    val historyItems: List<VodInfo> = emptyList(),
    val historyIncognito: Boolean = false,
    val historyLoading: Boolean = true,
    val episodeTotals: Map<String, Int> = emptyMap(),
    val playedPercents: Map<String, Int> = emptyMap(),
    val historyPlacementAnim: Boolean = false,
    val historyEdit: Boolean = false,
    val historySelected: Set<String> = emptySet(),
    val collectItems: List<CollectRowModel> = emptyList(),
    val collectLoading: Boolean = true,
    val collectPlacementAnim: Boolean = false,
    val collectUnavailable: Set<String> = emptySet(),
    val collectColumns: Int = 3,
    val collectEdit: Boolean = false,
    val collectSelected: Set<Int> = emptySet(),
    val historyLoadError: Boolean = false,
    val collectLoadError: Boolean = false,
    // 追更段（原独立追剧 tab 合并入三段）。
    val showFollowing: Boolean = true,
    val followingItems: List<FollowEntry> = emptyList(),
    val followingLoading: Boolean = true,
    val followingToday: Int = 0,
    val followingSelectedDay: Int? = null,
    val followingEdit: Boolean = false,
    val followingSelected: Set<Int> = emptySet(),
    val followingEpisodeTotals: Map<String, Int> = emptyMap(),
    val followingPlayedPercents: Map<String, Int> = emptyMap(),
    val followingTraktSchedule: Map<String, TraktScheduleUi> = emptyMap(),
    val followingLoadError: Boolean = false,
)

@Immutable
data class RecordsUiActions(
    val exitEdit: () -> Unit,
    val enterHistoryEdit: () -> Unit,
    val enterCollectEdit: () -> Unit,
    val enterFollowingEdit: () -> Unit = {},
    val toggleHistorySelected: (String) -> Unit,
    val toggleCollectSelected: (Int) -> Unit,
    val toggleFollowingSelected: (Int) -> Unit = {},
    val selectAllHistory: () -> Unit = {},
    val selectAllCollect: () -> Unit = {},
    val selectAllFollowing: () -> Unit = {},
    val pruneHistorySelection: (Set<String>) -> Unit,
    val pruneCollectSelection: (Set<Int>) -> Unit,
    val pruneFollowingSelection: (Set<Int>) -> Unit = {},
    val deleteHistoryItems: (List<VodInfo>) -> Unit,
    val deleteCollectItems: (List<CollectRowModel>) -> Unit,
    val deleteFollowingSelected: () -> Unit = {},
    val deleteFollowingItem: (Int) -> Unit = {},
    val clearHistory: () -> Unit,
    val clearCollect: () -> Unit,
    val clearFollowing: () -> Unit = {},
    val openHistoryItem: (VodInfo) -> Unit,
    val openCollectItem: (CollectRowModel) -> Unit,
    val openFollowingItem: (FollowRowModel) -> Unit = {},
    val selectFollowingDay: (Int?) -> Unit = {},
    val setFollowingWatched: (Int, Boolean) -> Unit = { _, _ -> },
    val retryHistoryLoad: () -> Unit = {},
    val retryCollectLoad: () -> Unit = {},
    val retryFollowingLoad: () -> Unit = {},
    val refreshFollowing: () -> Unit = {},
    val goHome: () -> Unit = {},
)

/**
 * 记录页统一档：顶栏只留标题「我的视频」（偏差第 25 条，
 * 编辑/清空走 FAB 菜单），吸顶缩 22，计数并入分段
 * （副标题删），记录/收藏/追更三段合并，编辑态顶栏
 * check+delete 与选中色操作条（已选/全选/删除）不变，
 * 删除走 MD3 Dialog。
 */
@Composable
fun RecordsPage(
    state: RecordsUiState,
    actions: RecordsUiActions,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    historyLookup: TmdbPosterCache? = null,
    collectLookup: TmdbPosterCache? = null,
    followingLookup: TmdbPosterCache? = null,
    scrollToTopSignal: Int = 0,
    // 本页为当前页时才注册 FAB 的 Snackbar 底部避让
    // （Pager 预载邻页不串扰，偏差第 35 条）。
    fabSnackbarAvoidance: Boolean = true,
) {
    val navStart = contentPadding.calculateStartPadding(LocalLayoutDirection.current)
    val navBottom = contentPadding.calculateBottomPadding()

    var mode by rememberSaveable { mutableStateOf(RecordsMode.History) }
    var dialog by remember { mutableStateOf<RecordsDialog?>(null) }
    var fabExpanded by rememberSaveable { mutableStateOf(false) }

    // 偏好设置关追更后三段收为两段，停在追更段时回记录段。
    LaunchedEffect(state.showFollowing) {
        if (!state.showFollowing && mode == RecordsMode.Following) {
            mode = RecordsMode.History
        }
    }

    val historyListState = rememberLazyGridState()
    val collectListState = rememberLazyGridState()

    val editing = when (mode) {
        RecordsMode.History -> state.historyEdit
        RecordsMode.Collect -> state.collectEdit
        RecordsMode.Following -> state.followingEdit
    }
    val canEdit = when (mode) {
        RecordsMode.History -> !state.historyIncognito && state.historyItems.isNotEmpty()
        RecordsMode.Collect -> state.collectItems.isNotEmpty()
        RecordsMode.Following -> state.followingItems.isNotEmpty()
    }
    val selectedCount = when (mode) {
        RecordsMode.History -> state.historySelected.size
        RecordsMode.Collect -> state.collectSelected.size
        RecordsMode.Following -> state.followingSelected.size
    }

    val overlayData = when {
        mode == RecordsMode.History && state.historyIncognito -> LoadStateOverlayData(
            state = LoadState.Empty,
            emptyText = stringResource(Res.string.history_incognito),
            emptyIcon = Md3Icons.Symbol.NoContent,
        )

        mode == RecordsMode.History && state.historyLoadError && state.historyItems.isEmpty() ->
            LoadStateOverlayData(state = LoadState.Error())

        mode == RecordsMode.History && state.historyLoading ->
            LoadStateOverlayData(state = LoadState.Loading)

        mode == RecordsMode.History && state.historyItems.isEmpty() -> LoadStateOverlayData(
            state = LoadState.Empty,
            emptyText = stringResource(Res.string.records_empty_title),
            emptyIcon = Md3Icons.Symbol.RecentTasks,
            emptySupportingText = stringResource(Res.string.records_empty_support),
            emptyActionText = stringResource(Res.string.records_go_home),
        )

        mode == RecordsMode.Collect && state.collectLoadError && state.collectItems.isEmpty() ->
            LoadStateOverlayData(state = LoadState.Error())

        mode == RecordsMode.Collect && state.collectLoading ->
            LoadStateOverlayData(state = LoadState.Loading)

        mode == RecordsMode.Collect && state.collectItems.isEmpty() -> LoadStateOverlayData(
            state = LoadState.Empty,
            emptyText = stringResource(Res.string.collect_empty),
            emptyIcon = Md3Icons.Symbol.NoContent,
        )

        mode == RecordsMode.Following &&
            state.followingLoadError && state.followingItems.isEmpty() ->
            LoadStateOverlayData(state = LoadState.Error())

        mode == RecordsMode.Following && state.followingLoading ->
            LoadStateOverlayData(state = LoadState.Loading)

        mode == RecordsMode.Following && state.followingItems.isEmpty() -> LoadStateOverlayData(
            state = LoadState.Empty,
            emptyText = stringResource(Res.string.following_empty),
            emptyIcon = Md3Icons.Symbol.Starred,
        )

        else -> null
    }

    PlatformBackHandler(enabled = editing) { actions.exitEdit() }

    LaunchedEffect(mode) {
        actions.exitEdit()
        dialog = null
    }

    LaunchedEffect(state.historyItems) {
        actions.pruneHistorySelection(state.historyItems.map { historyKey(it) }.toSet())
    }

    LaunchedEffect(state.collectItems) {
        actions.pruneCollectSelection(state.collectItems.map { it.id }.toSet())
    }

    var historyScrollPending by remember { mutableStateOf(false) }

    LaunchedEffect(scrollToTopSignal) {
        if (scrollToTopSignal > 0) historyScrollPending = true
    }

    LaunchedEffect(mode, historyScrollPending) {
        if (mode == RecordsMode.History && historyScrollPending) {
            historyScrollPending = false
            if (state.historyItems.isNotEmpty()) historyListState.animateScrollToItemWithMotion(0)
        }
    }

    AppTopBarScaffold(
        topBarStartInset = navStart,
        largeTitle = stringResource(Res.string.records_my_videos),
        inlineTitle = true,
        actions = {
            AnimatedContent(
                targetState = editing && canEdit,
                transitionSpec = {
                    fadeThroughTransition()
                },
                label = "recordsTopAction",
            ) { managing ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (managing) {
                        ManageActionIcon(
                            icon = Md3Icons.Symbol.Ok,
                            contentDescription = stringResource(Res.string.common_done),
                            onClick = { actions.exitEdit() },
                        )
                        ManageActionIcon(
                            icon = Md3Icons.Symbol.Delete,
                            contentDescription = stringResource(Res.string.common_delete_selected),
                            enabled = selectedCount > 0,
                            onClick = {
                                dialog = when (mode) {
                                    RecordsMode.History -> RecordsDialog.DeleteSelectedHistory
                                    RecordsMode.Collect -> RecordsDialog.DeleteSelectedCollect
                                    RecordsMode.Following -> RecordsDialog.DeleteSelectedFollowing
                                }
                            },
                        )
                    }
                }
            }
        },
        // 三段 Segmented40 连接式带勾钉顶栏下；编辑态其下
        // 选中色操作条（已选计数/全选/删除）。
        bottomContent = {
            Column {
                // 分段连接按钮组（屏 11/12/13）：图标 + 名称 +
                // 计数进段内，官方 ButtonGroup+ToggleButton。
                val segmentOptions = buildList {
                    add(
                        ConnectedSegmentOption(
                            label = stringResource(Res.string.tab_records) +
                                " " + state.historyItems.size,
                            icon = Md3Icons.Symbol.History,
                        ),
                    )
                    add(
                        ConnectedSegmentOption(
                            label = stringResource(Res.string.common_collect) +
                                " " + state.collectItems.size,
                            icon = Md3Icons.Symbol.Favorites,
                        ),
                    )
                    if (state.showFollowing) {
                        add(
                            ConnectedSegmentOption(
                                label = stringResource(
                                    Res.string.records_segment_following,
                                ) + " " + state.followingItems.size,
                                icon = Md3Icons.Symbol.Bookmark,
                            ),
                        )
                    }
                }
                ConnectedSegmentGroup(
                    options = segmentOptions,
                    selectedIndex = mode.ordinal.coerceAtMost(segmentOptions.lastIndex),
                    onSelect = { index -> mode = RecordsMode.entries[index] },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 12.dp),
                )
                if (editing && canEdit) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 16.dp, bottom = 12.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(Md3Theme.colorScheme.secondaryContainer)
                            .padding(start = 16.dp, end = 8.dp)
                            .heightIn(min = 48.dp),
                    ) {
                        Text(
                            text = stringResource(
                                Res.string.records_subtitle_selected,
                                selectedCount,
                            ),
                            style = Md3Theme.textStyles.labelLarge,
                            color = Md3Theme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.weight(1f),
                        )
                        TextButton(
                            text = stringResource(Res.string.common_select_all),
                            onClick = {
                                when (mode) {
                                    RecordsMode.History -> actions.selectAllHistory()
                                    RecordsMode.Collect -> actions.selectAllCollect()
                                    RecordsMode.Following -> actions.selectAllFollowing()
                                }
                            },
                            minHeight = 48.dp,
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        TextButton(
                            text = stringResource(Res.string.common_delete),
                            onClick = {
                                dialog = when (mode) {
                                    RecordsMode.History -> RecordsDialog.DeleteSelectedHistory
                                    RecordsMode.Collect -> RecordsDialog.DeleteSelectedCollect
                                    RecordsMode.Following -> RecordsDialog.DeleteSelectedFollowing
                                }
                            },
                            enabled = selectedCount > 0,
                            minHeight = 48.dp,
                        )
                    }
                }
            }
        },
    ) { topPad, _ ->
        val refreshing = when (mode) {
            RecordsMode.History ->
                state.historyLoading && state.historyItems.isNotEmpty()

            RecordsMode.Collect ->
                state.collectLoading && state.collectItems.isNotEmpty()

            RecordsMode.Following ->
                state.followingLoading && state.followingItems.isNotEmpty()
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = topPad),
        ) {
            // 刷新指示器预留间隙：展开 64dp 空档承指示器，
            // 不再压 hero 卡顶边像徽章。
            AnimatedVisibility(
                visible = refreshing,
                enter = expandVertically(),
                exit = shrinkVertically(),
            ) {
                Spacer(modifier = Modifier.height(64.dp))
            }
            val segmentSlidePx = with(androidx.compose.ui.platform.LocalDensity.current) {
                30.dp.roundToPx()
            }
            AnimatedContent(
                targetState = mode,
                transitionSpec = {
                    sharedAxisXTransition(
                        forward = targetState.ordinal > initialState.ordinal,

                        slidePx = segmentSlidePx,
)
                },
                label = "recordsSegment",
            ) { m ->
                when (m) {
                    RecordsMode.History -> {
                        val body: @Composable () -> Unit = {
                            HistoryTab(
                                items = state.historyItems,
                                loading = state.historyLoading,
                                episodeTotals = state.episodeTotals,
                                playedPercents = state.playedPercents,
                                incognito = state.historyIncognito,
                                placementAnim = state.historyPlacementAnim,
                                listState = historyListState,
                                editMode = state.historyEdit,
                                selected = state.historySelected,
                                onToggleSelected = actions.toggleHistorySelected,
                                onRequestDelete = { dialog = RecordsDialog.DeleteHistoryItem(it) },
                                onOpenItem = actions.openHistoryItem,
                                navStart = navStart,
                                navBottom = navBottom,
                            )
                        }
                        OfficialPullToRefresh(
                            isRefreshing = state.historyLoading && state.historyItems.isNotEmpty(),
                            onRefresh = actions.retryHistoryLoad,
                            enabled = !state.historyEdit,
                            modifier = Modifier.fillMaxSize(),
                        ) {
                            if (historyLookup != null) {
                                ProvideTmdbPosterLookup(historyLookup) { body() }
                            } else {
                                body()
                            }
                        }
                    }

                    RecordsMode.Collect -> {
                        val body: @Composable () -> Unit = {
                            CollectTab(
                                items = state.collectItems,
                                loading = state.collectLoading,
                                placementAnim = state.collectPlacementAnim,
                                unavailableKeys = state.collectUnavailable,
                                columns = state.collectColumns,
                                listState = collectListState,
                                editMode = state.collectEdit,
                                selected = state.collectSelected,
                                onToggleSelected = actions.toggleCollectSelected,
                                onRequestDelete = { dialog = RecordsDialog.DeleteCollectItem(it) },
                                onOpenItem = actions.openCollectItem,
                                navStart = navStart,
                                navBottom = navBottom,
                            )
                        }
                        OfficialPullToRefresh(
                            isRefreshing = state.collectLoading && state.collectItems.isNotEmpty(),
                            onRefresh = actions.retryCollectLoad,
                            enabled = !state.collectEdit,
                            modifier = Modifier.fillMaxSize(),
                        ) {
                            if (collectLookup != null) {
                                ProvideTmdbPosterLookup(collectLookup) { body() }
                            } else {
                                body()
                            }
                        }
                    }

                    RecordsMode.Following -> {
                        val body: @Composable () -> Unit = {
                            FollowingTab(
                                items = state.followingItems,
                                loading = state.followingLoading,
                                today = state.followingToday,
                                selectedDay = state.followingSelectedDay,
                                editMode = state.followingEdit,
                                selected = state.followingSelected,
                                episodeTotals = state.followingEpisodeTotals,
                                playedPercents = state.followingPlayedPercents,
                                traktSchedule = state.followingTraktSchedule,
                                navStart = navStart,
                                navBottom = navBottom,
                                onSelectDay = actions.selectFollowingDay,
                                onToggleSelected = actions.toggleFollowingSelected,
                                onPruneSelection = actions.pruneFollowingSelection,
                                onSetWatched = actions.setFollowingWatched,
                                onRequestDelete = {
                                    dialog = RecordsDialog.DeleteFollowingItem(it)
                                },
                                onOpenItem = actions.openFollowingItem,
                            )
                        }
                        OfficialPullToRefresh(
                            isRefreshing = state.followingLoading &&
                                state.followingItems.isNotEmpty(),
                            onRefresh = actions.refreshFollowing,
                            enabled = !state.followingEdit,
                            modifier = Modifier.fillMaxSize(),
                        ) {
                            if (followingLookup != null) {
                                ProvideTmdbPosterLookup(followingLookup) { body() }
                            } else {
                                body()
                            }
                        }
                    }
                }
            }
        }
        LoadStateOverlay(
            data = overlayData,
            modifier = Modifier.fillMaxSize(),
            errorText = stringResource(Res.string.common_load_failed_network),
            retryText = stringResource(Res.string.common_retry),
            onRetry = when (mode) {
                RecordsMode.History -> actions.retryHistoryLoad
                RecordsMode.Collect -> actions.retryCollectLoad
                RecordsMode.Following -> actions.retryFollowingLoad
            },
            onEmptyAction = actions.goHome,
            loadingContent = {
                RowListSkeleton(
                    modifier = Modifier.fillMaxSize().padding(top = topPad),
                )
            },
        )
        // 官方 FAB 菜单（屏 11/24）：菜单项映射存量真实
        // 动作（去首页发现/编辑当前段/清空当前段）；设计稿
        // 添加追更/导入配置/扫码添加无对应功能，不自创
        // 入口（偏差 D-FAB菜单项）。编辑态隐藏，避免与
        // 操作条同权重。
        if (!editing) {
            // Snackbar 避让 FAB（偏差第 35 条）：FAB 底边在
            // navBottom+16、官方 ToggleFAB 默认高 56，避让
            // 注册值是系统导航栏之上的高度，故扣掉系统栏
            // inset（navBottom 已含它，宿主还会再加一遍）。
            // 编辑态 FAB 隐藏，不注册、消息回导航栏上方。
            if (fabSnackbarAvoidance) {
                val systemNavBottom = WindowInsets.navigationBars
                    .asPaddingValues()
                    .calculateBottomPadding()
                AppSnackbar.BottomAvoidance(
                    navBottom - systemNavBottom + 16.dp + 56.dp,
                )
            }
            RecordsFabMenu(
                expanded = fabExpanded,
                onExpandedChange = { fabExpanded = it },
                addContentDescription = stringResource(Res.string.records_fab_actions),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 16.dp, bottom = navBottom + 16.dp),
                entries = buildList {
                    add(
                        FabMenuEntry(
                            label = stringResource(Res.string.records_go_home),
                            icon = Md3Icons.Symbol.Search,
                            onClick = actions.goHome,
                        ),
                    )
                    if (canEdit) {
                        add(
                            FabMenuEntry(
                                label = stringResource(Res.string.common_edit),
                                icon = Md3Icons.Symbol.Edit,
                                onClick = {
                                    when (mode) {
                                        RecordsMode.History -> actions.enterHistoryEdit()
                                        RecordsMode.Collect -> actions.enterCollectEdit()
                                        RecordsMode.Following ->
                                            actions.enterFollowingEdit()
                                    }
                                },
                            ),
                        )
                        add(
                            FabMenuEntry(
                                label = when (mode) {
                                    RecordsMode.History ->
                                        stringResource(Res.string.history_clear)
                                    RecordsMode.Collect ->
                                        stringResource(Res.string.collect_clear)
                                    RecordsMode.Following ->
                                        stringResource(Res.string.following_clear)
                                },
                                icon = Md3Icons.Symbol.Delete,
                                onClick = {
                                    dialog = when (mode) {
                                        RecordsMode.History -> RecordsDialog.ClearHistory
                                        RecordsMode.Collect -> RecordsDialog.ClearCollect
                                        RecordsMode.Following ->
                                            RecordsDialog.ClearFollowing
                                    }
                                },
                            ),
                        )
                    }
                },
            )
        }
    }

    when (val current = dialog) {
        null -> Unit

        RecordsDialog.ClearHistory -> ConfirmDeleteDialog(
            title = stringResource(Res.string.history_clear),
            confirmText = stringResource(Res.string.common_clear),
            text = stringResource(Res.string.history_clear_message),
            onConfirm = { actions.clearHistory() },
            onDismiss = { dialog = null },
        )

        RecordsDialog.ClearCollect -> ConfirmDeleteDialog(
            title = stringResource(Res.string.collect_clear),
            confirmText = stringResource(Res.string.common_clear),
            text = stringResource(Res.string.collect_clear_message),
            onConfirm = { actions.clearCollect() },
            onDismiss = { dialog = null },
        )

        RecordsDialog.ClearFollowing -> ConfirmDeleteDialog(
            title = stringResource(Res.string.following_clear),
            confirmText = stringResource(Res.string.common_clear),
            text = stringResource(Res.string.following_clear_message),
            onConfirm = { actions.clearFollowing() },
            onDismiss = { dialog = null },
        )

        RecordsDialog.DeleteSelectedHistory -> ConfirmDeleteDialog(
            title = stringResource(
                Res.string.records_delete_selected_title,
                state.historySelected.size,
            ),
            text = stringResource(Res.string.records_delete_selected_support),
            onConfirm = {
                val targets = state.historyItems.filter { historyKey(it) in state.historySelected }
                actions.deleteHistoryItems(targets)
                actions.exitEdit()
            },
            onDismiss = { dialog = null },
        )

        RecordsDialog.DeleteSelectedCollect -> ConfirmDeleteDialog(
            title = stringResource(Res.string.common_delete_selected),
            text = stringResource(Res.string.collect_delete_selected_message, state.collectSelected.size),
            onConfirm = {
                val targets = state.collectItems.filter { it.id in state.collectSelected }
                actions.deleteCollectItems(targets)
                actions.exitEdit()
            },
            onDismiss = { dialog = null },
        )

        RecordsDialog.DeleteSelectedFollowing -> ConfirmDeleteDialog(
            title = stringResource(Res.string.common_delete_selected),
            text = stringResource(
                Res.string.following_delete_selected_message,
                state.followingSelected.size,
            ),
            onConfirm = { actions.deleteFollowingSelected() },
            onDismiss = { dialog = null },
        )

        is RecordsDialog.DeleteHistoryItem -> ConfirmDeleteDialog(
            title = stringResource(Res.string.history_delete_title),
            text = stringResource(
                Res.string.history_delete_message,
                current.item.name ?: stringResource(Res.string.common_unnamed),
            ),
            onConfirm = { actions.deleteHistoryItems(listOf(current.item)) },
            onDismiss = { dialog = null },
        )

        is RecordsDialog.DeleteCollectItem -> ConfirmDeleteDialog(
            title = stringResource(Res.string.detail_uncollect),
            confirmText = stringResource(Res.string.detail_uncollect),
            destructive = false,
            text = stringResource(
                Res.string.collect_uncollect_message,
                current.item.name ?: stringResource(Res.string.common_unnamed),
            ),
            onConfirm = { actions.deleteCollectItems(listOf(current.item)) },
            onDismiss = { dialog = null },
        )

        is RecordsDialog.DeleteFollowingItem -> ConfirmDeleteDialog(
            title = stringResource(Res.string.common_delete),
            text = stringResource(
                Res.string.following_remove_message,
                current.item.name.orEmpty(),
            ),
            onConfirm = { actions.deleteFollowingItem(current.item.id) },
            onDismiss = { dialog = null },
        )
    }
}
