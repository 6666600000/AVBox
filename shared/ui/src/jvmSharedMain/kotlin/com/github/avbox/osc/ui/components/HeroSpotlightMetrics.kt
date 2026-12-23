package com.github.avbox.osc.ui.components

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// B 案（2026-12-23 用户选定）：hero 由 0.58 缩至 0.48 屏高，
// 种子色晕延入内容区淡至 surface，消除 hero 底边硬分界。
private const val HERO_SPOTLIGHT_HEIGHT_RATIO = 0.48f

val HeroSpotlightFadeStops = arrayOf(
    0.45f to 0f,
    0.55f to 0.22f,
    0.65f to 0.47f,
    0.75f to 0.70f,
    0.85f to 0.90f,
    0.93f to 0.975f,
    1f to 1f,
)

// 钳制随比例同步缩放（旧 360–560 × 0.48/0.58 ≈ 300–460）：
// 短屏（横屏高约 400dp）下限不把 hero 撑回近全屏，
// 长屏上限不让 hero 占比失控。
private val HeroSpotlightMinHeight = 300.dp

private val HeroSpotlightMaxHeight = 460.dp

fun heroSpotlightHeight(screenHeightDp: Int): Dp =
    (screenHeightDp * HERO_SPOTLIGHT_HEIGHT_RATIO).dp
        .coerceIn(HeroSpotlightMinHeight, HeroSpotlightMaxHeight)
