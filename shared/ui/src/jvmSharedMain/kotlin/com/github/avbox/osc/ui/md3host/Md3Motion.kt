package com.github.avbox.osc.ui.md3host

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.snap
import androidx.compose.material3.MotionScheme
import androidx.compose.runtime.Stable
import androidx.compose.ui.graphics.Color

/**
 * 动效单真源：直接委托锁定 material3 的
 * [MotionScheme.expressive]（与 Md3HybridTheme 挂的
 * MaterialTheme.motionScheme 同一实例），不再手抄
 * damping/stiffness 数值——库升级自动跟随。
 * 空间属性（位移/尺寸/形变）走 spatial，alpha/颜色走
 * effects（无过冲）。函数名保留存量调用面，
 * 语义按用途映射到官方六档。
 */
object Md3Motion {

    private val scheme: MotionScheme = MotionScheme.expressive()

    /** M3 standard easing token cubic-bezier(0.2, 0, 0, 1)。 */
    val standardEasing: Easing = CubicBezierEasing(0.2f, 0f, 0f, 1f)

    /** M3 emphasized-decelerate token cubic-bezier(0.05, 0.7, 0.1, 1)。 */
    val emphasizedDecelerateEasing: Easing =
        CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f)

    /** M3 emphasized-accelerate token cubic-bezier(0.3, 0, 0.8, 0.15)。 */
    val emphasizedAccelerateEasing: Easing =
        CubicBezierEasing(0.3f, 0f, 0.8f, 0.15f)

    @Stable
    fun <T> fastSpatial(): FiniteAnimationSpec<T> = scheme.fastSpatialSpec()

    @Stable
    fun <T> defaultSpatial(): FiniteAnimationSpec<T> = scheme.defaultSpatialSpec()

    @Stable
    fun <T> slowSpatial(): FiniteAnimationSpec<T> = scheme.slowSpatialSpec()

    @Stable
    fun <T> fastEffects(): FiniteAnimationSpec<T> = scheme.fastEffectsSpec()

    @Stable
    fun <T> defaultEffects(): FiniteAnimationSpec<T> = scheme.defaultEffectsSpec()

    @Stable
    fun <T> slowEffects(): FiniteAnimationSpec<T> = scheme.slowEffectsSpec()

    @Stable
    fun <T> navIndicator(): FiniteAnimationSpec<T> = defaultSpatial()

    @Stable
    fun <T> navIndicatorTrail(): FiniteAnimationSpec<T> = slowSpatial()

    @Stable
    fun <T> navDragFollow(): FiniteAnimationSpec<T> = fastSpatial()

    @Stable
    fun <T> edgeSpring(leading: Boolean): FiniteAnimationSpec<T> =
        if (leading) navIndicator() else navIndicatorTrail()

    @Stable
    fun navPressEnter(): FiniteAnimationSpec<Color> = fastEffects()

    @Stable
    fun navPressExit(): FiniteAnimationSpec<Color> = defaultEffects()

    @Stable
    fun popupPressExit(): FiniteAnimationSpec<Color> = fastEffects()

    @Stable
    fun <T> navShowHide(): FiniteAnimationSpec<T> = defaultSpatial()

    @Stable
    fun <T> default(): FiniteAnimationSpec<T> = defaultSpatial()

    @Stable
    fun secondaryPopup(expanding: Boolean): FiniteAnimationSpec<Float> =
        if (expanding) defaultSpatial() else fastSpatial()

    @Stable
    fun <T> barExpand(): FiniteAnimationSpec<T> = defaultSpatial()

    @Stable
    fun <T> barCollapse(): FiniteAnimationSpec<T> = fastSpatial()

    @Stable
    fun <T> barTrack(): FiniteAnimationSpec<T> = slowSpatial()

    @Stable
    fun topBarButtonFloat(): FiniteAnimationSpec<Float> = slowEffects()

    @Stable
    fun <T> popupEnter(): FiniteAnimationSpec<T> = fastSpatial()

    @Stable
    fun <T> popupExit(): FiniteAnimationSpec<T> = fastSpatial()

    @Stable
    fun <T> dialogEnter(): FiniteAnimationSpec<T> = defaultSpatial()

    @Stable
    fun <T> dialogExit(): FiniteAnimationSpec<T> = fastSpatial()

    @Stable
    fun <T> pressDown(): FiniteAnimationSpec<T> = fastEffects()

    @Stable
    fun <T> pressUp(): FiniteAnimationSpec<T> = defaultEffects()

    @Stable
    fun <T> scaleIn(): FiniteAnimationSpec<T> = fastSpatial()

    @Stable
    fun <T> scaleOut(): FiniteAnimationSpec<T> = fastSpatial()

    @Stable
    fun navContent(): FiniteAnimationSpec<Color> = defaultEffects()

    @Stable
    fun navContentFloat(): FiniteAnimationSpec<Float> = defaultEffects()

    @Stable
    fun fadeIn(): FiniteAnimationSpec<Float> = fastEffects()

    @Stable
    fun fadeOut(): FiniteAnimationSpec<Float> = defaultEffects()

    @Stable
    /** 菜单空间属性（scale/位移）：入 defaultSpatial、退 fastSpatial。 */
    fun popupMorph(entering: Boolean = true): FiniteAnimationSpec<Float> =
        if (entering) defaultSpatial() else fastSpatial()

    @Stable
    fun popupMorphFade(entering: Boolean): FiniteAnimationSpec<Float> =
        if (entering) defaultEffects() else fastEffects()

    @Stable
    fun popupMorphBlur(): FiniteAnimationSpec<Float> = defaultEffects()

    @Stable
    fun transformBounds(entering: Boolean): FiniteAnimationSpec<Float> =
        if (entering) defaultSpatial() else fastSpatial()

    @Stable
    fun transformCenter(entering: Boolean): FiniteAnimationSpec<Float> =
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
    fun <T> arcBounds(entering: Boolean): FiniteAnimationSpec<T> =
        if (entering) defaultSpatial() else fastSpatial()

    @Stable
    fun <T> arcPosition(entering: Boolean): FiniteAnimationSpec<T> =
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
