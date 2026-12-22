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
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.glass.glassPanel
import top.yukonga.miuix.kmp.material.GlassDefaults
import top.yukonga.miuix.kmp.material.GlassEdgeStrokes
import top.yukonga.miuix.kmp.material.GlassMaterials
import top.yukonga.miuix.kmp.material.GlassShape
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * 玻璃面（feat/miuix）：miuix-glass 官方形态，数值对齐 OneDown
 * 已验证的 rc06 用法——bar 档 puredThinGlass（20dp blur）、alpha
 * 恒 1、shading=false、Middle 描边、GlassDefaults.style(isDark)。
 *
 * 真实模糊的接通方式（官方接线，OneDown 同款）：宿主用 miuix
 * `rememberLayerBackdrop(backgroundColor = …)` 录制内容
 * （`Modifier.layerBackdrop(backdrop)`），把 backdrop 经
 * [LocalGlassBackdrop] 只注入录制层之外的消费者子树（导航栏、
 * 顶栏槽位、详情顶栏），消费者采样录制层得到真实模糊。
 * 注入范围是关键：录制内容内部的玻璃面若也读到 backdrop 会
 * 自采样，所以宿主不得把 [LocalGlassBackdrop] 提供给被录制的
 * 内容本身；内容内的玻璃面读到 null，走官方不透明形态
 * （fallback 实色 + 描边 + 阴影，与 Android 13 以下降级一致；
 * Miuix 没有「半透明无模糊」状态）。
 *
 * 播放页不采样：视频在 SurfaceView 里、不在 Compose 录制层内，
 * 采样只会得到黑/空。播放底栏/弹窗直接传 backdrop=null，
 * 直播/播放类控件传 sampleBackdrop=false；且播放子树不注入
 * [LocalGlassBackdrop]，双重保证。
 *
 * [LocalTopBarGlassBackdrop] / [LocalTopBarGlassPauseRecording]
 * 是 kyant 时代的旧签名，保留给尚未迁移的提供方（DetailHero
 * 样式二）继续注入，玻璃面不再采样它——样式二维持现状的
 * 不透明形态，不受本次接通影响。
 */
val LocalGlassBackdrop = compositionLocalOf<Backdrop?> { null }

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
 *
 * [sampleBackdrop]=true 时采样宿主注入的 [LocalGlassBackdrop]
 * （无注入则不透明回退）；视频之上的控件传 false，永不采样。
 */
@Composable
fun Modifier.miuixGlassBar(
    cornerRadius: Dp,
    fallbackColor: Color,
    shadow: Boolean = true,
    sampleBackdrop: Boolean = true,
): Modifier = miuixGlassBar(GlassShape(cornerRadius), fallbackColor, shadow, sampleBackdrop)

@Composable
fun Modifier.miuixGlassBar(
    shape: GlassShape,
    fallbackColor: Color,
    shadow: Boolean = true,
    sampleBackdrop: Boolean = true,
): Modifier {
    val isDark = MiuixTheme.colorScheme.background.luminance() < 0.5f
    val backdrop = if (sampleBackdrop) LocalGlassBackdrop.current else null
    val fallback = Modifier.clip(shape).background(fallbackColor.copy(alpha = 1f))
    return if (shadow) {
        glassPanel(
            backdrop = backdrop,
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
            backdrop = backdrop,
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
    sampleBackdrop: Boolean = true,
): Modifier = glassSurface(shape, fallbackColor, pressEffect, sampleBackdrop)

@Composable
fun Modifier.glassSurface(
    shape: Shape,
    fallbackColor: Color,
    pressEffect: Boolean = true,
    sampleBackdrop: Boolean = true,
): Modifier {
    // pressEffect 旧实现是 kyant InteractiveHighlight 的按压生长，
    // 随玻璃引擎一并退役；按压反馈由调用方 clickable 的 indication
    // 与 pressScale 承担，参数保留只为签名兼容。
    return miuixGlassBar(shape.toGlassShape(), fallbackColor, sampleBackdrop = sampleBackdrop)
}
