package com.github.avbox.osc.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.github.avbox.osc.util.DefaultThemeSecondarySeedArgb
import com.github.avbox.osc.util.ThemeContrast
import com.github.avbox.osc.util.ThemeSource
import com.github.avbox.osc.util.ThemeSpecVersion
import com.materialkolor.dynamiccolor.ColorSpec
import com.materialkolor.dynamiccolor.DynamicScheme
import com.materialkolor.dynamiccolor.MaterialDynamicColors
import com.materialkolor.hct.Hct
import com.materialkolor.scheme.SchemeCmf
import com.materialkolor.scheme.SchemeContent
import com.materialkolor.scheme.SchemeExpressive
import com.materialkolor.scheme.SchemeFidelity
import com.materialkolor.scheme.SchemeFruitSalad
import com.materialkolor.scheme.SchemeMonochrome
import com.materialkolor.scheme.SchemeNeutral
import com.materialkolor.scheme.SchemeRainbow
import com.materialkolor.scheme.SchemeTonalSpot
import com.materialkolor.scheme.SchemeVibrant

/**
 * MD3 Expressive 纯规范版主题真源（feat/md3ex-pure 批 1 地基，
 * 合同 docs/md3ex-pure-checklist.md）：种子色经官方 Material
 * Color Utilities（com.materialkolor:material-color-utilities
 * 6.1.0，jar 反编译核过 API：九种 Scheme* 构造均支持
 * specVersion 参数）按所选配色风格（默认保真 Fidelity）
 * + 色彩规范（默认 SPEC_2021，风格×规范支持表见
 * ThemeSpecVersion）生成完整
 * ColorScheme，全部角色显式映射（primary/secondary/tertiary/
 * error + fixed/inverse/五档 surface-container/surfaceDim/
 * surfaceBright/outline/scrim/surfaceTint），不吃基线默认色，
 * 不再有混合配色固定值。MaterialExpressiveTheme +
 * MotionScheme.expressive() 单真源；Shapes 官方阶梯
 * 4/8/12/16/20/28/32/48；Typography 用 material3 默认
 * 15 档 + 15 档 emphasized（删自创 displaySmall 加强档）。
 *
 * source=SYSTEM 且平台支持（Android 12+）时走官方动态取色
 * dynamicLight/DarkColorScheme（见 PlatformColorScheme
 * expect/actual）；动态色官方 API 无对比度参数，对比度三档
 * 在动态色下不生效（登记偏差 D-动态对比度，不自创近似）。
 * source=CUSTOM 或平台不支持时回退种子生成，对比度映射
 * 标准 0.0 / 中 0.5 / 高 1.0。
 *
 * 生成值以算法为准；风格/规范可由用户在外观页切换（仅
 * 自定义配色时生效），默认保真 + SPEC_2021（用户
 * 2026-12-26 裁决；保真仅 SPEC_2021 真生效，jar 实证）。
 */

private val dynamicColors = MaterialDynamicColors()

/** 种子色 → 完整 ColorScheme（风格/规范主题与海报取色同消费）。 */
fun md3PureColorScheme(
    seedArgb: Int,
    dark: Boolean,
    contrast: Int = ThemeContrast.STANDARD,
    style: PaletteStyle = PaletteStyle.Fidelity,
    specVersion: Int = ThemeSpecVersion.SPEC_2021,
    secondarySeedArgb: Int = DefaultThemeSecondarySeedArgb,
): ColorScheme {
    val seed = Hct.fromInt(seedArgb)
    val contrastLevel = ThemeContrast.level(contrast)
    val spec = when (ThemeSpecVersion.normalize(specVersion)) {
        ThemeSpecVersion.SPEC_2021 -> ColorSpec.SpecVersion.SPEC_2021
        ThemeSpecVersion.SPEC_2025 -> ColorSpec.SpecVersion.SPEC_2025
        else -> ColorSpec.SpecVersion.SPEC_2026
    }
    val scheme: DynamicScheme = when (style) {
        PaletteStyle.TonalSpot -> SchemeTonalSpot(seed, dark, contrastLevel, spec)
        PaletteStyle.Neutral -> SchemeNeutral(seed, dark, contrastLevel, spec)
        PaletteStyle.Vibrant -> SchemeVibrant(seed, dark, contrastLevel, spec)
        PaletteStyle.Expressive -> SchemeExpressive(seed, dark, contrastLevel, spec)
        PaletteStyle.Rainbow -> SchemeRainbow(seed, dark, contrastLevel, spec)
        PaletteStyle.FruitSalad -> SchemeFruitSalad(seed, dark, contrastLevel, spec)
        PaletteStyle.Monochrome -> SchemeMonochrome(seed, dark, contrastLevel, spec)
        PaletteStyle.Fidelity -> SchemeFidelity(seed, dark, contrastLevel, spec)
        PaletteStyle.Content -> SchemeContent(seed, dark, contrastLevel, spec)
        // CMF 双种子（次种子驱动 tertiary 系），仅 SPEC_2026
        // 真生效，非 2026 构造抛异常；风格/规范组合由设置层
        // 过滤与自动切换保证合法，这里不做近似兜底。
        PaletteStyle.Cmf -> SchemeCmf(
            listOf(seed, Hct.fromInt(secondarySeedArgb)),
            dark,
            contrastLevel,
            spec,
        )
    }
    fun role(color: com.materialkolor.dynamiccolor.DynamicColor): Color =
        Color(scheme.getArgb(color))

    return ColorScheme(
        primary = role(dynamicColors.primary),
        onPrimary = role(dynamicColors.onPrimary),
        primaryContainer = role(dynamicColors.primaryContainer),
        onPrimaryContainer = role(dynamicColors.onPrimaryContainer),
        inversePrimary = role(dynamicColors.inversePrimary),
        secondary = role(dynamicColors.secondary),
        onSecondary = role(dynamicColors.onSecondary),
        secondaryContainer = role(dynamicColors.secondaryContainer),
        onSecondaryContainer = role(dynamicColors.onSecondaryContainer),
        tertiary = role(dynamicColors.tertiary),
        onTertiary = role(dynamicColors.onTertiary),
        tertiaryContainer = role(dynamicColors.tertiaryContainer),
        onTertiaryContainer = role(dynamicColors.onTertiaryContainer),
        background = role(dynamicColors.background),
        onBackground = role(dynamicColors.onBackground),
        surface = role(dynamicColors.surface),
        onSurface = role(dynamicColors.onSurface),
        surfaceVariant = role(dynamicColors.surfaceVariant),
        onSurfaceVariant = role(dynamicColors.onSurfaceVariant),
        surfaceTint = role(dynamicColors.surfaceTint),
        inverseSurface = role(dynamicColors.inverseSurface),
        inverseOnSurface = role(dynamicColors.inverseOnSurface),
        error = role(dynamicColors.error),
        onError = role(dynamicColors.onError),
        errorContainer = role(dynamicColors.errorContainer),
        onErrorContainer = role(dynamicColors.onErrorContainer),
        outline = role(dynamicColors.outline),
        outlineVariant = role(dynamicColors.outlineVariant),
        scrim = role(dynamicColors.scrim),
        surfaceBright = role(dynamicColors.surfaceBright),
        surfaceDim = role(dynamicColors.surfaceDim),
        surfaceContainer = role(dynamicColors.surfaceContainer),
        surfaceContainerHigh = role(dynamicColors.surfaceContainerHigh),
        surfaceContainerHighest = role(dynamicColors.surfaceContainerHighest),
        surfaceContainerLow = role(dynamicColors.surfaceContainerLow),
        surfaceContainerLowest = role(dynamicColors.surfaceContainerLowest),
        primaryFixed = role(dynamicColors.primaryFixed),
        primaryFixedDim = role(dynamicColors.primaryFixedDim),
        onPrimaryFixed = role(dynamicColors.onPrimaryFixed),
        onPrimaryFixedVariant = role(dynamicColors.onPrimaryFixedVariant),
        secondaryFixed = role(dynamicColors.secondaryFixed),
        secondaryFixedDim = role(dynamicColors.secondaryFixedDim),
        onSecondaryFixed = role(dynamicColors.onSecondaryFixed),
        onSecondaryFixedVariant = role(dynamicColors.onSecondaryFixedVariant),
        tertiaryFixed = role(dynamicColors.tertiaryFixed),
        tertiaryFixedDim = role(dynamicColors.tertiaryFixedDim),
        onTertiaryFixed = role(dynamicColors.onTertiaryFixed),
        onTertiaryFixedVariant = role(dynamicColors.onTertiaryFixedVariant),
    )
}

/**
 * 按配置解析当前 ColorScheme：动态取色优先（source=SYSTEM 且
 * 平台支持），否则种子生成。恒深包装传 dark=true 即得深色档
 * （含动态深色），语义与全站一致。
 */
@Composable
fun rememberMd3PureColorScheme(config: ThemeConfig, dark: Boolean): ColorScheme {
    val dynamic = if (config.source == ThemeSource.SYSTEM) {
        platformDynamicColorScheme(dark)
    } else {
        null
    }
    val seedScheme = remember(
        config.seedArgb,
        config.contrast,
        config.style,
        config.specVersion,
        config.secondarySeedArgb,
        dark,
    ) {
        md3PureColorScheme(
            config.seedArgb,
            dark,
            config.contrast,
            config.style,
            config.specVersion,
            config.secondarySeedArgb,
        )
    }
    return dynamic ?: seedScheme
}

// MD3 Expressive 形状阶梯：extraSmall 4 / small 8 / medium 12 /
// large 16 / largeIncreased 20 / extraLarge 28 /
// extraLargeIncreased 32 / extraExtraLarge 48（full 由组件取
// CircleShape/CornerFull）。
val Md3PureShapes: Shapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    largeIncreased = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
    extraLargeIncreased = RoundedCornerShape(32.dp),
    extraExtraLarge = RoundedCornerShape(48.dp),
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun Md3PureTheme(
    config: ThemeConfig,
    dark: Boolean,
    content: @Composable () -> Unit,
) {
    MaterialExpressiveTheme(
        colorScheme = rememberMd3PureColorScheme(config, dark),
        motionScheme = MotionScheme.expressive(),
        shapes = Md3PureShapes,
        typography = Typography(),
        content = content,
    )
}
