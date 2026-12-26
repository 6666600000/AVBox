package com.github.avbox.osc.ui.page

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.github.avbox.osc.bean.VodInfo
import com.github.avbox.osc.ui.SegmentedGroupRow
import com.github.avbox.osc.ui.components.AVBoxOptionMenuAction
import com.github.avbox.osc.ui.components.VodPoster
import com.github.avbox.osc.ui.components.WeekdayRes
import com.github.avbox.osc.ui.components.formatReminderTime
import com.github.avbox.osc.ui.components.joinedDaysText
import com.github.avbox.osc.ui.md3.Md3Theme
import com.github.avbox.osc.ui.md3.Text
import com.github.avbox.osc.util.EpisodeText
import com.github.avbox.osc.util.FollowDays
import com.github.avbox.shared.ui.resources.*
import kotlin.math.roundToInt
import org.jetbrains.compose.resources.stringResource

private val FollowStatusDotSize = 8.dp

/**
 * 追更分组列表行（屏 12）：海报缩略 + 标题，摘要为更新
 * 排期（+Trakt 下一集），波浪进度 + 集数/百分比贴行底，
 * 行尾已看状态点与已看菜单；今天更新以摘要文案呈现。
 */
@Composable
fun FollowRow(
    index: Int,
    count: Int,
    follow: FollowRowModel,
    history: VodInfo?,
    totalEpisodes: Int?,
    playedPercent: Int?,
    traktSchedule: TraktScheduleUi? = null,
    watched: Boolean,
    editMode: Boolean,
    selected: Boolean,
    selectedDay: Int?,
    today: Int,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onWatchedChange: (Boolean) -> Unit,
) {
    val days = FollowDays.decode(follow.updateDays)
    val daysText = if (days.isEmpty()) {
        ""
    } else {
        joinedDaysText(
            WeekdayRes.map { stringResource(it) },
            days,
            stringResource(Res.string.follow_days_separator),
        )
    }
    val hourText = formatReminderTime(follow.updateHour)
    val scopedDay = selectedDay?.takeIf { it in days }
    val scheduleText = when {
        days.isEmpty() -> stringResource(Res.string.following_no_schedule)
        scopedDay == today -> stringResource(Res.string.following_update_today_time, hourText)
        scopedDay != null -> stringResource(
            Res.string.following_update_time,
            stringResource(WeekdayRes[scopedDay]) + " " + hourText,
        )
        else -> stringResource(Res.string.following_update_days, daysText) +
            " · " + stringResource(Res.string.following_update_time, hourText)
    }
    val traktText = traktSchedule?.let {
        stringResource(
            Res.string.trakt_next_episode,
            it.season,
            it.number,
            formatTraktAirDate(it.airsAtMillis),
        )
    }
    val meta = listOfNotNull(scheduleText, traktText).joinToString("\n")
    val eps = followEpisodeTotal(history, totalEpisodes)
    val episodeFraction = eps?.let { total ->
        ((history?.playIndex ?: 0) + 1).coerceIn(1, total).toFloat() / total
    }
    val barProgress = playedPercent?.let { it / 100f } ?: episodeFraction ?: 0f
    val progressText = when {
        history != null && eps != null -> stringResource(
            Res.string.history_episode_progress,
            (history.playIndex + 1).coerceIn(1, eps),
            eps,
        )
        playedPercent != null -> stringResource(
            Res.string.history_watched_percent,
            (barProgress * 100).roundToInt(),
        )
        history == null -> stringResource(Res.string.following_not_watched)
        else -> null
    }
    SegmentedGroupRow(
        index = index,
        count = count,
        headline = follow.name.orEmpty(),
        modifier = modifier,
        leading = {
            VodPoster(
                name = follow.name,
                pic = follow.pic,
                sourceKey = follow.sourceKey,
                tmdbCacheOnly = true,
                modifier = Modifier
                    .size(width = 46.dp, height = 62.dp)
                    .clip(RoundedCornerShape(12.dp)),
            )
        },
        supporting = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = meta,
                    style = Md3Theme.textStyles.bodySmall,
                    color = Md3Theme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                )
                RecordsWavyProgress(
                    progress = barProgress,
                    progressText = progressText,
                )
            }
        },
        trailing = {
            if (editMode) {
                SelectCheckbox(selected = selected)
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val statusText = stringResource(
                        if (watched) {
                            Res.string.following_watched
                        } else {
                            Res.string.following_not_watched
                        },
                    )
                    Box(
                        modifier = Modifier
                            .size(FollowStatusDotSize)
                            .clip(CircleShape)
                            .background(
                                if (watched) {
                                    Md3Theme.colorScheme.primary
                                } else {
                                    Md3Theme.colorScheme.error
                                },
                            )
                            .semantics { contentDescription = statusText },
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    AVBoxOptionMenuAction(
                        options = listOf(
                            stringResource(Res.string.following_not_watched),
                            stringResource(Res.string.following_watched),
                        ),
                        selectedIndex = if (watched) 1 else 0,
                        onSelect = { idx -> onWatchedChange(idx == 1) },
                        contentDescription = stringResource(Res.string.player_menu_more),
                        tint = Md3Theme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        },
        onClick = onClick,
        onLongClick = onLongClick,
    )
}

private fun followEpisodeTotal(history: VodInfo?, totalEpisodes: Int?): Int? {
    if (history == null) return null
    val numberedEpisode = history.playNote.isNullOrEmpty() || EpisodeText.isNumberedEpisode(history.playNote)
    if (!numberedEpisode) return null
    return totalEpisodes ?: parseEpisodeTotal(history.note) ?: parseEpisodeTotal(history.state)
}

private fun formatTraktAirDate(millis: Long): String {
    val calendar = java.util.Calendar.getInstance()
    val target = java.util.Calendar.getInstance().apply { timeInMillis = millis }
    val sameYear = calendar.get(java.util.Calendar.YEAR) == target.get(java.util.Calendar.YEAR)
    val pattern = if (sameYear) "M月d日" else "yyyy年M月d日" // i18n: keep(日期格式)
    return java.text.SimpleDateFormat(pattern, java.util.Locale.getDefault()).format(java.util.Date(millis))
}
