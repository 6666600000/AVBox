package com.github.avbox.osc.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.github.avbox.osc.bean.Movie
import com.github.avbox.osc.ui.components.VodCard
import com.github.avbox.osc.ui.components.VodCardStyle
import com.github.avbox.osc.ui.components.Md3Chip
import com.github.avbox.osc.ui.components.clearFocusOnDrag
import com.github.avbox.osc.ui.components.motionEffectsSpec
import com.github.avbox.osc.ui.components.motionFastEffectsSpec
import com.github.avbox.osc.ui.components.mouseDragScroll
import com.github.avbox.osc.ui.page.SearchSourceResult
import com.github.avbox.shared.ui.resources.*
import org.jetbrains.compose.resources.stringResource
import com.github.avbox.osc.ui.md3.Icon
import com.github.avbox.osc.ui.md3.Text
import com.github.avbox.osc.ui.md3.Md3Theme
import com.github.avbox.osc.ui.md3.Md3Icons
import com.github.avbox.osc.ui.md3.rememberSymbolPainter

@Composable
fun SearchListResults(
    done: List<SearchSourceResult>,
    running: Boolean,
    selectedSource: String?,
    onSelectSource: (String?) -> Unit,
    listState: LazyListState,
    topPad: Dp,
    onCardClick: (Movie.Video) -> Unit,
    onCardLongClick: (Movie.Video) -> Unit,
    onOpenAll: (List<Movie.Video>, String) -> Unit,
) {
    val focusManager = LocalFocusManager.current
    // 同竖版 rail：全部站点共享同一名称前缀时筛选 chip/
    // 分组标题去前缀短名（见 commonSitePrefix）；「全部」
    // 跳转目标标题仍传全名。
    val commonPrefix = remember(done) {
        commonSitePrefix(done.map { it.sourceName })
    }
    val shown = if (selectedSource == null) done else done.filter { it.sourceKey == selectedSource }
    val shownKeys = remember(shown) { shown.uniqueLazyKeys { it.sourceKey.orEmpty() } }
    LazyColumn(
        state = listState,
        modifier = Modifier
            .fillMaxSize()
            .clearFocusOnDrag(focusManager),
        contentPadding = PaddingValues(top = topPad, bottom = 16.dp),
    ) {
        if (running || done.size > 1) {
            item(key = "search_leading") {
                Column {
                    val chipRowState = rememberLazyListState()
                    // 波浪进度+已搜状态行由 SearchResultsSection
                    // 顶部统一承接，此处只留站点 FilterChip 行。
                    if (done.size > 1) {
                        val chipKeys = remember(done) { done.uniqueLazyKeys { it.sourceKey.orEmpty() } }
                        LazyRow(
                            modifier = Modifier
                                .padding(top = 12.dp)
                                .mouseDragScroll(chipRowState),
                            state = chipRowState,
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            item(key = "filter_all") {
                                Md3FilterChip(
                                    selected = selectedSource == null,
                                    onClick = { onSelectSource(null) },
                                    label = stringResource(Res.string.common_all),
                                    modifier = Modifier.animateItem(
                                        fadeInSpec = motionEffectsSpec(),
                                        placementSpec = null,
                                        fadeOutSpec = motionFastEffectsSpec(),
                                    ),
                                )
                            }
                            itemsIndexed(done, key = { index, _ -> chipKeys.getOrElse(index) { "__idx_$index" } }) { _, result ->
                                Md3FilterChip(
                                    selected = selectedSource == result.sourceKey,
                                    onClick = {
                                        onSelectSource(
                                            if (selectedSource == result.sourceKey) null else result.sourceKey,
                                        )
                                    },
                                    label = displaySiteName(result.sourceName, commonPrefix),
                                    modifier = Modifier.animateItem(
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
        }
        itemsIndexed(shown, key = { index, _ -> shownKeys.getOrElse(index) { "__idx_$index" } }) { index, result ->
            Column(
                modifier = Modifier
                    .padding(top = 24.dp)
                    .animateItem(
                        fadeInSpec = motionEffectsSpec(),
                        placementSpec = null,
                        fadeOutSpec = motionFastEffectsSpec(),
                    ),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(
                            Res.string.search_group_count,
                            displaySiteName(result.sourceName, commonPrefix),
                            result.videos.size,
                        ),
                        style = Md3Theme.textStyles.sectionRefined,
                        color = Md3Theme.colorScheme.onBackground,
                        modifier = Modifier.weight(1f),
                    )
                    Md3Chip(
                        label = stringResource(Res.string.common_all),
                        selected = false,
                        selectable = false,
                        onClick = { onOpenAll(result.videos, result.sourceName) },
                    )
                }
                val rowState = rememberLazyListState()
                val videoKeys = remember(result.videos) { result.videos.uniqueLazyKeys { it.id.orEmpty() } }
                LazyRow(
                    state = rowState,
                    modifier = Modifier.mouseDragScroll(rowState),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    itemsIndexed(
                        result.videos,
                        key = { index, _ -> videoKeys.getOrElse(index) { "__idx_$index" } },
                    ) { index, video ->
                        VodCard(
                            video = video,
                            onClick = { onCardClick(video) },
                            onLongClick = { onCardLongClick(video) },
                            modifier = Modifier
                                .width(106.dp)
                                .animateItem(
                                    fadeInSpec = motionEffectsSpec(),
                                    placementSpec = null,
                                    fadeOutSpec = motionFastEffectsSpec(),
                                ),
                            style = VodCardStyle.Stacked,
                        )
                    }
                }
            }
        }
    }
}
