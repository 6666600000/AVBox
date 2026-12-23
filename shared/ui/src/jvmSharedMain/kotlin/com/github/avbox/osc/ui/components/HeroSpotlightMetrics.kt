package com.github.avbox.osc.ui.components

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// hero 高度回原版 0.58 屏高（2026-12-23 用户拍板：只回高度，
// B 案种子色晕延入内容区淡至 surface 保留，消除 hero 底边硬分界）。
private const val HERO_SPOTLIGHT_HEIGHT_RATIO = 0.58f

val HeroSpotlightFadeStops = arrayOf(
    0.45f to 0f,
    0.55f to 0.22f,
    0.65f to 0.47f,
    0.75f to 0.70f,
    0.85f to 0.90f,
    0.93f to 0.975f,
    1f to 1f,
)

// 钳制回原版 360–560dp：短屏（横屏高约 400dp）hero 取下限
// 360dp 占屏高约九成，长屏上限不让 hero 占比失控。
private val HeroSpotlightMinHeight = 360.dp

private val HeroSpotlightMaxHeight = 560.dp

fun heroSpotlightHeight(screenHeightDp: Int): Dp =
    (screenHeightDp * HERO_SPOTLIGHT_HEIGHT_RATIO).dp
        .coerceIn(HeroSpotlightMinHeight, HeroSpotlightMaxHeight)
