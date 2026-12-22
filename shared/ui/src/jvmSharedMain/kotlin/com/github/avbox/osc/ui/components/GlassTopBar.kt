package com.github.avbox.osc.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.backdrops.LayerBackdrop
import top.yukonga.miuix.kmp.glass.glassPanel
import top.yukonga.miuix.kmp.material.GlassDefaults
import top.yukonga.miuix.kmp.material.GlassEdgeStrokes
import top.yukonga.miuix.kmp.material.GlassMaterials
import top.yukonga.miuix.kmp.material.GlassShape
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * 顶栏小控件的玻璃面（feat/miuix）：换成 miuix-glass 官方形态，
 * 数值对齐 OneDown 已验证的 rc06 用法——bar 档 puredThinGlass
 * （20dp blur）、alpha 恒 1、shading=false、Middle 描边、
 * GlassDefaults.style(isDark)。
 *
 * backdrop 恒为 null：既有录制层是 kyant LayerBackdrop，与 miuix
 * Backdrop 不是同一类型、无法互转；且顶栏控件多在录制内容内部或
 * 视频 SurfaceView 之上，自采样/跨窗口采样都不成立。null backdrop
 * 是官方的不透明形态（fallback 实色 + 描边 + 阴影），与 Android 13
 * 以下的降级一致；Miuix 没有「半透明无模糊」状态。
 *
 * [LocalTopBarGlassBackdrop] / [LocalTopBarGlassPauseRecording] 保留
 * 原签名供既有提供方（EdgeToEdgeTopBar、详情、音乐页）继续注入，
 * 只是玻璃面不再采样它；录制层本身的去留由提供方一侧决定。
 */
val LocalTopBarGlassBackdrop = compositionLocalOf<LayerBackdrop?> { null }

val LocalTopBarGlassPauseRecording = compositionLocalOf { { false } }

/** 既有 Shape → GlassShape：CornerBasedShape 取四角，其余按胶囊。 */
internal fun Shape.toGlassShape(): GlassShape = if (this is CornerBasedShape) {
    GlassShape(topStart, topEnd, bottomEnd, bottomStart)
} else {
    GlassShape(999.dp)
}

/**
 * Miuix 玻璃面（bar 档）。[cornerRadius] 为胶囊传大值即可，
 * GlassShape 会按短边一半收口。
 */
@Composable
fun Modifier.miuixGlassBar(
    cornerRadius: Dp,
    fallbackColor: Color,
    shadow: Boolean = true,
): Modifier = miuixGlassBar(GlassShape(cornerRadius), fallbackColor, shadow)

@Composable
fun Modifier.miuixGlassBar(
    shape: GlassShape,
    fallbackColor: Color,
    shadow: Boolean = true,
): Modifier {
    val isDark = MiuixTheme.colorScheme.background.luminance() < 0.5f
    val fallback = Modifier.clip(shape).background(fallbackColor.copy(alpha = 1f))
    return if (shadow) {
        glassPanel(
            backdrop = null,
            shape = shape,
            style = GlassDefaults.style(isDark),
            alpha = 1f,
            material = GlassMaterials.puredThinGlass(isDark),
            stroke = if (isDark) GlassEdgeStrokes.MiddleDark else GlassEdgeStrokes.MiddleLight,
            shading = false,
            fallback = fallback,
        )
    } else {
        glassPanel(
            backdrop = null,
            shape = shape,
            style = GlassDefaults.style(isDark),
            alpha = 1f,
            material = GlassMaterials.puredThinGlass(isDark),
            stroke = if (isDark) GlassEdgeStrokes.MiddleDark else GlassEdgeStrokes.MiddleLight,
            shadow = null,
            shading = false,
            fallback = fallback,
        )
    }
}

@Composable
fun Modifier.glassTopBarSurface(
    shape: Shape,
    fallbackColor: Color,
    pressEffect: Boolean = true,
): Modifier = glassSurface(shape, fallbackColor, pressEffect)

@Composable
fun Modifier.glassSurface(
    shape: Shape,
    fallbackColor: Color,
    pressEffect: Boolean = true,
): Modifier {
    // pressEffect 旧实现是 kyant InteractiveHighlight 的按压生长，
    // 随玻璃引擎一并退役；按压反馈由调用方 clickable 的 indication
    // 与 pressScale 承担，参数保留只为签名兼容。
    return miuixGlassBar(shape.toGlassShape(), fallbackColor)
}
