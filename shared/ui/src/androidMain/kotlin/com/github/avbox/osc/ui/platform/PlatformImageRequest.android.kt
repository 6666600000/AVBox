package com.github.avbox.osc.ui.platform

import androidx.compose.ui.text.PlatformTextStyle
import coil3.request.ImageRequest
import coil3.request.crossfade
import coil3.request.transitionFactory
import coil3.transition.Transition

// 图片淡入统一档：160ms ≈ MotionScheme.expressive
// defaultEffects（临界阻尼 stiffness 1600，约 160ms
// 收敛）——Coil crossfade 只收时长、无法挂 spring，
// 以等效时长对齐入场 default 档；滚动路径海报走
// noTransition 不淡入（见 VodPoster THUMB）。
actual fun ImageRequest.Builder.fadeTransition(): ImageRequest.Builder =
    crossfade(160)

actual fun ImageRequest.Builder.noTransition(): ImageRequest.Builder =
    transitionFactory(Transition.Factory.NONE)

actual fun platformTextStyleNoFontPadding(): PlatformTextStyle? =
    PlatformTextStyle(includeFontPadding = false)
