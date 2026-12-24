package com.github.avbox.osc.ui

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.github.avbox.osc.ui.components.AppTopBarScaffold
import com.github.avbox.osc.ui.components.OfficialPullToRefresh
import com.github.avbox.osc.ui.components.SearchField
import com.github.avbox.osc.ui.components.SearchSettingsSheet
import com.github.avbox.osc.ui.components.TopBarActionBox
import com.github.avbox.osc.ui.components.VodCardMenu
import com.github.avbox.osc.ui.components.rememberVodCardMenuState
import com.github.avbox.osc.ui.page.jumpToSearch
import com.github.avbox.osc.ui.page.openVodCardOrDetail
import com.github.avbox.shared.ui.resources.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import com.github.avbox.osc.ui.md3.Md3Icons

private const val SuggestDebounceMs = 120L

// 提交收起前等焦点释放的窗口：官方 InputField 在
// expanded=false 且仍聚焦时清词（rc06 SearchBar.kt
// LaunchedEffect），先 clearFocus 再延迟收起，保住已提交词
// 供改词重搜/下拉刷新；取消路径清词由 cancelSearch 自理，
// 不走此延迟。
private const val SubmitCollapseDelayMs = 120L

@Composable
private fun rememberSearchViewModel(initialQuery: String): SearchViewModel {
    return viewModel(initializer = { SearchViewModel(initialQuery) })
}

/**
 * 搜索页结构（Miuix rc06 官方形态）：顶栏只剩官方
 * Md3TopAppBar 紧凑行（返回钮 +「搜索」title3 居中），
 * SearchBar 移出顶栏槽、位于内容区顶部；展开态空闲页
 * （历史/热搜/建议）由 SearchBar 自身 content 槽承接
 * （example SearchBarSection 同款），收起态空闲/结果在其
 * 下方呈现。返回/取消分工：顶栏返回钮与收起态系统返回
 * 离开页面（[onClose]）；展开态系统返回由官方 SearchBar
 * NavigationBackHandler 截获，同「取消」清词回空闲；
 * 「取消」只清词回空闲、不离开页面。提交收起展开态但
 * 保留已提交词（见 [SubmitCollapseDelayMs]）。
 */
@Composable
fun SearchScreen(
    initialQuery: String = "",
    onClose: () -> Unit,
    vm: SearchViewModel = rememberSearchViewModel(initialQuery),
) {
    val context = LocalContext.current
    val activity = context as? android.app.Activity
    val focusManager = LocalFocusManager.current
    val scope = rememberCoroutineScope()
    val results by vm.results.collectAsState()
    val running by vm.running.collectAsState()
    val hotSearch by vm.hotSearch.collectAsState()
    val suggest by vm.suggest.collectAsState()
    var query by remember {
        mutableStateOf(initialQuery)
    }
    var selectedSource by remember { mutableStateOf<String?>(null) }
    // 官方 SearchBar 展开态：聚焦展开（取消钮 + content 空闲页），
    // 提交/取消/展开态系统返回收起。
    var searchExpanded by remember { mutableStateOf(false) }
    // 取消后回空闲页（历史/热搜）：VM 结果不清空，仅本地切回
    // 空闲呈现；再次提交时解除。官方 example 取消即清词收起。
    var cancelledToIdle by remember { mutableStateOf(false) }
    var collapseJob by remember { mutableStateOf<Job?>(null) }
    val history by vm.searchHistory.collectAsState()
    val searchedTitle by vm.searchedTitle.collectAsState()
    val exactMatch by vm.exactMatch.collectAsState()
    val sitesEmpty by vm.sitesEmpty.collectAsState()
    val vodMenu = rememberVodCardMenuState(
        lookupCollected = vm::isVideoCollected,
        onCollectToggle = vm::toggleVideoCollect,
    )
    val resultLayout by vm.resultLayout.collectAsState()
    val searchSources by vm.searchSources.collectAsState()
    var showSitesSheet by remember { mutableStateOf(false) }
    val incognito by vm.incognito.collectAsState()

    LaunchedEffect(query) {
        val t = query.trim()
        if (t.isEmpty()) {
            vm.clearSuggest()
        } else {
            if (t.length > 1) delay(SuggestDebounceMs)
            vm.fetchSuggest(t)
        }
    }

    val resultListState = rememberLazyListState()

    LaunchedEffect(resultLayout) {
        selectedSource = null
    }

    fun submit(text: String) {
        val t = text.trim()
        if (t.isEmpty()) return
        query = t
        cancelledToIdle = false
        selectedSource = null
        focusManager.clearFocus()
        hideIme(activity)
        vm.search(t)
        // 官方 example onSearch 收起展开态；延迟到焦点释放后
        // 再收起，避免官方 InputField 清掉已提交词（见上）。
        // 延迟内用户再点搜索框展开时取消本任务，不误收起。
        collapseJob?.cancel()
        collapseJob = scope.launch {
            delay(SubmitCollapseDelayMs)
            searchExpanded = false
        }
    }

    fun cancelSearch() {
        // 官方 example 取消：清词 + 收起；本页另回空闲页并收键盘，
        // 不离开页面（离开走顶栏返回钮/收起态系统返回）。
        collapseJob?.cancel()
        searchExpanded = false
        cancelledToIdle = true
        query = ""
        selectedSource = null
        vm.clearSuggest()
        focusManager.clearFocus()
        hideIme(activity)
    }

    AppTopBarScaffold(
        collapseEnabled = false,
        largeTitle = "",
        navigationIcon = {
            // 全站玻璃顶栏钮统一入口（官方 TonalIconButton
            // 一体 44dp、面色 surfaceContainerHigh）。返回钮
            // 恒离开页面，展开态亦然；清词回空闲是「取消」。
            TopBarActionBox(
                icon = Md3Icons.Symbol.Back,
                contentDescription = stringResource(Res.string.common_back),
                onClick = { onClose() },
            )
        },
    ) { topPad, _ ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = topPad)
                .pointerInput(Unit) {
                    detectTapGestures(onTap = { focusManager.clearFocus() })
                },
        ) {
            SearchField(
                query = query,
                onQueryChange = { query = it },
                onSearch = { submit(query) },
                modifier = Modifier.fillMaxWidth(),
                trailing = {
                    // 精准搜索/布局切换收进搜索框 trailing ⋮
                    // 菜单（勾选态即开关态），结果区不常驻开关
                    // 行；切换本地即时重筛已到结果（VM 留原始
                    // 结果），不重搜站点。
                    LayoutSwitchAction(
                        selected = resultLayout,
                        onSelect = vm::setResultLayout,
                        exactMatch = exactMatch,
                        onExactMatchChange = { value ->
                            // 重筛后原选站点可能无结果，
                            // 回「全部」避免空列表悬空。
                            selectedSource = null
                            vm.setExactMatch(value)
                        },
                    )
                },
                expanded = searchExpanded,
                onExpandedChange = { next ->
                    // 展开态系统返回经官方 SearchBar
                    // NavigationBackHandler 到达此处，同取消
                    // 语义（清词回空闲）；收起态系统返回不经
                    // 此处，由 Activity 离开页面。
                    if (next) {
                        collapseJob?.cancel()
                        searchExpanded = true
                    } else {
                        cancelSearch()
                    }
                },
                onCancel = { cancelSearch() },
            ) {
                // 展开内容：历史/热搜/建议空闲页由 SearchBar
                // content 槽承接（官方 AnimatedVisibility
                // 展开/收起），不再在顶栏下方主体区冒充。
                SearchIdleContent(
                    history = history,
                    hotSearch = hotSearch,
                    suggest = suggest,
                    query = query,
                    incognito = incognito,
                    exactMatch = exactMatch,
                    onExactMatchChange = { value ->
                        selectedSource = null
                        vm.setExactMatch(value)
                    },
                    resultLayout = resultLayout,
                    onSelectLayout = vm::setResultLayout,
                    sitesSelected = searchSources.pickedKeys.size,
                    sitesTotal = searchSources.sources.size,
                    onOpenSites = {
                        focusManager.clearFocus()
                        hideIme(activity)
                        showSitesSheet = true
                    },
                    onSearch = { submit(it) },
                    onClearHistory = { vm.clearSearchHistory() },
                    onRemoveHistory = { word -> vm.removeSearchHistory(word) },
                )
            }
            if (!searchExpanded) {
                // 收起态主体：取消后/尚无结果显示空闲页，
                // 已提交显示结果（下拉刷新重搜已提交词）。
                // 无站点空态优先于空闲页：已提交但无源可搜时
                // 明示原因（旧结构该分支被 showIdle 吞掉不可达）。
                val showNoSite = !cancelledToIdle && sitesEmpty &&
                    searchedTitle.isNotEmpty() && results.isEmpty() && !running
                val showIdle = cancelledToIdle || (results.isEmpty() && !running)
                Box(modifier = Modifier.weight(1f)) {
                    if (showNoSite) {
                        SearchEmptyBox(text = stringResource(Res.string.search_no_site))
                    } else if (showIdle) {
                        SearchIdleContent(
                            history = history,
                            hotSearch = hotSearch,
                            suggest = suggest,
                            query = query,
                            incognito = incognito,
                            exactMatch = exactMatch,
                            onExactMatchChange = { value ->
                                selectedSource = null
                                vm.setExactMatch(value)
                            },
                            resultLayout = resultLayout,
                            onSelectLayout = vm::setResultLayout,
                            sitesSelected = searchSources.pickedKeys.size,
                            sitesTotal = searchSources.sources.size,
                            onOpenSites = { showSitesSheet = true },
                            onSearch = { submit(it) },
                            onClearHistory = { vm.clearSearchHistory() },
                            onRemoveHistory = { word -> vm.removeSearchHistory(word) },
                        )
                    } else {
                        // isRefreshing 恒 false：官方 PullToRefresh 在
                        // Refreshing 态 onPreScroll 全量消费滚动（rc06
                        // PullToRefresh.kt），绑 running 会让多站搜索
                        // 全程结果/左栏都滑不动；搜索进度只留结果区
                        // 线性进度条一处，不再与刷新头圆环+「正在
                        // 刷新…」重复。下拉手势仍可重搜，搜索中
                        // 拉下不重复提交。
                        Column(modifier = Modifier.fillMaxSize()) {
                        SearchOptionChipRow(
                            exactMatch = exactMatch,
                            onExactMatchChange = { value ->
                                selectedSource = null
                                vm.setExactMatch(value)
                            },
                            resultLayout = resultLayout,
                            onSelectLayout = vm::setResultLayout,
                            sitesSelected = searchSources.pickedKeys.size,
                            sitesTotal = searchSources.sources.size,
                            onOpenSites = { showSitesSheet = true },
                        )
                        OfficialPullToRefresh(
                            isRefreshing = false,
                            onRefresh = { if (!running) submit(searchedTitle) },
                            enabled = searchedTitle.isNotBlank(),
                            modifier = Modifier.weight(1f),
                        ) {
                            SearchResultsSection(
                                tmdbCache = vm,
                                results = results,
                                running = running,
                                selectedSource = selectedSource,
                                onSelectSource = {
                                    focusManager.clearFocus()
                                    selectedSource = it
                                },
                                resultLayout = resultLayout,
                                listState = resultListState,
                                searchedTitle = searchedTitle,
                                exactMatch = exactMatch,
                                hotSearch = hotSearch,
                                onDisableExact = {
                                    selectedSource = null
                                    vm.setExactMatch(false)
                                },
                                onSearchWord = { submit(it) },
                                // 结果区已在 SearchBar 下方，
                                // 顶距只剩组件自带 8dp，不再
                                // 叠顶栏 topPad。
                                topPad = 0.dp,
                                onCardClick = {
                                    focusManager.clearFocus()
                                    context.openVodCardOrDetail(it)
                                },
                                onCardLongClick = { vodMenu.show(it) },
                                onOpenAll = { videos, name ->
                                    PartitionListActivity.startForSearch(
                                        context,
                                        videos,
                                        name,
                                    )
                                },
                            )
                        }
                        }
                    }
                }
            }
        }
    }

    if (showSitesSheet) {
        SearchSettingsSheet(
            sources = searchSources.sources,
            selected = searchSources.pickedKeys,
            onApplySelection = { vm.applySourceSelection(it) },
            exactMatch = exactMatch,
            onExactMatchChange = { value ->
                selectedSource = null
                vm.setExactMatch(value)
            },
            onDismiss = { showSitesSheet = false },
        )
    }

    val menuContext = LocalContext.current
    VodCardMenu(vodMenu) { menuContext.jumpToSearch(it) }
}
