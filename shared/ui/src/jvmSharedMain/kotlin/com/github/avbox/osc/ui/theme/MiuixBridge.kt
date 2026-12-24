package com.github.avbox.osc.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import com.github.avbox.osc.util.ThemeMode
import com.github.avbox.osc.ui.md3glass.ColorSchemeMode
import com.github.avbox.osc.ui.md3glass.Colors
import com.github.avbox.osc.ui.md3glass.ThemeController
import com.github.avbox.osc.ui.md3glass.ThemePaletteStyle
import com.github.avbox.osc.ui.md3glass.darkColorScheme as miuixDarkColorScheme
import com.github.avbox.osc.ui.md3glass.lightColorScheme as miuixLightColorScheme

/**
 * Miuix 全面接入（feat/miuix）：主题真源为 Miuix ThemeController，色板固定
 * MD3ex 混合版色（非 Monet）：不再消费种子色/动态色/配色风格，
 * ThemeConfig 的 source/seedArgb/style 字段仅保留兼容旧存储数据。
 * 深浅模式映射 ColorSchemeMode 的 Light/Dark/System。
 * M3 兼容层已删：全站只读 Md3Theme.colorScheme/textStyles。
 * 纯黑模式用 HyperOsDarkPureBlackColors（容器层压黑，数值同旧
 * M3 toPureBlack）。Hero 海报取色走 rememberSeedColors 的
 * Monet 控制器，只喂显式用色点，不整页换色；详情样式二自有
 * 色板原样保留。
 */

// 色板角色全量定义（官方 Colors 全部角色）：此前未定义的角色
// （surfaceContainerHighest/onSurfaceVariantActions/secondary/
// tertiary/error/disabled*/outline 等）吃官方 light/darkColorScheme
// 默认值，与 HyperOS 已批准色板来源不一致（官方主蓝 #3482FF 系、
// background 白/#242424 等）。现三档全部显式定义：已批准值原样
// 保留，新增角色由已批准色同源派生（嵌层灰、主蓝浅底、次级灰），
// error/禁用等无 HyperOS 对应值的取官方值。三档角色集合一致，
// 仅层级色按浅/深/纯黑变化。

// MD3ex 混合版色板（浅）：灰底白卡、主蓝、近黑主文字、灰次级、浅分隔线。
// 角色分层（官方口径）：surface/background = 页面画布灰，
// surfaceContainer = 卡片白，surfaceContainerHigh = 卡内嵌灰/轨道灰。
private val HyperOsLightColors: Colors = miuixLightColorScheme(
    primary = Color(0xFF0066FF),
    onPrimary = Color(0xFFFFFFFF),
    primaryVariant = Color(0xFF0066FF),
    onPrimaryVariant = Color(0xFFFFFFFF),
    error = Color(0xFFE94634),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFDF6F4),
    onErrorContainer = Color(0xFF410002),
    disabledPrimary = Color(0xFFE6EFFF),
    disabledOnPrimary = Color(0xFFE6EFFF),
    disabledPrimaryButton = Color(0xFFE6EFFF),
    disabledOnPrimaryButton = Color(0xFFFFFFFF),
    disabledPrimarySlider = Color(0xFFCCE0FF),
    // 主色 12% 叠白的派生浅底，供选中态容器用。
    primaryContainer = Color(0xFFE6EFFF),
    onPrimaryContainer = Color(0xFF003D99),
    secondary = Color(0xFFE6E6E6),
    // 官方 lightColorScheme 原值：Switch 关闭态圆取 onSecondary，须为白。
    onSecondary = Color(0xFFFFFFFF),
    secondaryVariant = Color(0xFFF2F2F2),
    onSecondaryVariant = Color(0xFF111111),
    disabledSecondary = Color(0xFFF2F2F2),
    disabledOnSecondary = Color(0xFFFCFCFC),
    disabledSecondaryVariant = Color(0xFFF2F2F2),
    disabledOnSecondaryVariant = Color(0xFFB2B2B2),
    // 官方 TextField 底色角色：与卡内嵌灰同值。
    secondaryContainer = Color(0xFFF2F2F2),
    onSecondaryContainer = Color(0xFF666666),
    secondaryContainerVariant = Color(0xFFF2F2F2),
    onSecondaryContainerVariant = Color(0xFF666666),
    tertiaryContainer = Color(0xFFEEEEEE),
    onTertiaryContainer = Color(0xFF111111),
    tertiaryContainerVariant = Color(0xFFEEEEEE),
    background = Color(0xFFFFFFFF),
    onBackground = Color(0xFF111111),
    onBackgroundVariant = Color(0xFF666666),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF111111),
    surfaceVariant = Color(0xFFFFFFFF),
    onSurfaceSecondary = Color(0xCC111111),
    onSurfaceVariantSummary = Color(0xFF666666),
    onSurfaceVariantActions = Color(0x66111111),
    disabledOnSurface = Color(0xFFB2B2B2),
    surfaceContainer = Color(0xFFF5F5F5),
    onSurfaceContainer = Color(0xFF111111),
    onSurfaceContainerVariant = Color(0xFF666666),
    // 卡内嵌灰层（版本横条/胶囊轨底）。
    surfaceContainerHigh = Color(0xFFEEEEEE),
    onSurfaceContainerHigh = Color(0xFF666666),
    surfaceContainerHighest = Color(0xFFE0E0E0),
    onSurfaceContainerHighest = Color(0xFF111111),
    outline = Color(0xFFDCDCDC),
    dividerLine = Color(0xFFEEEEEE),
    windowDimming = Color(0x4D000000),
    sliderKeyPoint = Color(0x4D0066FF),
    sliderKeyPointForeground = Color(0xFF0066FF),
    sliderBackground = Color(0x0F000000),
)

// MD3ex 混合版色板（深）：纯黑画布、#1C1C1E 卡、主蓝略提亮保对比、白字灰次级。
// surface/background = 纯黑画布，surfaceContainer = 卡面。
private val HyperOsDarkColors: Colors = miuixDarkColorScheme(
    primary = Color(0xFF4D94FF),
    onPrimary = Color(0xFFFFFFFF),
    primaryVariant = Color(0xFF4D94FF),
    onPrimaryVariant = Color(0xFFFFFFFF),
    error = Color(0xFFF12522),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFF2E0603),
    onErrorContainer = Color(0xFFFFDAD6),
    disabledPrimary = Color(0xFF253E64),
    disabledOnPrimary = Color(0xFF677993),
    disabledPrimaryButton = Color(0xFF253E64),
    disabledOnPrimaryButton = Color(0xFF677893),
    disabledPrimarySlider = Color(0xFF44587C),
    // 主色 25% 叠卡面色的派生深底，供选中态容器用。
    primaryContainer = Color(0xFF1A2B4A),
    onPrimaryContainer = Color(0xFF99C2FF),
    secondary = Color(0xFF505050),
    onSecondary = Color(0xFFFFFFFF),
    secondaryVariant = Color(0xFF434343),
    onSecondaryVariant = Color(0xFFD9D9D9),
    disabledSecondary = Color(0xFF3F3F3F),
    disabledOnSecondary = Color(0xFF797979),
    disabledSecondaryVariant = Color(0xFF404040),
    disabledOnSecondaryVariant = Color(0xFF707170),
    secondaryContainer = Color(0xFF2C2C2E),
    onSecondaryContainer = Color(0xFF8A8A8A),
    secondaryContainerVariant = Color(0xFF2C2C2E),
    onSecondaryContainerVariant = Color(0xFF8A8A8A),
    tertiaryContainer = Color(0xFF2C2C2E),
    onTertiaryContainer = Color(0xFFF5F5F5),
    tertiaryContainerVariant = Color(0xFF2C2C2E),
    background = Color(0xFF0C0C0C),
    onBackground = Color(0xFFFFFFFF),
    onBackgroundVariant = Color(0xFF8A8A8A),
    surface = Color(0xFF0C0C0C),
    onSurface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFF1C1C1E),
    onSurfaceSecondary = Color(0xCCFFFFFF),
    onSurfaceVariantSummary = Color(0xFF8A8A8A),
    onSurfaceVariantActions = Color(0x66FFFFFF),
    disabledOnSurface = Color(0xFF666666),
    surfaceContainer = Color(0xFF1C1C1E),
    onSurfaceContainer = Color(0xFFFFFFFF),
    onSurfaceContainerVariant = Color(0xFF8A8A8A),
    surfaceContainerHigh = Color(0xFF2C2C2E),
    onSurfaceContainerHigh = Color(0xFF8A8A8A),
    surfaceContainerHighest = Color(0xFF3A3A3C),
    onSurfaceContainerHighest = Color(0xFFFFFFFF),
    outline = Color(0xFF404040),
    dividerLine = Color(0xFF2C2C2E),
    windowDimming = Color(0x99000000),
    sliderKeyPoint = Color(0x4D4D94FF),
    sliderKeyPointForeground = Color(0xFF4D94FF),
    sliderBackground = Color(0x26FFFFFF),
)

// 纯黑深色：画布/卡面压黑，嵌层逐级微亮（数值同旧 M3 toPureBlack：
// surfaceContainer 黑、High #0B0B0B、Highest #121212、Variant #1A1A1A）。
// 其余角色与深色档同源，容器类角色随纯黑层级下压。
private val HyperOsDarkPureBlackColors: Colors = miuixDarkColorScheme(
    primary = Color(0xFF4D94FF),
    onPrimary = Color(0xFFFFFFFF),
    primaryVariant = Color(0xFF4D94FF),
    onPrimaryVariant = Color(0xFFFFFFFF),
    error = Color(0xFFF12522),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFF2E0603),
    onErrorContainer = Color(0xFFFFDAD6),
    disabledPrimary = Color(0xFF253E64),
    disabledOnPrimary = Color(0xFF677993),
    disabledPrimaryButton = Color(0xFF253E64),
    disabledOnPrimaryButton = Color(0xFF677893),
    disabledPrimarySlider = Color(0xFF44587C),
    primaryContainer = Color(0xFF1A2B4A),
    onPrimaryContainer = Color(0xFF99C2FF),
    secondary = Color(0xFF2C2C2E),
    onSecondary = Color(0xFFFFFFFF),
    secondaryVariant = Color(0xFF121212),
    onSecondaryVariant = Color(0xFFD9D9D9),
    disabledSecondary = Color(0xFF121212),
    disabledOnSecondary = Color(0xFF797979),
    disabledSecondaryVariant = Color(0xFF121212),
    disabledOnSecondaryVariant = Color(0xFF707170),
    secondaryContainer = Color(0xFF0B0B0B),
    onSecondaryContainer = Color(0xFF8A8A8A),
    secondaryContainerVariant = Color(0xFF0B0B0B),
    onSecondaryContainerVariant = Color(0xFF8A8A8A),
    tertiaryContainer = Color(0xFF2C2C2E),
    onTertiaryContainer = Color(0xFFF5F5F5),
    tertiaryContainerVariant = Color(0xFF2C2C2E),
    background = Color(0xFF000000),
    onBackground = Color(0xFFFFFFFF),
    onBackgroundVariant = Color(0xFF8A8A8A),
    surface = Color(0xFF000000),
    onSurface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFF1A1A1A),
    onSurfaceSecondary = Color(0xCCFFFFFF),
    onSurfaceVariantSummary = Color(0xFF8A8A8A),
    onSurfaceVariantActions = Color(0x66FFFFFF),
    disabledOnSurface = Color(0xFF666666),
    surfaceContainer = Color(0xFF000000),
    onSurfaceContainer = Color(0xFFFFFFFF),
    onSurfaceContainerVariant = Color(0xFF8A8A8A),
    surfaceContainerHigh = Color(0xFF0B0B0B),
    onSurfaceContainerHigh = Color(0xFF8A8A8A),
    surfaceContainerHighest = Color(0xFF121212),
    onSurfaceContainerHighest = Color(0xFFFFFFFF),
    outline = Color(0xFF1A1A1A),
    dividerLine = Color(0xFF1A1A1A),
    windowDimming = Color(0x99000000),
    sliderKeyPoint = Color(0x4D4D94FF),
    sliderKeyPointForeground = Color(0xFF4D94FF),
    sliderBackground = Color(0x26FFFFFF),
)

@Composable
fun rememberMiuixController(config: ThemeConfig): ThemeController {
    val mode = when (config.mode) {
        ThemeMode.LIGHT -> ColorSchemeMode.Light
        ThemeMode.DARK -> ColorSchemeMode.Dark
        else -> ColorSchemeMode.System
    }
    val pureBlack = config.pureBlack
    return remember(mode, pureBlack) {
        ThemeController(
            colorSchemeMode = mode,
            lightColors = HyperOsLightColors,
            darkColors = if (pureBlack) HyperOsDarkPureBlackColors else HyperOsDarkColors,
        )
    }
}

/**
 * 海报种子色 → Miuix Monet Colors（官方 ThemeController 的
 * MonetLight/MonetDark + keyColor + paletteStyle，0.9.5-rc06）。
 * 只供 Hero/详情/首页背景等显式用色点取色，不替换整页主题，
 * 避免海报色污染全站 混合版色板（旧 M3 customScheme 同理只
 * 喂 surface/secondary/tertiary 等显式角色）。
 */
@Composable
fun rememberSeedColors(seedArgb: Int, dark: Boolean, style: PaletteStyle): Colors {
    val controller = remember(seedArgb, dark, style) {
        ThemeController(
            colorSchemeMode = if (dark) ColorSchemeMode.MonetDark else ColorSchemeMode.MonetLight,
            keyColor = Color(seedArgb),
            paletteStyle = ThemePaletteStyle.valueOf(style.name),
        )
    }
    return controller.currentColors()
}
