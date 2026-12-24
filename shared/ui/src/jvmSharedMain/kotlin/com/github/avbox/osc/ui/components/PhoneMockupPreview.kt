package com.github.avbox.osc.ui.components

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp

// PhoneMockupPreview 本体零调用已删（组件统一批 2）；
// 以下尺寸 helper 有单测覆盖（PhoneMockupPreviewTest），保留。

private val MockupScaleBase = 480.dp

private const val MockupMaxScale = 2.2f

private const val MockupMinScale = 1f

private const val MockupHeightBudgetRatio = 0.5f

const val MockupWideMinWidthDp = 600

private val MockupFramePortrait = DpSize(168.dp, 308.dp)

private val MockupFrameLandscape = DpSize(308.dp, 190.dp)

fun phoneMockupLandscape(screenWidthDp: Int, screenHeightDp: Int): Boolean =
    screenWidthDp >= MockupWideMinWidthDp && screenWidthDp > screenHeightDp

fun phoneMockupFrame(landscape: Boolean): DpSize =
    if (landscape) MockupFrameLandscape else MockupFramePortrait

fun phoneMockupScale(containerWidth: Dp, screenHeightDp: Int, frame: DpSize): Float {
    val byWidth = containerWidth / MockupScaleBase
    val byHeight = (screenHeightDp * MockupHeightBudgetRatio).dp / frame.height
    return minOf(byWidth, byHeight).coerceIn(MockupMinScale, MockupMaxScale)
}
