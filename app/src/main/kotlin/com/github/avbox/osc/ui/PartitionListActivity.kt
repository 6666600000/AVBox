package com.github.avbox.osc.ui

import android.content.Context
import android.content.Intent
import com.github.avbox.osc.ui.platform.PlatformToast
import androidx.activity.OnBackPressedCallback
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import com.github.avbox.osc.R
import com.github.avbox.osc.ui.base.BaseActivity
import com.github.avbox.osc.ui.components.SheetHostScaffold
import com.github.avbox.osc.bean.Movie
import com.github.avbox.osc.bean.MovieSort
import com.github.avbox.osc.ui.components.FilterSheet
import com.github.avbox.osc.ui.components.LoadState
import com.github.avbox.osc.ui.components.LoadStateBox
import com.github.avbox.osc.ui.components.PosterGridSkeleton
import com.github.avbox.osc.ui.components.ProvideTmdbPosterLookup
import com.github.avbox.osc.ui.components.AppTopBarScaffold
import com.github.avbox.osc.ui.components.crossfadeTransition
import com.github.avbox.osc.ui.components.motionEffectsSpec
import com.github.avbox.osc.ui.components.motionFastEffectsSpec
import com.github.avbox.osc.ui.md3host.Md3Motion
import com.github.avbox.osc.ui.components.TopBarActionBox
import com.github.avbox.osc.ui.components.VodCard
import com.github.avbox.osc.ui.components.VodCardMenu
import com.github.avbox.osc.ui.components.VodCardStyle
import com.github.avbox.osc.ui.components.rememberVodCardMenuState
import com.github.avbox.osc.ui.WindowSize
import com.github.avbox.osc.ui.page.PartitionListViewModel
import com.github.avbox.osc.ui.page.dispatchVodCardClick
import com.github.avbox.osc.ui.page.openVodCardOrDetail
import com.github.avbox.osc.ui.page.shouldPrefetchNextPage
import com.github.avbox.osc.ui.settings.AppThemeHost
import com.github.avbox.shared.ui.resources.*
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.github.avbox.osc.ui.page.jumpToSearch
import com.github.avbox.osc.ui.md3.VariableSymbol
import org.jetbrains.compose.resources.stringResource
import com.github.avbox.osc.ui.md3.Text
import com.github.avbox.osc.ui.md3.Md3Theme
import com.github.avbox.osc.ui.md3.Md3Icons
import com.github.avbox.osc.ui.md3.Md3Spacing
import com.github.avbox.osc.ui.components.OfficialPullToRefresh

class PartitionListActivity : BaseActivity() {

    private val vm: PartitionListViewModel by lazy {
        ViewModelProvider(this)[PartitionListViewModel::class.java]
    }

    private var mode by mutableStateOf(MODE_PARTITION)
    private var entryMode by mutableStateOf(MODE_PARTITION)

    companion object {
        private const val EXTRA_MODE = "mode"
        private const val EXTRA_TITLE = "title"
        private const val EXTRA_SORT = "sort_json"
        private const val EXTRA_VIDEOS = "videos_json"
        private const val EXTRA_SOURCE = "source_key"
        const val MODE_PARTITION = "partition"
        const val MODE_SEARCH = "search"
        const val MODE_FOLDER = "folder"

        fun startForPartition(context: Context, sort: MovieSort.SortData) {
            context.startActivity(Intent(context, PartitionListActivity::class.java).apply {
                putExtra(EXTRA_MODE, MODE_PARTITION)
                putExtra(EXTRA_TITLE, sort.name ?: "")
                putExtra(EXTRA_SORT, Gson().toJson(sort))
            })
        }

        fun startForFolder(context: Context, folderId: String, folderName: String, sourceKey: String?) {
            val sort = MovieSort.SortData(folderId, folderName)
            context.startActivity(Intent(context, PartitionListActivity::class.java).apply {
                putExtra(EXTRA_MODE, MODE_FOLDER)
                putExtra(EXTRA_TITLE, folderName)
                putExtra(EXTRA_SORT, Gson().toJson(sort))
                putExtra(EXTRA_SOURCE, sourceKey)
            })
        }

        fun startForSearch(context: Context, videos: List<Movie.Video>, title: String) {
            CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
                val videosJson = Gson().toJson(videos)
                withContext(Dispatchers.Main) {
                    context.startActivity(Intent(context, PartitionListActivity::class.java).apply {
                        putExtra(EXTRA_MODE, MODE_SEARCH)
                        putExtra(EXTRA_TITLE, title)
                        putExtra(EXTRA_VIDEOS, videosJson)
                    })
                }
            }
        }
    }

    override fun shouldRefreshAutoSize(): Boolean = true

    override fun hideSysBar() {
    }

    override fun init() {
        enableTransparentEdgeToEdge()
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                goBack()
            }
        })
        entryMode = intent.getStringExtra(EXTRA_MODE) ?: MODE_PARTITION
        mode = entryMode
        openFromIntent(intent)
        val searchVideosJson = intent.getStringExtra(EXTRA_VIDEOS)
        findViewById<ComposeView>(R.id.compose_view).setContent {
            AppThemeHost {
                SheetHostScaffold {
                    PartitionListScreen(
                        mode = mode,
                        videosJson = searchVideosJson,
                        onBack = { goBack() },
                        vm = vm,
                    )
                }
            }
        }
    }

    private fun goBack() {
        if (!vm.back()) {
            finish()
            return
        }
        mode = if (vm.isRoot() && entryMode != MODE_SEARCH) entryMode else MODE_FOLDER
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        mode = intent.getStringExtra(EXTRA_MODE) ?: MODE_PARTITION
        openFromIntent(intent)
    }

    private fun openFromIntent(intent: Intent?) {
        val data = intent ?: return
        if ((data.getStringExtra(EXTRA_MODE) ?: MODE_PARTITION) == MODE_SEARCH) {
            vm.setStaticTitle(data.getStringExtra(EXTRA_TITLE) ?: "")
            return
        }
        val sortJson = data.getStringExtra(EXTRA_SORT) ?: return
        vm.open(
            Gson().fromJson(sortJson, MovieSort.SortData::class.java),
            data.getStringExtra(EXTRA_SOURCE),
            data.getStringExtra(EXTRA_TITLE) ?: "",
        )
    }
}

@Composable
private fun PartitionListScreen(mode: String, videosJson: String?, onBack: () -> Unit, vm: PartitionListViewModel) {
    val context = LocalContext.current
    var filterOpen by remember { mutableStateOf(false) }
    val ui by vm.ui.collectAsState()
    val title by vm.title.collectAsState()
    val level by vm.level.collectAsState()
    val vodMenu = rememberVodCardMenuState(
        lookupCollected = vm::isVideoCollected,
        onCollectToggle = vm::toggleVideoCollect,
    )

    LaunchedEffect(vm) {
        vm.actionMessages.collect { msg ->
            PlatformToast.show(msg)
        }
    }
    // 搜索模式三态：null=解析中（骨架）、Error=解析失败（错误+重试）、
    // 空列表=空态。重试靠 parseAttempt 递增重跑 produceState。
    var parseAttempt by remember { mutableStateOf(0) }
    val searchResult by produceState<Result<List<Movie.Video>>?>(null, videosJson, parseAttempt) {
        val json = videosJson ?: run {
            value = Result.success(emptyList())
            return@produceState
        }
        value = withContext(Dispatchers.IO) {
            runCatching {
                val type = object : TypeToken<List<Movie.Video>>() {}.type
                Gson().fromJson<List<Movie.Video>>(json, type) ?: emptyList()
            }
        }
    }
    val searchVideos = searchResult?.getOrNull()

    AppTopBarScaffold(
        containerColor = Md3Theme.colorScheme.surface,
        // 分区页（纯规范版批 2 屏 06）：标题入
        // bottomContent 左对齐海报墙左线（页边距 token），
        // 顶栏返回 + tune 筛选入口（设计稿），二级筛选
        // FilterChip 在筛选抽屉内（偏差 D-二级筛选位置）。
        collapseEnabled = false,
        bottomContent = {
            AnimatedContent(
                targetState = title,
                transitionSpec = { crossfadeTransition() },
                label = "partitionTitle",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = Md3Spacing.pageMargin, end = Md3Spacing.pageMargin, top = Md3Spacing.xs),
            ) { currentTitle ->
                Text(
                    text = currentTitle,
                    style = Md3Theme.textStyles.sectionRefined,
                    color = Md3Theme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        },
        navigationIcon = {
            BarActionBox(Md3Icons.Symbol.Back, stringResource(Res.string.common_back)) { onBack() }
        },
        actions = {
            if (mode == PartitionListActivity.MODE_PARTITION) {
                val selectedCount = vm.sort?.filterSelectCount() ?: 0
                val tuneTint by animateColorAsState(
                    targetValue = if (selectedCount > 0) {
                        Md3Theme.colorScheme.primary
                    } else {
                        Md3Theme.colorScheme.onSurface
                    },
                    animationSpec = Md3Motion.defaultEffects(),
                    label = "partitionTuneTint",
                )
                BarActionBox(
                    Md3Icons.Symbol.Tune,
                    stringResource(Res.string.common_filter),
                    tint = tuneTint,
                ) { filterOpen = true }
            }
        },
    ) { topPad, _ ->
        // 骨架→内容/空/错误对称 Crossfade（搜索解析态与
        // 分区四态同口径），整页不再硬切。
        AnimatedContent(
            targetState = when {
                mode == PartitionListActivity.MODE_SEARCH &&
                    searchResult == null -> 0
                mode == PartitionListActivity.MODE_SEARCH &&
                    searchResult?.isFailure == true -> 1
                mode == PartitionListActivity.MODE_SEARCH &&
                    searchVideos.isNullOrEmpty() -> 2
                mode == PartitionListActivity.MODE_SEARCH -> 3
                ui.state == PartitionListViewModel.State.Loading -> 4
                ui.state == PartitionListViewModel.State.Error -> 5
                ui.state == PartitionListViewModel.State.Empty -> 6
                else -> 7
            },
            transitionSpec = { crossfadeTransition() },
            label = "partitionContent",
            modifier = Modifier.fillMaxSize(),
        ) { contentState ->
        when (contentState) {
            0 ->
                PosterGridSkeleton(modifier = Modifier.fillMaxSize().padding(top = topPad))

            1 -> LoadStateBox(
                state = LoadState.Error(),
                emptyText = "",
                errorText = stringResource(Res.string.common_load_failed_network),
                retryText = stringResource(Res.string.common_retry),
                onRetry = { parseAttempt++ },
                modifier = Modifier.fillMaxSize(),
            )

            2 -> LoadStateBox(
                state = LoadState.Empty,
                emptyText = stringResource(Res.string.common_empty_content),
                errorText = "",
                retryText = "",
                modifier = Modifier.fillMaxSize(),
            )

            3 -> ProvideTmdbPosterLookup(vm) {
                VideoGrid(
                    videos = searchVideos.orEmpty(),
                    onCardClick = { video -> context.openVodCardOrDetail(video) },
                    onCardLongClick = { video -> vodMenu.show(video) },
                    onLoadMore = {},
                    // VideoGrid 内 contentPadding top = topPadding+12，
                    // 故传 topPad 即全站 topPad+12 口径（原 -20 使首行
                    // 探入顶栏预留区）。
                    topPadding = topPad,
                )
            }

            4 ->
                PosterGridSkeleton(modifier = Modifier.fillMaxSize().padding(top = topPad))

            5 -> LoadStateBox(
                state = LoadState.Error(),
                emptyText = "",
                errorText = stringResource(Res.string.common_load_failed_network),
                retryText = stringResource(Res.string.common_retry),
                onRetry = { vm.refresh() },
                modifier = Modifier.fillMaxSize(),
            )

            6 -> LoadStateBox(
                state = LoadState.Empty,
                emptyText = stringResource(Res.string.common_empty_content),
                errorText = "",
                retryText = "",
                modifier = Modifier.fillMaxSize(),
            )

            else -> OfficialPullToRefresh(
                // Loading 分支不进此宿主、原值恒 false；显式写死防
                // 后续分支调整时绑 loading 锁滚动（同搜索页）。
                isRefreshing = false,
                onRefresh = { vm.refresh() },
                modifier = Modifier.fillMaxSize(),
            ) {
                ProvideTmdbPosterLookup(vm) {
                VideoGrid(
                    videos = ui.videos,
                    onCardClick = { video -> context.dispatchVodCardClick(video, onAction = { vm.runAction(it) }) },
                    onCardLongClick = { video -> vodMenu.show(video) },
                    onLoadMore = { vm.loadMore() },
                    enableLoadMore = true,
                    // VideoGrid 内 contentPadding top = topPadding+12，
                    // 故传 topPad 即全站 topPad+12 口径（原 -20 使首行
                    // 探入顶栏预留区）。
                    topPadding = topPad,
                    resetKey = level,
                )
                }
            }
        }
        }
    }

    val menuContext = LocalContext.current
    VodCardMenu(vodMenu) { menuContext.jumpToSearch(it) }

    if (filterOpen) {
        vm.sort?.let { sort ->
            FilterSheet(
                sort = sort,
                onDismiss = { filterOpen = false },
                onConfirm = { selection ->
                    vm.applyFilter(selection)
                },
            )
        }
    }
}

@Composable
private fun BarActionBox(
    icon: VariableSymbol,
    contentDescription: String,
    tint: Color = Md3Theme.colorScheme.onSurface,
    onClick: () -> Unit,
) {
    // 全站玻璃顶栏钮统一入口（官方 TonalIconButton 一体
    // 44dp、面色 surfaceContainerHigh），不再 IconButton
    // 40dp + tonalBar 自组拼装。
    TopBarActionBox(
        icon = icon,
        contentDescription = contentDescription,
        onClick = onClick,
        tint = tint,
    )
}

@Composable
private fun VideoGrid(
    videos: List<Movie.Video>,
    onCardClick: (Movie.Video) -> Unit,
    onCardLongClick: (Movie.Video) -> Unit,
    onLoadMore: () -> Unit = {},
    enableLoadMore: Boolean = false,
    topPadding: Dp = 0.dp,
    resetKey: Any? = null,
) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val gridColumns = WindowSize.gridColumns(
        availableWidthDp = (maxWidth - Md3Spacing.pageMargin * 2).value.toInt(),
        minColumns = 3,
    )
    val gridState = rememberLazyGridState()
    val videoKeys = remember(videos) { videos.uniqueLazyKeys { it.id.orEmpty() } }
    LaunchedEffect(resetKey) {
        if (resetKey != null) gridState.scrollToItem(0)
    }
    LazyVerticalGrid(
        columns = GridCells.Fixed(gridColumns),
        state = gridState,
        contentPadding = PaddingValues(start = Md3Spacing.pageMargin, end = Md3Spacing.pageMargin, top = topPadding + Md3Spacing.lg, bottom = Md3Spacing.lg),
        horizontalArrangement = Arrangement.spacedBy(Md3Spacing.cardGap),
        verticalArrangement = Arrangement.spacedBy(Md3Spacing.cardGap),
        modifier = Modifier.fillMaxSize(),
    ) {
        itemsIndexed(videos, key = { i, _ -> videoKeys.getOrElse(i) { "__idx_$i" } }) { index, video ->
            VodCard(
                video = video,
                onClick = { onCardClick(video) },
                onLongClick = { onCardLongClick(video) },
                modifier = Modifier.animateItem(
                    fadeInSpec = motionEffectsSpec(),
                    placementSpec = null,
                    fadeOutSpec = motionFastEffectsSpec(),
                ),
                style = VodCardStyle.Stacked,
            )
        }
        if (enableLoadMore) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                LaunchedEffect(videos.size) { onLoadMore() }
            }
        }
    }
    if (enableLoadMore) {
        LaunchedEffect(gridState, videos.size) {
            snapshotFlow { gridState.layoutInfo }
                .first { info ->
                    val last = info.visibleItemsInfo.lastOrNull()?.index ?: return@first false
                    shouldPrefetchNextPage(last, info.totalItemsCount, gridColumns)
                }
            onLoadMore()
        }
    }
    }
}
