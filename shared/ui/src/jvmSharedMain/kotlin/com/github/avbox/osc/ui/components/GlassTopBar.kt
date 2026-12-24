package com.github.avbox.osc.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.github.avbox.osc.ui.md3glass.Backdrop
import com.github.avbox.osc.ui.md3glass.GlassTopAppBarDefaults
import com.github.avbox.osc.ui.md3glass.glassPanel
import com.github.avbox.osc.ui.md3glass.GlassDefaults
import com.github.avbox.osc.ui.md3glass.GlassEdgeStrokes
import com.github.avbox.osc.ui.md3glass.GlassMaterials
import com.github.avbox.osc.ui.md3glass.GlassShape

/**
 * 玻璃面（feat/miuix）：miuix-glass 官方形态——bar 档
 * puredThinGlass（20dp blur）经官方
 * [GlassTopAppBarDefaults.buttonMaterial] 取材（内部
 * dynamicGlassMaterial 染色 α0.6、tint surfaceContainerHigh；
 * 该函数为 internal，只能经 Defaults 间接取，Monet 动态色时
 * 才真正染色，HyperOS 固定色板下为原材质）、alpha 恒 1、
 * shading=false、Small 描边（buttonStroke）、style 默认
 * GlassDefaults.Style；forceDark 时整套换官方深色档
 * （PuredThinGlassDark/SmallDark/style(true)），供恒深
 * 画布表面不随应用主题选档。
 *
 * 真实模糊的接通方式（官方接线，OneDown 同款）：宿主用 miuix
 * `rememberLayerBackdrop(backgroundColor = …)` 录制内容
 * （`Modifier.layerBackdrop(backdrop)`），把 backdrop 经
 * [LocalGlassBackdrop] 只注入录制层之外的消费者子树（导航栏、
 * 顶栏槽位、详情顶栏），消费者采样录制层得到真实模糊。
 * 注入范围是关键：录制内容内部的玻璃面若也读到 backdrop 会
 * 自采样，所以宿主不得把 [LocalGlassBackdrop] 提供给被录制的
 * 内容本身；内容内的玻璃面读到 null，走官方不透明形态
 * （fallback 实色 + 描边，与 Android 13 以下降级一致；
 * Miuix 没有「半透明无模糊」状态）。
 *
 * 播放页不采样：视频在 SurfaceView 里、不在 Compose 录制层内，
 * 采样只会得到黑/空。播放底栏/弹窗直接传 backdrop=null，
 * 直播/播放类控件传 sampleBackdrop=false；且播放子树不注入
 * [LocalGlassBackdrop]，双重保证。
 */
val LocalGlassBackdrop = compositionLocalOf<Backdrop?> { null }

/**
 * 页级录制 backdrop 的「宿主捕获」通道：页宿主（AppTopBarScaffold、
 * MainScreen、DetailScreen）把录制层 backdrop 经此注入内容子树，
 * 仅供 OverlayRequest/AnchoredMenu 在请求发起点捕获、交给根级
 * SheetHost 渲染 GlassBottomSheet/GlassDialog/GlassPopup 时采样
 * （宿主位在注入子树之外，直接读 [LocalGlassBackdrop] 恒 null）。
 * 内容内的玻璃面不得读它——它们在录制层之内，读到会自采样；
 * 它们继续读 [LocalGlassBackdrop]（内容内恒 null、不透明回退）。
 * 播放/直播页不注入（视频 SurfaceView 不在录制层，恒 null
 * 不透明）；详情样式二不注入，维持其自有配色。
 */
val LocalSheetBackdrop = compositionLocalOf<Backdrop?> { null }

/**
 * 宽屏 GlassNavigationRail 收起胶囊与顶栏的协调通道（官方
 * example AppContent 同款）：胶囊悬在顶栏行中央时，顶栏标题
 * 随 rail 展开进度淡入（收起时让位胶囊），折叠标题的居中
 * 避让起点取胶囊起始边。无竖轨的页面恒为不透明/无避让。
 * 两个 lambda 在布局/绘制期读取 rail 进度，不触发重组。
 */
class NavRailChrome(
    val titleAlpha: () -> Float,
    val centerObstructionStart: () -> Dp,
)

val LocalNavRailChrome = compositionLocalOf {
    NavRailChrome(titleAlpha = { 1f }, centerObstructionStart = { Dp.Unspecified })
}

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
 *
 * [shadow] 默认 true：官方玻璃按钮（GlassIconButton）默认带
 * GlassShadows.Regular 阴影（黑 alpha 0.05、offsetY 2、radius
 * 64，源密度 3 下外扩约 21dp，rc06 GlassShadow.kt），自组
 * 按钮/胶囊/搜索面同口径带影统一。宿主须防裁切：scrollable
 * 视口（LazyRow 等）会裁掉视口外阴影，胶囊行须以
 * contentPadding 纵向预留（首页分类行同口径）；普通 Column/Row
 * 无 clip 时阴影可画出 bounds，仅会被后绘兄弟覆盖尾部。
 * 悬浮导航栏 Float、官方 sheet/dialog/popup 阴影不在此列。
 */
@Composable
fun Modifier.miuixGlassBar(
    cornerRadius: Dp,
    fallbackColor: Color,
    shadow: Boolean = true,
    sampleBackdrop: Boolean = true,
    forceDark: Boolean = false,
): Modifier = miuixGlassBar(GlassShape(cornerRadius), fallbackColor, shadow, sampleBackdrop, forceDark)

@Composable
fun Modifier.miuixGlassBar(
    shape: GlassShape,
    fallbackColor: Color,
    shadow: Boolean = true,
    sampleBackdrop: Boolean = true,
    // 恒深画布上的胶囊（详情沉浸页）强制官方深色档：
    // buttonMaterial 按主题 background 亮度选档，浅色主题下
    // 采样亮海报会洗成浅灰；forceDark 直取 rc06
    // GlassMaterials.PuredThinGlassDark + SmallDark 描边 +
    // GlassDefaults.style(true)，不随应用主题。
    forceDark: Boolean = false,
): Modifier {
    val backdrop = if (sampleBackdrop) LocalGlassBackdrop.current else null
    val fallback = Modifier.clip(shape).background(fallbackColor.copy(alpha = 1f))
    val material = if (forceDark) {
        GlassMaterials.PuredThinGlassDark
    } else {
        GlassTopAppBarDefaults.buttonMaterial()
    }
    val stroke = if (forceDark) {
        GlassEdgeStrokes.SmallDark
    } else {
        GlassTopAppBarDefaults.buttonStroke()
    }
    val style = if (forceDark) GlassDefaults.style(true) else GlassDefaults.Style
    return if (shadow) {
        glassPanel(
            backdrop = backdrop,
            shape = shape,
            style = style,
            alpha = 1f,
            material = material,
            stroke = stroke,
            shading = false,
            fallback = fallback,
        )
    } else {
        glassPanel(
            backdrop = backdrop,
            shape = shape,
            style = style,
            alpha = 1f,
            material = material,
            stroke = stroke,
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
    shadow: Boolean = true,
    forceDark: Boolean = false,
): Modifier = glassSurface(shape, fallbackColor, pressEffect, sampleBackdrop, shadow, forceDark)

@Composable
fun Modifier.glassSurface(
    shape: Shape,
    fallbackColor: Color,
    pressEffect: Boolean = true,
    sampleBackdrop: Boolean = true,
    shadow: Boolean = true,
    forceDark: Boolean = false,
): Modifier {
    // pressEffect 参数保留只为签名兼容；按压反馈由调用方
    // clickable 的 Miuix indication 按压洗色承担。
    return miuixGlassBar(
        shape.toGlassShape(),
        fallbackColor,
        shadow = shadow,
        sampleBackdrop = sampleBackdrop,
        forceDark = forceDark,
    )
}
