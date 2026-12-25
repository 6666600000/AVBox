package com.github.avbox.osc.ui.page

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.github.avbox.osc.bean.VodInfo
import com.github.avbox.osc.ui.WindowSize
import com.github.avbox.osc.ui.components.motionEffectsSpec
import com.github.avbox.osc.ui.md3.Md3Theme
import com.github.avbox.osc.ui.md3.Text
import com.github.avbox.osc.ui.components.motionSpatialSpec
import com.github.avbox.osc.ui.uniqueLazyKeys
import com.github.avbox.osc.util.EpisodeText
import com.github.avbox.osc.util.TimeAgoUnit
import com.github.avbox.osc.util.VodKeys
import com.github.avbox.osc.util.timeAgoValueOf
import com.github.avbox.shared.ui.resources.*
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource

private data class HistoryContent(
    val items: List<VodInfo>,
    val episodeTotals: Map<String, Int>,
    val playedPercents: Map<String, Int>,
)

fun historyKey(item: VodInfo): String = item.sourceKey + "|" + item.id

/**
 * 记录段 B 深化：首项 hero 继续观看大卡（全宽），其余两列
 * 大卡（宽屏按目标卡宽增列）；波浪续播进度 + 已看百分比。
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HistoryTab(
    items: List<VodInfo>,
    loading: Boolean,
    episodeTotals: Map<String, Int>,
    playedPercents: Map<String, Int>,
    incognito: Boolean,
    placementAnim: Boolean,
    listState: LazyGridState,
    editMode: Boolean,
    selected: Set<String>,
    onToggleSelected: (String) -> Unit,
    onRequestDelete: (VodInfo) -> Unit,
    onOpenItem: (VodInfo) -> Unit,
    navStart: Dp,
    navBottom: Dp,
    // 少量记录时推荐填充：收藏/追更真实数据（无新数据管线）。
    recommendCollect: List<CollectRowModel> = emptyList(),
    recommendFollowing: List<FollowEntry> = emptyList(),
    onOpenCollect: (CollectRowModel) -> Unit = {},
    onOpenFollowing: (FollowRowModel) -> Unit = {},
) {
    val nowMsState = rememberMinuteTickState()
    val effectsSpec = motionEffectsSpec<Float>()
    val spatialSpec = motionSpatialSpec<IntOffset>()

    when {
        incognito -> Box(modifier = Modifier.fillMaxSize())

        loading -> Box(modifier = Modifier.fillMaxSize())

        else -> AnimatedContent(
            targetState = HistoryContent(items, episodeTotals, playedPercents),
            contentKey = { it.items.isEmpty() },
            transitionSpec = {
                fadeIn(animationSpec = effectsSpec) togetherWith
                    fadeOut(animationSpec = effectsSpec)
            },
            label = "historyContent",
        ) { content ->
            val itemKeys = remember(content.items) { content.items.uniqueLazyKeys(::historyKey) }
            if (content.items.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize())
            } else {
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val columns = WindowSize.gridColumns(
                        availableWidthDp = (maxWidth - 32.dp - navStart).value.toInt(),
                        minColumns = 2,
                    )
                    LazyVerticalGrid(
                        state = listState,
                        columns = GridCells.Fixed(columns),
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = 16.dp + navStart,
                            end = 16.dp,
                            top = 16.dp,
                            bottom = 16.dp + navBottom,
                        ),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        itemsIndexed(
                            content.items,
                            key = { index, _ -> itemKeys.getOrElse(index) { "__idx_$index" } },
                            span = { index, _ ->
                                if (index == 0) GridItemSpan(maxLineSpan) else GridItemSpan(1)
                            },
                        ) { index, item ->
                            val itemKey = historyKey(item)
                            val totalEpisodes = content.episodeTotals[
                                VodKeys.of(item.sourceKey, item.id),
                            ]
                            val playedPercent = content.playedPercents[
                                VodKeys.of(item.sourceKey, item.id),
                            ]
                            val onClick = {
                                if (editMode) onToggleSelected(itemKey) else onOpenItem(item)
                            }
                            val onLongClick = {
                                if (editMode) onToggleSelected(itemKey) else onRequestDelete(item)
                            }
                            val animModifier = Modifier.animateItem(
                                fadeInSpec = effectsSpec,
                                placementSpec = if (placementAnim) spatialSpec else null,
                                fadeOutSpec = effectsSpec,
                            )
                            if (index == 0) {
                                RecordsHeroCard(
                                    title = stringResource(
                                        Res.string.records_continue_watching,
                                    ) + " · " + item.name.orEmpty(),
                                    meta = historyMeta(item, playedPercent, nowMsState.value),
                                    pic = item.pic,
                                    sourceKey = item.sourceKey,
                                    year = item.year,
                                    altName = item.en,
                                    progress = historyProgress(item, totalEpisodes, playedPercent),
                                    resumeText = stringResource(Res.string.records_resume),
                                    editMode = editMode,
                                    selected = itemKey in selected,
                                    modifier = animModifier,
                                    onClick = onClick,
                                    onLongClick = onLongClick,
                                )
                            } else {
                                RecordsBigCard(
                                    name = item.name,
                                    pic = item.pic,
                                    sourceKey = item.sourceKey,
                                    year = item.year,
                                    altName = item.en,
                                    meta = historyMeta(item, playedPercent, nowMsState.value),
                                    progress = historyProgress(item, totalEpisodes, playedPercent),
                                    progressText = historyProgressText(
                                        item,
                                        totalEpisodes,
                                        playedPercent,
                                    ),
                                    badge = null,
                                    editMode = editMode,
                                    selected = itemKey in selected,
                                    modifier = animModifier,
                                    onClick = onClick,
                                    onLongClick = onLongClick,
                                )
                            }
                        }
                        // 少量（≤2 条）时推荐填充，避免 hero 下
                        // 大面积纯空白；编辑态不显。
                        val recommend = if (!editMode && content.items.size <= 2) {
                            val historyNames = content.items.mapNotNull { it.name }.toSet()
                            buildList {
                                recommendCollect.forEach { item ->
                                    if (item.name !in historyNames) {
                                        add(
                                            RecommendEntry(
                                                key = "collect-" + item.id,
                                                name = item.name,
                                                pic = item.pic,
                                                sourceKey = item.sourceKey,
                                                fromCollect = true,
                                                onClick = { onOpenCollect(item) },
                                            ),
                                        )
                                    }
                                }
                                recommendFollowing.forEach { entry ->
                                    if (entry.follow.name !in historyNames) {
                                        add(
                                            RecommendEntry(
                                                key = "following-" + entry.follow.id,
                                                name = entry.follow.name,
                                                pic = entry.follow.pic,
                                                sourceKey = entry.follow.sourceKey,
                                                fromCollect = false,
                                                onClick = {
                                                    onOpenFollowing(entry.follow)
                                                },
                                            ),
                                        )
                                    }
                                }
                            }.take(6)
                        } else {
                            emptyList()
                        }
                        if (recommend.isNotEmpty()) {
                            item(
                                key = "records-recommend-header",
                                span = { GridItemSpan(maxLineSpan) },
                            ) {
                                Text(
                                    text = stringResource(Res.string.home_recommend),
                                    style = Md3Theme.textStyles.section,
                                    color = Md3Theme.colorScheme.onSurface,
                                )
                            }
                            items(
                                recommend,
                                key = { it.key },
                            ) { entry ->
                                RecordsBigCard(
                                    name = entry.name,
                                    pic = entry.pic,
                                    sourceKey = entry.sourceKey,
                                    meta = stringResource(
                                        if (entry.fromCollect) {
                                            Res.string.common_collect
                                        } else {
                                            Res.string.records_segment_following
                                        },
                                    ),
                                    progress = null,
                                    progressText = null,
                                    badge = null,
                                    editMode = false,
                                    selected = false,
                                    onClick = entry.onClick,
                                    onLongClick = entry.onClick,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private data class RecommendEntry(
    val key: String,
    val name: String?,
    val pic: String?,
    val sourceKey: String?,
    val fromCollect: Boolean,
    val onClick: () -> Unit,
)

@Composable
private fun historyEpisodeLabel(item: VodInfo): String {
    val numbered = item.playNote.isNullOrEmpty() || EpisodeText.isNumberedEpisode(item.playNote)
    return when {
        item.playNote.isNullOrEmpty() -> item.note ?: ""
        numbered -> stringResource(Res.string.history_episode_num, item.playIndex + 1)
        else -> item.playNote
    }
}

@Composable
private fun historyMeta(item: VodInfo, playedPercent: Int?, nowMs: Long): String {
    val watched = playedPercent?.let { stringResource(Res.string.history_see_percent, it) }
    val time = historyTimeAgo(item.updateTime, nowMs)
    val unavailable = if (item.sourceUnavailable) {
        stringResource(Res.string.source_unavailable)
    } else {
        ""
    }
    return listOf(historyEpisodeLabel(item), watched.orEmpty(), time, unavailable)
        .filter { it.isNotEmpty() }
        .joinToString(" · ")
}

private fun historyEpisodeTotal(item: VodInfo, totalEpisodes: Int?): Int? {
    val numbered = item.playNote.isNullOrEmpty() || EpisodeText.isNumberedEpisode(item.playNote)
    if (!numbered) return null
    return totalEpisodes ?: parseEpisodeTotal(item.note) ?: parseEpisodeTotal(item.state)
}

private fun historyProgress(item: VodInfo, totalEpisodes: Int?, playedPercent: Int?): Float {
    val eps = historyEpisodeTotal(item, totalEpisodes)
    val fraction = eps?.let { total ->
        (item.playIndex + 1).coerceIn(1, total).toFloat() / total
    }
    return playedPercent?.let { it / 100f } ?: fraction ?: 0f
}

@Composable
private fun historyProgressText(item: VodInfo, totalEpisodes: Int?, playedPercent: Int?): String? {
    val eps = historyEpisodeTotal(item, totalEpisodes)
    return when {
        eps != null -> stringResource(
            Res.string.history_episode_progress,
            (item.playIndex + 1).coerceIn(1, eps),
            eps,
        )

        playedPercent != null -> stringResource(Res.string.history_watched_percent, playedPercent)
        else -> null
    }
}

@Composable
private fun historyTimeAgo(atMs: Long, nowMs: Long): String {
    if (atMs <= 0L) return ""
    val ago = timeAgoValueOf(atMs, nowMs)
    return when (ago.unit) {
        TimeAgoUnit.JustNow -> stringResource(Res.string.time_ago_just_now)
        TimeAgoUnit.Minutes -> stringResource(Res.string.time_ago_minutes, ago.value)
        TimeAgoUnit.Hours -> stringResource(Res.string.time_ago_hours, ago.value)
        TimeAgoUnit.Days -> stringResource(Res.string.time_ago_days, ago.value)
        TimeAgoUnit.Months -> stringResource(Res.string.time_ago_months, ago.value)
    }
}

@Composable
private fun rememberMinuteTickState(): State<Long> {
    val nowMs = remember { mutableStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(MINUTE_MS - System.currentTimeMillis() % MINUTE_MS)
            nowMs.value = System.currentTimeMillis()
        }
    }
    return nowMs
}

private const val MINUTE_MS = 60_000L
