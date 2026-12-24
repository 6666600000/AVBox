package com.github.avbox.osc.ui.components

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// hero B 案加长（2026-12-24 用户选定）：0.49 屏高，393×852dp
// 机型约 417dp。竖版海报（2:3）进卡可见量由约 54% 提到约 78%，
// 裁剪仍横向居中、纵向偏上 35%（BiasAlignment(0,-0.30)）。
private const val HERO_SPOTLIGHT_HEIGHT_RATIO = 0.49f

// 钳制 240–480dp：下限与加长前一致，横屏/小屏（屏高约 400dp）
// 仍取 240dp 不多占屏；上限防平板长屏 hero 过高挤掉分区露出。
private val HeroSpotlightMinHeight = 240.dp

private val HeroSpotlightMaxHeight = 480.dp

fun heroSpotlightHeight(screenHeightDp: Int): Dp =
    (screenHeightDp * HERO_SPOTLIGHT_HEIGHT_RATIO).dp
        .coerceIn(HeroSpotlightMinHeight, HeroSpotlightMaxHeight)
