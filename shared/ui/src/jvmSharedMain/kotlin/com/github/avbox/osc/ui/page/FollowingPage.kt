package com.github.avbox.osc.ui.page

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.github.avbox.osc.ui.components.LoadState
import com.github.avbox.osc.ui.components.LoadStateActionButton
import com.github.avbox.osc.ui.components.LoadStateBox
import com.github.avbox.osc.ui.components.WeekdayChip
import com.github.avbox.osc.ui.components.WeekdayRes
import com.github.avbox.osc.ui.components.motionEffectsSpec
import com.github.avbox.osc.ui.components.motionSpatialSpec
import com.github.avbox.osc.ui.md3.Button
import com.github.avbox.osc.ui.md3.ButtonDefaults
import com.github.avbox.osc.ui.md3.Icon
import com.github.avbox.osc.ui.md3.Md3Icons
import com.github.avbox.osc.ui.md3.Md3Theme
import com.github.avbox.osc.ui.md3.Text
import com.github.avbox.osc.ui.md3.rememberSymbolPainter
import com.github.avbox.osc.ui.uniqueLazyKeys
import com.github.avbox.osc.util.FollowDays
import com.github.avbox.osc.util.VodKeys
import com.github.avbox.shared.ui.resources.*
import org.jetbrains.compose.resources.stringResource

/**
 * 追更段（屏 12）：更新提醒 container 大卡（今天有更新
 * 时）、星期条（存量筛选，设计稿无，偏差 D-追更星期条）、
 * 「正在追」分组列表行；Trakt 排期数据存在时状态作
 * 小字附注，不做横幅。顶栏/分段/编辑操作条/删除弹窗
 * 由 RecordsPage 统一承载。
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
    val listState = rememberLazyListState()
    val follows = remember(items) { items.map { it.follow } }
    val visible = remember(items, selectedDay) { FollowListRules.visible(items, selectedDay) }
    val todayCount = remember(items, today) {
        FollowListRules.dayCounts(items)[today] ?: 0
    }
    val todayNames = remember(items, today) {
        items.filter { today in FollowDays.decode(it.follow.updateDays) }
            .mapNotNull { it.follow.name }
    }

    LaunchedEffect(follows) { onPruneSelection(follows.map { it.id }.toSet()) }
    LaunchedEffect(selectedDay) { if (visible.isNotEmpty()) listState.scrollToItem(0) }

    when {
        loading -> Box(modifier = Modifier.fillMaxSize())

        items.isEmpty() -> Box(modifier = Modifier.fillMaxSize())

        else -> Column(modifier = Modifier.fillMaxSize()) {
            if (todayCount > 0) {
                // 更新提醒大卡：primaryContainer 圆角 24，
                // 关键数字强调字重，「去看」筛到今天。
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp + navStart, end = 16.dp, top = 16.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(Md3Theme.colorScheme.primaryContainer)
                        .padding(18.dp),
                ) {
                    Icon(
                        painter = rememberSymbolPainter(Md3Icons.Symbol.NotificationsActive),
                        contentDescription = null,
                        tint = Md3Theme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(30.dp),
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(
                                Res.string.following_today_count,
                                todayCount,
                            ),
                            style = Md3Theme.textStyles.titleMediumEmphasized,
                            color = Md3Theme.colorScheme.onPrimaryContainer,
                            maxLines = 1,
                        )
                        if (todayNames.isNotEmpty()) {
                            Text(
                                text = todayNames.joinToString(" · "),
                                style = Md3Theme.textStyles.bodySmall,
                                color = Md3Theme.colorScheme.onPrimaryContainer
                                    .copy(alpha = 0.85f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Button(
                        onClick = { onSelectDay(today) },
                        colors = ButtonDefaults.buttonColorsPrimary(),
                    ) {
                        Text(
                            text = stringResource(Res.string.following_go_watch),
                            style = Md3Theme.textStyles.button,
                        )
                    }
                }
            }
            WeekdayFilterBar(
                items = items,
                selectedDay = selectedDay,
                onSelectDay = onSelectDay,
                navStart = navStart,
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp + navStart, end = 16.dp, bottom = 10.dp),
            ) {
                Text(
                    text = stringResource(Res.string.following_watching_now),
                    style = Md3Theme.textStyles.titleMediumEmphasized,
                    color = Md3Theme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
                if (traktSchedule.isNotEmpty()) {
                    // Trakt 状态小字附注（屏 12）：仅排期数据
                    // 实际存在时显，不冒充连接状态。
                    Text(
                        text = "Trakt " + stringResource(Res.string.trakt_connected),
                        style = Md3Theme.textStyles.labelMedium,
                        color = Md3Theme.colorScheme.primary,
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        painter = rememberSymbolPainter(Md3Icons.Symbol.CheckCircle),
                        contentDescription = null,
                        tint = Md3Theme.colorScheme.primary,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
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
                val itemKeys = remember(visible) {
                    visible.uniqueLazyKeys { it.follow.id.toString() }
                }
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 16.dp + navStart,
                        end = 16.dp,
                        top = 0.dp,
                        bottom = 96.dp + navBottom,
                    ),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    itemsIndexed(
                        visible,
                        key = { index, _ -> itemKeys.getOrElse(index) { "__idx_$index" } },
                    ) { index, entry ->
                        val follow = entry.follow
                        FollowRow(
                            index = index,
                            count = visible.size,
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
            .padding(start = 16.dp + navStart, end = 8.dp, top = 12.dp, bottom = 12.dp),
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
