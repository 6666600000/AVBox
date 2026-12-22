package com.github.avbox.osc.ui

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

const val FlatHeroMinSmallestWidthDp = 600

// A 白卡流：海报区加高（0.50→0.55 屏高），艺术字仍完整露出于信息卡上方。
const val DetailHeroImageHeightRatio = 0.55f

val DetailHeroImageMinHeight = 320.dp

val DetailHeroImageMaxHeight = 520.dp

fun detailHeroImageHeight(screenHeightDp: Int): Dp =
    (screenHeightDp * DetailHeroImageHeightRatio).dp.coerceIn(
        DetailHeroImageMinHeight,
        DetailHeroImageMaxHeight,
    )

fun flatHeroLayout(smallestWidthDp: Int, widthDp: Int, heightDp: Int): Boolean =
    smallestWidthDp >= FlatHeroMinSmallestWidthDp && widthDp > heightDp
