package com.github.avbox.osc.ui.page

import com.github.avbox.osc.ui.platform.PlatformToast
import android.content.Intent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.clickable
import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.coerceAtLeast
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.github.avbox.osc.R
import com.github.avbox.osc.bean.Movie
import com.github.avbox.osc.bean.MovieSort
import com.github.avbox.osc.bean.VodInfo
import com.github.avbox.osc.util.SubscribeList
import com.github.avbox.osc.util.SiteSearch
import com.github.avbox.osc.ui.ConfigManageActivity
import com.github.avbox.osc.ui.PartitionListActivity
import com.github.avbox.osc.ui.uniqueLazyKeys
import com.github.avbox.osc.ui.components.AVBoxBottomSheet
import com.github.avbox.osc.ui.components.AnchoredMenu
import com.github.avbox.osc.ui.components.HeroSpotlight
import com.github.avbox.osc.ui.components.LoadState
import com.github.avbox.osc.ui.components.ProvideTmdbPosterLookup
import com.github.avbox.osc.ui.components.LoadStateBox
import com.github.avbox.osc.ui.components.Md3Chip
import com.github.avbox.osc.ui.components.PosterGridSkeleton
import com.github.avbox.osc.ui.components.PosterRowSkeleton
import com.github.avbox.osc.ui.components.LocalSheetDismiss
import com.github.avbox.osc.ui.components.SearchField
import com.github.avbox.osc.ui.components.SearchSettingsSheet
import com.github.avbox.osc.ui.components.SettingsCard
import com.github.avbox.osc.ui.components.SettingsCardPosition
import com.github.avbox.osc.ui.components.SettingsGroup
import com.github.avbox.osc.ui.components.SettingsOptionRow
import com.github.avbox.osc.ui.components.SettingsRow
import com.github.avbox.osc.ui.components.VodCard
import com.github.avbox.osc.ui.components.VodPoster
import com.github.avbox.osc.ui.components.VodCardMenu
import com.github.avbox.osc.ui.components.VodCardStyle
import com.github.avbox.osc.ui.components.clearFocusOnDrag
import com.github.avbox.osc.ui.components.rememberVodCardMenuState
import com.github.avbox.osc.ui.page.jumpToSearch
import com.github.avbox.osc.ui.components.OfficialPullToRefresh
import com.github.avbox.osc.util.HomeLayout
import com.github.avbox.shared.ui.resources.*
import org.jetbrains.compose.resources.stringResource
import com.github.avbox.osc.ui.md3.Button
import com.github.avbox.osc.ui.md3.HorizontalDivider
import com.github.avbox.osc.ui.md3host.Md3MenuDefaults
import com.github.avbox.osc.ui.md3host.Md3MenuItem
import com.github.avbox.osc.ui.md3host.Md3MenuSizing
import com.github.avbox.osc.ui.md3.CircularProgressIndicator
import com.github.avbox.osc.ui.md3.SearchBarDefaults
import com.github.avbox.osc.ui.md3.Text
import com.github.avbox.osc.ui.md3.TextButton
import com.github.avbox.osc.ui.md3.Md3Theme
import com.github.avbox.osc.ui.md3.Md3Icons
import com.github.avbox.osc.ui.md3.toImageVector
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import com.github.avbox.osc.ui.PageRoute
import com.github.avbox.osc.ui.md3.Icon
import com.github.avbox.osc.ui.md3.IconButton
import com.github.avbox.osc.ui.md3.rememberSymbolPainter
import com.github.avbox.osc.ui.theme.LocalThemeConfig
import com.github.avbox.osc.ui.theme.isDark
import androidx.compose.material3.MaterialTheme
import kotlinx.coroutines.launch


/**
 * 首页 HTML 提取适配版（feat/html-home）：配色只作用于首页
 * 作用域——局部 MaterialTheme 覆盖 colorScheme，Md3Theme 与
 * material3 组件读面随之切换，其他页面/底栏不受影响。
 * 浅深跟随现主题机制（LocalThemeConfig），不恒深。
 */
@Composable
fun HomePage(
    vm: HomeViewModel,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    onOpenRecords: () -> Unit = {},
) {
    val dark = LocalThemeConfig.current.isDark(isSystemInDarkTheme())
    val scheme = homeHtmlColorScheme(dark)
    MaterialTheme(colorScheme = scheme) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(scheme.surface),
        ) {
            HomeAurora(dark = dark)
            HomePageContent(vm, contentPadding, onOpenRecords)
        }
    }
}

@Composable
private fun homeHtmlColorScheme(dark: Boolean) = MaterialTheme.colorScheme.copy(
    primary = if (dark) Color(0xFF3AA0FF) else Color(0xFF0F6FD8),
    onPrimary = if (dark) Color(0xFF001E38) else Color.White,
    primaryContainer = if (dark) Color(0xFF0B3F4E) else Color(0xFFBEECFB),
    onPrimaryContainer = if (dark) Color(0xFFD8F6FF) else Color(0xFF003A47),
    secondaryContainer = if (dark) Color(0xFF2C384C) else Color(0xFFDCE3EF),
    onSecondaryContainer = if (dark) Color(0xFFDCE3EF) else Color(0xFF0E1828),
    tertiary = if (dark) Color(0xFF4FD8FF) else Color(0xFF0B7E9C),
    onTertiary = if (dark) Color(0xFF00363D) else Color.White,
    tertiaryContainer = if (dark) Color(0xFF0B3F4E) else Color(0xFFBEECFB),
    onTertiaryContainer = if (dark) Color(0xFF4FD8FF) else Color(0xFF0B7E9C),
    background = if (dark) Color(0xFF0B1220) else Color(0xFFF4F7FB),
    onBackground = if (dark) Color(0xFFE4EAF5) else Color(0xFF0B1220),
    surface = if (dark) Color(0xFF0B1220) else Color(0xFFF4F7FB),
    onSurface = if (dark) Color(0xFFE4EAF5) else Color(0xFF0B1220),
    surfaceVariant = if (dark) Color(0xFF19263D) else Color(0xFFE7EEF7),
    onSurfaceVariant = if (dark) Color(0xFF9CAAC0) else Color(0xFF4C5A70),
    surfaceContainerLowest = if (dark) Color(0xFF070D18) else Color.White,
    surfaceContainerLow = if (dark) Color(0xFF0E1729) else Color(0xFFEEF3F9),
    surfaceContainer = if (dark) Color(0xFF121D31) else Color.White,
    surfaceContainerHigh = if (dark) Color(0xFF19263D) else Color(0xFFE7EEF7),
    surfaceContainerHighest = if (dark) Color(0xFF20304A) else Color(0xFFDCE6F2),
    outline = if (dark) Color(0xFF2E3D56) else Color(0xFFC4CEDC),
    outlineVariant = if (dark) Color(0xFF22314A) else Color(0xFFDCE6F2),
)

/** 顶部极光晕：primary/tertiary 两团径向渐变，浅色弱一档。 */
@Composable
private fun HomeAurora(dark: Boolean) {
    val primary = if (dark) Color(0xFF3AA0FF) else Color(0xFF0F6FD8)
    val tertiary = if (dark) Color(0xFF4FD8FF) else Color(0xFF0B7E9C)
    val a1 = if (dark) 0.20f else 0.13f
    val a2 = if (dark) 0.16f else 0.10f
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(460.dp),
    ) {
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(primary.copy(alpha = a1), Color.Transparent),
                center = Offset(size.width * 0.12f, -size.height * 0.25f),
                radius = size.width * 0.85f,
            ),
        )
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(tertiary.copy(alpha = a2), Color.Transparent),
                center = Offset(size.width * 0.92f, -size.height * 0.30f),
                radius = size.width * 0.80f,
            ),
        )
    }
}

@Composable
private fun HomePageContent(
    vm: HomeViewModel,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    onOpenRecords: () -> Unit = {},
) {
    val navStart = contentPadding.calculateStartPadding(LocalLayoutDirection.current)
    val navBottom = contentPadding.calculateBottomPadding()
    val screenHeightDp = LocalConfiguration.current.screenHeightDp
    val context = LocalContext.current
    val currentSource by vm.currentSource.collectAsStateWithLifecycle()
    val sources by vm.sources.collectAsStateWithLifecycle()
    val rec by vm.rec.collectAsStateWithLifecycle()
    val partitions by vm.partitions.collectAsStateWithLifecycle()
    val sorts by vm.sorts.collectAsStateWithLifecycle()
    val activeSortId by vm.activeSortId.collectAsStateWithLifecycle()
    val historyVm: HistoryViewModel = viewModel()
    val collectVm: CollectViewModel = viewModel()
    val historyItems by historyVm.items.collectAsStateWithLifecycle()
    val historyIncognito by historyVm.incognito.collectAsStateWithLifecycle()
    val playedPercents by historyVm.playedPercents.collectAsStateWithLifecycle()
    val episodeTotals by historyVm.episodeTotals.collectAsStateWithLifecycle()
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    val vodMenu = rememberVodCardMenuState(
        lookupCollected = vm::isVideoCollected,
        onCollectToggle = vm::toggleVideoCollect,
    )

    val listState = rememberLazyListState()

    val pageLoading by vm.pageLoading.collectAsStateWithLifecycle()
    val sortLoadFailed by vm.sortLoadFailed.collectAsStateWithLifecycle()
    val homeLayout by vm.homeLayout.collectAsStateWithLifecycle()
    LaunchedEffect(homeLayout) { vm.onLayoutChanged() }
    LaunchedEffect(vm) {
        vm.pageErrorEvents.collect { msg ->
            PlatformToast.show(msg, true)
        }
    }

    LaunchedEffect(vm) {
        vm.actionMessages.collect { msg ->
            PlatformToast.show(msg)
            vm.refreshPartitions()
        }
    }

    var showSourceSheet by remember { mutableStateOf(false) }
    var showConfigMenu by remember { mutableStateOf(false) }
    var showSearchSettings by remember { mutableStateOf(false) }
    val subscribes by vm.subscribeItems.collectAsStateWithLifecycle()
    val activeSubscribeIndex by vm.activeSubscribeIndex.collectAsStateWithLifecycle()
    val surfaceColor = Md3Theme.colorScheme.surface

        // 首页 A 规范版头：SearchBar 56 全宽（尾随换配置钮）
        // + 站点/换配置 AssistChip 行，去顶栏悬浮胶囊与大圆钮；
        // 搜索设置入口保留为第三 chip（功能不丢）。
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = navStart),
        ) {
            HomeHeader(
                sourceName = currentSource?.name?.takeIf { it.isNotEmpty() }
                    ?: stringResource(Res.string.home_subscription_source),
                onSearch = { PageRoute.SEARCH.start(context) },
                onOpenSource = {
                    vm.refreshSubscribes()
                    showSourceSheet = true
                },
                onSwitchConfig = {
                    vm.refreshSubscribes()
                    showConfigMenu = true
                },
                onOpenSearchSettings = { showSearchSettings = true },
                configMenu = {
                    AnchoredMenu(
                        expanded = showConfigMenu,
                        onDismissRequest = { showConfigMenu = false },
                        sizing = Md3MenuSizing(),
                        horizontalAlignment = Alignment.End,
                    ) {
                        Column(modifier = Modifier.width(280.dp)) {
                            if (subscribes.isEmpty()) {
                                Md3MenuItem(
                                    text = stringResource(Res.string.config_empty_subscribe),
                                    selected = false,
                                    onClick = { showConfigMenu = false },
                                )
                            }
                            subscribes.forEachIndexed { index, item ->
                                Md3MenuItem(
                                    text = item.name.ifEmpty { item.url },
                                    summary = if (item.name.isNotEmpty()) item.url else null,
                                    selected = index == activeSubscribeIndex,
                                    onClick = {
                                        showConfigMenu = false
                                        when {
                                            vm.isSubscribeDisabled(item) ->
                                                PlatformToast.show(
                                                    context.getString(R.string.toast_source_auto_disabled),
                                                    true,
                                                )
                                            index != activeSubscribeIndex ->
                                                vm.switchSubscribe(item)
                                        }
                                    },
                                )
                            }
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            )
                            Md3MenuItem(
                                text = stringResource(Res.string.settings_config_manage),
                                icon = Md3Icons.Symbol.AppSettings.toImageVector(),
                                showArrow = true,
                                selected = false,
                                onClick = {
                                    showConfigMenu = false
                                    ConfigManageActivity.start(context)
                                },
                            )
                        }
                    }
                },
            )
            Box(modifier = Modifier.weight(1f)) {
            val topPad = 0.dp
            when {
                pageLoading -> PosterGridSkeleton(
                    modifier = Modifier.fillMaxSize().padding(top = topPad),
                )
                sources.isEmpty() -> LoadStateBox(
                    state = LoadState.Empty,
                    emptyText = stringResource(Res.string.home_no_source),
                    errorText = "",
                    retryText = "",
                    emptyIcon = Md3Icons.Symbol.NoContent,
                    emptyAction = {
                        Button(onClick = { ConfigManageActivity.start(context) }) {
                            Text(stringResource(Res.string.config_add_subscribe))
                        }
                    },
                    modifier = Modifier.fillMaxSize(),
                )
                else -> {
                if (homeLayout == HomeLayout.Vertical) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        ProvideTmdbPosterLookup(vm) {
                            HomeGridLayout(
                                onPullRefresh = { vm.reload() },
                                sorts = sorts,
                                partitions = partitions,
                                activeSortId = activeSortId,
                                sortLoadFailed = sortLoadFailed,
                                sourceKey = currentSource?.key,
                                topPadding = topPad,
                                contentPadding = contentPadding,
                                onCardClick = { video -> handleCardClick(vm, video, context) },
                                onCardLongClick = { video -> vodMenu.show(video) },
                                onSelectSort = { vm.ensureLoaded(it) },
                                onApplyFilter = { sortId, selection ->
                                    vm.partitions.value.firstOrNull { it.sort.id.orEmpty() == sortId }
                                        ?.let { vm.applyFilter(it, selection) }
                                },
                                onRetrySort = { vm.retrySort() },
                                onRetryPartition = { sortId ->
                                    vm.partitions.value.firstOrNull { it.sort.id.orEmpty() == sortId }
                                        ?.let { vm.retryPartition(it) }
                                },
                                onLoadMore = { sortId ->
                                    vm.partitions.value.firstOrNull { it.sort.id.orEmpty() == sortId }
                                        ?.let { vm.loadMorePartition(it) }
                                },
                            )
                        }
                    }
                } else OfficialPullToRefresh(
                    // reload 后整页切 loading 态，刷新头不驻留，
                    // isRefreshing 恒 false 同旧 dragPullRefresh。
                    isRefreshing = false,
                    onRefresh = { vm.reload() },
                    // 顶端钳制：下拉不推 hero、不露 backdrop 空档。
                    clampContent = true,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(top = topPad),
                ) {
                LazyColumn(
                    state = listState,
                    // 关系统 overscroll 拉伸，顶端下拉只走钳制刷新。
                    overscrollEffect = null,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 0.dp,
                        top = 0.dp,
                        bottom = 16.dp + navBottom,
                    ),
                ) {
                    item(key = "hero") {
                        when {
                            rec.state == HomePartitionState.Ready && rec.videos.isNotEmpty() -> {
                                ProvideTmdbPosterLookup(vm) {
                                    HeroSpotlight(
                                        videos = rec.videos.take(HomeViewModel.HERO_VIDEO_COUNT),
                                        backdropColor = surfaceColor,
                                        onBackdropSeed = {},
                                        onPosterPic = {},
                                        onCardClick = { video -> handleCardClick(vm, video, context) },
                                        cardHeight = (screenHeightDp * 0.34f).dp
                                            .coerceIn(240.dp, 340.dp),
                                        modifier = Modifier.padding(
                                            start = 16.dp,
                                            end = 16.dp,
                                            top = 8.dp,
                                        ),
                                    )
                                }
                            }
                            rec.state == HomePartitionState.Loading -> {
                                // 海报骨架占 Hero 位防锚点漂移。
                                PosterRowSkeleton(
                                    modifier = Modifier
                                        .fillParentMaxWidth()
                                        .height(
                                            (screenHeightDp * 0.34f).dp
                                                .coerceIn(240.dp, 340.dp),
                                        )
                                        .padding(start = 16.dp, end = 16.dp, top = 8.dp),
                                )
                            }
                            rec.state == HomePartitionState.Error -> {
                                Box(
                                    modifier = Modifier
                                        .fillParentMaxWidth()
                                        .height(
                                            (screenHeightDp * 0.34f).dp
                                                .coerceIn(240.dp, 340.dp),
                                        )
                                        .padding(start = 16.dp, end = 16.dp, top = 8.dp)
                                        .clip(RoundedCornerShape(28.dp))
                                        .background(Md3Theme.colorScheme.surfaceContainer),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    LoadStateBox(
                                        state = LoadState.Error(),
                                        emptyText = "",
                                        errorText = stringResource(Res.string.home_load_timeout),
                                        retryText = stringResource(Res.string.common_retry),
                                        errorIcon = Md3Icons.Symbol.Error1,
                                        onRetry = { vm.loadHome() },
                                    )
                                }
                            }
                            else -> {
                                Spacer(modifier = Modifier.height(topPad + 8.dp))
                            }
                        }
                    }
                    if (!historyIncognito && historyItems.isNotEmpty()) {
                        item(key = "continue") {
                            HomeContinueRow(
                                items = historyItems.take(10),
                                playedPercents = playedPercents,
                                episodeTotals = episodeTotals,
                                onOpenAll = onOpenRecords,
                                onOpenItem = { item ->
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
                                modifier = Modifier.padding(start = navStart),
                            )
                        }
                    }
                    item(key = "cats") {
                        HomeCategoryChips(
                            sorts = sorts,
                            onOpenSort = { sort -> PartitionListActivity.startForPartition(context, sort) },
                            modifier = Modifier.padding(start = navStart),
                        )
                    }
                    if (rec.state != HomePartitionState.Empty &&
                        (rec.state == HomePartitionState.Loading ||
                            rec.videos.size > HomeViewModel.HERO_VIDEO_COUNT)
                    ) {
                        item(key = "rec") {
                            ProvideTmdbPosterLookup(vm) {
                                PartitionSection(
                                    title = stringResource(Res.string.home_recommend),
                                    state = rec.state,
                                    videos = rec.videos.drop(HomeViewModel.HERO_VIDEO_COUNT),
                                    onLoadMore = {},
                                    onCardClick = { video -> handleCardClick(vm, video, context) },
                                    onCardLongClick = { video -> vodMenu.show(video) },
                                    modifier = Modifier.padding(start = navStart),
                                )
                            }
                        }
                    }
                    if (sortLoadFailed) {
                        item(key = "sort_error") {
                            LoadStateBox(
                                state = LoadState.Error(),
                                emptyText = "",
                                errorText = stringResource(Res.string.common_load_failed_network),
                                retryText = stringResource(Res.string.common_retry),
                                errorIcon = Md3Icons.Symbol.Error1,
                                onRetry = { vm.retrySort() },
                                modifier = Modifier
                                    .fillParentMaxWidth()
                                    .padding(start = navStart),
                            )
                        }
                    }
                    itemsIndexed(partitions, key = { index, p -> index.toString() + "_" + p.sort.id.orEmpty() }) { _, p ->
                        ProvideTmdbPosterLookup(vm) {
                            PartitionSection(
                                title = p.sort.name ?: "",
                                state = p.state,
                                videos = p.videos,
                                onLoadMore = { vm.loadMorePartition(p) },
                                onCardClick = { video -> handleCardClick(vm, video, context) },
                                onCardLongClick = { video -> vodMenu.show(video) },
                                onOpenAll = {
                                    PartitionListActivity.startForPartition(context, p.sort)
                                },
                                onRetry = { vm.retryPartition(p) },
                                modifier = Modifier.padding(start = navStart),
                            )
                        }
                    }
                }
                }
            }
            }
            }
        }

    if (showSourceSheet) {
        AVBoxBottomSheet(
            onDismissRequest = { showSourceSheet = false },
            modifier = Modifier.heightIn(max = (screenHeightDp * 0.9f).dp),
            title = stringResource(Res.string.home_subscription_source),
            // 第四批统一：同其他底抽屉玻璃采样透海报
            // （旧注释称同搜索设置口径有误，搜索设置实为采样）。
            isScrollable = false,
        ) {
            val dismissAnimated = LocalSheetDismiss.current
            val keyboard = LocalSoftwareKeyboardController.current
            val focusManager = LocalFocusManager.current
            var query by remember { mutableStateOf("") }
            val filtered = remember(sources, query) { SiteSearch.filter(sources, query) }
            val listState = rememberLazyListState()
            val selectedIndex = filtered.indexOfFirst { it.key == currentSource?.key }
            LaunchedEffect(query.isEmpty()) {
                if (query.isEmpty() && selectedIndex > 0) listState.scrollToItem(selectedIndex)
            }
            SearchField(
                query = query,
                onQueryChange = { query = it },
                onSearch = { keyboard?.hide() },
                hint = stringResource(Res.string.home_site_search_hint),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
                    // SearchBar 56 高（全规范批 5）。
                    .height(SearchBarDefaults.InputFieldMinHeight),
                // 配置切换已收至顶栏右钮小弹窗，站点抽屉只管
                // 配置内站点（搜索框尾部订阅下拉已删，与小弹窗
                // 重复、原版亦已删）。
            )
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp)
                    .clearFocusOnDrag(focusManager)
                    .pointerInput(focusManager) {
                        detectTapGestures(onTap = { focusManager.clearFocus() })
                    },
                contentPadding = PaddingValues(bottom = 16.dp),
            ) {
                if (filtered.isEmpty()) {
                    item {
                        LoadStateBox(
                            state = LoadState.Empty,
                            emptyText = stringResource(
                                if (query.isEmpty()) Res.string.config_empty_subscribe else Res.string.home_site_search_empty,
                            ),
                            errorText = "",
                            retryText = "",
                            emptyIcon = Md3Icons.Symbol.NoContent,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp),
                        )
                    }
                }
                itemsIndexed(filtered) { index, bean ->
                    val selected = bean.key == currentSource?.key
                    SettingsCard(
                        position = when {
                            filtered.size == 1 -> SettingsCardPosition.SINGLE
                            index == 0 -> SettingsCardPosition.FIRST
                            index == filtered.size - 1 -> SettingsCardPosition.LAST
                            else -> SettingsCardPosition.MIDDLE
                        },
                        // 分组段无行间隙、白卡面（官方 groupedCardItems）。
                        color = Md3Theme.colorScheme.surfaceContainer,
                    ) {
                        SettingsOptionRow(
                            title = bean.name ?: bean.key.orEmpty(),
                            selected = selected,
                            onClick = {
                                if (!selected) {
                                    vm.switchSource(bean)
                                }
                                dismissAnimated()
                            },
                        )
                    }
                }
                item {
                    SettingsGroup(title = null, modifier = Modifier.padding(top = 20.dp), cardHorizontalPadding = 0.dp) {
                        SettingsCard(
                            position = SettingsCardPosition.SINGLE,
                        ) {
                            SettingsRow(
                                title = stringResource(Res.string.settings_config_manage),
                                onClick = {
                                    dismissAnimated()
                                    ConfigManageActivity.start(context)
                                },
                            )
                        }
                    }
                }
            }
        }
    }

    if (showSearchSettings) {
        val searchSources by vm.searchSources.collectAsStateWithLifecycle()
        val searchSettings by vm.searchSettings.collectAsStateWithLifecycle()
        SearchSettingsSheet(
            sources = searchSources.sources,
            selected = searchSources.pickedKeys,
            onApplySelection = { vm.applySourceSelection(it) },
            exactMatch = searchSettings.exactMatch,
            onExactMatchChange = vm::setExactMatch,
            homeLayout = homeLayout,
            onHomeLayoutChange = vm::setHomeLayout,
            onDismiss = { showSearchSettings = false },
        )
    }

    val menuContext = LocalContext.current
    VodCardMenu(vodMenu) { menuContext.jumpToSearch(it) }
}

private fun handleCardClick(vm: HomeViewModel, video: Movie.Video, context: android.content.Context) {
    context.dispatchVodCardClick(video, onAction = { vm.handleAction(it) })
}

@Composable
private fun PartitionSection(
    title: String,
    state: HomePartitionState,
    videos: List<Movie.Video>,
    onLoadMore: () -> Unit,
    onCardClick: (Movie.Video) -> Unit,
    onCardLongClick: (Movie.Video) -> Unit,
    onOpenAll: (() -> Unit)? = null,
    onRetry: (() -> Unit)? = null,
    cardWidth: Dp = 110.dp,
    modifier: Modifier = Modifier,
) {
    // B 案：分区不带不透明底，种子色晕由 backdrop 延入内容区
    // 淡至 surface；滚过 hero 后 backdrop 已淡至 surface，
    // 标题/剧名不压海报色。
    // 对齐层次：分区上距 16dp，标题/卡首张左 inset
    // 统一 16dp 一条线，「全部」右 inset 同为 16dp；
    // 卡剧名居中卡宽（VodCard Stacked）。
    Column(modifier = modifier.padding(top = 16.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                // 底距 8→12：「全部」胶囊阴影下扩预留，避免影尾
                // 被下方海报卡盖切。
                .padding(end = 16.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // 分区标题 title4 18sp Bold onBackground，与分类
            // 小标题 subtitle 14sp 灰、卡名 body2 14sp 拉开层次。
            Text(
                text = title,
                style = Md3Theme.textStyles.section,
                color = Md3Theme.colorScheme.onBackground,
                maxLines = 1,
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 16.dp),
            )
            if (onOpenAll != null) {
                // 胶囊尾箭头全站去除（M9）：「全部」只留文字。
                HomeCapsule(
                    text = stringResource(Res.string.common_all),
                    onClick = onOpenAll,
                )
            }
        }
        when (state) {
            HomePartitionState.Idle -> Unit

            HomePartitionState.Loading -> PosterRowSkeleton(
                cardWidth = cardWidth,
                modifier = Modifier.fillMaxWidth(),
            )

            HomePartitionState.Empty -> LoadStateBox(
                state = LoadState.Empty,
                emptyText = stringResource(Res.string.common_empty_content),
                errorText = "",
                retryText = "",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
            )

            HomePartitionState.Error -> LoadStateBox(
                state = LoadState.Error(),
                emptyText = "",
                errorText = stringResource(Res.string.common_load_failed_network),
                retryText = stringResource(Res.string.common_retry),
                onRetry = onRetry,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
            )

            HomePartitionState.Ready -> {
                val videoKeys = remember(videos) { videos.uniqueLazyKeys { it.id.orEmpty() } }
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    itemsIndexed(
                        videos,
                        key = { index, _ -> videoKeys.getOrElse(index) { "__idx_$index" } },
                    ) { index, video ->
                        VodCard(
                            video = video,
                            onClick = { onCardClick(video) },
                            onLongClick = { onCardLongClick(video) },
                            modifier = Modifier.width(cardWidth),
                            style = VodCardStyle.Stacked,
                            cornerRadius = if (index % 2 == 0) 28.dp else 14.dp,
                        )
                    }
                    item(key = "more_$title") {
                        LaunchedEffect(videos.size) { onLoadMore() }
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeCategoryChips(
    sorts: List<MovieSort.SortData>,
    onOpenSort: (MovieSort.SortData) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (sorts.isEmpty()) return
    // A 版分类行：FilterChip 32 带勾（首项选中态），
    // 去「全部分类」小标题字阶倒挂。
    LazyRow(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier.padding(top = 16.dp),
    ) {
        itemsIndexed(sorts) { index, sort ->
            Md3Chip(
                label = sort.name ?: "",
                selected = index == 0,
                selectable = true,
                capsule = false,
                onClick = { onOpenSort(sort) },
            )
        }
    }
}

@Composable
private fun HomeCapsule(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // 分区「全部」MD3 TextButton（primary 文字，触控 48）。
    TextButton(
        text = text,
        onClick = onClick,
        modifier = modifier,
        minHeight = 48.dp,
    )
}


/**
 * 首页 A 规范版头：MD3 SearchBar 56 全宽入口（leading 搜索
 * 图标、占位「搜索片名、演员 · 站点」、尾随换配置 IconButton
 * 48）+ AssistChip 行（站点切换 / 换配置 / 首页和搜索）。
 * SearchBar 为入口形态：点按进搜索页（历史/联想在搜索页
 * SearchBar 展开态承接），不在首页开键盘。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeHeader(
    sourceName: String,
    onSearch: () -> Unit,
    onOpenSource: () -> Unit,
    onSwitchConfig: () -> Unit,
    onOpenSearchSettings: () -> Unit,
    configMenu: @Composable () -> Unit,
) {
    val colors = Md3Theme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                top = WindowInsets.statusBars.asPaddingValues()
                    .calculateTopPadding() + 8.dp,
                start = 16.dp,
                end = 16.dp,
            ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(SearchBarDefaults.InputFieldMinHeight)
                .clip(CircleShape)
                .background(colors.surfaceContainerHigh)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = LocalIndication.current,
                    role = Role.Button,
                    onClick = onSearch,
                )
                .padding(start = 16.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painter = rememberSymbolPainter(Md3Icons.Symbol.Search),
                contentDescription = null,
                tint = colors.onSurfaceVariant,
                modifier = Modifier.size(24.dp),
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = stringResource(Res.string.search_field_hint) +
                    " · " + sourceName,
                style = Md3Theme.textStyles.bodyLarge,
                color = colors.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            IconButton(onClick = onSwitchConfig) {
                Icon(
                    painter = rememberSymbolPainter(Md3Icons.Symbol.Replace),
                    contentDescription = stringResource(
                        Res.string.home_switch_config,
                    ),
                    tint = colors.onSurfaceVariant,
                    modifier = Modifier.size(24.dp),
                )
            }
        }
        Box(modifier = Modifier.fillMaxWidth()) {
            LazyRow(
                modifier = Modifier.padding(top = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                item {
                AssistChip(
                    onClick = onOpenSource,
                    label = {
                        Text(
                            text = sourceName,
                            style = Md3Theme.textStyles.labelLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    trailingIcon = {
                        Icon(
                            painter = rememberSymbolPainter(
                                Md3Icons.Symbol.ChevronForward,
                            ),
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                    },
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = colors.secondaryContainer,
                        labelColor = colors.onSecondaryContainer,
                        trailingIconContentColor = colors.onSecondaryContainer,
                    ),
                    border = null,
                )
                }
                item {
                AssistChip(
                    onClick = onSwitchConfig,
                    label = {
                        Text(
                            text = stringResource(Res.string.home_switch_config),
                            style = Md3Theme.textStyles.labelLarge,
                            maxLines = 1,
                        )
                    },
                    leadingIcon = {
                        Icon(
                            painter = rememberSymbolPainter(Md3Icons.Symbol.Replace),
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                    },
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = colors.surfaceContainerLow,
                        labelColor = colors.onSurface,
                        leadingIconContentColor = colors.onSurfaceVariant,
                    ),
                    border = null,
                )
                }
                item {
                AssistChip(
                    onClick = onOpenSearchSettings,
                    label = {
                        Text(
                            text = stringResource(
                                Res.string.home_search_settings_title,
                            ),
                            style = Md3Theme.textStyles.labelLarge,
                            maxLines = 1,
                        )
                    },
                    leadingIcon = {
                        Icon(
                            painter = rememberSymbolPainter(Md3Icons.Symbol.More),
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                    },
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = colors.surfaceContainerLow,
                        labelColor = colors.onSurface,
                        leadingIconContentColor = colors.onSurfaceVariant,
                    ),
                    border = null,
                )
                }
            }
            Box(modifier = Modifier.align(Alignment.BottomEnd)) {
                configMenu()
            }
        }
    }
}

/**
 * 首页继续观看行（HTML 适配版新增）：真实观看记录横滑卡，
 * 无记录时调用方整行隐藏。进度 = 已播百分比优先，次之
 * 集数进度；文案只用真实集数/百分比，不编剩余分钟。
 */
@Composable
private fun HomeContinueRow(
    items: List<VodInfo>,
    playedPercents: Map<String, Int>,
    episodeTotals: Map<String, Int>,
    onOpenAll: () -> Unit,
    onOpenItem: (VodInfo) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.padding(top = 20.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(end = 16.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(Res.string.records_continue_watching),
                style = Md3Theme.textStyles.section,
                color = Md3Theme.colorScheme.onBackground,
                maxLines = 1,
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 16.dp),
            )
            HomeCapsule(
                text = stringResource(Res.string.common_all),
                onClick = onOpenAll,
            )
        }
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            itemsIndexed(items, key = { index, item ->
                (item.sourceKey.orEmpty() + "_" + item.id.orEmpty() + "_" + index)
            }) { _, item ->
                val key = com.github.avbox.osc.util.VodKeys.of(item.sourceKey, item.id)
                val percent = playedPercents[key]
                val total = episodeTotals[key]
                val progress = percent?.let { it / 100f }
                    ?: total?.takeIf { it > 0 }?.let {
                        (item.playIndex + 1).coerceIn(1, it).toFloat() / it
                    }
                    ?: 0f
                Column(
                    modifier = Modifier
                        .width(174.dp)
                        .clickable { onOpenItem(item) },
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(98.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(Md3Theme.colorScheme.surfaceContainer),
                    ) {
                        VodPoster(
                            name = item.name,
                            pic = item.pic,
                            year = item.year,
                            sourceKey = item.sourceKey,
                            tmdbCacheOnly = true,
                            altName = item.en,
                            modifier = Modifier.fillMaxSize(),
                        )
                        if (progress > 0f) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .fillMaxWidth()
                                    .height(4.dp)
                                    .background(Color.White.copy(alpha = 0.35f)),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(progress.coerceIn(0f, 1f))
                                        .height(4.dp)
                                        .background(
                                            MaterialTheme.colorScheme.tertiary,
                                        ),
                                )
                            }
                        }
                    }
                    Text(
                        text = item.name.orEmpty(),
                        style = Md3Theme.textStyles.titleSmall,
                        color = Md3Theme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                    val meta = homeContinueMeta(item, percent)
                    if (meta.isNotEmpty()) {
                        Text(
                            text = meta,
                            style = Md3Theme.textStyles.bodySmall,
                            color = Md3Theme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(top = 2.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun homeContinueMeta(item: VodInfo, percent: Int?): String {
    val episode = when {
        item.playNote.isEmpty() -> item.note.orEmpty()
        item.playNote.any { it.isDigit() } ->
            stringResource(Res.string.history_episode_num, item.playIndex + 1)
        else -> item.playNote
    }
    val watched = percent?.let { stringResource(Res.string.history_see_percent, it) }
    return listOf(episode, watched.orEmpty())
        .filter { it.isNotEmpty() }
        .joinToString(" · ")
}
