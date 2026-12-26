package com.github.avbox.osc.ui.page

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.carousel.HorizontalMultiBrowseCarousel
import androidx.compose.material3.carousel.rememberCarouselState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.github.avbox.osc.bean.Movie
import com.github.avbox.osc.ui.components.VodCard
import com.github.avbox.osc.ui.components.VodCardStyle
import com.github.avbox.osc.ui.md3.Md3Spacing

/**
 * 展开窗口首页多浏览轮播（纯规范版批 6 屏 27）：官方
 * [HorizontalMultiBrowseCarousel] 大卡 + 小卡收尾形态，
 * 仅宽窗（>=600dp）分区行使用；紧凑窗保持批 2 横滑行
 * 不变。卡本体仍全站单真源 [VodCard]，maskClip 走
 * 形状阶梯 large，与卡圆角同档。实验 API 隔离本文件。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomePartitionCarousel(
    videos: List<Movie.Video>,
    preferredItemWidth: Dp,
    onCardClick: (Movie.Video) -> Unit,
    onCardLongClick: (Movie.Video) -> Unit,
    modifier: Modifier = Modifier,
) {
    val state = rememberCarouselState { videos.size }
    HorizontalMultiBrowseCarousel(
        state = state,
        preferredItemWidth = preferredItemWidth,
        itemSpacing = Md3Spacing.cardGap,
        contentPadding = PaddingValues(horizontal = Md3Spacing.pageMargin),
        modifier = modifier.fillMaxWidth(),
    ) { index ->
        val video = videos[index]
        VodCard(
            video = video,
            onClick = { onCardClick(video) },
            onLongClick = { onCardLongClick(video) },
            modifier = Modifier
                .fillMaxWidth()
                .maskClip(MaterialTheme.shapes.large),
            style = VodCardStyle.Stacked,
        )
    }
}
