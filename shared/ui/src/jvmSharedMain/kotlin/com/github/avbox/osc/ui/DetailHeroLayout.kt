package com.github.avbox.osc.ui

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

const val FlatHeroMinSmallestWidthDp = 600

// 详情海报头（纯规范版批 3，屏 17）：标准机 360x800
// 海报头 330dp，约 0.42 屏高，钳制 300..420dp；
// 标题/元信息压海报左下，海报以下跟随浅/深主题。
const val DetailHeroImageHeightRatio = 0.42f

val DetailHeroImageMinHeight = 300.dp

val DetailHeroImageMaxHeight = 420.dp

fun detailHeroImageHeight(screenHeightDp: Int): Dp =
    (screenHeightDp * DetailHeroImageHeightRatio).dp.coerceIn(
        DetailHeroImageMinHeight,
        DetailHeroImageMaxHeight,
    )

fun flatHeroLayout(smallestWidthDp: Int, widthDp: Int, heightDp: Int): Boolean =
    smallestWidthDp >= FlatHeroMinSmallestWidthDp && widthDp > heightDp
