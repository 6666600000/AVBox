package com.github.avbox.osc.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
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
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.github.avbox.osc.ui.components.OfficialPullToRefresh
import com.github.avbox.osc.ui.components.SearchField
import com.github.avbox.osc.ui.components.SearchSettingsSheet
import com.github.avbox.osc.ui.components.VodCardMenu
import com.github.avbox.osc.ui.components.rememberVodCardMenuState
import com.github.avbox.osc.ui.page.jumpToSearch
import com.github.avbox.osc.ui.page.openVodCardOrDetail
import com.github.avbox.shared.ui.resources.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import com.github.avbox.osc.ui.md3.Icon
import com.github.avbox.osc.ui.md3.IconButton
import com.github.avbox.osc.ui.md3.Md3Icons
import com.github.avbox.osc.ui.md3.rememberSymbolPainter
import com.github.avbox.osc.ui.md3.Md3Theme
import com.github.avbox.osc.ui.platform.statusBarInsetsIgnoringVisibility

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
 * 搜索页结构：返回箭头进 SearchBar leading 替代放大镜
 * （B 案），搜索栏全宽，不设独占顶栏行/独立返回圆钮；空闲页
 * （历史/热搜/建议）与结果都在栏下主体单副本呈现，
 * 展开态只多「取消」钮——展开槽/主体双副本会在切换
 * 动画期双绘重影，故不用 SearchBar content 槽。返回/取消分工：返回钮与收起态系统返回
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
        // 不离开页面（离开走返回钮/收起态系统返回）。
        collapseJob?.cancel()
        searchExpanded = false
        cancelledToIdle = true
        query = ""
        selectedSource = null
        vm.clearSuggest()
        focusManager.clearFocus()
        hideIme(activity)
    }

    // 返回箭头进栏 leading（B 案）：不再走 AppTopBarScaffold
    // 独占顶栏行（52+4dp 空行），状态栏/横向 inset 与
    // 画布色在此自理（口径同 AppTopBarScaffold）。
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Md3Theme.colorScheme.surface)
            .windowInsetsPadding(statusBarInsetsIgnoringVisibility())
            .windowInsetsPadding(
                WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal),
            )
            .windowInsetsPadding(
                WindowInsets.navigationBars.only(WindowInsetsSides.Horizontal),
            )
            // edge-to-edge 下 adjustResize 不缩窗，键盘
            // 高度靠 ime inset 动画同步收缩内容区，
            // 列表底部不被键盘盖住、顶行芯片不位移。
            .imePadding()
            .pointerInput(Unit) {
                detectTapGestures(onTap = { focusManager.clearFocus() })
            },
    ) {
        SearchField(
            query = query,
            onQueryChange = { query = it },
            onSearch = { submit(query) },
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp),
            // B 案：返回箭头进 leading 替代放大镜，48 触控、
            // 图标 22（A48 栏高）；恒离开页面，展开态亦然，清词回空闲
            // 是右端「取消」。栏全宽（393 机型 361dp）。
            leadingIcon = {
                IconButton(onClick = { onClose() }) {
                    Icon(
                        painter = rememberSymbolPainter(Md3Icons.Symbol.Back),
                        contentDescription = stringResource(Res.string.common_back),
                        tint = Md3Theme.colorScheme.onSurfaceVariantSummary,
                        modifier = Modifier.size(22.dp),
                    )
                }
            },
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
            // 空闲页只在栏下主体常驻单副本：展开槽再放
            // 一份会在展开/收起动画期与主体双绘重影、
            // 芯片行错位跳动（键盘弹起/收起同帧触发）。
            showExpandedContent = false,
            // 横距由栏外 padding 统一 16dp，栏内不再叠加。
            insideMargin = DpSize(0.dp, 0.dp),
        )
        // 主体单副本：展开/取消后/尚无结果显示空闲页
        // （历史/热搜/建议），收起且已提交显示结果
        // （下拉刷新重搜已提交词）。无站点空态优先于
        // 空闲页：已提交但无源可搜时明示原因。
        val showNoSite = !searchExpanded && !cancelledToIdle && sitesEmpty &&
            searchedTitle.isNotEmpty() && results.isEmpty() && !running
        val showIdle = searchExpanded || cancelledToIdle ||
            (results.isEmpty() && !running)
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
                    onOpenSites = {
                        focusManager.clearFocus()
                        hideIme(activity)
                        showSitesSheet = true
                    },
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
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp),
            // B 案：返回箭头进 leading 替代放大镜，48 触控、
            // 图标 24；恒离开页面，展开态亦然，清词回空闲
            // 是右端「取消」。栏全宽（393 机型 361dp）。
            leadingIcon = {
                IconButton(onClick = { onClose() }) {
                    Icon(
                        painter = rememberSymbolPainter(Md3Icons.Symbol.Back),
                        contentDescription = stringResource(Res.string.common_back),
                        tint = Md3Theme.colorScheme.onSurfaceVariantSummary,
                        modifier = Modifier.size(24.dp),
                    )
                }
            },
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
