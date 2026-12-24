package com.github.avbox.osc.ui.components

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import com.github.avbox.osc.ui.md3host.Md3Motion

/**
 * 全站动效规格（全规范批 3）：MD3 Expressive MotionScheme
 * 六档 token（fastSpatial 0.6/800、defaultSpatial 0.8/380、
 * slowSpatial 0.8/200、fastEffects 1.0/3800、
 * defaultEffects 1.0/1600、slowEffects 1.0/800，锁定
 * material3 javap 核值）。空间属性走 spatial，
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
 * Fade-through（MD3 顶层目的地切换）：出场淡出+微缩，
 * 入场淡入+由 0.92 放大，effects/spatial 分工。
 */
fun fadeThroughTransition(): ContentTransform =
    (fadeIn(animationSpec = Md3Motion.defaultEffects()) +
        scaleIn(initialScale = 0.92f, animationSpec = Md3Motion.defaultSpatial()))
        .togetherWith(
            fadeOut(animationSpec = Md3Motion.fastEffects()) +
                scaleOut(targetScale = 0.92f, animationSpec = Md3Motion.fastSpatial()),
        )

/**
 * Shared-axis X（MD3 层级前进/后退）：同向滑移 30dp 量级
 * （以全宽分数近似）+ 淡入淡出；[forward]=false 反向。
 */
fun sharedAxisXTransition(forward: Boolean): ContentTransform {
    val direction = if (forward) 1 else -1
    return (slideInHorizontally(
        initialOffsetX = { fullWidth -> direction * fullWidth / 8 },
        animationSpec = Md3Motion.defaultSpatial(),
    ) + fadeIn(animationSpec = Md3Motion.defaultEffects()))
        .togetherWith(
            slideOutHorizontally(
                targetOffsetX = { fullWidth -> -direction * fullWidth / 8 },
                animationSpec = Md3Motion.defaultSpatial(),
            ) + fadeOut(animationSpec = Md3Motion.fastEffects()),
        )
}
