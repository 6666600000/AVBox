package com.github.avbox.osc.ui.page

import com.github.avbox.osc.ui.platform.PlatformToast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import kotlinx.coroutines.flow.first
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.style.TextOverflow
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
import com.github.avbox.osc.ui.md3host.OfficialMenuActionItem
import com.github.avbox.osc.ui.md3host.OfficialMenuGroup
import com.github.avbox.osc.ui.md3host.OfficialMenuPopup
import com.github.avbox.osc.ui.md3host.OfficialSelectableMenuItem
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
import com.github.avbox.osc.ui.components.VodPoster
import com.github.avbox.osc.ui.components.crossfadeTransition
import com.github.avbox.osc.ui.components.motionEffectsSpec
import com.github.avbox.osc.ui.components.motionFastEffectsSpec
import com.github.avbox.osc.ui.components.motionFastSpatialSpec
import com.github.avbox.osc.ui.components.motionSpatialSpec
import com.github.avbox.osc.ui.ConnectedSegmentGroup
import com.github.avbox.osc.ui.ConnectedSegmentOption
import com.github.avbox.osc.ui.WindowSize
import com.github.avbox.osc.util.EpisodeText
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
import com.github.avbox.osc.ui.md3.Md3Spacing
import com.github.avbox.osc.ui.md3.LocalWavyAnimationEnabled
import com.github.avbox.osc.ui.md3.WavyProgressIndicator


@Composable
fun HomePage(
    vm: HomeViewModel,
    contentPadding: PaddingValues = PaddingValues(0.dp),
) {
    val navStart = contentPadding.calculateStartPadding(LocalLayoutDirection.current)
    val navBottom = contentPadding.calculateBottomPadding()
    val context = LocalContext.current
    val currentSource by vm.currentSource.collectAsStateWithLifecycle()
    val sources by vm.sources.collectAsStateWithLifecycle()
    val rec by vm.rec.collectAsStateWithLifecycle()
    val partitions by vm.partitions.collectAsStateWithLifecycle()
    val sorts by vm.sorts.collectAsStateWithLifecycle()
    val selectedCategoryId by vm.selectedCategoryId.collectAsStateWithLifecycle()
    val continueWatching by vm.continueWatching.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    // 继续观看行收起动画期间保留末次非空内容，避免空壳跳变。
    // 初值取当前 flow 值：pager 隔页销毁重建时 VM 数据仍在，
    // 若从空开始，首帧行零高、下一帧撑满，分类组会被
    // placement 弹簧从 Hero 下方「掉」到正确位置（实机录屏
    // 2026-12-26：选中段 y 638→752→804→833 过冲→828）。
    var lastContinueWatching by remember {
        mutableStateOf(continueWatching)
    }
    LaunchedEffect(continueWatching) {
        if (continueWatching.isNotEmpty()) lastContinueWatching = continueWatching
    }
    val selectedPartition = partitions.firstOrNull { it.sort.id == selectedCategoryId }
    // 分类海报墙列数：与分区页 VideoGrid 同口径
    // （WindowSize.gridColumns，宽窗自动多列）。
    val wallColumns = WindowSize.gridColumns(
        availableWidthDp = LocalConfiguration.current.screenWidthDp -
            navStart.value.toInt() - (Md3Spacing.pageMargin * 2).value.toInt(),
        minColumns = 3,
    )
    val vodMenu = rememberVodCardMenuState(
        lookupCollected = vm::isVideoCollected,
        onCollectToggle = vm::toggleVideoCollect,
    )

    val listState = rememberLazyListState()

    // 流畅度代码批 4：海报墙 chunked 在组合期 remember，
    // 不在 LazyColumn DSL 内每次重跑新建子列表。
    val wallRows = remember(selectedPartition?.videos, wallColumns) {
        selectedPartition?.videos?.chunked(wallColumns).orEmpty()
    }

    // 分类海报墙分页预取：与分区页同口径（接近底部提前
    // 续载，尾项触发兜底）；推荐段分区行续载不变。
    LaunchedEffect(selectedCategoryId, selectedPartition?.videos?.size) {
        val partition = selectedPartition ?: return@LaunchedEffect
        if (partition.videos.isEmpty()) return@LaunchedEffect
        snapshotFlow { listState.layoutInfo }
            .first { info ->
                val last = info.visibleItemsInfo.lastOrNull()?.index
                    ?: return@first false
                shouldPrefetchNextPage(last, info.totalItemsCount, wallColumns)
            }
        vm.loadMorePartition(partition)
    }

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

        // 首页头（纯规范版批 2 屏 05）：官方 SearchBar 56
        // 全宽，尾部站点+配置双钮（设计稿 swap_horiz+头像，
        // 头像无现存功能不自创，站点钮为存量功能保留，
        // 偏差 D-首页尾钮登记）。
        // 「首页和搜索」入口已删（2026-12-24）：精准/站点选择
        // 迁搜索页，海报样式分段删除、首页固定沉浸。
        // 流畅度代码批 3：全屏背景只留每页 Box 一层
        // （MainScreen），此处不再叠 surface 填充。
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
                configMenu = {
                    // 配置小弹窗（屏 23）：官方 Expressive
                    // 分组菜单，配置组 + 配置管理组，
                    // dns 前导、当前 secondaryContainer
                    // 底 + 尾勾。
                    OfficialMenuPopup(
                        expanded = showConfigMenu,
                        onDismissRequest = { showConfigMenu = false },
                    ) {
                        OfficialMenuGroup(index = 0, count = 2) {
                            if (subscribes.isEmpty()) {
                                OfficialMenuActionItem(
                                    text = stringResource(
                                        Res.string.config_empty_subscribe,
                                    ),
                                    index = 0,
                                    count = 1,
                                    onClick = { showConfigMenu = false },
                                )
                            }
                            subscribes.forEachIndexed { index, item ->
                                // 无名称（空或落库为 URL 本身）主行
                                // 显 host、副行完整 URL 单行中间
                                // 省略，不再主副重复同一 URL。
                                val unnamed = item.name.isEmpty() ||
                                    item.name == item.url
                                OfficialSelectableMenuItem(
                                    text = if (unnamed) {
                                        configHostLabel(item.url)
                                    } else {
                                        item.name
                                    },
                                    summary = item.url,
                                    icon = Md3Icons.Symbol.Wlan
                                        .toImageVector(),
                                    selected =
                                        index == activeSubscribeIndex,
                                    trailingCheck = true,
                                    index = index,
                                    count = subscribes.size,
                                    onClick = {
                                        showConfigMenu = false
                                        when {
                                            vm.isSubscribeDisabled(item) ->
                                                PlatformToast.show(
                                                    context.getString(
                                                        R.string
                                                            .toast_source_auto_disabled,
                                                    ),
                                                    true,
                                                )
                                            index != activeSubscribeIndex ->
                                                vm.switchSubscribe(item)
                                        }
                                    },
                                )
                            }
                        }
                        OfficialMenuGroup(index = 1, count = 2) {
                            OfficialMenuActionItem(
                                text = stringResource(
                                    Res.string.settings_config_manage,
                                ),
                                icon = Md3Icons.Symbol.Settings
                                    .toImageVector(),
                                showArrow = true,
                                index = 0,
                                count = 1,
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
            // 骨架→内容/空源对称 Crossfade（入 defaultEffects
            // / 出 fastEffects），整页不再硬切。
            AnimatedContent(
                targetState = when {
                    pageLoading -> 0
                    sources.isEmpty() -> 1
                    else -> 2
                },
                transitionSpec = { crossfadeTransition() },
                label = "homeContent",
                modifier = Modifier.fillMaxSize(),
            ) { pageState ->
            when (pageState) {
                // ⑪ 整页骨架与真页同构：hero 单块同槽 +
                // caption 条 + 分类/分区占位，不再 3 列网格跳位。
                0 -> HomePageSkeleton(
                    heroHeight = heroSpotlightHeight(),
                    modifier = Modifier.fillMaxSize().padding(top = topPad),
                )
                1 -> LoadStateBox(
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
                    // 官方拉伸 overscroll（默认）：顶端下拉由
                    // PullToRefresh 祖先 nestedScroll 承担刷新，
                    // 底端到边系统拉伸，全站统一。
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 0.dp,
                        top = 0.dp,
                        bottom = Md3Spacing.lg + navBottom,
                    ),
                ) {
                    item(key = "hero") {
                        // Hero 骨架→内容/错误对称 Crossfade，
                        // 同槽同高不跳位。
                        AnimatedContent(
                            targetState = when {
                                rec.state == HomePartitionState.Ready &&
                                    rec.videos.isNotEmpty() -> 0
                                rec.state == HomePartitionState.Loading -> 1
                                rec.state == HomePartitionState.Error -> 2
                                else -> 3
                            },
                            transitionSpec = { crossfadeTransition() },
                            label = "homeHero",
                        ) { heroState ->
                        when (heroState) {
                            0 -> {
                                ProvideTmdbPosterLookup(vm) {
                                    HeroSpotlight(
                                        videos = rec.videos.take(HomeViewModel.HERO_VIDEO_COUNT),
                                        onCardClick = { video -> handleCardClick(vm, video, context) },
                                        cardHeight = heroSpotlightHeight(),
                                        modifier = Modifier.padding(
                                            start = Md3Spacing.pageMargin,
                                            end = Md3Spacing.pageMargin,
                                            top = Md3Spacing.md,
                                        ),
                                    )
                                }
                            }
                            1 -> {
                                // ⑪ hero 骨架单块圆角 28 同槽 +
                                // caption 条（原横滑大卡与真页不同构）。
                                HeroSkeleton(
                                    modifier = Modifier
                                        .fillParentMaxWidth()
                                        .height(heroSpotlightHeight())
                                        .padding(start = Md3Spacing.pageMargin, end = Md3Spacing.pageMargin, top = Md3Spacing.md),
                                )
                            }
                            2 -> {
                                Box(
                                    modifier = Modifier
                                        .fillParentMaxWidth()
                                        .height(heroSpotlightHeight())
                                        .padding(start = 16.dp, end = 16.dp, top = 12.dp)
                                        .clip(Md3Theme.shapes.extraLarge)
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
                    }
                    // 继续观看行（偏差第 6 条）：只在「推荐」段
                    // 显示；切其他分类收起、连接组上移贴 Hero
                    // （官方 spatial spring 展开/收起 + effects
                    // 淡入淡出）；无记录整行含标题隐藏。
                    item(key = "continue") {
                        // 流畅度代码批 2：首页竖滚期间继续观看
                        // wavy 静态（与 MainScreen 横滑门控取与），
                        // 停稳恢复相位动画，形态同 token 不跳。
                        val pagerWavyEnabled = LocalWavyAnimationEnabled.current
                        CompositionLocalProvider(
                            LocalWavyAnimationEnabled provides
                                (pagerWavyEnabled && !listState.isScrollInProgress),
                        ) {
                        androidx.compose.animation.AnimatedVisibility(
                            visible = selectedCategoryId == null &&
                                continueWatching.isNotEmpty(),
                            enter = expandVertically(
                                animationSpec = motionSpatialSpec(),
                            ) + fadeIn(animationSpec = motionEffectsSpec()),
                            exit = shrinkVertically(
                                animationSpec = motionFastSpatialSpec(),
                            ) + fadeOut(animationSpec = motionFastEffectsSpec()),
                        ) {
                            ContinueWatchingSection(
                                items = lastContinueWatching,
                                onOpenItem = { item ->
                                    openRecordDetail(
                                        context = context,
                                        scope = scope,
                                        cid = item.info.cid,
                                        sourceKey = item.info.sourceKey,
                                        vodId = item.info.id,
                                        name = item.info.name,
                                        pic = item.info.pic,
                                    )
                                },
                            )
                        }
                        }
                    }
                    item(key = "cats") {
                        // 不挂 placementSpec：继续观看行展开/收起
                        // 已由 AnimatedVisibility 逐帧改高，分类组
                        // 跟随布局即可；再叠 placement 弹簧会双重
                        // 动画过冲（切回首页掉落感来源之一）。
                        Box(
                            modifier = Modifier.animateItem(
                                fadeInSpec = motionEffectsSpec(),
                                placementSpec = null,
                                fadeOutSpec = motionFastEffectsSpec(),
                            ),
                        ) {
                            HomeCategoryChips(
                                sorts = sorts,
                                selectedCategoryId = selectedCategoryId,
                                onSelectCategory = { vm.selectCategory(it) },
                            )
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
                                modifier = Modifier
                                    .fillParentMaxWidth()
                                    .animateItem(
                                        fadeInSpec = motionEffectsSpec(),
                                        placementSpec = null,
                                        fadeOutSpec = motionFastEffectsSpec(),
                                    ),
                            )
                        }
                    }
                    if (selectedCategoryId == null) {
                        // 「推荐」段内容：推荐分区 + 各站点分区
                        // 横滑行（现有分区形态不变，宽窗轮播
                        // 同口径）。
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
                                        modifier = Modifier.animateItem(
                                            fadeInSpec = motionEffectsSpec(),
                                            placementSpec = null,
                                            fadeOutSpec = motionFastEffectsSpec(),
                                        ),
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
                        itemsIndexed(partitions, key = { index, p -> index.toString() + "_" + p.sort.id.orEmpty() }) { _, p ->
                            ProvideTmdbPosterLookup(vm) {
                                PartitionSection(
                                    title = p.sort.name ?: "",
                                    modifier = Modifier.animateItem(
                                        fadeInSpec = motionEffectsSpec(),
                                        placementSpec = null,
                                        fadeOutSpec = motionFastEffectsSpec(),
                                    ),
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
                    } else if (selectedPartition != null) {
                        // 分类段内容（偏差第 4/7 条）：二级筛选
                        // FilterChip 行页内（分类内容上方）+
                        // 该分类海报墙，分页续载同分区页口径
                        // （预取 + 尾项触发）。
                        val partition = selectedPartition
                        val sort = partition.sort
                        if (sort.filters.isNotEmpty()) {
                            item(key = "filters_" + selectedCategoryId) {
                                CategoryFilterRows(
                                    sort = sort,
                                    onApplyFilter = { selection ->
                                        vm.applyCategoryFilter(sort, selection)
                                    },
                                    modifier = Modifier.animateItem(
                                        fadeInSpec = motionEffectsSpec(),
                                        placementSpec = null,
                                        fadeOutSpec = motionFastEffectsSpec(),
                                    ),
                                )
                            }
                        }
                        item(key = "wall_header_" + selectedCategoryId) {
                            Box(
                                modifier = Modifier
                                    .padding(
                                        top = if (sort.filters.isNotEmpty()) {
                                            Md3Spacing.lg
                                        } else {
                                            Md3Spacing.groupGap
                                        },
                                    )
                                    .animateItem(
                                        fadeInSpec = motionEffectsSpec(),
                                        placementSpec = null,
                                        fadeOutSpec = motionFastEffectsSpec(),
                                    ),
                            ) {
                                SectionHeader(
                                    title = sort.name ?: "",
                                    onOpenAll = {
                                        PartitionListActivity.startForPartition(context, sort)
                                    },
                                )
                            }
                        }
                        when (partition.state) {
                            HomePartitionState.Idle -> Unit

                            HomePartitionState.Loading -> item(
                                key = "wall_loading_" + selectedCategoryId,
                            ) {
                                PosterRowSkeleton(
                                    cardWidth = 112.dp,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = Md3Spacing.md)
                                        .animateItem(
                                            fadeInSpec = motionEffectsSpec(),
                                            placementSpec = null,
                                            fadeOutSpec = motionFastEffectsSpec(),
                                        ),
                                )
                            }

                            HomePartitionState.Empty -> item(
                                key = "wall_empty_" + selectedCategoryId,
                            ) {
                                LoadStateBox(
                                    state = LoadState.Empty,
                                    emptyText = stringResource(Res.string.common_empty_content),
                                    errorText = "",
                                    retryText = "",
                                    compact = true,
                                    modifier = Modifier
                                        .fillParentMaxWidth()
                                        .padding(
                                            start = Md3Spacing.pageMargin,
                                            end = Md3Spacing.pageMargin,
                                            top = Md3Spacing.md,
                                        )
                                        .animateItem(
                                            fadeInSpec = motionEffectsSpec(),
                                            placementSpec = null,
                                            fadeOutSpec = motionFastEffectsSpec(),
                                        ),
                                )
                            }

                            HomePartitionState.Error -> item(
                                key = "wall_error_" + selectedCategoryId,
                            ) {
                                LoadStateBox(
                                    state = LoadState.Error(),
                                    emptyText = "",
                                    errorText = stringResource(Res.string.common_load_failed_network),
                                    retryText = stringResource(Res.string.common_retry),
                                    onRetry = { vm.retryPartition(partition) },
                                    compact = true,
                                    modifier = Modifier
                                        .fillParentMaxWidth()
                                        .padding(
                                            start = Md3Spacing.pageMargin,
                                            end = Md3Spacing.pageMargin,
                                            top = Md3Spacing.md,
                                        )
                                        .animateItem(
                                            fadeInSpec = motionEffectsSpec(),
                                            placementSpec = null,
                                            fadeOutSpec = motionFastEffectsSpec(),
                                        ),
                                )
                            }

                            HomePartitionState.Ready -> {
                                itemsIndexed(
                                    wallRows,
                                    key = { rowIndex, _ ->
                                        "wall_" + selectedCategoryId + "_" + rowIndex
                                    },
                                ) { rowIndex, rowVideos ->
                                    ProvideTmdbPosterLookup(vm) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(
                                                    start = Md3Spacing.pageMargin,
                                                    end = Md3Spacing.pageMargin,
                                                    top = if (rowIndex == 0) {
                                                        Md3Spacing.md
                                                    } else {
                                                        Md3Spacing.cardGap
                                                    },
                                                )
                                                // 流畅度代码批 4：墙行只留
                                                // fade，关 placement 弹簧，
                                                // 切分类/分页不与 fling 同帧。
                                                .animateItem(
                                                    fadeInSpec = motionEffectsSpec(),
                                                    placementSpec = null,
                                                    fadeOutSpec = motionFastEffectsSpec(),
                                                ),
                                            horizontalArrangement = Arrangement.spacedBy(
                                                Md3Spacing.cardGap,
                                            ),
                                        ) {
                                            rowVideos.forEachIndexed { colIndex, video ->
                                                VodCard(
                                                    video = video,
                                                    onClick = { handleCardClick(vm, video, context) },
                                                    onLongClick = { vodMenu.show(video) },
                                                    modifier = Modifier.weight(1f),
                                                    style = VodCardStyle.Stacked,
                                                )
                                            }
                                            repeat(wallColumns - rowVideos.size) {
                                                Spacer(modifier = Modifier.weight(1f))
                                            }
                                        }
                                    }
                                }
                                item(key = "wall_more_" + selectedCategoryId) {
                                    LaunchedEffect(partition.videos.size) {
                                        vm.loadMorePartition(partition)
                                    }
                                }
                            }
                        }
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
        val siteRows = remember(filtered) { filtered.chunked(2) }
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
                contentPadding = PaddingValues(bottom = Md3Spacing.lg),
                verticalArrangement = Arrangement.spacedBy(Md3Spacing.sm),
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
                                .height(160.dp)
                                .animateItem(
                                    fadeInSpec = motionEffectsSpec(),
                                    placementSpec = null,
                                    fadeOutSpec = motionFastEffectsSpec(),
                                ),
                        )
                    }
                }
                // 站点双列等宽官方 FilterChip（屏 07 站点
                // chip 形态）：高 32、small 圆角、选中
                // secondaryContainer + 勾，未选中透明+描边；
                // 单选切换站点（存量语义），末行单项右列
                // 空格占位保等宽。
                itemsIndexed(siteRows, key = { i, row -> i.toString() + "_" + row.first().key.orEmpty() }) { _, rowItems ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(Md3Spacing.sm),
                        modifier = Modifier.animateItem(
                            fadeInSpec = motionEffectsSpec(),
                            placementSpec = null,
                            fadeOutSpec = motionFastEffectsSpec(),
                        ),
                    ) {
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
                                modifier = Modifier.weight(1f),
                            )
                        }
                        if (rowItems.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
                item {
                    SettingsGroup(title = null, modifier = Modifier.padding(top = Md3Spacing.sm), cardHorizontalPadding = 0.dp) {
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
    BoxWithConstraints(modifier = modifier.padding(top = Md3Spacing.groupGap)) {
    // ⑧ 卡宽多扣 20（393 机型约 106）：第 4 张露约 20dp
    // peek 明确可横滑，不再 4dp 碎边；窄屏下限 96、
    // 宽屏上限 128。
    val cardWidth = ((maxWidth - 32.dp - 24.dp - 20.dp) / 3f).coerceIn(96.dp, 128.dp)
    // Column 接收者会遮蔽 BoxWithConstraintsScope，先捕获宽度。
    val sectionMaxWidth = maxWidth
    Column {
        SectionHeader(title = title, onOpenAll = onOpenAll)
        // 标题-卡距 12：行高 40 内标题底余约 7 + 4 ≈ 11-12。
        Spacer(modifier = Modifier.height(4.dp))
        // 分区四态（骨架/空/错误/内容）对称 Crossfade，
        // 高度差走 defaultSpatial 平滑推开下方分区。
        AnimatedContent(
            targetState = state,
            transitionSpec = { crossfadeTransition() },
            label = "partitionState",
        ) { sectionState ->
        when (sectionState) {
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
                    .padding(horizontal = Md3Spacing.pageMargin),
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
                    .padding(horizontal = Md3Spacing.pageMargin),
            )

            HomePartitionState.Ready -> {
                if (sectionMaxWidth >= 600.dp) {
                    // 展开窗口多浏览 Carousel（屏 27 官方组件）；
                    // 加载更多由「全部」分区页承接，轮播不挂
                    // 尾项触发（偏差 D-轮播加载更多）。
                    HomePartitionCarousel(
                        videos = videos,
                        preferredItemWidth = 200.dp,
                        onCardClick = onCardClick,
                        onCardLongClick = onCardLongClick,
                    )
                } else {
                val videoKeys = remember(videos) { videos.uniqueLazyKeys { it.id.orEmpty() } }
                val rowState = rememberLazyListState()
                Box {
                LazyRow(
                    state = rowState,
                    contentPadding = PaddingValues(horizontal = Md3Spacing.pageMargin),
                    horizontalArrangement = Arrangement.spacedBy(Md3Spacing.cardGap),
                ) {
                    itemsIndexed(
                        videos,
                        key = { index, _ -> videoKeys.getOrElse(index) { "__idx_$index" } },
                    ) { index, video ->
                        VodCard(
                            video = video,
                            onClick = { onCardClick(video) },
                            onLongClick = { onCardLongClick(video) },
                            modifier = Modifier
                                .width(cardWidth)
                                .animateItem(
                                    fadeInSpec = motionEffectsSpec(),
                                    placementSpec = null,
                                    fadeOutSpec = motionFastEffectsSpec(),
                                ),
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
    }
}

/**
 * 分区头单真源：sectionRefined 标题左线 16 +「全部」
 * text 动作右缘 16 同线（推荐分区/站点分区/分类海报墙
 * 共用）。
 */
@Composable
private fun SectionHeader(
    title: String,
    onOpenAll: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            // end 4 + TextButton 横内距 12 = 文字右缘 16，
            // 与卡右缘/标题左 16 同线；行高 40（40 按钮承接）。
            .padding(end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // 分区标题 sectionRefined（20 SemiBold/26 登记
        // 档）onSurface，与 hero、卡名拉开层次。
        Text(
            text = title,
            style = Md3Theme.textStyles.sectionRefined,
            color = Md3Theme.colorScheme.onSurface,
            maxLines = 1,
            modifier = Modifier
                .weight(1f)
                .padding(start = Md3Spacing.pageMargin),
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
}

/**
 * 一级分类连接按钮组（偏差第 4 条）：首段「推荐」+
 * 站点分类，官方 ButtonGroup + ToggleButton 连接组
 * （全站单真源 ConnectedSegmentGroup，与记录/直播同
 * 形态），选中段变宽实心胶囊、未选描边走官方默认；
 * 点分类首页内切换内容不跳页（「全部」仍进分区页）。
 * 分类多于可容纳数时溢出进官方菜单。
 */
@Composable
private fun HomeCategoryChips(
    sorts: List<MovieSort.SortData>,
    selectedCategoryId: String?,
    onSelectCategory: (String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val recommendLabel = stringResource(Res.string.home_recommend)
    val options = remember(sorts, recommendLabel) {
        listOf(ConnectedSegmentOption(recommendLabel)) +
            sorts.map { ConnectedSegmentOption(it.name ?: "") }
    }
    val selectedIndex = if (selectedCategoryId == null) {
        0
    } else {
        (sorts.indexOfFirst { it.id == selectedCategoryId } + 1).coerceAtLeast(0)
    }
    ConnectedSegmentGroup(
        options = options,
        selectedIndex = selectedIndex,
        onSelect = { index ->
            onSelectCategory(if (index == 0) null else sorts[index - 1].id)
        },
        modifier = modifier.padding(
            start = Md3Spacing.pageMargin,
            top = Md3Spacing.lg,
        ),
        scrollable = true,
    )
}

/**
 * 继续观看横滑行（偏差第 6 条）：真实记录数据，16:9 卡
 * + 剩余时长角标 +「第X集 · 看到mm:ss」+ wavy 进度，
 * 点卡进详情续播（跨订阅口径同记录页）。宽窗卡加宽，
 * 其余同口径；无记录时整行由宿主隐藏。
 */
@Composable
private fun ContinueWatchingSection(
    items: List<HomeViewModel.ContinueItem>,
    onOpenItem: (HomeViewModel.ContinueItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (items.isEmpty()) return
    BoxWithConstraints(modifier = modifier.padding(top = Md3Spacing.groupGap)) {
        val cardWidth = if (maxWidth >= 600.dp) 320.dp else 216.dp
        Column {
            Text(
                text = stringResource(Res.string.records_continue_watching),
                style = Md3Theme.textStyles.sectionRefined,
                color = Md3Theme.colorScheme.onSurface,
                maxLines = 1,
                modifier = Modifier.padding(start = Md3Spacing.pageMargin),
            )
            Spacer(modifier = Modifier.height(Md3Spacing.md))
            LazyRow(
                contentPadding = PaddingValues(horizontal = Md3Spacing.pageMargin),
                horizontalArrangement = Arrangement.spacedBy(Md3Spacing.cardGap),
            ) {
                itemsIndexed(
                    items,
                    key = { _, item -> historyKey(item.info) },
                ) { _, item ->
                    ContinueWatchingCard(
                        item = item,
                        onClick = { onOpenItem(item) },
                        modifier = Modifier
                            .width(cardWidth)
                            .animateItem(
                                fadeInSpec = motionEffectsSpec(),
                                placementSpec = null,
                                fadeOutSpec = motionFastEffectsSpec(),
                            ),
                    )
                }
            }
        }
    }
}

@Composable
private fun ContinueWatchingCard(
    item: HomeViewModel.ContinueItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val info = item.info
    Column(
        modifier = modifier.clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = LocalIndication.current,
            role = Role.Button,
            onClick = onClick,
        ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .clip(Md3Theme.shapes.large)
                .background(Md3Theme.colorScheme.surfaceContainer),
        ) {
            VodPoster(
                name = info.name,
                pic = info.pic,
                year = info.year,
                sourceKey = info.sourceKey,
                tmdbCacheOnly = true,
                altName = info.en,
                modifier = Modifier.fillMaxSize(),
            )
            if (item.remainingMs > 0) {
                Text(
                    text = continueRemainingLabel(item.remainingMs),
                    style = Md3Theme.textStyles.labelSmall,
                    color = Color.White,
                    maxLines = 1,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(Md3Spacing.sm)
                        .clip(Md3Theme.shapes.small)
                        .background(Color.Black.copy(alpha = 0.72f))
                        .padding(horizontal = Md3Spacing.sm, vertical = Md3Spacing.xs),
                )
            }
        }
        Spacer(modifier = Modifier.height(Md3Spacing.sm))
        Text(
            text = info.name.orEmpty(),
            style = Md3Theme.textStyles.titleSmallEmphasized,
            color = Md3Theme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        val subtitle = continueSubtitle(item)
        if (subtitle.isNotEmpty()) {
            Text(
                text = subtitle,
                style = Md3Theme.textStyles.bodySmall,
                color = Md3Theme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(modifier = Modifier.height(Md3Spacing.xs))
        WavyProgressIndicator(
            progress = continueProgress(item),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

/** 集数标签：编号集走「第X集」，非编号集名原样，电影无集数。 */
@Composable
private fun continueEpisodeLabel(item: HomeViewModel.ContinueItem): String {
    val info = item.info
    val numbered = info.playNote.isEmpty() || EpisodeText.isNumberedEpisode(info.playNote)
    return when {
        info.playNote.isNotEmpty() && !numbered -> info.playNote
        info.playNote.isNotEmpty() || info.playIndex > 0 ->
            stringResource(Res.string.history_episode_num, info.playIndex + 1)

        else -> ""
    }
}

@Composable
private fun continueSubtitle(item: HomeViewModel.ContinueItem): String {
    val watchedAt = if (item.positionMs > 0) {
        stringResource(
            Res.string.home_continue_watched_at,
            formatContinueTime(item.positionMs),
        )
    } else {
        ""
    }
    return listOf(continueEpisodeLabel(item), watchedAt)
        .filter { it.isNotEmpty() }
        .joinToString(" · ")
}

@Composable
private fun continueRemainingLabel(remainingMs: Int): String {
    val totalMinutes = (remainingMs / 60_000).coerceAtLeast(1)
    return if (totalMinutes < 60) {
        stringResource(Res.string.home_continue_remaining_minutes, totalMinutes)
    } else {
        stringResource(
            Res.string.home_continue_remaining_hours,
            totalMinutes / 60,
            totalMinutes % 60,
        )
    }
}

/** mm:ss / h:mm:ss（看到位置，与播放器时间口径一致）。 */
internal fun formatContinueTime(ms: Int): String {
    val totalSeconds = (ms / 1000).coerceAtLeast(0)
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60
    return if (hours > 0) {
        "%d:%02d:%02d".format(hours, minutes, seconds)
    } else {
        "%02d:%02d".format(minutes, seconds)
    }
}

/**
 * wavy 进度：单集百分比优先；无明细时按集数进度
 * （与记录页 historyProgress 同口径，总集数取备注解析）。
 */
private fun continueProgress(item: HomeViewModel.ContinueItem): Float {
    item.percent?.let { return (it / 100f).coerceIn(0f, 1f) }
    val info = item.info
    val total = parseEpisodeTotal(info.note) ?: parseEpisodeTotal(info.state)
    return total?.let {
        (info.playIndex + 1).coerceIn(1, it).toFloat() / it
    } ?: 0f
}

/**
 * 二级筛选行（偏差第 7 条）：页内 FilterChip 行，分类
 * 内容上方；每组一行横滑，选中 secondaryContainer +
 * check（官方 FilterChip 全默认，Md3Chip 单真源）；
 * 点已选取消该组（与分区页 tune 抽屉同语义），即时
 * 重载该分类第一页。
 */
@Composable
private fun CategoryFilterRows(
    sort: MovieSort.SortData,
    onApplyFilter: (Map<String, String>) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.padding(top = Md3Spacing.md)) {
        sort.filters.forEach { filter ->
            val filterKey = filter.key.orEmpty()
            LazyRow(
                contentPadding = PaddingValues(horizontal = Md3Spacing.pageMargin),
                horizontalArrangement = Arrangement.spacedBy(Md3Spacing.sm),
                modifier = Modifier.padding(bottom = Md3Spacing.sm),
            ) {
                itemsIndexed(
                    filter.values.orEmpty().entries.toList(),
                    key = { _, entry -> filterKey + "_" + entry.key },
                ) { _, (valueKey, valueName) ->
                    val selected = sort.filterSelect[filterKey] == valueKey
                    Md3Chip(
                        label = valueName,
                        selected = selected,
                        onClick = {
                            val selection = sort.filterSelect.toMap()
                            onApplyFilter(
                                if (selected) {
                                    selection - filterKey
                                } else {
                                    selection + (filterKey to valueKey)
                                },
                            )
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeCapsule(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // 分区「全部」官方 TextButton：labelLarge、primary
    // 文字（设计稿 sec-title 动作色），高 40、触控扩 48。
    TextButton(
        text = text,
        onClick = onClick,
        modifier = modifier,
        minHeight = 40.dp,
    )
}


/**
 * 首页头（纯规范版批 2 屏 05）：官方 SearchBar 形态入口
 * ——高 56、全胶囊、surfaceContainerHigh、leading search
 * 24、占位 bodyLarge，尾部 swap_horiz 换配置钮；站点钮
 * 为存量功能保留在 swap 左侧（设计稿尾部为头像，无现存
 * 功能不自创，偏差 D-首页尾钮登记）。尾钮官方 IconButton
 * 无面、48 触控、图标 24、onSurfaceVariant。
 * SearchBar 为入口形态：点按进搜索页（历史/联想在搜索页
 * 承接），不在首页开键盘；形态 token 自组（偏差
 * D-SearchBar实现），数值全官方。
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
                    .calculateTopPadding() + Md3Spacing.sm,
                start = Md3Spacing.pageMargin,
                end = Md3Spacing.pageMargin,
            ),
    ) {
        // 搜索入口与尾随钮为同级可点区，不嵌套：左区整块
        // Role.Button 进搜索页，右钮独立语义。
        Row(
            modifier = Modifier
                // 展开窗口 SearchBar 限宽 520（屏 27），
                // 紧凑窗全宽不变。
                .widthIn(max = 520.dp)
                .fillMaxWidth()
                .height(SearchBarDefaults.InputFieldMinHeight)
                .clip(CircleShape)
                .background(colors.surfaceContainerHigh)
                .padding(end = Md3Spacing.xs),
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
                    .padding(start = Md3Spacing.lg),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    painter = rememberSymbolPainter(Md3Icons.Symbol.Search),
                    contentDescription = null,
                    tint = colors.onSurfaceVariant,
                    modifier = Modifier.size(24.dp),
                )
                Spacer(modifier = Modifier.width(Md3Spacing.md))
                Text(
                    text = stringResource(Res.string.search_field_hint),
                    style = Md3Theme.textStyles.bodyLarge,
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
            }
            IconButton(onClick = onOpenSource) {
                Icon(
                    painter = rememberSymbolPainter(Md3Icons.Symbol.ShortVideo),
                    contentDescription = sourceName,
                    tint = colors.onSurfaceVariant,
                    modifier = Modifier.size(24.dp),
                )
            }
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
        // 配置小弹窗锚点：贴搜索栏右下。
        Box(modifier = Modifier.fillMaxWidth()) {
            Box(modifier = Modifier.align(Alignment.BottomEnd)) {
                configMenu()
            }
        }
    }
}
