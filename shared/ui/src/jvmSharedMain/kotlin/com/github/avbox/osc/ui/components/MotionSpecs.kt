package com.github.avbox.osc.ui.components

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.grid.LazyGridState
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
 * 对称 Crossfade（同层状态互换：骨架↔内容、空闲↔结果、
 * 加载三态）：入场 defaultEffects、退场 fastEffects 先行，
 * 尺寸变化走 defaultSpatial（不裁切，宿主列表内高度平滑
 * 过渡）；无位移/缩放，不与滚动手势抢帧。
 */
fun AnimatedContentTransitionScope<*>.crossfadeTransition(): ContentTransform =
    (fadeIn(animationSpec = Md3Motion.defaultEffects()) togetherWith
        fadeOut(animationSpec = Md3Motion.fastEffects()))
        .using(
            SizeTransform(clip = false) { _, _ ->
                Md3Motion.defaultSpatial()
            },
        )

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

/**
 * 列表滚到项钉 token：官方 `animateScrollToItem` 无
 * animationSpec 参数（foundation 1.5 签名只有
 * index/scrollOffset，内部固定弹簧）。目标项已在
 * 可视区时以其 offset 距离走 `animateScrollBy` +
 * defaultSpatial；目标在可视区外距离不可知，回退
 * 官方 animateScrollToItem（不自创估距滚动）。
 */
suspend fun LazyListState.animateScrollToItemWithMotion(index: Int) {
    val info = layoutInfo
    val target = info.visibleItemsInfo.firstOrNull { it.index == index }
    if (target != null) {
        val distance = (target.offset - info.viewportStartOffset).toFloat()
        if (distance != 0f) {
            animateScrollBy(
                value = distance,
                animationSpec = Md3Motion.defaultSpatial(),
            )
        }
    } else {
        animateScrollToItem(index)
    }
}

/** 网格版同口径：可视区内 animateScrollBy 钉 token，区外回退官方。 */
suspend fun LazyGridState.animateScrollToItemWithMotion(index: Int) {
    val info = layoutInfo
    val target = info.visibleItemsInfo.firstOrNull { it.index == index }
    if (target != null) {
        val distance = (target.offset.y - info.viewportStartOffset).toFloat()
        if (distance != 0f) {
            animateScrollBy(
                value = distance,
                animationSpec = Md3Motion.defaultSpatial(),
            )
        }
    } else {
        animateScrollToItem(index)
    }
}
