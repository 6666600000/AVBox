package com.github.avbox.osc.ui.components

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import com.github.avbox.osc.ui.md3host.Md3Motion

/**
 * 全站动效规格：委托 Md3Motion 单真源（官方
 * MotionScheme.expressive 六档），空间属性走 spatial，
 * alpha/颜色走 effects。
 */
@Composable
fun <T> motionFastSpatialSpec(): FiniteAnimationSpec<T> = Md3Motion.fastSpatial()

@Composable
fun <T> motionSpatialSpec(): FiniteAnimationSpec<T> = Md3Motion.defaultSpatial()

@Composable
fun <T> motionSlowSpatialSpec(): FiniteAnimationSpec<T> = Md3Motion.slowSpatial()

@Composable
fun <T> motionEffectsSpec(): FiniteAnimationSpec<T> = Md3Motion.defaultEffects()

@Composable
fun <T> motionFastEffectsSpec(): FiniteAnimationSpec<T> = Md3Motion.fastEffects()

/**
 * Fade-through（M3 顶层目的地切换）：入场淡入+由 0.92
 * 放大（effects/spatial 分工），出场只淡出不缩放；
 * 出场 fastEffects 先行、入场 defaultEffects，
 * 避免两页半透明同速交叉（clean fades）。
 */
fun fadeThroughTransition(): ContentTransform =
    (fadeIn(animationSpec = Md3Motion.defaultEffects()) +
        scaleIn(initialScale = 0.92f, animationSpec = Md3Motion.defaultSpatial()))
        .togetherWith(fadeOut(animationSpec = Md3Motion.fastEffects()))

/**
 * Shared-axis X（同级/层级横向切换）：两侧同为 30dp
 * 定值滑移（[slidePx] 由调用方按密度换算 30.dp），
 * 不用全宽分数；出场 fastEffects 先淡出，
 * 入场 defaultEffects 淡入。forward=false 反向。
 */
fun sharedAxisXTransition(forward: Boolean, slidePx: Int): ContentTransform {
    val direction = if (forward) 1 else -1
    return (slideInHorizontally(
        initialOffsetX = { direction * slidePx },
        animationSpec = Md3Motion.defaultSpatial(),
    ) + fadeIn(animationSpec = Md3Motion.defaultEffects()))
        .togetherWith(
            slideOutHorizontally(
                targetOffsetX = { -direction * slidePx },
                animationSpec = Md3Motion.defaultSpatial(),
            ) + fadeOut(animationSpec = Md3Motion.fastEffects()),
        )
}
