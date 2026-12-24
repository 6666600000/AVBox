package com.github.avbox.osc.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import com.github.avbox.osc.ui.md3host.Colors
import com.github.avbox.osc.ui.md3host.ThemePaletteStyle
import com.github.avbox.osc.ui.md3host.colorsFromSeed

/**
 * 海报种子色入口（文件名保留 MiuixBridge：snapshot 通道删不了
 * 文件，内容已中和）。批 6 三套色板收敛后，全站固定色板单一
 * 真源为 [Md3HybridTheme]；原 HyperOsLight/Dark/PureBlack
 * 三档显式色板（159 处 Color 定义）与 rememberMiuixController
 * 已整删——其唯一读点恒深色已改派生自 md3HybridColorScheme
 * （见 ConstantDarkTheme，颜色值不变）。
 *
 * 本文件只剩海报取色：种子色经 md3host 的 colorsFromSeed
 * 手写 HSL 色调派生（不引 material-kolor，历史冲突见
 * PaletteStyle），只喂 Hero/详情等显式用色点，不整页换色；
 * 详情样式二自有色板原样保留。
 */
@Composable
fun rememberSeedColors(seedArgb: Int, dark: Boolean, style: PaletteStyle): Colors {
    val paletteStyle = ThemePaletteStyle.valueOf(style.name)
    return remember(seedArgb, paletteStyle, dark) {
        colorsFromSeed(Color(seedArgb), paletteStyle, dark)
    }
}
