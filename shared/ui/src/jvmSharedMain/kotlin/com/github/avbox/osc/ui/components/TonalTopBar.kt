package com.github.avbox.osc.ui.components

import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import com.github.avbox.osc.ui.md3host.EdgeStrokes
import com.github.avbox.osc.ui.md3host.Md3TopAppBarDefaults
import com.github.avbox.osc.ui.md3host.TonalDefaults
import com.github.avbox.osc.ui.md3host.TonalMaterials
import com.github.avbox.osc.ui.md3host.TonalShape
import com.github.avbox.osc.ui.md3host.tonalPanel

/**
 * 宽屏竖轨与顶栏的协调通道：竖轨悬在顶栏行中央时，顶栏标题
 * 随 rail 展开进度淡入（收起时让位竖轨），折叠标题的居中
 * 避让起点取竖轨起始边。无竖轨的页面恒为不透明/无避让。
 * 两个 lambda 在布局/绘制期读取 rail 进度，不触发重组。
 */
class NavRailChrome(
    val titleAlpha: () -> Float,
    val centerObstructionStart: () -> Dp,
)

val LocalNavRailChrome = compositionLocalOf {
    NavRailChrome(titleAlpha = { 1f }, centerObstructionStart = { Dp.Unspecified })
}

/**
 * Tonal 面（bar 档）：经 [Md3TopAppBarDefaults.buttonMaterial]
 * 取材（tonalMaterial 染色、tint surfaceContainerHigh）、
 * alpha 恒 1、shading=false、Small 描边（buttonStroke）、
 * style 默认 TonalDefaults.Style；forceDark 时整套换深色档
 * （TonalDark/SmallDark/style(true)），供恒深画布表面
 * 不随应用主题选档。无 backdrop 采样：恒不透明实色面
 * （fallbackColor）+ 描边（玻璃采样链已删，残留全清
 * 第 1/2 批）。[cornerRadius] 为胶囊传大值即可，
 * TonalShape 会按短边一半收口。
 *
 * [shadow] 默认 true：TonalIconButton 默认带
 * TonalShadows.Regular 阴影，自组按钮/胶囊/搜索面同口径
 * 带影统一。宿主须防裁切：scrollable 视口（LazyRow 等）
 * 会裁掉视口外阴影，胶囊行须以 contentPadding 纵向预留；
 * 普通 Column/Row 无 clip 时阴影可画出 bounds，仅会被
 * 后绘兄弟覆盖尾部。
 */
@Composable
fun Modifier.tonalBar(
    cornerRadius: Dp,
    fallbackColor: Color,
    shadow: Boolean = true,
    forceDark: Boolean = false,
): Modifier = tonalBar(TonalShape(cornerRadius), fallbackColor, shadow, forceDark)

@Composable
fun Modifier.tonalBar(
    shape: TonalShape,
    fallbackColor: Color,
    shadow: Boolean = true,
    // 恒深画布上的胶囊（详情沉浸页）强制深色档：
    // buttonMaterial 按主题 background 亮度选档，浅色主题下
    // 压亮海报会洗成浅灰；forceDark 直取
    // TonalMaterials.TonalDark + SmallDark 描边 +
    // TonalDefaults.style(true)，不随应用主题。
    forceDark: Boolean = false,
): Modifier {
    val fallback = Modifier.clip(shape).background(fallbackColor.copy(alpha = 1f))
    val material = if (forceDark) {
        TonalMaterials.TonalDark
    } else {
        Md3TopAppBarDefaults.buttonMaterial()
    }
    val stroke = if (forceDark) {
        EdgeStrokes.SmallDark
    } else {
        Md3TopAppBarDefaults.buttonStroke()
    }
    val style = if (forceDark) TonalDefaults.style(true) else TonalDefaults.Style
    return if (shadow) {
        tonalPanel(
            shape = shape,
            style = style,
            alpha = 1f,
            material = material,
            stroke = stroke,
            shading = false,
            fallback = fallback,
        )
    } else {
        tonalPanel(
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
