package com.github.avbox.osc.ui.page

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import com.github.avbox.osc.ui.md3.Button
import com.github.avbox.osc.ui.md3.ButtonDefaults
import com.github.avbox.osc.ui.md3.Card
import com.github.avbox.osc.ui.md3.CardDefaults
import com.github.avbox.osc.ui.md3.Icon
import com.github.avbox.osc.ui.md3.Md3Icons
import com.github.avbox.osc.ui.md3.Md3Theme
import com.github.avbox.osc.ui.md3.Text
import com.github.avbox.osc.ui.md3.WavyProgressIndicator
import com.github.avbox.osc.ui.md3.rememberSymbolPainter

/**
 * 记录页 B 深化两列大卡（记录/收藏/追更共用）：卡 28
 * surfaceContainer，海报面在上（16:10 裁切），标题/元信息/
 * 波浪续播进度在下；编辑态左上 Checkbox、选中 2dp primary
 * 描边；角标黑底白字（今天更新/已完结/源不可用同形态）。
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
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 10f),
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
                if (editMode) {
                    SelectCheckbox(
                        selected = selected,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(8.dp),
                    )
                }
                if (badge != null) {
                    Text(
                        text = badge,
                        style = Md3Theme.textStyles.labelSmall,
                        color = Color.White,
                        maxLines = 1,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(start = 8.dp, top = if (editMode) 56.dp else 8.dp)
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
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = name.orEmpty(),
                        style = Md3Theme.textStyles.titleMediumEmphasized,
                        color = Md3Theme.colorScheme.onSurfaceContainer,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    if (trailing != null) {
                        Spacer(modifier = Modifier.width(4.dp))
                        trailing()
                    }
                }
                if (meta.isNotEmpty()) {
                    Text(
                        text = meta,
                        style = Md3Theme.textStyles.bodyMedium,
                        color = Md3Theme.colorScheme.onSurfaceContainerVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (progress != null) {
                    RecordsWavyProgress(progress = progress, progressText = progressText)
                }
            }
        }
    }
}

@Composable
fun RecordsWavyProgress(progress: Float, progressText: String?) {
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
        )
        if (!progressText.isNullOrEmpty()) {
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = progressText,
                style = Md3Theme.textStyles.labelSmall,
                color = Md3Theme.colorScheme.primary,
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
                            0.35f to Color.Transparent,
                            1f to Color.Black.copy(alpha = 0.72f),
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
                    Box(modifier = Modifier.width(160.dp)) {
                        RecordsWavyProgress(progress = progress, progressText = null)
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Button(
                    onClick = onClick,
                    colors = ButtonDefaults.buttonColorsPrimary(),
                    minHeight = 48.dp,
                ) {
                    Icon(
                        painter = rememberSymbolPainter(Md3Icons.Symbol.Play),
                        contentDescription = null,
                        tint = Md3Theme.colorScheme.onPrimary,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = resumeText,
                        style = Md3Theme.textStyles.button,
                        color = Md3Theme.colorScheme.onPrimary,
                    )
                }
            }
        }
    }
}
