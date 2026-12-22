package com.github.avbox.osc.ui.page

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.github.avbox.osc.bean.TmdbPosterCache
import com.github.avbox.osc.bean.VodInfo
import com.github.avbox.osc.ui.components.AppTopBarScaffold
import com.github.avbox.osc.ui.components.LoadState
import com.github.avbox.osc.ui.components.LoadStateOverlay
import com.github.avbox.osc.ui.components.LoadStateOverlayData
import com.github.avbox.osc.ui.components.ProvideTmdbPosterLookup
import com.github.avbox.osc.ui.components.motionEffectsSpec
import com.github.avbox.osc.ui.components.motionSpatialSpec
import com.github.avbox.osc.ui.platform.PlatformBackHandler
import com.github.avbox.shared.ui.resources.*
import org.jetbrains.compose.resources.stringResource
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.TabRowDefaults
import top.yukonga.miuix.kmp.basic.TabRowWithContour
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.*
import com.github.avbox.osc.ui.components.OfficialPullToRefresh

private enum class RecordsMode {
    History,
    Collect,
}

private sealed interface RecordsDialog {
    data object ClearHistory : RecordsDialog
    data object ClearCollect : RecordsDialog
    data object DeleteSelectedHistory : RecordsDialog
    data object DeleteSelectedCollect : RecordsDialog
    data class DeleteHistoryItem(val item: VodInfo) : RecordsDialog
    data class DeleteCollectItem(val item: CollectRowModel) : RecordsDialog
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
)

@Immutable
data class RecordsUiActions(
    val exitEdit: () -> Unit,
    val enterHistoryEdit: () -> Unit,
    val enterCollectEdit: () -> Unit,
    val toggleHistorySelected: (String) -> Unit,
    val toggleCollectSelected: (Int) -> Unit,
    val pruneHistorySelection: (Set<String>) -> Unit,
    val pruneCollectSelection: (Set<Int>) -> Unit,
    val deleteHistoryItems: (List<VodInfo>) -> Unit,
    val deleteCollectItems: (List<CollectRowModel>) -> Unit,
    val clearHistory: () -> Unit,
    val clearCollect: () -> Unit,
    val openHistoryItem: (VodInfo) -> Unit,
    val openCollectItem: (CollectRowModel) -> Unit,
    val retryHistoryLoad: () -> Unit = {},
    val retryCollectLoad: () -> Unit = {},
)

@Composable
fun RecordsPage(
    state: RecordsUiState,
    actions: RecordsUiActions,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    historyLookup: TmdbPosterCache? = null,
    collectLookup: TmdbPosterCache? = null,
    scrollToTopSignal: Int = 0,
) {
    val navStart = contentPadding.calculateStartPadding(LocalLayoutDirection.current)
    val navBottom = contentPadding.calculateBottomPadding()
    val effectsSpec = motionEffectsSpec<Float>()
    val spatialSpec = motionSpatialSpec<Float>()
    val slideSpec = motionSpatialSpec<IntOffset>()

    var mode by rememberSaveable { mutableStateOf(RecordsMode.History) }
    var dialog by remember { mutableStateOf<RecordsDialog?>(null) }

    val historyListState = rememberLazyGridState()
    val collectListState = rememberLazyGridState()

    val isHistory = mode == RecordsMode.History
    val editing = if (isHistory) state.historyEdit else state.collectEdit
    val canEdit = if (isHistory) {
        !state.historyIncognito && state.historyItems.isNotEmpty()
    } else {
        state.collectItems.isNotEmpty()
    }
    val selectedCount = if (isHistory) state.historySelected.size else state.collectSelected.size

    val overlayData = when {
        isHistory && state.historyIncognito -> LoadStateOverlayData(
            state = LoadState.Empty,
            emptyText = stringResource(Res.string.history_incognito),
            emptyIcon = MiuixIcons.Symbol.NoContent,
        )

        isHistory && state.historyLoadError && state.historyItems.isEmpty() ->
            LoadStateOverlayData(state = LoadState.Error())

        isHistory && state.historyLoading -> LoadStateOverlayData(state = LoadState.Loading)

        isHistory && state.historyItems.isEmpty() -> LoadStateOverlayData(
            state = LoadState.Empty,
            emptyText = stringResource(Res.string.history_empty),
            emptyIcon = MiuixIcons.Symbol.NoContent,
        )

        !isHistory && state.collectLoadError && state.collectItems.isEmpty() ->
            LoadStateOverlayData(state = LoadState.Error())

        !isHistory && state.collectLoading -> LoadStateOverlayData(state = LoadState.Loading)

        !isHistory && state.collectItems.isEmpty() -> LoadStateOverlayData(
            state = LoadState.Empty,
            emptyText = stringResource(Res.string.collect_empty),
            emptyIcon = MiuixIcons.Symbol.NoContent,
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
            if (state.historyItems.isNotEmpty()) historyListState.animateScrollToItem(0)
        }
    }

    AppTopBarScaffold(
        topBarStartInset = navStart,
        largeTitle = stringResource(Res.string.tab_records),
        actions = {
            AnimatedContent(
                targetState = editing && canEdit,
                transitionSpec = {
                    (fadeIn(animationSpec = effectsSpec) +
                        scaleIn(initialScale = 0.8f, animationSpec = spatialSpec))
                        .togetherWith(fadeOut(animationSpec = effectsSpec))
                },
                label = "recordsTopAction",
            ) { managing ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (managing) {
                        ManageActionIcon(
                            icon = MiuixIcons.Symbol.Ok,
                            contentDescription = stringResource(Res.string.common_done),
                            onClick = { actions.exitEdit() },
                        )
                        ManageActionIcon(
                            icon = MiuixIcons.Symbol.Delete,
                            contentDescription = stringResource(Res.string.common_delete_selected),
                            enabled = selectedCount > 0,
                            onClick = {
                                dialog = if (isHistory) {
                                    RecordsDialog.DeleteSelectedHistory
                                } else {
                                    RecordsDialog.DeleteSelectedCollect
                                }
                            },
                        )
                    } else {
                        if (canEdit) {
                            ManageActionIcon(
                                icon = MiuixIcons.Symbol.Edit,
                                contentDescription = stringResource(Res.string.common_edit),
                                onClick = {
                                    if (isHistory) actions.enterHistoryEdit() else actions.enterCollectEdit()
                                },
                            )
                            ManageActionIcon(
                                icon = MiuixIcons.Symbol.Delete,
                                contentDescription = if (isHistory) {
                                    stringResource(Res.string.history_clear)
                                } else {
                                    stringResource(Res.string.collect_clear)
                                },
                                onClick = {
                                    dialog = if (isHistory) {
                                        RecordsDialog.ClearHistory
                                    } else {
                                        RecordsDialog.ClearCollect
                                    }
                                },
                            )
                        }
                    }
                }
            }
        },
    ) { topPad, _ ->
        Column(modifier = Modifier.fillMaxSize()) {
            // 记录分段：白卡承载（页边距 12dp、卡间距 12dp、卡内距 8dp），
            // 卡内官方 TabRowWithContour 胶囊圆角；轨道 surface 灰、
            // 选中片 surfaceContainer 白，纯文本无图标。
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = 12.dp + navStart,
                        end = 12.dp,
                        top = topPad + 8.dp,
                        bottom = 12.dp,
                    ),
                cornerRadius = CardDefaults.CornerRadius,
                colors = CardDefaults.defaultColors(
                    color = MiuixTheme.colorScheme.surfaceContainer,
                    contentColor = MiuixTheme.colorScheme.onSurfaceContainer,
                ),
                insideMargin = PaddingValues(8.dp),
            ) {
                TabRowWithContour(
                    tabs = listOf(
                        stringResource(Res.string.history_title),
                        stringResource(Res.string.common_collect),
                    ),
                    selectedTabIndex = if (mode == RecordsMode.History) 0 else 1,
                    onTabSelected = { index ->
                        mode = if (index == 0) RecordsMode.History else RecordsMode.Collect
                    },
                    modifier = Modifier.fillMaxWidth(),
                    // 分段全改胶囊圆角（半径 = 官方高度一半）。
                    cornerRadius = TabRowDefaults.TabRowWithContourHeight / 2,
                )
            }
            AnimatedContent(
                targetState = mode,
                transitionSpec = {
                    val toRight = targetState == RecordsMode.Collect
                    (
                        slideInHorizontally(slideSpec) { full ->
                            if (toRight) full / 4 else -full / 4
                        } + fadeIn(effectsSpec)
                        ).togetherWith(
                        slideOutHorizontally(slideSpec) { full ->
                            if (toRight) -full / 4 else full / 4
                        } + fadeOut(effectsSpec)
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
                }
            }
        }
        LoadStateOverlay(
            data = overlayData,
            modifier = Modifier.fillMaxSize(),
            errorText = stringResource(Res.string.common_load_failed_network),
            retryText = stringResource(Res.string.common_retry),
            onRetry = if (isHistory) actions.retryHistoryLoad else actions.retryCollectLoad,
        )
    }

    when (val current = dialog) {
        null -> Unit

        RecordsDialog.ClearHistory -> ConfirmDeleteDialog(
            title = stringResource(Res.string.history_clear),
            text = stringResource(Res.string.history_clear_message),
            onConfirm = { actions.clearHistory() },
            onDismiss = { dialog = null },
        )

        RecordsDialog.ClearCollect -> ConfirmDeleteDialog(
            title = stringResource(Res.string.collect_clear),
            text = stringResource(Res.string.collect_clear_message),
            onConfirm = { actions.clearCollect() },
            onDismiss = { dialog = null },
        )

        RecordsDialog.DeleteSelectedHistory -> ConfirmDeleteDialog(
            title = stringResource(Res.string.common_delete_selected),
            text = stringResource(Res.string.history_delete_selected_message, state.historySelected.size),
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
            text = stringResource(
                Res.string.collect_uncollect_message,
                current.item.name ?: stringResource(Res.string.common_unnamed),
            ),
            onConfirm = { actions.deleteCollectItems(listOf(current.item)) },
            onDismiss = { dialog = null },
        )
    }
}
