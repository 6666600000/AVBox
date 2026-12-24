package com.github.avbox.osc.ui.md3host

import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Stable
import androidx.compose.ui.graphics.Color

/**
 * 动效规格（全规范批 3/4）：全量换 MD3 Expressive
 * MotionScheme token（锁定 CMP 1.13 material3
 * ExpressiveMotionSchemeImpl javap 核值）——
 * fastSpatial 0.6/800、defaultSpatial 0.8/380、
 * slowSpatial 0.8/200、fastEffects 1.0/3800、
 * defaultEffects 1.0/1600、slowEffects 1.0/800。
 * 空间属性（位移/尺寸/形变）走 spatial，alpha/颜色走
 * effects（无过冲）；folme 换算与 LinearEasing tween 清零。
 * 函数名保留存量调用面，语义按用途映射到上述六档。
 */
object Md3Motion {

    @Stable
    fun <T> fastSpatial(): SpringSpec<T> = spring(dampingRatio = 0.6f, stiffness = 800f)

    @Stable
    fun <T> defaultSpatial(): SpringSpec<T> = spring(dampingRatio = 0.8f, stiffness = 380f)

    @Stable
    fun <T> slowSpatial(): SpringSpec<T> = spring(dampingRatio = 0.8f, stiffness = 200f)

    @Stable
    fun <T> fastEffects(): SpringSpec<T> = spring(dampingRatio = 1f, stiffness = 3800f)

    @Stable
    fun <T> defaultEffects(): SpringSpec<T> = spring(dampingRatio = 1f, stiffness = 1600f)

    @Stable
    fun <T> slowEffects(): SpringSpec<T> = spring(dampingRatio = 1f, stiffness = 800f)

    @Stable
    fun <T> navIndicator(): SpringSpec<T> = defaultSpatial()

    @Stable
    fun <T> navIndicatorTrail(): SpringSpec<T> = slowSpatial()

    @Stable
    fun <T> navDragFollow(): SpringSpec<T> = fastSpatial()

    @Stable
    fun <T> edgeSpring(leading: Boolean): SpringSpec<T> =
        if (leading) navIndicator() else navIndicatorTrail()

    @Stable
    fun navPressEnter(): SpringSpec<Color> = fastEffects()

    @Stable
    fun navPressExit(): SpringSpec<Color> = defaultEffects()

    @Stable
    fun popupPressExit(): SpringSpec<Color> = fastEffects()

    @Stable
    fun <T> navShowHide(): SpringSpec<T> = defaultSpatial()

    @Stable
    fun <T> default(): SpringSpec<T> = defaultSpatial()

    @Stable
    fun secondaryPopup(expanding: Boolean): SpringSpec<Float> =
        if (expanding) defaultSpatial() else fastSpatial()

    @Stable
    fun <T> barExpand(): SpringSpec<T> = defaultSpatial()

    @Stable
    fun <T> barCollapse(): SpringSpec<T> = fastSpatial()

    @Stable
    fun <T> barTrack(): SpringSpec<T> = slowSpatial()

    @Stable
    fun topBarButtonFloat(): FiniteAnimationSpec<Float> = slowEffects()

    @Stable
    fun <T> popupEnter(): SpringSpec<T> = fastSpatial()

    @Stable
    fun <T> popupExit(): SpringSpec<T> = fastSpatial()

    @Stable
    fun <T> dialogEnter(): SpringSpec<T> = defaultSpatial()

    @Stable
    fun <T> dialogExit(): SpringSpec<T> = fastSpatial()

    @Stable
    fun <T> pressDown(): SpringSpec<T> = fastEffects()

    @Stable
    fun <T> pressUp(): SpringSpec<T> = defaultEffects()

    @Stable
    fun <T> scaleIn(): SpringSpec<T> = fastSpatial()

    @Stable
    fun <T> scaleOut(): SpringSpec<T> = fastSpatial()

    @Stable
    fun navContent(): FiniteAnimationSpec<Color> = defaultEffects()

    @Stable
    fun navContentFloat(): FiniteAnimationSpec<Float> = defaultEffects()

    @Stable
    fun fadeIn(): FiniteAnimationSpec<Float> = fastEffects()

    @Stable
    fun fadeOut(): FiniteAnimationSpec<Float> = defaultEffects()

    @Stable
    fun popupMorph(): SpringSpec<Float> = defaultSpatial()

    @Stable
    fun popupMorphFade(entering: Boolean): FiniteAnimationSpec<Float> =
        if (entering) defaultEffects() else fastEffects()

    @Stable
    fun popupMorphBlur(): FiniteAnimationSpec<Float> = defaultEffects()

    @Stable
    fun transformBounds(entering: Boolean): SpringSpec<Float> =
        if (entering) defaultSpatial() else fastSpatial()

    @Stable
    fun transformCenter(entering: Boolean): SpringSpec<Float> =
        if (entering) fastSpatial() else defaultSpatial()

    @Stable
    fun transformIconMaterial(entering: Boolean): FiniteAnimationSpec<Float> = fastEffects()

    @Stable
    fun transformContentMaterial(entering: Boolean): FiniteAnimationSpec<Float> = fastEffects()

    const val TRANSFORM_MATERIAL_MS: Int = 80
    const val TRANSFORM_MATERIAL_DELAY_MS: Int = 50
    const val TRANSFORM_BLUR_PX: Float = 50f
    const val POPUP_START_WIDTH: Float = 0.15f
    const val POPUP_START_RATIO: Float = 0.2f
    const val POPUP_START_CORNER_DP: Float = 4f
    const val POPUP_MORPH_BLUR_PX: Float = 40f

    @Stable
    fun <T> arcBounds(entering: Boolean): SpringSpec<T> =
        if (entering) defaultSpatial() else fastSpatial()

    @Stable
    fun <T> arcPosition(entering: Boolean): SpringSpec<T> =
        if (entering) fastSpatial() else defaultSpatial()

    @Stable
    fun arcFade(entering: Boolean): FiniteAnimationSpec<Float> =
        if (entering) fastEffects() else defaultEffects()

    @Stable
    fun arcBlur(entering: Boolean): FiniteAnimationSpec<Float> =
        if (entering) snap() else defaultEffects()

    const val ARC_START_WIDTH: Float = 0.69f
    const val ARC_START_RATIO: Float = 0.2f
    const val ARC_EXIT_BLUR_DP: Float = 30f
    const val ARC_VISIBLE_FRACTION: Float = 0.1f
    const val POPUP_ENTER_SCALE: Float = 0.2f
    const val POPUP_EXIT_SCALE: Float = 0.5f
    const val PRESS_SCALE_MIN: Float = 0.9f
    const val PRESS_INSET_DP: Float = 10f
    const val NAV_HIDE_SCALE: Float = 0.6f
    const val NAV_HIDE_BLUR_DP: Float = 18f
    const val NAV_SHOW_DELAY_MS: Long = 100

}
