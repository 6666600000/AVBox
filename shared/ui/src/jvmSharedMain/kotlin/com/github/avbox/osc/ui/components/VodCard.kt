package com.github.avbox.osc.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.github.avbox.osc.bean.Movie
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.basic.CardDefaults

enum class VodCardStyle { Overlay, Stacked }

@Composable
fun VodCard(
    video: Movie.Video,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: VodCardStyle = VodCardStyle.Overlay,
    showRatingBadges: Boolean = false,
) {
    if (style == VodCardStyle.Stacked) {
        Column(modifier = modifier) {
            PressableCard(
                onClick = onClick,
                onLongClick = onLongClick,
                cornerRadius = CardDefaults.CornerRadius,
            ) {
                Box(modifier = Modifier.aspectRatio(2f / 3f)) {
                    VodPoster(video.name, video.pic, year = video.year, sourceKey = video.sourceKey, tmdbCacheOnly = true, altName = video.en)
                    if (showRatingBadges) CardRatingBadges(video)
                }
            }
            Text(
                text = video.name ?: "",
                style = MiuixTheme.textStyles.body2,
                color = MiuixTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                // 卡标题左对齐卡左缘，与分区标题/首卡同一条线
                // （分区页/搜索/宽屏网格同用 Stacked，一并受益）。
                textAlign = TextAlign.Start,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp),
            )
        }
        return
    }

    PressableCard(
        onClick = onClick,
        onLongClick = onLongClick,
        modifier = modifier,
        cornerRadius = CardDefaults.CornerRadius,
    ) {
        Box(modifier = Modifier.aspectRatio(2f / 3f)) {
            VodPoster(video.name, video.pic, year = video.year, sourceKey = video.sourceKey, tmdbCacheOnly = true, altName = video.en)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.45f to Color.Transparent,
                            1f to Color.Black.copy(alpha = 0.8f),
                        )
                    ),
            )
            if (showRatingBadges) CardRatingBadges(video)
            Column(modifier = Modifier.align(Alignment.BottomStart).padding(10.dp)) {
                Text(
                    text = video.name ?: "",
                    style = MiuixTheme.textStyles.body2,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                val meta = buildString {
                    if (video.year > 0) append(video.year)
                    if (!video.area.isNullOrBlank()) {
                        if (isNotEmpty()) append(" / ")
                        append(video.area)
                    }
                }
                if (meta.isNotEmpty()) {
                    Text(
                        text = meta,
                        style = MiuixTheme.textStyles.body2,
                        color = Color.White.copy(alpha = 0.7f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

private val RATING_SCORE_REGEX = Regex("评分[:：]?\\s*(\\d+(?:\\.\\d+)?)") // i18n: keep(源备注评分提取)
private val RATING_SCORE_SUFFIX_REGEX = Regex("^(\\d+(?:\\.\\d+)?)\\s*分$") // i18n: keep(源备注评分提取)

fun ratingBadgeText(note: String?): String? {
    val scoreText = note?.trim().orEmpty()
    if (scoreText.isEmpty()) return null
    val scoreMatch = RATING_SCORE_REGEX.find(scoreText)
        ?: RATING_SCORE_SUFFIX_REGEX.find(scoreText)
    if (scoreMatch != null) {
        val num = scoreMatch.groupValues[1]
        return if (num.toFloatOrNull() == 0f) null else num
    }
    return scoreText.takeIf { it.toFloatOrNull() != 0f }
}

fun isRatingNote(note: String?): Boolean {
    val scoreText = note?.trim().orEmpty()
    if (scoreText.isEmpty()) return false
    if (scoreText.toFloatOrNull() != null) return true
    return ratingBadgeText(scoreText) != scoreText
}

/**
 * 首页卡片海报左上竖排铭牌：豆瓣取源站备注评分（零网络），
 * TMDB 先读缓存、未命中懒加载解析并落盘（与 hero 同路子）；无分不显示、不占位。
 */
@Composable
private fun CardRatingBadges(video: Movie.Video) {
    val doubanRating = ratingBadgeText(video.note)?.takeIf { it.toFloatOrNull() != null }
    val tmdbCache = LocalTmdbPosterCache.current
    var tmdbRating by remember(video.name, video.year, video.en) {
        mutableStateOf(tmdbCache?.tmdbCachedRating(video.name, video.year, video.en) ?: 0.0)
    }
    LaunchedEffect(video.name, video.year, video.en) {
        if (tmdbRating <= 0.0) {
            tmdbRating = tmdbCache?.tmdbResolveRating(video.name, video.year, video.en) ?: 0.0
        }
    }
    if (doubanRating == null && tmdbRating <= 0.0) return
    Box(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .background(
                    Brush.verticalGradient(
                        0f to Color.Black.copy(alpha = 0.35f),
                        1f to Color.Transparent,
                    )
                ),
        )
        Column(modifier = Modifier.padding(start = 8.dp, top = 8.dp)) {
            if (doubanRating != null) {
                RatingEmblemBadge(
                    kind = RatingBadgeKind.Douban,
                    value = doubanRating,
                    color = Color.White,
                    iconSize = 16.dp,
                    fontSize = 12.5.sp,
                )
            }
            if (tmdbRating > 0.0) {
                RatingEmblemBadge(
                    kind = RatingBadgeKind.Tmdb,
                    value = String.format(java.util.Locale.US, "%.1f", tmdbRating),
                    color = Color.White,
                    iconSize = 16.dp,
                    fontSize = 12.5.sp,
                    modifier = Modifier.padding(top = if (doubanRating != null) 4.dp else 0.dp),
                )
            }
        }
    }
}
