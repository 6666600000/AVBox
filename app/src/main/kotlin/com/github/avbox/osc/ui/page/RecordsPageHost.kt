package com.github.avbox.osc.ui.page

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.github.avbox.osc.util.SubscribeList
import kotlinx.coroutines.launch

/**
 * 记录页宿主：历史/收藏/追更三段合并（原 FollowingPageHost
 * 已并入，底栏追剧 tab 去掉）。追更段显隐跟偏好设置
 * 导航自定义「追剧」开关。
 */
@Composable
fun RecordsPageHost(
    contentPadding: PaddingValues = PaddingValues(0.dp),
    showFollowing: Boolean = true,
    onGoHome: () -> Unit = {},
) {
    val historyVm: HistoryViewModel = viewModel()
    val collectVm: CollectViewModel = viewModel()
    val followingVm: FollowingViewModel = viewModel()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val historyItems by historyVm.items.collectAsStateWithLifecycle()
    val historyIncognito by historyVm.incognito.collectAsStateWithLifecycle()
    val historyLoading by historyVm.loading.collectAsStateWithLifecycle()
    val episodeTotals by historyVm.episodeTotals.collectAsStateWithLifecycle()
    val playedPercents by historyVm.playedPercents.collectAsStateWithLifecycle()
    val historyPlacementAnim by historyVm.placementAnim.collectAsStateWithLifecycle()
    val historyEdit by historyVm.editMode.collectAsStateWithLifecycle()
    val historySelected by historyVm.selected.collectAsStateWithLifecycle()
    val scrollSignal by historyVm.scrollSignal.collectAsStateWithLifecycle()

    val collectItems by collectVm.items.collectAsStateWithLifecycle()
    val collectLoading by collectVm.loading.collectAsStateWithLifecycle()
    val collectPlacementAnim by collectVm.placementAnim.collectAsStateWithLifecycle()
    val collectUnavailable by collectVm.unavailableKeys.collectAsStateWithLifecycle()
    val collectColumns by collectVm.collectColumns.collectAsStateWithLifecycle()
    val collectEdit by collectVm.editMode.collectAsStateWithLifecycle()
    val collectSelected by collectVm.selected.collectAsStateWithLifecycle()
    val historyLoadError by historyVm.loadError.collectAsStateWithLifecycle()
    val collectLoadError by collectVm.loadError.collectAsStateWithLifecycle()

    val followingItems by followingVm.items.collectAsStateWithLifecycle()
    val followingLoading by followingVm.loading.collectAsStateWithLifecycle()
    val followingSelectedDay by followingVm.selectedDay.collectAsStateWithLifecycle()
    val followingEdit by followingVm.editMode.collectAsStateWithLifecycle()
    val followingSelected by followingVm.selected.collectAsStateWithLifecycle()
    val followingEpisodeTotals by followingVm.episodeTotals.collectAsStateWithLifecycle()
    val followingPlayedPercents by followingVm.playedPercents.collectAsStateWithLifecycle()
    val followingToday by followingVm.today.collectAsStateWithLifecycle()
    val followingTraktSchedule by followingVm.traktSchedule.collectAsStateWithLifecycle()
    val followingLoadError by followingVm.loadError.collectAsStateWithLifecycle()

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { followingVm.refresh() }

    val state = RecordsUiState(
        historyItems = historyItems,
        historyIncognito = historyIncognito,
        historyLoading = historyLoading,
        episodeTotals = episodeTotals,
        playedPercents = playedPercents,
        historyPlacementAnim = historyPlacementAnim,
        historyEdit = historyEdit,
        historySelected = historySelected,
        collectItems = collectItems,
        collectLoading = collectLoading,
        collectPlacementAnim = collectPlacementAnim,
        collectUnavailable = collectUnavailable,
        collectColumns = collectColumns,
        collectEdit = collectEdit,
        collectSelected = collectSelected,
        historyLoadError = historyLoadError,
        collectLoadError = collectLoadError,
        showFollowing = showFollowing,
        followingItems = followingItems,
        followingLoading = followingLoading,
        followingToday = followingToday,
        followingSelectedDay = followingSelectedDay,
        followingEdit = followingEdit,
        followingSelected = followingSelected,
        followingEpisodeTotals = followingEpisodeTotals,
        followingPlayedPercents = followingPlayedPercents,
        followingTraktSchedule = followingTraktSchedule,
        followingLoadError = followingLoadError,
    )

    val actions = RecordsUiActions(
        exitEdit = {
            historyVm.exitEdit()
            collectVm.exitEdit()
            followingVm.exitEdit()
        },
        enterHistoryEdit = { historyVm.enterEdit() },
        enterCollectEdit = { collectVm.enterEdit() },
        enterFollowingEdit = { followingVm.enterEdit(null) },
        toggleHistorySelected = { historyVm.toggleSelected(it) },
        toggleCollectSelected = { collectVm.toggleSelected(it) },
        toggleFollowingSelected = { followingVm.toggleSelected(it) },
        selectAllHistory = { historyVm.selectAll() },
        selectAllCollect = { collectVm.selectAll() },
        selectAllFollowing = { followingVm.selectAll() },
        pruneHistorySelection = { historyVm.pruneSelection(it) },
        pruneCollectSelection = { collectVm.pruneSelection(it) },
        pruneFollowingSelection = { followingVm.pruneSelection(it) },
        deleteHistoryItems = { historyVm.deleteSelected(it) },
        deleteCollectItems = { collectVm.deleteSelected(it) },
        deleteFollowingSelected = { followingVm.deleteSelected() },
        deleteFollowingItem = { followingVm.delete(it) },
        clearHistory = { historyVm.deleteAll() },
        clearCollect = { collectVm.deleteAll() },
        clearFollowing = { followingVm.clearAll() },
        openHistoryItem = { item ->
            val cid = item.cid.orEmpty()
            when {
                cid.isEmpty() || cid == collectVm.currentCid ->
                    context.jumpToDetail(item.id, item.sourceKey, item.name, item.pic)

                SubscribeList.vodUrls().contains(cid) ->
                    scope.launch {
                        reopenViaSubscription(
                            context = context,
                            cid = cid,
                            sourceKey = item.sourceKey,
                            vodId = item.id,
                            name = item.name,
                            pic = item.pic,
                            restoreCid = collectVm.currentCid,
                        )
                    }

                else -> context.jumpToSearch(item.name.orEmpty())
            }
        },
        retryHistoryLoad = { historyVm.retryLoad() },
        retryCollectLoad = { collectVm.retryLoad() },
        retryFollowingLoad = { followingVm.retryLoad() },
        refreshFollowing = { followingVm.refresh() },
        selectFollowingDay = { followingVm.selectDay(it) },
        setFollowingWatched = { id, watched -> followingVm.setWatched(id, watched) },
        goHome = onGoHome,
        openCollectItem = { item ->
            val cid = item.cid.orEmpty()
            when {
                cid.isEmpty() || cid == collectVm.currentCid ->
                    context.jumpToDetail(item.vodId, item.sourceKey, item.name, item.pic, collect = true)

                SubscribeList.vodUrls().contains(cid) ->
                    scope.launch {
                        reopenViaSubscription(
                            context = context,
                            cid = cid,
                            sourceKey = item.sourceKey,
                            vodId = item.vodId,
                            name = item.name,
                            pic = item.pic,
                            collect = true,
                            restoreCid = collectVm.currentCid,
                        )
                    }

                else -> context.jumpToSearch(item.name.orEmpty())
            }
        },
        openFollowingItem = { follow ->
            val cid = follow.cid.orEmpty()
            when {
                cid.isEmpty() || cid == followingVm.currentCid ->
                    context.jumpToDetail(follow.vodId, follow.sourceKey, follow.name, follow.pic)

                SubscribeList.vodUrls().contains(cid) ->
                    scope.launch {
                        reopenViaSubscription(
                            context = context,
                            cid = cid,
                            sourceKey = follow.sourceKey,
                            vodId = follow.vodId,
                            name = follow.name,
                            pic = follow.pic,
                            restoreCid = followingVm.currentCid,
                        )
                    }

                else -> context.jumpToSearch(follow.name.orEmpty())
            }
        },
    )

    RecordsPage(
        state = state,
        actions = actions,
        contentPadding = contentPadding,
        historyLookup = historyVm,
        collectLookup = collectVm,
        followingLookup = followingVm,
        scrollToTopSignal = scrollSignal,
    )
}
