package com.github.avbox.osc.ui.md3

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight

/**
 * MD3 Expressive 混合版核心垫片（feat/md3ex）：以存量 Miuix 调用点
 * 的参数名/类型为签名真源，内部形态走 material3/foundation，
 * 配色真源是 [MaterialTheme.colorScheme]（Md3HybridTheme 混合版
 * token：纯白/纯灰表面、主色 #0066FF/#4D94FF、唯一浅容器选中档）。
 *
 * 本文件只提供主题读面：[Md3Theme.colorScheme] / [Md3Theme.textStyles] /
 * [Md3Theme.shapes]
 * 与 [LocalContentColor]，迁移时把 `MiuixTheme.` 换成 `Md3Theme.`、
 * import 换到本包即可，读点字段名不变。
 */

/**
 * 存量 Colors 全部角色（全仓 colorScheme.* 读点 + 各 Defaults 工厂
 * 内部角色），值全部由 Material 混合版 [ColorScheme] 映射/派生，
 * 不另存一套色板。语义错位角色按存量用法映射（见 [toMd3Colors]）：
 * - secondary：存量语义是开关轨道/圆钮容器灰，不是 Material 的
 *   次级文字灰，故映射 surfaceContainerHighest；
 * - secondaryVariant：存量语义是次级填充面（chip/未选中盒），
 *   映射 surfaceContainerHigh（深色下 surfaceVariant 与卡面同色
 *   会消失）；
 * - secondaryContainer：选中行底，映射 Material 同名浅容器
 *   （混合版唯一选中档 #E6EFFF/#1A2B4A），与存量灰底不同，
 *   是混合版定版取舍；
 * - onSurfaceContainerVariant / onSurfaceVariantSummary：
 *   映射 onSurfaceVariant（次级文字）；
 * - dividerLine：映射 outlineVariant（浅 #EEEEEE / 深 #2C2C2E，
 *   与存量分隔线同值）；
 * - disabled*：按 MD3 状态层派生（容器 onSurface 12%、
 *   内容 onSurface 38%、主色禁用 primaryContainer）。
 */
@Immutable
data class Md3Colors(
    val primary: Color,
    val onPrimary: Color,
    val primaryVariant: Color,
    val onPrimaryVariant: Color,
    val error: Color,
    val onError: Color,
    val errorContainer: Color,
    val onErrorContainer: Color,
    val disabledPrimary: Color,
    val disabledOnPrimary: Color,
    val disabledPrimaryButton: Color,
    val disabledOnPrimaryButton: Color,
    val disabledPrimarySlider: Color,
    val primaryContainer: Color,
    val onPrimaryContainer: Color,
    val secondary: Color,
    val onSecondary: Color,
    val secondaryVariant: Color,
    val onSecondaryVariant: Color,
    val disabledSecondary: Color,
    val disabledOnSecondary: Color,
    val disabledSecondaryVariant: Color,
    val disabledOnSecondaryVariant: Color,
    val secondaryContainer: Color,
    val onSecondaryContainer: Color,
    val secondaryContainerVariant: Color,
    val onSecondaryContainerVariant: Color,
    val tertiaryContainer: Color,
    val onTertiaryContainer: Color,
    val tertiaryContainerVariant: Color,
    val background: Color,
    val onBackground: Color,
    val onBackgroundVariant: Color,
    val surface: Color,
    val onSurface: Color,
    val surfaceVariant: Color,
    val onSurfaceSecondary: Color,
    val onSurfaceVariantSummary: Color,
    val onSurfaceVariantActions: Color,
    val disabledOnSurface: Color,
    val surfaceContainer: Color,
    val onSurfaceContainer: Color,
    val onSurfaceContainerVariant: Color,
    val surfaceContainerHigh: Color,
    val onSurfaceContainerHigh: Color,
    val surfaceContainerHighest: Color,
    val onSurfaceContainerHighest: Color,
    val outline: Color,
    val dividerLine: Color,
    val windowDimming: Color,
    val sliderKeyPoint: Color,
    val sliderKeyPointForeground: Color,
    val sliderBackground: Color,
    // MD3 全规范角色读面（批 1）：tonal 五档/inverse/fixed，
    // 供骨架/弹窗/页面批次直接读，不再吃基线默认色。
    val surfaceContainerLowest: Color,
    val surfaceContainerLow: Color,
    val surfaceBright: Color,
    val surfaceDim: Color,
    val onSurfaceVariant: Color,
    val inverseSurface: Color,
    val inverseOnSurface: Color,
    val inversePrimary: Color,
    val primaryFixed: Color,
    val primaryFixedDim: Color,
    val onPrimaryFixed: Color,
    val onPrimaryFixedVariant: Color,
    val secondaryFixed: Color,
    val secondaryFixedDim: Color,
    val onSecondaryFixed: Color,
    val onSecondaryFixedVariant: Color,
    val tertiaryFixed: Color,
    val tertiaryFixedDim: Color,
    val onTertiaryFixed: Color,
    val onTertiaryFixedVariant: Color,
)

private fun ColorScheme.toMd3Colors(): Md3Colors {
    val disabledContainer = onSurface.copy(alpha = 0.12f)
    val disabledContent = onSurface.copy(alpha = 0.38f)
    return Md3Colors(
        primary = primary,
        onPrimary = onPrimary,
        primaryVariant = primary,
        onPrimaryVariant = onPrimary,
        error = error,
        onError = onError,
        errorContainer = errorContainer,
        onErrorContainer = onErrorContainer,
        disabledPrimary = disabledContainer,
        disabledOnPrimary = disabledContent,
        disabledPrimaryButton = disabledContainer,
        disabledOnPrimaryButton = disabledContent,
        disabledPrimarySlider = primary.copy(alpha = 0.38f),
        primaryContainer = primaryContainer,
        onPrimaryContainer = onPrimaryContainer,
        secondary = surfaceContainerHighest,
        onSecondary = onSurface,
        secondaryVariant = surfaceContainerHigh,
        onSecondaryVariant = onSurface,
        disabledSecondary = disabledContainer,
        disabledOnSecondary = disabledContent,
        disabledSecondaryVariant = disabledContainer,
        disabledOnSecondaryVariant = disabledContent,
        secondaryContainer = secondaryContainer,
        onSecondaryContainer = onSecondaryContainer,
        secondaryContainerVariant = secondaryContainer,
        onSecondaryContainerVariant = onSecondaryContainer,
        tertiaryContainer = tertiaryContainer,
        onTertiaryContainer = onTertiaryContainer,
        tertiaryContainerVariant = tertiaryContainer,
        background = background,
        onBackground = onBackground,
        onBackgroundVariant = onSurfaceVariant,
        surface = surface,
        onSurface = onSurface,
        surfaceVariant = surfaceVariant,
        // 存量 onSurfaceSecondary = 主文字 80%（0xCC alpha）。
        onSurfaceSecondary = onSurface.copy(alpha = 0.8f),
        onSurfaceVariantSummary = onSurfaceVariant,
        // 箭头/次级图标色 = onSurfaceVariant 角色色
        // （旧主文字 40% alpha 对比不足，全规范批 1 改角色色）。
        onSurfaceVariantActions = onSurfaceVariant,
        disabledOnSurface = disabledContent,
        surfaceContainer = surfaceContainer,
        onSurfaceContainer = onSurface,
        onSurfaceContainerVariant = onSurfaceVariant,
        surfaceContainerHigh = surfaceContainerHigh,
        onSurfaceContainerHigh = onSurfaceVariant,
        surfaceContainerHighest = surfaceContainerHighest,
        onSurfaceContainerHighest = onSurface,
        outline = outline,
        dividerLine = outlineVariant,
        windowDimming = scrim.copy(alpha = 0.32f),
        sliderKeyPoint = primary.copy(alpha = 0.3f),
        sliderKeyPointForeground = primary,
        sliderBackground = surfaceContainerHighest,
        surfaceContainerLowest = surfaceContainerLowest,
        surfaceContainerLow = surfaceContainerLow,
        surfaceBright = surfaceBright,
        surfaceDim = surfaceDim,
        onSurfaceVariant = onSurfaceVariant,
        inverseSurface = inverseSurface,
        inverseOnSurface = inverseOnSurface,
        inversePrimary = inversePrimary,
        primaryFixed = primaryFixed,
        primaryFixedDim = primaryFixedDim,
        onPrimaryFixed = onPrimaryFixed,
        onPrimaryFixedVariant = onPrimaryFixedVariant,
        secondaryFixed = secondaryFixed,
        secondaryFixedDim = secondaryFixedDim,
        onSecondaryFixed = onSecondaryFixed,
        onSecondaryFixedVariant = onSecondaryFixedVariant,
        tertiaryFixed = tertiaryFixed,
        tertiaryFixedDim = tertiaryFixedDim,
        onTertiaryFixed = onTertiaryFixed,
        onTertiaryFixedVariant = onTertiaryFixedVariant,
    )
}

/**
 * 字阶读面：单一真源是 MaterialTheme.typography（MD3 规范
 * 15 档 + emphasized，含 lineHeight/letterSpacing/字重），
 * 本类只做存量字段名映射 + 规范档直读字段，不另存数值：
 * main/body1/paragraph=bodyLarge 16/24、body2=bodyMedium 14/20、
 * button=labelLarge 14/20 Medium、footnote1=bodySmall 12/16、
 * footnote2=labelSmall 11/16、headline1=titleMedium 16/24、
 * headline2=titleSmall 14/20、subtitle=titleSmallEmphasized、
 * title1=displaySmall 40/44 Bold（加强版保留）、
 * section=titleLarge 22/28 Bold（分区标题加强版保留）、
 * title2=headlineSmall 24/32、title3=titleLarge 22/28、
 * title4=titleMediumEmphasized 16/24。
 */
@Immutable
data class Md3TextStyles(
    val main: TextStyle,
    val paragraph: TextStyle,
    val body1: TextStyle,
    val body2: TextStyle,
    /** 摘要档 13/18（登记事实档，组件统一批 3）：bodyMedium
     * 收一号，设置行摘要/磁贴副标题/菜单摘要共用，不再各处
     * copy(fontSize=13.sp)。 */
    val summary13: TextStyle,
    val button: TextStyle,
    val footnote1: TextStyle,
    val footnote2: TextStyle,
    val headline1: TextStyle,
    val headline2: TextStyle,
    val subtitle: TextStyle,
    val title1: TextStyle,
    /** 分区标题（加强版 22 Bold）：详情选集/记录 hero 等存量。 */
    val section: TextStyle,
    /** 精致化分区标题 20 SemiBold/26（登记偏离字阶，2026-12-24
     * 首页精致化⑦）：首页分区/分区页标题/搜索分组共用，
     * 不再与 hero 28 抢层级；详情 section 不动。 */
    val sectionRefined: TextStyle,
    val title2: TextStyle,
    val title3: TextStyle,
    val title4: TextStyle,
    // 规范档直读（后续批次新代码用这些名，不再用存量别名）。
    val displayLarge: TextStyle,
    val displayMedium: TextStyle,
    val displaySmall: TextStyle,
    val headlineLarge: TextStyle,
    val headlineMedium: TextStyle,
    val headlineSmall: TextStyle,
    val titleLarge: TextStyle,
    val titleMedium: TextStyle,
    val titleSmall: TextStyle,
    val bodyLarge: TextStyle,
    val bodyMedium: TextStyle,
    val bodySmall: TextStyle,
    val labelLarge: TextStyle,
    val labelMedium: TextStyle,
    val labelSmall: TextStyle,
    val titleMediumEmphasized: TextStyle,
    val titleSmallEmphasized: TextStyle,
    val bodyLargeEmphasized: TextStyle,
    val bodyMediumEmphasized: TextStyle,
    val labelLargeEmphasized: TextStyle,
)

private fun Typography.toMd3TextStyles(): Md3TextStyles = Md3TextStyles(
    main = bodyLarge,
    paragraph = bodyLarge,
    body1 = bodyLarge,
    body2 = bodyMedium,
    summary13 = bodyMedium.copy(fontSize = 13.sp, lineHeight = 18.sp),
    button = labelLarge,
    footnote1 = bodySmall,
    footnote2 = labelSmall,
    headline1 = titleMedium,
    headline2 = titleSmall,
    subtitle = titleSmallEmphasized,
    title1 = displaySmall,
    section = titleLarge.copy(fontWeight = FontWeight.Bold),
    sectionRefined = titleLarge.copy(
        fontSize = 20.sp,
        lineHeight = 26.sp,
        fontWeight = FontWeight.SemiBold,
    ),
    title2 = headlineSmall,
    title3 = titleLarge,
    title4 = titleMediumEmphasized,
    displayLarge = displayLarge,
    displayMedium = displayMedium,
    displaySmall = displaySmall,
    headlineLarge = headlineLarge,
    headlineMedium = headlineMedium,
    headlineSmall = headlineSmall,
    titleLarge = titleLarge,
    titleMedium = titleMedium,
    titleSmall = titleSmall,
    bodyLarge = bodyLarge,
    bodyMedium = bodyMedium,
    bodySmall = bodySmall,
    labelLarge = labelLarge,
    labelMedium = labelMedium,
    labelSmall = labelSmall,
    titleMediumEmphasized = titleMediumEmphasized,
    titleSmallEmphasized = titleSmallEmphasized,
    bodyLargeEmphasized = bodyLargeEmphasized,
    bodyMediumEmphasized = bodyMediumEmphasized,
    labelLargeEmphasized = labelLargeEmphasized,
)

/**
 * 主题读面，对位存量 `MiuixTheme.colorScheme` / `MiuixTheme.textStyles`。
 * 前提是上层已挂 Md3HybridTheme（MaterialExpressiveTheme）；未挂时吃
 * material3 默认色板/字阶，不会崩但不是混合版色。
 */
object Md3Theme {
    // ReadOnly 对位 MaterialTheme.colorScheme：只读 CompositionLocal
    // 并做字段映射（Md3Colors 为 data class，值相等），不用 remember，
    // 否则 DividerDefaults 等 @ReadOnlyComposable 默认值读面无法对位。
    val colorScheme: Md3Colors
        @Composable
        @ReadOnlyComposable
        get() = MaterialTheme.colorScheme.toMd3Colors()

    val textStyles: Md3TextStyles
        @Composable
        @ReadOnlyComposable
        get() = MaterialTheme.typography.toMd3TextStyles()

    /**
     * 形状阶梯读面（组件统一批 3）：单一真源是
     * MaterialTheme.shapes（Md3HybridShapes：extraSmall 4 /
     * small 8 / medium 12 / large 16 / largeIncreased 20 /
     * extraLarge 28 / extraLargeIncreased 32 /
     * extraExtraLarge 48）。页面层圆角直读此阶梯，不再写
     * RoundedCornerShape(N.dp) 字面量；胶囊统一 CircleShape，
     * 不再 RoundedCornerShape(999.dp)。
     */
    val shapes: Shapes
        @Composable
        @ReadOnlyComposable
        get() = MaterialTheme.shapes

    /** 间距阶梯读面（真源 [Md3Spacing]，存量字面量登记待换）。 */
    val spacing: Md3Spacing
        get() = Md3Spacing
}

/**
 * 间距 token 真源（批 6 补定义，2026-12-25）：4dp 网格阶梯，
 * 档位对齐存量实测收敛值（padding/spacedBy 计数 16/8/12/4
 * 占绝对多数，20/24/32 为大间距档）。登记：存量 padding/
 * Spacer/spacedBy 字面量本批不全换（避免大面积无收益 churn），
 * 新代码与后续触碰处优先读 Md3Theme.spacing；阶梯外存量
 * （6/10/14/18dp 等）后续批次逐页归档或登记例外。
 */
object Md3Spacing {
    val xs: Dp = 4.dp
    val sm: Dp = 8.dp
    val md: Dp = 12.dp
    val lg: Dp = 16.dp
    val xl: Dp = 20.dp
    val xxl: Dp = 24.dp
    val xxxl: Dp = 32.dp
}

/**
 * 内容色，对位存量 theme.LocalContentColor。默认值用
 * [Color.Unspecified] 作哨兵：未显式 provide 时垫片组件回退
 * material3 的 LocalContentColor（MaterialTheme 提供的
 * onBackground），避免深色下吃死黑；显式 provide（如恒深色
 * 播放器面板）时以提供值为准。垫片的 Surface/Card/Button
 * 会同时 provide 本值与 material3 的同名值。
 */
val LocalContentColor = compositionLocalOf { Color.Unspecified }
