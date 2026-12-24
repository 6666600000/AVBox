package com.github.avbox.osc.ui.page

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.github.avbox.osc.bean.VodInfo
import com.github.avbox.osc.ui.components.VodPoster
import com.github.avbox.osc.ui.components.motionEffectsSpec
import com.github.avbox.osc.ui.components.motionSpatialSpec
import com.github.avbox.osc.util.EpisodeText
import com.github.avbox.osc.util.TimeAgoUnit
import com.github.avbox.osc.util.timeAgoValueOf
import com.github.avbox.shared.ui.resources.*
import kotlin.math.roundToInt
import org.jetbrains.compose.resources.stringResource
import com.github.avbox.osc.ui.md3.Card
import com.github.avbox.osc.ui.md3.CookieBadge
import com.github.avbox.osc.ui.md3.CardDefaults
import com.github.avbox.osc.ui.md3.WavyProgressIndicator
import com.github.avbox.osc.ui.md3.Text
import com.github.avbox.osc.ui.md3.Md3Theme
import com.github.avbox.osc.ui.md3.Md3Icons
import com.github.avbox.osc.ui.md3.rememberSymbolPainter

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HistoryRow(
    item: VodInfo,
    totalEpisodes: Int?,
    playedPercent: Int?,
    // 必须传 State 且在行内取值：分钟跳动靠本行作用域失效驱动，不依赖父级是否重组
    nowMs: State<Long>,
    editMode: Boolean,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
) {
    var progressEntered by rememberSaveable { mutableStateOf(false) }
    Card(
        // 白卡压灰画布色差仅 8 级：1dp outline 描边定边界（深色同理）；
        // 加强版卡圆角 28 与封面 16 在 12dp 内距下同心（28-12=16）。
        modifier = modifier
            .fillMaxWidth()
            .border(
                width = if (editMode && selected) 2.dp else 1.dp,
                color = if (editMode && selected) {
                    Md3Theme.colorScheme.primary
                } else {
                    Md3Theme.colorScheme.outline
                },
                shape = RoundedCornerShape(28.dp),
            ),
        cornerRadius = 28.dp,
        colors = CardDefaults.defaultColors(
            color = Md3Theme.colorScheme.surfaceContainer,
            contentColor = Md3Theme.colorScheme.onSurfaceContainer,
        ),
        showIndication = true,
        onClick = onClick,
        onLongPress = onLongClick,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .height(IntrinsicSize.Min),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .width(72.dp)
                    .aspectRatio(3f / 4f),
            ) {
                VodPoster(
                    name = item.name,
                    pic = item.pic,
                    year = item.year,
                    sourceKey = item.sourceKey,
                    tmdbCacheOnly = true,
                    altName = item.en,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(HistoryPosterCorner)),
                )
                if (editMode) {
                    SelectCheckbox(
                        selected = selected,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(8.dp),
                    )
                }
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                val numberedEpisode = item.playNote.isNullOrEmpty() || EpisodeText.isNumberedEpisode(item.playNote)
                val episodeLabel = when {
                    item.playNote.isNullOrEmpty() -> item.note ?: ""
                    numberedEpisode -> stringResource(Res.string.history_episode_num, item.playIndex + 1)
                    else -> item.playNote
                }
                val watchedLabel = playedPercent?.let { stringResource(Res.string.history_see_percent, it) }
                Text(
                    text = item.name ?: "",
                    style = Md3Theme.textStyles.titleMediumEmphasized,
                    color = Md3Theme.colorScheme.onSurfaceContainer,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = listOf(episodeLabel, watchedLabel.orEmpty())
                        .filter { it.isNotEmpty() }
                        .joinToString(HistoryMetaSeparator),
                    style = Md3Theme.textStyles.bodyMedium,
                    color = Md3Theme.colorScheme.onSurfaceContainerVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                val eps = if (numberedEpisode) {
                    totalEpisodes ?: parseEpisodeTotal(item.note) ?: parseEpisodeTotal(item.state)
                } else {
                    null
                }
                val episodeFraction = eps?.let { total ->
                    (item.playIndex + 1).coerceIn(1, total).toFloat() / total
                }
                val barProgress = playedPercent?.let { it / 100f } ?: episodeFraction ?: 0f
                val barColor = Md3Theme.colorScheme.primary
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
                    // 加强版波浪进度：primary 波浪 + 灰直轨。
                    WavyProgressIndicator(
                        progress = progressAnim.value,
                        modifier = Modifier.weight(1f),
                    )
                    if (eps != null) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(
                                Res.string.history_episode_progress,
                                (item.playIndex + 1).coerceIn(1, eps),
                                eps,
                            ),
                            style = Md3Theme.textStyles.labelSmall,
                            color = barColor,
                        )
                    } else if (playedPercent != null) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(Res.string.history_watched_percent, (barProgress * 100).roundToInt()),
                            style = Md3Theme.textStyles.labelSmall,
                            color = barColor,
                        )
                    }
                }
                val timeText = historyTimeAgo(item.updateTime, nowMs.value)
                val siteText = if (item.sourceUnavailable && item.sourceName.isNotEmpty()) {
                    item.sourceName + HistoryMetaSeparator + stringResource(Res.string.source_unavailable)
                } else {
                    item.sourceName
                }
                val metaText = listOf(timeText, siteText)
                    .filter { it.isNotEmpty() }
                    .joinToString(HistoryMetaSeparator)
                if (metaText.isNotEmpty()) {
                    Text(
                        text = metaText,
                        style = Md3Theme.textStyles.labelSmall,
                        color = if (item.sourceUnavailable) {
                            Md3Theme.colorScheme.error
                        } else {
                            Md3Theme.colorScheme.onSurfaceContainerVariant
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            // cookie 播放徽章：48 触控面 + 40 视觉（全规范批 5 G11）。
            Box(
                modifier = Modifier.size(48.dp),
                contentAlignment = Alignment.Center,
            ) {
            CookieBadge(
                size = HistoryPlayBadgeSize,
                containerColor = Md3Theme.colorScheme.secondaryContainer,
                onClick = onClick,
            ) {
                Image(
                    painter = rememberSymbolPainter(Md3Icons.Symbol.Play),
                    contentDescription = null,
                    colorFilter = ColorFilter.tint(
                        Md3Theme.colorScheme.onSecondaryContainer,
                    ),
                    modifier = Modifier.size(HistoryPlayIconSize),
                )
            }
            }
        }
    }
}


// 卡内海报圆角 16dp，与卡 28dp 在 12dp 内距下同心；封面 72x96（3:4，源图 2:3 上下共裁约 11%）。
private val HistoryPosterCorner = 16.dp

private val HistoryPlayBadgeSize = 40.dp

private val HistoryPlayIconSize = 24.dp

private const val HistoryMetaSeparator = " · "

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

// i18n: keep —— 匹配源数据(片名/备注)里的"第N集/期",不能翻
private val EpisodeTotalRegex = Regex("(\\d+)\\s*[集期]")

fun parseEpisodeTotal(note: String?): Int? {
    val total = note?.let { EpisodeTotalRegex.find(it)?.groupValues?.get(1)?.toIntOrNull() } ?: return null
    return total.takeIf { it in 2..1000 }
}
