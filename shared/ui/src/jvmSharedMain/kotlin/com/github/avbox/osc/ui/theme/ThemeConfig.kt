package com.github.avbox.osc.ui.theme

import com.github.avbox.osc.util.DefaultThemeSecondarySeedArgb
import com.github.avbox.osc.util.DefaultThemeSeedArgb
import com.github.avbox.osc.util.ThemeContrast
import com.github.avbox.osc.util.ThemeMode
import com.github.avbox.osc.util.ThemeSource
import com.github.avbox.osc.util.ThemeSpecVersion

/**
 * 主题配置（MD3 纯规范版批 1）：source 动态色/种子色、
 * mode 深浅、seedArgb 种子、style 配色风格（默认保真，
 * 主题本体与海报取色同消费）、contrast 对比度三档
 * （0 标准 / 1 中 / 2 高，见 ThemeContrast）、specVersion
 * 色彩规范（默认 SPEC_2021，见 ThemeSpecVersion 支持表）；风格与
 * 规范仅自定义配色时生效。纯黑档已删。
 */
data class ThemeConfig(
    val source: Int,
    val mode: Int,
    val seedArgb: Int,
    val style: PaletteStyle,
    val contrast: Int = ThemeContrast.STANDARD,
    val specVersion: Int = ThemeSpecVersion.SPEC_2021,
    /** 次种子色（仅 CMF 双种子消费，默认设计稿 tertiary 青）。 */
    val secondarySeedArgb: Int = DefaultThemeSecondarySeedArgb,
)

val DefaultPaletteStyle: PaletteStyle = PaletteStyle.Fidelity

val DefaultThemeConfig: ThemeConfig = ThemeConfig(
    source = ThemeSource.SYSTEM,
    mode = ThemeMode.FOLLOW_SYSTEM,
    seedArgb = DefaultThemeSeedArgb,
    style = DefaultPaletteStyle,
    contrast = ThemeContrast.STANDARD,
    specVersion = ThemeSpecVersion.SPEC_2021,
    secondarySeedArgb = DefaultThemeSecondarySeedArgb,
)

fun paletteStyleByName(name: String): PaletteStyle =
    runCatching { PaletteStyle.valueOf(name) }.getOrDefault(DefaultPaletteStyle)

fun ThemeConfig.isDark(systemDark: Boolean): Boolean = when (mode) {
    ThemeMode.LIGHT -> false
    ThemeMode.DARK -> true
    else -> systemDark
}
