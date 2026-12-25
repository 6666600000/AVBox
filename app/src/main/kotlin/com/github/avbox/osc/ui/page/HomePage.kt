package com.github.avbox.osc.ui.page

import com.github.avbox.osc.ui.platform.PlatformToast
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.sp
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
import androidx.compose.ui.unit.coerceIn
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.github.avbox.osc.R
import com.github.avbox.osc.bean.Movie
import com.github.avbox.osc.bean.MovieSort
import com.github.avbox.osc.util.SiteSearch
import com.github.avbox.osc.ui.ConfigManageActivity
import com.github.avbox.osc.ui.PartitionListActivity
import com.github.avbox.osc.ui.uniqueLazyKeys
import com.github.avbox.osc.ui.commonSitePrefix
import com.github.avbox.osc.ui.displaySiteName
import com.github.avbox.osc.ui.components.AVBoxBottomSheet
import com.github.avbox.osc.ui.components.AnchoredMenu
import com.github.avbox.osc.ui.components.HeroSpotlight
import com.github.avbox.osc.ui.components.heroSpotlightHeight
import com.github.avbox.osc.ui.components.LoadState
import com.github.avbox.osc.ui.components.ProvideTmdbPosterLookup
import com.github.avbox.osc.ui.components.LoadStateBox
import com.github.avbox.osc.ui.components.Md3Chip
import com.github.avbox.osc.ui.components.HeroSkeleton
import com.github.avbox.osc.ui.components.HomePageSkeleton
import com.github.avbox.osc.ui.components.PosterRowSkeleton
import com.github.avbox.osc.ui.components.LocalSheetDismiss
import com.github.avbox.osc.ui.components.SearchField
import com.github.avbox.osc.ui.components.SettingsCard
import com.github.avbox.osc.ui.components.SettingsCardPosition
import com.github.avbox.osc.ui.components.SettingsGroup
import com.github.avbox.osc.ui.components.SettingsRow
import com.github.avbox.osc.ui.components.VodCard
import com.github.avbox.osc.ui.components.VodCardMenu
import com.github.avbox.osc.ui.components.VodCardStyle
import com.github.avbox.osc.ui.components.clearFocusOnDrag
import com.github.avbox.osc.ui.components.rememberVodCardMenuState
import com.github.avbox.osc.ui.page.configHostLabel
import com.github.avbox.osc.ui.page.jumpToSearch
import com.github.avbox.osc.ui.components.OfficialPullToRefresh
import com.github.avbox.shared.ui.resources.*
import org.jetbrains.compose.resources.stringResource
import com.github.avbox.osc.ui.md3.Button
import com.github.avbox.osc.ui.md3.ButtonDefaults
import com.github.avbox.osc.ui.md3host.Md3MenuDefaults
import com.github.avbox.osc.ui.md3host.Md3MenuGroup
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
import androidx.compose.material3.ExperimentalMaterial3Api
import com.github.avbox.osc.ui.PageRoute
import com.github.avbox.osc.ui.md3.Icon
import com.github.avbox.osc.ui.md3.IconButton
import com.github.avbox.osc.ui.md3.rememberSymbolPainter


@Composable
fun HomePage(
    vm: HomeViewModel,
    contentPadding: PaddingValues = PaddingValues(0.dp),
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
    val vodMenu = rememberVodCardMenuState(
        lookupCollected = vm::isVideoCollected,
        onCollectToggle = vm::toggleVideoCollect,
    )

    val listState = rememberLazyListState()

    val pageLoading by vm.pageLoading.collectAsStateWithLifecycle()
    val sortLoadFailed by vm.sortLoadFailed.collectAsStateWithLifecycle()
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
    val subscribes by vm.subscribeItems.collectAsStateWithLifecycle()
    val activeSubscribeIndex by vm.activeSubscribeIndex.collectAsStateWithLifecycle()
    val surfaceColor = Md3Theme.colorScheme.surface

        // 首页头 A 双图标钮：SearchBar 48 全宽，右端站点+配置
        // 双钮，下方 chip 行已删。
        // 「首页和搜索」入口已删（2026-12-24）：精准/站点选择
        // 迁搜索页，海报样式分段删除、首页固定沉浸。
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(surfaceColor)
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
                configMenu = {
                    // MD3ex 分组菜单：配置组 + 管理组独立分组面，
                    // 组间 8 空隙无分隔线，首尾项圆角分段。
                    AnchoredMenu(
                        expanded = showConfigMenu,
                        onDismissRequest = { showConfigMenu = false },
                        sizing = Md3MenuSizing(),
                        horizontalAlignment = Alignment.End,
                        grouped = true,
                    ) {
                        Column(modifier = Modifier.widthIn(max = 260.dp)) {
                            Md3MenuGroup {
                                if (subscribes.isEmpty()) {
                                    Md3MenuItem(
                                        text = stringResource(Res.string.config_empty_subscribe),
                                        selected = false,
                                        onClick = { showConfigMenu = false },
                                    )
                                }
                                subscribes.forEachIndexed { index, item ->
                                    // 无名称（空或落库为 URL 本身）主行
                                    // 显 host、副行完整 URL 单行中间
                                    // 省略，不再主副重复同一 URL。
                                    val unnamed = item.name.isEmpty() ||
                                        item.name == item.url
                                    Md3MenuItem(
                                        text = if (unnamed) {
                                            configHostLabel(item.url)
                                        } else {
                                            item.name
                                        },
                                        summary = item.url,
                                        selected = index == activeSubscribeIndex,
                                        position = Md3MenuDefaults.itemPosition(
                                            index,
                                            subscribes.size,
                                        ),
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
                            }
                            Spacer(modifier = Modifier.height(Md3MenuDefaults.GroupSpacing))
                            Md3MenuGroup {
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
                    }
                },
            )
            Box(modifier = Modifier.weight(1f)) {
            val topPad = 0.dp
            when {
                // ⑪ 整页骨架与真页同构：hero 单块同槽 +
                // caption 条 + 分类/分区占位，不再 3 列网格跳位。
                pageLoading -> HomePageSkeleton(
                    heroHeight = heroSpotlightHeight(screenHeightDp),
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
                OfficialPullToRefresh(
                    // reload 后整页切 loading 态，刷新头不驻留，
                    // isRefreshing 恒 false 同旧 dragPullRefresh。
                    isRefreshing = false,
                    onRefresh = { vm.reload() },
                    // 下拉内容不位移，指示器浮层（见 PullRefresh）。
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(top = topPad),
                ) {
                LazyColumn(
                    state = listState,
                    // 关系统 overscroll 拉伸，顶端下拉只走浮层指示刷新。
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
                                        cardHeight = heroSpotlightHeight(screenHeightDp),
                                        modifier = Modifier.padding(
                                            start = 16.dp,
                                            end = 16.dp,
                                            top = 12.dp,
                                        ),
                                    )
                                }
                            }
                            rec.state == HomePartitionState.Loading -> {
                                // ⑪ hero 骨架单块圆角 28 同槽 +
                                // caption 条（原横滑大卡与真页不同构）。
                                HeroSkeleton(
                                    modifier = Modifier
                                        .fillParentMaxWidth()
                                        .height(heroSpotlightHeight(screenHeightDp))
                                        .padding(start = 16.dp, end = 16.dp, top = 12.dp),
                                )
                            }
                            rec.state == HomePartitionState.Error -> {
                                Box(
                                    modifier = Modifier
                                        .fillParentMaxWidth()
                                        .height(heroSpotlightHeight(screenHeightDp))
                                        .padding(start = 16.dp, end = 16.dp, top = 12.dp)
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
                                Spacer(modifier = Modifier.height(topPad + 12.dp))
                            }
                        }
                    }
                    item(key = "cats") {
                        HomeCategoryChips(
                            sorts = sorts,
                            onOpenSort = { sort -> PartitionListActivity.startForPartition(context, sort) },
                        )
                    }
                    if (rec.state != HomePartitionState.Empty &&
                        (rec.state == HomePartitionState.Loading ||
                            rec.videos.size > HomeViewModel.HERO_VIDEO_COUNT)
                    ) {
                        item(key = "rec") {
                            ProvideTmdbPosterLookup(vm) {
                                val recommendTitle =
                                    stringResource(Res.string.home_recommend)
                                PartitionSection(
                                    title = recommendTitle,
                                    state = rec.state,
                                    videos = rec.videos.drop(HomeViewModel.HERO_VIDEO_COUNT),
                                    onLoadMore = {},
                                    onCardClick = { video -> handleCardClick(vm, video, context) },
                                    onCardLongClick = { video -> vodMenu.show(video) },
                                    // 推荐补「全部」与分区同 affordance：
                                    // 打开推荐全量网格（hero 五张一并）。
                                    onOpenAll = {
                                        PartitionListActivity.startForSearch(
                                            context,
                                            rec.videos,
                                            recommendTitle,
                                        )
                                    },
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
                                compact = true,
                                modifier = Modifier.fillParentMaxWidth(),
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
        var query by remember { mutableStateOf("") }
        val filtered = remember(sources, query) { SiteSearch.filter(sources, query) }
        // B 双列胶囊：全站共享同一「订阅 | 站点」前缀时
        // 前缀提为组名、胶囊只显短名（同搜索页口径）；
        // 前缀不一保留全名，避免同名站点无法区分。
        val commonPrefix = remember(filtered) {
            commonSitePrefix(filtered.map { it.name ?: it.key.orEmpty() })
        }
        AVBoxBottomSheet(
            onDismissRequest = { showSourceSheet = false },
            // 标题行自渲染：左标题右计数（B 案），官方标题槽留空。
            title = null,
            headerContent = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(Res.string.home_subscription_source),
                        style = Md3Theme.textStyles.titleLarge,
                        color = Md3Theme.colorScheme.onSurface,
                        maxLines = 1,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = listOfNotNull(
                            commonPrefix,
                            stringResource(Res.string.home_site_count, filtered.size),
                        ).joinToString(" · "),
                        style = Md3Theme.textStyles.bodySmall,
                        color = Md3Theme.colorScheme.onSurfaceVariantSummary,
                        maxLines = 1,
                    )
                }
            },
            isScrollable = false,
        ) {
            val dismissAnimated = LocalSheetDismiss.current
            val keyboard = LocalSoftwareKeyboardController.current
            val focusManager = LocalFocusManager.current
            val sheetListState = rememberLazyListState()
            val selectedIndex = filtered.indexOfFirst { it.key == currentSource?.key }
            LaunchedEffect(query.isEmpty()) {
                if (query.isEmpty() && selectedIndex > 0) {
                    sheetListState.scrollToItem(selectedIndex / 2)
                }
            }
            SearchField(
                query = query,
                onQueryChange = { query = it },
                onSearch = { keyboard?.hide() },
                hint = stringResource(Res.string.home_site_search_hint),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
                    .height(SearchBarDefaults.InputFieldMinHeight),
            )
            if (commonPrefix != null && filtered.isNotEmpty()) {
                Text(
                    text = commonPrefix,
                    style = Md3Theme.textStyles.labelMedium,
                    color = Md3Theme.colorScheme.onSurfaceVariantSummary,
                    maxLines = 1,
                    modifier = Modifier.padding(bottom = 8.dp),
                )
            }
            LazyColumn(
                state = sheetListState,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp)
                    .clearFocusOnDrag(focusManager)
                    .pointerInput(focusManager) {
                        detectTapGestures(onTap = { focusManager.clearFocus() })
                    },
                contentPadding = PaddingValues(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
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
                            compact = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp),
                        )
                    }
                }
                // 双列等宽胶囊（B 案）：高 44、列距 8、行距 10，
                // 选中 secondaryContainer 底+勾（Md3Chip 真源），
                // 末行单项右列空格占位保等宽。
                itemsIndexed(filtered.chunked(2), key = { i, row -> i.toString() + "_" + row.first().key.orEmpty() }) { _, rowItems ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        rowItems.forEach { bean ->
                            val selected = bean.key == currentSource?.key
                            Md3Chip(
                                label = displaySiteName(
                                    bean.name ?: bean.key.orEmpty(),
                                    commonPrefix,
                                ),
                                selected = selected,
                                onClick = {
                                    if (!selected) {
                                        vm.switchSource(bean)
                                    }
                                    dismissAnimated()
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp),
                                capsule = true,
                            )
                        }
                        if (rowItems.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
                item {
                    SettingsGroup(title = null, modifier = Modifier.padding(top = 10.dp), cardHorizontalPadding = 0.dp) {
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
    modifier: Modifier = Modifier,
) {
    // B 案：分区不带不透明底，种子色晕由 backdrop 延入内容区
    // 淡至 surface；滚过 hero 后 backdrop 已淡至 surface，
    // 标题/剧名不压海报色。
    // 对齐层次：② 分区上距 24dp（组间节奏），标题/卡首张左 inset
    // 统一 16dp 一条线，「全部」右 inset 同为 16dp；
    // 卡剧名左对齐与标题同 16 左线（VodCard Stacked）。
    BoxWithConstraints(modifier = modifier.padding(top = 24.dp)) {
    // ⑧ 卡宽多扣 20（393 机型约 106）：第 4 张露约 20dp
    // peek 明确可横滑，不再 4dp 碎边；窄屏下限 96、
    // 宽屏上限 128。
    val cardWidth = ((maxWidth - 32.dp - 24.dp - 20.dp) / 3f).coerceIn(96.dp, 128.dp)
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                // end 4 + TextButton 横内距 12 = 文字右缘 16，
                // 与卡右缘/标题左 16 同线；⑦ 行高 44→40
                // （去 bottom 4，40 按钮承接）。
                .padding(end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // ⑦ 分区标题 20 SemiBold/26 onBackground，与
            // hero 28、卡名 14 拉开层次不抢。
            Text(
                text = title,
                style = Md3Theme.textStyles.sectionRefined,
                color = Md3Theme.colorScheme.onBackground,
                maxLines = 1,
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 16.dp),
            )
            if (onOpenAll != null) {
                // 胶囊尾箭头全站去除（M9）：「全部」只留文字；
                // 下沉 3 与 20 标题基线齐（13 字居中补偿）。
                HomeCapsule(
                    text = stringResource(Res.string.common_all),
                    onClick = onOpenAll,
                    modifier = Modifier.padding(top = 3.dp),
                )
            }
        }
        // 标题-卡距 12：行高 40 内标题底余约 7 + 4 ≈ 11-12。
        Spacer(modifier = Modifier.height(4.dp))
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
                compact = true,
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
                compact = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
            )

            HomePartitionState.Ready -> {
                val videoKeys = remember(videos) { videos.uniqueLazyKeys { it.id.orEmpty() } }
                val rowState = rememberLazyListState()
                Box {
                LazyRow(
                    state = rowState,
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
                        )
                    }
                    item(key = "more_$title") {
                        LaunchedEffect(videos.size) { onLoadMore() }
                    }
                }
                // peek 右缘渐隐：可横滑时第 4 卡露边渐隐至
                // surface，不再硬切；滑到底自动消失。
                if (rowState.canScrollForward) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .fillMaxHeight()
                            .width(36.dp)
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        Color.Transparent,
                                        Md3Theme.colorScheme.surface,
                                    ),
                                ),
                            ),
                    )
                }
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
    // 分类行 chip 36 胶囊 + 尾箭头（导航 affordance，
    // 不再误读筛选器），触控扩 48；container 面去描边，
    // 点按跳分区列表页，无选中语义不染选中色。
    LazyRow(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier.padding(top = 16.dp),
    ) {
        itemsIndexed(sorts, key = { i, s -> i.toString() + "_" + s.id.orEmpty() }) { _, sort ->
            Md3Chip(
                label = sort.name ?: "",
                selected = false,
                selectable = false,
                capsule = true,
                chipHeight = 36.dp,
                trailingChevron = true,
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
    // 分区「全部」TextButton：⑦⑫ 13 Medium 次级灰，
    // primary 蓝只留主操作（cookie/hero pill/底栏搜索）。
    TextButton(
        text = text,
        onClick = onClick,
        modifier = modifier,
        // MD3 TextButton 高 40，触控由 M3 最小交互尺寸扩到 48。
        minHeight = 40.dp,
        colors = ButtonDefaults.textButtonColors(
            textColor = Md3Theme.colorScheme.onSurfaceVariant,
        ),
        textStyle = Md3Theme.textStyles.labelLarge.copy(
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
        ),
    )
}


/**
 * 首页头（A 双图标钮）：MD3 SearchBar 48 全宽入口，占位
 * 「搜索片名、演员」，右端站点钮（live_tv）+ 配置钮
 * （swap_horiz）各 48 触控、图标 22、钮面白（深 #2C2C2E）
 * 图标次级灰（①⑫ 选中蓝只留底栏 pill）；栏面 container
 * 与底栏同档、搜索图标 22、占位 15；
 * 原下方两 AssistChip 行已删，hero 随之上移。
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
        // 搜索入口与尾随换配置钮为同级可点区，不嵌套：
        // 左区整块 Role.Button 进搜索页，右钮独立语义。
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(SearchBarDefaults.InputFieldMinHeight)
                .clip(CircleShape)
                .background(colors.surfaceContainer)
                .padding(end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = LocalIndication.current,
                        role = Role.Button,
                        onClick = onSearch,
                    )
                    .padding(start = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    painter = rememberSymbolPainter(Md3Icons.Symbol.Search),
                    contentDescription = null,
                    tint = colors.onSurfaceVariant,
                    modifier = Modifier.size(22.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = stringResource(Res.string.search_field_hint),
                    style = Md3Theme.textStyles.bodyLarge.copy(fontSize = 15.sp),
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
            }
            // A 双图标钮：站点（live_tv）+ 配置（swap_horiz），
            // 各 48 触控、图标 22；钮面浅白/深 containerHigh
            // （#2C2C2E），不再选中蓝底。
            val buttonFace = if (colors.surface.luminance() < 0.5f) {
                colors.surfaceContainerHigh
            } else {
                colors.surface
            }
            IconButton(
                onClick = onOpenSource,
                backgroundColor = buttonFace,
            ) {
                Icon(
                    painter = rememberSymbolPainter(
                        Md3Icons.Symbol.ShortVideo,
                        defaultSize = 20.dp,
                    ),
                    contentDescription = sourceName,
                    tint = colors.onSurface,
                    modifier = Modifier.size(20.dp),
                )
            }
            // 双钮分隔线 + 墨量统一：live_tv 实心块 20、
            // swap_horiz 箭头细放大 24，同 onSurface。
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(20.dp)
                    .background(colors.dividerLine),
            )
            IconButton(
                onClick = onSwitchConfig,
                backgroundColor = buttonFace,
            ) {
                Icon(
                    painter = rememberSymbolPainter(
                        Md3Icons.Symbol.Replace,
                        defaultSize = 24.dp,
                    ),
                    contentDescription = stringResource(
                        Res.string.home_switch_config,
                    ),
                    tint = colors.onSurface,
                    modifier = Modifier.size(24.dp),
                )
            }
        }
        // 配置小弹窗锚点：贴搜索栏右下（原 chip 行位置已删）。
        Box(modifier = Modifier.fillMaxWidth()) {
            Box(modifier = Modifier.align(Alignment.BottomEnd)) {
                configMenu()
            }
        }
    }
}
