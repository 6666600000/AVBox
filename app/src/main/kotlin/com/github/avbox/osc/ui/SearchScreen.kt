package com.github.avbox.osc.ui

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.github.avbox.osc.ui.components.AppTopBarScaffold
import com.github.avbox.osc.ui.components.SearchField
import com.github.avbox.osc.ui.components.VodCardMenu
import com.github.avbox.osc.ui.components.glassTopBarSurface
import com.github.avbox.osc.ui.components.rememberVodCardMenuState
import com.github.avbox.osc.ui.page.jumpToSearch
import com.github.avbox.osc.ui.page.openVodCardOrDetail
import com.github.avbox.shared.ui.resources.*
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.*
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter
import com.github.avbox.osc.ui.components.OfficialPullToRefresh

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
        hideIme(activity)
        selectedSource = null
        vm.search(t)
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
                    )
                },
            )
        },
        navigationIcon = {
            IconButton(
                onClick = { onClose() },
                modifier = Modifier.glassTopBarSurface(
                    CircleShape,
                    MiuixTheme.colorScheme.surfaceContainer,
                ),
                backgroundColor = androidx.compose.ui.graphics.Color.Transparent,
                cornerRadius = 20.dp,
                minWidth = 40.dp,
                minHeight = 40.dp,
            ) {
                Icon(
                    painter = rememberSymbolPainter(MiuixIcons.Symbol.Back),
                    contentDescription = stringResource(Res.string.common_back),
                    tint = MiuixTheme.colorScheme.onSurface,
                )
            }
        },
    ) { topPad, _ ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTapGestures(onTap = { focusManager.clearFocus() })
                },
        ) {
            if (results.isEmpty() && !running && sitesEmpty) {
                SearchEmptyBox(text = stringResource(Res.string.search_no_site))
            } else if (results.isEmpty() && !running) {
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
                        PartitionListActivity.startForSearch(context, videos, name)
                    },
                )
                }
            }
        }
    }

    val menuContext = LocalContext.current
    VodCardMenu(vodMenu) { menuContext.jumpToSearch(it) }
}

