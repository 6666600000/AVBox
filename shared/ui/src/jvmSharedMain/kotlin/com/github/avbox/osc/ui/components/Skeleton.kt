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
import androidx.compose.runtime.State
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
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
private fun rememberSkeletonAlpha(): State<Float> {
    val transition = rememberInfiniteTransition(label = "skeletonPulse")
    return transition.animateFloat(
        initialValue = 0.45f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(
            // 呼吸周期 = M3 duration extraLong3 token 900ms。
            animation = tween(durationMillis = 900),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "skeletonAlpha",
    )
}

// 呼吸 alpha 在图层期读取：逐帧只重绘不重组骨架子树。
private fun Modifier.skeletonPulse(alpha: State<Float>): Modifier =
    graphicsLayer { this.alpha = alpha.value }

@Composable
private fun SkeletonBlock(
    modifier: Modifier,
    cornerRadius: androidx.compose.ui.unit.Dp = 12.dp,
    color: androidx.compose.ui.graphics.Color =
        Md3Theme.colorScheme.surfaceContainerHigh,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(cornerRadius))
            .background(color),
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
            .skeletonPulse(rememberSkeletonAlpha())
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
                            cornerRadius = 16.dp,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        // ⑪ 卡名条居中 60%（真卡名居中同构）。
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center,
                        ) {
                            SkeletonBlock(
                                modifier = Modifier
                                    .fillMaxWidth(0.6f)
                                    .height(14.dp),
                                cornerRadius = 4.dp,
                            )
                        }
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
    cardWidth: androidx.compose.ui.unit.Dp = 106.dp,
    horizontalPadding: androidx.compose.ui.unit.Dp = 16.dp,
) {
    Row(
        modifier = modifier
            .skeletonPulse(rememberSkeletonAlpha())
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
                    cornerRadius = 16.dp,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    SkeletonBlock(
                        modifier = Modifier
                            .fillMaxWidth(0.6f)
                            .height(14.dp),
                        cornerRadius = 4.dp,
                    )
                }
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
            .skeletonPulse(rememberSkeletonAlpha())
            .semantics { contentDescription = "Loading" }
            .padding(horizontal = horizontalPadding, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        repeat(rows) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    // 骨架同形（屏 02）：largeIncreased 20
                    // 圆角 + surfaceContainerLow 面。
                    .clip(RoundedCornerShape(20.dp))
                    .background(Md3Theme.colorScheme.surfaceContainerLow)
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

/**
 * Hero 骨架（⑪ 精致化）：单块圆角 28 同槽 + 左下 caption
 * 条（标题/简介/状态 pill），与真 hero 同构不跳位；呼吸
 * alpha 同其他骨架。横距/槽高由调用方承接。
 */
@Composable
fun HeroSkeleton(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .skeletonPulse(rememberSkeletonAlpha())
            .semantics { contentDescription = "Loading" }
            .clip(RoundedCornerShape(28.dp))
            .background(Md3Theme.colorScheme.surfaceContainerHigh),
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 16.dp, end = 84.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            SkeletonBlock(
                modifier = Modifier
                    .fillMaxWidth(0.45f)
                    .height(20.dp),
                cornerRadius = 6.dp,
                color = Md3Theme.colorScheme.surfaceContainerHighest,
            )
            SkeletonBlock(
                modifier = Modifier
                    .fillMaxWidth(0.7f)
                    .height(12.dp),
                cornerRadius = 4.dp,
                color = Md3Theme.colorScheme.surfaceContainerHighest,
            )
            SkeletonBlock(
                modifier = Modifier
                    .width(72.dp)
                    .height(26.dp),
                cornerRadius = 13.dp,
                color = Md3Theme.colorScheme.surfaceContainerHighest,
            )
        }
    }
}

/**
 * 首页整页骨架（⑪）：hero 单块同槽 + 分类 chip 条 +
 * 分区间距 24 + 横滑分区占位，与真页同构（原 3 列网格
 * 与真页跳位）。搜索栏恒真实渲染不在骨架内。
 */
@Composable
fun HomePageSkeleton(
    heroHeight: androidx.compose.ui.unit.Dp,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        HeroSkeleton(
            modifier = Modifier
                .fillMaxWidth()
                .height(heroHeight)
                .padding(start = 16.dp, end = 16.dp, top = 12.dp),
        )
        Spacer(modifier = Modifier.height(16.dp))
        Row(
            modifier = Modifier
                .skeletonPulse(rememberSkeletonAlpha())
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            repeat(4) {
                SkeletonBlock(
                    modifier = Modifier
                        .width(76.dp)
                        .height(32.dp),
                    cornerRadius = 16.dp,
                )
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
        PosterRowSkeleton(
            cardWidth = 106.dp,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
