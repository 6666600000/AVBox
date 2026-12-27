package com.github.avbox.osc.ui.page

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.github.avbox.osc.bean.VodInfo
import com.github.avbox.osc.ui.CookiePlayButton
import com.github.avbox.osc.ui.SegmentedGroupRow
import com.github.avbox.osc.ui.components.VodPoster
import com.github.avbox.osc.ui.components.animateScrollToItemWithMotion
import com.github.avbox.osc.ui.components.motionEffectsSpec
import com.github.avbox.osc.ui.components.motionSpatialSpec
import com.github.avbox.osc.ui.md3.Md3Theme
import com.github.avbox.osc.ui.md3.Text
import com.github.avbox.osc.ui.uniqueLazyKeys
import com.github.avbox.osc.util.EpisodeText
import com.github.avbox.osc.util.TimeAgoUnit
import com.github.avbox.osc.util.VodKeys
import com.github.avbox.osc.util.timeAgoValueOf
import com.github.avbox.shared.ui.resources.*
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource

private data class HistoryContent(
    val items: List<VodInfo>,
    val episodeTotals: Map<String, Int>,
    val playedPercents: Map<String, Int>,
)

fun historyKey(item: VodInfo): String = item.sourceKey + "|" + item.id

/**
 * 记录段（屏 11）：按日期分组的分组列表行（海报缩略
 * 46×62、标题、集数/进度摘要、波浪进度贴行底、行尾
 * 异形续播钮）。纯列表（偏差第 26 条：删 1–2 条时
 * 收藏/追更「推荐」填充整段；0 条空态由宿主 overlay
 * 承接，编辑态不变）。
 */
@Composable
fun HistoryTab(
    items: List<VodInfo>,
    loading: Boolean,
    episodeTotals: Map<String, Int>,
    playedPercents: Map<String, Int>,
    incognito: Boolean,
    placementAnim: Boolean,
    listState: androidx.compose.foundation.lazy.grid.LazyGridState,
    editMode: Boolean,
    selected: Set<String>,
    onToggleSelected: (String) -> Unit,
    onRequestDelete: (VodInfo) -> Unit,
    onOpenItem: (VodInfo) -> Unit,
    navStart: Dp,
    navBottom: Dp,
) {
    val nowMsState = rememberMinuteTickState()
    val effectsSpec = motionEffectsSpec<Float>()
    val spatialSpec = motionSpatialSpec<IntOffset>()
    val columnState = rememberLazyListState()
    // 宿主回顶信号走 grid state（存量接口）；列表形态下
    // 同步滚动到顶，保持回顶行为不丢。
    LaunchedEffect(listState.firstVisibleItemIndex) {
        if (listState.firstVisibleItemIndex == 0 &&
            columnState.firstVisibleItemIndex > 0
        ) {
            columnState.animateScrollToItemWithMotion(0)
        }
    }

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
            if (content.items.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize())
            } else {
                val groups = remember(content.items, nowMsState.value) {
                    historyDateGroups(content.items, nowMsState.value)
                }
                LazyColumn(
                    state = columnState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 16.dp + navStart,
                        end = 16.dp,
                        top = 16.dp,
                        // FAB 菜单悬浮位：末行不被盖。
                        bottom = 96.dp + navBottom,
                    ),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    groups.forEach { group ->
                        item(key = "history-group-" + group.bucket) {
                            Text(
                                text = historyGroupLabel(group),
                                style = Md3Theme.textStyles.labelLarge,
                                color = Md3Theme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 12.dp, bottom = 10.dp),
                            )
                        }
                        val groupKeys = group.items.uniqueLazyKeys(::historyKey)
                        itemsIndexed(
                            group.items,
                            key = { index, _ ->
                                "h-" + groupKeys.getOrElse(index) { "__idx_$index" }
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
                            SegmentedGroupRow(
                                index = index,
                                count = group.items.size,
                                headline = item.name.orEmpty(),
                                modifier = Modifier.animateItem(
                                    fadeInSpec = effectsSpec,
                                    placementSpec = if (placementAnim) spatialSpec else null,
                                    fadeOutSpec = effectsSpec,
                                ),
                                leading = {
                                    VodPoster(
                                        name = item.name,
                                        pic = item.pic,
                                        year = item.year,
                                        sourceKey = item.sourceKey,
                                        tmdbCacheOnly = true,
                                        altName = item.en,
                                        modifier = Modifier
                                            .size(width = 46.dp, height = 62.dp)
                                            .clip(RoundedCornerShape(12.dp)),
                                    )
                                },
                                supporting = {
                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Text(
                                            text = historyMeta(
                                                item,
                                                playedPercent,
                                                nowMsState.value,
                                            ),
                                            style = Md3Theme.textStyles.bodySmall,
                                            color = Md3Theme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                        )
                                        RecordsWavyProgress(
                                            progress = historyProgress(
                                                item,
                                                totalEpisodes,
                                                playedPercent,
                                            ),
                                            progressText = historyProgressText(
                                                item,
                                                totalEpisodes,
                                                playedPercent,
                                            ),
                                        )
                                    }
                                },
                                trailing = {
                                    if (editMode) {
                                        SelectCheckbox(selected = itemKey in selected)
                                    } else {
                                        CookiePlayButton(
                                            contentDescription = stringResource(
                                                Res.string.records_resume,
                                            ),
                                            onClick = onClick,
                                        )
                                    }
                                },
                                onClick = onClick,
                                onLongClick = {
                                    if (editMode) {
                                        onToggleSelected(itemKey)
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

private data class HistoryDateGroup(
    val bucket: Int,
    val dateMs: Long,
    val items: List<VodInfo>,
)

/** 日期分桶：0 今天 / 1 昨天 / 2 更早（按本地日历日）。 */
private fun historyDateGroups(items: List<VodInfo>, nowMs: Long): List<HistoryDateGroup> {
    fun dayStart(ms: Long): Long = Calendar.getInstance().apply {
        timeInMillis = ms
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis
    val todayStart = dayStart(nowMs)
    val yesterdayStart = todayStart - 24L * 60 * 60 * 1000
    val buckets = items.groupBy { item ->
        when {
            item.updateTime >= todayStart -> 0
            item.updateTime >= yesterdayStart -> 1
            else -> 2
        }
    }
    return buckets.entries.sortedBy { it.key }.map { (bucket, groupItems) ->
        HistoryDateGroup(
            bucket = bucket,
            dateMs = groupItems.firstOrNull()?.updateTime ?: nowMs,
            items = groupItems,
        )
    }
}

@Composable
private fun historyGroupLabel(group: HistoryDateGroup): String {
    val label = stringResource(
        when (group.bucket) {
            0 -> Res.string.records_today
            1 -> Res.string.records_yesterday
            else -> Res.string.records_earlier
        },
    )
    if (group.bucket == 2) return label
    val date = SimpleDateFormat("M月d日", Locale.getDefault()) // i18n: keep(日期格式)
        .format(Date(group.dateMs))
    return label + " · " + date
}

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
