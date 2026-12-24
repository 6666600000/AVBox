package com.github.avbox.osc.ui.md3

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp

/**
 * MD3 Expressive 混合版核心垫片（feat/md3ex）：以存量 Miuix 调用点
 * 的参数名/类型为签名真源，内部形态走 material3/foundation，
 * 配色真源是 [MaterialTheme.colorScheme]（Md3HybridTheme 混合版
 * token：纯白/纯灰表面、主色 #0066FF/#4D94FF、唯一浅容器选中档）。
 *
 * 本文件只提供主题读面：[Md3Theme.colorScheme] / [Md3Theme.textStyles]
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
        disabledPrimary = primaryContainer,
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
        // 存量 onSurfaceVariantActions = 主文字 40%（0x66 alpha），
        // 箭头/次级图标色。
        onSurfaceVariantActions = onSurface.copy(alpha = 0.4f),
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
    )
}

/**
 * 字阶读面：字段与存量 textStyles 一一对应（另含 main/paragraph/
 * subtitle 三个内部默认档）。字号沿用存量数值（main/button/
 * headline1 17、body1/headline2 16、body2/subtitle 14、footnote1 13、
 * footnote2 11、title1-4 40/24/20/18、section 22），加强版
 * display 大标题 40 Bold、分区标题 section 22 Bold，其余
 * 不动版式几何；字重不在字阶里写死（subtitle 除外），由调用点
 * fontWeight 决定，同存量口径。
 */
@Immutable
data class Md3TextStyles(
    val main: TextStyle = TextStyle(fontSize = 17.sp),
    val paragraph: TextStyle = TextStyle(fontSize = 17.sp, lineHeight = 1.2f.em),
    val body1: TextStyle = TextStyle(fontSize = 16.sp),
    val body2: TextStyle = TextStyle(fontSize = 14.sp),
    val button: TextStyle = TextStyle(fontSize = 17.sp),
    val footnote1: TextStyle = TextStyle(fontSize = 13.sp),
    val footnote2: TextStyle = TextStyle(fontSize = 11.sp),
    val headline1: TextStyle = TextStyle(fontSize = 17.sp),
    val headline2: TextStyle = TextStyle(fontSize = 16.sp),
    val subtitle: TextStyle = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Bold),
    val title1: TextStyle = TextStyle(
        fontSize = 40.sp,
        lineHeight = 44.sp,
        fontWeight = FontWeight.Bold,
    ),
    /** 分区标题（加强版 22 Bold）：首页分区/详情选集/搜索历史等。 */
    val section: TextStyle = TextStyle(
        fontSize = 22.sp,
        lineHeight = 28.sp,
        fontWeight = FontWeight.Bold,
    ),
    val title2: TextStyle = TextStyle(fontSize = 24.sp),
    val title3: TextStyle = TextStyle(fontSize = 20.sp),
    val title4: TextStyle = TextStyle(fontSize = 18.sp),
)

private val Md3DefaultTextStyles = Md3TextStyles()

/**
 * 主题读面，对位存量 `MiuixTheme.colorScheme` / `MiuixTheme.textStyles`。
 * 前提是上层已挂 Md3HybridTheme（MaterialTheme）；未挂时吃
 * material3 默认色板，不会崩但不是混合版色。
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
        get() = Md3DefaultTextStyles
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
