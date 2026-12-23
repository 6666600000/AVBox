package com.github.avbox.osc.ui.page

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.github.avbox.osc.bean.VodInfo
import com.github.avbox.osc.ui.components.AVBoxOptionMenuAction
import com.github.avbox.osc.ui.components.VodPoster
import com.github.avbox.osc.ui.components.motionEffectsSpec
import com.github.avbox.osc.ui.components.motionSpatialSpec
import com.github.avbox.osc.ui.components.WeekdayRes
import com.github.avbox.osc.ui.components.formatReminderTime
import com.github.avbox.osc.ui.components.joinedDaysText
import com.github.avbox.osc.util.EpisodeText
import com.github.avbox.osc.util.FollowDays
import com.github.avbox.shared.ui.resources.*
import kotlin.math.roundToInt
import org.jetbrains.compose.resources.stringResource
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.LinearProgressIndicator
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.*
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter
import top.yukonga.miuix.kmp.squircle.squircleClip

private val ScheduleIconSize = 16.dp

private val ScheduleTextIndent = 22.dp


private val FollowPosterCorner = 8.dp

private val FollowStatusDotSize = 10.dp

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FollowRow(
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
    var progressEntered by rememberSaveable { mutableStateOf(false) }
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
        else -> stringResource(Res.string.following_update_days, daysText)
    }
    Card(
        // 白卡压灰画布色差仅 8 级：1dp outline 描边定边界（深色同理）；
        // 卡圆角 20 与封面 8 在 12dp 内距下同心（20-12=8，登记偏离官方 16）。
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, MiuixTheme.colorScheme.outline, RoundedCornerShape(20.dp)),
        cornerRadius = 20.dp,
        colors = CardDefaults.defaultColors(
            color = MiuixTheme.colorScheme.surfaceContainer,
            contentColor = MiuixTheme.colorScheme.onSurfaceContainer,
        ),
        showIndication = true,
        onClick = onClick,
        onLongPress = onLongClick,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
                .height(IntrinsicSize.Min),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .width(72.dp)
                    .aspectRatio(3f / 4f),
            ) {
                VodPoster(
                    name = follow.name,
                    pic = follow.pic,
                    sourceKey = follow.sourceKey,
                    tmdbCacheOnly = true,
                    modifier = Modifier
                        .fillMaxSize()
                        .squircleClip(FollowPosterCorner),
                )
                if (editMode) {
                    SelectCheckbox(
                        selected = selected,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(6.dp),
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = follow.name ?: "",
                        style = MiuixTheme.textStyles.headline1,
                        fontWeight = FontWeight.Medium,
                        color = MiuixTheme.colorScheme.onSurfaceContainer,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    val statusText = stringResource(
                        if (watched) Res.string.following_watched else Res.string.following_not_watched,
                    )
                    Box(
                        modifier = Modifier
                            .size(FollowStatusDotSize)
                            .clip(CircleShape)
                            .background(if (watched) MiuixTheme.colorScheme.primary else MiuixTheme.colorScheme.error)
                            .semantics { contentDescription = statusText },
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    AVBoxOptionMenuAction(
                        options = listOf(
                            stringResource(Res.string.following_not_watched),
                            stringResource(Res.string.following_watched),
                        ),
                        selectedIndex = if (watched) 1 else 0,
                        onSelect = { index -> onWatchedChange(index == 1) },
                        contentDescription = stringResource(Res.string.player_menu_more),
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        painter = rememberSymbolPainter(MiuixIcons.Symbol.Schedule),
                        contentDescription = null,
                        tint = MiuixTheme.colorScheme.onSurfaceContainerVariant,
                        modifier = Modifier.size(ScheduleIconSize),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = scheduleText,
                        style = MiuixTheme.textStyles.body2,
                        color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (days.isNotEmpty() && scopedDay == null) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Spacer(modifier = Modifier.width(ScheduleTextIndent))
                        Text(
                            text = stringResource(Res.string.following_update_time, hourText),
                            style = MiuixTheme.textStyles.body2,
                            color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
                            maxLines = 1,
                        )
                    }
                }
                if (traktSchedule != null) {
                    // Trakt 官方排期（蓝字），与手填星期并存；不代表源站已上架。
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Spacer(modifier = Modifier.width(ScheduleTextIndent))
                        Text(
                            text = stringResource(
                                Res.string.trakt_next_episode,
                                traktSchedule.season,
                                traktSchedule.number,
                                formatTraktAirDate(traktSchedule.airsAtMillis),
                            ),
                            style = MiuixTheme.textStyles.body2,
                            color = MiuixTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                val eps = followEpisodeTotal(history, totalEpisodes)
                val episodeFraction = eps?.let { total ->
                    ((history?.playIndex ?: 0) + 1).coerceIn(1, total).toFloat() / total
                }
                val barProgress = playedPercent?.let { it / 100f } ?: episodeFraction ?: 0f
                val barColor = MiuixTheme.colorScheme.primary
                val progressAnim = remember {
                    Animatable(if (progressEntered) barProgress else 0f)
                }
                val progressEnterSpec = motionSpatialSpec<Float>()
                val progressUpdateSpec = motionEffectsSpec<Float>()
                LaunchedEffect(barProgress) {
                    val spec = if (progressEntered) progressUpdateSpec else progressEnterSpec
                    progressEntered = true
                    progressAnim.animateTo(barProgress, spec)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // 官方默认：高 6dp、primary/secondaryContainer。
                    LinearProgressIndicator(
                        progress = { progressAnim.value },
                        modifier = Modifier.weight(1f),
                    )
                    val progressText = when {
                        history != null && eps != null -> stringResource(
                            Res.string.history_episode_progress,
                            (history.playIndex + 1).coerceIn(1, eps),
                            eps,
                        )
                        playedPercent != null -> stringResource(Res.string.history_watched_percent, (barProgress * 100).roundToInt())
                        history == null -> stringResource(Res.string.following_not_watched)
                        else -> null
                    }
                    if (progressText != null) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = progressText,
                            style = MiuixTheme.textStyles.footnote2,
                            color = barColor,
                        )
                    }
                }
            }
        }
    }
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
