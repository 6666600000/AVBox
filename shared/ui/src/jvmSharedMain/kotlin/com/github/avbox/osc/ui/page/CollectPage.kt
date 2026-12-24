package com.github.avbox.osc.ui.page

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.github.avbox.osc.ui.WindowSize
import com.github.avbox.osc.ui.components.Md3Chip
import com.github.avbox.osc.ui.components.motionEffectsSpec
import com.github.avbox.osc.ui.components.motionSpatialSpec
import com.github.avbox.osc.ui.uniqueLazyKeys
import com.github.avbox.shared.ui.resources.*
import org.jetbrains.compose.resources.stringResource

private enum class CollectFilter { All, Available, Unavailable }

/**
 * 收藏段 B 深化：FilterChip 筛选行 + 两列大卡。收藏数据无
 * 类型字段（电视剧/电影/综艺无来源），筛选维度用真实可得的
 * 源可用性：全部/可用/源不可用。
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CollectTab(
    items: List<CollectRowModel>,
    loading: Boolean,
    placementAnim: Boolean,
    unavailableKeys: Set<String>,
    columns: Int,
    listState: LazyGridState,
    editMode: Boolean,
    selected: Set<Int>,
    onToggleSelected: (Int) -> Unit,
    onRequestDelete: (CollectRowModel) -> Unit,
    onOpenItem: (CollectRowModel) -> Unit,
    navStart: Dp,
    navBottom: Dp,
) {
    val effectsSpec = motionEffectsSpec<Float>()
    val spatialSpec = motionSpatialSpec<IntOffset>()
    var filter by rememberSaveable { mutableStateOf(CollectFilter.All) }
    val isUnavailable: (CollectRowModel) -> Boolean = { item ->
        item.sourceKey?.let { unavailableKeys.contains(it) } == true
    }
    val visible = remember(items, filter, unavailableKeys) {
        when (filter) {
            CollectFilter.All -> items
            CollectFilter.Available -> items.filterNot(isUnavailable)
            CollectFilter.Unavailable -> items.filter(isUnavailable)
        }
    }
    when {
        loading -> Box(modifier = Modifier.fillMaxSize())

        else -> AnimatedContent(
            targetState = items.isEmpty(),
            transitionSpec = {
                fadeIn(animationSpec = effectsSpec) togetherWith
                    fadeOut(animationSpec = effectsSpec)
            },
            label = "collectContent",
        ) { empty ->
            if (empty) {
                Box(modifier = Modifier.fillMaxSize())
            } else {
                Column(modifier = Modifier.fillMaxSize()) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(start = 16.dp + navStart, end = 16.dp, top = 16.dp),
                    ) {
                        Md3Chip(
                            label = stringResource(Res.string.common_all),
                            selected = filter == CollectFilter.All,
                            onClick = { filter = CollectFilter.All },
                        )
                        Md3Chip(
                            label = stringResource(Res.string.collect_filter_available),
                            selected = filter == CollectFilter.Available,
                            onClick = { filter = CollectFilter.Available },
                        )
                        Md3Chip(
                            label = stringResource(Res.string.collect_filter_unavailable),
                            selected = filter == CollectFilter.Unavailable,
                            onClick = { filter = CollectFilter.Unavailable },
                        )
                    }
                    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                        // B 两列大卡：手机固定 2 列，宽屏按收藏列数
                        // 设置与目标卡宽增列（设置不失效）。
                        val gridColumns = if (maxWidth < 600.dp) {
                            2
                        } else {
                            WindowSize.gridColumns(
                                availableWidthDp = (maxWidth - 32.dp - navStart).value.toInt(),
                                minColumns = columns,
                            )
                        }
                        val itemKeys = remember(visible) {
                            visible.uniqueLazyKeys { it.id.toString() }
                        }
                        LazyVerticalGrid(
                            state = listState,
                            columns = GridCells.Fixed(gridColumns),
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(
                                start = 16.dp + navStart,
                                end = 16.dp,
                                top = 12.dp,
                                bottom = 16.dp + navBottom,
                            ),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            itemsIndexed(
                                visible,
                                key = { index, _ -> itemKeys.getOrElse(index) { "__idx_$index" } },
                            ) { _, item ->
                                val unavailable = isUnavailable(item)
                                RecordsBigCard(
                                    name = item.name,
                                    pic = item.pic,
                                    sourceKey = item.sourceKey,
                                    meta = if (unavailable) {
                                        stringResource(Res.string.source_unavailable)
                                    } else {
                                        ""
                                    },
                                    progress = null,
                                    progressText = null,
                                    badge = if (unavailable) {
                                        stringResource(Res.string.collect_filter_unavailable)
                                    } else {
                                        null
                                    },
                                    badgeError = unavailable,
                                    editMode = editMode,
                                    selected = item.id in selected,
                                    modifier = Modifier.animateItem(
                                        fadeInSpec = effectsSpec,
                                        placementSpec = if (placementAnim) spatialSpec else null,
                                        fadeOutSpec = effectsSpec,
                                    ),
                                    onClick = {
                                        if (editMode) {
                                            onToggleSelected(item.id)
                                        } else {
                                            onOpenItem(item)
                                        }
                                    },
                                    onLongClick = {
                                        if (editMode) {
                                            onToggleSelected(item.id)
                                        } else {
                                            onRequestDelete(item)
                                        }
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
