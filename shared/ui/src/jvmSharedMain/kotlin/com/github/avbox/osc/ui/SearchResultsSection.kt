package com.github.avbox.osc.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.layout.Box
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
import androidx.compose.ui.unit.dp
import com.github.avbox.osc.bean.Movie
import com.github.avbox.osc.bean.TmdbPosterCache
import com.github.avbox.osc.ui.components.LoadState
import com.github.avbox.osc.ui.components.LoadStateActionButton
import com.github.avbox.osc.ui.components.LoadStateBox
import com.github.avbox.osc.ui.components.LoadStateSecondaryActionButton
import com.github.avbox.osc.ui.components.ProvideTmdbPosterLookup
import com.github.avbox.osc.ui.components.crossfadeTransition
import com.github.avbox.osc.ui.components.sharedAxisXTransition
import com.github.avbox.osc.ui.md3host.Md3Motion
import com.github.avbox.osc.ui.md3.LinearProgressIndicator
import com.github.avbox.osc.ui.md3.LoadingIndicator
import com.github.avbox.osc.ui.md3.Md3Spacing
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import com.github.avbox.shared.ui.resources.search_exact
import com.github.avbox.shared.ui.resources.search_sites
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
 * 搜索结果区（纯规范版批 2 屏 15/16）：并行进度 =
 * 官方 LoadingIndicator 形变 + LinearWavyProgressIndicator
 * 波浪线（已搜站点比 determinate）+ 已搜 x/y 站点计数，
 * 结果先到先出；无命中且已结束走 search_off 异形容器
 * 空态 + filled 主操作 + text 次操作（设计稿「切换
 * 配置再搜 / 只搜片名」映射存量功能：精准开时主操作
 * 关闭精准、次操作打开搜索范围；精准关时主操作打开
 * 搜索范围、次操作开启精准），搜索中无命中只显进度
 * 与状态、不提前判空。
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
    onEnableExact: () -> Unit = {},
    onOpenSites: () -> Unit = {},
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
                    .padding(
                        start = Md3Spacing.pageMargin,
                        end = Md3Spacing.pageMargin,
                        top = Md3Spacing.sm,
                    ),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // 形变指示器进出横向展开/收缩 + fade，
                // 进度条宽度平滑让位不跳变。
                AnimatedVisibility(
                    visible = running,
                    enter = expandHorizontally(
                        animationSpec = Md3Motion.defaultSpatial(),
                    ) + fadeIn(animationSpec = Md3Motion.defaultEffects()),
                    exit = shrinkHorizontally(
                        animationSpec = Md3Motion.fastSpatial(),
                    ) + fadeOut(animationSpec = Md3Motion.fastEffects()),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        LoadingIndicator(modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.width(Md3Spacing.sm))
                    }
                }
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
                    modifier = Modifier.padding(start = Md3Spacing.md),
                )
            }
        }
        val railResultState = rememberLazyListState()
        val segmentSlidePx = with(androidx.compose.ui.platform.LocalDensity.current) {
            30.dp.roundToPx()
        }
        // 空态 / 搜索中无命中 / 结果三态对称 Crossfade，
        // 首命中到达与判空都不硬切。
        AnimatedContent(
            targetState = when {
                hits.isEmpty() && !running -> 0
                hits.isEmpty() && running -> 1
                else -> 2
            },
            transitionSpec = { crossfadeTransition() },
            label = "searchResultsState",
            modifier = Modifier.weight(1f),
        ) { resultsState ->
        when (resultsState) {
            0 -> Column(modifier = Modifier.fillMaxSize()) {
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
                    emptyIcon = Md3Icons.Symbol.SearchOff,
                    emptyAction = {
                        LoadStateActionButton(
                            text = stringResource(
                                if (exactMatch) {
                                    Res.string.search_exact_disable
                                } else {
                                    Res.string.search_sites
                                },
                            ),
                            onClick = if (exactMatch) {
                                onDisableExact
                            } else {
                                onOpenSites
                            },
                        )
                    },
                    emptySecondaryAction = {
                        LoadStateSecondaryActionButton(
                            text = stringResource(
                                if (exactMatch) {
                                    Res.string.search_sites
                                } else {
                                    Res.string.search_exact
                                },
                            ),
                            onClick = if (exactMatch) {
                                onOpenSites
                            } else {
                                onEnableExact
                            },
                        )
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
                            start = Md3Spacing.pageMargin,
                            end = Md3Spacing.pageMargin,
                            bottom = Md3Spacing.sm,
                        ),
                    )
                    FlowRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                start = Md3Spacing.pageMargin,
                                end = Md3Spacing.pageMargin,
                                bottom = Md3Spacing.xl,
                            ),
                        horizontalArrangement = Arrangement.spacedBy(Md3Spacing.sm),
                        verticalArrangement = Arrangement.spacedBy(Md3Spacing.sm),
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
            // 搜索中尚无命中：进度+状态已在上方，不判空。
            1 -> Box(modifier = Modifier.fillMaxSize())
            else -> AnimatedContent(
            targetState = resultLayout,
            transitionSpec = {
                sharedAxisXTransition(
                    forward = targetState == SearchLayout.Vertical,

                    slidePx = segmentSlidePx,
)
            },
            label = "searchResultLayout",
            modifier = Modifier.fillMaxSize(),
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
    }
}
