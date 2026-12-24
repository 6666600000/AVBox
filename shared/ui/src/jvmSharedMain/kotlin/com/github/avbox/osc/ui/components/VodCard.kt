package com.github.avbox.osc.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.github.avbox.osc.bean.Movie
import com.github.avbox.osc.ui.md3.Text
import com.github.avbox.osc.ui.md3.Md3Theme

enum class VodCardStyle { Overlay, Stacked }

@Composable
fun VodCard(
    video: Movie.Video,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: VodCardStyle = VodCardStyle.Overlay,
    // 海报卡圆角统一 16（A 案，用户 2026-12-24 选定），
    // 全站同组件单真源，调用点不再显式传角。
    cornerRadius: Dp = 16.dp,
) {
    if (style == VodCardStyle.Stacked) {
        Column(modifier = modifier) {
            PressableCard(
                onClick = onClick,
                onLongClick = onLongClick,
                cornerRadius = cornerRadius,
            ) {
                Box(
                    modifier = Modifier
                        .aspectRatio(2f / 3f)
                        .border(1.dp, Md3Theme.colorScheme.dividerLine, RoundedCornerShape(cornerRadius)),
                ) {
                    VodPoster(video.name, video.pic, year = video.year, sourceKey = video.sourceKey, tmdbCacheOnly = true, altName = video.en)
                    VodStatusPill(video.note, Modifier.align(Alignment.BottomStart).padding(8.dp))
                }
            }
            Text(
                text = video.name ?: "",
                // titleSmall 14 Medium、居中卡宽（A 效果图）。
                style = Md3Theme.textStyles.titleSmallEmphasized,
                color = Md3Theme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
            )
        }
        return
    }

    PressableCard(
        onClick = onClick,
        onLongClick = onLongClick,
        modifier = modifier,
        cornerRadius = cornerRadius,
    ) {
        Box(
            modifier = Modifier
                .aspectRatio(2f / 3f)
                .border(1.dp, Md3Theme.colorScheme.dividerLine, RoundedCornerShape(cornerRadius)),
        ) {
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
            VodStatusPill(video.note, Modifier.align(Alignment.TopStart).padding(8.dp))
            Column(modifier = Modifier.align(Alignment.BottomStart).padding(12.dp)) {
                Text(
                    text = video.name ?: "",
                    style = Md3Theme.textStyles.titleSmallEmphasized,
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
                        style = Md3Theme.textStyles.bodySmall,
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

/** 更新状态提取：与 hero 同口径（≤12 字含集/期/完结），评分 note 不显。 */
fun vodUpdateStatus(note: String?): String? {
    val text = note?.trim().orEmpty()
    if (text.isEmpty() || isRatingNote(text)) return null
    return text.takeIf {
        it.length <= 12 && (it.contains("集") || it.contains("期") || it.contains("完结")) // i18n: keep(源备注更新状态提取)
    }
}

@Composable
private fun VodStatusPill(note: String?, modifier: Modifier = Modifier) {
    val status = vodUpdateStatus(note) ?: return
    // ⑨ 精致化：高 22、内距 8/0、黑 48%（与 hero pill
    // 26 同语言收口），距边 8 由调用方承接。
    Box(
        modifier = modifier
            .height(22.dp)
            .background(Color.Black.copy(alpha = 0.48f), CircleShape)
            .padding(horizontal = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = status,
            style = Md3Theme.textStyles.labelSmall,
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
