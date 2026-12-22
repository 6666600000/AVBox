package com.github.avbox.osc.ui

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.lifecycle.viewmodel.compose.viewModel
import com.github.avbox.osc.ui.components.AppTopBarScaffold
import com.github.avbox.osc.ui.components.OfficialPullToRefresh
import com.github.avbox.osc.ui.components.SearchField
import com.github.avbox.osc.ui.components.TopBarActionBox
import com.github.avbox.osc.ui.components.VodCardMenu
import com.github.avbox.osc.ui.components.rememberVodCardMenuState
import com.github.avbox.osc.ui.page.jumpToSearch
import com.github.avbox.osc.ui.page.openVodCardOrDetail
import com.github.avbox.shared.ui.resources.*
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.*

private const val SuggestDebounceMs = 120L

@Composable
private fun rememberSearchViewModel(initialQuery: String): SearchViewModel {
    return viewModel(initializer = { SearchViewModel(initialQuery) })
}

@Composable
fun SearchScreen(
    initialQuery: String = "",
    onClose: () -> Unit,
    vm: SearchViewModel = rememberSearchViewModel(initialQuery),
) {
    val context = LocalContext.current
    val activity = context as? android.app.Activity
    val focusManager = LocalFocusManager.current
    val results by vm.results.collectAsState()
    val running by vm.running.collectAsState()
    val hotSearch by vm.hotSearch.collectAsState()
    val suggest by vm.suggest.collectAsState()
    var query by remember {
        mutableStateOf(initialQuery)
    }
    var selectedSource by remember { mutableStateOf<String?>(null) }
    // 官方 SearchBar 展开态：聚焦展开（取消钮出现），提交/取消收起。
    var searchExpanded by remember { mutableStateOf(false) }
    // 取消后回空闲页（历史/热搜）：VM 结果不清空，仅本地切回
    // 空闲呈现；再次提交时解除。官方 example 取消即清词收起。
    var cancelledToIdle by remember { mutableStateOf(false) }
    val history by vm.searchHistory.collectAsState()
    val searchedTitle by vm.searchedTitle.collectAsState()
    val exactMatch by vm.exactMatch.collectAsState()
    val sitesEmpty by vm.sitesEmpty.collectAsState()
    val vodMenu = rememberVodCardMenuState(
        lookupCollected = vm::isVideoCollected,
        onCollectToggle = vm::toggleVideoCollect,
    )
    val resultLayout by vm.resultLayout.collectAsState()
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
        // 官方 example：onSearch 收起展开态（取消钮随之消失）。
        searchExpanded = false
        cancelledToIdle = false
        hideIme(activity)
        selectedSource = null
        vm.search(t)
    }

    fun cancelSearch() {
        // 官方 example 取消：清词 + 收起；本页另回空闲页并收键盘。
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
        titleContent = {
            SearchField(
                query = query,
                onQueryChange = { query = it },
                onSearch = { submit(query) },
                // 与返回钮间距由顶栏 TitleControlSpacing(12dp) 承担，
                // 搜索框不再自加 start padding 叠加。
                modifier = Modifier.fillMaxWidth(),
                trailing = {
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
                    // SearchBar 系统返回收起展开态时同取消语义
                    // （清词回空闲），不只藏取消钮留键盘悬空。
                    if (next) searchExpanded = true else cancelSearch()
                },
                onCancel = { cancelSearch() },
            )
        },
        navigationIcon = {
            // 全站玻璃顶栏钮统一入口（官方 GlassIconButton
            // 一体 44dp、面色 surfaceContainerHigh），不再
            // IconButton 40dp + glassTopBarSurface 自组拼装。
            TopBarActionBox(
                icon = MiuixIcons.Symbol.Back,
                contentDescription = stringResource(Res.string.common_back),
                onClick = { onClose() },
            )
        },
    ) { topPad, _ ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTapGestures(onTap = { focusManager.clearFocus() })
                },
        ) {
            // SearchBar 展开内容：展开且词已改离上次提交词时
            // 显示历史/热搜/建议（官方 expanded content），
            // 提交收起后才回结果；取消同样回空闲。
            val showIdle = cancelledToIdle ||
                (results.isEmpty() && !running) ||
                (searchExpanded && query.trim() != searchedTitle)
            if (!showIdle && results.isEmpty() && !running && sitesEmpty) {
                SearchEmptyBox(text = stringResource(Res.string.search_no_site))
            } else if (showIdle) {
                SearchIdleContent(
                    history = history,
                    hotSearch = hotSearch,
                    suggest = suggest,
                    query = query,
                    topPad = topPad,
                    incognito = incognito,
                    onSearch = { submit(it) },
                    onClearHistory = { vm.clearSearchHistory() },
                    onRemoveHistory = { word -> vm.removeSearchHistory(word) },
                )
            } else {
                // 精准搜索已收进顶栏 ⋮ 菜单（勾选态即开关态），
                // 结果区不常驻开关行；切换本地即时重筛已到
                // 结果（VM 留原始结果），不重搜站点。
                OfficialPullToRefresh(
                    isRefreshing = running,
                    onRefresh = { submit(query) },
                    enabled = query.isNotBlank(),
                    modifier = Modifier.fillMaxSize(),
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
                        topPad = topPad,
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

    val menuContext = LocalContext.current
    VodCardMenu(vodMenu) { menuContext.jumpToSearch(it) }
}

