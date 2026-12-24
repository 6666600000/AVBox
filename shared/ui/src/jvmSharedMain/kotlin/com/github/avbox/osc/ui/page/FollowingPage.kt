package com.github.avbox.osc.ui.page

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
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.github.avbox.osc.ui.WindowSize
import com.github.avbox.osc.ui.components.LoadState
import com.github.avbox.osc.ui.components.LoadStateActionButton
import com.github.avbox.osc.ui.components.LoadStateBox
import com.github.avbox.osc.ui.components.WeekdayChip
import com.github.avbox.osc.ui.components.WeekdayRes
import com.github.avbox.osc.ui.components.motionEffectsSpec
import com.github.avbox.osc.ui.components.motionSpatialSpec
import com.github.avbox.osc.ui.md3.Md3Theme
import com.github.avbox.osc.ui.md3.Text
import com.github.avbox.osc.ui.uniqueLazyKeys
import com.github.avbox.osc.util.VodKeys
import com.github.avbox.shared.ui.resources.*
import org.jetbrains.compose.resources.stringResource

/**
 * 追更段 B 深化（记录页三段之一，原独立追剧 tab 已合并）：
 * 「本周追更」+ 今天更新计数行、星期条、两列大卡。
 * 顶栏/分段/编辑操作条/删除弹窗由 RecordsPage 统一承载。
 */
@Composable
fun FollowingTab(
    items: List<FollowEntry>,
    loading: Boolean,
    today: Int,
    selectedDay: Int?,
    editMode: Boolean,
    selected: Set<Int>,
    episodeTotals: Map<String, Int>,
    playedPercents: Map<String, Int>,
    traktSchedule: Map<String, TraktScheduleUi> = emptyMap(),
    navStart: Dp,
    navBottom: Dp,
    onSelectDay: (Int?) -> Unit,
    onToggleSelected: (Int) -> Unit,
    onPruneSelection: (Set<Int>) -> Unit,
    onSetWatched: (Int, Boolean) -> Unit,
    onRequestDelete: (FollowRowModel) -> Unit,
    onOpenItem: (FollowRowModel) -> Unit,
) {
    val effectsSpec = motionEffectsSpec<Float>()
    val placementSpec = motionSpatialSpec<IntOffset>()
    val listState = rememberLazyGridState()
    val follows = remember(items) { items.map { it.follow } }
    val visible = remember(items, selectedDay) { FollowListRules.visible(items, selectedDay) }
    val todayCount = remember(items, today) {
        FollowListRules.dayCounts(items)[today] ?: 0
    }

    LaunchedEffect(follows) { onPruneSelection(follows.map { it.id }.toSet()) }
    LaunchedEffect(selectedDay) { if (visible.isNotEmpty()) listState.scrollToItem(0) }

    when {
        loading -> Box(modifier = Modifier.fillMaxSize())

        items.isEmpty() -> Box(modifier = Modifier.fillMaxSize())

        else -> Column(modifier = Modifier.fillMaxSize()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp + navStart, end = 16.dp, top = 16.dp),
            ) {
                Text(
                    text = stringResource(Res.string.following_week_title),
                    style = Md3Theme.textStyles.titleMediumEmphasized,
                    color = Md3Theme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
                if (todayCount > 0) {
                    Text(
                        text = stringResource(Res.string.following_today_count, todayCount),
                        style = Md3Theme.textStyles.labelLarge,
                        color = Md3Theme.colorScheme.primary,
                    )
                }
            }
            WeekdayFilterBar(
                items = items,
                selectedDay = selectedDay,
                onSelectDay = onSelectDay,
                navStart = navStart,
            )
            if (visible.isEmpty()) {
                LoadStateBox(
                    state = LoadState.Empty,
                    emptyText = stringResource(Res.string.following_day_empty),
                    errorText = "",
                    retryText = "",
                    emptyAction = {
                        LoadStateActionButton(
                            text = stringResource(Res.string.following_view_week),
                            onClick = { onSelectDay(null) },
                        )
                    },
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val columns = WindowSize.gridColumns(
                        availableWidthDp = (maxWidth - 32.dp - navStart).value.toInt(),
                        minColumns = 2,
                    )
                    val itemKeys = remember(visible) {
                        visible.uniqueLazyKeys { it.follow.id.toString() }
                    }
                    LazyVerticalGrid(
                        state = listState,
                        columns = GridCells.Fixed(columns),
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = 16.dp + navStart,
                            end = 16.dp,
                            top = 4.dp,
                            bottom = 16.dp + navBottom,
                        ),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        itemsIndexed(
                            visible,
                            key = { index, _ -> itemKeys.getOrElse(index) { "__idx_$index" } },
                        ) { _, entry ->
                            val follow = entry.follow
                            FollowRow(
                                follow = follow,
                                history = entry.history,
                                totalEpisodes = episodeTotals[
                                    VodKeys.of(follow.sourceKey, follow.vodId),
                                ],
                                traktSchedule = traktSchedule[
                                    VodKeys.of(follow.sourceKey, follow.vodId),
                                ],
                                playedPercent = playedPercents[
                                    VodKeys.of(follow.sourceKey, follow.vodId),
                                ],
                                watched = FollowListRules.isWatched(entry, selectedDay),
                                editMode = editMode,
                                selected = follow.id in selected,
                                selectedDay = selectedDay,
                                today = today,
                                modifier = Modifier.animateItem(
                                    fadeInSpec = effectsSpec,
                                    placementSpec = placementSpec,
                                    fadeOutSpec = effectsSpec,
                                ),
                                onClick = {
                                    if (editMode) {
                                        onToggleSelected(follow.id)
                                    } else {
                                        onOpenItem(follow)
                                    }
                                },
                                onLongClick = {
                                    if (editMode) {
                                        onToggleSelected(follow.id)
                                    } else {
                                        onRequestDelete(follow)
                                    }
                                },
                                onWatchedChange = { onSetWatched(follow.id, it) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WeekdayFilterBar(
    items: List<FollowEntry>,
    selectedDay: Int?,
    onSelectDay: (Int?) -> Unit,
    navStart: Dp,
) {
    val counts = remember(items) { FollowListRules.dayCounts(items) }
    val labels = WeekdayRes.map { stringResource(it) }
    // WeekdayChip 内预留徽章位 top/end 8：顶距收 0、格距
    // 收 4（+格内 end 8 = 视觉 12），总高与改前一致。
    Row(
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp + navStart, end = 8.dp, top = 8.dp, bottom = 12.dp),
    ) {
        WeekdayChip(
            label = stringResource(Res.string.following_week),
            selected = selectedDay == null,
            onClick = { onSelectDay(null) },
            modifier = Modifier.weight(1f),
            compact = true,
        )
        labels.forEachIndexed { index, label ->
            WeekdayChip(
                label = label,
                selected = selectedDay == index,
                badgeCount = counts[index] ?: 0,
                onClick = { onSelectDay(index) },
                modifier = Modifier.weight(1f),
                compact = true,
            )
        }
    }
}
