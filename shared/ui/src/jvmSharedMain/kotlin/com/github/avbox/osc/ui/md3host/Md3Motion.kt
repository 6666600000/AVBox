package com.github.avbox.osc.ui.md3host

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.material3.MotionScheme
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer

/**
 * 动效单真源：直接委托锁定 material3 的
 * [MotionScheme.expressive]（与 Md3PureTheme 挂的
 * MaterialTheme.motionScheme 同一实例），不再手抄
 * damping/stiffness 数值——库升级自动跟随。
 * 空间属性（位移/尺寸/形变）走 spatial，alpha/颜色走
 * effects（无过冲）。函数名保留存量调用面，
 * 语义按用途映射到官方六档。无调用 token 已删
 * （残留全清第 2 批），新增动效直接取六档。
 */
object Md3Motion {

    private val scheme: MotionScheme = MotionScheme.expressive()

    /** M3 standard easing token cubic-bezier(0.2, 0, 0, 1)。 */
    val standardEasing: Easing = CubicBezierEasing(0.2f, 0f, 0f, 1f)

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
    fun <T> default(): FiniteAnimationSpec<T> = defaultSpatial()

    @Stable
    fun <T> popupEnter(): FiniteAnimationSpec<T> = fastSpatial()

    @Stable
    fun <T> dialogExit(): FiniteAnimationSpec<T> = fastSpatial()

    @Stable
    // 按压缩放是空间属性：下压 fastSpatial、回弹
    // defaultSpatial（旧 effects 档无过冲且串 alpha 口径，错档修）。
    fun <T> pressDown(): FiniteAnimationSpec<T> = fastSpatial()

    @Stable
    fun <T> pressUp(): FiniteAnimationSpec<T> = defaultSpatial()

    @Stable
    fun <T> scaleIn(): FiniteAnimationSpec<T> = fastSpatial()

    @Stable
    // 入 default、出 fast（旧档位反置，错档修）。
    fun fadeIn(): FiniteAnimationSpec<Float> = defaultEffects()

    @Stable
    fun fadeOut(): FiniteAnimationSpec<Float> = fastEffects()

    @Stable
    /** 菜单空间属性（scale/位移）：入 defaultSpatial、退 fastSpatial。 */
    fun popupMorph(entering: Boolean = true): FiniteAnimationSpec<Float> =
        if (entering) defaultSpatial() else fastSpatial()

    @Stable
    fun popupMorphFade(entering: Boolean): FiniteAnimationSpec<Float> =
        if (entering) defaultEffects() else fastEffects()
}

/**
 * 自组可点面按压形变（菜单项/对话框钮/设置行）：官方
 * Button 走 ButtonShapes 圆角 morph，自组面无 shapes
 * 通道，按设计稿 scale 0.97 + spatial 弹簧（下压
 * fastSpatial、松开 defaultSpatial）。只挂 graphicsLayer，
 * 不改布局/触控面；[enabled]=false 不形变。
 */
@Composable
fun Modifier.pressMorph(
    interactionSource: MutableInteractionSource,
    enabled: Boolean = true,
): Modifier {
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.97f else 1f,
        animationSpec = if (pressed) {
            Md3Motion.pressDown()
        } else {
            Md3Motion.pressUp()
        },
        label = "pressMorph",
    )
    return graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}
