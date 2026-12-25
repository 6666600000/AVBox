package com.github.avbox.osc.ui.page

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.github.avbox.osc.ui.components.VodPoster
import com.github.avbox.osc.ui.components.motionEffectsSpec
import com.github.avbox.osc.ui.components.motionSpatialSpec
import com.github.avbox.osc.ui.md3.Card
import com.github.avbox.osc.ui.md3.CardDefaults
import com.github.avbox.osc.ui.md3.Icon
import com.github.avbox.osc.ui.md3.Md3Icons
import com.github.avbox.osc.ui.md3.Md3Theme
import com.github.avbox.osc.ui.md3.Text
import com.github.avbox.osc.ui.md3.WavyProgressIndicator
import com.github.avbox.osc.ui.md3.rememberSymbolPainter

/**
 * 记录小卡 C 满卡叠字（记录/收藏/追更/推荐填充共用）：
 * 封面满卡（宽:高 5:6，半屏宽约 173dp 时高约 208dp），
 * 灰 caption 区删除，标题/meta/波浪进度叠底渐变白字，
 * 与续播 hero 同语言；竖图源同首页 VodCard（TMDB 竖版
 * 海报优先），不再把竖图横裁 16:10。
 * 位置定清：状态 pill 左上、编辑勾选右上（深圆底托）、
 * 追更状态/菜单 trailing 右上（编辑态时下移避勾选）、
 * 选中 2dp primary 描边。
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun RecordsBigCard(
    name: String?,
    pic: String?,
    sourceKey: String?,
    meta: String,
    progress: Float?,
    progressText: String?,
    badge: String?,
    badgeError: Boolean = false,
    editMode: Boolean,
    selected: Boolean,
    modifier: Modifier = Modifier,
    year: Int = 0,
    altName: String? = null,
    trailing: (@Composable () -> Unit)? = null,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .border(
                width = if (editMode && selected) 2.dp else 1.dp,
                color = if (editMode && selected) {
                    Md3Theme.colorScheme.primary
                } else {
                    Md3Theme.colorScheme.outline
                },
                shape = RoundedCornerShape(20.dp),
            ),
        cornerRadius = 20.dp,
        colors = CardDefaults.defaultColors(
            color = Md3Theme.colorScheme.surfaceContainer,
            contentColor = Md3Theme.colorScheme.onSurfaceContainer,
        ),
        showIndication = true,
        onClick = onClick,
        onLongPress = onLongClick,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(5f / 6f),
        ) {
            VodPoster(
                name = name,
                pic = pic,
                year = year,
                sourceKey = sourceKey,
                tmdbCacheOnly = true,
                altName = altName,
                modifier = Modifier.fillMaxSize(),
            )
            // 顶/底双渐变：左上 pill、右上勾选与底叠字
            // 在亮海报上都可读。
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0f to Color.Black.copy(alpha = 0.38f),
                            0.28f to Color.Transparent,
                            0.52f to Color.Transparent,
                            1f to Color.Black.copy(alpha = 0.86f),
                        ),
                    ),
            )
            if (badge != null) {
                Text(
                    text = badge,
                    style = Md3Theme.textStyles.labelSmall,
                    color = Color.White,
                    maxLines = 1,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            if (badgeError) {
                                Md3Theme.colorScheme.error
                            } else {
                                Color.Black.copy(alpha = 0.72f)
                            },
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }
            if (editMode) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.45f)),
                ) {
                    SelectCheckbox(selected = selected)
                }
            }
            if (trailing != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(
                            end = 4.dp,
                            top = if (editMode) 52.dp else 4.dp,
                        ),
                ) {
                    trailing()
                }
            }
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = name.orEmpty(),
                    style = Md3Theme.textStyles.titleSmallEmphasized,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (meta.isNotEmpty()) {
                    Text(
                        text = meta,
                        style = Md3Theme.textStyles.bodySmall,
                        color = Color.White.copy(alpha = 0.85f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (progress != null) {
                    RecordsWavyProgress(
                        progress = progress,
                        progressText = progressText,
                        onDark = true,
                    )
                }
            }
        }
    }
}

@Composable
fun RecordsWavyProgress(progress: Float, progressText: String?, onDark: Boolean = false) {
    var entered by rememberSaveable { mutableStateOf(false) }
    val anim = remember { Animatable(if (entered) progress else 0f) }
    val enterSpec = motionSpatialSpec<Float>()
    val updateSpec = motionEffectsSpec<Float>()
    LaunchedEffect(progress) {
        val spec = if (entered) updateSpec else enterSpec
        entered = true
        anim.animateTo(progress, spec)
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        WavyProgressIndicator(
            progress = anim.value,
            modifier = Modifier.weight(1f),
            trackColor = if (onDark) {
                Color.White.copy(alpha = 0.35f)
            } else {
                Md3Theme.colorScheme.surfaceContainerHighest
            },
        )
        if (!progressText.isNullOrEmpty()) {
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = progressText,
                style = Md3Theme.textStyles.labelSmall,
                color = if (onDark) Color.White else Md3Theme.colorScheme.primary,
                maxLines = 1,
            )
        }
    }
}

/**
 * 记录段 hero 继续观看大卡：全宽海报面 + 底部 scrim，
 * 左标题/集数/波浪，右实心「续播」钮（primary 只用于主操作）。
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun RecordsHeroCard(
    title: String,
    meta: String,
    pic: String?,
    sourceKey: String?,
    year: Int,
    altName: String?,
    progress: Float,
    resumeText: String,
    editMode: Boolean,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
) {
    Card(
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
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(196.dp),
        ) {
            VodPoster(
                name = title,
                pic = pic,
                year = year,
                sourceKey = sourceKey,
                tmdbCacheOnly = true,
                altName = altName,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.3f to Color.Transparent,
                            1f to Color.Black.copy(alpha = 0.82f),
                        ),
                    ),
            )
            if (editMode) {
                SelectCheckbox(
                    selected = selected,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp),
                )
            }
            Row(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.Bottom,
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = title,
                        style = Md3Theme.textStyles.section,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (meta.isNotEmpty()) {
                        Text(
                            text = meta,
                            style = Md3Theme.textStyles.bodyMedium,
                            color = Color.White.copy(alpha = 0.85f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    // 进度全宽至续播圆钮前（旧固定 160dp
                    // 白轨道压海报亮部对比弱，scrim 同步加深）。
                    RecordsWavyProgress(progress = progress, progressText = null)
                }
                Spacer(modifier = Modifier.width(12.dp))
                // 续播 48 圆钮（整卡同入口，宽钮压标题区
                // 退役；文案走无障碍名）。
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Md3Theme.colorScheme.primary)
                        .clickable(onClick = onClick),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = rememberSymbolPainter(Md3Icons.Symbol.Play),
                        contentDescription = resumeText,
                        tint = Md3Theme.colorScheme.onPrimary,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }
        }
    }
}
