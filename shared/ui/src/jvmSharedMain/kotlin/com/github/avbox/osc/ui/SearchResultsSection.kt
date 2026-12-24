package com.github.avbox.osc.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.github.avbox.osc.bean.Movie
import com.github.avbox.osc.bean.TmdbPosterCache
import com.github.avbox.osc.ui.components.LoadState
import com.github.avbox.osc.ui.components.LoadStateBox
import com.github.avbox.osc.ui.components.ProvideTmdbPosterLookup
import com.github.avbox.osc.ui.components.motionEffectsSpec
import com.github.avbox.osc.ui.components.motionSpatialSpec
import com.github.avbox.osc.ui.md3.Button
import com.github.avbox.osc.ui.md3.LinearProgressIndicator
import com.github.avbox.osc.ui.md3.Md3Theme
import com.github.avbox.osc.ui.md3.Text
import com.github.avbox.osc.ui.page.SearchResultState
import com.github.avbox.osc.ui.page.SearchSourceResult
import com.github.avbox.osc.util.SearchLayout
import com.github.avbox.shared.ui.resources.Res
import com.github.avbox.shared.ui.resources.search_exact_disable
import com.github.avbox.shared.ui.resources.search_hot_recommend
import com.github.avbox.shared.ui.resources.search_no_result_hint
import com.github.avbox.shared.ui.resources.search_no_result_title
import com.github.avbox.shared.ui.resources.search_progress_done
import com.github.avbox.shared.ui.resources.search_progress_running
import org.jetbrains.compose.resources.stringResource
import com.github.avbox.osc.ui.md3.Md3Icons

@Composable
fun SearchEmptyBox(text: String) {
    LoadStateBox(
        state = LoadState.Empty,
        emptyText = text,
        errorText = "",
        retryText = "",
        emptyIcon = Md3Icons.Symbol.NoContent,
        modifier = Modifier.fillMaxSize(),
    )
}

/**
 * 搜索结果区（A 深化）：顶部波浪进度（已搜站点比 determinate）
 * + 状态行（正在搜索/已搜 x/y · 共 n 条），横版分组轨/竖版
 * rail 之上同位；无命中且已结束走 cookie 空态（精准开时
 * 「关闭精准搜索」主按钮 + 热门推荐 chip），搜索中无命中
 * 只显进度与状态、不提前判空。
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SearchResultsSection(
    tmdbCache: TmdbPosterCache,
    results: List<SearchSourceResult>,
    running: Boolean,
    selectedSource: String?,
    onSelectSource: (String?) -> Unit,
    resultLayout: SearchLayout,
    listState: LazyListState,
    searchedTitle: String,
    exactMatch: Boolean,
    topPad: Dp,
    hotSearch: List<String> = emptyList(),
    onDisableExact: () -> Unit = {},
    onSearchWord: (String) -> Unit = {},
    onCardClick: (Movie.Video) -> Unit,
    onCardLongClick: (Movie.Video) -> Unit,
    onOpenAll: (List<Movie.Video>, String) -> Unit,
) {
    val hits = SearchHits.sources(results)
    val totalSites = results.size
    val doneSites = results.count { it.state == SearchResultState.Done }
    val totalVideos = hits.sumOf { it.videos.size }
    Column(modifier = Modifier.fillMaxSize()) {
        if (searchedTitle.isNotEmpty() && totalSites > 0) {
            // 精致化④：进度条与计数并一行，计数只此一处。
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                LinearProgressIndicator(
                    progress = {
                        if (totalSites == 0) 0f
                        else doneSites.toFloat() / totalSites.toFloat()
                    },
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = if (running) {
                        stringResource(
                            Res.string.search_progress_running,
                            doneSites,
                            totalSites,
                            totalVideos,
                        )
                    } else {
                        stringResource(
                            Res.string.search_progress_done,
                            doneSites,
                            totalSites,
                            totalVideos,
                        )
                    },
                    style = Md3Theme.textStyles.labelMedium,
                    color = Md3Theme.colorScheme.onSurfaceVariantSummary,
                    modifier = Modifier.padding(start = 12.dp),
                )
            }
        }
        if (hits.isEmpty() && !running) {
            Column(modifier = Modifier.fillMaxSize()) {
                LoadStateBox(
                    state = LoadState.Empty,
                    emptyText = stringResource(
                        Res.string.search_no_result_title,
                    ),
                    emptySupportingText = stringResource(
                        Res.string.search_no_result_hint,
                    ),
                    errorText = "",
                    retryText = "",
                    emptyIcon = Md3Icons.Symbol.Search,
                    emptyAction = if (exactMatch) {
                        {
                            Button(onClick = onDisableExact) {
                                Text(
                                    text = stringResource(
                                        Res.string.search_exact_disable,
                                    ),
                                )
                            }
                        }
                    } else {
                        null
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                )
                if (hotSearch.isNotEmpty()) {
                    Text(
                        text = stringResource(Res.string.search_hot_recommend),
                        style = Md3Theme.textStyles.titleMediumEmphasized,
                        color = Md3Theme.colorScheme.onSurface,
                        modifier = Modifier.padding(
                            start = 16.dp, end = 16.dp, bottom = 8.dp,
                        ),
                    )
                    FlowRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                start = 16.dp, end = 16.dp, bottom = 24.dp,
                            ),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        hotSearch.take(6).forEach { word ->
                            HistoryChip(
                                word = word,
                                onClick = { onSearchWord(word) },
                                onLongClick = {},
                            )
                        }
                    }
                }
            }
            return@Column
        }
        if (hits.isEmpty() && running) {
            // 搜索中尚无命中：进度+状态已在上方，不判空。
            return@Column
        }
        val railResultState = rememberLazyListState()
        val spatialSpec = motionSpatialSpec<IntOffset>()
        val effectsSpec = motionEffectsSpec<Float>()
        AnimatedContent(
            targetState = resultLayout,
            transitionSpec = {
                val toVertical = targetState == SearchLayout.Vertical
                (slideInHorizontally(spatialSpec) { full ->
                    if (toVertical) full / 4 else -full / 4
                } + fadeIn(effectsSpec)).togetherWith(
                    slideOutHorizontally(spatialSpec) { full ->
                        if (toVertical) -full / 4 else full / 4
                    } + fadeOut(effectsSpec),
                )
            },
            label = "searchResultLayout",
            modifier = Modifier.weight(1f),
        ) { layout ->
            if (layout == SearchLayout.Vertical) {
                ProvideTmdbPosterLookup(tmdbCache) {
                    RailResults(
                        hits = hits,
                        running = running,
                        totalSites = totalSites,
                        doneSites = doneSites,
                        selectedSource = selectedSource,
                        onSelectSource = onSelectSource,
                        topPad = topPad,
                        listState = railResultState,
                        onCardClick = onCardClick,
                        onCardLongClick = onCardLongClick,
                    )
                }
            } else {
                ProvideTmdbPosterLookup(tmdbCache) {
                    SearchListResults(
                        done = hits,
                        running = running,
                        selectedSource = selectedSource,
                        onSelectSource = onSelectSource,
                        listState = listState,
                        topPad = topPad,
                        onCardClick = onCardClick,
                        onCardLongClick = onCardLongClick,
                        onOpenAll = onOpenAll,
                    )
                }
            }
        }
    }
}
