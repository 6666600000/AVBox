package com.github.avbox.osc.ui.components

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// Hero 矮横幅（2026-12-26 用户实机后定）：设计稿
// home-continue-category-compare-v1 .hero height:154
// （cookie 播放钮版，现行合同）；纯规范稿屏 05 为 196
// 但含已被第 5 条裁掉的继续播放+详情双钮，取 154。
// 此前 0.49 屏高（钳制 240–480）是旧分支 hero B 案
// 遗留，436dp 把分类连接组挤出首屏，整段删除。
// 固定高度不随屏高变：横屏/宽窗同为矮横幅，不多占屏。
private val HeroSpotlightHeight = 154.dp

val HeroSpotlightFadeStops = arrayOf(
    0.45f to 0f,
    0.55f to 0.22f,
    0.65f to 0.47f,
    0.75f to 0.70f,
    0.85f to 0.90f,
    0.93f to 0.975f,
    1f to 1f,
)

fun heroSpotlightHeight(screenHeightDp: Int): Dp = HeroSpotlightHeight
