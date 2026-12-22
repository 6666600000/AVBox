package com.github.avbox.osc.ui

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

const val FlatHeroMinSmallestWidthDp = 600

// 沉浸式详情（样式一，照参考图）：全屏大海报占屏高约六成，
// 艺术字/元信息胶囊/播放行压在海报下段渐变上，下方选集/演职员
// 随滚动进入海报取色深色画布。
const val DetailHeroImageHeightRatio = 0.60f

val DetailHeroImageMinHeight = 400.dp

val DetailHeroImageMaxHeight = 600.dp

fun detailHeroImageHeight(screenHeightDp: Int): Dp =
    (screenHeightDp * DetailHeroImageHeightRatio).dp.coerceIn(
        DetailHeroImageMinHeight,
        DetailHeroImageMaxHeight,
    )

fun flatHeroLayout(smallestWidthDp: Int, widthDp: Int, heightDp: Int): Boolean =
    smallestWidthDp >= FlatHeroMinSmallestWidthDp && widthDp > heightDp
