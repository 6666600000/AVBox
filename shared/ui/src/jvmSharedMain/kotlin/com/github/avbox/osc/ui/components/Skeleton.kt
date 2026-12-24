package com.github.avbox.osc.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.github.avbox.osc.ui.md3.Md3Theme

/**
 * 加载骨架（全规范批 5）：海报网格 / 列表行两档，surfaceContainerHigh
 * 块 + 呼吸 alpha（effects 时长档），边距 16、间距 12、4 网格。
 * 语义只报「加载中」一处，骨架块本身不进无障碍树。
 */
@Composable
private fun skeletonAlpha(): Float {
    val transition = rememberInfiniteTransition(label = "skeletonPulse")
    val alpha by transition.animateFloat(
        initialValue = 0.45f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "skeletonAlpha",
    )
    return alpha
}

@Composable
private fun SkeletonBlock(modifier: Modifier, cornerRadius: androidx.compose.ui.unit.Dp = 12.dp) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(cornerRadius))
            .background(Md3Theme.colorScheme.surfaceContainerHigh),
    )
}

/** 海报网格骨架：3 列 × 2 行（海报 2:3 + 标题条），与分区/收藏网格同几何。 */
@Composable
fun PosterGridSkeleton(
    modifier: Modifier = Modifier,
    rows: Int = 2,
    columns: Int = 3,
    horizontalPadding: androidx.compose.ui.unit.Dp = 16.dp,
) {
    Column(
        modifier = modifier
            .alpha(skeletonAlpha())
            .semantics { contentDescription = "Loading" }
            .padding(horizontal = horizontalPadding, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        repeat(rows) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                repeat(columns) {
                    Column(modifier = Modifier.weight(1f)) {
                        SkeletonBlock(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(2f / 3f),
                            cornerRadius = 28.dp,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        SkeletonBlock(
                            modifier = Modifier
                                .fillMaxWidth(0.8f)
                                .height(14.dp),
                            cornerRadius = 4.dp,
                        )
                    }
                }
            }
        }
    }
}

/** 横滑分区骨架：一行海报卡占位，高度与真实分区行一致防跳位。 */
@Composable
fun PosterRowSkeleton(
    modifier: Modifier = Modifier,
    cardWidth: androidx.compose.ui.unit.Dp = 110.dp,
    horizontalPadding: androidx.compose.ui.unit.Dp = 16.dp,
) {
    Row(
        modifier = modifier
            .alpha(skeletonAlpha())
            .semantics { contentDescription = "Loading" }
            .padding(horizontal = horizontalPadding),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        repeat(4) {
            Column(modifier = Modifier.width(cardWidth)) {
                SkeletonBlock(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(2f / 3f),
                    cornerRadius = 28.dp,
                )
                Spacer(modifier = Modifier.height(8.dp))
                SkeletonBlock(
                    modifier = Modifier
                        .fillMaxWidth(0.8f)
                        .height(14.dp),
                    cornerRadius = 4.dp,
                )
            }
        }
    }
}

/** 列表行骨架：封面 + 双行文字条（记录/追更/搜索结果行同几何）。 */
@Composable
fun RowListSkeleton(
    modifier: Modifier = Modifier,
    rows: Int = 4,
    horizontalPadding: androidx.compose.ui.unit.Dp = 16.dp,
) {
    Column(
        modifier = modifier
            .alpha(skeletonAlpha())
            .semantics { contentDescription = "Loading" }
            .padding(horizontal = horizontalPadding, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        repeat(rows) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
                    .background(Md3Theme.colorScheme.surfaceContainer)
                    .padding(16.dp),
            ) {
                SkeletonBlock(modifier = Modifier.size(width = 56.dp, height = 72.dp), cornerRadius = 12.dp)
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    SkeletonBlock(
                        modifier = Modifier
                            .fillMaxWidth(0.6f)
                            .height(16.dp),
                        cornerRadius = 4.dp,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    SkeletonBlock(
                        modifier = Modifier
                            .fillMaxWidth(0.85f)
                            .height(12.dp),
                        cornerRadius = 4.dp,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    SkeletonBlock(
                        modifier = Modifier
                            .fillMaxWidth(0.4f)
                            .height(12.dp),
                        cornerRadius = 4.dp,
                    )
                }
            }
        }
    }
}
